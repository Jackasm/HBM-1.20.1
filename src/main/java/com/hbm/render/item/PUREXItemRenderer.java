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

/** PUREX inventory renderer: all four original OBJ groups remain visible. */
public class PUREXItemRenderer extends BlockEntityWithoutLevelRenderer {
    public PUREXItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.2, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        float scale = context == ItemDisplayContext.GUI ? 0.13F : 0.20F;
        pose.scale(scale, scale, scale);
        var model = HBMResourceManager.purex;
        var texture = HBMResourceManager.purex_tex;
        for (String group : new String[]{"Base", "Frame", "Fan", "Pump"}) {
            model.renderPart(pose, buffer, group, texture, light, overlay);
        }
        pose.popPose();
    }
}
