package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.RenderType;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public final class RenderRBMKConsole implements BlockEntityRenderer<TileEntityRBMKConsole> {
    private final Font font;

    public RenderRBMKConsole(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    @Override
    public void render(@NotNull TileEntityRBMKConsole console, float partialTick, @NotNull PoseStack pose,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        float angle = switch (console.getBlockState().getValue(BlockDummyable.FACING)) {
            case NORTH -> 90;
            case WEST -> 180;
            case SOUTH -> 270;
            default -> 0;
        };
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.translate(0.5, 0, 0);
        HBMResourceManager.rbmk_console.renderAll(pose, buffer, HBMResourceManager.rbmk_console_tex, light, overlay);
        drawMap(console, pose, buffer);
        drawMonitors(console, pose, buffer);
        pose.popPose();
    }

    private static void drawMap(TileEntityRBMKConsole console, PoseStack pose, MultiBufferSource buffer) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-90));
        var vertices = buffer.getBuffer(RenderType.debugQuads());
        var matrix = pose.last().pose();
        int grid = TileEntityRBMKConsole.GRID_SIZE;
        for (int i = 0; i < TileEntityRBMKConsole.CELL_COUNT; i++) {
            int background = console.mapBackground(i);
            if (background == 0) continue;
            float x = 0.875F - (i % grid) * 0.125F;
            float y = 3.625F - (i / grid) * 0.125F;
            RenderRBMKDisplay.quad(vertices, matrix, x, y, 0.3725F, 0.046875F, background);
            int indicator = console.mapIndicator(i);
            if (indicator != 0) RenderRBMKDisplay.quad(vertices, matrix, x, y, 0.3625F, 0.03125F, indicator);
        }
        pose.popPose();
    }

    private void drawMonitors(TileEntityRBMKConsole console, PoseStack pose, MultiBufferSource buffer) {
        for (int slot = 0; slot < TileEntityRBMKConsole.SCREEN_COUNT; slot++) {
            var line = console.screenText(slot);
            if (line.getString().isEmpty()) continue;
            pose.pushPose();
            pose.translate(-0.42, 3.5 - 0.75 * (slot / 2), slot % 2 == 0 ? 1.75 : -1.75);
            pose.mulPose(Axis.YP.rotationDegrees(90));
            int width = font.width(line);
            float scale = Math.min(0.03F, 0.8F / Math.max(width, 1));
            pose.scale(scale, -scale, scale);
            font.drawInBatch(line, -width / 2F, -font.lineHeight / 2F, 0x69F285, false,
                    pose.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, 0xF000F0);
            pose.popPose();
        }
    }
}
