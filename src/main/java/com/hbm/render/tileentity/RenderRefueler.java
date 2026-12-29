package com.hbm.render.tileentity;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityRefueler;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class RenderRefueler implements BlockEntityRenderer<TileEntityRefueler> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation(RefStrings.MODID, "models/block/machines/refueler.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/block/machines/refueler.png");

    public RenderRefueler(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override
    public void render(TileEntityRefueler tile, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        var facing = tile.getBlockState().getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(270 - facing.toYRot()));
        MODEL.renderPart(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), "Fueler", light, overlay);
        float fill = tile.fillLevel(partialTicks);
        if (fill > 0.001F) {
            int color = tile.getFluidType().getColor();
            pose.translate(0, 0.12 * (1 - fill), 0);
            pose.scale(1, fill, 1);
            var white = ResLocation.ResLocation("textures/misc/white.png");
            MODEL.renderPartColored(pose, buffers.getBuffer(RenderType.entityTranslucent(white)), "Fluid", light, overlay,
                    (color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 0.75F);
        }
        pose.popPose();
    }
}
