package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityBlastFurnace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MachineBlastFurnace extends BlockDummyable {
    public MachineBlastFurnace(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityBlastFurnace(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setFluid();
        return null;
    }

    @Override public int[] getDimensions() { return new int[]{6, 0, 1, 1, 1, 1}; }
    @Override public int getZOffset() { return -1; }

    @Override
    public int[][] getAllPorts(Direction direction) {
        return new int[][] {
                {1, 0, 0, Direction.EAST.get3DDataValue()},
                {-1, 0, 0, Direction.WEST.get3DDataValue()},
                {0, 0, 1, Direction.SOUTH.get3DDataValue()},
                {0, 0, -1, Direction.NORTH.get3DDataValue()},
                {0, 3, 1, Direction.SOUTH.get3DDataValue()},
                {0, 5, 1, Direction.SOUTH.get3DDataValue()},
                {0, 6, 0, Direction.UP.get3DDataValue()}
        };
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            @NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type != ModTileEntity.MACHINE_BLAST_FURNACE.get()) return null;
        return (world, pos, placed, tile) -> ((TileEntityBlastFurnace) tile).tick();
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5F, 10F).requiresCorrectToolForDrops().noOcclusion();
    }
}
