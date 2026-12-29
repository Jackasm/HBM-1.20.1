package com.hbm.util;

import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

/**
 * Каркас внешних рёбер ОБЪЕДИНЕНИЯ осевых прямоугольных объёмов (#293).
 *
 * <p>Вместо двенадцати рёбер каждого AABB выделяются лишь реальные
 * изменения нормали внешней поверхности. Два соседних занятых квадранта
 * соответствуют плоской грани — шов не рисуем. Один или три занятых
 * квадранта обозначают выпуклое или вогнутое ребро. Два диагонально
 * занятых квадранта обозначают неманифолдное касание по ребру.
 *
 * <p>Зависимостей от клиентского рендера нет: геометрию можно проверять
 * отдельным серверным тестом.
 */
public final class MultiblockOutlineGeometry {

    // Защита от чрезмерных вычислений при повреждённой или нестандартной форме.
    private static final int MAX_BOXES = 96;
    private static final long MAX_CELLS = 250_000L;
    private static final int MAX_SEGMENTS = 100_000;

    private MultiblockOutlineGeometry() {}

    /** Способ отображения внешних рёбер. */
    public enum OutlineMode {
        /** Полный контур: выпуклые и вогнутые рёбра. */
        FULL,
        /** Эксперимент: не показывать вогнутые стыки между выступами. */
        WITHOUT_CONCAVE
    }

    /** Осевой отрезок в мировых координатах. */
    public record Segment(double x1, double y1, double z1,
                          double x2, double y2, double z2) {}

    /**
     * Строит и объединяет внешние рёбра. Пустой список даёт пустой результат.
     *
     * @throws IllegalArgumentException если боксы некорректны или превышен
     *         лимит сложности; вызывающая сторона может применить старый рендер.
     */
    public static List<Segment> outline(List<AABB> boxes) {
        return outline(boxes, OutlineMode.FULL);
    }

