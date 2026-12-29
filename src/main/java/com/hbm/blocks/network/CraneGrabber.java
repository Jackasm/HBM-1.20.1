package com.hbm.blocks.network;

import com.hbm.tileentity.network.TileEntityCraneGrabber;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CraneGrabber extends BlockCraneBase {
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TileEntityCraneGrabber grabber
                && player instanceof ServerPlayer serverPlayer)
            NetworkHooks.openScreen(serverPlayer, grabber, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState nextState, boolean moving) {
        if (!state.is(nextState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof TileEntityCraneGrabber grabber) {
            for (int i = 0; i < grabber.upgrades().getSlots(); i++) {
                ItemStack stack = grabber.upgrades().getStackInSlot(i);
                if (!stack.isEmpty()) {
                    level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5,
                            pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy()));
                    grabber.upgrades().setStackInSlot(i, ItemStack.EMPTY);
                }
            }
        }
        super.onRemove(state, level, pos, nextState, moving);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityCraneGrabber(pos, state);
    }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (world, pos, blockState, entity) -> {
            if (entity instanceof TileEntityCraneGrabber grabber)
                TileEntityCraneGrabber.serverTick(world, pos, blockState, grabber);
        };
    }
}
