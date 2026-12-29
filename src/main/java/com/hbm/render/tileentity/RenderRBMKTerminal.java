package com.hbm.render.tileentity;

import com.hbm.blocks.machine.rbmk.RBMKMiniPanel;
import com.hbm.inventory.gui.RBMKTerminalScreen;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKTerminal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class RenderRBMKTerminal implements BlockEntityRenderer<TileEntityRBMKTerminal> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/models/network/terminal.png");
    private final Font font;

    public RenderRBMKTerminal(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    @Override
    public void render(TileEntityRBMKTerminal terminal, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        RenderRBMKDisplay.face(pose, terminal.getBlockState().getValue(RBMKMiniPanel.FACING));
        pose.pushPose();
        pose.translate(0.5, 0, 0.25);
        pose.mulPose(Axis.YP.rotationDegrees(90));
        HBMResourceManager.rbmk_terminal.renderAll(pose, buffer, TEXTURE, light, overlay);
        pose.popPose();

        pose.translate(0.165, 0.843, 0.186F);
        pose.scale(0.0039F, -0.0039F, 0.0039F);
        int color = terminal.repeating() ? 0xFFB36B : 0x8EFFA4;
        for (int i = 0; i < TileEntityRBMKTerminal.HISTORY_SIZE; i++) {
            String line = terminal.line(TileEntityRBMKTerminal.HISTORY_SIZE - 1 - i).getString();
            if (!line.isEmpty()) draw(pose, buffer, line, i * 10, color);
        }
        String draft = Minecraft.getInstance().screen instanceof RBMKTerminalScreen screen ? screen.draftFor(terminal) : "";
        draw(pose, buffer, "> " + draft, TileEntityRBMKTerminal.HISTORY_SIZE * 10, color);
        pose.popPose();
    }

    private void draw(PoseStack pose, MultiBufferSource buffer, String text, int y, int color) {
        font.drawInBatch(font.plainSubstrByWidth(text, 172), 0, y, color, false, pose.last().pose(),
                buffer, Font.DisplayMode.NORMAL, 0, 0xF000F0);
    }
}