package com.hbm.items.armor;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import com.hbm.items.weapon.sedna.mags.MagazineBelt;
import com.hbm.sound.ModSounds;
import net.minecraft.world.item.ItemStack;

public final class ArmorNCRPARanged implements IPAWeaponsProvider.Ranged {
    private static final MagazineBelt GUIDED = new MagazineBelt();
    private static final MagazineBelt DIRECT = new MagazineBelt();

    @Override public void primary(ItemStack stack, GunItem.LambdaContext ctx) {
        fire(stack, ctx, true);
    }

    @Override public void secondary(ItemStack stack, GunItem.LambdaContext ctx) {
        fire(stack, ctx, false);
    }

    private static void fire(ItemStack stack, GunItem.LambdaContext ctx, boolean guided) {
        var player = ctx.getPlayer();
        int index = ctx.configIndex;
        if (player == null || player.level().isClientSide() || player.getMainHandItem() != stack
                || GunItem.getState(stack, index) != GunItem.GunState.IDLE) return;
        MagazineBelt mag = guided ? GUIDED : DIRECT;
        if (mag.acceptedBullets.isEmpty()) {
            if (guided) mag.addConfigs(BulletConfigRegistry.rocket_ncrpa_steer_he,
                    BulletConfigRegistry.rocket_ncrpa_steer_heat, BulletConfigRegistry.rocket_ncrpa_steer_demo,
                    BulletConfigRegistry.rocket_ncrpa_steer_inc, BulletConfigRegistry.rocket_ncrpa_steer_phosphorus);
            else mag.addConfigs(BulletConfigRegistry.rocket_rpzb_he, BulletConfigRegistry.rocket_rpzb_heat,
                    BulletConfigRegistry.rocket_rpzb_demo, BulletConfigRegistry.rocket_rpzb_inc,
                    BulletConfigRegistry.rocket_rpzb_phosphorus);
        }
        var config = mag.getType(stack, player.getInventory());
        GunItem.setState(stack, index, GunItem.GunState.COOLDOWN);
        GunItem.setTimer(stack, index, 10);
        if (config == null || mag.getAmount(stack, player.getInventory()) <= 0) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.RELOAD_DRYFIRECLICK.get(), player.getSoundSource(), 1F, 1F);
            return;
        }
        double offset = player.getRandom().nextBoolean() ? .25 : -.25;
        var rocket = new EntityBulletBaseMK4(player.level(), player, config, 25F, 0F, offset, 0, 0);
        if (!player.level().addFreshEntity(rocket)) return;
        mag.useUpAmmo(stack, player.getInventory(), 1);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.WEAPON_FIRE_RPG.get(), player.getSoundSource(), .5F,
                .9F + player.getRandom().nextFloat() * .2F);
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
    }
}
