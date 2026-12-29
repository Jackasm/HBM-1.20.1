package com.hbm.render.util;

import com.hbm.util.RefStrings;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Random;

import static com.hbm.util.ResLocation.ResLocation;

public class BeamPronter {
    public static final ResourceLocation WHITE_TEXTURE = ResLocation(RefStrings.MODID, "textures/item/weapon/smoke_white.png");

    public enum EnumWaveType {
        RANDOM, SPIRAL
    }

    public enum EnumBeamType {
        SOLID, LINE
    }

    private static final RenderStateShard.TransparencyStateShard ADDITIVE =
            new RenderStateShard.TransparencyStateShard("hbm_beam_additive", () -> {
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            }, () -> {
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
            });
    private static final RenderType LINE = RenderType.create("hbm_beam_line",
            DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 256, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getRendertypeLinesShader))
                    .setCullState(new RenderStateShard.CullStateShard(false))
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                    .createCompositeState(false));
    private static final RenderType SOLID = createSolidType(false);
    private static final RenderType SOLID_WITH_DEPTH = createSolidType(true);

    private static RenderType createSolidType(boolean writeDepth) {
        return RenderType.create(writeDepth ? "hbm_beam_depth" : "hbm_beam",
                DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(ADDITIVE)
                        .setCullState(new RenderStateShard.CullStateShard(false))
                        .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, writeDepth))
                        .createCompositeState(false));
    }

    public static void prontBeamwithDepth(PoseStack poseStack, MultiBufferSource bufferSource, Vec3 skeleton, EnumWaveType wave, EnumBeamType beam, int outerColor, int innerColor, int start, int segments, float size, int layers, float thickness) {
        prontBeam(poseStack, bufferSource, skeleton, wave, beam, outerColor, innerColor, start, segments, size, layers, thickness, beam == EnumBeamType.SOLID ? SOLID_WITH_DEPTH : RenderType.lines());
    }

    public static void prontBeam(PoseStack poseStack, MultiBufferSource bufferSource, Vec3 skeleton, EnumWaveType wave, EnumBeamType beam, int outerColor, int innerColor, int start, int segments, float size, int layers, float thickness) {
        prontBeam(poseStack, bufferSource, skeleton, wave, beam, outerColor, innerColor, start, segments, size, layers, thickness, beam == EnumBeamType.SOLID ? SOLID : LINE);
    }

    private static void prontBeam(PoseStack poseStack, MultiBufferSource bufferSource, Vec3 skeleton, EnumWaveType wave, EnumBeamType beam, int outerColor, int innerColor, int start, int segments, float size, int layers, float thickness, RenderType renderType) {
        if (skeleton.lengthSqr() == 0 || segments <= 0) return;
        poseStack.pushPose();

        float yaw = (float) (Math.atan2(skeleton.x, skeleton.z) * 180F / Math.PI);
        float horizontal = Mth.sqrt((float) (skeleton.x * skeleton.x + skeleton.z * skeleton.z));
        float pitch = (float) (Math.atan2(skeleton.y, horizontal) * 180F / Math.PI);
        poseStack.mulPose(Axis.YP.rotationDegrees(180 + yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch - 90));

        VertexConsumer consumer = bufferSource.getBuffer(renderType);
        Random rand = new Random(start);
        double length = skeleton.length();
        double segLength = length / segments;
        double lastX = 0;
        double lastY = 0;
        double lastZ = 0;

        Matrix4f lastPose = poseStack.last().pose();

        for(int i = 0; i <= segments; i++) {

            Vec3 spinner = new Vec3(size, 0, 0);

            if(wave == EnumWaveType.SPIRAL) {
                spinner = spinner.yRot((float) Math.PI * (float) start / 180F);
                spinner = spinner.yRot((float) Math.PI * 45F / 180F * i);
            } else if(wave == EnumWaveType.RANDOM) {
                spinner = spinner.yRot((float) Math.PI * 2 * rand.nextFloat());
                spinner = spinner.yRot((float) Math.PI * 2 * rand.nextFloat());
            }

            double pX = spinner.x;
            double pY = segLength * i;
            double pZ = spinner.z;

            if (beam == EnumBeamType.LINE && i > 0) {
                drawLine(consumer, poseStack.last(), lastX, lastY, lastZ, pX, pY, pZ, outerColor);
            }
            if(beam == EnumBeamType.SOLID && i > 0) {
                float radius = thickness / layers;

                for(int j = 1; j <= layers; j++) {
                    float inter = layers == 1 ? 0 : (float) (j - 1) / (layers - 1);

                    int r1 = ((outerColor >> 16) & 0xFF);
                    int g1 = ((outerColor >> 8) & 0xFF);
                    int b1 = (outerColor & 0xFF);

                    int r2 = ((innerColor >> 16) & 0xFF);
                    int g2 = ((innerColor >> 8) & 0xFF);
                    int b2 = (innerColor & 0xFF);

                    int r = (int)(r1 + (r2 - r1) * inter);
                    int g = (int)(g1 + (g2 - g1) * inter);
                    int b = (int)(b1 + (b2 - b1) * inter);

                    // Рисуем квады со всех четырёх сторон
                    // Сторона +X
                    drawQuad(consumer, lastPose,
                            lastX + (radius * j), lastY, lastZ + (radius * j),
                            lastX + (radius * j), lastY, lastZ - (radius * j),
                            pX + (radius * j), pY, pZ - (radius * j),
                            pX + (radius * j), pY, pZ + (radius * j),
                            r, g, b);

                    // Сторона -X
                    drawQuad(consumer, lastPose,
                            lastX - (radius * j), lastY, lastZ - (radius * j),
                            lastX - (radius * j), lastY, lastZ + (radius * j),
                            pX - (radius * j), pY, pZ + (radius * j),
                            pX - (radius * j), pY, pZ - (radius * j),
                            r, g, b);

                    // Сторона +Z
                    drawQuad(consumer, lastPose,
                            lastX + (radius * j), lastY, lastZ + (radius * j),
                            lastX - (radius * j), lastY, lastZ + (radius * j),
                            pX - (radius * j), pY, pZ + (radius * j),
                            pX + (radius * j), pY, pZ + (radius * j),
                            r, g, b);

                    // Сторона -Z
                    drawQuad(consumer, lastPose,
                            lastX - (radius * j), lastY, lastZ - (radius * j),
                            lastX + (radius * j), lastY, lastZ - (radius * j),
                            pX + (radius * j), pY, pZ - (radius * j),
                            pX - (radius * j), pY, pZ - (radius * j),
                            r, g, b);
                }
            }

            lastX = pX;
            lastY = pY;
            lastZ = pZ;
        }

        if (beam == EnumBeamType.LINE) {
            drawLine(consumer, poseStack.last(), 0, 0, 0, 0, length, 0, innerColor);
        }
        poseStack.popPose();
    }

    private static void drawLine(VertexConsumer consumer, PoseStack.Pose pose,
                                 double x1, double y1, double z1, double x2, double y2, double z2, int color) {
        Vec3 direction = new Vec3(x2 - x1, y2 - y1, z2 - z1).normalize();
        int opaqueColor = color | 0xFF000000;
        consumer.vertex(pose.pose(), (float) x1, (float) y1, (float) z1).color(opaqueColor)
                .normal(pose.normal(), (float) direction.x, (float) direction.y, (float) direction.z).endVertex();
        consumer.vertex(pose.pose(), (float) x2, (float) y2, (float) z2).color(opaqueColor)
                .normal(pose.normal(), (float) direction.x, (float) direction.y, (float) direction.z).endVertex();
    }

    private static void drawQuad(VertexConsumer consumer, Matrix4f pose,
                                 double x1, double y1, double z1,
                                 double x2, double y2, double z2,
                                 double x3, double y3, double z3,
                                 double x4, double y4, double z4,
                                 int r, int g, int b) {
        consumer.vertex(pose, (float) x1, (float) y1, (float) z1).color(r, g, b, 255).endVertex();
        consumer.vertex(pose, (float) x2, (float) y2, (float) z2).color(r, g, b, 255).endVertex();
        consumer.vertex(pose, (float) x3, (float) y3, (float) z3).color(r, g, b, 255).endVertex();
        consumer.vertex(pose, (float) x4, (float) y4, (float) z4).color(r, g, b, 255).endVertex();
    }
}
