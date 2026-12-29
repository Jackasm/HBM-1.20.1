package com.hbm.client.lighting;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Immutable colored block-light field. The transport is deliberately independent of
 * Minecraft's scalar light engine: callers supply loaded, transmissive cells only.
 * Values are 4-bit RGB channels, combined by per-channel maximum (like vanilla light).
 */
public final class ColoredLightField {
    public static final int MAX_LEVEL = 15;

    public record Cell(int x, int y, int z) {
        Cell offset(Cell direction, int distance) {
            return new Cell(x + direction.x * distance, y + direction.y * distance, z + direction.z * distance);
        }

        Cell offset(int[] direction) {
            return new Cell(x + direction[0], y + direction[1], z + direction[2]);
        }
    }

    private static final int[][] DIRECTIONS = {
            {1,0,0}, {-1,0,0}, {0,1,0}, {0,-1,0}, {0,0,1}, {0,0,-1}
    };

    private record Node(Cell cell, int distance) {}

    private final Map<Cell, Integer> cells;

    private ColoredLightField(Map<Cell, Integer> cells) {
        this.cells = Map.copyOf(cells);
    }

    public static ColoredLightField empty() {
        return new ColoredLightField(Map.of());
    }

    public int rgb(Cell cell) {
        return cells.getOrDefault(cell, 0);
    }

    // Билинейная выборка по плоскости грани. На общем ребре обе грани
    // получают одинаковые веса для одних и тех же ячеек света.
    int faceTint(Cell block, Cell normal, Cell axisU, Cell axisV, float u, float v) {
        float offsetU = Math.max(0, Math.min(1, u)) - 0.5F;
        float offsetV = Math.max(0, Math.min(1, v)) - 0.5F;
        int stepU = offsetU < 0 ? -1 : 1;
        int stepV = offsetV < 0 ? -1 : 1;
        float weightU = Math.abs(offsetU);
        float weightV = Math.abs(offsetV);
        int center = faceRgb(block, normal);
        Cell neighborU = block.offset(axisU, stepU);
        int sideU = faceRgb(neighborU, normal);
        int sideV = faceRgb(block.offset(axisV, stepV), normal);
        int diagonal = faceRgb(neighborU.offset(axisV, stepV), normal);
        float red = interpolate(red(center), red(sideU), red(sideV), red(diagonal), weightU, weightV);
        float green = interpolate(green(center), green(sideU), green(sideV), green(diagonal), weightU, weightV);
        float blue = interpolate(blue(center), blue(sideU), blue(sideV), blue(diagonal), weightU, weightV);
        float strongest = Math.max(red, Math.max(green, blue));
        return (tintChannel(blue, strongest) << 16) | (tintChannel(green, strongest) << 8)
                | tintChannel(red, strongest);
    }

    private int faceRgb(Cell block, Cell normal) {
        return merge(rgb(block), rgb(block.offset(normal, 1)));
    }

    private static float interpolate(int center, int sideU, int sideV, int diagonal, float u, float v) {
        float near = center + (sideU - center) * u;
        float far = sideV + (diagonal - sideV) * u;
        return near + (far - near) * v;
    }

    private static int tintChannel(float channel, float strongest) {
        return Math.round(255 * (MAX_LEVEL - strongest + channel) / MAX_LEVEL);
    }

    public Map<Cell, Integer> cells() { return cells; }

    public int size() {
        return cells.size();
    }

    public static int pack(int red, int green, int blue) {
        return (clamp(red) << 8) | (clamp(green) << 4) | clamp(blue);
    }

    public static int red(int rgb) { return (rgb >>> 8) & 15; }
    public static int green(int rgb) { return (rgb >>> 4) & 15; }
    public static int blue(int rgb) { return rgb & 15; }

    private static int clamp(int value) {
        return Math.max(0, Math.min(MAX_LEVEL, value));
    }

    public static int merge(int a, int b) {
        return pack(Math.max(red(a), red(b)), Math.max(green(a), green(b)), Math.max(blue(a), blue(b)));
    }

    /** Preserve hue during falloff; the intensity decreases one level per traversed cell. */
    public static int attenuate(int color, int level) {
        int intensity = clamp(level);
        return pack((red(color) * intensity + 7) / MAX_LEVEL,
                (green(color) * intensity + 7) / MAX_LEVEL,
                (blue(color) * intensity + 7) / MAX_LEVEL);
    }

    public static final class Builder {
        private final Map<Cell, Integer> cells = new HashMap<>();

        /**
         * A source itself may be opaque. Every other visited cell must pass the
         * supplied predicate, which must also reject unloaded chunks.
         */
        public Builder addSource(Cell origin, int color, int level, Predicate<Cell> transmissive) {
            int strength = clamp(level);
            if (strength == 0 || color == 0) return this;
            var queue = new ArrayDeque<Node>();
            var visited = new java.util.HashSet<Cell>();
            queue.add(new Node(origin, 0));
            visited.add(origin);
            while (!queue.isEmpty()) {
                Node node = queue.removeFirst();
                int remaining = strength - node.distance();
                int sample = attenuate(color, remaining);
                if (sample != 0) cells.merge(node.cell(), sample, ColoredLightField::merge);
                if (remaining <= 1) continue;
                for (int[] direction : DIRECTIONS) {
                    Cell next = node.cell().offset(direction);
                    if (visited.add(next) && transmissive.test(next))
                        queue.addLast(new Node(next, node.distance() + 1));
                }
            }
            return this;
        }

        public ColoredLightField build() {
            return new ColoredLightField(cells);
        }
    }
}
