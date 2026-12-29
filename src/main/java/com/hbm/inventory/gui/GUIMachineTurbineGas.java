package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineTurbineGas;
import com.hbm.tileentity.machine.TileEntityMachineTurbineGas;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/** GUI газовой турбины. Фон из 1.7.10 (gui_turbinegas.png). */
public class GUIMachineTurbineGas extends AbstractContainerScreen<ContainerMachineTurbineGas> {

    private boolean draggingThrottle;
    private int lastSliderSent = -1;

    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/machine/gui_turbinegas.png");

    public GUIMachineTurbineGas(ContainerMachineTurbineGas menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 223;
    }


    private void sendControl(int id) {
        if (minecraft != null && minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    private void setSlider(double mouseY) {
        int slider = Math.max(0, Math.min(60, (int) Math.round(topPos + 100 - mouseY)));
        if (slider != lastSliderSent) {
            lastSliderSent = slider;
            sendControl(slider + 2);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            double dx = mouseX - (leftPos + 88);
            double dy = mouseY - (topPos + 40);
            if (dx * dx + dy * dy <= 64) {
                sendControl(0);
                return true;
            }
            if (mouseX >= leftPos + 74 && mouseX < leftPos + 103
                    && mouseY >= topPos + 86 && mouseY < topPos + 99) {
                sendControl(1);
                return true;
            }
            if (mouseX >= leftPos + 36 && mouseX < leftPos + 52
                    && mouseY >= topPos + 37 && mouseY <= topPos + 103) {
                draggingThrottle = true;
                lastSliderSent = -1;
                setSlider(mouseY);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && draggingThrottle) {
            setSlider(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingThrottle) {
            setSlider(mouseY);
            draggingThrottle = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getBlockEntity(menu.getPos()) instanceof TileEntityMachineTurbineGas te)) return;
        te.tanks[0].renderTankInfo(graphics, mouseX, mouseY, leftPos + 8, topPos + 17, 16, 48);
        te.tanks[1].renderTankInfo(graphics, mouseX, mouseY, leftPos + 8, topPos + 71, 16, 32);
        te.tanks[2].renderTankInfo(graphics, mouseX, mouseY, leftPos + 147, topPos + 62, 16, 36);
        te.tanks[3].renderTankInfo(graphics, mouseX, mouseY, leftPos + 147, topPos + 22, 16, 36);
        if (mouseX >= leftPos + 133 && mouseX < leftPos + 141
                && mouseY >= topPos + 23 && mouseY < topPos + 95)
            graphics.renderTooltip(font, Component.literal("Temperature: " + te.temp + "°C"), mouseX, mouseY);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (!(level.getBlockEntity(menu.getPos()) instanceof TileEntityMachineTurbineGas te)) return;
        // Оригинальный HBM 1.7.10: четыре бака, нижние координаты полос.
        te.tanks[0].renderTank(graphics, leftPos + 8, topPos + 65, 16, 48);
        te.tanks[1].renderTank(graphics, leftPos + 8, topPos + 103, 16, 32);
        te.tanks[2].renderTank(graphics, leftPos + 147, topPos + 98, 16, 36);
        te.tanks[3].renderTank(graphics, leftPos + 147, topPos + 58, 16, 36);
        // Декоративные элементы оригинального атласа (не серые fill-прямоугольники).
        // В порте пока есть только operational, но нет трёхступенчатого
        // состояния 1.7.10 (offline/startup/online): показываем красный/зелёный.
        graphics.blit(TEXTURE, leftPos + 80, topPos + 32,
                te.state == 1 ? 210 : te.state == -1 ? 194 : 178, 38, 16, 16);
        graphics.blit(TEXTURE, leftPos + 74, topPos + 86,
                194, te.autoMode ? 11 : 24, 29, 13);

        // Original circular RPM gauge: atlas (176,64), 48x48, fill 0..100%. 
        drawRpmGauge(graphics, te.rpm);

        // Термометр 2x64: UV 176..178, V 0..64, температура 0..800°C.
        int heat = Math.max(0, Math.min(64, te.temp * 64 / 800));
        if (heat > 0)
            graphics.blit(TEXTURE, leftPos + 136, topPos + 92 - heat,
                    176, 64 - heat, 2, heat);

        // Ползунок оригинала: ход 60 пикселей, снизу вверх.
        int slider = Math.max(0, Math.min(60, te.powerSliderPos));
        graphics.blit(TEXTURE, leftPos + 36, topPos + 97 - slider,
                178, 0, 16, 6);

        // Накопитель энергии: исходная полоса 142x16 (UV 0,223).
        int power = te.getMaxPower() <= 0 ? 0
                : (int) Math.min(142, Math.max(0L, te.powerBuffer) * 142.0D / te.getMaxPower());
        if (power > 0)
            graphics.blit(TEXTURE, leftPos + 26, topPos + 109, 0, 223, power, 16);

        // Оригинальный цифровой индикатор: 7 разрядов, 5x11 каждый.
        // В исходном GUI показывается 20 * instantPowerOutput (HE/s).
        long output = Math.min(9_999_999L, Math.max(0L, te.instantPowerOutput) * 20L);
        String digits = Long.toString(output);
        int leading = 7 - digits.length();
        for (int i = 0; i < 7; i++) {
            int uv = i < leading ? 244 : 194 + (digits.charAt(i - leading) - '0') * 5;
            graphics.blit(TEXTURE, leftPos + 65 + i * 7, topPos + 71, uv, 0, 5, 11);
        }
    }

    /**
     * Original HBM 270-degree RPM dial. The visible sector starts at the
     * lower-left corner, sweeps through the top, and ends lower-right.
     */
    private void drawRpmGauge(GuiGraphics graphics, int rpm) {
        double progress = Math.max(0.0D, Math.min(1.0D, rpm / 100.0D));
        if (progress <= 0.0D) return;

        float x = leftPos + 64.0F;
        float y = topPos + 16.0F;
        float cx = x + 24.0F;
        float cy = y + 24.0F;
        Matrix4f pose = graphics.pose().last().pose();

        // Screen-space angles: 135 degrees is bottom-left, 405 bottom-right.
        // The arc moves clockwise in screen coordinates, as in the original.
        int segments = Math.max(1, (int) Math.ceil(progress * 96.0D));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, TEXTURE);
        RenderSystem.disableCull();

        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX);
        for (int i = 0; i < segments; i++) {
            double angle0 = Math.toRadians(135.0D + 270.0D * progress * i / segments);
            double angle1 = Math.toRadians(135.0D + 270.0D * progress * (i + 1) / segments);
            float[] edge0 = dialEdge(cx, cy, angle0);
            float[] edge1 = dialEdge(cx, cy, angle1);

            // Reverse winding to match the original GUI tessellator.
            builder.vertex(pose, edge1[0], edge1[1], 0.0F)
                    .uv((176.0F + edge1[0] - x) / 256.0F,
                            (64.0F + edge1[1] - y) / 256.0F).endVertex();
            builder.vertex(pose, cx, cy, 0.0F)
                    .uv(200.0F / 256.0F, 88.0F / 256.0F).endVertex();
            builder.vertex(pose, edge0[0], edge0[1], 0.0F)
                    .uv((176.0F + edge0[0] - x) / 256.0F,
                            (64.0F + edge0[1] - y) / 256.0F).endVertex();
        }
        BufferUploader.drawWithShader(builder.end());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static float[] dialEdge(float cx, float cy, double angle) {
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        double scale = 24.0D / Math.max(Math.abs(dx), Math.abs(dy));
        return new float[] {(float) (cx + dx * scale), (float) (cy + dy * scale)};
    }

}
