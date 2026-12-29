package com.hbm.blocks.network;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityDroneStation;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class DroneStation extends BaseEntityBlock {
    public DroneStation() {
        super(Properties.of().strength(3).requiresCorrectToolForDrops().sound(SoundType.METAL));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityDroneStation(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide
                ? null
                : createTickerHelper(
                        type, ModTileEntity.DRONE_STATION.get(), (l, p, s, t) -> t.tick());
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!level.isClientSide
                && level.getBlockEntity(pos) instanceof TileEntityDroneStation tile) {
            if (tile.requester() && player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty())
                tile.cycle(player);
            else {
                player.openMenu(tile);
                if (tile.requester())
                    player.displayClientMessage(Component.translatable("hbm.drone.filters"), false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(
            BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide
                && !state.is(next.getBlock())
                && level.getBlockEntity(pos) instanceof TileEntityDroneStation tile)
            Containers.dropContents(level, pos, tile.inventory);
        super.onRemove(state, level, pos, next, moving);
    }
}
