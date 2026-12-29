package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerZirnox;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Original ZIRNOX slot layout; additional controls are wired separately. */
public final class GUIZirnox extends AbstractContainerScreen<ContainerZirnox> {
    private static final net.minecraft.resources.ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/gui/reactors/gui_zirnox.png");

    private final com.hbm.inventory.fluid.tank.FluidTankHBM[] displayTanks = {
        new com.hbm.inventory.fluid.tank.FluidTankHBM(com.hbm.inventory.fluid.Fluids.SUPERHOTSTEAM.get(), com.hbm.tileentity.machine.TileEntityZirnox.STEAM_CAPACITY),
        new com.hbm.inventory.fluid.tank.FluidTankHBM(com.hbm.inventory.fluid.Fluids.WATER.get(), com.hbm.tileentity.machine.TileEntityZirnox.WATER_CAPACITY),
        new com.hbm.inventory.fluid.tank.FluidTankHBM(com.hbm.inventory.fluid.Fluids.CARBONDIOXIDE.get(), com.hbm.tileentity.machine.TileEntityZirnox.GAS_CAPACITY)
    };

    public GUIZirnox(ContainerZirnox menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 230;
        imageHeight = 251;
        inventoryLabelX = 35;
        inventoryLabelY = 157;
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (int i = 0; i < displayTanks.length; i++) {
            displayTanks[i].setFill(Math.max(0, Math.min(displayTanks[i].getMaxFill(), menu.getTankFill(i))));
        }
        displayTanks[0].renderTank(g, leftPos + 154, topPos + 72, 52, 16, 1);
        displayTanks[1].renderTank(g, leftPos + 154, topPos + 90, 52, 16, 1);

        // Три стрелочных игровых индикатора.
        renderGauge(g, 162, 112, (double) displayTanks[2].getFill() / displayTanks[2].getMaxFill());
        renderGauge(g, 198, 14, (double) menu.getHeat() / com.hbm.tileentity.machine.TileEntityZirnox.MAX_HEAT);
        renderGauge(g, 198, 34, (double) menu.getPressure() / com.hbm.tileentity.machine.TileEntityZirnox.MAX_PRESSURE);
        if (menu.isEnabled()) {
            for (int slot = 0; slot < com.hbm.tileentity.machine.TileEntityZirnox.ROD_SLOTS; slot++) {
                var rodSlot = menu.getSlot(slot);
                g.blit(TEXTURE, leftPos + rodSlot.x - 1, topPos + rodSlot.y - 1, 230, 16, 18, 18);
            }
            g.blit(TEXTURE, leftPos + 156, topPos + 6, 230, 34, 18, 18);
            g.blit(TEXTURE, leftPos + 157, topPos + 26, 230, 0, 16, 16);
        }
    }

    private void renderGauge(GuiGraphics g, int centerX, int centerY, double fraction) {
        double angle = Math.PI * (0.75 + Math.max(0, Math.min(1, fraction)) * 1.5);
        for (int i = 0; i <= 5; i++) {
            int x = leftPos + centerX + (int) Math.round(i * Math.cos(angle));
            int y = topPos + centerY + (int) Math.round(i * Math.sin(angle));
            g.fill(x, y, x + 1, y + 1, 0xff7f0000);
        }
    }

    private static final int WARNING_X = -16;
    private static final int WARNING_Y = 68;

    private boolean hasWarning(int index) {
        return switch (index) {
            case 0 -> menu.getTankFill(1) <= 0;
            case 1 -> menu.getTankFill(2) <= 0;
            case 2 -> menu.getTankFill(0) >= displayTanks[0].getMaxFill();
            default -> false;
        };
    }

    private void renderWarnings(GuiGraphics g, int mouseX, int mouseY) {
        String[] keys = {"no_water", "no_gas", "output_full"};
        for (int i = 0; i < keys.length; i++) {
            if (!hasWarning(i)) continue;
            int x = leftPos + WARNING_X;
            int y = topPos + WARNING_Y + i * 16;
            g.fill(x, y, x + 16, y + 16, 0xff404040);
            g.fill(x + 1, y + 1, x + 15, y + 15, 0xffd9c7a4);
            g.drawCenteredString(font, "!", x + 8, y + 4, 0xffffaa00);
            if (isHovering(WARNING_X, WARNING_Y + i * 16, 16, 16, mouseX, mouseY)) {
                g.renderTooltip(font, Component.translatable("gui.hbm.zirnox.status." + keys[i]), mouseX, mouseY);
            }
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && isHovering(157, 26, 16, 16, x, y)
                && minecraft != null && minecraft.gameMode != null) {
            if (!menu.isRedstonePowered()) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
                minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                        com.hbm.sound.ModSounds.RBMK_AZ5_COVER.get(), 0.5F));
            }
            return true;
        }
        if (button == 0 && isHovering(189, 103, 36, 36, x, y)
                && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 1);
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                    com.hbm.sound.ModSounds.RBMK_AZ5_COVER.get(), 0.5F));
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderWarnings(g, mouseX, mouseY);
        renderTooltip(g, mouseX, mouseY);
        displayTanks[0].renderTankInfo(g, mouseX, mouseY, leftPos + 154, topPos + 56, 52, 16);
        displayTanks[1].renderTankInfo(g, mouseX, mouseY, leftPos + 154, topPos + 74, 52, 16);
        displayTanks[2].renderTankInfo(g, mouseX, mouseY, leftPos + 153, topPos + 103, 18, 18);
        if (isHovering(189, 5, 18, 18, mouseX, mouseY)) {
            g.renderTooltip(font, Component.literal(menu.getHeat() + " / "
                    + com.hbm.tileentity.machine.TileEntityZirnox.MAX_HEAT), mouseX, mouseY);
        } else if (isHovering(189, 25, 18, 18, mouseX, mouseY)) {
            g.renderTooltip(font, Component.literal(menu.getPressure() + " / "
                    + com.hbm.tileentity.machine.TileEntityZirnox.MAX_PRESSURE), mouseX, mouseY);
        }
        if (menu.isRedstonePowered() && (isHovering(156, 6, 18, 18, mouseX, mouseY)
                || isHovering(157, 26, 16, 16, mouseX, mouseY))) {
            g.renderTooltip(font, Component.translatable("gui.hbm.zirnox.redstone_locked"), mouseX, mouseY);
        } else if (isHovering(157, 26, 16, 16, mouseX, mouseY)
                || isHovering(156, 6, 18, 18, mouseX, mouseY)) {
            g.renderTooltip(font, Component.translatable("gui.hbm.zirnox.status."
                    + menu.getGameStatus().name().toLowerCase(java.util.Locale.ROOT)), mouseX, mouseY);
        }
    }
}
