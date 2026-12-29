package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;

public class MachineExposureChamber extends BlockDummyable {
    public MachineExposureChamber(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{4, 0, 2, 2, 2, 2}; }
    @Override public int getZOffset() { return -1; }
    @Override
    protected int getPlacementLateralOffset() {
        return 4;
    }

    @Override public int[][] getAllDimensions() {
        return new int[][] {
            getDimensions(),
            {3, 0, 0, 0, -3, 8},
            {0, 0, 1, -1, -3, 6, 0, 2, 0},
            {0, 0, -1, 1, -3, 6, 0, 2, 0},
            {3, 0, 1, -1, 0, 1, 0, 0, -7},
            {3, 0, -1, 1, 0, 1, 0, 0, -7}
        };
    }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][] {
            {7, 0, 1, Direction.SOUTH.ordinal()},
            {7, 0, -1, Direction.NORTH.ordinal()},
            {8, 0, 1, Direction.SOUTH.ordinal()},
            {8, 0, -1, Direction.NORTH.ordinal()},
            {8, 0, 0, Direction.EAST.ordinal()}
        };
    }

    @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(
            net.minecraft.core.@NotNull BlockPos pos, net.minecraft.world.level.block.state.@NotNull BlockState state) {
        if (isCore(state)) return new com.hbm.tileentity.machine.TileEntityMachineExposureChamber(pos, state);
        if (isExtra(state)) return new com.hbm.tileentity.TileEntityProxyCombo(pos, state).setInventory().setPower();
        return null;
    }
    @Override public <T extends net.minecraft.world.level.block.entity.BlockEntity>
            net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            net.minecraft.world.level.@NotNull Level level, net.minecraft.world.level.block.state.@NotNull BlockState state,
            net.minecraft.world.level.block.entity.@NotNull BlockEntityType<T> type) {
        if (!isCore(state)) return null;
        return (lvl, pos, st, tile) -> {
            if (tile instanceof com.hbm.tileentity.machine.TileEntityMachineExposureChamber chamber) chamber.tick();
        };
    }
}
