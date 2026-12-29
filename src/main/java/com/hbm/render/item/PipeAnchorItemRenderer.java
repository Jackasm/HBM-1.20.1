package com.hbm.render.item;

import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Отображает только крепление; труба и кольцо относятся к установленной связи. */
public class PipeAnchorItemRenderer extends BlockEntityWithoutLevelRenderer {

    public PipeAnchorItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        var model = HBMResourceManager.getModel("models/network/pipe_anchor.obj");
        if (model == null) return;
        pose.pushPose();
        pose.translate(.5, .5, .5);
        float scale = switch (context) {
            case GUI -> .85f;
            case GROUND, FIXED -> .5f;
            default -> .65f;
        };
        pose.scale(scale, scale, scale);
        if (context == ItemDisplayContext.GUI) {
            pose.mulPose(Axis.XP.rotationDegrees(25));
            pose.mulPose(Axis.YP.rotationDegrees(45));
        }
        pose.translate(0, -.5, 0);
        model.renderPart(pose, buffer, "Anchor", com.hbm.render.block.RenderPipeAnchor.texture(net.minecraft.world.level.block.Block.byItem(stack.getItem())), light, overlay);
        pose.popPose();
    }
}
