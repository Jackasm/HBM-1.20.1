package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFlowControlPump;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityFlowControlPump;
import com.hbm.util.HBMEnums.ConnectionPriority;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class GUIFlowControlPump extends AbstractContainerScreen<ContainerFlowControlPump> {
    private int pressure;
    private ConnectionPriority priority;

    public GUIFlowControlPump(ContainerFlowControlPump menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 264;
        imageHeight = 120;
    }

    private Component priorityLabel() {
        return Component.translatable("hbm.network_separator.priority." + priority.ordinal());
    }

    @Override
    protected void init() {
        super.init();
        var pump = menu.pump();
        priority = pump.getPriority();
        pressure = pump.tank().getPressure();
        var buffer = new EditBox(font, leftPos + 9, topPos + 44, 78, 20, Component.translatable("hbm.flow_pump.buffer"));
        buffer.setMaxLength(5);
        buffer.setFilter(value -> value.isEmpty() || value.matches("[0-9]{1,5}")
                && Integer.parseInt(value) <= TileEntityFlowControlPump.MAX_BUFFER);
        buffer.setValue(Integer.toString(pump.getBuffer()));
        addRenderableWidget(buffer);
        var pressureButton = addRenderableWidget(Button.builder(Component.literal(Integer.toString(pressure)), button -> {
            pressure = (pressure + 1) % 6;
            button.setMessage(Component.literal(Integer.toString(pressure)));
        }).bounds(leftPos + 95, topPos + 44, 64, 20).build());
        pressureButton.active = pump.tank().getFill() == 0;
        addRenderableWidget(Button.builder(priorityLabel(), button -> {
            var values = ConnectionPriority.values();
            priority = values[(priority.ordinal() + 1) % values.length];
            button.setMessage(priorityLabel());
        }).bounds(leftPos + 167, topPos + 44, 88, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            if (buffer.getValue().isEmpty()) return;
            CompoundTag data = new CompoundTag();
            data.putInt("capacity", Integer.parseInt(buffer.getValue()));
            data.putInt("pressure", pressure);
            data.putInt("priority", priority.ordinal());
            PacketHandler.sendToServer(new NBTControlPacket(data, pump.getBlockPos()));
            onClose();
        }).bounds(leftPos + 167, topPos + 90, 88, 20).build());
        setInitialFocus(buffer);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float tick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF26292C);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        var pump = menu.pump();
        graphics.drawString(font, title, 9, 9, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("hbm.flow_pump.buffer"), 9, 30, 0xD0D0D0);
        graphics.drawString(font, Component.translatable("hbm.flow_pump.pressure"), 95, 30, 0xD0D0D0);
        graphics.drawString(font, Component.translatable("hbm.network_separator.priority"), 167, 30, 0xD0D0D0);
        graphics.drawString(font, pump.tank().getTankType().getLocalizedName(), 9, 73, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("hbm.flow_pump.stored", pump.tank().getFill()), 9, 86, 0xD0D0D0);
        if (pump.disabled()) graphics.drawString(font, Component.translatable("hbm.flow_pump.disabled"), 9, 100, 0xFF7777);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, tick);
    }
}
