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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Static cube preview for the six directional cranes; no BlockEntity or direction state needed. */
public class CraneDirectionalItemRenderer extends BlockEntityWithoutLevelRenderer {
    public enum Kind { UNBOXER, BOXER, ROUTER, GRABBER, INSERTER, EXTRACTOR }

    private final Kind kind;

    public CraneDirectionalItemRenderer(Kind kind) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.kind = kind;
    }

    private String faceTexture(Direction face) {
        return switch (face) {
            case UP -> switch (kind) {
                case UNBOXER -> "crane_unboxer_top";
                case BOXER -> "crane_boxer_top";
                case ROUTER -> "crane_in";
                case GRABBER -> "crane_grabber_top";
                case INSERTER -> "crane_in_top";
                case EXTRACTOR -> "crane_out_top";
            };
            case DOWN -> "crane_top";
            case NORTH -> switch (kind) {
                case GRABBER -> "crane_side_pull";
                case EXTRACTOR -> "crane_side_out";
                default -> "crane_side_in";
            };
            case SOUTH -> switch (kind) {
                case BOXER, UNBOXER -> "crane_side_box";
                case EXTRACTOR -> "crane_side_in";
                default -> "crane_side_out";
            };
            default -> "crane_side";
        };
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                             @NotNull PoseStack pose, @NotNull MultiBufferSource buffer,
                             int light, int overlay) {
        pose.pushPose();
        switch (context) {
            case GUI -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.65f, 0.65f, 0.65f);
                pose.mulPose(Axis.XP.rotationDegrees(25));
                pose.mulPose(Axis.YP.rotationDegrees(-135));
                pose.translate(-0.5, -0.5, -0.5);
            }
            case GROUND -> {
                pose.translate(0.5, 0.2, 0.5);
                pose.scale(0.5f, 0.5f, 0.5f);
                pose.translate(-0.5, -0.5, -0.5);
            }
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND,
                 THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.55f, 0.55f, 0.55f);
                pose.translate(-0.5, -0.5, -0.5);
            }
            default -> {}
        }
        for (Direction face : Direction.values()) {
            ResourceLocation texture = ResLocation.ResLocation("textures/block/" + faceTexture(face) + ".png");
            drawFace(pose, buffer.getBuffer(RenderType.entityCutout(texture)), face, light, overlay,
                    face == Direction.UP ? 3 : 0);
        }
        pose.popPose();
    }

    private static void drawFace(PoseStack pose, VertexConsumer consumer, Direction face, int light, int overlay,
                                 int uvRotation) {
        float[][] corners = switch (face) {
            case DOWN -> new float[][]{{0,0,0},{1,0,0},{1,0,1},{0,0,1}};
            case UP -> new float[][]{{0,1,1},{1,1,1},{1,1,0},{0,1,0}};
            case NORTH -> new float[][]{{1,1,0},{1,0,0},{0,0,0},{0,1,0}};
            case SOUTH -> new float[][]{{0,1,1},{0,0,1},{1,0,1},{1,1,1}};
            case WEST -> new float[][]{{0,1,0},{0,0,0},{0,0,1},{0,1,1}};
            case EAST -> new float[][]{{1,1,1},{1,0,1},{1,0,0},{1,1,0}};
        };
        float[][] uvs = {{0,0},{0,1},{1,1},{1,0}};
        PoseStack.Pose current = pose.last();
        for (int i = 0; i < 4; i++) {
            consumer.vertex(current.pose(), corners[i][0], corners[i][1], corners[i][2])
                    .color(255, 255, 255, 255)
                    .uv(uvs[(i + uvRotation) % 4][0], uvs[(i + uvRotation) % 4][1])
                    .overlayCoords(overlay)
                    .uv2(light)
                    .normal(current.normal(), face.getStepX(), face.getStepY(), face.getStepZ())
                    .endVertex();
        }
    }
}
