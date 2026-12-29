package com.hbm.render.item;

import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class CraneSplitterItemRenderer extends BlockEntityWithoutLevelRenderer {
    public CraneSplitterItemRenderer() {super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());}

    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/splitter.obj"));

    private static ResourceLocation texture(String name) {
        return ResLocation.ResLocation("textures/block/crane_splitter_" + name + ".png");
    }

    private static void part(PoseStack pose, MultiBufferSource buffer, String group,
                             String texture, int light, int overlay) {
        MODEL.renderPart(pose, buffer, group, texture(texture), light, overlay);
    }

    private static void half(PoseStack pose, MultiBufferSource buffer, boolean left, int light, int overlay) {
        part(pose, buffer, "Top", left ? "top_left" : "top_right", light, overlay);
        part(pose, buffer, "Bottom", left ? "top_right" : "top_left", light, overlay);
        if (left) part(pose, buffer, "Left", "left", light, overlay);
        else part(pose, buffer, "Right", "right", light, overlay);
        part(pose, buffer, "Back", left ? "back_left" : "back_right", light, overlay);
        part(pose, buffer, "Front", left ? "front_left" : "front_right", light, overlay);
        part(pose, buffer, "Inner", "inner", light, overlay);
        for (String group : new String[]{"InnerLeft", "InnerRight", "InnerTop"}) {
            part(pose, buffer, group, "inner_side", light, overlay);
        }
        part(pose, buffer, "InnerBottom", "belt", light, overlay);
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack pose,
                             @NotNull MultiBufferSource buffer, int light, int overlay) {

        pose.pushPose();

        switch (context) {
            case GUI -> {
                pose.translate(0.6, 0.3, 0.5);
                pose.scale(0.5f, 0.5f, 0.5f);
                pose.mulPose(Axis.XP.rotationDegrees(15));
                pose.mulPose(Axis.YP.rotationDegrees(-115));
            }
            case GROUND -> {
                pose.translate(0.5, 0.25, 0.5);
                pose.scale(0.5f, 0.5f, 0.5f);
            }
            case FIXED -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.5f, 0.5f, 0.5f);
            }
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.4f, 0.4f, 0.4f);
            }
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.35f, 0.35f, 0.35f);
                pose.mulPose(Axis.YP.rotationDegrees(180));
            }
            default -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.5f, 0.5f, 0.5f);
            }
        }

        pose.pushPose();
        pose.mulPose(Axis.YN.rotationDegrees(90));
        half(pose, buffer, true, light, overlay);
        pose.popPose();

        pose.translate(1, 0, 0);

        pose.pushPose();
        pose.mulPose(Axis.YN.rotationDegrees(90));
        half(pose, buffer, false, light, overlay);
        pose.popPose();

        pose.popPose();
    }

}
