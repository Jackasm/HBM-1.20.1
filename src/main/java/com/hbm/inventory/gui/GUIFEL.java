package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFEL;
import com.hbm.items.machine.ItemFELCrystal.EnumWavelengths;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUIFEL extends AbstractContainerScreen<ContainerFEL> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/machine/gui_fel.png");
    public GUIFEL(ContainerFEL menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 203;
        imageHeight = 169;
        inventoryLabelY = 71;
    }
    @Override protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        var tile = menu.tile;
        if (tile.isOn) g.blit(TEXTURE, leftPos + 142, topPos + 41, 203, 0, 29, 17);
        int k = (int)(tile.power * 113 / tile.getMaxPower());
        g.blit(TEXTURE, leftPos + 182, topPos + 140 - k, 203, 130 - k, 16, k);
        if (tile.isOn && tile.mode != EnumWavelengths.NULL && tile.distance > 0) {
            int color = tile.mode == EnumWavelengths.VISIBLE ? java.awt.Color.HSBtoRGB((tile.getLevel().getGameTime() % 50) / 50F, .5F, 1F) : tile.mode.guiColor;
            g.fill(leftPos + 113, topPos + 29, leftPos + 135, topPos + 34, color | 0xFF000000);
            g.fill(leftPos + 1, topPos + 29, leftPos + 4, topPos + 34, color | 0xFF000000);
        }
    }
    @Override protected void renderLabels(GuiGraphics g, int x, int y) {
        g.drawString(font, title, (imageWidth - font.width(title)) / 2, 7, 0xFFFFFF, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
        if (menu.tile.isOn) g.drawString(font, menu.tile.missingValidSilex ? "ERR." : "LIVE", 147, 9, menu.tile.missingValidSilex ? 0xFF0000 : 0x00FF00, false);
    }
    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        renderBackground(g);
        super.render(g, x, y, partial);
        renderTooltip(g, x, y);
        if (isHovering(182, 27, 16, 113, x, y)) g.renderTooltip(font, Component.literal(menu.tile.power + "/" + menu.tile.getMaxPower() + " HE"), x, y);
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && isHovering(142, 41, 29, 17, x, y)) {
            if (minecraft == null || minecraft.gameMode == null) return false;
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 2);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
}
