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

/** Fracking tower inventory renderer. */
public class FrackingTowerItemRenderer extends BlockEntityWithoutLevelRenderer {
    public FrackingTowerItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.08, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        float scale = context == ItemDisplayContext.GUI ? 0.04F : 0.045F;
        pose.scale(scale, scale, scale);
        var model = HBMResourceManager.fracking_tower;
        var texture = HBMResourceManager.fracking_tower_tex;
        model.renderAll(pose, buffer, texture, light, overlay);
        pose.translate(0, 0.5, 0);
        for (String group : new String[]{"pX", "nX", "pZ", "nZ"})
            HBMResourceManager.fracking_pipe.renderPart(pose, buffer, group,
                    HBMResourceManager.fracking_pipe_tex, light, overlay);
        pose.popPose();
    }
}
