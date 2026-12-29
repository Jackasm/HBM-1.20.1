package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineExcavator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Экскаватор 7×7: геометрия и высота ядра сохранены по оригиналу HBM.
 */
public class MachineExcavator extends BlockDummyable {

    public MachineExcavator(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // Face the machine opposite to the clicked player's horizontal direction.
        return super.getStateForPlacement(context)
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineExcavator(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setPower().setFluid();
        return null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull net.minecraft.world.level.Level level,
                                                                  @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_EXCAVATOR.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineExcavator excavator) excavator.tick();
            };
        }
        return null;
    }

    @Override
    public int[] getDimensions() {
        return new int[]{3, 0, 3, 3, 3, 3};
    }

    @Override
    public int getZOffset() {
        return -3;
    }

    @Override
    public int getHeightOffset() {
        return 3;
    }

    @Override
    public int[][] getAllDimensions() {
        return new int[][]{
                {3, 0, 3, 3, 3, 3},
                {-1, 3, -2, 3, 3, -2},
                {-1, 3, -2, 3, -2, 3},
                {-1, 3, 3, -2, 3, 3}
        };
    }

    @Override
    public int[][] getAllPorts(Direction direction) {
        // Port coordinates are relative to the core (3 blocks above placement).
        // Original HBM ports are at placement Y+1, i.e. core Y-2.
        return new int[][]{
                {1, 1, -3, Direction.NORTH.get3DDataValue()},
                {-1, 1, -3, Direction.NORTH.get3DDataValue()},
                {3, 1, 0, Direction.EAST.get3DDataValue()},
                {-3, 1, 0, Direction.WEST.get3DDataValue()}
        };
    }

    @Override
    public boolean checkRequirement(Level level, BlockPos originalPos, BlockPos corePos, Direction dir) {
        // Эталон требует заполненного участка от -2 до +3 по вертикали и полного
        // радиуса по горизонтали; проверка объединённой формы выполняется базой.
        return super.checkRequirement(level, originalPos, corePos, dir);
    }

    public static Properties createProperties() {
        return BlockDummyable.createProperties().strength(5.0F, 10.0F).noOcclusion();
    }
}
