package com.hbm.render.item;

import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Отдельный масштаб для ячейки, рук, рамки и выброшенного предмета. */
public class MachineChemicalFactoryItemRenderer extends BlockEntityWithoutLevelRenderer {
    public MachineChemicalFactoryItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }
    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int light, int overlay) {
        poseStack.pushPose();
        switch (context) {
            case GUI:
                poseStack.translate(0.5, 0.2, 0.5);
                poseStack.scale(0.14f, 0.14f, 0.14f);
                poseStack.mulPose(Axis.XP.rotationDegrees(15));
                poseStack.mulPose(Axis.YP.rotationDegrees(45));
                break;
            case GROUND:
                poseStack.translate(0.5, 0.3, 0.5);
                poseStack.scale(0.375f, 0.375f, 0.375f);
                break;
            case FIXED:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.375f, 0.375f, 0.375f);
                break;
            case THIRD_PERSON_RIGHT_HAND:
            case THIRD_PERSON_LEFT_HAND:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.18f, 0.18f, 0.18f);
                poseStack.mulPose(Axis.YP.rotationDegrees(45));
                break;
            case FIRST_PERSON_RIGHT_HAND:
            case FIRST_PERSON_LEFT_HAND:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.18f, 0.18f, 0.18f);
                poseStack.mulPose(Axis.YP.rotationDegrees(45));
                break;
            default:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.375f, 0.375f, 0.375f);
        }
        HBMResourceManager.chemical_factory.renderPart(poseStack, buffer, "Base",
                HBMResourceManager.chemical_factory_tex, light, overlay);

        HBMResourceManager.chemical_factory.renderPart(poseStack, buffer, "Frame",
                HBMResourceManager.chemical_factory_tex, light, overlay);
        poseStack.popPose();
    }
}
