package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFurnaceBrick;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class GUIFurnaceBrick extends AbstractContainerScreen<ContainerFurnaceBrick> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/gui/processing/gui_furnace_brick.png");

    public GUIFurnaceBrick(ContainerFurnaceBrick menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int flame = menu.flame();
        if (flame > 0) graphics.blit(TEXTURE, leftPos + 62, topPos + 67 - flame, 176, 13 - flame, 14, flame);
        int arrow = menu.arrow();
        if (arrow > 0) graphics.blit(TEXTURE, leftPos + 85, topPos + 34, 176, 14, arrow, 16);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
