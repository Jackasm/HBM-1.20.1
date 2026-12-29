package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityElectricHeater;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RenderElectricHeater implements BlockEntityRenderer<TileEntityElectricHeater> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/machines/electric_heater.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/block/machines/electric_heater.png");

    public RenderElectricHeater(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityElectricHeater heater, float partialTick, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5D, 0D, 0.5D);
        // Разъём модели направлен вдоль +X и должен смотреть в сторону порта.
        var facing = heater.getBlockState().getValue(BlockDummyable.FACING);
        pose.mulPose(Axis.YP.rotationDegrees(-90F - facing.toYRot()));
        MODEL.renderAll(pose, buffer, TEXTURE, light, overlay);
        pose.popPose();
    }

    @Override public int getViewDistance() {
        return 256;
    }
}
