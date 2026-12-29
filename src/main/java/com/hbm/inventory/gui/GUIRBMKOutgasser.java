package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerRBMKOutgasser;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKOutgasser;
import com.hbm.util.RefStrings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public final class GUIRBMKOutgasser extends AbstractContainerScreen<ContainerRBMKOutgasser> {
    private static final ResourceLocation TEXTURE = ResLocation(RefStrings.MODID, "textures/gui/gui_rbmk_outgasser.png");

    public GUIRBMKOutgasser(ContainerRBMKOutgasser menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 186;
        inventoryLabelY = 92;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int width = menu.progress() * 13 / 100;
        graphics.blit(TEXTURE, leftPos + 82, topPos + 50, 176, 0, width, 6);
        int height = menu.gasAmount() * 42 / TileEntityRBMKOutgasser.CAPACITY;
        graphics.blit(TEXTURE, leftPos + 115, topPos + 66 - height, 188, 42 - height, 10, height);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int x, int y, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, x, y, partialTick);
        renderTooltip(graphics, x, y);
        if (x >= leftPos + 115 && x < leftPos + 125 && y >= topPos + 24 && y < topPos + 66) {
            graphics.renderTooltip(font, Component.translatable("message.hbm.rbmk.tank_status",
                    menu.gasType().getDescription(), menu.gasAmount(), TileEntityRBMKOutgasser.CAPACITY), x, y);
        }
    }
}
