package com.hbm.render.tileentity;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityTowerSmall;
import com.mojang.blaze3d.vertex.PoseStack;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** Faithful static cooling tower model; original 1.7.10 ResourceManager paths. */
public class RenderSmallTower implements BlockEntityRenderer<TileEntityTowerSmall> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/machines/machine_tower_small.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/block/machines/machine_tower_small.png");

    public RenderSmallTower(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override public void render(@NotNull TileEntityTowerSmall tile, float partialTick, PoseStack pose,
                                 @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5D, 0D, 0.5D);
        MODEL.renderAll(pose, buffer, TEXTURE, light, overlay);
        pose.popPose();
    }

    @Override public int getViewDistance() {
        return 256;
    }
}
