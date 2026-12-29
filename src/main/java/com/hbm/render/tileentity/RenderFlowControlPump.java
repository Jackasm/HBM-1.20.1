package com.hbm.render.tileentity;

import com.hbm.blocks.network.FlowControlPump;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.network.TileEntityFlowControlPump;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class RenderFlowControlPump implements BlockEntityRenderer<TileEntityFlowControlPump> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation(RefStrings.MODID, "models/block/network/flow_control_pump.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/block/network/flow_control_pump.png");

    public RenderFlowControlPump(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override
    public void render(TileEntityFlowControlPump tile, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(270 - tile.getBlockState().getValue(FlowControlPump.FACING).toYRot()));
        var vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        MODEL.renderPart(pose, vertices, "Pump", light, overlay);
        MODEL.renderPart(pose, vertices, "RailBottom", light, overlay);
        pose.translate(0, 0.5, 0);
        pose.mulPose(Axis.ZN.rotationDegrees(tile.rotor(partialTicks)));
        pose.translate(0, -0.5, 0);
        MODEL.renderPart(pose, vertices, "Rotor", light, overlay);
        pose.popPose();
    }
}
