package com.hbm.render.tileentity;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityCargoElevator;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class RenderCargoElevator implements BlockEntityRenderer<TileEntityCargoElevator> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation(RefStrings.MODID, "models/block/machines/elevator.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/block/machines/elevator.png");

    public RenderCargoElevator(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override
    public void render(TileEntityCargoElevator tile, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        var vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        MODEL.renderPart(pose, vertices, "Base", light, overlay);
        pose.pushPose();
        double extension = tile.interpolated(partialTicks);
        pose.translate(0, extension, 0);
        MODEL.renderPart(pose, vertices, "Platform", light, overlay);
        for (int i = 0; i < extension + 1; i++) {
            MODEL.renderPart(pose, vertices, "Piston", light, overlay);
            pose.translate(0, -1, 0);
        }
        pose.popPose();
        for (int i = 0; i <= tile.height(); i++) {
            MODEL.renderPart(pose, vertices, "Guides", light, overlay);
            pose.translate(0, 1, 0);
        }
        pose.popPose();
    }
}
