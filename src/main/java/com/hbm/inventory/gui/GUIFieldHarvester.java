package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFieldHarvester;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class GUIFieldHarvester extends AbstractContainerScreen<ContainerFieldHarvester> {
    private static final ResourceLocation MACHINE_TEXTURE =
            ResLocation.ResLocation("textures/gui/machine/gui_thresher.png");
    private static final ResourceLocation INVENTORY_TEXTURE =
            ResLocation.ResLocation("minecraft", "textures/gui/container/generic_54.png");
    private static final int TANK_X = ContainerFieldHarvester.MACHINE_LEFT + 12;
    private static final int TANK_WIDTH = 16;
    private static final int TANK_TOP = 25;
    private static final int TANK_BOTTOM = 95;

    public GUIFieldHarvester(ContainerFieldHarvester menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = ContainerFieldHarvester.INVENTORY_TOP + 99;
        inventoryLabelY = ContainerFieldHarvester.INVENTORY_TOP + 7;
    }

    @Override public void render(GuiGraphics graphics, int x, int y, float ticks) {
        renderBackground(graphics);
        super.render(graphics, x, y, ticks);
        renderTooltip(graphics, x, y);
        if (isHovering(TANK_X, TANK_TOP, TANK_WIDTH, TANK_BOTTOM - TANK_TOP, x, y)) {
            var tank = menu.machine.getTankToPaste();
            graphics.renderTooltip(font, Component.literal(tank.getTankType().getLocalizedName() + " "
                    + tank.getFill() + "/" + tank.getMaxFill() + " mB"), x, y);
        }
    }

    @Override protected void renderBg(GuiGraphics graphics, float ticks, int x, int y) {
        graphics.blit(MACHINE_TEXTURE, leftPos + ContainerFieldHarvester.MACHINE_LEFT, topPos, 0, 0, 120, 120);
        int inventoryTop = topPos + ContainerFieldHarvester.INVENTORY_TOP;
        graphics.blit(INVENTORY_TEXTURE, leftPos, inventoryTop, 0, 0, 176, 3);
        graphics.blit(INVENTORY_TEXTURE, leftPos, inventoryTop + 3, 0, 126, 176, 96);
        menu.machine.getTankToPaste().renderTank(graphics, leftPos + TANK_X, topPos + TANK_BOTTOM, TANK_WIDTH,
                TANK_BOTTOM - TANK_TOP);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int x, int y) {
        graphics.drawCenteredString(font, title, imageWidth / 2, 8, 0xFFFFFF);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
    }
}
