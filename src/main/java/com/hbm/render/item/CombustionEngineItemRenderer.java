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


public class CombustionEngineItemRenderer extends BlockEntityWithoutLevelRenderer {
    public CombustionEngineItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.35, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        float scale = context == ItemDisplayContext.GUI ? 2.75F / 16F : 0.25F;
        pose.scale(scale, scale, scale);
        pose.mulPose(Axis.YP.rotationDegrees(90));
        pose.translate(0,0,2.75);
        var model = HBMResourceManager.combustion_engine;
        var texture = HBMResourceManager.combustion_engine_tex;
        model.renderAll(pose, buffer, texture, light, overlay);
        pose.popPose();
    }
}
