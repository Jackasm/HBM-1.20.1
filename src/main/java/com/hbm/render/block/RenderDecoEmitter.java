package com.hbm.render.block;

import com.hbm.render.util.BeamPronter;
import com.hbm.render.util.BeamPronter.EnumBeamType;
import com.hbm.render.util.BeamPronter.EnumWaveType;
import com.hbm.tileentity.deco.TileEntityDecoEmitter;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.world.phys.Vec3;

public class RenderDecoEmitter implements BlockEntityRenderer<TileEntityDecoEmitter> {
    @Override public int getViewDistance() { return 256; }

    @Override public void render(TileEntityDecoEmitter emitter, float partialTick, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        int length = emitter.length();
        if (length == 0 || emitter.getLevel() == null) return;
        Vec3 dir = Vec3.atLowerCornerOf(emitter.direction().getNormal());
        Vec3 beam = dir.scale(length);
        float width = emitter.girth();
        int rgb = emitter.color();
        int outer = shade(rgb, 0.1F);
        int inner = shade(rgb, 0.85F);
        pose.pushPose();
        pose.translate(0.5 + dir.x / 2, 0.5 + dir.y / 2, 0.5 + dir.z / 2);
        BeamPronter.prontBeam(pose, buffer, beam, EnumWaveType.SPIRAL, EnumBeamType.SOLID,
                outer, inner, 0, 1, 0, Math.max(2, (int) Math.sqrt(width * 50)), width);
        int mode = emitter.effect();
        long time = emitter.getLevel().getGameTime();
        if (mode >= 1 && mode <= 3) {
            boolean arcs = mode == 1;
            int count = arcs ? 2 : mode;
            for (int i = 0; i < count; i++) {
                int phase = arcs ? (int) (time / 2) + 15 * i : (int) ((time % 36 + partialTick) * -10) + 360 * i / count;
                int segments = Math.max(1, (int) (length / width / (arcs && i == 1 ? 4 : 2)));
                BeamPronter.prontBeam(pose, buffer, beam, arcs ? EnumWaveType.RANDOM : EnumWaveType.SPIRAL,
                        EnumBeamType.SOLID, outer, inner, phase, segments, width * 2, 4, width * 0.1F);
            }
        }
        pose.popPose();
    }

    private static int shade(int rgb, float factor) {
        return FastColor.ARGB32.color(255, (int) (FastColor.ARGB32.red(rgb) * factor),
                (int) (FastColor.ARGB32.green(rgb) * factor), (int) (FastColor.ARGB32.blue(rgb) * factor));
    }
}
