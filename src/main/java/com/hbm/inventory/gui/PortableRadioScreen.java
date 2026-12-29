package com.hbm.inventory.gui;

import com.hbm.items.tool.PortableRadioItem;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.server.PortableRadioPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

public final class PortableRadioScreen extends Screen {
    private final InteractionHand hand;
    private String channel;

    private PortableRadioScreen(InteractionHand hand, String channel) {
        super(Component.translatable("gui.hbm.radio.channel"));
        this.hand = hand;
        this.channel = channel;
    }

    public static void open(InteractionHand hand, String channel) {
        Minecraft.getInstance().setScreen(new PortableRadioScreen(hand, channel));
    }

    @Override
    protected void init() {
        EditBox input = addRenderableWidget(new EditBox(font, width / 2 - 90, height / 2 - 10, 180, 20, title));
        input.setMaxLength(PortableRadioItem.MAX_LENGTH);
        input.setValue(channel);
        input.setResponder(value -> channel = value);
        setInitialFocus(input);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            PacketDispatcher.sendToServer(new PortableRadioPacket(hand, channel));
            onClose();
        }).bounds(width / 2 - 90, height / 2 + 20, 180, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float ticks) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 30, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, ticks);
    }
}
