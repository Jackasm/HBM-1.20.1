package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerLiquefactor;
import com.hbm.tileentity.machine.oil.TileEntityMachineLiquefactor;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class GUILiquefactor extends AbstractContainerScreen<ContainerLiquefactor> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_liquefactor.png");
    private final TileEntityMachineLiquefactor liquefactor;

    public GUILiquefactor(ContainerLiquefactor menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        liquefactor = menu.getLiquefactor();
        imageWidth = 176;
        imageHeight = 204;
    }

    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        liquefactor.tank.renderTankInfo(graphics, mouseX, mouseY, leftPos + 71, topPos + 36, 16, 52);
        if (isHovering(134, 18, 16, 52, mouseX, mouseY))
            graphics.renderTooltip(font, Component.literal(String.format(java.util.Locale.US,
                    "%,d / %,d HE", liquefactor.getPower(), liquefactor.getMaxPower())), mouseX, mouseY);
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 70 - font.width(title) / 2, 6, 0xC7C1A3, false);
        graphics.drawString(font, playerInventoryTitle, 8, imageHeight - 94, 0x404040, false);
    }

    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int power = (int) Math.max(0, Math.min(52, liquefactor.getPower() * 52 / liquefactor.getMaxPower()));
        if (power > 0) {
            graphics.blit(TEXTURE, leftPos + 134, topPos + 70 - power, 176, 52 - power, 16, power);
            graphics.blit(TEXTURE, leftPos + 138, topPos + 4, 176, 52, 9, 12);
        }
        int progress = (int) Math.max(0, Math.min(42, (long) liquefactor.progress * 42 / Math.max(1, liquefactor.processTime)));
        if (progress > 0) graphics.blit(TEXTURE, leftPos + 42, topPos + 17, 192, 0, progress, 35);
        liquefactor.tank.renderTank(graphics, leftPos + 71, topPos + 88, 16, 52);
    }
}
