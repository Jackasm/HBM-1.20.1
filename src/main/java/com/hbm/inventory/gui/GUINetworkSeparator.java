package com.hbm.inventory.gui;

import com.hbm.api.energy.IEnergyReceiver.ConnectionPriority;
import com.hbm.inventory.container.ContainerNetworkSeparator;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class GUINetworkSeparator extends AbstractContainerScreen<ContainerNetworkSeparator> {
    private EditBox limit;
    private ConnectionPriority priority;

    public GUINetworkSeparator(ContainerNetworkSeparator menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 216;
        imageHeight = 108;
    }

    @Override
    protected void init() {
        super.init();
        priority = menu.separator().getPriority();
        limit = new EditBox(font, leftPos + 9, topPos + 41, 98, 20, Component.translatable("hbm.network_separator.limit"));
        limit.setMaxLength(11);
        limit.setFilter(value -> value.chars().allMatch(c -> c >= '0' && c <= '9'));
        limit.setValue(Long.toString(menu.separator().getLimit()));
        addRenderableWidget(limit);
        addRenderableWidget(Button.builder(priorityLabel(), button -> {
            priority = ConnectionPriority.values()[(priority.ordinal() + 1) % ConnectionPriority.values().length];
            button.setMessage(priorityLabel());
        }).bounds(leftPos + 112, topPos + 41, 95, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            if (limit.getValue().isEmpty()) return;
            CompoundTag data = new CompoundTag();
            data.putLong("limit", Long.parseLong(limit.getValue()));
            data.putInt("priority", priority.ordinal());
            PacketHandler.sendToServer(new NBTControlPacket(data, menu.separator().getBlockPos()));
            onClose();
        }).bounds(leftPos + 112, topPos + 79, 95, 20).build());
        setInitialFocus(limit);
    }

    private Component priorityLabel() {
        return Component.translatable("hbm.network_separator.priority." + priority.ordinal());
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float tick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF26292C);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 9, 9, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("hbm.network_separator.limit"), 9, 28, 0xD0D0D0);
        graphics.drawString(font, Component.translatable("hbm.network_separator.priority"), 112, 28, 0xD0D0D0);
        graphics.drawString(font, Component.translatable("hbm.network_separator.rate", menu.separator().getSecondTransfer()),
                9, 85, 0xD0D0D0);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, tick);
    }
}
