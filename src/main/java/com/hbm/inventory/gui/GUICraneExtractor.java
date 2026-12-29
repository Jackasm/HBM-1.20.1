package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCraneExtractor;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.tileentity.network.CraneFilterState;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class GUICraneExtractor extends AbstractContainerScreen<ContainerCraneExtractor> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/storage/gui_crane_ejector.png");

    public GUICraneExtractor(ContainerCraneExtractor menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        imageWidth = 212;
        imageHeight = 185;
    }

    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (menu.getExtractor().maxEject())
            graphics.blit(TEXTURE, leftPos + 187, topPos + 34, 212, 0, 18, 18);
        if (menu.getExtractor().filters().whitelist())
            graphics.blit(TEXTURE, leftPos + 139, topPos + 33, 212, 18, 3, 6);
        else
            graphics.blit(TEXTURE, leftPos + 139, topPos + 47, 212, 18, 3, 6);
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, imageWidth / 2 - font.width(title) / 2, 6, 4210752, false);
        graphics.drawString(font, playerInventoryTitle, 26, imageHeight - 96 + 2, 4210752, false);
    }

    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        for (int slot = 0; slot < CraneFilterState.SLOTS; slot++) {
            int x = 71 + slot % 3 * 18;
            int y = 17 + slot / 3 * 18;
            ItemStack stack = menu.getExtractor().filters().getFilter(slot);
            if (!stack.isEmpty()) graphics.renderItem(stack, leftPos + x, topPos + y);
        }
        renderTooltip(graphics, mouseX, mouseY);
        for (int slot = 0; slot < CraneFilterState.SLOTS; slot++) {
            int x = leftPos + 71 + slot % 3 * 18;
            int y = topPos + 17 + slot / 3 * 18;
            if (mouseX < x || mouseX >= x + 16 || mouseY < y || mouseY >= y + 16) continue;
            ItemStack filter = menu.getExtractor().filters().getFilter(slot);
            if (!filter.isEmpty()) {
                graphics.renderTooltip(font, java.util.List.of(
                        filter.getHoverName(),
                        Component.literal("Mode: " + menu.getExtractor().filters().getMode(slot)),
                        Component.literal("Right click: next mode; Shift+right click: clear")
                ), java.util.Optional.empty(), mouseX, mouseY);
            } else graphics.renderTooltip(font, Component.literal("Left click with item to set filter"), mouseX, mouseY);
            break;
        }
        if (mouseX >= leftPos + 128 && mouseX < leftPos + 142 &&
                mouseY >= topPos + 30 && mouseY < topPos + 56)
            graphics.renderTooltip(font, Component.literal(
                    menu.getExtractor().filters().whitelist() ? "Whitelist" : "Blacklist"), mouseX, mouseY);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= leftPos + 187 && mouseX < leftPos + 205
                && mouseY >= topPos + 34 && mouseY < topPos + 52) {
            CompoundTag data = new CompoundTag();
            data.putBoolean("maxEject", true);
            PacketHandler.sendToServer(new NBTControlPacket(data, menu.getExtractor().getBlockPos()));
            return true;
        }
        if (button == 0 && mouseX >= leftPos + 97 && mouseX < leftPos + 111
                && mouseY >= topPos + 30 && mouseY < topPos + 56) {
            CompoundTag data = new CompoundTag();
            data.putBoolean("whitelist", true);
            PacketHandler.sendToServer(new NBTControlPacket(data, menu.getExtractor().getBlockPos()));
            net.minecraft.client.Minecraft.getInstance().getSoundManager()
                    .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }
        if (button == 0 || button == 1) {
            for (int slot = 0; slot < CraneFilterState.SLOTS; slot++) {
                int x = leftPos + 40 + slot % 3 * 18;
                int y = topPos + 17 + slot / 3 * 18;
                if (mouseX < x || mouseX >= x + 16 || mouseY < y || mouseY >= y + 16) continue;
                CompoundTag data = new CompoundTag();
                if (button == 1) {
                    if (hasShiftDown()) data.putInt("clearFilter", slot);
                    else data.putInt("nextFilterMode", slot);
                } else if (net.minecraft.client.Minecraft.getInstance().player == null ||
                        net.minecraft.client.Minecraft.getInstance().player.containerMenu.getCarried().isEmpty()) {
                    data.putInt("clearFilter", slot);
                } else {
                    data.putInt("filterSlot", slot);
                    data.put("filterItem", net.minecraft.client.Minecraft.getInstance().player.containerMenu
                            .getCarried().copyWithCount(1).save(new CompoundTag()));
                }
                PacketHandler.sendToServer(new NBTControlPacket(data, menu.getExtractor().getBlockPos()));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
