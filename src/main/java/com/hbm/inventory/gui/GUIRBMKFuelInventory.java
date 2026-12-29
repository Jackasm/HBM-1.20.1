package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerRBMKFuelInventory;
import com.hbm.util.RefStrings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public final class GUIRBMKFuelInventory extends AbstractContainerScreen<ContainerRBMKFuelInventory> {
    private static final ResourceLocation AUTOLOADER = ResLocation(RefStrings.MODID, "textures/gui/gui_autoloader.png");
    private static final ResourceLocation STORAGE = ResLocation(RefStrings.MODID, "textures/gui/gui_rbmk_storage.png");

    public GUIRBMKFuelInventory(ContainerRBMKFuelInventory menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = menu.isAutoloader() ? 182 : 186;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        if (menu.isAutoloader()) {
            addRenderableWidget(Button.builder(Component.literal("−"), button -> changeThreshold(0))
                    .bounds(leftPos + 74, topPos + 36, 12, 12).build());
            addRenderableWidget(Button.builder(Component.literal("+"), button -> changeThreshold(1))
                    .bounds(leftPos + 90, topPos + 36, 12, 12).build());
        }
    }

    private void changeThreshold(int action) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
        }
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(menu.isAutoloader() ? AUTOLOADER : STORAGE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6,
                menu.isAutoloader() ? 0xFFFFFF : 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
        if (menu.isAutoloader()) {
            graphics.drawCenteredString(font, menu.threshold() + "%", imageWidth / 2, 23, 0x00FF00);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
