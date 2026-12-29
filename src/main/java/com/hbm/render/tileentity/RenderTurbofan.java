package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityMachineTurbofan;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RenderTurbofan implements BlockEntityRenderer<TileEntityMachineTurbofan> {
    public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(ResLocation.ResLocation("models/block/turbofan.obj"));
    public static final ResourceLocation BODY = ResLocation.ResLocation("textures/block/turbofan.png");
    public static final ResourceLocation BACK = ResLocation.ResLocation("textures/block/turbofan_back.png");
    public static final ResourceLocation AFTERBURNER = ResLocation.ResLocation("textures/block/turbofan_afterburner.png");

    public RenderTurbofan(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityMachineTurbofan tile, float partialTicks, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch (tile.getBlockState().getValue(BlockDummyable.FACING)) {
            case NORTH -> 90;
            case WEST -> 180;
            case SOUTH -> 270;
            default -> 0;
        }));
        renderModel(pose, buffer, light, overlay,
                tile.lastSpin + (tile.spin - tile.lastSpin) * partialTicks, tile.afterburner > 0);
        pose.popPose();
    }

    public static void renderModel(PoseStack pose, MultiBufferSource buffer, int light, int overlay, float spin, boolean afterburner) {
        MODEL.renderPart(pose, buffer, "Body", BODY, light, overlay);
        pose.pushPose();
        pose.translate(0, 1.5, 0);
        pose.mulPose(Axis.ZN.rotationDegrees(spin));
        pose.translate(0, -1.5, 0);
        MODEL.renderPart(pose, buffer, "Blades", BODY, light, overlay);
        pose.popPose();
        MODEL.renderPart(pose, buffer, "Afterburner", afterburner ? AFTERBURNER : BACK, light, overlay);
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityMachineTurbofan tile) { return true; }

    @Override
    public int getViewDistance() { return 256; }
}
