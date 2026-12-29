package com.hbm.blocks.network;

import com.hbm.tileentity.network.TileEntityCraneExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Inventory-to-inventory crane extractor. */
public class CraneExtractor extends BlockCraneBase {
    @Override
    public net.minecraft.world.InteractionResult use(BlockState state, Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit) {
        if (isScrewdriver(player.getItemInHand(hand))) return net.minecraft.world.InteractionResult.PASS;
        if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer server
                && level.getBlockEntity(pos) instanceof TileEntityCraneExtractor extractor)
            net.minecraftforge.network.NetworkHooks.openScreen(server, extractor, pos);
        return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public void appendHoverText(ItemStack stack, @Nullable BlockGetter level,
                                         List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        appendScrewdriverHints(tooltip);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState nextState, boolean moving) {
        if (!state.is(nextState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof TileEntityCraneExtractor extractor) {
            for (int i = 0; i < extractor.buffer().getSlots(); i++) {
                net.minecraft.world.item.ItemStack stack = extractor.buffer().getStackInSlot(i);
                if (!stack.isEmpty()) {
                    net.minecraft.world.Containers.dropItemStack(level,
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
                    extractor.buffer().setStackInSlot(i, net.minecraft.world.item.ItemStack.EMPTY);
                }
            }
            for (int i = 0; i < extractor.upgrades().getSlots(); i++) {
                net.minecraft.world.item.ItemStack stack = extractor.upgrades().getStackInSlot(i);
                if (!stack.isEmpty()) {
                    net.minecraft.world.Containers.dropItemStack(level,
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
                    extractor.upgrades().setStackInSlot(i, net.minecraft.world.item.ItemStack.EMPTY);
                }
            }
        }
        super.onRemove(state, level, pos, nextState, moving);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityCraneExtractor(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (world, pos, blockState, entity) -> {
            if (entity instanceof TileEntityCraneExtractor extractor)
                TileEntityCraneExtractor.serverTick(world, pos, blockState, extractor);
        };
    }
}
