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

/** Предмет электролизёра: собранная OBJ-модель, как в 1.7.10 inventory-рендере. */
public class ElectrolyserItemRenderer extends BlockEntityWithoutLevelRenderer {

    public ElectrolyserItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack pose,
                             @NotNull MultiBufferSource buffer, int light, int overlay) {
        if (HBMResourceManager.electrolyser == null) return;

        pose.pushPose();
        pose.translate(0.45, 0.2, 0.5);
        pose.scale(0.08F, 0.08F, 0.08F);
        pose.mulPose(Axis.XP.rotationDegrees(15F));
        pose.mulPose(Axis.YP.rotationDegrees(45F));
        HBMResourceManager.electrolyser.renderAll(pose, buffer, HBMResourceManager.electrolyser_tex, light, overlay);
        pose.popPose();
    }
}
