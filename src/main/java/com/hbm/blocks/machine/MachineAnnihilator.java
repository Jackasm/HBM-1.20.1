package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityAnnihilator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class MachineAnnihilator extends BlockDummyable {

    public MachineAnnihilator(Properties properties) { super(properties); }

    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (!level.isClientSide && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)
                && level.getBlockEntity(pos) instanceof TileEntityAnnihilator machine) {
            for (int i = 0; i < machine.getInventory().getSlots(); i++) {
                Block.popResource(level, pos, machine.getInventory().getStackInSlot(i));
            }
        }
    }

    @Override public int[] getDimensions() { return new int[]{2, 0, 4, 4, 1, 1}; }
    @Override public int getZOffset() { return -4; }

    @Override
    public int[][] getAllDimensions() {
        return new int[][]{getDimensions(), {8, -2, 1, 1, 1, 1, -3, 0, 0}};
    }

    @Override
    public int[][] getAllPorts(Direction facing) {
        return new int[][]{
                {1, 0, 3, Direction.EAST.ordinal()},
                {-1, 0, 3, Direction.WEST.ordinal()},
                {0, 0, 4, Direction.SOUTH.ordinal()}
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityAnnihilator(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setFluid();
        return null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.ANNIHILATOR.get()) return null;
        return (world, pos, blockState, entity) -> ((TileEntityAnnihilator) entity).tick();
    }
}
