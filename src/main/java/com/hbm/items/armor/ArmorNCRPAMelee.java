package com.hbm.items.armor;

import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.render.anim.AnimationEnums.GunAnimation;
import com.hbm.util.EntityDamageUtil;
import com.hbm.sound.ModSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;

public final class ArmorNCRPAMelee implements IPAWeaponsProvider.Melee {
    private void swing(ItemStack stack, GunItem.LambdaContext ctx, GunAnimation type, int duration) {
        var player = ctx.getPlayer();
        if (player == null || player.level().isClientSide() || GunItem.getState(stack, ctx.configIndex) != GunItem.GunState.IDLE) return;
        GunItem.playAnimation(player, stack, type, ctx.configIndex);
        GunItem.setState(stack, ctx.configIndex, GunItem.GunState.COOLDOWN);
        GunItem.setTimer(stack, ctx.configIndex, duration);
    }
    @Override public void primary(ItemStack stack, GunItem.LambdaContext ctx) { swing(stack, ctx, GunAnimation.CYCLE, 25); }
    @Override public void secondary(ItemStack stack, GunItem.LambdaContext ctx) { swing(stack, ctx, GunAnimation.ALT_CYCLE, 30); }
    @Override public void tick(ItemStack stack, GunItem.LambdaContext ctx) {
        var player = ctx.getPlayer();
        if (player == null || player.level().isClientSide() || player.getMainHandItem() != stack) return;
        GunAnimation anim = GunItem.getLastAnim(stack, ctx.configIndex);
        int timer = GunItem.getAnimTimer(stack, ctx.configIndex);
        boolean normal = anim == GunAnimation.CYCLE && (timer == 5 || timer == 15);
        boolean heavy = anim == GunAnimation.ALT_CYCLE && timer == 5;
        if (!normal && !heavy) return;
        var hit = EntityDamageUtil.getMouseOver(player, 3D);
        var source = player.damageSources().playerAttack(player);
        if (hit instanceof EntityHitResult target) {
            var entity = target.getEntity();
            if (!entity.isAlive()) return;
            float damage = normal ? 15F : 35F;
            if (entity instanceof LivingEntity living) {
                if (living.getMaxHealth() >= 100F) damage *= 2.5F;
                EntityDamageUtil.attackEntityFromNT(living, source, damage, true, normal ? 0D : 1.5D,
                        normal ? 5F : 15F, normal ? .1F : .25F);
            } else entity.hurt(source, damage);
            player.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModSounds.STAB.get(),
                    player.getSoundSource(), 1F, .9F + player.getRandom().nextFloat() * .2F);
        } else if (hit instanceof BlockHitResult block && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
            var sound = player.level().getBlockState(block.getBlockPos()).getSoundType().getStepSound();
            player.level().playSound(null, block.getBlockPos(), sound, net.minecraft.sounds.SoundSource.BLOCKS, 2F, 1F);
        }
    }
}
