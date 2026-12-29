package com.hbm.render.tileentity;

import com.hbm.blocks.network.RadioAutocal;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.network.TileEntityRadioAutocal;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class RenderRadioAutocal implements BlockEntityRenderer<TileEntityRadioAutocal> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation(RefStrings.MODID, "models/block/network/autocal.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/block/network/autocal.png");

    public RenderRadioAutocal(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override
    public void render(TileEntityRadioAutocal tile, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(270 - tile.getBlockState().getValue(RadioAutocal.FACING).toYRot()));
        var vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        MODEL.renderAll(pose, vertices, light, overlay);
        pose.popPose();
    }
}
