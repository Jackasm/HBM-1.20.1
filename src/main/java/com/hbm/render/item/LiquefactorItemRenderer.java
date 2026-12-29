package com.hbm.render.item;

import com.hbm.render.tileentity.RenderLiquefactor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class LiquefactorItemRenderer extends BlockEntityWithoutLevelRenderer {
    public LiquefactorItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }
    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();

        pose.translate(0.5, 0.2, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        pose.scale(0.2F, 0.2F, 0.2F);
        RenderLiquefactor.renderModel(pose, buffer, light, overlay, 0, 0);
        pose.popPose();
    }
}
