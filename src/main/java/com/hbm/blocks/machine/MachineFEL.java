package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityFEL;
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
public class MachineFEL extends BlockDummyable {
    public MachineFEL(Properties properties) {
        super(properties);
    }

    @Override
    protected Direction getDirModified(Direction dir) {
        return dir.getCounterClockWise();
    }

    @Override public int[] getDimensions() { return new int[]{2, 0, 4, 2, 1, 1}; }
    @Override public int getZOffset() { return -1; }
    @Override
    protected int getPlacementLateralOffset() {
        return 1;
    }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][]{{0, 1, -4, Direction.NORTH.ordinal()}};
    }

    @Nullable @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityFEL(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setPower();
        return null;
    }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
            @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (!isCore(state)) return null;
        return (lvl, pos, st, tile) -> {
            if (tile instanceof TileEntityFEL machine) machine.tick();
        };
    }

    // Маркеры отверстий из getAABBExtras оригинала; не физические коллизии.
    @Override
    public java.util.List<net.minecraft.world.phys.AABB> getHighlightBoxes(Level level, BlockPos corePos, Direction rotation) {
        var boxes = super.getHighlightBoxes(level, corePos, rotation);
        Direction side = rotation.getClockWise();
        double cx = corePos.getX() + 0.5;
        double cz = corePos.getZ() + 0.5;
        for (double offset : new double[]{2.5}) {
            double x = cx + rotation.getStepX() * offset;
            double z = cz + rotation.getStepZ() * offset;
            boxes.add(new net.minecraft.world.phys.AABB(
                    x - side.getStepX() * 0.4, corePos.getY() + 1.1, z - side.getStepZ() * 0.4,
                    x + side.getStepX() * 0.4, corePos.getY() + 1.9, z + side.getStepZ() * 0.4));
        }
        return boxes;
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                .noOcclusion().noLootTable();
    }
}
