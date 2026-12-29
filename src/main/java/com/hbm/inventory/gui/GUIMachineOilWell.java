package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineOilWell;
import com.hbm.tileentity.machine.oil.TileEntityOilDrillBase;
import com.hbm.util.RefStrings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

/**
 * Экран нефтяной вышки по раскладке эталона: танки нефти и газа, энергия,
 * индикатор состояния, слоты батареи и улучшений.
 */
@OnlyIn(Dist.CLIENT)
public class GUIMachineOilWell extends AbstractContainerScreen<ContainerMachineOilWell> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/machine/gui_well.png");

    private static final int TANK_OIL_X = 76;
    private static final int TANK_GAS_X = 112;
    private static final int TANK_Y = 22;
    private static final int TANK_W = 16;
    private static final int TANK_H = 52;
    private static final int POWER_X = 8;
    private static final int POWER_Y = 22;
    private static final int POWER_W = 16;
    private static final int POWER_H = 34;

    private final TileEntityOilDrillBase well;

    public GUIMachineOilWell(ContainerMachineOilWell container, Inventory playerInv, Component title) {
        super(container, playerInv, title);
        this.well = container.getWell();
        this.imageWidth = 184;
        this.imageHeight = 190;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int power = (int) ((long) well.getPower() * POWER_H / well.getMaxPower());
        if (power > 0) {
            graphics.blit(TEXTURE, leftPos + POWER_X, topPos + POWER_Y + POWER_H - power,
                    184, 34 - power, POWER_W, power);
        }

        if (well.indicator != TileEntityOilDrillBase.INDICATOR_WORKING) {
            graphics.blit(TEXTURE, leftPos + 50, topPos + 19,
                    184 + (well.indicator - 1) * 14, 34, 14, 14);
        }

        if(well.tanks.length < 3) {
            graphics.blit(TEXTURE,leftPos + 48, topPos + 44, 200, 0, 18, 34);
        }

        well.tanks[0].renderTank(graphics, leftPos + TANK_OIL_X, topPos + TANK_Y + TANK_H, TANK_W, TANK_H);
        well.tanks[1].renderTank(graphics, leftPos + TANK_GAS_X, topPos + TANK_Y + TANK_H, TANK_W, TANK_H);

        if(well.tanks.length > 2) {
            well.tanks[2].renderTank(graphics, leftPos + 54, topPos + 77, TANK_W, 6, 32);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);

        well.tanks[0].renderTankInfo(graphics, mouseX, mouseY,
                leftPos + TANK_OIL_X, topPos + TANK_Y, TANK_W, TANK_H);
        well.tanks[1].renderTankInfo(graphics, mouseX, mouseY,
                leftPos + TANK_GAS_X, topPos + TANK_Y, TANK_W, TANK_H);

        if (well.tanks.length >= 3) {
            well.tanks[2].renderTankInfo(graphics, mouseX, mouseY,
                    leftPos + 54, topPos + 45, 6, 32);
        }

        if (isHovering(POWER_X, POWER_Y, POWER_W, POWER_H, mouseX, mouseY)) {
            String text = String.format("%,d / %,d HE", well.getPower(), well.getMaxPower());
            graphics.renderTooltip(font, Component.literal(text), mouseX, mouseY);
        }

        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.imageWidth / 2 - this.font.width(this.title.getString()) / 2 + 10, 10, 0x404040, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 0x404040, false);
    }
}
