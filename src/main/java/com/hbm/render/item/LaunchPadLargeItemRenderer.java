package com.hbm.render.item;

import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Предмет большой пусковой площадки в инвентаре: платформа и подъёмник Atlas.
 *
 * <p>Модель — 9×9 блоков, поэтому масштаб примерно втрое меньше, чем у обычной площадки:
 * иначе она не помещается в слот и вылезает за рамку GUI.
 */
public class LaunchPadLargeItemRenderer extends BlockEntityWithoutLevelRenderer {

    public LaunchPadLargeItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                             PoseStack poseStack, @NotNull MultiBufferSource buffer,
                             int packedLight, int packedOverlay) {

        poseStack.pushPose();

        switch (context) {
            case GUI -> {
                poseStack.translate(0.5, 0.35, 0.5);
                poseStack.scale(0.067F, 0.067F, 0.067F);
                poseStack.mulPose(Axis.XP.rotationDegrees(20));
                poseStack.mulPose(Axis.YP.rotationDegrees(45));
            }
            case GROUND -> {
                poseStack.translate(0.5, 0.1, 0.5);
                poseStack.scale(0.17F, 0.17F, 0.17F);
            }
            case FIXED -> {
                poseStack.translate(0.5, 0.25, 0.5);
                poseStack.scale(0.17F, 0.17F, 0.17F);
                poseStack.mulPose(Axis.YP.rotationDegrees(90));
            }
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                poseStack.translate(0.5, 0.15, 0.5);
                poseStack.scale(0.17F, 0.17F, 0.17F);
            }
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                poseStack.translate(0.5, 0.2, 0.5);
                poseStack.scale(0.13F, 0.13F, 0.13F);
            }
            default -> {
                poseStack.translate(0.5, 0.15, 0.5);
                poseStack.scale(0.17F, 0.17F, 0.17F);
            }
        }

        // В 1.7.10 предмет разворачивался на 90°: площадка смотрит «в камеру», а не боком.
        poseStack.mulPose(Axis.YP.rotationDegrees(90));

        VertexConsumer padConsumer = buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.launch_pad_large_tex));
        HBMResourceManager.launch_pad_large.renderPart(poseStack, padConsumer, "Pad", packedLight, packedOverlay);

        VertexConsumer erectorConsumer = buffer.getBuffer(
                RenderType.entityCutout(HBMResourceManager.launch_pad_large_erector_atlas_tex));
        HBMResourceManager.launch_pad_large.renderPart(poseStack, erectorConsumer, "Atlas_Pad", packedLight, packedOverlay);
        HBMResourceManager.launch_pad_large.renderPart(poseStack, erectorConsumer, "Atlas_Erector", packedLight, packedOverlay);
        HBMResourceManager.launch_pad_large.renderPart(poseStack, erectorConsumer, "Atlas_Pivot", packedLight, packedOverlay);

        poseStack.popPose();
    }
}
