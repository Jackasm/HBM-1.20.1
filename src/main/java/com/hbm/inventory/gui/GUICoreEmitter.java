package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCoreEmitter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUICoreEmitter extends AbstractContainerScreen<ContainerCoreEmitter> {
    private static final ResourceLocation INVENTORY = com.hbm.util.ResLocation.ResLocation("minecraft", "textures/gui/container/generic_54.png");
    private Button toggle;

    public GUICoreEmitter(ContainerCoreEmitter menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageHeight = 166;
    }

    private Button control(int x, int width, String label, int id) {
        return addRenderableWidget(Button.builder(Component.literal(label), button -> {
            if (minecraft != null && minecraft.gameMode != null)
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId,
                        id == 0 ? 0 : net.minecraft.util.Mth.clamp(menu.tile.watts + id, 1, 100));
        }).bounds(leftPos + x, topPos + 52, width, 18).build());
    }

    @Override protected void init() {
        super.init();
        control(8, 25, "-10", -10);
        control(34, 18, "-", -1);
        control(84, 18, "+", 1);
        control(103, 25, "+10", 10);
        toggle = control(130, 38, "", 0);
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int x, int y) {
        var tile = menu.tile;
        g.blit(INVENTORY, leftPos, topPos + 75, 0, 131, 176, 91);
        g.fill(leftPos, topPos, leftPos + 176, topPos + 76, 0xFFB6BBC0);
        g.fill(leftPos + 5, topPos + 4, leftPos + 171, topPos + 50, 0xFF16202B);
        g.fill(leftPos + 8, topPos + 27, leftPos + 8 + (int)(160 * tile.getPower() / tile.getMaxPower()), topPos + 29, 0xFFEDB441);
        g.fill(leftPos + 8, topPos + 46, leftPos + 8 + tile.tank.getFill() / 400, topPos + 48, 0xFF59DBEF);
    }

    @Override protected void renderLabels(GuiGraphics g, int x, int y) {
        var tile = menu.tile;
        g.drawString(font, title, 8, 7, 0xFFFFFF, false);
        g.drawString(font, tile.getPower() + " HE", 8, 18, 0xFFCA59, false);
        String output = tile.previous * 95 / 100 + " SPK";
        g.drawString(font, output, 168 - font.width(output), 18, 0xFFE79C, false);
        g.drawString(font, Component.translatable("hbmfluid.cryogel").append("  " + tile.tank.getFill() + " / 64000 mB"),
                8, 34, tile.tank.getFill() < 20 ? 0xFF6565 : 0x81EFFA, false);
        g.drawCenteredString(font, tile.watts + "%", 68, 57, 0xFFFFFF);
    }

    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        renderBackground(g);
        toggle.setMessage(Component.translatable(menu.tile.isOn ? "options.on" : "options.off"));
        super.render(g, x, y, partial);
        renderTooltip(g, x, y);
        if (isHovering(6, 31, 164, 18, x, y) || toggle.isHovered())
            g.renderTooltip(font, Component.translatable("gui.hbm.dfc_emitter.cooling"), x, y);
    }
}
