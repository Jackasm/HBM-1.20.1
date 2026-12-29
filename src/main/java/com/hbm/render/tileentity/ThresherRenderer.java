package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineThresher;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

public final class ThresherRenderer implements BlockEntityRenderer<TileEntityMachineThresher> {
    public ThresherRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityMachineThresher tile, float partialTick, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - tile.facing().toYRot()));
        float pitch = 82.5F - Mth.lerp(partialTick, tile.previousAngle, tile.angle);
        float spin = Mth.lerp(partialTick, tile.previousSpin, tile.spin);
        double shake = tile.running && !tile.suspended && tile.getLevel() != null
                ? Math.sin(tile.getLevel().getGameTime() * 2 + partialTick) * 0.01 : 0;
        renderModel(pose, buffer, pitch, spin, shake, light, overlay);
        pose.popPose();
    }

    public static void renderModel(PoseStack pose, MultiBufferSource buffer, float pitch, float spin,
                                   double shake, int light, int overlay) {
        var model = HBMResourceManager.thresher;
        VertexConsumer vertices = buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.thresher_tex));
        model.renderPart(pose, vertices, "Base", light, overlay);
        pose.pushPose();
        pose.translate(0, shake, 0);
        model.renderPart(pose, vertices, "Engine", light, overlay);
        pose.popPose();
        rotateArm(pose, -1, pitch);
        model.renderPart(pose, vertices, "ArmUpper", light, overlay);
        rotateArm(pose, -5, -2 * pitch);
        model.renderPart(pose, vertices, "ArmLower", light, overlay);
        rotateArm(pose, -9, pitch);
        model.renderPart(pose, vertices, "Front", light, overlay);
        rotateArm(pose, -11, -spin);
        model.renderPart(pose, vertices, "Wheel", light, overlay);
    }

    private static void rotateArm(PoseStack pose, int z, float degrees) {
        pose.translate(0, 0.5, z);
        pose.mulPose(Axis.XP.rotationDegrees(degrees));
        pose.translate(0, -0.5, -z);
    }

    @Override public int getViewDistance() { return 256; }

    @Override public boolean shouldRenderOffScreen(TileEntityMachineThresher tile) { return true; }
}
