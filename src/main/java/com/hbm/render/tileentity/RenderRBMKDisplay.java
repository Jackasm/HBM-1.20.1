package com.hbm.render.tileentity;

import com.hbm.blocks.machine.rbmk.RBMKMiniPanel;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKDisplay;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public final class RenderRBMKDisplay implements BlockEntityRenderer<TileEntityRBMKDisplay> {
    public RenderRBMKDisplay(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityRBMKDisplay display, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        face(pose, display.getBlockState().getValue(RBMKMiniPanel.FACING));
        var matrix = pose.last().pose();
        VertexConsumer vertices = buffer.getBuffer(RenderType.debugQuads());
        for (int i = 0; i < TileEntityRBMKDisplay.CELL_COUNT; i++) {
            int color = display.background(i);
            if (color == 0) continue;
            float x = (i % 7 + 0.5F) / 7;
            float y = 1 - (i / 7 + 0.5F) / 7;
            quad(vertices, matrix, x, y, 0.249F, 0.052F, color);
            int dot = display.indicator(i);
            if (dot != 0) quad(vertices, matrix, x, y, 0.247F, 0.027F, dot);
        }
        pose.popPose();
    }

    static void face(PoseStack pose, Direction direction) {
        pose.translate(0.5, 0, 0.5);
        float angle = switch (direction) {
            case EAST -> -90;
            case SOUTH -> 180;
            case WEST -> 90;
            default -> 0;
        };
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.translate(-0.5, 0, -0.5);
    }

    static void quad(VertexConsumer vertices, org.joml.Matrix4f matrix, float x, float y,
                             float z, float radius, int color) {
        int r = color >> 16 & 255;
        int g = color >> 8 & 255;
        int b = color & 255;
        vertices.vertex(matrix, x - radius, y - radius, z).color(r, g, b, 255).endVertex();
        vertices.vertex(matrix, x - radius, y + radius, z).color(r, g, b, 255).endVertex();
        vertices.vertex(matrix, x + radius, y + radius, z).color(r, g, b, 255).endVertex();
        vertices.vertex(matrix, x + radius, y - radius, z).color(r, g, b, 255).endVertex();
    }
}