package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerBombMulti;
import com.hbm.tileentity.bomb.TileEntityBombMulti.Modifier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class GUIBombMulti extends AbstractContainerScreen<ContainerBombMulti> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/gui/bomb_multi.png");

    public GUIBombMulti(ContainerBombMulti menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        Modifier top = Modifier.of(menu.getSlot(2).getItem());
        Modifier bottom = Modifier.of(menu.getSlot(5).getItem());
        int icon = top == bottom ? top.icon : 7;
        if (icon >= 0) graphics.blit(TEXTURE, leftPos + 124, topPos + 34, 176, icon * 18, 18, 18);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
