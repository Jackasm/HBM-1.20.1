package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachinePUREX;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;

/** PUREX original OBJ groups: Base, Frame, Fan and Pump. */
public class RenderPUREX implements BlockEntityRenderer<TileEntityMachinePUREX> {
    public RenderPUREX(BlockEntityRendererProvider.Context ignored) {}

    @Override public void render(@NotNull TileEntityMachinePUREX tile, float partialTicks,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(90));
        Direction facing = tile.getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
        switch (facing) {
            case NORTH -> pose.mulPose(Axis.YP.rotationDegrees(180));
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(90));
            case WEST -> pose.mulPose(Axis.YP.rotationDegrees(270));
            default -> {}
        }
        var model = HBMResourceManager.purex;
        var texture = HBMResourceManager.purex_tex;
        model.renderPart(pose, buffer, "Base", texture, light, overlay);
        if (tile.frame) model.renderPart(pose, buffer, "Frame", texture, light, overlay);
        float anim = tile.prevAnim + (tile.anim - tile.prevAnim) * partialTicks;
        pose.pushPose();
        pose.translate(1.5, 1.25, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(anim * 45));
        pose.translate(-1.5, -1.25, 0);
        model.renderPart(pose, buffer, "Fan", texture, light, overlay);
        pose.popPose();
        pose.pushPose();
        pose.translate(Math.sin(anim * 0.25) * 0.5, 0, 0);
        model.renderPart(pose, buffer, "Pump", texture, light, overlay);
        pose.popPose();
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachinePUREX tile) { return true; }
}
