package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineMiningLaser;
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

/** Геометрия и порты машины из оригинала 1.7.10. */
public class MachineMiningLaser extends BlockDummyable {
    public MachineMiningLaser(Properties properties) {
        super(properties);
    }

    @Override public int[] getDimensions() { return new int[]{1, 1, 1, 1, 1, 1}; }
    @Override public int getHeightOffset() { return -1; }
    @Override public int getZOffset() { return -1; }

    @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        return context.getClickedFace() == Direction.DOWN ? super.getStateForPlacement(context) : null;
    }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][]{{1, 0, 0, Direction.EAST.ordinal()}, {-1, 0, 0, Direction.WEST.ordinal()}, {0, 0, 1, Direction.SOUTH.ordinal()}, {0, 0, -1, Direction.NORTH.ordinal()}, {0, 1, 0, Direction.UP.ordinal()}};
    }

    @Nullable @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineMiningLaser(pos, state);
        if (isExtra(state)) {
            var proxy = new TileEntityProxyCombo(pos, state);
            return state.getValue(FACING) == Direction.DOWN ? proxy.setPower() : proxy.setInventory().setFluid();
        }
        return null;
    }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
            @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (!isCore(state)) return null;
        return (lvl, pos, st, tile) -> {
            if (tile instanceof TileEntityMachineMiningLaser machine) machine.tick();
        };
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                .noOcclusion().noLootTable();
    }
}
