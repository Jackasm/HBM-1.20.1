package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerBatterySocket;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;


public final class GUIBatterySocket extends AbstractContainerScreen<ContainerBatterySocket> {
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/gui/storage/gui_battery_socket.png");

    public GUIBatterySocket(ContainerBatterySocket menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 181;
        inventoryLabelY = 87;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float tick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        var battery = menu.getBattery();
        int fill = battery.getSyncMaxPower() <= 0 ? 0 : (int) Math.min(52, 52D * battery.getSyncPower() / battery.getSyncMaxPower());
        if (fill > 0) graphics.blit(TEXTURE, leftPos + 62, topPos + 69 - fill, 176, 52 - fill, 34, fill);
        graphics.blit(TEXTURE, leftPos + 106, topPos + 16, 176, 52 + battery.getRedLow() * 18, 18, 18);
        graphics.blit(TEXTURE, leftPos + 106, topPos + 52, 176, 52 + battery.getRedHigh() * 18, 18, 18);
        graphics.blit(TEXTURE, leftPos + 125, topPos + 35, 194, 36 + battery.getPriority().ordinal() * 16, 16, 16);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, tick);
        renderTooltip(graphics, mouseX, mouseY);
        var battery = menu.getBattery();
        if (battery.getSyncMaxPower() > 0 && isHovering(62, 17, 34, 52, mouseX, mouseY)) {
            long delta = battery.getDelta();
            var energy = Component.literal(com.hbm.util.BobMathUtil.getShortNumber(battery.getSyncPower()) + "/"
                    + com.hbm.util.BobMathUtil.getShortNumber(battery.getSyncMaxPower()) + " HE");
            var rate = Component.literal((delta >= 0 ? "+" : "") + com.hbm.util.BobMathUtil.getShortNumber(delta) + " HE/s")
                    .withStyle(delta > 0 ? net.minecraft.ChatFormatting.GREEN : delta < 0 ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.YELLOW);
            graphics.renderComponentTooltip(font, java.util.List.of(energy, rate), mouseX, mouseY);
        } else if (isHovering(106, 16, 18, 18, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("hbm.battery_socket.mode." + battery.getRedLow()), mouseX, mouseY);
        } else if (isHovering(106, 52, 18, 18, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("hbm.battery_socket.mode." + battery.getRedHigh()), mouseX, mouseY);
        } else if (isHovering(125, 35, 16, 16, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("hbm.network_separator.priority." + battery.getPriority().ordinal()), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && minecraft != null && minecraft.gameMode != null) {
            if (isHovering(106, 16, 18, 18, x, y)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
                return true;
            }
            if (isHovering(106, 52, 18, 18, x, y)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 1);
                return true;
            }
            if (isHovering(125, 35, 16, 16, x, y)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 2);
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }
}
