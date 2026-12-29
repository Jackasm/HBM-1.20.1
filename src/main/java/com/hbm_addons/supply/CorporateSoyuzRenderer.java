package com.hbm_addons.supply;

import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;

/** Тот же ресурс «Союза», без копирования OBJ и текстур обычной капсулы. */
public final class CorporateSoyuzRenderer implements BlockEntityRenderer<TileEntityCorporateSoyuzCapsule> {
    public CorporateSoyuzRenderer(BlockEntityRendererProvider.Context context) {}
    @Override public void render(TileEntityCorporateSoyuzCapsule tile, float partial, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose(); pose.translate(.5, 0, .5);
        if (tile.getLevel() != null) pose.translate(0,
                com.hbm_addons.intro.IntroSoyuzController.capsuleOffset(tile.getLevel(), tile.getBlockPos()), 0);
        pose.mulPose(Axis.YP.rotationDegrees(-25)); pose.mulPose(Axis.ZP.rotationDegrees(15));
        pose.translate(0, -.25, 0);
        HBMResourceManager.soyuz_lander.renderPart(pose, buffer, "Capsule", HBMResourceManager.soyuz_lander_tex, light, overlay);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(TileEntityCorporateSoyuzCapsule tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
