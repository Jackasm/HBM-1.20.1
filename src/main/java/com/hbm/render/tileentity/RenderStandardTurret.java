package com.hbm.render.tileentity;

import com.hbm.blocks.turret.StandardTurret;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.turret.TileEntityStandardTurret;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class RenderStandardTurret implements BlockEntityRenderer<TileEntityStandardTurret> {
    public RenderStandardTurret(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityStandardTurret tile, float partial, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        var offset = tile.getHorizontalOffset();
        pose.pushPose();
        pose.translate(offset.x, 0, offset.z);
        float yaw = (float) -Math.toDegrees(Mth.lerp(partial, tile.lastRotationYaw, tile.rotationYaw)) - 90F;
        float pitch = (float) Math.toDegrees(Mth.lerp(partial, tile.lastRotationPitch, tile.rotationPitch));
        renderModel(tile.variant, pose, buffers, light, overlay, yaw, pitch,
                Mth.lerp(partial, tile.lastSpin, tile.spin), tile.loaded);
        pose.popPose();
    }

    public static void renderModel(StandardTurret type, PoseStack pose, MultiBufferSource buffers, int light,
                                   int overlay, float yaw, float pitch, float spin, int loaded) {
        if (type == StandardTurret.ARTY || type == StandardTurret.HIMARS) {
            RenderArtilleryTurret.renderModel(type, pose, buffers, light, overlay, yaw, pitch, spin, loaded, net.minecraft.world.item.ItemStack.EMPTY);
            return;
        }
        var baseModel = HBMResourceManager.turret_chekhov;
        boolean friendly = type == StandardTurret.FRIENDLY;
        baseModel.renderPart(pose, buffers, "Base", texture(friendly ? "base_friendly" : "base"), light, overlay);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        if (type == StandardTurret.MAXWELL) {
            HBMResourceManager.turret_howard.renderPart(pose, buffers, "Carriage", texture("carriage_ciws"), light, overlay);
        } else {
            baseModel.renderPart(pose, buffers, "Carriage", texture(friendly ? "carriage_friendly" : "carriage"), light, overlay);
        }
        rotateAtHeight(pose, Axis.ZP, pitch, 1.5);

        switch (type) {
            case CHEKHOV, FRIENDLY -> {
                baseModel.renderPart(pose, buffers, "Body", texture("chekhov"), light, overlay);
                rotateAtHeight(pose, Axis.XP, spin, 1.5);
                baseModel.renderPart(pose, buffers, "Barrels", texture("chekhov_barrels"), light, overlay);
            }
            case MAXWELL -> HBMResourceManager.turret_microwave.renderPart(pose, buffers, "Microwave", texture("maxwell"), light, overlay);
            case FRITZ -> HBMResourceManager.turret_fritz.renderPart(pose, buffers, "Gun", texture("fritz"), light, overlay);
            case JEREMY -> HBMResourceManager.turret_jeremy.renderPart(pose, buffers, "Gun", texture("jeremy"), light, overlay);
            case TAUON -> {
                var model = HBMResourceManager.turret_tauon;
                model.renderPart(pose, buffers, "Cannon", texture("tauon"), light, overlay);
                rotateAtHeight(pose, Axis.XP, spin, 1.375);
                model.renderPart(pose, buffers, "Rotor", texture("tauon"), light, overlay);
            }
            case RICHARD -> {
                var model = HBMResourceManager.turret_richard;
                var skin = texture("richard");
                model.renderPart(pose, buffers, "Launcher", skin, light, overlay);
                pose.translate(0, 0.375, 0.1875);
                for (int i = 0; i < Math.min(17, loaded); i++) {
                    model.renderPart(pose, buffers, "MissileLoaded", skin, light, overlay);
                    if (i == 2 || i == 6 || i == 9 || i == 13) {
                        pose.translate(0, -0.1875, 0.46875);
                    } else {
                        pose.translate(0, 0, -0.1875);
                    }
                }
            }
        }
    }

    private static void rotateAtHeight(PoseStack pose, Axis axis, float degrees, double height) {
        pose.translate(0, height, 0);
        pose.mulPose(axis.rotationDegrees(degrees));
        pose.translate(0, -height, 0);
    }

    private static ResourceLocation texture(String name) {
        return ResLocation.ResLocation("textures/block/turrets/turret_" + name + ".png");
    }

    @Override public boolean shouldRenderOffScreen(TileEntityStandardTurret tile) { return true; }
}
