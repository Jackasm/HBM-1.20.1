package com.hbm.inventory.gui;

import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityRadioAutocal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

public final class RadioAutocalScreen extends Screen {
    private final TileEntityRadioAutocal tile;
    private MultiLineEditBox editor;
    private Button ignore, auto, upload;
    private int left, top, panel;

    private RadioAutocalScreen(TileEntityRadioAutocal tile) {
        super(Component.literal("AUTOCAL  /  MSES 1.1"));
        this.tile = tile;
    }

    public static void open(TileEntityRadioAutocal tile) {
        Minecraft.getInstance().setScreen(new RadioAutocalScreen(tile));
    }

    @Override protected void init() {
        String text = editor == null ? tile.source() : editor.getValue();
        panel = Math.min(540, width - 16);
        left = (width - panel) / 2;
        top = 8;
        editor = addRenderableWidget(new MultiLineEditBox(font, left, top + 16, panel, height - 136,
                Component.literal("# MSES"), title));
        editor.setCharacterLimit(TileEntityRadioAutocal.MAX_SOURCE);
        editor.setValue(text);
        setInitialFocus(editor);
        upload = button(0, "upload");
        button(1, "power");
        ignore = button(2, "ignore");
        auto = button(3, "auto");
    }

    private Button button(int index, String key) {
        int step = panel / 4;
        return addRenderableWidget(Button.builder(Component.translatable("hbm.autocal." + key), b -> {
            CompoundTag data = new CompoundTag();
            if (index == 0) data.putString("payload", editor.getValue().replace("\r\n", "\n"));
            else data.putBoolean(index == 1 ? "on" : key, true);
            PacketHandler.sendToServer(new NBTControlPacket(data, tile.getBlockPos()));
        }).bounds(left + index * step, height - 30, step - 2, 20).build());
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void tick() {
        editor.tick();
        if (tile.isRemoved() || !tile.hasPermission(minecraft.player)) onClose();
    }

    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        renderBackground(g);
        upload.active = TileEntityRadioAutocal.valid(editor.getValue().replace("\r\n", "\n"));
        ignore.setMessage(label("ignore", tile.ignoreErrors()));
        auto.setMessage(label("auto", tile.autoReboot()));
        g.drawString(font, title, left, top, 0xD6E4EF);
        String status = !upload.active ? "invalid" : tile.paused() ? "paused" : tile.running() ? "running" : "stopped";
        Component message = Component.translatable("hbm.autocal." + status);
        g.drawString(font, message, left + panel - font.width(message), top, tile.running() ? 0x91E6BE : 0xFFBB77);
        g.fill(left, height - 108, left + panel, height - 35, 0xDE101819);
        for (int i = 0; i < 6; i++)
            g.drawString(font, font.plainSubstrByWidth(tile.message(i), panel - 8), left + 4,
                    height - 103 + i * 11, i == 0 ? 0x83F2BD : 0xB6CFCA);
        super.render(g, x, y, partial);
    }

    private Component label(String key, boolean active) {
        return Component.translatable("hbm.autocal." + key).append(active ? " +" : " -");
    }
}
