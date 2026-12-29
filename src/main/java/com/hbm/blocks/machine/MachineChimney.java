package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityChimney;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class MachineChimney extends BlockDummyable {
    private final boolean industrial;

    public MachineChimney(Properties properties, boolean industrial) {
        super(properties);
        this.industrial = industrial;
    }

    public boolean isIndustrial() {
        return industrial;
    }

    public int getHeight() {
        return industrial ? 22 : 12;
    }

    @Override public int[] getDimensions() {
        return new int[]{getHeight(), 0, 1, 1, 1, 1};
    }

    @Override public int getZOffset() {
        return -1;
    }

    @Override public int[][] getAllPorts(Direction facing) {
        return new int[][] {
                {1, 0, 0, Direction.EAST.get3DDataValue()},
                {-1, 0, 0, Direction.WEST.get3DDataValue()},
                {0, 0, 1, Direction.SOUTH.get3DDataValue()},
                {0, 0, -1, Direction.NORTH.get3DDataValue()}
        };
    }

    @Override public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityChimney(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid();
        return null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.CHIMNEY.get()) return null;
        return (world, pos, current, entity) -> ((TileEntityChimney) entity).tick();
    }
}
