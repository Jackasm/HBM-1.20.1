package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerBatteryREDD;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.math.BigInteger;

public final class GUIBatteryREDD extends AbstractContainerScreen<ContainerBatteryREDD> {
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/gui/storage/gui_battery_redd.png");

    public GUIBatteryREDD(ContainerBatteryREDD menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 181;
        inventoryLabelY = 87;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float tick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        var battery = menu.getBattery();
        graphics.blit(TEXTURE, leftPos + 133, topPos + 16, 176, 52 + battery.getRedLow() * 18, 18, 18);
        graphics.blit(TEXTURE, leftPos + 133, topPos + 52, 176, 52 + battery.getRedHigh() * 18, 18, 18);
        graphics.blit(TEXTURE, leftPos + 152, topPos + 35, 194, 36 + battery.getPriority().ordinal() * 16, 16, 16);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        var battery = menu.getBattery();
        var pose = graphics.pose();
        pose.pushPose();
        pose.scale(0.5F, 0.5F, 1);
        String stored = battery.getStoredEnergy().toString() + " HE";
        BigInteger delta = battery.getDelta();
        String change = (delta.signum() >= 0 ? "+" : "") + delta + " HE/s";
        graphics.drawString(font, stored, 242 - font.width(stored), 45, 0x55FF55, false);
        graphics.drawString(font, change, 242 - font.width(change), 65, delta.signum() < 0 ? 0xFF5555 : 0x55FF55, false);
        pose.popPose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, tick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && minecraft != null && minecraft.gameMode != null) {
            if (isHovering(133, 16, 18, 18, x, y)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
                return true;
            }
            if (isHovering(133, 52, 18, 18, x, y)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 1);
                return true;
            }
            if (isHovering(152, 35, 16, 16, x, y)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 2);
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }
}
