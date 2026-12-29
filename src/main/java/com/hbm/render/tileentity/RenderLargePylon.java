package com.hbm.render.tileentity;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.network.TileEntityLargePylon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RenderLargePylon extends RenderPylonBase<TileEntityLargePylon> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/machines/pylon_large.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/block/machines/pylon_large.png");

    public RenderLargePylon(BlockEntityRendererProvider.Context context) { super(context); }

    @Override public void render(TileEntityLargePylon pylon, float partialTick, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5D, 0D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees((90 + pylon.getWireAngle()) % 180));
        MODEL.renderAll(pose, buffer, TEXTURE, light, overlay);
        pose.popPose();
        renderLinesGeneric(pylon, partialTick, pose, buffer, light, overlay);
    }

    @Override public int getViewDistance() { return 256; }
}
