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

/** SAL-9000 inventory renderer. */
public class SuperComputerItemRenderer extends BlockEntityWithoutLevelRenderer {
    public SuperComputerItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.4, 0.3, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        float scale = context == ItemDisplayContext.GUI ? 0.08F : 0.12F;
        pose.scale(scale, scale, scale);
        var model = HBMResourceManager.supercomputer;
        var texture = HBMResourceManager.supercomputer_tex;
        for (String group : new String[]{"Computer"}) {
            model.renderPart(pose, buffer, group, texture, light, overlay);
        }
        pose.popPose();
    }
}
