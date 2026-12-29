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
public class MachinePrecAssItemRenderer extends BlockEntityWithoutLevelRenderer {
    public MachinePrecAssItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }
    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int light, int overlay) {
        poseStack.pushPose();
        switch (context) {
            case GUI:
                poseStack.translate(0.5, 0.2, 0.5);
                poseStack.scale(0.2f, 0.2f, 0.2f);
                poseStack.mulPose(Axis.XP.rotationDegrees(15));
                poseStack.mulPose(Axis.YP.rotationDegrees(45));
                break;
            case GROUND:
                poseStack.translate(0.5, 0.3, 0.5);
                poseStack.scale(0.5f, 0.5f, 0.5f);
                break;
            case FIXED:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.5f, 0.5f, 0.5f);
                break;
            case THIRD_PERSON_RIGHT_HAND:
            case THIRD_PERSON_LEFT_HAND:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.24f, 0.24f, 0.24f);
                poseStack.mulPose(Axis.YP.rotationDegrees(45));
                break;
            case FIRST_PERSON_RIGHT_HAND:
            case FIRST_PERSON_LEFT_HAND:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.24f, 0.24f, 0.24f);
                poseStack.mulPose(Axis.YP.rotationDegrees(45));
                break;
            default:
                poseStack.translate(0.5, 0.5, 0.5);
                poseStack.scale(0.5f, 0.5f, 0.5f);
        }
        var vertices = buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityCutout(HBMResourceManager.precass_tex));
        var model = HBMResourceManager.assembly_machine;
        model.renderPart(poseStack, vertices, "Base", light, overlay);
        model.renderPart(poseStack, vertices, "Frame", light, overlay);
        model.renderPart(poseStack, vertices, "Ring", light, overlay);
        model.renderPart(poseStack, vertices, "Ring2", light, overlay);
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(-90F * i));
            pivot(poseStack, 1.625, 0.9375, 45);
            model.renderPart(poseStack, vertices, "ArmLower1", light, overlay);
            pivot(poseStack, 2.375, 0.9375, -30);
            model.renderPart(poseStack, vertices, "ArmUpper1", light, overlay);
            pivot(poseStack, 2.375, 0.4375, 45);
            model.renderPart(poseStack, vertices, "Head1", light, overlay);
            model.renderPart(poseStack, vertices, "Spike1", light, overlay);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
    private static void pivot(PoseStack pose, double y, double z, float angle) {
        pose.translate(0, y, z);
        pose.mulPose(Axis.XP.rotationDegrees(angle));
        pose.translate(0, -y, -z);
    }
}
