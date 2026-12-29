package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerWatz;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import java.util.Locale;

public final class GUIWatz extends AbstractContainerScreen<ContainerWatz> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/reactors/gui_watz.png");

    public GUIWatz(ContainerWatz menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 229;
        inventoryLabelY = 136;
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        var watz = menu.getWatz();
        float col = (float) Math.max(0, Math.min(1, 1 - Math.log1p(watz.getHeat() / 100_000D) * 0.4D));
        g.setColor(1, col, col, 1);
        g.blit(TEXTURE, leftPos, topPos, 0, 0, 131, 122);
        g.setColor(1, 1, 1, 1);
        g.blit(TEXTURE, leftPos + 131, topPos, 131, 0, 36, 122);
        g.blit(TEXTURE, leftPos, topPos + 130, 0, 130, 176, 99);
        g.blit(TEXTURE, leftPos + 126, topPos + 31, 176, 31, 9, 60);
        g.blit(TEXTURE, leftPos + 105, topPos + 96, 185, 26, 30, 26);
        g.blit(TEXTURE, leftPos + 9, topPos + 96, 184, 0, 26, 26);
        // Стрелка повторяет диапазон оригинального индикатора: 270 градусов.
        g.pose().pushPose();
        g.pose().translate(leftPos + 22, topPos + 109, 0);
        // Ноль слева снизу, максимум справа снизу.
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-135F + 270F * (1F - col)));
        // Полупиксельное масштабирование позволяет сделать тонкий контур.
        g.pose().scale(0.5F, 0.5F, 1F);
        g.fill(-1, -15, 1, 5, 0xff000000);
        g.fill(-2, 0, 2, 5, 0xff000000);
        g.fill(-1, -10, 1, 3, 0xff7f0000);
        g.pose().popPose();
        if (watz.isOn()) g.blit(TEXTURE, leftPos + 147, topPos + 8, 176, 0, 8, 8);
        if (watz.getMudOverflow() > 0 || watz.getSharedFill(2) >= watz.getSharedCapacity())
            g.fill(leftPos + 147, topPos + 8, leftPos + 155, topPos + 16, 0xffaa2222);
        if (watz.isLocked()) g.blit(TEXTURE, leftPos + 142, topPos + 70, 210, 0, 18, 18);
        var tanks = watz.getAllTanks();
        for (int i = 0; i < 3; i++) {
            int height = (int) Math.round(43D * watz.getSharedFill(i) / Math.max(1L, watz.getSharedCapacity()));
            height = Math.max(0, Math.min(43, height));
            int x = leftPos + 143 + 6 * i;
            if (height > 0) g.fill(x, topPos + 69 - height, x + 4, topPos + 69, 0xff000000 | tanks[i].getTankType().getColor());
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
        String flux = String.format(Locale.ROOT, "%,.1f", menu.getWatz().getFluxDisplay());
        g.pose().pushPose();
        g.pose().scale(0.8F, 0.8F, 1F);
        g.drawString(font, flux, (int) (161 / 0.8F) - font.width(flux), (int) (107 / 0.8F), 0x00ff00, false);
        g.pose().popPose();
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
        var watz = menu.getWatz();
        if (isHovering(13, 100, 18, 18, mouseX, mouseY)) {
            g.renderTooltip(font, Component.literal(String.format(Locale.ROOT, "%,d TU", watz.getHeat())), mouseX, mouseY);
        } else if (isHovering(147, 8, 8, 8, mouseX, mouseY)) {
            boolean blocked = watz.getMudOverflow() > 0 || watz.getSharedFill(2) >= watz.getSharedCapacity();
            String key = blocked ? "mud_full" : watz.isOn() ? "running" : "stopped";
            g.renderTooltip(font, Component.translatable("gui.hbm.watz." + key), mouseX, mouseY);
        } else if (isHovering(142, 70, 18, 18, mouseX, mouseY)) {
            g.renderTooltip(font, watz.isLocked()
                    ? Component.translatableWithFallback("gui.hbm.watz.unlock", "Unlock pellet IO configuration")
                    : Component.translatableWithFallback("gui.hbm.watz.lock", "Lock pellet IO configuration"), mouseX, mouseY);
        } else {
            var tanks = watz.getAllTanks();
            for (int i = 0; i < 3; i++) if (isHovering(142 + 6 * i, 23, 6, 45, mouseX, mouseY)) {
                g.renderTooltip(font, Component.literal(tanks[i].getTankType().getName() + ": "
                        + watz.getSharedFill(i) + " / " + watz.getSharedCapacity() + " mB"), mouseX, mouseY);
                break;
            }
        }
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && isHovering(142, 70, 18, 18, x, y) && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
}
