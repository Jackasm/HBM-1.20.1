package com.hbm.blocks.machine.pile;

import com.hbm.blocks.MultiblockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Локальная система координат сформированной поленницы. */
public record PileBounds(BlockPos origin, Direction inward, int up, int down,
                         int left, int right, int depth) {
    public PileBounds {
        origin = origin.immutable();
        if (!inward.getAxis().isHorizontal() || up < 1 || down < 1 || left < 1
                || right < 1 || up > 14 || down > 14 || left > 14 || right > 14
                || up + down < 4 || up + down > 14 || left + right < 4 || left + right > 14
                || depth < 5 || depth > 16) {
            throw new IllegalArgumentException("Недопустимые размеры поленницы");
        }
    }

    public int height() { return up + down + 1; }
    public int width() { return left + right + 1; }

    public BlockPos at(int h, int v, int d) {
        return MultiblockUtil.offset3(origin, inward, d, h, v);
    }

    public int localHeight(BlockPos pos) { return pos.getY() - origin.getY(); }

    public int localWidth(BlockPos pos) {
        Direction rightward = inward.getClockWise();
        return (pos.getX() - origin.getX()) * rightward.getStepX()
                + (pos.getZ() - origin.getZ()) * rightward.getStepZ();
    }

    public int localDepth(BlockPos pos) {
        return (pos.getX() - origin.getX()) * inward.getStepX()
                + (pos.getZ() - origin.getZ()) * inward.getStepZ();
    }

    public boolean contains(BlockPos pos) {
        int h = localHeight(pos), v = localWidth(pos), d = localDepth(pos);
        return h >= -down && h <= up && v >= -left && v <= right && d >= 0 && d < depth;
    }

    public boolean isEdge(BlockPos pos) {
        return isEdge(localHeight(pos), localWidth(pos), localDepth(pos));
    }

    public boolean isEdge(int h, int v, int d) {
        int faces = 0;
        if (h == -down || h == up) faces++;
        if (v == -left || v == right) faces++;
        if (d == 0 || d == depth - 1) faces++;
        return faces > 1;
    }
}
