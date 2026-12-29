package com.hbm.render.item;

import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ExposureChamberItemRenderer extends BlockEntityWithoutLevelRenderer {
    public ExposureChamberItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }
    @Override public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        if(context == ItemDisplayContext.GUI) {
            pose.translate(.5,.175,.5);
            pose.mulPose(Axis.XP.rotationDegrees(30));
            pose.mulPose(Axis.YP.rotationDegrees(45));
            pose.translate(0,1.5/16,0);
            pose.scale(3F/16,3F/16,3F/16);
        } else {
            pose.translate(.5,.25,.5);
            if(context != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND && context != ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                pose.mulPose(Axis.YP.rotationDegrees(90));
            float scale=context == ItemDisplayContext.GROUND ? .375F : .25F;
            pose.scale(scale,scale,scale);
        }
        pose.translate(1.5,0,0);
        pose.mulPose(Axis.YP.rotationDegrees(90));
        pose.scale(.5F,.5F,.5F);
        HBMResourceManager.exposure_chamber.renderAll(pose,buffer,HBMResourceManager.exposure_chamber_tex,light,overlay);
        pose.popPose();
    }
}
