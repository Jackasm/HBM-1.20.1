package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerBlastFurnace;
import com.hbm.tileentity.machine.TileEntityBlastFurnace;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import static com.hbm.util.ResLocation.ResLocation;

public class GUIBlastFurnace extends AbstractContainerScreen<ContainerBlastFurnace> {
    public static final ResourceLocation TEXTURE = ResLocation("textures/gui/processing/gui_blast_furnace.png");

    public GUIBlastFurnace(ContainerBlastFurnace container, Inventory inventory, Component title) {
        super(container, inventory, title);
        imageHeight = 222;
        inventoryLabelY = 128;
        titleLabelY = 6;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int fuel = Math.round(menu.getFuel() * 26F / TileEntityBlastFurnace.MAX_FUEL);
        int progress = Math.round(menu.getProgress() * (88 - fuel));
        graphics.blit(TEXTURE, leftPos + 62, topPos + 106 - progress - fuel, 176, 102 - progress - fuel, 56, progress);
        graphics.blit(TEXTURE, leftPos + 62, topPos + 106 - fuel, 176, 128 - fuel, 56, fuel);
        if (menu.getSpeed() > 0) graphics.blit(TEXTURE, leftPos + 81, topPos + 64, 176, 0, 14, 14);

        var furnace = menu.getFurnace();
        drawGauge(graphics, 80, furnace.getBlastTank().getFill(), furnace.getBlastTank().getMaxFill());
        drawGauge(graphics, 26, furnace.getFlueTank().getFill(), furnace.getFlueTank().getMaxFill());
    }

    private void drawGauge(GuiGraphics graphics, int y, int fill, int capacity) {
        double angle = Math.toRadians(225 - 270.0 * fill / capacity);
        int x = leftPos + 34;
        y += topPos;
        int endX = x + Math.round((float) Math.cos(angle) * 6);
        int endY = y - Math.round((float) Math.sin(angle) * 6);
        for (int i = 0; i <= 6; i++) {
            int px = x + Math.round((endX - x) * i / 6F);
            int py = y + Math.round((endY - y) * i / 6F);
            graphics.fill(px, py, px + 1, py + 1, 0xFF800000);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth - font.width(title)) / 2, titleLabelY, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        var furnace = menu.getFurnace();
        furnace.getBlastTank().renderTankInfo(graphics, mouseX, mouseY, leftPos + 25, topPos + 71, 18, 18);
        furnace.getFlueTank().renderTankInfo(graphics, mouseX, mouseY, leftPos + 25, topPos + 17, 18, 18);
        if (isHovering(79, 62, 18, 18, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.hbm.blast_furnace.speed", menu.getSpeed()), mouseX, mouseY);
        } else if (isHovering(80, 81, 16, 16, mouseX, mouseY) && !menu.getSlot(0).hasItem()
                && menu.getCarried().isEmpty()) {
            graphics.renderComponentTooltip(font, furnace.burnModule.getHeatDesc(), mouseX, mouseY);
        } else if (isHovering(62, 100, 56, 7, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("hbm.text.fuel", menu.getFuel(), TileEntityBlastFurnace.MAX_FUEL), mouseX, mouseY);
        }
    }
}
