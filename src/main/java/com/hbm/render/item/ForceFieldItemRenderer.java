package com.hbm.render.item;

import com.hbm.render.tileentity.RenderMachineForceField;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** OBJ-представление генератора силового поля в инвентаре, руке и рамке. */
public class ForceFieldItemRenderer extends BlockEntityWithoutLevelRenderer {
    public ForceFieldItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                             @NotNull PoseStack pose, @NotNull MultiBufferSource buffer,
                             int light, int overlay) {
        pose.pushPose();
        float scale = context == ItemDisplayContext.GUI ? .35F : .5F;
        pose.translate(.5,.4,.5);
        if (context == ItemDisplayContext.GUI) {
            pose.mulPose(Axis.XP.rotationDegrees(25));
            pose.mulPose(Axis.YP.rotationDegrees(45));
        } else if (context != ItemDisplayContext.GROUND) {
            pose.mulPose(Axis.YP.rotationDegrees(45));
        }
        pose.scale(scale,scale,scale);
        pose.translate(0,-.8,0);
        RenderMachineForceField.BASE.renderAll(pose,buffer,RenderMachineForceField.BASE_TEXTURE,light,overlay);
        pose.translate(0,1,0);
        RenderMachineForceField.TOP.renderAll(pose,buffer,RenderMachineForceField.TOP_TEXTURE,light,overlay);
        pose.popPose();
    }
}
