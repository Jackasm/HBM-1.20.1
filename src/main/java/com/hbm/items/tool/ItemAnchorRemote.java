package com.hbm.items.tool;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.machine.ItemBattery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class ItemAnchorRemote extends ItemBattery {
    public ItemAnchorRemote(Properties properties) { super(properties, 1_000_000, 10_000, 0); }
    @Override public InteractionResult useOn(UseOnContext context) {
        if (!context.getLevel().getBlockState(context.getClickedPos()).is(ModBlocks.TELEANCHOR.get())) return InteractionResult.PASS;
        if (!context.getLevel().isClientSide) {
            var tag = context.getItemInHand().getOrCreateTag();
            BlockPos pos = context.getClickedPos();
            tag.putInt("x", pos.getX()); tag.putInt("y", pos.getY()); tag.putInt("z", pos.getZ());
            tag.putString("dimension", context.getLevel().dimension().location().toString());
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || level.isClientSide) return InteractionResultHolder.pass(stack);
        var tag = stack.getTag();
        if (tag == null || !tag.contains("x") || getCharge(stack) < 10_000 ||
                (tag.contains("dimension") && !tag.getString("dimension").equals(level.dimension().location().toString()))) return fail(level, player, stack);
        BlockPos pos = new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
        level.getChunk(pos);
        if (!level.getBlockState(pos).is(ModBlocks.TELEANCHOR.get())) return fail(level, player, stack);
        player.stopRiding();
        level.explode(player, pos.getX() + 0.5, pos.getY() + 1 + player.getBbHeight() / 2, pos.getZ() + 0.5, 2F, false, Level.ExplosionInteraction.NONE);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1F, 1F);
        player.teleportTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        player.fallDistance = 0;
        ((ServerLevel) level).sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(), 32, 0.5, 1, 0.5, 0.1);
        dischargeBattery(stack, 10_000);
        return InteractionResultHolder.success(stack);
    }
    private InteractionResultHolder<ItemStack> fail(Level level, Player player, ItemStack stack) {
        level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.25F, 0.75F);
        return InteractionResultHolder.fail(stack);
    }
}
