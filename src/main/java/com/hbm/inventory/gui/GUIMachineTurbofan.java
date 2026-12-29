package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineTurbofan;
import com.hbm.tileentity.machine.TileEntityMachineTurbofan;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class GUIMachineTurbofan extends AbstractContainerScreen<ContainerMachineTurbofan> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/generators/gui_turbofan.png");
    private static final ResourceLocation GAUGE = ResLocation.ResLocation("textures/gui/gauges/small_round.png");

    public GUIMachineTurbofan(ContainerMachineTurbofan menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = 203;
        inventoryLabelY = imageHeight - 94;
    }

    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        TileEntityMachineTurbofan te = menu.tile;
        te.tank.renderTankInfo(graphics, mouseX, mouseY, leftPos + 35, topPos + 17, 34, 52);
        if (te.showBlood) te.blood.renderTankInfo(graphics, mouseX, mouseY, leftPos + 98, topPos + 17, 16, 16);
        if (mouseX >= leftPos + 143 && mouseX < leftPos + 159 && mouseY >= topPos + 17 && mouseY < topPos + 69)
            graphics.renderTooltip(font, Component.literal(te.power + " / " + te.getMaxPower() + " HE"), mouseX, mouseY);
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 43 - font.width(title) / 2, 6, 4210752, false);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 4210752, false);
    }

    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        TileEntityMachineTurbofan te = menu.tile;
        int filled = (int) Math.max(0, Math.min(52, te.power * 52.0 / te.getMaxPower()));
        if (filled > 0) graphics.blit(TEXTURE, leftPos + 143, topPos + 69 - filled, 192, 52 - filled, 16, filled);
        if (te.afterburner > 0)
            graphics.blit(TEXTURE, leftPos + 98, topPos + 44, 176, (Math.min(te.afterburner, 6) - 1) * 16, 16, 16);
        if (te.showBlood) {
            int frame = (int) Math.round(12 * Math.max(0, Math.min(1, te.blood.getFill() / (double) te.blood.getMaxFill())));
            graphics.blit(GAUGE, leftPos + 97, topPos + 16, 0, frame * 18, 18, 18, 18, 234);
        }
        te.tank.renderTank(graphics, leftPos + 35, topPos + 69, 34, 52);
    }
}
