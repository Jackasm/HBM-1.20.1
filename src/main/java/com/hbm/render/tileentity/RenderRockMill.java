package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityRockMill;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class RenderRockMill implements BlockEntityRenderer<TileEntityRockMill> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/machines/rockmill.obj"));
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/block/machines/rockmill.png");

    public RenderRockMill(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityRockMill mill, float partialTick, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5D, 0D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(mill.getBlockState().getValue(BlockDummyable.FACING).toYRot() - 90F));
        MODEL.renderPart(pose, buffer, "Base", TEXTURE, light, overlay);
        if (mill.getLevel() != null && !mill.getLevel().getBlockState(mill.getBlockPos().above(3)).isAir()) {
            MODEL.renderPart(pose, buffer, "Frame", TEXTURE, light, overlay);
        }
        pose.mulPose(Axis.YN.rotationDegrees(Mth.lerp(partialTick, mill.previousRotation, mill.rotation)));
        MODEL.renderPart(pose, buffer, "Wheel", TEXTURE, light, overlay);
        pose.popPose();
    }
}
