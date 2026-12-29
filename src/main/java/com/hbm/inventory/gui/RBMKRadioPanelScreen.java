package com.hbm.inventory.gui;

import com.hbm.blocks.machine.rbmk.RBMKMiniPanel.Kind;
import com.hbm.inventory.container.ContainerRadioTorch;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRadioPanel;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRadioPanel.Settings;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRadioPanel.DisplayOptions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public final class RBMKRadioPanelScreen extends AbstractContainerScreen<ContainerRadioTorch> {
    private final TileEntityRBMKRadioPanel panel;
    private final List<EditBox> fields = new ArrayList<>();
    private final List<String> fieldNames = new ArrayList<>();
    private CycleButton<Boolean> leadingZeroes;
    private CycleButton<Boolean> compact;
    private CycleButton<Boolean> active;
    private CycleButton<Boolean> polling;
    private int index;
    private boolean invalid;

    public RBMKRadioPanelScreen(ContainerRadioTorch menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        panel = (TileEntityRBMKRadioPanel) menu.getBE();
        imageWidth = 246;
        imageHeight = 208;
    }

    @Override
    protected void init() {
        super.init();
        fields.clear();
        fieldNames.clear();
        Settings settings = panel.settings(index);
        button("<", 8, 24, 26, () -> select(-1));
        button(">", 212, 24, 26, () -> select(1));
        active = addRenderableWidget(CycleButton.onOffBuilder(settings.active())
                .create(leftPos + 8, topPos + 50, 110, 20, text("active")));
        polling = addRenderableWidget(CycleButton.onOffBuilder(settings.polling())
                .create(leftPos + 128, topPos + 50, 110, 20, text("polling")));

        field("label", settings.label(), TileEntityRBMKRadioPanel.MAX_LABEL);
        field("channel", settings.channel(), TileEntityRBMKRadioPanel.MAX_CHANNEL);
        field("color", String.format("%06X", settings.color()), 6);
        Kind kind = panel.kind();
        if (kind.hasBounds()) {
            boolean graph = kind == Kind.GRAPH;
            field("minimum", graph && settings.options().autoMin() ? "" : Long.toString(settings.min()), 20);
            field("maximum", graph && settings.options().autoMax() ? "" : Long.toString(settings.max()), 20);
            if (graph) {
                fields.get(3).setHint(text("auto"));
                fields.get(4).setHint(text("auto"));
            }
        } else if (kind.sendsCommands()) {
            field("command_on", settings.on(), TileEntityRBMKRadioPanel.MAX_COMMAND);
            if (kind == Kind.LEVER) field("command_off", settings.off(), TileEntityRBMKRadioPanel.MAX_COMMAND);
        } else if (kind == Kind.NUMITRON) {
            field("digit_mask", String.format("%02X", settings.options().digitMask()), 2);
            leadingZeroes = addRenderableWidget(CycleButton.onOffBuilder(settings.options().leadingZeroes())
                    .create(leftPos + 8, topPos + 155, 110, 20, text("leading_zeroes")));
            compact = addRenderableWidget(CycleButton.onOffBuilder(settings.options().compact())
                    .create(leftPos + 128, topPos + 155, 110, 20, text("compact")));
        }
        addRenderableWidget(Button.builder(text("save"), button -> save())
                .bounds(leftPos + 146, topPos + 181, 92, 20).build());
    }

    private void select(int step) {
        index = Math.floorMod(index + step, panel.kind().count);
        invalid = false;
        rebuildWidgets();
    }

    private void button(String label, int x, int y, int width, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> action.run())
                .bounds(leftPos + x, topPos + y, width, 20).build());
    }

    private void field(String key, String value, int limit) {
        var box = new EditBox(font, leftPos + 108, topPos + 75 + fields.size() * 20, 130, 17, text(key));
        box.setMaxLength(limit);
        box.setValue(value);
        fields.add(addRenderableWidget(box));
        fieldNames.add(key);
    }

    private void save() {
        try {
            int color = Integer.parseUnsignedInt(fields.get(2).getValue(), 16);
            Kind kind = panel.kind();
            boolean autoMin = kind == Kind.GRAPH && fields.get(3).getValue().isBlank();
            boolean autoMax = kind == Kind.GRAPH && fields.get(4).getValue().isBlank();
            long minimum = kind.hasBounds() && !autoMin ? Long.parseLong(fields.get(3).getValue()) : 0;
            long maximum = kind.hasBounds() && !autoMax ? Long.parseLong(fields.get(4).getValue()) : 100;
            String on = kind.sendsCommands() ? fields.get(3).getValue() : "";
            String off = kind == Kind.LEVER ? fields.get(4).getValue() : "";
            boolean numeric = kind == Kind.NUMITRON;
            int mask = numeric ? Integer.parseUnsignedInt(fields.get(3).getValue(), 16) : 0x7F;
            var options = new DisplayOptions(autoMin, autoMax, numeric && leadingZeroes.getValue(),
                    !numeric || compact.getValue(), mask);
            var settings = new Settings(active.getValue(), polling.getValue(), color, fields.get(0).getValue(),
                    fields.get(1).getValue(), on, off, minimum, maximum, options);
            var data = new CompoundTag();
            data.putInt("index", index);
            data.put("settings", settings.save());
            PacketDispatcher.sendToServer(new NBTControlPacket(data, panel.getBlockPos()));
            invalid = false;
        } catch (NumberFormatException ignored) {
            invalid = true;
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF20252B);
        graphics.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 1, topPos + 2, 0xFF7C8790);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 8, 0xFFFFFF, false);
        graphics.drawCenteredString(font, Component.literal((index + 1) + " / " + panel.kind().count),
                imageWidth / 2, 30, 0xFFFFFF);

        for (int i = 0; i < fields.size(); i++) {
            graphics.drawString(font, text(fieldNames.get(i)), 8, 80 + i * 20, 0xDDDDDD, false);
        }
        if (invalid) graphics.drawString(font, text("invalid"), 8, 187, 0xFF7676, false);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (minecraft != null && getFocused() instanceof EditBox box && box.isFocused()
                && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private static Component text(String key) {
        return Component.translatable("gui.hbm.rbmk.radio_panel." + key);
    }
}