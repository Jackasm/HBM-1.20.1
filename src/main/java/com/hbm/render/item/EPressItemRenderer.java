package com.hbm.render.item;

import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class EPressItemRenderer extends BlockEntityWithoutLevelRenderer {

        public EPressItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                             @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer,
                             int packedLight, int packedOverlay) {

        HFRWavefrontObject BODY = HBMResourceManager.epress_body;
        HFRWavefrontObject HEAD = HBMResourceManager.epress_head;

        poseStack.pushPose();

        switch (context) {
            case GUI:
                poseStack.translate(0.5, 0.1, 0.5);
                poseStack.scale(0.28f, 0.28f, 0.28f);
                poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(15));
                poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-45));
                break;
            case GROUND:
                poseStack.translate(0.5, 0, 0.5);
                poseStack.scale(0.5f, 0.5f, 0.5f);
                break;
            case FIXED:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.5f, 0.5f, 0.5f);
                break;
            case THIRD_PERSON_RIGHT_HAND:
            case THIRD_PERSON_LEFT_HAND:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.4f, 0.4f, 0.4f);
                break;
            case FIRST_PERSON_RIGHT_HAND:
            case FIRST_PERSON_LEFT_HAND:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.35f, 0.35f, 0.35f);
                poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(45));
                break;
            default:
                poseStack.translate(0.5, 0, 0.5);
                poseStack.scale(0.75f, 0.75f, 0.75f);
        }

        ResourceLocation BODY_TEX = HBMResourceManager.epress_body_tex;
        ResourceLocation HEAD_TEX = HBMResourceManager.epress_head_tex;

        // Предмет показывает и корпус, и поднятую головку, как в оригинале.
        BODY.renderAll(poseStack, buffer,
                BODY_TEX,
                packedLight, packedOverlay);
        poseStack.pushPose();
        poseStack.translate(0, 1.5, 0);
        HEAD.renderAll(poseStack, buffer,
                HEAD_TEX,
                packedLight, packedOverlay);
        poseStack.popPose();

        poseStack.popPose();
    }
}
