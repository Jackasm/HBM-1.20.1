package com.hbm.render.tileentity;

import com.hbm.blocks.turret.StandardTurret;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.turret.TileEntityArtilleryTurret;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class RenderArtilleryTurret implements BlockEntityRenderer<TileEntityArtilleryTurret> {
    public RenderArtilleryTurret(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityArtilleryTurret tile, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        var origin = tile.getHorizontalOffset();
        pose.pushPose();
        pose.translate(origin.x, 0, origin.z);
        float yaw = (float) -Math.toDegrees(Mth.lerp(partialTick, tile.lastRotationYaw, tile.rotationYaw)) - 180F;
        float pitch = (float) Math.toDegrees(Mth.lerp(partialTick, tile.lastRotationPitch, tile.rotationPitch));
        renderModel(tile.variant, pose, buffers, light, overlay, yaw, pitch,
                Mth.lerp(partialTick, tile.previousCrane, tile.crane), tile.loaded, tile.displayedPod);
        pose.popPose();
    }

    public static void renderModel(StandardTurret variant, PoseStack pose, MultiBufferSource buffers,
                                   int light, int overlay, float yaw, float pitch, float crane, int loaded, net.minecraft.world.item.ItemStack payload) {
        var base = HBMResourceManager.turret_arty;
        var baseTexture = texture("block/turrets/turret_arty");
        base.renderPart(pose, buffers, "Base", baseTexture, light, overlay);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        if (variant == StandardTurret.ARTY) {
            base.renderPart(pose, buffers, "Carriage", baseTexture, light, overlay);
            pose.translate(0, 3, 0);
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.translate(0, -3, 0);
            base.renderPart(pose, buffers, "Cannon", baseTexture, light, overlay);
            base.renderPart(pose, buffers, "Barrel", baseTexture, light, overlay);
        } else {
            var model = HBMResourceManager.turret_himars;
            var skin = texture("block/turrets/turret_himars");
            model.renderPart(pose, buffers, "Carriage", skin, light, overlay);
            pose.pushPose();
            pose.translate(0, 2.25, 2);
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.translate(0, -2.25, -2);
            model.renderPart(pose, buffers, "Launcher", skin, light, overlay);
            if (loaded > 0) {
                var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(payload.getItem());
                var pod = texture(payload.isEmpty() ? "item/ammo/ammo_himars_standard" : "item/" + id.getPath());
                boolean singlePod = com.hbm.entity.projectile.TurretPayload.from(payload).singlePod();
                if (singlePod) {
                    model.renderPart(pose, buffers, "TubeSingle", pod, light, overlay);
                    model.renderPart(pose, buffers, "CapSingle", pod, light, overlay);
                } else {
                    model.renderPart(pose, buffers, "TubeStandard", pod, light, overlay);
                    for (int i = 7 - Math.min(6, loaded); i <= 6; i++) {
                        model.renderPart(pose, buffers, "CapStandard" + i, pod, light, overlay);
                    }
                }
            }

            pose.translate(0, 0, -5 * crane);
            model.renderPart(pose, buffers, "Crane", skin, light, overlay);
            pose.popPose();
        }
    }

    private static ResourceLocation texture(String path) {
        return com.hbm.util.ResLocation.ResLocation("textures/" + path + ".png");
    }

    @Override public boolean shouldRenderOffScreen(TileEntityArtilleryTurret tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
