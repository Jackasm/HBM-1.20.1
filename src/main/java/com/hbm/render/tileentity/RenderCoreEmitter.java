package com.hbm.render.tileentity;

import com.hbm.render.util.BeamPronter;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.Vec3;

public class RenderCoreEmitter implements BlockEntityRenderer<TileEntityCoreEmitter> {
    public RenderCoreEmitter(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityCoreEmitter tile, float partial, PoseStack pose, MultiBufferSource buffer,
                                 int light, int overlay) {
        if (tile.beam <= 0 || tile.getLevel() == null) return;
        Vec3 end = Vec3.atLowerCornerOf(tile.facing().getNormal()).scale(tile.beam);
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        BeamPronter.prontBeamwithDepth(pose, buffer, end, BeamPronter.EnumWaveType.SPIRAL,
                BeamPronter.EnumBeamType.SOLID, 0x404000, 0x404000, 0, 1, 0F, 2, 0.0625F);
        for (int i = 0; i < 2; i++) {
            BeamPronter.prontBeamwithDepth(pose, buffer, end, BeamPronter.EnumWaveType.RANDOM,
                    BeamPronter.EnumBeamType.SOLID, 0x401500, 0x401500,
                    (int)(tile.getLevel().getGameTime() % 1000) + i, tile.beam * 2, 0.125F, 4, 0.0625F);
        }
        pose.popPose();
    }
}
