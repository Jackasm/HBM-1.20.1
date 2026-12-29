package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCompressor;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.machine.TileEntityMachineCompressorBase;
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
 * Экран компрессора по раскладке эталона: текстура gui_compressor.png,
 * танки слева и справа, энергия справа, полоса прогресса сверху и пять
 * кнопок входного давления 0..5.
 *
 * <p>Кнопки — это «click menu button» с id, равным давлению: клиент не
 * правит танк сам, всё решает сервер.</p>
 */
@OnlyIn(Dist.CLIENT)
public class GUIMachineCompressor extends AbstractContainerScreen<ContainerCompressor> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/machine/gui_compressor.png");

    private static final int GAUGE_X_IN = 17;
    private static final int GAUGE_X_OUT = 107;
    private static final int GAUGE_Y = 18;
    private static final int GAUGE_W = 16;
    private static final int GAUGE_H = 52;
    private static final int ENERGY_X = 152;
    private static final int BUTTON_X = 43;
    private static final int BUTTON_Y = 46;
    private static final int BUTTON_DX = 11;
    private static final int BUTTON_W = 8;
    private static final int BUTTON_H = 14;

    private final TileEntityMachineCompressorBase tile;

    public GUIMachineCompressor(ContainerCompressor container, Inventory playerInv, Component title) {
        super(container, playerInv, title);
        this.tile = container.getTile();
        this.imageWidth = 176;
        this.imageHeight = 204;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        // Прогресс сжатия — полоска сверху.
        int progress = tile.processTime <= 0 ? 0 : tile.progress * 55 / tile.processTime;
        if (progress > 0) {
            graphics.blit(TEXTURE, leftPos + 42, topPos + 26, 192, 0, progress, 17);
        }

        // Индикатор «питание есть».
        if (tile.getPower() >= tile.powerRequirement) {
            graphics.blit(TEXTURE, leftPos + 156, topPos + 4, 176, 52, 9, 12);
        }

        // Выбранное давление.
        graphics.blit(TEXTURE, leftPos + BUTTON_X + tile.tanks[0].getPressure() * BUTTON_DX,
                topPos + BUTTON_Y, 193, 18, BUTTON_W, 124);

        // Танки и энергия.
        tile.tanks[0].renderTank(graphics, leftPos + GAUGE_X_IN, topPos + GAUGE_Y + GAUGE_H, GAUGE_W, GAUGE_H);
        tile.tanks[1].renderTank(graphics, leftPos + GAUGE_X_OUT, topPos + GAUGE_Y + GAUGE_H, GAUGE_W, GAUGE_H);

        int powerFill = (int) ((long) tile.getPower() * GAUGE_H / tile.getMaxPower());
        if (powerFill > 0) {
            graphics.blit(TEXTURE, leftPos + ENERGY_X, topPos + GAUGE_Y + GAUGE_H - powerFill,
                    176, GAUGE_H - powerFill, 16, powerFill);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);

        tile.tanks[0].renderTankInfo(graphics, mouseX, mouseY,
                leftPos + GAUGE_X_IN, topPos + GAUGE_Y, GAUGE_W, GAUGE_H);
        tile.tanks[1].renderTankInfo(graphics, mouseX, mouseY,
                leftPos + GAUGE_X_OUT, topPos + GAUGE_Y, GAUGE_W, GAUGE_H);

        if (isHovering(ENERGY_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)) {
            String text = String.format("%,d / %,d HE", tile.getPower(), tile.getMaxPower());
            graphics.renderTooltip(font, Component.literal(text), mouseX, mouseY);
        }

        for (int i = 0; i <= ContainerCompressor.MAX_PRESSURE; i++) {
            int x = BUTTON_X + i * BUTTON_DX;
            if (isHovering(x, BUTTON_Y, BUTTON_W, BUTTON_H, mouseX, mouseY)) {
                graphics.renderTooltip(font,
                        Component.literal(i + " PU → " + (i + 1) + " PU"), mouseX, mouseY);
            }
        }

        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = 0; i <= ContainerCompressor.MAX_PRESSURE; i++) {
            int x = leftPos + BUTTON_X + i * BUTTON_DX;
            int y = topPos + BUTTON_Y;
            if (mouseX >= x && mouseX < x + BUTTON_W && mouseY >= y && mouseY < y + BUTTON_H) {
                if (minecraft != null && minecraft.gameMode != null) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i);
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.imageWidth / 2 - this.font.width(this.title.getString()) / 2, 8, 0x404040, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 0x404040, false);
    }
}
