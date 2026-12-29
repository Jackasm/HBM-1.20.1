package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityFEL;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class RenderFEL implements BlockEntityRenderer<TileEntityFEL> {
    public RenderFEL(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityFEL tile, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - tile.getBlockState().getValue(BlockDummyable.FACING).toYRot()));
        HBMResourceManager.fel.renderAll(pose, buffer, HBMResourceManager.fel_tex, light, overlay);
        pose.popPose();
        renderBeam(tile, pose, buffer);
    }

    private void renderBeam(TileEntityFEL tile, PoseStack pose, MultiBufferSource buffer) {
        if (tile.power <= 1250L * Math.pow(2, tile.mode.ordinal()) || !tile.isOn || tile.mode == com.hbm.items.machine.ItemFELCrystal.EnumWavelengths.NULL || tile.distance <= 3) return;
        var direction = tile.getBlockState().getValue(BlockDummyable.FACING);
        int color = tile.mode.renderedBeamColor;
        if (color == 0) {
            color = java.awt.Color.HSBtoRGB(tile.getLevel().getGameTime() / 50F, 0.5F, 0.1F);
        }
        pose.pushPose();
        pose.translate(0.5, 1.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - direction.toYRot()));
        // Используем общий порт BeamPronter с параметрами оригинального FEL.
        pose.translate(0, 0, -1.5);
        int length = tile.distance - 3;
        var skeleton = new net.minecraft.world.phys.Vec3(0, 0, -length - 1);
        com.hbm.render.util.BeamPronter.prontBeamwithDepth(pose, buffer, skeleton,
                com.hbm.render.util.BeamPronter.EnumWaveType.SPIRAL,
                com.hbm.render.util.BeamPronter.EnumBeamType.SOLID,
                color, color, 0, 1, 0F, 2, 0.0625F);
        com.hbm.render.util.BeamPronter.prontBeamwithDepth(pose, buffer, skeleton,
                com.hbm.render.util.BeamPronter.EnumWaveType.RANDOM,
                com.hbm.render.util.BeamPronter.EnumBeamType.SOLID,
                color, color, (int)(tile.getLevel().getGameTime() % 1000 / 2),
                length / 2 + 1, 0.0625F, 2, 0.0625F);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(TileEntityFEL tile) { return true; }
}