    /**
     * Строит внешний контур в выбранном режиме. Режим WITHOUT_CONCAVE
     * отбрасывает только вогнутые рёбра (три занятых квадранта из четырёх).
     * Остальные вычисления и ограничения совпадают с обычным режимом.
     */
    public static List<Segment> outline(List<AABB> boxes, OutlineMode mode) {
        if (mode == null) throw new IllegalArgumentException("null outline mode");
        if (boxes == null) throw new IllegalArgumentException("null boxes");
        if (boxes.isEmpty()) return List.of();
        if (boxes.size() > MAX_BOXES) throw new IllegalArgumentException("too many boxes");

        TreeSet<Double> xBoundaries = new TreeSet<>();
        TreeSet<Double> yBoundaries = new TreeSet<>();
        TreeSet<Double> zBoundaries = new TreeSet<>();

        for (AABB box : boxes) {
            if (box == null || !finite(box.minX) || !finite(box.maxX)
                    || !finite(box.minY) || !finite(box.maxY)
                    || !finite(box.minZ) || !finite(box.maxZ)
                    || !(box.maxX > box.minX) || !(box.maxY > box.minY)
                    || !(box.maxZ > box.minZ)) {
                throw new IllegalArgumentException("invalid AABB");
            }
            xBoundaries.add(box.minX);
            xBoundaries.add(box.maxX);
            yBoundaries.add(box.minY);
            yBoundaries.add(box.maxY);
            zBoundaries.add(box.minZ);
            zBoundaries.add(box.maxZ);
        }

        double[] xs = xBoundaries.stream().mapToDouble(Double::doubleValue).toArray();
        double[] ys = yBoundaries.stream().mapToDouble(Double::doubleValue).toArray();
        double[] zs = zBoundaries.stream().mapToDouble(Double::doubleValue).toArray();

        int nx = xs.length - 1;
        int ny = ys.length - 1;
        int nz = zs.length - 1;
        if ((long) nx * ny * nz > MAX_CELLS) {
            throw new IllegalArgumentException("outline grid too large");
        }

        // По одному флагу занятости на ячейку сжатой координатной сетки.
        // Заполнение диапазонов пропорционально числу затронутых ячеек.
        boolean[] occupied = new boolean[nx * ny * nz];
        for (AABB box : boxes) {
            int x0 = Arrays.binarySearch(xs, box.minX);
            int x1 = Arrays.binarySearch(xs, box.maxX);
            int y0 = Arrays.binarySearch(ys, box.minY);
            int y1 = Arrays.binarySearch(ys, box.maxY);
            int z0 = Arrays.binarySearch(zs, box.minZ);
            int z1 = Arrays.binarySearch(zs, box.maxZ);

            for (int x = x0; x < x1; x++) {
                for (int y = y0; y < y1; y++) {
                    int offset = (x * ny + y) * nz;
                    Arrays.fill(occupied, offset + z0, offset + z1, true);
                }
            }
        }

        List<Segment> edges = new ArrayList<>();

        // Рёбра вдоль X: четыре соседние ячейки в плоскости YZ.
        for (int y = 0; y <= ny; y++) {
            for (int z = 0; z <= nz; z++) {
                int start = -1;
                for (int x = 0; x <= nx; x++) {
                    boolean edge = x < nx && isEdge(
                            at(occupied, nx, ny, nz, x, y - 1, z - 1),
                            at(occupied, nx, ny, nz, x, y - 1, z),
                            at(occupied, nx, ny, nz, x, y, z - 1),
                            at(occupied, nx, ny, nz, x, y, z), mode);
                    if (edge && start < 0) start = x;
                    if (!edge && start >= 0) {
                        add(edges, new Segment(xs[start], ys[y], zs[z], xs[x], ys[y], zs[z]));
                        start = -1;
                    }
                }
            }
        }

        // Рёбра вдоль Y: четыре соседние ячейки в плоскости XZ.
        for (int x = 0; x <= nx; x++) {
            for (int z = 0; z <= nz; z++) {
                int start = -1;
                for (int y = 0; y <= ny; y++) {
                    boolean edge = y < ny && isEdge(
                            at(occupied, nx, ny, nz, x - 1, y, z - 1),
                            at(occupied, nx, ny, nz, x - 1, y, z),
                            at(occupied, nx, ny, nz, x, y, z - 1),
                            at(occupied, nx, ny, nz, x, y, z), mode);
                    if (edge && start < 0) start = y;
                    if (!edge && start >= 0) {
                        add(edges, new Segment(xs[x], ys[start], zs[z], xs[x], ys[y], zs[z]));
                        start = -1;
                    }
                }
            }
        }

        // Рёбра вдоль Z: четыре соседние ячейки в плоскости XY.
        for (int x = 0; x <= nx; x++) {
            for (int y = 0; y <= ny; y++) {
                int start = -1;
                for (int z = 0; z <= nz; z++) {
                    boolean edge = z < nz && isEdge(
                            at(occupied, nx, ny, nz, x - 1, y - 1, z),
                            at(occupied, nx, ny, nz, x - 1, y, z),
                            at(occupied, nx, ny, nz, x, y - 1, z),
                            at(occupied, nx, ny, nz, x, y, z), mode);
                    if (edge && start < 0) start = z;
                    if (!edge && start >= 0) {
                        add(edges, new Segment(xs[x], ys[y], zs[start], xs[x], ys[y], zs[z]));
                        start = -1;
                    }
                }
            }
        }

        return List.copyOf(edges);
    }

    private static void add(List<Segment> edges, Segment line) {
        if (edges.size() >= MAX_SEGMENTS) {
            throw new IllegalArgumentException("too many outline segments");
        }
        edges.add(line);
    }

    private static boolean finite(double value) {
        return Double.isFinite(value);
    }

    private static boolean at(boolean[] cells, int nx, int ny, int nz,
                              int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0
                && x < nx && y < ny && z < nz
                && cells[(x * ny + y) * nz + z];
    }

    private static boolean isEdge(boolean a, boolean b, boolean c, boolean d,
                                  OutlineMode mode) {
        int count = (a ? 1 : 0) + (b ? 1 : 0)
                  + (c ? 1 : 0) + (d ? 1 : 0);
        if (count == 1) return true;
        // Вогнутое ребро — граница между выступом и гранью другой части.
        // В экспериментальном режиме именно такие линии исключаем.
        if (count == 3) return mode == OutlineMode.FULL;
        // Два соседних занятых квадранта — ровная грань без ребра.
        // Два диагональных — касание по ребру, сохраняем один отрезок.
        return count == 2 && ((a && d) || (b && c));
    }
}
