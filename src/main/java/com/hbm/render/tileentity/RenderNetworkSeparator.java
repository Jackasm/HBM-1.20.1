package com.hbm.render.tileentity;

import com.hbm.blocks.network.BlockNetworkSeparator;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.network.TileEntityNetworkSeparator;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class RenderNetworkSeparator implements BlockEntityRenderer<TileEntityNetworkSeparator> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation(RefStrings.MODID, "models/block/network/network_separator.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/block/network/network_separator.png");

    public RenderNetworkSeparator(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override
    public void render(TileEntityNetworkSeparator tile, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(270 - tile.getBlockState().getValue(BlockNetworkSeparator.FACING).toYRot()));
        MODEL.renderAll(pose, buffers.getBuffer(RenderType.entityCutout(TEXTURE)), light, overlay);
        pose.popPose();
    }
}
