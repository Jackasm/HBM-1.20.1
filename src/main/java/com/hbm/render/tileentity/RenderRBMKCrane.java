package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKCrane;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class RenderRBMKCrane implements BlockEntityRenderer<TileEntityRBMKCrane> {
    private static final ResourceLocation CONSOLE_TEXTURE =
            new ResourceLocation("hbm", "textures/models/machines/crane_console.png");
    private static final ResourceLocation CRANE_TEXTURE =
            new ResourceLocation("hbm", "textures/models/machines/rbmk_crane.png");

    public RenderRBMKCrane(BlockEntityRendererProvider.Context context) {}

    @Override
    public boolean shouldRenderOffScreen(TileEntityRBMKCrane crane) { return true; }

    @Override
    public int getViewDistance() { return 256; }

    @Override
    public void render(TileEntityRBMKCrane crane, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        float facing = switch (crane.direction()) {
            case NORTH -> 90;
            case WEST -> 180;
            case SOUTH -> 270;
            default -> 0;
        };
        drawConsole(crane, facing, pose, buffer, light, overlay);
        BlockPos target = crane.target();
        if (target != null) drawCrane(crane, target, facing, pose, buffer, light, overlay);
    }

    private void drawConsole(TileEntityRBMKCrane crane, float facing, PoseStack pose,
                             MultiBufferSource buffer, int light, int overlay) {
        var model = HBMResourceManager.rbmk_crane_console;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(facing));
        pose.translate(0.5, 0, 0);
        model.renderPart(pose, buffer, "Console_Coonsole", CONSOLE_TEXTURE, light, overlay);
        pose.pushPose();
        pose.translate(0.75, 1, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(crane.frontTilt()));
        pose.mulPose(Axis.XP.rotationDegrees(crane.leftTilt()));
        pose.translate(-0.75, -1.015, 0);
        model.renderPart(pose, buffer, "Joystick", CONSOLE_TEXTURE, light, overlay);
        pose.popPose();
        drawMeter(pose, buffer, "Meter1", 0.75, crane.cargoHeat() / 1500, light, overlay);
        drawMeter(pose, buffer, "Meter2", 0.25, crane.cargoEnrichment(), light, overlay);
        model.renderPart(pose, buffer, "Lamp1", CONSOLE_TEXTURE, crane.busy() || crane.loaded() ? 0xF000F0 : light, overlay);
        model.renderPart(pose, buffer, "Lamp2", CONSOLE_TEXTURE, crane.targetAvailable() ? 0xF000F0 : light, overlay);
        pose.popPose();
    }

    private void drawMeter(PoseStack pose, MultiBufferSource buffer, String part, double z, double value,
                           int light, int overlay) {
        pose.pushPose();
        pose.translate(0, 1.25, z);
        pose.mulPose(Axis.XP.rotationDegrees(135 - 270 * Mth.clamp((float) value, 0, 1)));
        pose.translate(0, -1.25, -z);
        HBMResourceManager.rbmk_crane_console.renderPart(pose, buffer, part, CONSOLE_TEXTURE, light, overlay);
        pose.popPose();
    }

    private void drawCrane(TileEntityRBMKCrane crane, BlockPos target, float facing, PoseStack pose,
                           MultiBufferSource buffer, int light, int overlay) {
        var model = HBMResourceManager.rbmk_crane_bridge;
        BlockPos relative = target.subtract(crane.getBlockPos());
        pose.pushPose();
        pose.translate(relative.getX() + 0.5, relative.getY() + crane.deckHeight(), relative.getZ() + 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(facing));
        double front = crane.front();
        double left = crane.left();
        int rotation = crane.girderRotation();

        pose.pushPose();
        int span;
        if (rotation == 0 || rotation == 180) {
            span = crane.frontSpan() + crane.backSpan() + 1;
            pose.translate(rotation == 0 ? crane.backSpan() : -crane.frontSpan(), 0, left);
        } else {
            span = crane.leftSpan() + crane.rightSpan() + 1;
            pose.translate(-front, 0, rotation == 90 ? -crane.rightSpan() : crane.leftSpan());
        }
        pose.mulPose(Axis.YP.rotationDegrees(rotation));
        for (int i = 0; i < span; i++) {
            model.renderPart(pose, buffer, "Girder", CRANE_TEXTURE, light, overlay);
            pose.translate(-1, 0, 0);
        }
        pose.popPose();

        pose.translate(-front, 0, left);
        pose.mulPose(Axis.YP.rotationDegrees(rotation));
        model.renderPart(pose, buffer, "Main", CRANE_TEXTURE, light, overlay);
        model.renderPart(pose, buffer, "Tube", CRANE_TEXTURE, light, overlay);
        model.renderPart(pose, buffer, "Carriage", CRANE_TEXTURE, light, overlay);
        pose.translate(0, -3.25 * (1 - crane.liftFraction()), 0);
        model.renderPart(pose, buffer, "Lift", CRANE_TEXTURE, light, overlay);
        pose.popPose();
    }
}