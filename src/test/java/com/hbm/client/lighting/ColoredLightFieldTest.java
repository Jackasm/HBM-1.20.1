package com.hbm.client.lighting;

import com.hbm.client.lighting.ColoredLightField.Cell;

/** Standalone regression test; no Minecraft runtime or test framework required. */
public final class ColoredLightFieldTest {
    private static final Cell ORIGIN = new Cell(0, 0, 0);
    private static final int RED = ColoredLightField.pack(15, 0, 0);
    private static final int BLUE = ColoredLightField.pack(0, 0, 15);

    public static void main(String[] args) {
        var builder = new ColoredLightField.Builder();
        var red = builder.addSource(ORIGIN, RED, 15, p -> true).build();
        check("source", red.rgb(ORIGIN) == RED);
        check("falloff", red.rgb(new Cell(1, 0, 0)) == 0xe00);
        check("last cell", red.rgb(new Cell(14, 0, 0)) == 0x100);
        check("range", red.rgb(new Cell(15, 0, 0)) == 0);
        check("manhattan", red.rgb(new Cell(4, 3, 2)) == 0x600);
        var mixed = builder.addSource(new Cell(2, 0, 0), BLUE, 15, p -> true).build();
        check("mix", mixed.rgb(new Cell(1, 0, 0)) == 0xe0e);
        check("immutable snapshot", red.rgb(new Cell(1, 0, 0)) == 0xe00);
        var wall = new ColoredLightField.Builder().addSource(ORIGIN, RED, 15, p -> p.x() < 2).build();
        check("blocked cell", wall.rgb(new Cell(2, 0, 0)) == 0);
        check("no light through wall", wall.rgb(new Cell(3, 0, 0)) == 0);
        var corner = new ColoredLightField.Builder().addSource(ORIGIN, RED, 15,
                p -> !p.equals(new Cell(1, 0, 0))).build();
        check("around obstacle", corner.rgb(new Cell(2, 0, 0)) == 0xb00);
        check("empty", ColoredLightField.empty().size() == 0);
        check("zero strength", new ColoredLightField.Builder().addSource(ORIGIN, RED, 0, p -> true).build().size() == 0);
        check("clamp", ColoredLightField.pack(-1, 17, 8) == 0x0f8);
        checkFaceTints();
        System.out.println("HBM_RGB_FIELD: PASS");
    }

    private static void checkFaceTints() {
        Cell normal = new Cell(0, 0, 1);
        Cell axisU = new Cell(1, 0, 0);
        Cell axisV = new Cell(0, 1, 0);
        Cell wall = new Cell(15, 0, 0);
        var field = new ColoredLightField.Builder()
                .addSource(new Cell(15, 0, 1), RED, 15, p -> p.z() > 0)
                .addSource(new Cell(17, 1, 1), BLUE, 10, p -> p.z() > 0)
                .build();
        Cell right = new Cell(16, 0, 0);
        Cell above = new Cell(15, 1, 0);
        Cell diagonal = new Cell(16, 1, 0);
        int rightEdge = field.faceTint(wall, normal, axisU, axisV, 1, 0.25F);
        check("mixed colors on shared edge across sections",
                rightEdge == field.faceTint(right, normal, axisU, axisV, 0, 0.25F));
        int corner = field.faceTint(wall, normal, axisU, axisV, 1, 1);
        check("shared corner",
                corner == field.faceTint(right, normal, axisU, axisV, 0, 1)
                        && corner == field.faceTint(above, normal, axisU, axisV, 1, 0)
                        && corner == field.faceTint(diagonal, normal, axisU, axisV, 0, 0));
        check("interpolated tint varies across face",
                field.faceTint(wall, normal, axisU, axisV, 0.5F, 0.5F) != corner);
        var single = new ColoredLightField.Builder()
                .addSource(new Cell(15, 0, 1), RED, 15, p -> false).build();
        check("isolated cell fades to adjacent face", single.faceTint(wall, normal, axisU, axisV, 1, 1) == 0xBFBFFF
                && single.faceTint(right, normal, axisU, axisV, 0, 1) == 0xBFBFFF);
        check("unlit tint is neutral", field.faceTint(new Cell(40, 0, 0), normal, axisU, axisV, 0, 0) == 0xFFFFFF);
    }

    private static void check(String name, boolean result) {
        if (!result) throw new AssertionError(name);
    }
}
