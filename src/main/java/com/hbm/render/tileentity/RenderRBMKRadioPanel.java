package com.hbm.render.tileentity;

import com.hbm.blocks.machine.rbmk.RBMKMiniPanel;
import com.hbm.blocks.machine.rbmk.RBMKMiniPanel.Kind;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRadioPanel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class RenderRBMKRadioPanel implements BlockEntityRenderer<TileEntityRBMKRadioPanel> {
    private static final ResourceLocation KEYPAD = texture("keypad");
    private static final ResourceLocation LEVER = texture("lever");
    private static final ResourceLocation INDICATOR = texture("indicator");
    private static final ResourceLocation GAUGE = texture("gauge");
    private static final ResourceLocation NUMITRON = texture("numitron");
    private static final ResourceLocation WHITE = new ResourceLocation("hbm", "textures/misc/white.png");
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float SURFACE = 0.25F;

    private final Font font;

    public RenderRBMKRadioPanel(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    @Override
    public void render(TileEntityRBMKRadioPanel panel, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        RenderRBMKDisplay.face(pose, panel.getBlockState().getValue(RBMKMiniPanel.FACING));
        Kind kind = panel.kind();
        for (int i = 0; i < kind.count; i++) {
            var settings = panel.settings(i);
            if (!settings.active()) continue;
            float x = (i % kind.columns() + 0.5F) / kind.columns();
            float y = 1 - (i / kind.columns() + 0.5F) / kind.rows;
            if (kind == Kind.GRAPH) {
                drawGraph(panel, i, y, settings.color(), pose, buffer);
            } else {
                drawInstrument(panel, i, kind, x, y, settings.color(), pose, buffer, light, overlay);
            }

            if (kind == Kind.NUMITRON) {
                drawText(pose, buffer, panel.displayText(i), x, y + 0.037F, 0.184, 0.009F, settings.color());
            } else if (kind == Kind.GAUGE) {
                drawText(pose, buffer, Long.toString(panel.reading(i)), x, y - 0.09F, 0.176, 0.0045F, 0xFFFFFF);
            }

            if (!settings.label().isEmpty()) {
                String label = font.plainSubstrByWidth(settings.label(), kind == Kind.INDICATOR ? 51 : 58);
                float labelY = y - switch (kind) {
                    case GAUGE, KEYPAD, NUMITRON -> 0.188F;
                    case GRAPH -> 0.16F;
                    case LEVER -> 0.36F;
                    default -> 0.125F;
                };
                drawText(pose, buffer, label, x, labelY, 0.246, 0.005F, 0xFFFFFF);
            }
        }
        pose.popPose();
    }

    private static void drawInstrument(TileEntityRBMKRadioPanel panel, int index, Kind kind, float x, float y,
                                       int color, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        float originY = switch (kind) {
            case LEVER -> y - 0.5625F * 0.8F;
            case INDICATOR -> y - 0.5F * 0.68F;
            default -> y - 0.5625F;
        };
        pose.pushPose();
        pose.translate(x, originY, SURFACE);
        pose.mulPose(Axis.YP.rotationDegrees(90));
        if (kind == Kind.INDICATOR) pose.scale(0.68F, 0.68F, 0.68F);
        if (kind == Kind.LEVER) pose.scale(0.8F, 0.8F, 0.8F);

        switch (kind) {
            case KEYPAD -> {
                var model = HBMResourceManager.rbmk_panel_button;
                model.renderPart(pose, buffer, "Socket", KEYPAD, light, overlay);
                if (panel.lit(index)) pose.translate(-0.03125, 0, 0);
                drawTinted(model, "Button", KEYPAD, color, pose, buffer, light, overlay);
            }
            case LEVER -> {
                var model = HBMResourceManager.rbmk_panel_lever;
                model.renderPart(pose, buffer, "Base", LEVER, light, overlay);
                pose.translate(0.125, 0.5625, 0);
                pose.mulPose(Axis.ZP.rotationDegrees(-18 * panel.progress(index)));
                pose.translate(-0.125, -0.5625, 0);
                drawTinted(model, "Lever", LEVER, color, pose, buffer, light, overlay);
            }
            case INDICATOR -> {
                var model = HBMResourceManager.rbmk_panel_indicator;
                model.renderPart(pose, buffer, "Base", INDICATOR, light, overlay);
                boolean lit = panel.lit(index);
                int lens = lit ? color : (color >> 2) & 0x3F3F3F;
                drawTinted(model, "Light", INDICATOR, lens, pose, buffer, lit ? FULL_BRIGHT : light, overlay);
            }
            case GAUGE -> {
                var model = HBMResourceManager.rbmk_panel_gauge;
                model.renderPart(pose, buffer, "Gauge", GAUGE, light, overlay);
                pose.translate(0, 0.4375, -0.125);
                pose.mulPose(Axis.XP.rotationDegrees((float) (85 - 50 * panel.needleFraction(index))));
                pose.translate(0, -0.4375, 0.125);
                drawTinted(model, "Needle", WHITE, color, pose, buffer, FULL_BRIGHT, overlay);
            }
            case NUMITRON -> HBMResourceManager.rbmk_panel_numitron.renderPart(pose, buffer, "Plane", NUMITRON, light, overlay);
            default -> { }
        }
        pose.popPose();
    }

    private static void drawTinted(HFRWavefrontObject model, String part, ResourceLocation texture, int color,
                                   PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        model.renderPartColored(pose, buffer, part, texture, light, overlay,
                (color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("hbm", "textures/models/network/" + name + ".png");
    }

    private static void drawGraph(TileEntityRBMKRadioPanel panel, int index, float y, int color,
                                  PoseStack pose, MultiBufferSource buffer) {
        var vertices = buffer.getBuffer(RenderType.debugQuads());
        var matrix = pose.last().pose();
        rectangle(vertices, matrix, 0.06F, y - 0.135F, 0.94F, y + 0.135F, 0.249F, 0x52565A);
        rectangle(vertices, matrix, 0.08F, y - 0.12F, 0.92F, y + 0.12F, 0.248F, 0x121B1C);
        long minimum = panel.graphMinimum(index);
        long maximum = panel.graphMaximum(index);
        int last = TileEntityRBMKRadioPanel.GRAPH_SAMPLES - 1;
        float previous = graphHeight(panel.sample(index, 0), minimum, maximum, y);
        for (int j = 1; j <= last; j++) {
            float sample = graphHeight(panel.sample(index, j), minimum, maximum, y);
            line(vertices, matrix, 0.12F + (j - 1) * 0.76F / last, previous,
                    0.12F + j * 0.76F / last, sample, color);
            previous = sample;
        }
    }

    private static void rectangle(com.mojang.blaze3d.vertex.VertexConsumer vertices, org.joml.Matrix4f matrix,
                                  float left, float bottom, float right, float top, float depth, int color) {
        int red = color >> 16 & 255;
        int green = color >> 8 & 255;
        int blue = color & 255;
        vertices.vertex(matrix, left, bottom, depth).color(red, green, blue, 255).endVertex();
        vertices.vertex(matrix, left, top, depth).color(red, green, blue, 255).endVertex();
        vertices.vertex(matrix, right, top, depth).color(red, green, blue, 255).endVertex();
        vertices.vertex(matrix, right, bottom, depth).color(red, green, blue, 255).endVertex();
    }


    private void drawText(PoseStack pose, MultiBufferSource buffer, String text, float x, float y,
                          double depth, float scale, int color) {
        pose.pushPose();
        pose.translate(x, y, depth);
        pose.scale(-scale, -scale, scale);
        font.drawInBatch(text, -font.width(text) / 2F, 0, color, false, pose.last().pose(),
                buffer, Font.DisplayMode.NORMAL, 0, 0xF000F0);
        pose.popPose();
    }

    private static float graphHeight(long value, long minimum, long maximum, float center) {
        return center - 0.105F + (float) TileEntityRBMKRadioPanel.fraction(value, minimum, maximum) * 0.21F;
    }

    private static void line(com.mojang.blaze3d.vertex.VertexConsumer vertices, org.joml.Matrix4f matrix,
                             float x1, float y1, float x2, float y2, int color) {
        float length = (float) Math.hypot(x2 - x1, y2 - y1);
        if (length == 0) return;
        float dx = (y2 - y1) / length * 0.006F;
        float dy = (x1 - x2) / length * 0.006F;
        int red = color >> 16 & 255;
        int green = color >> 8 & 255;
        int blue = color & 255;
        vertices.vertex(matrix, x1 + dx, y1 + dy, 0.246F).color(red, green, blue, 255).endVertex();
        vertices.vertex(matrix, x2 + dx, y2 + dy, 0.246F).color(red, green, blue, 255).endVertex();
        vertices.vertex(matrix, x2 - dx, y2 - dy, 0.246F).color(red, green, blue, 255).endVertex();
        vertices.vertex(matrix, x1 - dx, y1 - dy, 0.246F).color(red, green, blue, 255).endVertex();
    }
}