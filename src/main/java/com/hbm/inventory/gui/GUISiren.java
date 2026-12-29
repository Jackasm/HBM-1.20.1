package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerSiren;
import com.hbm.items.machine.ItemCassette;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class GUISiren extends AbstractContainerScreen<ContainerSiren> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/gui/gui_siren.png");

    public GUISiren(ContainerSiren menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        if (menu.getSlot(0).getItem().getItem() instanceof ItemCassette tape) {
            var track = tape.track();
            int color = tape.getLabelColor();
            var name = Component.translatable("gui.hbm.siren." + track.id());
            graphics.drawString(font, font.substrByWidth(name, 122).getString(), 46, 28, color, false);
            graphics.drawString(font, track.modeLabel(), 46, 40, color, false);
            graphics.drawString(font, Component.translatable("item.hbm.siren_track.volume", track.range()), 46, 52, color, false);
        }
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
