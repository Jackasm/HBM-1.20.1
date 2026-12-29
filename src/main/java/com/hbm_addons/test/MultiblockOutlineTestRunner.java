package com.hbm_addons.test;

import com.hbm.util.MultiblockOutlineGeometry;
import com.hbm.util.MultiblockOutlineGeometry.Segment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * #293: серверные проверки геометрии клиентской подсветки мультиблоков.
 * Мир и GUI не изменяются; визуальная приёмка проводится отдельно.
 */
public class MultiblockOutlineTestRunner extends TestRunner {

    public MultiblockOutlineTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        List<AABB> one = List.of(box(0, 0, 0, 2, 3, 4));
        check("single_box_12_edges", edges(one).size() == 12);

        List<AABB> adjoining = List.of(
                box(0, 0, 0, 1, 1, 1),
                box(1, 0, 0, 2, 1, 1));
        List<Segment> joinedEdges = edges(adjoining);
        check("shared_face_is_one_box", joinedEdges.size() == 12);
        // Две коробки соприкасаются по плоскости X=1. После объединения
        // на бывшей внутренней грани не должно остаться отрезков.
        check("no_shared_face_seams", joinedEdges.stream()
                .noneMatch(s -> s.x1() == 1 && s.x2() == 1));

        List<AABB> overlapping = List.of(
                box(0, 0, 0, 3, 2, 1),
                box(2, 0, 0, 4, 2, 1));
        check("overlap_no_internal_lines", edges(overlapping).size() == 12);

        List<AABB> nested = List.of(
                box(0, 0, 0, 5, 5, 5),
                box(1, 1, 1, 2, 2, 2));
        check("nested_box_invisible", edges(nested).size() == 12);

        List<AABB> lShape = List.of(
                box(0, 0, 0, 2, 1, 1),
                box(0, 1, 0, 1, 2, 1));
        List<Segment> lEdges = edges(lShape);
        check("concave_L_has_more_than_box", lEdges.size() > 12);
        check("concave_notch_preserved", containsLine(lEdges,
                new Segment(1, 1, 0, 1, 1, 1)));

        List<AABB> tShape = List.of(
                box(1, 0, 0, 2, 2, 1),
                box(0, 2, 0, 3, 3, 1));
        check("T_shape_has_real_edges", edges(tShape).size() > 12);

        // Эксперимент: оставляем выпуклые углы, но скрываем вогнутые стыки.
        // Полный режим по-прежнему проверяется исходными 16 тестами.
        var experimentalMode = MultiblockOutlineGeometry.OutlineMode.WITHOUT_CONCAVE;
        List<Segment> lWithoutConcave =
                MultiblockOutlineGeometry.outline(lShape, experimentalMode);
        List<Segment> tWithoutConcave =
                MultiblockOutlineGeometry.outline(tShape, experimentalMode);
        check("experimental_L_edges_17", lWithoutConcave.size() == 17);
        check("experimental_L_notch_hidden", !containsLine(lWithoutConcave,
                new Segment(1, 1, 0, 1, 1, 1)));
        check("experimental_T_edges_22", tWithoutConcave.size() == 22);
        check("experimental_single_box_unchanged",
                MultiblockOutlineGeometry.outline(one, experimentalMode).size() == 12);
        check("experimental_shared_face_unchanged",
                MultiblockOutlineGeometry.outline(adjoining, experimentalMode).size() == 12);

        List<AABB> cornerContact = List.of(
                box(0, 0, 0, 1, 1, 1),
                box(1, 1, 0, 2, 2, 1));
        check("diagonal_edge_contact_kept", containsLine(edges(cornerContact),
                new Segment(1, 1, 0, 1, 1, 1)));
        check("experimental_diagonal_contact_kept",
                containsLine(MultiblockOutlineGeometry.outline(cornerContact, experimentalMode),
                        new Segment(1, 1, 0, 1, 1, 1)));

        List<AABB> disjoint = List.of(
                box(0, 0, 0, 1, 1, 1),
                box(3, 3, 3, 4, 4, 4));
        check("disconnected_components_24_edges", edges(disjoint).size() == 24);

        List<AABB> duplicates = List.of(
                box(0, 0, 0, 1, 1, 1),
                box(0, 0, 0, 1, 1, 1),
                box(1, 0, 0, 2, 1, 1));
        check("duplicates_same_union", new HashSet<>(edges(duplicates))
                .equals(new HashSet<>(joinedEdges)));

        List<AABB> reversed = List.of(adjoining.get(1), adjoining.get(0));
        check("box_order_independent", new HashSet<>(edges(reversed))
                .equals(new HashSet<>(joinedEdges)));

        List<AABB> negativeCoords = List.of(box(-6, -4, -3, -4, -1, 1));
        check("negative_coordinates", edges(negativeCoords).size() == 12);

        // Поворачиваем несимметричную форму во все четыре горизонтальные стороны.
        // Количество рёбер сохраняется, хотя мировые координаты меняются.
        int cardinalPasses = 0;
        List<AABB> step = List.of(
                box(-2, 0, -1, 2, 1, 1),
                box(0, 1, -1, 2, 3, 1));
        int expectedCount = edges(step).size();
        for (int quarter = 0; quarter < 4; quarter++) {
            List<AABB> rotated = new ArrayList<>();
            for (AABB box : step) rotated.add(rotate(box, quarter));
            if (edges(rotated).size() == expectedCount) cardinalPasses++;
        }
        check("four_cardinal_rotations", cardinalPasses == 4);

        // При некорректной форме рендерер вправе вернуться к старой обводке.
        boolean invalidRejected = false;
        try {
            MultiblockOutlineGeometry.outline(List.of(
                    box(0, 0, 0, 1, 1, 1),
                    new AABB(Double.NaN, 0, 0, 2, 2, 2)));
        } catch (IllegalArgumentException expected) {
            invalidRejected = true;
        }
        check("invalid_shape_rejected_safely", invalidRejected);

        // Даже при перекрытиях одинаковые отрезки не должны повторяться.
        check("no_duplicate_segments", new HashSet<>(lEdges).size() == lEdges.size());

        metric("checks", checks.size());
        metric("l_shape_edges", lEdges.size());
        metric("merged_box_edges", joinedEdges.size());
        metric("facing_count", cardinalPasses);
        metric("experimental_l_shape_edges", lWithoutConcave.size());
        metric("experimental_t_shape_edges", tWithoutConcave.size());
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private static List<Segment> edges(List<AABB> boxes) {
        return MultiblockOutlineGeometry.outline(boxes);
    }

    private static AABB box(double x0, double y0, double z0,
                            double x1, double y1, double z1) {
        return new AABB(x0, y0, z0, x1, y1, z1);
    }

    private static boolean containsLine(List<Segment> lines, Segment expected) {
        return lines.contains(expected);
    }

    private static AABB rotate(AABB b, int turns) {
        return switch (turns) {
            case 1 -> box(-b.maxZ, b.minY, b.minX, -b.minZ, b.maxY, b.maxX);
            case 2 -> box(-b.maxX, b.minY, -b.maxZ, -b.minX, b.maxY, -b.minZ);
            case 3 -> box(b.minZ, b.minY, -b.maxX, b.maxZ, b.maxY, -b.minX);
            default -> b;
        };
    }
}
