package com.hbm.render.block;

import com.hbm.blocks.network.FluidDuctBox;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.util.ColorUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public class RenderFluidDuctBox implements BlockEntityRenderer<TileEntityPipeBaseNT> {

    private static final float MIN = 0.125f;
    private static final float MAX = 0.875f;
    private static final float J_MIN = 0.0625f;
    private static final float J_MAX = 0.9375f;

    public RenderFluidDuctBox(BlockEntityRendererProvider.Context ignoredContext) {
    }

    @Override
    public void render(TileEntityPipeBaseNT tile, float partialTick, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        BlockPos pos = tile.getBlockPos();
        BlockState state = tile.getBlockState();
        Block block = state.getBlock();
        if (!(block instanceof FluidDuctBox duct)) return;

        boolean pX = duct.canConnectTo(level, pos, Direction.EAST, tile.getFluidType());
        boolean nX = duct.canConnectTo(level, pos, Direction.WEST, tile.getFluidType());
        boolean pY = duct.canConnectTo(level, pos, Direction.UP, tile.getFluidType());
        boolean nY = duct.canConnectTo(level, pos, Direction.DOWN, tile.getFluidType());
        boolean pZ = duct.canConnectTo(level, pos, Direction.SOUTH, tile.getFluidType());
        boolean nZ = duct.canConnectTo(level, pos, Direction.NORTH, tile.getFluidType());

        int mask = (pX ? 32 : 0) | (nX ? 16 : 0) | (pY ? 8 : 0) | (nY ? 4 : 0) | (pZ ? 2 : 0) | (nZ ? 1 : 0);
        int count = (pX ? 1 : 0) + (nX ? 1 : 0) + (pY ? 1 : 0) + (nY ? 1 : 0) + (pZ ? 1 : 0) + (nZ ? 1 : 0);

        int material = state.getValue(FluidDuctBox.MATERIAL);
        int meta = material * 5;
        float lower = MIN;
        float upper = MAX;
        float jLower = J_MIN;
        float jUpper = J_MAX;
        for (int i = 2; i < 13; i += 3) {
            if (meta > i) {
                lower += 0.0625f;
                upper -= 0.0625f;
                jLower += 0.0625f;
                jUpper -= 0.0625f;
            }
        }

        int color = 0xffffff;
        if (tile.getFluidType() != null) {
            color = tile.getFluidType().getColor();
            if (meta % 3 == 2) color = ColorUtil.lightenColor(color, 0.25);
        }

        ResourceLocation sideTex = duct.getStraightTexture(state);
        ResourceLocation endTex = duct.getEndTexture(state);

        RenderType sideLayer = RenderType.entityCutout(sideTex);
        RenderType endLayer = RenderType.entityCutout(endTex);

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);

        if (mask == 0) {
            drawJunction(poseStack, buffer, duct.getJunctionTexture(state), jLower, jUpper, material,
                    packedLight, packedOverlay, color);
        } else if ((mask & 0b001111) == 0 && count > 0) {
            // Прямая по оси X.
            drawCube(poseStack, buffer, sideLayer, endLayer,
                    0, lower, lower, 1, upper, upper,
                    packedLight, packedOverlay, color, Direction.Axis.X);
        } else if ((mask & 0b111100) == 0 && count > 0) {
            // Прямая по оси Z.
            drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, lower, 0, upper, upper, 1,
                    packedLight, packedOverlay, color, Direction.Axis.Z);
        } else if ((mask & 0b110011) == 0 && count > 0) {
            // Прямая по оси Y.
            drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, 0, lower, upper, 1, upper,
                    packedLight, packedOverlay, color, Direction.Axis.Y);
        } else if (count == 2) {
            // Угол – все грани sideTex (можно расширить специальными текстурами, но пока так)
            drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, lower, lower, upper, upper, upper,
                    packedLight, packedOverlay, color, null);
            if (nY) drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, 0, lower, upper, lower, upper,
                    packedLight, packedOverlay, color, null);
            if (pY) drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, upper, lower, upper, 1, upper,
                    packedLight, packedOverlay, color, null);
            if (nX) drawCube(poseStack, buffer, sideLayer, endLayer,
                    0, lower, lower, lower, upper, upper,
                    packedLight, packedOverlay, color, null);
            if (pX) drawCube(poseStack, buffer, sideLayer, endLayer,
                    upper, lower, lower, 1, upper, upper,
                    packedLight, packedOverlay, color, null);
            if (nZ) drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, lower, 0, upper, upper, lower,
                    packedLight, packedOverlay, color, null);
            if (pZ) drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, lower, upper, upper, upper, 1,
                    packedLight, packedOverlay, color, null);
        } else {
            // Junction housing uses the riveted texture; branches retain the straight texture.
            drawJunction(poseStack, buffer, duct.getJunctionTexture(state), jLower, jUpper, material,
                    packedLight, packedOverlay, color);
            if (nY) drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, 0, lower, upper, jLower, upper,
                    packedLight, packedOverlay, color, null);
            if (pY) drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, jUpper, lower, upper, 1, upper,
                    packedLight, packedOverlay, color, null);
            if (nX) drawCube(poseStack, buffer, sideLayer, endLayer,
                    0, lower, lower, jLower, upper, upper,
                    packedLight, packedOverlay, color, null);
            if (pX) drawCube(poseStack, buffer, sideLayer, endLayer,
                    jUpper, lower, lower, 1, upper, upper,
                    packedLight, packedOverlay, color, null);
            if (nZ) drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, lower, 0, upper, upper, jLower,
                    packedLight, packedOverlay, color, null);
            if (pZ) drawCube(poseStack, buffer, sideLayer, endLayer,
                    lower, lower, jUpper, upper, upper, 1,
                    packedLight, packedOverlay, color, null);
        }

        poseStack.popPose();
    }

    private void drawCube(PoseStack poseStack, MultiBufferSource buffer, RenderType sideLayer, RenderType endLayer,
                          float x1, float y1, float z1, float x2, float y2, float z2,
                          int light, int overlay, int color, Direction.Axis endAxis) {
        // У исходных текстур по два прозрачных столбца с каждого края.
        drawCube(poseStack, buffer, sideLayer, endLayer, x1, y1, z1, x2, y2, z2,
                light, overlay, color, endAxis, 2f / 16f, 14f / 16f, 0, 1);
    }

    private void drawJunction(PoseStack poseStack, MultiBufferSource buffer, ResourceLocation texture,
                              float lower, float upper, int material, int light, int overlay, int color) {
        RenderType layer = RenderType.entityCutout(texture);
        // У белого короба непрозрачная центральная область меньше, чем у остальных.
        float uvMin = material == 2 ? 5f / 16f : lower;
        float uvMax = material == 2 ? 11f / 16f : upper;
        drawCube(poseStack, buffer, layer, layer, lower, lower, lower, upper, upper, upper,
                light, overlay, color, null, uvMin, uvMax, uvMin, uvMax);
    }

    private void drawCube(PoseStack poseStack, MultiBufferSource buffer, RenderType sideLayer, RenderType endLayer,
                          float x1, float y1, float z1, float x2, float y2, float z2,
                          int light, int overlay, int color, Direction.Axis endAxis,
                          float uMin, float uMax, float vMin, float vMax) {
        float cx1 = x1 - 0.5f;
        float cy1 = y1 - 0.5f;
        float cz1 = z1 - 0.5f;
        float cx2 = x2 - 0.5f;
        float cy2 = y2 - 0.5f;
        float cz2 = z2 - 0.5f;

        Matrix4f matrix = poseStack.last().pose();

        // X- (west)
        VertexConsumer xNeg = buffer.getBuffer(endAxis == Direction.Axis.X ? endLayer : sideLayer);
        float xNegU0 = endAxis == Direction.Axis.X ? 0 : uMin, xNegU1 = endAxis == Direction.Axis.X ? 1 : uMax;
        vertex(matrix, xNeg, cx1, cy1, cz1, xNegU0, vMax, -1, 0, 0, light, overlay, color);
        vertex(matrix, xNeg, cx1, cy1, cz2, xNegU1, vMax, -1, 0, 0, light, overlay, color);
        vertex(matrix, xNeg, cx1, cy2, cz2, xNegU1, vMin, -1, 0, 0, light, overlay, color);
        vertex(matrix, xNeg, cx1, cy2, cz1, xNegU0, vMin, -1, 0, 0, light, overlay, color);

        // X+ (east)
        VertexConsumer xPos = buffer.getBuffer(endAxis == Direction.Axis.X ? endLayer : sideLayer);
        float xPosU0 = endAxis == Direction.Axis.X ? 0 : uMin, xPosU1 = endAxis == Direction.Axis.X ? 1 : uMax;
        vertex(matrix, xPos, cx2, cy1, cz1, xPosU0, vMax, 1, 0, 0, light, overlay, color);
        vertex(matrix, xPos, cx2, cy2, cz1, xPosU0, vMin, 1, 0, 0, light, overlay, color);
        vertex(matrix, xPos, cx2, cy2, cz2, xPosU1, vMin, 1, 0, 0, light, overlay, color);
        vertex(matrix, xPos, cx2, cy1, cz2, xPosU1, vMax, 1, 0, 0, light, overlay, color);

        // Y- (down)
        VertexConsumer yNeg = buffer.getBuffer(endAxis == Direction.Axis.Y ? endLayer : sideLayer);
        float yNegU0 = endAxis == Direction.Axis.Y ? 0 : uMin, yNegU1 = endAxis == Direction.Axis.Y ? 1 : uMax;
        vertex(matrix, yNeg, cx2, cy1, cz1, yNegU0, vMax, 0, -1, 0, light, overlay, color);
        vertex(matrix, yNeg, cx2, cy1, cz2, yNegU1, vMax, 0, -1, 0, light, overlay, color);
        vertex(matrix, yNeg, cx1, cy1, cz2, yNegU1, vMin, 0, -1, 0, light, overlay, color);
        vertex(matrix, yNeg, cx1, cy1, cz1, yNegU0, vMin, 0, -1, 0, light, overlay, color);

        // Y+ (up)
        VertexConsumer yPos = buffer.getBuffer(endAxis == Direction.Axis.Y ? endLayer : sideLayer);
        float yPosU0 = endAxis == Direction.Axis.Y ? 0 : uMin, yPosU1 = endAxis == Direction.Axis.Y ? 1 : uMax;
        vertex(matrix, yPos, cx1, cy2, cz1, yPosU0, vMax, 0, 1, 0, light, overlay, color);
        vertex(matrix, yPos, cx1, cy2, cz2, yPosU1, vMax, 0, 1, 0, light, overlay, color);
        vertex(matrix, yPos, cx2, cy2, cz2, yPosU1, vMin, 0, 1, 0, light, overlay, color);
        vertex(matrix, yPos, cx2, cy2, cz1, yPosU0, vMin, 0, 1, 0, light, overlay, color);

        // Z- (north)
        VertexConsumer zNeg = buffer.getBuffer(endAxis == Direction.Axis.Z ? endLayer : sideLayer);
        float zNegU0 = endAxis == Direction.Axis.Z ? 0 : uMin, zNegU1 = endAxis == Direction.Axis.Z ? 1 : uMax;
        vertex(matrix, zNeg, cx1, cy1, cz1, zNegU0, vMax, 0, 0, -1, light, overlay, color);
        vertex(matrix, zNeg, cx1, cy2, cz1, zNegU0, vMin, 0, 0, -1, light, overlay, color);
        vertex(matrix, zNeg, cx2, cy2, cz1, zNegU1, vMin, 0, 0, -1, light, overlay, color);
        vertex(matrix, zNeg, cx2, cy1, cz1, zNegU1, vMax, 0, 0, -1, light, overlay, color);

        // Z+ (south)
        VertexConsumer zPos = buffer.getBuffer(endAxis == Direction.Axis.Z ? endLayer : sideLayer);
        float zPosU0 = endAxis == Direction.Axis.Z ? 0 : uMin, zPosU1 = endAxis == Direction.Axis.Z ? 1 : uMax;
        vertex(matrix, zPos, cx2, cy1, cz2, zPosU0, vMax, 0, 0, 1, light, overlay, color);
        vertex(matrix, zPos, cx2, cy2, cz2, zPosU0, vMin, 0, 0, 1, light, overlay, color);
        vertex(matrix, zPos, cx1, cy2, cz2, zPosU1, vMin, 0, 0, 1, light, overlay, color);
        vertex(matrix, zPos, cx1, cy1, cz2, zPosU1, vMax, 0, 0, 1, light, overlay, color);
    }

    private void vertex(Matrix4f matrix, VertexConsumer consumer, float x, float y, float z,
                        float u, float v, float nx, float ny, float nz,
                        int light, int overlay, int color) {
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        consumer.vertex(matrix, x, y, z)
                .color(r, g, b, 255)
                .uv(u, v)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(nx, ny, nz)
                .endVertex();
    }
}