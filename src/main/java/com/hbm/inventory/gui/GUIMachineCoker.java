package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineCoker;
import com.hbm.tileentity.machine.oil.TileEntityMachineCoker;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class GUIMachineCoker extends AbstractContainerScreen<ContainerMachineCoker> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_coker.png");
    private final TileEntityMachineCoker coker;

    public GUIMachineCoker(ContainerMachineCoker menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        coker = menu.getCoker();
        imageWidth = 176;
        imageHeight = 204;
    }

    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        coker.tanks[0].renderTankInfo(graphics, mouseX, mouseY, leftPos + 35, topPos + 18, 16, 52);
        coker.tanks[1].renderTankInfo(graphics, mouseX, mouseY, leftPos + 125, topPos + 18, 16, 52);
        if (isHovering(60, 45, 54, 7, mouseX, mouseY))
            graphics.renderTooltip(font, Component.literal(String.format(java.util.Locale.US,
                    "%,d / %,d TU", coker.progress, TileEntityMachineCoker.PROCESS_TIME)), mouseX, mouseY);
        if (isHovering(60, 54, 54, 7, mouseX, mouseY))
            graphics.renderTooltip(font, Component.literal(String.format(java.util.Locale.US,
                    "%,d / %,d TU", coker.heat, TileEntityMachineCoker.MAX_HEAT)), mouseX, mouseY);
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, imageWidth / 2 - font.width(title) / 2, 6, 0xC7C1A3, false);
        graphics.drawString(font, playerInventoryTitle, 8, imageHeight - 96 + 2, 0x404040, false);
    }

    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int p = (int) Math.max(0, Math.min(53, (long) coker.progress * 53 / TileEntityMachineCoker.PROCESS_TIME));
        if (p > 0) graphics.blit(TEXTURE, leftPos + 61, topPos + 46, 176, 0, p, 5);
        int h = (int) Math.max(0, Math.min(52, (long) coker.heat * 52 / TileEntityMachineCoker.MAX_HEAT));
        if (h > 0) graphics.blit(TEXTURE, leftPos + 61, topPos + 55, 176, 5, h, 5);
        coker.tanks[0].renderTank(graphics, leftPos + 35, topPos + 70, 16, 52);
        coker.tanks[1].renderTank(graphics, leftPos + 125, topPos + 70, 16, 52);
    }
}
