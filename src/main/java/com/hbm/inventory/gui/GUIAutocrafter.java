package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerAutocrafter;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public final class GUIAutocrafter extends AbstractContainerScreen<ContainerAutocrafter> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_autocrafter.png");

    public GUIAutocrafter(ContainerAutocrafter menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageHeight = 240;
        inventoryLabelY = 146;
    }

    private int patternSlot(double x, double y) {
        for (int i = 0; i < 9; i++)
            if (isHovering(44 + i % 3 * 18, 22 + i / 3 * 18, 16, 16, x, y)) return i;
        return isHovering(116, 40, 16, 16, x, y) ? 9 : -1;
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int x, int y) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int height = (int) (menu.energy() * 52 / menu.machine.getMaxPower());
        g.blit(TEXTURE, leftPos + 17, topPos + 97 - height, 176, 52 - height, 16, height);
        for (int i = 0; i < 9; i++)
            g.renderItem(menu.machine.sample(i), leftPos + 44 + i % 3 * 18, topPos + 22 + i / 3 * 18);
        var preview = menu.machine.sample(9);
        g.renderItem(preview, leftPos + 116, topPos + 40);
        g.renderItemDecorations(font, preview, leftPos + 116, topPos + 40);
    }

    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        renderBackground(g);
        super.render(g, x, y, partial);
        renderTooltip(g, x, y);
        int slot = patternSlot(x, y);
        if (isHovering(17, 45, 16, 52, x, y)) {
            g.renderTooltip(font, Component.literal(menu.energy() + " / " + menu.machine.getMaxPower() + " HE"), x, y);
        } else if (slot >= 0) {
            var stack = menu.machine.sample(slot);
            if (stack.isEmpty()) {
                if (slot < 9) g.renderTooltip(font, Component.translatable("hbm.autocrafter.pattern"), x, y);
                return;
            }
            String detail = slot == 9 ? menu.machine.recipeNumber() + " / " + menu.machine.recipeCount()
                    : ModulePatternMatcher.getLabel(menu.machine.mode(slot));
            g.renderComponentTooltip(font, List.of(stack.getHoverName(), Component.literal(detail),
                    Component.translatable(slot == 9 ? "hbm.autocrafter.recipe" : "hbm.autocrafter.filter")), x, y);
        }
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        int slot = patternSlot(x, y);
        if (slot < 0) return super.mouseClicked(x, y, button);
        if (button == 0 || button == 1) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, slot + 10 * button);
        return true;
    }
}
