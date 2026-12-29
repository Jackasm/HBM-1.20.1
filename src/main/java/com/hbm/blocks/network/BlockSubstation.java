package com.hbm.blocks.network;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.network.TileEntityCableBaseNT;
import com.hbm.tileentity.network.TileEntitySubstation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class BlockSubstation extends BlockDummyable {
    public BlockSubstation(Properties properties) {
        super(properties);
    }

    @Override public int[] getDimensions() { return new int[] {4, 0, 1, 1, 2, 2}; }
    @Override public int getZOffset() { return -1; }

    @Override
    public int[][] getAllPorts(Direction facing) {
        return new int[][] {
                {1, 0, 1, Direction.SOUTH.ordinal()}, {-1, 0, 1, Direction.SOUTH.ordinal()},
                {1, 0, -1, Direction.NORTH.ordinal()}, {-1, 0, -1, Direction.NORTH.ordinal()}
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntitySubstation(pos, state);
        return isExtra(state) ? new TileEntityCableBaseNT(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || !isCore(state) ? null
                : createTickerHelper(type, com.hbm.tileentity.ModTileEntity.SUBSTATION.get(),
                        (world, pos, block, substation) -> substation.tick());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return isCore(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntitySubstation tile)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return tile.setColor(player.getItemInHand(hand), player) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!level.isClientSide && !safeRem && !state.is(replacement.getBlock())
                && level.getBlockEntity(pos) instanceof TileEntitySubstation tile) {
            tile.disconnectAll();
        }
        super.onRemove(state, level, pos, replacement, moved);
    }
}
