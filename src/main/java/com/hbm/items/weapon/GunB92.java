package com.hbm.items.weapon;

import com.hbm.entity.ModEntities;
import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import com.hbm.items.weapon.sedna.mags.MagazineB92;
import com.hbm.render.anim.AnimationEnums.GunAnimation;
import com.hbm.sound.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class GunB92 extends GunItem {
    private static final String CYCLE = "b92_charge_cycle";
    private static final String TRIGGER_START = "b92_trigger_start";
    private static final int CYCLE_TICKS = 30;
    private static final MagazineB92 CAPACITOR = new MagazineB92();

    public GunB92() {
        super(WeaponQuality.LEGENDARY, new GunConfig().draw(10).crosshair(Crosshair.CIRCLE)
                .rec(new Receiver(0).dmg(0).mag(CAPACITOR))
                .pp(GunB92::pressTrigger)
                .rp(GunB92::releaseTrigger)
                .pr(GunB92::reload));
    }

    public static int cycle(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt(CYCLE) : 0;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    private static void pressTrigger(ItemStack stack, LambdaContext context) {
        if (context.entity.level().isClientSide || cycle(stack) != 0 || getTimer(stack, 0) > 0) return;
        if (context.entity.isShiftKeyDown() || B92Charge.get(stack, B92Charge.BLASTER_CAPACITY) == 0) {
            reload(stack, context);
            return;
        }
        stack.getOrCreateTag().putLong(TRIGGER_START, context.entity.level().getGameTime());
    }

    private static void reload(ItemStack stack, LambdaContext context) {
        if (context.entity.level().isClientSide || cycle(stack) != 0 || getTimer(stack, 0) > 0) return;
        stack.getOrCreateTag().remove(TRIGGER_START);
        stack.getOrCreateTag().putInt(CYCLE, 1);
        if (context.getPlayer() != null) playAnimation(context.getPlayer(), stack, GunAnimation.RELOAD, 0);
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level.isClientSide()) return;
        if (!selected && stack.hasTag()) stack.getTag().remove(TRIGGER_START);
        int tick = cycle(stack);
        if (tick <= 0) return;
        if (tick == 15) {
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    ModSounds.B92_RELOAD.get(), entity.getSoundSource(), 2F, 0.9F);
            int charge = B92Charge.get(stack, B92Charge.BLASTER_CAPACITY);
            if (charge >= B92Charge.BLASTER_CAPACITY) {
                B92Charge.set(stack, 0, B92Charge.BLASTER_CAPACITY);
                if (level instanceof ServerLevel serverLevel) explode(serverLevel, entity.position(), 50);
            } else CAPACITOR.reloadAction(stack, null);
        }
        stack.getOrCreateTag().putInt(CYCLE, tick >= CYCLE_TICKS ? 0 : tick + 1);
    }

    private static void releaseTrigger(ItemStack stack, LambdaContext context) {
        Level level = context.entity.level();
        if (level.isClientSide || !stack.hasTag() || !stack.getTag().contains(TRIGGER_START)) return;
        long held = level.getGameTime() - stack.getTag().getLong(TRIGGER_START);
        stack.getTag().remove(TRIGGER_START);
        if (context.entity.isShiftKeyDown() || held < 10 || cycle(stack) != 0) return;
        int charge = B92Charge.get(stack, B92Charge.BLASTER_CAPACITY);
        if (charge == 0) return;
        LivingEntity shooter = context.entity;
        var config = BulletConfigRegistry.b92_beam;
        var muzzle = shooter.getEyePosition().add(new Vec3(-0.235, -0.20, 0.85)
                .xRot(-shooter.getXRot() * Mth.DEG_TO_RAD)
                .yRot(-shooter.getYRot() * Mth.DEG_TO_RAD));
        var velocity = shooter.getLookAngle().scale(config.velocity);
        var random = shooter.getRandom();
        int launched = 0;
        for (int i = 0; i < charge; i++) {
            double divergence = i == 0 ? 0.01125D : Math.min(1D, i * 0.2D);
            var motion = velocity.add(random.nextGaussian() * divergence,
                    random.nextGaussian() * divergence, random.nextGaussian() * divergence);
            var beam = new EntityBulletBaseMK4(level, shooter, config, 0F, 0F,
                    muzzle.x, muzzle.y, muzzle.z, motion.x, motion.y, motion.z);
            if (level.addFreshEntity(beam)) launched++;
        }
        if (launched == 0) return;
        context.config.getReceivers(stack)[0].getMagazine(stack).useUpAmmo(stack, context.inventory, launched);
        stack.getOrCreateTag().putInt(CYCLE, 1);
        if (context.getPlayer() != null) {
            playAnimation(context.getPlayer(), stack, GunAnimation.CYCLE, 0, true, System.currentTimeMillis());
        }
        level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                ModSounds.SPARK_SHOOT.get(), shooter.getSoundSource(), 5F, 1F);
    }

    public static void detonateBeam(EntityBulletBaseMK4 beam, Vec3 impact) {
        if (beam.level() instanceof ServerLevel serverLevel && !beam.isRemoved()) {
            explode(serverLevel, impact, 10);
            beam.discard();
        }
    }

    private static void explode(ServerLevel level, Vec3 position, int radius) {
        var explosion = EntityNukeExplosionMK3.statFacFleija(level, position.x, position.y, position.z, radius);
        if (explosion == null || explosion.isRemoved()) return;
        level.addFreshEntity(explosion);
        var cloud = new EntityCloudFleijaRainbow(ModEntities.CLOUD_FLEIJA_RAINBOW.get(), level, radius);
        cloud.setPos(position.x, position.y, position.z);
        level.addFreshEntity(cloud);
        level.playSound(null, position.x, position.y, position.z, SoundEvents.GENERIC_EXPLODE,
                SoundSource.HOSTILE, 100F, 0.9F + level.getRandom().nextFloat() * 0.1F);
    }

    @Override public boolean isBarVisible(ItemStack stack) { return true; }
    @Override public int getBarWidth(ItemStack stack) {
        return Math.round(13F * B92Charge.get(stack, B92Charge.BLASTER_CAPACITY) / B92Charge.BLASTER_CAPACITY);
    }
    @Override public int getBarColor(ItemStack stack) { return 0x66DDEE; }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("item.hbm.b92.trigger"));
        tooltip.add(Component.translatable("item.hbm.b92.reload", Component.keybind("key.hbm.reload")));
    }
}
