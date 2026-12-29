package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityElectrolyser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Электролизёр: длинный корпус из нескольких регионов, шестнадцать технических
 * портов по торцам и бокам. Форма повторяет 1.7.10 {@code MachineElectrolyser}.
 */
public class MachineElectrolyser extends BlockDummyable {

    public MachineElectrolyser(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityElectrolyser(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        return null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
            @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.ELECTROLYSER.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityElectrolyser electrolyser) electrolyser.tick();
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

    /** Center the clicked near-edge cell on the five-wide main body. */
    @Override
    protected int getPlacementLateralOffset() {
        return -1;
    }

    @Override
    public int[] getDimensions() {
        return new int[]{0, 0, 5, 5, 1, 3};
    }

    @Override
    public int getZOffset() {
        return 0;
    }

    @Override
    public int[][] getAllDimensions() {
        // Точные signed-extents из HBM 1.7.10 MachineElectrolyser.
        // Отрицательное значение означает границу по другую сторону якоря,
        // а не длину, которую нужно брать по модулю. MultiblockUtil.regionPositions
        // уже обрабатывает такие границы корректно (пустые диапазоны пропускает).
        return new int[][]{
                {0, 0, 5, 5, 1, 3},
                {2, -1, 5, 5, 1, 1},
                {3, -3, 5, 5, 0, 0},
                {3, -1, 4, -4, -3, 3},
                {3, -1, 2, -2, -3, 3},
                {3, -1, 0, 0, -3, 3},
                {3, -1, -2, 2, -3, 3},
                {3, -1, -4, 4, -3, 3},
                {0, 0, 0, 0, -1, 2, 4, 3, 0},
                {0, 0, 0, 0, -1, 2, 2, 3, 0},
                {0, 0, 0, 0, -1, 2, 0, 3, 0},
                {0, 0, 0, 0, -1, 2, -2, 3, 0},
                {0, 0, 0, 0, -1, 2, -4, 3, 0},
        };
    }

    @Override
    public int[][] getAllPorts(Direction direction) {
        // Локальные координаты SOUTH; BlockDummyable поворачивает и позиции, и грани.
        return new int[][]{
                {0, 0, -5, Direction.NORTH.get3DDataValue()},
                {1, 0, -5, Direction.NORTH.get3DDataValue()},
                {-1, 0, -5, Direction.NORTH.get3DDataValue()},
                {0, 0, 5, Direction.SOUTH.get3DDataValue()},
                {1, 0, 5, Direction.SOUTH.get3DDataValue()},
                {-1, 0, 5, Direction.SOUTH.get3DDataValue()},
                {3, 0, -4, Direction.EAST.get3DDataValue()},
                {3, 0, -2, Direction.EAST.get3DDataValue()},
                {3, 0, 0, Direction.EAST.get3DDataValue()},
                {3, 0, 2, Direction.EAST.get3DDataValue()},
                {3, 0, 4, Direction.EAST.get3DDataValue()},
                {-1, 0, -4, Direction.WEST.get3DDataValue()},
                {-1, 0, -2, Direction.WEST.get3DDataValue()},
                {-1, 0, 0, Direction.WEST.get3DDataValue()},
                {-1, 0, 2, Direction.WEST.get3DDataValue()},
                {-1, 0, 4, Direction.WEST.get3DDataValue()}
        };
    }

    public static Properties createProperties() {
        return BlockDummyable.createProperties().strength(5.0F, 10.0F).noOcclusion();
    }
}
