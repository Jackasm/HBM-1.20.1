package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityDeuteriumExtractor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import static com.hbm.util.ResLocation.ResLocation;

public class RenderDeuteriumTower implements BlockEntityRenderer<TileEntityDeuteriumExtractor> {

    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation("models/block/machines/deuterium_tower.obj"));
    private static final ResourceLocation TEXTURE = ResLocation("textures/block/machines/deuterium_tower.png");

    public RenderDeuteriumTower(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityDeuteriumExtractor tower, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-tower.getBlockState().getValue(BlockDummyable.FACING).toYRot()));
        pose.translate(-0.5, 0, -0.5);
        MODEL.renderAll(pose, buffer, TEXTURE, light, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityDeuteriumExtractor tower) {
        return true;
    }
}
