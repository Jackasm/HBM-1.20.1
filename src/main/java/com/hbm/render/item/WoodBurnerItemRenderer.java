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


public class WoodBurnerItemRenderer extends BlockEntityWithoutLevelRenderer {
    public WoodBurnerItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.6, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        float scale = context == ItemDisplayContext.GUI ? 0.27F : 0.25F;
        pose.scale(scale, scale, scale);
        pose.mulPose(Axis.YP.rotationDegrees(90));
        // Центр исходной модели по высоте — 1.96875 блока.
        pose.translate(0,-1.96875,0);
        var model = HBMResourceManager.wood_burner;
        var texture = HBMResourceManager.wood_burner_tex;
        model.renderAll(pose, buffer, texture, light, overlay);
        pose.popPose();
    }
}
