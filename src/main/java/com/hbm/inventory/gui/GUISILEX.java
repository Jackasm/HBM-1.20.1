package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerSILEX;
import com.hbm.items.machine.ItemFELCrystal.EnumWavelengths;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUISILEX extends AbstractContainerScreen<ContainerSILEX> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_silex.png");
    public GUISILEX(ContainerSILEX menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = 222;
        inventoryLabelY = 128;
    }
    @Override protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        var tile = menu.tile;
        int p = Math.max(0, Math.min(69, tile.progress * 69 / tile.PROCESS_TIME));
        int f = Math.max(0, Math.min(52, tile.fill * 52 / tile.MAX_FILL));
        int i = Math.max(0, Math.min(52, tile.tank.getFill() * 52 / tile.tank.getMaxFill()));
        if (i > 0) g.blit(TEXTURE, leftPos + 7, topPos + 41, 176, 118, 54, 9);
        g.blit(TEXTURE, leftPos + 45, topPos + 82, 176, 0, p, 43);
        g.blit(TEXTURE, leftPos + 26, topPos + 124 - f, 176, 109 - f, 16, f);
        g.blit(TEXTURE, leftPos + 8, topPos + 42, 176, 43, i, 7);
        if (tile.mode != EnumWavelengths.NULL) {
            double freq = .1 * Math.pow(2, tile.mode.ordinal());
            int color = tile.mode == EnumWavelengths.VISIBLE ? java.awt.Color.HSBtoRGB((tile.getLevel().getGameTime() % 50) / 50F, .5F, 1F) : tile.mode.guiColor;
            for (int x = 0; x < 84; x++) {
                int y = (int)(8 * Math.sin(freq * (x + tile.getLevel().getGameTime())));
                g.fill(leftPos + 81 + x, topPos + 46 + y, leftPos + 82 + x, topPos + 49 + y, color | 0xFF000000);
            }
        }
    }
    @Override protected void renderLabels(GuiGraphics g, int x, int y) {
        g.drawString(font, title, 34 - font.width(title) / 2, 8, 0x404040, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
        if (menu.tile.mode != EnumWavelengths.NULL) {
            Component mode = Component.translatable(menu.tile.mode.name);
            g.drawString(font, mode, 132 - font.width(mode) / 2, 16, menu.tile.mode.guiColor, false);
        }
    }
    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        renderBackground(g);
        super.render(g, x, y, partial);
        renderTooltip(g, x, y);
        var material = menu.tile.currentMaterial;
        if (!material.isEmpty() && isHovering(27, 72, 16, 52, x, y)) {
            Component name = material.getHoverName();
            if (material.is(com.hbm.items.ModItems.FLUID_ICON.get()) && material.hasTag()) {
                name = Component.literal(material.getTag().getString("silexFluid").toUpperCase(java.util.Locale.ROOT));
            }
            g.renderComponentTooltip(font, java.util.List.of(
                    Component.literal(menu.tile.fill + "/" + menu.tile.MAX_FILL + " mB"), name), x, y);
        }
        if (isHovering(10, 92, 12, 12, x, y))
            g.renderTooltip(font, Component.translatable("gui.hbm.silex.void_contents"), x, y);
        if (isHovering(8, 42, 52, 7, x, y)) g.renderTooltip(font, Component.literal(menu.tile.tank.getFill() + "/" + menu.tile.tank.getMaxFill() + " mB"), x, y);
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && isHovering(10, 92, 12, 12, x, y)) {
            if (minecraft == null || minecraft.gameMode == null) return false;
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
}
