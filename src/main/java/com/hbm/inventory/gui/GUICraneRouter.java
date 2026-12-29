package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCraneRouter;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityCraneRouter;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Layout coordinates and texture are from the original HBM Crane Router GUI. */
public class GUICraneRouter extends AbstractContainerScreen<ContainerCraneRouter> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/storage/gui_crane_router.png");
    private static final String[] MODES = {"OFF", "WHITELIST", "BLACKLIST", "WILDCARD"};

    public GUICraneRouter(ContainerCraneRouter menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 256;
        imageHeight = 201;
    }

    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, 256, 93);
        graphics.blit(TEXTURE, leftPos + 39, topPos + 93, 39, 93, 176, 108);
        for (int column = 0; column < 2; column++)
            for (int row = 0; row < 3; row++) {
                int side = column * 3 + row;
                graphics.blit(TEXTURE, leftPos + 7 + column * 222, topPos + 16 + row * 26,
                        238, 93 + menu.getRouter().mode(side) * 18, 18, 18);
            }
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, imageWidth / 2 - font.width(title) / 2, 5, 4210752, false);
        graphics.drawString(font, playerInventoryTitle, 47, imageHeight - 96 + 2, 4210752, false);
    }

    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        for (int slot = 0; slot < 30; slot++) {
            int column = slot / 15, row = slot % 15 / 5, offset = slot % 5;
            int x = 34 + offset * 18 + column * 98, y = 17 + row * 26;
            ItemStack filter = menu.getRouter().filter(slot);
            if (!filter.isEmpty()) graphics.renderItem(filter, leftPos + x, topPos + y);
        }
        renderTooltip(graphics, mouseX, mouseY);
        for (int slot = 0; slot < 30; slot++) {
            int column = slot / 15, row = slot % 15 / 5, offset = slot % 5;
            int x = leftPos + 34 + offset * 18 + column * 98;
            int y = topPos + 17 + row * 26;
            if (mouseX < x || mouseX >= x + 16 || mouseY < y || mouseY >= y + 16) continue;
            ItemStack filter = menu.getRouter().filter(slot);
            if (!filter.isEmpty()) {
                graphics.renderTooltip(font, java.util.List.of(
                        filter.getHoverName(),
                        Component.literal("Mode: " + menu.getRouter().filterMode(slot)),
                        Component.literal("Right click: next mode; Shift+right click: clear")
                ), java.util.Optional.empty(), mouseX, mouseY);
            } else graphics.renderTooltip(font, Component.literal("Left click with item to set filter"), mouseX, mouseY);
            return;
        }
        for (int side = 0; side < 6; side++) {
            int x = leftPos + 7 + side / 3 * 222, y = topPos + 16 + side % 3 * 26;
            if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) {
                graphics.renderTooltip(font, Component.literal(MODES[menu.getRouter().mode(side)]), mouseX, mouseY);
                return;
            }
        }
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int side = 0; side < 6; side++) {
                int x = leftPos + 7 + side / 3 * 222, y = topPos + 16 + side % 3 * 26;
                if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) {
                    CompoundTag data = new CompoundTag();
                    data.putInt("toggle", side);
                    PacketHandler.sendToServer(new NBTControlPacket(data, menu.getRouter().getBlockPos()));
                    return true;
                }
            }
        }
        if (button == 0 || button == 1) {
            for (int slot = 0; slot < 30; slot++) {
                int column = slot / 15, row = slot % 15 / 5, offset = slot % 5;
                int x = leftPos + 34 + offset * 18 + column * 98;
                int y = topPos + 17 + row * 26;
                if (mouseX < x || mouseX >= x + 16 || mouseY < y || mouseY >= y + 16) continue;
                CompoundTag data = new CompoundTag();
                ItemStack carried = Minecraft.getInstance().player == null
                        ? ItemStack.EMPTY : Minecraft.getInstance().player.containerMenu.getCarried();
                if (button == 1) {
                    if (hasShiftDown()) data.putInt("clearFilter", slot);
                    else data.putInt("nextFilterMode", slot);
                } else if (carried.isEmpty()) data.putInt("clearFilter", slot);
                else {
                    data.putInt("filterSlot", slot);
                    data.put("filterItem", carried.copyWithCount(1).save(new CompoundTag()));
                }
                PacketHandler.sendToServer(new NBTControlPacket(data, menu.getRouter().getBlockPos()));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
