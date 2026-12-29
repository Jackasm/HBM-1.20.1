package com.hbm.inventory.gui;

import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.SatCoordPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import org.lwjgl.glfw.GLFW;

public final class GUISatCoord extends Screen {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/gui/gui_sat_coord.png");
    private final InteractionHand hand;
    private final int frequency;
    private final EditBox[] fields = new EditBox[3];
    private int left, top;

    private GUISatCoord(InteractionHand hand, int frequency) {
        super(ModItems.SAT_COORD.get().getDescription());
        this.hand = hand;
        this.frequency = frequency;
    }

    public static void open(InteractionHand hand, int frequency) {
        Minecraft.getInstance().setScreen(new GUISatCoord(hand, frequency));
    }

    @Override protected void init() {
        left = (width - 176) / 2;
        top = (height - 126) / 2;
        for (int i = 0; i < fields.length; i++) {
            String value = fields[i] == null ? "" : fields[i].getValue();
            EditBox field = new EditBox(font, left + 65, top + 21 + i * 36, 48, 12, Component.literal("XYZ".substring(i, i + 1)));
            field.setBordered(false);
            field.setMaxLength(7);
            field.setFilter(input -> input.matches("-?[0-9]*"));
            field.setValue(value);
            fields[i] = addRenderableWidget(field);
        }
        setInitialFocus(fields[0]);
    }

    private boolean connected() {
        var stack = minecraft.player.getItemInHand(hand);
        return stack.is(ModItems.SAT_COORD.get()) && ISatChip.getFreq(stack) == frequency
                && stack.hasTag() && stack.getTag().getBoolean("connected");
    }

    private boolean overSend(double x, double y) {
        return x >= left + 133 && x < left + 151 && y >= top + 52 && y < top + 70;
    }

    private void send() {
        if (!connected()) return;
        try {
            int x = Integer.parseInt(fields[0].getValue());
            int y = fields[1].getValue().isEmpty() ? -1 : Integer.parseInt(fields[1].getValue());
            int z = Integer.parseInt(fields[2].getValue());
            if (y != -1 && minecraft.level.isOutsideBuildHeight(y)) return;
            PacketHandler.sendToServer(new SatCoordPacket(hand, frequency, new BlockPos(x, y, z)));
            onClose();
        } catch (NumberFormatException ignored) {
            // Keep incomplete coordinates editable.
        }
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            send();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && overSend(x, y)) {
            send();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override public void render(GuiGraphics graphics, int x, int y, float partialTick) {
        renderBackground(graphics);
        graphics.blit(TEXTURE, left, top, 0, 0, 176, 126);
        for (int i = 0; i < fields.length; i++)
            if (fields[i].isFocused()) graphics.blit(TEXTURE, left + 61, top + 16 + i * 36, 0, 126, 54, 18);
        if (connected()) {
            graphics.blit(TEXTURE, left + 120, top + 17, 194, 0, 7, 7);
            graphics.blit(TEXTURE, left + 120, top + 25, 194, 0, 7, 7);
        } else {
            graphics.drawCenteredString(font, Component.translatable("gui.hbm.sat_coord.offline"), width / 2, top + 130, 0xFF8888);
        }
        super.render(graphics, x, y, partialTick);
        if (overSend(x, y)) graphics.renderTooltip(font, Component.translatable("gui.hbm.sat_coord.send"), x, y);
    }

    @Override public boolean isPauseScreen() { return false; }
}
