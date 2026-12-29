package com.hbm.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class CraneRouterItemRenderer  extends BlockEntityWithoutLevelRenderer {
    public CraneRouterItemRenderer() {super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());}

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack pose,
                             @NotNull MultiBufferSource buffer, int light, int overlay) {
        VertexConsumer base = buffer.getBuffer(RenderType.entityCutout(ResLocation.ResLocation("textures/block/crane_in.png")));


        switch (context) {
            case GUI -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.mulPose(Axis.XP.rotationDegrees(25));
                pose.mulPose(Axis.YP.rotationDegrees(-45));
                pose.scale(0.6f, 0.6f, 0.6f);
                pose.translate(-0.5, -0.5, -0.5);
            }

            case GROUND -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.4f, 0.4f, 0.4f);
                pose.translate(-0.5, -0.5, -0.5);
            }

            case FIXED -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.75f, 0.75f, 0.75f);
                pose.translate(-0.5, -0.5, -0.5);
            }

            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(45));
                pose.scale(0.4f, 0.4f, 0.4f);
                pose.translate(-0.5, -0.5, -0.5);
            }

            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(45));
                pose.scale(0.4f, 0.4f, 0.4f);
                pose.translate(-0.5, -0.5, -0.5);
            }

            case HEAD -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.65f, 0.65f, 0.65f);
                pose.translate(-0.5, -0.5, -0.5);
            }

            default -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(1.0f, 1.0f, 1.0f);
                pose.translate(-0.5, -0.5, -0.5);
            }
        }

        for (Direction face : Direction.values()) {
            quad(pose, base, face, light, overlay);
        }

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(
                ResLocation.ResLocation("textures/block/crane_router_overlay.png")));
        pose.pushPose();




        int[][] colors = {
                {255, 0, 0}, {255, 128, 0}, {255, 255, 0},
                {0, 255, 0}, {0, 128, 255}, {128, 0, 255}
        };
        for (Direction face : Direction.values()) {
            int[] rgb = colors[face.get3DDataValue()];
            quad(pose, consumer, face, light, overlay, rgb[0], rgb[1], rgb[2]);
        }
        pose.popPose();
    }

    protected static void quad(
            PoseStack pose,
            VertexConsumer consumer,
            Direction face,
            int light,
            int overlay,
            int red,
            int green,
            int blue
    ) {
        quad(pose, consumer, face, light, overlay,
                red, green, blue, 0);
    }

    protected static void quad(
            PoseStack pose,
            VertexConsumer consumer,
            Direction face,
            int light,
            int overlay
    ) {
        quad(pose, consumer, face, light, overlay, 0);
    }

    protected static void quad(
            PoseStack pose,
            VertexConsumer consumer,
            Direction face,
            int light,
            int overlay,
            int uvRotation
    ) {
        quad(pose, consumer, face, light, overlay,
                255, 255, 255, uvRotation);
    }

    protected static void quad(
            PoseStack pose,
            VertexConsumer consumer,
            Direction face,
            int light,
            int overlay,
            int red,
            int green,
            int blue,
            int uvRotation
    ) {
        float[][] corners = switch (face) {
            case DOWN -> new float[][]{
                    {0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}
            };
            case UP -> new float[][]{
                    {0, 1, 1}, {1, 1, 1}, {1, 1, 0}, {0, 1, 0}
            };
            case NORTH -> new float[][]{
                    {1, 1, 0}, {1, 0, 0}, {0, 0, 0}, {0, 1, 0}
            };
            case SOUTH -> new float[][]{
                    {0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}
            };
            case WEST -> new float[][]{
                    {0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 1}
            };
            case EAST -> new float[][]{
                    {1, 1, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}
            };
        };

        float[][] uvs = {
                {0, 0},
                {0, 1},
                {1, 1},
                {1, 0}
        };

        PoseStack.Pose last = pose.last();

        for (int i = 0; i < 4; i++) {
            int uvIndex = (i + uvRotation) % 4;

            consumer.vertex(
                            last.pose(),
                            corners[i][0],
                            corners[i][1],
                            corners[i][2]
                    )
                    .color(red, green, blue, 255)
                    .uv(uvs[uvIndex][0], uvs[uvIndex][1])
                    .overlayCoords(overlay)
                    .uv2(light)
                    .normal(
                            last.normal(),
                            face.getStepX(),
                            face.getStepY(),
                            face.getStepZ()
                    )
                    .endVertex();
        }
    }
}
