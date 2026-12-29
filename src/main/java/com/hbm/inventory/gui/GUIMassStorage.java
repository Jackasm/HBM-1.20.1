package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMassStorage;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class GUIMassStorage extends AbstractContainerScreen<ContainerMassStorage> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/storage/gui_mass_storage.png");

    public GUIMassStorage(ContainerMassStorage menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 221;
        inventoryLabelY = 127;
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int x, int y) {
        var storage = menu.storage;
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int height = storage.count() * 88 / storage.capacity();
        g.blit(TEXTURE, leftPos + 97, topPos + 105 - height, 176, 88 - height, 16, height);
        if (storage.automatic()) g.blit(TEXTURE, leftPos + 80, topPos + 72, 192, 0, 14, 14);
        g.renderItem(storage.filter(), leftPos + 61, topPos + 53);
    }

    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        renderBackground(g);
        super.render(g, x, y, partial);
        renderTooltip(g, x, y);
        Component tip = null;
        if (isHovering(61, 53, 16, 16, x, y)) tip = Component.translatable("hbm.mass_storage.filter");
        if (isHovering(62, 72, 14, 14, x, y)) tip = Component.translatable("hbm.mass_storage.provide");
        if (isHovering(80, 72, 14, 14, x, y)) tip = Component.translatable("hbm.mass_storage.output");
        if (isHovering(96, 16, 18, 90, x, y)) tip = Component.literal(menu.storage.count() + " / " + menu.storage.capacity());
        if (tip != null) g.renderTooltip(font, tip, x, y);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        int action;
        if (isHovering(61, 53, 16, 16, x, y)) action = 0;
        else if (isHovering(62, 72, 14, 14, x, y)) action = hasShiftDown() ? 2 : 1;
        else if (isHovering(80, 72, 14, 14, x, y)) action = 3;
        else return super.mouseClicked(x, y, button);
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
        return true;
    }
}
