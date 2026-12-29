package com.hbm.blocks.network;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityCableBaseNT;
import com.hbm.tileentity.storage.TileEntityBatterySocket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineBatterySocket extends BlockDummyable {
    public MachineBatterySocket(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[] {1, 0, 1, 0, 0, 1}; }
    @Override public int getZOffset() { return -1; }

    protected int getPlacementLateralOffset() {
        return 1;
    }

    @Override public int[][] getAllPorts(Direction facing) {
        return new int[][] {
            {1, 0, 0, Direction.SOUTH.ordinal()}, {0, 0, 0, Direction.SOUTH.ordinal()},
            {0, 0, -1, Direction.NORTH.ordinal()}, {1, 0, -1, Direction.NORTH.ordinal()},
            {1, 0, 0, Direction.EAST.ordinal()}, {1, 0, -1, Direction.EAST.ordinal()},
            {0, 0, 0, Direction.WEST.ordinal()}, {0, 0, -1, Direction.WEST.ordinal()}
        };
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityBatterySocket(ModTileEntity.BATTERY_SOCKET.get(), pos, state);
        return isExtra(state) ? new TileEntityCableBaseNT(pos, state) : null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return isCore(state) ? createTickerHelper(type, ModTileEntity.BATTERY_SOCKET.get(),
                (world, pos, block, socket) -> socket.tick()) : null;
    }

    @Override public RenderShape getRenderShape(BlockState state) {
        return isCore(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override public boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockPos core = findCore(level, pos);
        return core != null && level.getBlockEntity(core) instanceof TileEntityBatterySocket socket
                ? socket.getComparatorPower() : 0;
    }
}
