package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import com.hbm.tileentity.machine.oil.TileEntityMachinePyroOven;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Original Pyro Oven multiblock footprint and service ports.
 * The controller TileEntity is added separately from recipe registration.
 */
public class MachinePyroOven extends BlockDummyable {
    public MachinePyroOven(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachinePyroOven(pos, state);
        if (isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        }
        return null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
                                                                  @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_PYRO_OVEN.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachinePyroOven pyro) pyro.tick();
            };
        }
        return null;
    }

    /**
     * Rotate the complete multiblock clockwise relative to the placement direction.
     * BlockDummyable applies the resulting FACING consistently to its regions,
     * proxy ports and renderer.
     */
    @Override
    protected Direction getDirModified(Direction direction) {
        return direction.getClockWise();
    }

    @Override
    public int[] getDimensions() {
        return new int[]{2, 0, 3, 3, 2, 2};
    }

    /** Center the clicked near-edge cell on the five-wide main body. */
    @Override
    protected int getPlacementLateralOffset() {
        return -2;
    }

    @Override
    public int getZOffset() {
        return 0;
    }

    @Override
    public int[][] getAllPorts(Direction direction) {
        return new int[][]{
                {-2, 0, -2, Direction.WEST.get3DDataValue()},
                {-2, 0, -1, Direction.WEST.get3DDataValue()},
                {-2, 0, 0, Direction.WEST.get3DDataValue()},
                {-2, 0, 1, Direction.WEST.get3DDataValue()},
                {-2, 0, 2, Direction.WEST.get3DDataValue()},
                {1, 2, 0, Direction.UP.get3DDataValue()}
        };
    }

    public static Properties createProperties() {
        return BlockDummyable.createProperties().strength(5.0F, 10.0F).noOcclusion();
    }
}
