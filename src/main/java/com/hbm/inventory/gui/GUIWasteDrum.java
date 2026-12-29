package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerWasteDrum;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUIWasteDrum extends AbstractContainerScreen<ContainerWasteDrum> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/gui_waste_drum.png");

    public GUIWasteDrum(ContainerWasteDrum menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = 189;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }
    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, 4210752, false);
        graphics.drawString(font, playerInventoryTitle, 8, imageHeight - 91, 4210752, false);
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partial);
        renderTooltip(graphics, mouseX, mouseY);
        int x = leftPos - 16, y = topPos + 36;
        graphics.fill(x, y, x + 16, y + 16, 0xFF373737);
        graphics.drawString(font, "?", x + 5, y + 4, 0xFFFFFF, false);
        if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16)
            graphics.renderTooltip(font, Component.translatable("hbm.fuel_pool.info"), mouseX, mouseY);
    }
}
