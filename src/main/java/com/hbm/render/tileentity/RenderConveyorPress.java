package com.hbm.render.tileentity;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityConveyorPress;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class RenderConveyorPress implements BlockEntityRenderer<TileEntityConveyorPress> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation(RefStrings.MODID, "models/block/machines/conveyor_press.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/block/machines/conveyor_press.png");

    public RenderConveyorPress(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override
    public void render(TileEntityConveyorPress tile, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        var facing = tile.getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(270 - facing.toYRot()));
        draw(pose, buffers, light, overlay, tile.extension(partialTicks), (tile.getLevel().getGameTime() % 16 - 2) / 16F);
        pose.popPose();
    }

    private static final ResourceLocation BELT = ResLocation.ResLocation("textures/block/machines/conveyor_press_belt.png");

    public static void draw(PoseStack pose, MultiBufferSource buffers, int light, int overlay, float stroke, float offset) {
        var vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        MODEL.renderPart(pose, vertices, "Press", light, overlay);
        pose.pushPose();
        pose.translate(0, -stroke * 0.75, 0);
        MODEL.renderPart(pose, vertices, "Piston", light, overlay);
        pose.popPose();
        MODEL.renderPartFluid(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(BELT)), "Belt", light, overlay,
                1, 1, 1, 1, 0, offset);
    }
}
