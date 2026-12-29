package com.hbm.render.tileentity;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityTapeDrive;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class RenderTapeDrive implements BlockEntityRenderer<TileEntityTapeDrive> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(ResLocation.ResLocation("models/block/tape_drive.obj"));
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/block/tape_drive.png");

    public RenderTapeDrive(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityTapeDrive tile, float partial, PoseStack pose, MultiBufferSource buffer,
                                 int light, int overlay) {
        var front = tile.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(270 - front.toYRot()));
        var vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        for (int i = 0; i < TileEntityTapeDrive.SLOTS; i++) {
            int state = tile.indicator(i);
            if (state == 0) continue;
            pose.pushPose();
            pose.translate(0, 0.25 - 0.5 * (i / 6), 0.3125 - (i % 6) * 0.125);
            MODEL.renderPart(pose, vertices, "Drive", light, overlay);
            float red = state == TileEntityTapeDrive.FILLED ? 0 : 1;
            float green = state == TileEntityTapeDrive.BROKEN ? 0 : state == TileEntityTapeDrive.BLANK ? 0.75F : 1;
            MODEL.renderPartColored(pose, vertices, "Light", LightTexture.FULL_BRIGHT, overlay, red, green, 0, 1);
            pose.popPose();
        }
        pose.popPose();
    }
}
