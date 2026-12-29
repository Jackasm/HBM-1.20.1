package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.util.BeamPronter;
import com.hbm.tileentity.storage.TileEntityMachineOrbus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.Vec3;

public class RenderOrbus implements BlockEntityRenderer<TileEntityMachineOrbus> {
    public RenderOrbus(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityMachineOrbus tile, float partial, PoseStack pose,
            MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        switch (tile.getBlockState().getValue(BlockDummyable.FACING)) {
            case NORTH -> pose.translate(1, 0, 1);
            case WEST -> pose.translate(1, 0, 0);
            case EAST -> pose.translate(0, 0, 1);
            default -> {}
        }
        float scale = (float) tile.tank.getFill() / tile.tank.getMaxFill();
        if (scale > 0 && tile.getLevel() != null) {
            double phase = ((tile.getLevel().getGameTime() + partial) * 0.1) % (2 * Math.PI);
            int color = tile.tank.getTankType().getColor();
            pose.pushPose();
            pose.translate(0, 2.5 + Math.sin(phase) * 0.125 * scale, 0);
            pose.scale(scale, scale, scale);
            var white = ResLocation.ResLocation("textures/misc/white.png");
            HBMResourceManager.sphere_uv.renderAllColored(pose,
                    buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(white)),
                    net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, overlay,
                    ((color >> 16) & 255) / 255F, ((color >> 8) & 255) / 255F, (color & 255) / 255F, 1F);
            pose.popPose();
        }
        HBMResourceManager.orbus.renderAll(pose, buffer, HBMResourceManager.orbus_tex, light, overlay);
        if (scale > 0 && tile.getLevel() != null) {
            long time = tile.getLevel().getGameTime();
            pose.translate(0, 1, 0);
            Vec3 beam = new Vec3(0, 3, 0);
            BeamPronter.prontBeam(pose, buffer, beam, BeamPronter.EnumWaveType.SPIRAL,
                    BeamPronter.EnumBeamType.SOLID, 0x101020, 0x101020, 0, 1, 0F, 6, scale * 0.5F);
            for (int divisor : new int[]{2, 4}) {
                BeamPronter.prontBeam(pose, buffer, beam, BeamPronter.EnumWaveType.RANDOM,
                        BeamPronter.EnumBeamType.SOLID, 0x202060, 0x202060,
                        (int)(time / divisor % 1000), 6, scale, 2, 0.0625F * scale);
            }
        }
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(TileEntityMachineOrbus tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
