package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerSatLinker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class GUISatLinker extends AbstractContainerScreen<ContainerSatLinker> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/gui/gui_sat_linker.png");

    public GUISatLinker(ContainerSatLinker menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageHeight = 186;
        inventoryLabelY = 92;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        graphics.drawString(font, "?", leftPos + 17, topPos + 32, 0x226699, false);
        graphics.drawString(font, "?", leftPos + 17, topPos + 48, 0x227733, false);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(12, 28, 16, 32, mouseX, mouseY)) {
            String key = mouseY < topPos + 44 ? "copy" : "random";
            graphics.renderTooltip(font, Component.translatable("gui.hbm.satlinker." + key), mouseX, mouseY);
        }
    }
}
