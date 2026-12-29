package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerStorageDrum;
import com.hbm.util.ResLocation;
import static com.hbm.tileentity.machine.TileEntityStorageDrum.CAPACITY;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUIStorageDrum extends AbstractContainerScreen<ContainerStorageDrum> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_drum.png");

    public GUIStorageDrum(ContainerStorageDrum menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = 234;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (int i = 0; i < 2; i++) {
            int height = menu.fill(i) * 106 / CAPACITY;
            graphics.blit(TEXTURE, leftPos + 17 + 135 * i, topPos + 130 - height, 176 + i * 7, 106 - height, 7, height);
        }
    }
    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, 4210752, false);
        graphics.drawString(font, playerInventoryTitle, 8, imageHeight - 94, 4210752, false);
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partial);
        renderTooltip(graphics, mouseX, mouseY);
        for (int i = 0; i < 2; i++) {
            if (isHovering(16 + 135 * i, 23, 9, 108, mouseX, mouseY)) {
                String key = i == 0 ? "container.hbm.storage_drum.liquid" : "container.hbm.storage_drum.gas";
                graphics.renderTooltip(font, Component.translatable(key, menu.fill(i), CAPACITY), mouseX, mouseY);
            }
        }
    }
}
