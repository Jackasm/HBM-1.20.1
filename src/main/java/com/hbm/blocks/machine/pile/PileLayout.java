package com.hbm.blocks.machine.pile;

import net.minecraft.core.BlockPos;
import java.util.ArrayList;
import java.util.List;

/** Deterministic initial layout, independent of world mutation. */
public final class PileLayout {
    private PileLayout() {}
    public record Cell(BlockPos pos, PilePart part) {}

    public static List<Cell> initial(PileBounds bounds) {
        List<Cell> cells = new ArrayList<>(bounds.height() * bounds.width() * bounds.depth());
        for (int h = -bounds.down(); h <= bounds.up(); h++) {
            for (int v = -bounds.left(); v <= bounds.right(); v++) {
                for (int d = 0; d < bounds.depth(); d++) {
                    PilePart part = h == 0 && v == 0 && d == 0 ? PilePart.CORE
                            : bounds.isEdge(h, v, d) ? PilePart.EDGE : PilePart.DUMMY;
                    cells.add(new Cell(bounds.at(h, v, d), part));
                }
            }
        }
        return List.copyOf(cells);
    }
}
