package com.hbm.client.lighting;

import com.hbm.client.lighting.ColoredLightField.Cell;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class ColoredQuadLight {
    public static final int STRIDE = DefaultVertexFormat.BLOCK.getIntegerSize();

    private static final Cell X = new Cell(1, 0, 0);
    private static final Cell Y = new Cell(0, 1, 0);
    private static final Cell Z = new Cell(0, 0, 1);

    private ColoredQuadLight() {}

    public static int[] tints(ColoredLightField field, BlockPos pos, BakedQuad quad) {
        Direction direction = quad.getDirection();
        Direction.Axis axis = direction.getAxis();
        Cell block = new Cell(pos.getX(), pos.getY(), pos.getZ());
        Cell normal = new Cell(direction.getStepX(), direction.getStepY(), direction.getStepZ());
        Cell axisU = axis == Direction.Axis.X ? Y : X;
        Cell axisV = axis == Direction.Axis.Z ? Y : Z;
        int[] vertices = quad.getVertices();
        int[] tints = null;
        for (int i = 0; i < vertices.length / STRIDE; i++) {
            int offset = i * STRIDE;
            float u = Float.intBitsToFloat(vertices[offset + (axis == Direction.Axis.X ? 1 : 0)]);
            float v = Float.intBitsToFloat(vertices[offset + (axis == Direction.Axis.Z ? 1 : 2)]);
            int tint = field.faceTint(block, normal, axisU, axisV, u, v);
            if (tints == null && tint != 0xFFFFFF) {
                tints = new int[vertices.length / STRIDE];
                java.util.Arrays.fill(tints, 0, i, 0xFFFFFF);
            }
            if (tints != null) tints[i] = tint;
        }
        return tints;
    }

    public static int applyTint(int abgr, int tint) {
        int red = ((abgr & 255) * (tint & 255) + 127) / 255;
        int green = (((abgr >>> 8) & 255) * ((tint >>> 8) & 255) + 127) / 255;
        int blue = (((abgr >>> 16) & 255) * ((tint >>> 16) & 255) + 127) / 255;
        return (abgr & 0xFF000000) | (blue << 16) | (green << 8) | red;
    }
}
