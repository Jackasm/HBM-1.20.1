package com.hbm.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.hbm.util.ResLocation;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class TitleAtmosphere {
    private static final ResourceLocation SNOW = ResLocation.ResLocation("minecraft", "textures/environment/snow.png");
    private static final int SNOW_WIDTH = 64;
    private static final int SNOW_HEIGHT = 256;

    private TitleAtmosphere() {}

    public static void draw(GuiGraphics gui, int scene, int x, int y, int w, int h, float fade) {
        ParticleStatus setting = Minecraft.getInstance().options.particles().get();
        if (setting == ParticleStatus.MINIMAL || fade <= 0) return;
        double time = Util.getMillis() / 1000.0;
        int width = gui.guiWidth() * 4, height = gui.guiHeight() * 4;
        // Четверти экранной координаты сглаживают движение при большом масштабе интерфейса.
        gui.pose().pushPose();
        gui.pose().scale(0.25F, 0.25F, 1);
        if (scene == 1) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (setting == ParticleStatus.ALL) {
                drawSnow(gui, width, height, time, Math.max(1, height / 3), 0.05, 0.32F * fade);
            }
            drawSnow(gui, width, height, time + 2.5, Math.max(1, height / 2), 0.11, 0.52F * fade);
            gui.setColor(1, 1, 1, 1);
            RenderSystem.disableBlend();
            gui.pose().popPose();
            return;
        }

        int limit = setting == ParticleStatus.DECREASED ? 27 : 54;
        gui.drawManaged(() -> {
            for (int i = 0; i < limit; i++) {
                double depth = (i * 43 % 101) / 101.0;
                double phase = i * 2.39996;
                double gust = Math.sin(time * 0.8 + phase);
                double u = i * 0.618034 + time * 0.026 * (1 + depth) + gust * 0.009;
                double v = i * 0.754878 - time * 0.012 + gust * 0.018;
                u -= Math.floor(u);
                v -= Math.floor(v);
                int px = (int) (width * u);
                int py = (int) (height * (0.48 + 0.52 * v));
                double edges = Math.min(1, 12 * Math.min(Math.min(u, 1-u), Math.min(v, 1-v)));
                int opacity = (int) (fade * edges * (35 + depth * 90));
                int size = Math.max(1, (int) (height * (0.001 + 0.003 * depth * depth)));
                gui.fill(px, py, px + size, py + size, (opacity << 24) | 0xffda90);
            }
            if (scene == 2) {
                // Anchor the beacon to the antenna, including when the image is cropped.
                int bx = Math.round(4 * (x + w * 401F / 1672));
                int by = Math.round(4 * (y + h * 40F / 941));
                double pulse = Math.pow(0.5 + 0.5 * Math.cos(time * 2.7), 10);
                for (int i = 4; i > 0; i--) {
                    int r = Math.max(1, Math.round(i * h * 0.009F));
                    int a = (int) (fade * pulse * 240 / (i * i));
                    gui.fill(bx-r, by-r, bx+r, by+r, (a << 24) | 0xff3721);
                }
            }
        });
        gui.pose().popPose();
    }

    private static void drawSnow(GuiGraphics gui, int width, int height, double time,
                                 int tileWidth, double speed, float opacity) {
        int tileHeight = tileWidth * SNOW_HEIGHT / SNOW_WIDTH;
        int xOffset = (int) ((0.5 + 0.4 * Math.sin(time * 0.35)) * tileWidth);
        int yOffset = (int) ((time * speed * height) % tileHeight);
        gui.setColor(1, 1, 1, opacity);
        for (int y = yOffset - tileHeight; y < height; y += tileHeight) {
            for (int x = xOffset - tileWidth; x < width; x += tileWidth) {
                gui.blit(SNOW, x, y, tileWidth, tileHeight, 0, 0,
                        SNOW_WIDTH, SNOW_HEIGHT, SNOW_WIDTH, SNOW_HEIGHT);
            }
        }
    }
}
