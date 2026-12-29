package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerSolidifier;
import com.hbm.tileentity.machine.oil.TileEntityMachineSolidifier;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class GUISolidifier extends AbstractContainerScreen<ContainerSolidifier> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_solidifier.png");
    private final TileEntityMachineSolidifier solidifier;

    public GUISolidifier(ContainerSolidifier menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        solidifier = menu.getSolidifier();
        imageWidth = 176;
        imageHeight = 204;
    }

    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        solidifier.tank.renderTankInfo(graphics, mouseX, mouseY, leftPos + 35, topPos + 36, 16, 52);
        if (isHovering(134, 18, 16, 52, mouseX, mouseY))
            graphics.renderTooltip(font, Component.literal(String.format(java.util.Locale.US,
                    "%,d / %,d HE", solidifier.getPower(), solidifier.getMaxPower())), mouseX, mouseY);
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 70 - font.width(title) / 2, 6, 0xC7C1A3, false);
        graphics.drawString(font, playerInventoryTitle, 8, imageHeight - 94, 0x404040, false);
    }

    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int power = (int) Math.max(0, Math.min(52, solidifier.getPower() * 52 / solidifier.getMaxPower()));
        if (power > 0) {
            graphics.blit(TEXTURE, leftPos + 134, topPos + 70 - power, 176, 52 - power, 16, power);
            graphics.blit(TEXTURE, leftPos + 138, topPos + 4, 176, 52, 9, 12);
        }
        int progress = (int) Math.max(0, Math.min(42, (long) solidifier.progress * 42 / Math.max(1, solidifier.processTime)));
        if (progress > 0) graphics.blit(TEXTURE, leftPos + 42, topPos + 17, 192, 0, progress, 35);
        solidifier.tank.renderTank(graphics, leftPos + 35, topPos + 88, 16, 52);
    }
}
