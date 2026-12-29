package com.hbm.render.item;

import com.hbm.render.tileentity.RenderSatLink;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** OBJ-представление спутниковой станции в инвентаре, руке и рамке. */
public class SatLinkItemRenderer extends BlockEntityWithoutLevelRenderer {
    public SatLinkItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                             @NotNull PoseStack pose, @NotNull MultiBufferSource buffer,
                             int light, int overlay) {
        pose.pushPose();
        float scale = context == ItemDisplayContext.GUI ? .1F : .09F;
        pose.translate(.5,.5,.5);
        if (context == ItemDisplayContext.GUI) {
            pose.mulPose(Axis.XP.rotationDegrees(25));
            pose.mulPose(Axis.YP.rotationDegrees(45));
        } else if (context != ItemDisplayContext.GROUND) {
            pose.mulPose(Axis.YP.rotationDegrees(45));
        }
        pose.scale(scale,scale,scale);
        pose.translate(0,-4,0);
        RenderSatLink.renderModel(pose,buffer,light,overlay,15F,-45F);
        pose.popPose();
    }
}
