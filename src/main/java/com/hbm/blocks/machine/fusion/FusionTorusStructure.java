package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Общая геометрия корпуса и портов термоядерного тора. */
public abstract class FusionTorusStructure extends BlockDummyable {
    protected FusionTorusStructure(Properties properties) {
        super(properties);
    }

    @Override public int[] getDimensions() {
        return new int[]{4, 0, 7, 7, 7, 7};
    }

    @Override public int getZOffset() {
        return -7;
    }

    @Override public int[][] getAllDimensions() {
        // Пять пересекающихся регионов образуют симметричный восьмиугольник.
        int[][] regions = new int[5][];
        for (int i = 0; i < regions.length; i++) {
            int depth = 7 - i;
            int width = 3 + i;
            regions[i] = new int[]{4, 0, depth, depth, width, width};
        }
        return regions;
    }

    @Override public int[][] getAllPorts(Direction direction) {
        List<int[]> ports = new ArrayList<>(26);
        addVerticalPorts(ports, 0, 0);
        for (int sign : new int[]{-1, 1}) {
            for (int offset : new int[]{-2, 0, 2}) {
                addVerticalPorts(ports, sign * 6, offset);
                addVerticalPorts(ports, offset, sign * 6);
            }
        }
        return ports.toArray(int[][]::new);
    }

    private static void addVerticalPorts(List<int[]> ports, int x, int z) {
        ports.add(new int[]{x, 0, z, Direction.DOWN.ordinal()});
        ports.add(new int[]{x, 4, z, Direction.UP.ordinal()});
    }

    /** Проверяем весь объём до размещения, не подгружая соседние чанки. */
    @Override
    public boolean checkRequirement(Level level, BlockPos originalPos, BlockPos corePos, Direction direction) {
        if (!level.hasChunkAt(corePos) || level.isOutsideBuildHeight(corePos)) return false;
        for (BlockPos pos : getFilledPositions(corePos, direction)) {
            if (!level.hasChunkAt(pos) || level.isOutsideBuildHeight(pos)) return false;
        }
        return super.checkRequirement(level, originalPos, corePos, direction);
    }

    /** При разборке не запускаем повторную цепочку удаления заглушек. */
    @Override
    protected void removeAllDummies(Level level, BlockPos corePos, Direction facing) {
        boolean previous = safeRem;
        setSafeRem(true);
        try {
            super.removeAllDummies(level, corePos, facing);
        } finally {
            setSafeRem(previous);
        }
    }
}
