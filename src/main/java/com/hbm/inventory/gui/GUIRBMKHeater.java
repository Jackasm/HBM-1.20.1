package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerRBMKHeater;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class GUIRBMKHeater extends AbstractContainerScreen<ContainerRBMKHeater> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/gui/reactors/gui_rbmk_heater.png");

    public GUIRBMKHeater(ContainerRBMKHeater menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 186;
        inventoryLabelY = 92;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        menu.feed().renderTank(graphics, leftPos + 68, topPos + 82, 14, 58);
        menu.product().renderTank(graphics, leftPos + 126, topPos + 82, 14, 58);
        graphics.blit(TEXTURE, leftPos + 72, topPos + 72, 176, 0, 10, 10);
        graphics.blit(TEXTURE, leftPos + 130, topPos + 72, 186, 0, 10, 10);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        menu.feed().renderTankInfo(graphics, mouseX, mouseY, leftPos + 68, topPos + 24, 16, 58);
        menu.product().renderTankInfo(graphics, mouseX, mouseY, leftPos + 126, topPos + 24, 16, 58);
    }
}