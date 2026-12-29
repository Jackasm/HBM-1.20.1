package com.hbm.render.item;

import com.hbm.render.tileentity.RenderRadGen;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** OBJ-представление радиоизотопного генератора в инвентаре, руке и рамке. */
public class RadGenItemRenderer extends BlockEntityWithoutLevelRenderer {
    public RadGenItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                             @NotNull PoseStack pose, @NotNull MultiBufferSource buffer,
                             int light, int overlay) {
        pose.pushPose();
        float scale = context == ItemDisplayContext.GUI ? .15F : .14F;
        pose.translate(.55,.4,.5);
        if (context == ItemDisplayContext.GUI) {
            pose.mulPose(Axis.XP.rotationDegrees(25));
            pose.mulPose(Axis.YN.rotationDegrees(45));
        } else if (context != ItemDisplayContext.GROUND) {
            pose.mulPose(Axis.YP.rotationDegrees(45));
        }
        pose.scale(scale,scale,scale);
        pose.translate(0,-1.5,0);
        RenderRadGen.renderModel(pose,buffer,light,overlay,false);
        pose.popPose();
    }
}
