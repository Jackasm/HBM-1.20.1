package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPWR;
import com.hbm.tileentity.machine.pwr.PWRProcess;
import com.hbm.tileentity.machine.pwr.TileEntityPWRController;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.Locale;

/** Экран PWR на оригинальном GUI-атласе с вводом управления через меню. */
public class GUIPWR extends AbstractContainerScreen<ContainerPWR> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/reactors/gui_pwr.png");
    private EditBox field;

    public GUIPWR(ContainerPWR menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = 188;
    }

    private TileEntityPWRController core() {
        if (minecraft == null || minecraft.level == null) return null;
        return minecraft.level.getBlockEntity(menu.getPos()) instanceof TileEntityPWRController core ? core : null;
    }

    @Override protected void init() {
        super.init();
        field = new EditBox(font, leftPos + 57, topPos + 62, 30, 10,
                Component.translatable("hbm.pwr.rod_target"));
        field.setBordered(false);
        field.setTextColor(0x00ff00);
        field.setMaxLength(3);
        field.setFilter(s -> s.matches("[0-9]{0,3}"));
        TileEntityPWRController core = core();
        field.setValue(Integer.toString(core == null ? 0 : (int) (100 - core.getProcess().rodTarget)));
        addRenderableWidget(field);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && over(x, y, 88, 58, 18, 18)) {
            if (!field.getValue().isEmpty() && minecraft != null && minecraft.gameMode != null) {
                int percent = Mth.clamp(Integer.parseInt(field.getValue()), 0, 100);
                field.setValue(Integer.toString(percent));
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, percent);
            }
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, playerInventoryTitle, 8, imageHeight - 94, 4210752, false);
        TileEntityPWRController core = core();
        if (core == null) return;
        String flux = String.format(Locale.US, "%,.1f", core.getProcess().flux);
        graphics.pose().pushPose();
        graphics.pose().scale(0.8F, 0.8F, 1);
        graphics.drawString(font, flux, 206 - font.width(flux), 80, 0x00ff00, false);
        graphics.pose().popPose();
    }

    @Override protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        TileEntityPWRController core = core();
        if (core == null) return;
        PWRProcess p = core.getProcess();
        if (p.tripped || p.coreHeat > p.displayedCapacity * 0.8 || p.hullHeat > PWRProcess.BASE_CAPACITY * 0.8)
            graphics.blit(TEXTURE, leftPos + 147, topPos, 176, 14, 26, 26);
        int progress = p.fuel == null ? 0 : Mth.clamp((int) (p.progress * 33 / p.fuel.yield()), 0, 33);
        if (progress > 0) graphics.blit(TEXTURE, leftPos + 54, topPos + 33, 176, 0, progress, 14);
        int rods = Mth.clamp((int) (p.rodLevel * 52 / 100), 0, 52);
        if (rods > 0) graphics.blit(TEXTURE, leftPos + 53, topPos + 54, 176, 40, rods, 2);
        gauge(graphics, leftPos + 124, topPos + 40, (double) p.coreHeat / p.displayedCapacity);
        gauge(graphics, leftPos + 160, topPos + 40, (double) p.hullHeat / PWRProcess.BASE_CAPACITY);
        if (p.fuel != null && p.amount > 0) {
            ItemStack loaded = p.fuel.fresh();
            graphics.renderItem(loaded, leftPos + 89, topPos + 5);
        }
        // Вместимость активной зоны видна даже без загруженного топлива.
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos + 89, topPos + 20, 200);
        graphics.pose().scale(0.5F, 0.5F, 1);
        graphics.drawString(font, p.amount + "/" + p.displayedRods, 0, 0, 0xffff00, true);
        graphics.pose().popPose();
        core.getCold().renderTank(graphics, leftPos + 8, topPos + 57, 16, 52);
        core.getHot().renderTank(graphics, leftPos + 26, topPos + 57, 16, 52);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partial);
        renderTooltip(graphics, mouseX, mouseY);
        TileEntityPWRController core = core();
        if (core == null) return;
        PWRProcess p = core.getProcess();
        if (over(mouseX, mouseY, 115, 31, 18, 18))
            graphics.renderTooltip(font, Component.translatable("hbm.pwr.core_heat", p.coreHeat, p.displayedCapacity), mouseX, mouseY);
        else if (over(mouseX, mouseY, 151, 31, 18, 18))
            graphics.renderTooltip(font, Component.translatable("hbm.pwr.hull_heat", p.hullHeat, PWRProcess.BASE_CAPACITY), mouseX, mouseY);
        else if (over(mouseX, mouseY, 52, 31, 36, 18))
            graphics.renderTooltip(font, Component.literal((p.fuel == null ? 0 : (int) (100 * p.progress / p.fuel.yield())) + "%"), mouseX, mouseY);
        else if (over(mouseX, mouseY, 52, 53, 54, 4))
            graphics.renderTooltip(font, Component.translatable("hbm.pwr.rod_level", (int) (100 - p.rodLevel)), mouseX, mouseY);
        else if (p.fuel != null && over(mouseX, mouseY, 88, 4, 18, 18))
            graphics.renderTooltip(font, p.fuel.fresh(), mouseX, mouseY);
        core.getCold().renderTankInfo(graphics, mouseX, mouseY, leftPos + 8, topPos + 5, 16, 52);
        core.getHot().renderTankInfo(graphics, mouseX, mouseY, leftPos + 26, topPos + 5, 16, 52);
    }

    private boolean over(double x, double y, int dx, int dy, int w, int h) {
        return x >= leftPos + dx && x < leftPos + dx + w && y >= topPos + dy && y < topPos + dy + h;
    }

    private void gauge(GuiGraphics graphics, int x, int y, double value) {
        graphics.flush();
        double angle = Math.toRadians(45 + 270 * Mth.clamp(value, 0, 1));
        Matrix4f matrix = graphics.pose().last().pose();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.disableCull();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        for (int pass = 0; pass < 2; pass++) {
            double scale = pass == 0 ? 1.5 : 1;
            int red = pass == 0 ? 0 : 127;
            for (double[] point : new double[][]{{0, 5}, {1, -2}, {-1, -2}}) {
                float px = (float) (x + scale * (point[0] * Math.cos(angle) - point[1] * Math.sin(angle)));
                float py = (float) (y + scale * (point[0] * Math.sin(angle) + point[1] * Math.cos(angle)));
                buffer.vertex(matrix, px, py, 0).color(red, 0, 0, 255).endVertex();
            }
        }
        BufferUploader.drawWithShader(buffer.end());
        RenderSystem.enableCull();
    }
}
