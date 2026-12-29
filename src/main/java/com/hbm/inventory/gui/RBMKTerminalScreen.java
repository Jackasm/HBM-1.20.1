package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerRadioTorch;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKTerminal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

public final class RBMKTerminalScreen extends AbstractContainerScreen<ContainerRadioTorch> {
    private static final String TEXT = "gui.hbm.rbmk.terminal.";
    private final TileEntityRBMKTerminal terminal;
    private EditBox command;

    public RBMKTerminalScreen(ContainerRadioTorch menu, Inventory inv, Component title) {
        super(menu, inv, title);
        terminal = (TileEntityRBMKTerminal) menu.getBE();
        imageWidth = 302;
        imageHeight = 235;
    }

    @Override
    protected void init() {
        super.init();
        String previous = command == null ? "" : command.getValue();
        command = addRenderableWidget(new EditBox(font, leftPos + 8, topPos + 208, 221, 19,
                Component.translatable(TEXT + "command")));
        command.setMaxLength(TileEntityRBMKTerminal.MAX_LINE);
        command.setValue(previous);
        command.setHint(Component.translatable(TEXT + "command"));
        addRenderableWidget(Button.builder(Component.translatable(TEXT + "execute"), button -> submit())
                .bounds(leftPos + 235, topPos + 208, 59, 19).build());
        setInitialFocus(command);
    }

    private void submit() {
        if (command.getValue().isBlank()) return;
        var tag = new CompoundTag();
        tag.putString("cmd", command.getValue());
        PacketDispatcher.sendToServer(new NBTControlPacket(tag, terminal.getBlockPos()));
        command.setValue("");
        setFocused(command);
    }

    public String draftFor(TileEntityRBMKTerminal entity) {
        return terminal == entity && command != null ? command.getValue() : "";
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (command.isFocused()) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                submit();
                return true;
            }
            if (minecraft != null && minecraft.options.keyInventory.matches(keyCode, scanCode)) return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF20252B);
        graphics.fill(leftPos + 6, topPos + 42, leftPos + imageWidth - 6, topPos + 202, 0xFF111613);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int color = terminal.repeating() ? 0xFFB36B : 0x8EFFA4;
        graphics.drawString(font, title, 8, 8, 0xFFFFFF, false);
        Component status = Component.translatable(TEXT + "status", terminal.channel().isEmpty() ? "—" : terminal.channel(),
                Component.translatable(TEXT + (terminal.repeating() ? "repeating" : "idle")));
        graphics.drawString(font, font.plainSubstrByWidth(status.getString(), 286), 8, 19, color, false);
        graphics.drawString(font, Component.translatable(TEXT + "help"), 8, 30, 0xB9C1C3, false);
        for (int i = 0; i < TileEntityRBMKTerminal.HISTORY_SIZE; i++) {
            String line = terminal.line(TileEntityRBMKTerminal.HISTORY_SIZE - 1 - i).getString();
            if (!line.isEmpty()) graphics.drawString(font, font.plainSubstrByWidth(line, 278), 10, 47 + i * 9, color, false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}