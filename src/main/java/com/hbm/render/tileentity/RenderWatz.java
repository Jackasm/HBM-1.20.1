package com.hbm.render.tileentity;

import com.hbm.render.model.WatzResources;
import com.hbm.tileentity.machine.TileEntityWatz;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public final class RenderWatz implements BlockEntityRenderer<TileEntityWatz> {
    public RenderWatz(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityWatz tile, float partial, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        WatzResources.MODEL.renderAll(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(WatzResources.TEXTURE)), light, overlay);
        pose.popPose();
    }

    @Override public int getViewDistance() { return 256; }
    @Override public boolean shouldRenderOffScreen(TileEntityWatz tile) { return true; }
}
