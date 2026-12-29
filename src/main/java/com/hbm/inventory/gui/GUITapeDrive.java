package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerTapeDrive;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class GUITapeDrive extends AbstractContainerScreen<ContainerTapeDrive> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/gui/gui_tape_drive.png");

    public GUITapeDrive(ContainerTapeDrive menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageHeight = 186;
        inventoryLabelY = 92;
        titleLabelY = 6;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int x, int y) {
        graphics.drawString(font, title, (imageWidth - font.width(title)) / 2, titleLabelY, 0xFFFFFF, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }

    @Override public void render(GuiGraphics graphics, int x, int y, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, x, y, partialTick);
        renderTooltip(graphics, x, y);
    }
}
