package com.hbm.render.tileentity;

import com.hbm.render.model.ZirnoxResources;
import com.hbm.tileentity.machine.TileEntityZirnox;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

import static com.hbm.blocks.BlockDummyable.FACING;

public final class RenderZirnox implements BlockEntityRenderer<TileEntityZirnox> {
    public RenderZirnox(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityZirnox tile, float partial, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        float angle = switch (tile.getBlockState().getValue(FACING)) {
            case EAST -> 0F;
            case SOUTH -> 90F;
            case WEST -> 180F;
            default -> 270F;
        };
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        ZirnoxResources.MODEL.renderAll(pose, buffer.getBuffer(
                RenderType.entityCutoutNoCull(ZirnoxResources.TEXTURE)), light, overlay);
        pose.popPose();
    }

    @Override public int getViewDistance() { return 256; }
    @Override public boolean shouldRenderOffScreen(TileEntityZirnox tile) { return true; }
}
