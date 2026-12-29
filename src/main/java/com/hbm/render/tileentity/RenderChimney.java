package com.hbm.render.tileentity;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityChimney;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RenderChimney implements BlockEntityRenderer<TileEntityChimney> {
    private static final HFRWavefrontObject BRICK = model("chimney_brick");
    private static final HFRWavefrontObject INDUSTRIAL = model("chimney_industrial");
    private static final ResourceLocation BRICK_TEXTURE = texture("chimney_brick");
    private static final ResourceLocation INDUSTRIAL_TEXTURE = texture("chimney_industrial");

    public RenderChimney(BlockEntityRendererProvider.Context context) {}

    private static HFRWavefrontObject model(String name) {
        return new HFRWavefrontObject(ResLocation.ResLocation("models/block/machines/" + name + ".obj"));
    }

    private static ResourceLocation texture(String name) {
        return ResLocation.ResLocation("textures/block/machines/" + name + ".png");
    }

    @Override public void render(TileEntityChimney tile, float partialTick, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        boolean industrial = tile.chimney().isIndustrial();
        pose.pushPose();
        pose.translate(0.5D, 0D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(180F));
        (industrial ? INDUSTRIAL : BRICK).renderAll(pose, buffer,
                industrial ? INDUSTRIAL_TEXTURE : BRICK_TEXTURE, light, overlay);
        pose.popPose();
    }

    @Override public int getViewDistance() {
        return 256;
    }
}
