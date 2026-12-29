package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineRefinery;
import com.hbm.tileentity.machine.oil.TileEntityMachineRefinery;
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

/** Экран нефтепереработки: вход HOTOIL и четыре фракции, раскладка эталона. */
@OnlyIn(Dist.CLIENT)
public class GUIMachineRefinery extends AbstractContainerScreen<ContainerMachineRefinery> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/machine/gui_refinery.png");

    private static final int INPUT_X = 12;
    private static final int INPUT_Y = 17;
    private static final int INPUT_H = 70;
    private static final int[] OUT_X = {64, 82, 100, 118};
    private static final int OUT_Y = 35;
    private static final int OUT_W = 16;
    private static final int OUT_H = 52;

    private final TileEntityMachineRefinery refinery;

    public GUIMachineRefinery(ContainerMachineRefinery container, Inventory playerInv, Component title) {
        super(container, playerInv, title);
        this.refinery = container.getRefinery();
        this.imageWidth = 182;
        this.imageHeight = 240;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        // power
        int j = (int)refinery.getPowerScaled(88);
        graphics.blit(TEXTURE, leftPos + 158, topPos + 106 - j, 182, 88 - j, 16, j);


        refinery.tanks[0].renderTank(graphics, leftPos + INPUT_X, topPos + INPUT_Y + INPUT_H, 16, INPUT_H);
        for (int i = 0; i < 4; i++) {
            refinery.tanks[i + 1].renderTank(graphics, leftPos + OUT_X[i], topPos + OUT_Y + OUT_H, OUT_W, OUT_H);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);

        refinery.tanks[0].renderTankInfo(graphics, mouseX, mouseY,
                leftPos + INPUT_X, topPos + INPUT_Y, 16, INPUT_H);
        for (int i = 0; i < 4; i++) {
            refinery.tanks[i + 1].renderTankInfo(graphics, mouseX, mouseY,
                    leftPos + OUT_X[i], topPos + OUT_Y, OUT_W, OUT_H);
        }

        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.imageWidth / 2 - this.font.width(this.title.getString()) / 2 - 6, 8, 0x404040, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 0x404040, false);
    }
}
