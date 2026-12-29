package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityLaunchPadLambda;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

import static com.hbm.util.ResLocation.ResLocation;

public class RenderLaunchPadLambda implements BlockEntityRenderer<TileEntityLaunchPadLambda> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(ResLocation("models/block/machines/launch_pad_lambda.obj"));
    private static final RenderType LAYER = RenderType.entityCutout(ResLocation("textures/block/machines/launch_pad_lambda.png"));

    public RenderLaunchPadLambda(BlockEntityRendererProvider.Context context) { }

    @Override
    public void render(TileEntityLaunchPadLambda tile, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        var offset = tile.launchPosition().subtract(tile.getBlockPos());
        pose.pushPose();
        pose.translate(offset.getX() + 0.5, 0, offset.getZ() + 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(270 - tile.getBlockState().getValue(BlockDummyable.FACING).toYRot()));
        MODEL.renderAll(pose, buffer.getBuffer(LAYER), light, overlay);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(TileEntityLaunchPadLambda tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
