package com.hbm.inventory.gui;

import static com.hbm.util.ResLocation.ResLocation;

import com.hbm.inventory.container.ContainerDroneCrate;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUIDroneCrate extends AbstractContainerScreen<ContainerDroneCrate> {
    private static final ResourceLocation TEXTURE =
            ResLocation("textures/gui/storage/gui_crate_drone.png");

    public GUIDroneCrate(ContainerDroneCrate menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageHeight = 185;
        inventoryLabelY = 91;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int x, int y) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        g.blit(TEXTURE, leftPos + 151, topPos + 16, 194, menu.items() ? 0 : 18, 18, 18);
        g.blit(TEXTURE, leftPos + 151, topPos + 52, 176, menu.sending() ? 18 : 0, 18, 18);
        int h = menu.amount() * 34 / 64000;
        g.fill(
                leftPos + 125,
                topPos + 51 - h,
                leftPos + 141,
                topPos + 51,
                0xff000000 | menu.color());
    }

    private int button(double x, double y) {
        return isHovering(151, 16, 18, 18, x, y) ? 0 : isHovering(151, 52, 18, 18, x, y) ? 1 : -1;
    }

    @Override
    public boolean mouseClicked(double x, double y, int key) {
        int id = button(x, y);
        if (id >= 0 && key == 0) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
            return true;
        }
        return super.mouseClicked(x, y, key);
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float partial) {
        renderBackground(g);
        super.render(g, x, y, partial);
        renderTooltip(g, x, y);
        int id = button(x, y);
        if (id >= 0)
            g.renderTooltip(
                    font,
                    Component.translatable(
                            "hbm.drone."
                                    + (id == 0
                                            ? (menu.items() ? "items" : "fluid")
                                            : (menu.sending() ? "send" : "receive"))),
                    x,
                    y);
        if (isHovering(125, 17, 16, 34, x, y))
            g.renderTooltip(font, Component.translatable("hbm.drone.tank", menu.amount()), x, y);
    }
}
