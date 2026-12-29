package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineVacuumDistill;
import com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill;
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

/** Экран вакуумной переработки: вход, четыре фракции, заряд. */
@OnlyIn(Dist.CLIENT)
public class GUIMachineVacuumDistill extends AbstractContainerScreen<ContainerMachineVacuumDistill> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/machine/gui_vacuum_distill.png");

    private static final int TANK_Y = 18;
    private static final int TANK_H = 52;
    private static final int INPUT_X = 44;
    private static final int[] OUT_X = {80, 98, 116, 134};
    private static final int POWER_X = 26;
    private static final int GAUGE_Y = 18;
    private static final int GAUGE_W = 16;
    private static final int GAUGE_H = 52;

    private final TileEntityMachineVacuumDistill vacuum;

    public GUIMachineVacuumDistill(ContainerMachineVacuumDistill container, Inventory playerInv, Component title) {
        super(container, playerInv, title);
        this.vacuum = container.getVacuum();
        this.imageWidth = 176;
        this.imageHeight = 238;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int powerBar = (int) (TANK_H * vacuum.getPower() / Math.max(1L, vacuum.getMaxPower()));
        if (powerBar > 0) {
            graphics.blit(TEXTURE, leftPos + POWER_X, topPos + TANK_Y + TANK_H - powerBar,
                    176, TANK_H - powerBar, 16, powerBar);
        }

        vacuum.tanks[0].renderTank(graphics, leftPos + INPUT_X, topPos + TANK_Y + TANK_H, 16, TANK_H);
        for (int i = 0; i < 4; i++) {
            vacuum.tanks[i + 1].renderTank(graphics, leftPos + OUT_X[i], topPos + TANK_Y + TANK_H, 16, TANK_H);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);

        vacuum.tanks[0].renderTankInfo(graphics, mouseX, mouseY, leftPos + INPUT_X, topPos + TANK_Y, 16, TANK_H);
        for (int i = 0; i < 4; i++) {
            vacuum.tanks[i + 1].renderTankInfo(graphics, mouseX, mouseY, leftPos + OUT_X[i], topPos + TANK_Y, 16, TANK_H);
        }

        if (isHovering(POWER_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)) {
            String text = String.format("%,d / %,d HE", vacuum.getPower(), vacuum.getMaxPower());
            graphics.renderTooltip(font, Component.literal(text), mouseX, mouseY);
        }

        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.imageWidth / 2 - this.font.width(this.title.getString()) / 2, 5, 0x000000, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 0x404040, false);
    }
}