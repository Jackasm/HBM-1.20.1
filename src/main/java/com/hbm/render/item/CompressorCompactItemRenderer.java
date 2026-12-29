package com.hbm.render.item;

import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class CompressorCompactItemRenderer extends BlockEntityWithoutLevelRenderer {
    public CompressorCompactItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }
    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        if (context == ItemDisplayContext.GUI) {
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(17));
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(40));
        }
        float scale = (context == ItemDisplayContext.GROUND ? 0.55F : 0.95F) / 7F;
        pose.scale(scale, scale, scale);
        pose.translate(0, -1.5, 0);
        HBMResourceManager.compressor_compact.renderAll(pose, buffer, HBMResourceManager.compressor_compact_tex, light, overlay);
        pose.popPose();
    }
}
