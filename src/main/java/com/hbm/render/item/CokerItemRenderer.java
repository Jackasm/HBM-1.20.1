package com.hbm.render.item;

import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class CokerItemRenderer extends BlockEntityWithoutLevelRenderer {
    public CokerItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.07, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        float scale = context == ItemDisplayContext.GUI ? 0.043F : 0.075F;
        pose.scale(scale, scale, scale);
        HBMResourceManager.coker.renderAll(pose,
                buffer.getBuffer(RenderType.entityCutoutNoCull(HBMResourceManager.coker_tex)), light, overlay);
        pose.popPose();
    }
}
