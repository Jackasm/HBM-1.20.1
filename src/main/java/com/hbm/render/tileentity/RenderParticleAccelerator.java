package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.albion.BlockParticleAccelerator;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.albion.TileEntityPABeamline;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;

public class RenderParticleAccelerator<T extends BlockEntity> implements BlockEntityRenderer<T> {
    private static final ResourceLocation WHITE = ResLocation.ResLocation("textures/misc/white.png");

    public RenderParticleAccelerator(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(T tile, float partialTick, PoseStack pose, MultiBufferSource buffer,
                       int light, int overlay) {
        if (!(tile.getBlockState().getBlock() instanceof BlockParticleAccelerator block)) return;
        var module = block.getModule();
        pose.pushPose();
        try {
            pose.translate(0.5D, -block.getHeightOffset(), 0.5D);
            if (module != BlockParticleAccelerator.Module.DIPOLE) {
                var beam = tile.getBlockState().getValue(BlockDummyable.FACING).getClockWise();
                float angle = switch (beam) {
                    case NORTH -> 0F;
                    case WEST -> 90F;
                    case SOUTH -> 180F;
                    default -> 270F;
                };
                pose.mulPose(Axis.YP.rotationDegrees(angle));
            }
            boolean window = tile instanceof TileEntityPABeamline beamline && beamline.window;
            float flash = tile instanceof TileEntityPABeamline beamline
                    ? Math.max(0F, Mth.lerp(partialTick, beamline.prevLight, beamline.light)) : 0F;
            renderModel(module, window, flash, pose, buffer, light, overlay);
        } finally {
            pose.popPose();
        }
    }

    public static void renderModel(BlockParticleAccelerator.Module module, boolean window, float flash,
                                   PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        HFRWavefrontObject model = switch (module) {
            case BEAMLINE -> HBMResourceManager.pa_beamline;
            case SOURCE -> HBMResourceManager.pa_source;
            case RFC -> HBMResourceManager.pa_rfc;
            case QUADRUPOLE -> HBMResourceManager.pa_quadrupole;
            case DIPOLE -> HBMResourceManager.pa_dipole;
            case DETECTOR -> HBMResourceManager.pa_detector;
        };
        ResourceLocation texture = switch (module) {
            case BEAMLINE -> HBMResourceManager.pa_beamline_tex;
            case SOURCE -> HBMResourceManager.pa_source_tex;
            case RFC -> HBMResourceManager.pa_rfc_tex;
            case QUADRUPOLE -> HBMResourceManager.pa_quadrupole_tex;
            case DIPOLE -> HBMResourceManager.pa_dipole_tex;
            case DETECTOR -> HBMResourceManager.pa_detector_tex;
        };
        if (model == null || texture == null) return;
        if (module != BlockParticleAccelerator.Module.BEAMLINE) {
            model.renderAll(pose, buffer, texture, light, overlay);
        } else if (!window) {
            model.renderPart(pose, buffer, "Beamline", texture, light, overlay);
        } else {
            model.renderPart(pose, buffer, "BeamlineWindow", texture, light, overlay);
            model.renderPartColored(pose, buffer, "BeamlineGlass", WHITE, LightTexture.FULL_BRIGHT,
                    overlay, Mth.clamp(0.9F * flash, 0F, 1F),
                    Mth.clamp(0.9F * flash, 0F, 1F), Mth.clamp(flash, 0F, 1F), 1F);
        }
    }

    @Override
    public int getViewDistance() { return 256; }

    @Override
    public boolean shouldRenderOffScreen(T tile) { return true; }
}
