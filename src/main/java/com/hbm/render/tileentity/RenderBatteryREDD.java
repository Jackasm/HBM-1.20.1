package com.hbm.render.tileentity;

import com.hbm.blocks.network.MachineBatteryREDD;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.storage.TileEntityBatteryREDD;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public final class RenderBatteryREDD implements BlockEntityRenderer<TileEntityBatteryREDD> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation(RefStrings.MODID, "models/block/machines/fensu2.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/block/machines/fensu2.png");

    public RenderBatteryREDD(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override
    public void render(TileEntityBatteryREDD tile, float tick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(90 - tile.getBlockState().getValue(MachineBatteryREDD.FACING).toYRot()));
        var vertex = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        MODEL.renderPart(pose, vertex, "Base", light, overlay);
        pose.translate(0, 5.5, 0);
        pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(tick, tile.previousRotation, tile.rotation)));
        pose.translate(0, -5.5, 0);
        MODEL.renderPart(pose, vertex, "Wheel", light, overlay);
        MODEL.renderPart(pose, vertex, "Lights", LightTexture.FULL_BRIGHT, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityBatteryREDD tile) {
        return true;
    }
}
