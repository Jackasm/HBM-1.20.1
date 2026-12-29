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


public class MiningLaserItemRenderer extends BlockEntityWithoutLevelRenderer {
    public MiningLaserItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.3, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        float scale = context == ItemDisplayContext.GUI ? 0.2F : 0.30F;
        pose.scale(scale, scale, scale);
        var model = HBMResourceManager.mining_laser;
        model.renderPart(pose, buffer, "Base", HBMResourceManager.mining_laser_base_tex, light, overlay);
        model.renderPart(pose, buffer, "Pivot", HBMResourceManager.mining_laser_pivot_tex, light, overlay);
        pose.translate(0, -1, 0.75);
        pose.mulPose(Axis.XP.rotationDegrees(90));
        model.renderPart(pose, buffer, "Laser", HBMResourceManager.mining_laser_laser_tex, light, overlay);
        pose.popPose();
    }
}
