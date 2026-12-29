package com.hbm.render.item;

import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class OrbusItemRenderer extends BlockEntityWithoutLevelRenderer {
    public OrbusItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
            MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        if (context == ItemDisplayContext.GUI) {
            // Original inventory transform: (8,10) pixels, -30 X, 45 Y,
            // inverted screen coordinates, translate -3 pixels and scale 2 pixels.
            pose.translate(0.5, 0.1, 0.5);
            pose.mulPose(Axis.XP.rotationDegrees(30));
            pose.mulPose(Axis.YP.rotationDegrees(45));
            pose.translate(0, 3.0 / 16.0, 0);
            pose.scale(2F / 16F, 2F / 16F, 2F / 16F);
        } else {
            pose.translate(0.5, 0.25, 0.5);
            if (context != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND &&
                    context != ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                pose.mulPose(Axis.YP.rotationDegrees(90));
            float scale = context == ItemDisplayContext.GROUND ? 0.375F : 0.25F;
            pose.scale(scale, scale, scale);
        }
        HBMResourceManager.orbus.renderAll(pose, buffer, HBMResourceManager.orbus_tex, light, overlay);
        pose.popPose();
    }
}
