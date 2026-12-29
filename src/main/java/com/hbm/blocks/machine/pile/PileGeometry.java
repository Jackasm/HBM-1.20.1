package com.hbm.blocks.machine.pile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import java.util.Optional;

/** Read-only formation validation; never requests unloaded chunks. */
public final class PileGeometry {
    private PileGeometry() {}

    private static boolean brick(Level level, BlockPos pos, Block material) {
        return level.isInWorldBounds(pos) && level.hasChunkAt(pos)
                && level.getBlockState(pos).is(material);
    }

    private static int scan(Level level, BlockPos origin, Direction direction, int limit, Block material) {
        int count = 0;
        while (count < limit && brick(level, origin.relative(direction, count + 1), material)) count++;
        return count;
    }

    public static Optional<PileBounds> detect(Level level, BlockPos origin, Direction inward, Block material) {
        if (!inward.getAxis().isHorizontal() || !brick(level, origin, material)) return Optional.empty();
        int up = scan(level, origin, Direction.UP, 14, material);
        int down = scan(level, origin, Direction.DOWN, 14 - up, material);
        int left = scan(level, origin, inward.getCounterClockWise(), 14, material);
        int right = scan(level, origin, inward.getClockWise(), 14 - left, material);
        int depth = 1 + scan(level, origin, inward, 15, material);
        if (up == 0 || down == 0 || left == 0 || right == 0 || up + down < 4 || left + right < 4 || depth < 5)
            return Optional.empty();
        PileBounds bounds = new PileBounds(origin, inward, up, down, left, right, depth);
        for (int h = -down; h <= up; h++)
            for (int v = -left; v <= right; v++)
                for (int d = 0; d < depth; d++)
                    if (!brick(level, bounds.at(h, v, d), material)) return Optional.empty();
        return Optional.of(bounds);
    }
}
