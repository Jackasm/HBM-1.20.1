package com.hbm.render.entity.item;

import com.hbm.blocks.network.BlockConveyor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemDisplayContext;

public final class RenderConveyorItem extends ItemEntityRenderer {
    private final ItemRenderer items;

    public RenderConveyorItem(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
        shadowRadius = 0;
    }

    @Override
    public void render(ItemEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        var pos = entity.blockPosition();
        if (!(entity.level().getBlockState(pos).getBlock() instanceof BlockConveyor belt) || belt.vertical()) {
            super.render(entity, yaw, partialTick, pose, buffer, light);
            return;
        }

        var stack = entity.getItem();
        var model = items.getModel(stack, entity.level(), null, entity.getId());
        double y = Mth.lerp((double) partialTick, entity.yOld, entity.getY());
        pose.pushPose();
        pose.translate(0, pos.getY() + BlockConveyor.SURFACE_HEIGHT - y + (model.isGui3d() ? 0.225 : 0.03125), 0);
        if (!model.isGui3d()) pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.scale(0.45F, 0.45F, 0.45F);
        items.render(stack, ItemDisplayContext.NONE, false, pose, buffer, light, OverlayTexture.NO_OVERLAY, model);
        pose.popPose();
    }
}
