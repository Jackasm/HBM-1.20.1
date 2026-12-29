package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntitySILEX;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class RenderSILEX implements BlockEntityRenderer<TileEntitySILEX> {
    public RenderSILEX(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntitySILEX tile, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(270F - tile.getBlockState().getValue(BlockDummyable.FACING).toYRot()));
        HBMResourceManager.silex.renderAll(pose, buffer, HBMResourceManager.silex_tex, light, overlay);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(TileEntitySILEX tile) { return true; }
}
