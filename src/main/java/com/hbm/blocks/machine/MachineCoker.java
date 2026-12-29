package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineCoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MachineCoker extends BlockDummyable {
    public MachineCoker(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{22, 0, 1, 1, 1, 1}; }
    @Override public int getZOffset() { return -2; }

    @Override public int[][] getAllDimensions() {
        return new int[][]{
                {22, 0, 1, 1, 1, 1},
                {5, 0, 2, 2, 2, 2, 0, 1, 0},
                {0, 1, 0, 0, 0, 0, 2, 1, 2},
                {0, 1, 0, 0, 0, 0, 2, 1, -2},
                {0, 1, 0, 0, 0, 0, -2, 1, 2},
                {0, 1, 0, 0, 0, 0, -2, 1, -2}
        };
    }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][]{
                {1, 0, 1, Direction.EAST.ordinal()},
                {1, 0, 1, Direction.SOUTH.ordinal()},
                {1, 0, -1, Direction.EAST.ordinal()},
                {1, 0, -1, Direction.NORTH.ordinal()},
                {-1, 0, 1, Direction.WEST.ordinal()},
                {-1, 0, 1, Direction.SOUTH.ordinal()},
                {-1, 0, -1, Direction.WEST.ordinal()},
                {-1, 0, -1, Direction.NORTH.ordinal()}
        };
    }

    @Nullable @Override public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineCoker(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid().setInventory();
        return null;
    }

    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            @NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type != ModTileEntity.MACHINE_COKER.get()) return null;
        return (lvl, pos, st, tile) -> {
            if (tile instanceof TileEntityMachineCoker coker) coker.tick();
        };
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).noOcclusion().noLootTable();
    }
}
