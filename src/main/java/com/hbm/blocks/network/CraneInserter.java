package com.hbm.blocks.network;

import com.hbm.tileentity.network.TileEntityCraneInserter;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Inserter crane block; inventory transfer is performed by its block entity. */
public class CraneInserter extends BlockCraneBase {
    @Override public net.minecraft.world.InteractionResult use(BlockState state, Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit) {
        if (isScrewdriver(player.getItemInHand(hand))) return net.minecraft.world.InteractionResult.PASS;
        if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer server
                && level.getBlockEntity(pos) instanceof TileEntityCraneInserter inserter)
            net.minecraftforge.network.NetworkHooks.openScreen(server, inserter, pos);
        return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public void appendHoverText(ItemStack stack, @Nullable BlockGetter level,
                                         List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        appendScrewdriverHints(tooltip);
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState nextState, boolean moving) {
        if (!state.is(nextState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof TileEntityCraneInserter inserter) {
            for (int i = 0; i < inserter.inventory().getSlots(); i++) {
                net.minecraft.world.item.ItemStack stack = inserter.inventory().getStackInSlot(i);
                if (!stack.isEmpty()) {
                    net.minecraft.world.Containers.dropItemStack(level,
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
                    inserter.inventory().setStackInSlot(i, net.minecraft.world.item.ItemStack.EMPTY);
                }
            }
        }
        super.onRemove(state, level, pos, nextState, moving);
    }

    /** Original inserter exposes its 21-slot buffer fullness to comparators. */
    @Override public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof TileEntityCraneInserter inserter)) return 0;
        var handler = inserter.inventory();
        float fullness = 0.0F;
        boolean nonempty = false;
        for (int i = 0; i < handler.getSlots(); i++) {
            var stack = handler.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            nonempty = true;
            fullness += (float) stack.getCount()
                    / Math.min(handler.getSlotLimit(i), stack.getMaxStackSize());
        }
        fullness /= handler.getSlots();
        return net.minecraft.util.Mth.floor(fullness * 14.0F) + (nonempty ? 1 : 0);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityCraneInserter(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (world, pos, blockState, entity) -> {
            if (entity instanceof TileEntityCraneInserter inserter)
                TileEntityCraneInserter.serverTick(world, pos, blockState, inserter);
        };
    }
}
