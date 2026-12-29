package com.hbm_addons.supply;

import com.hbm.network.PacketDispatcher;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.network.server.SupplySubmitPacket;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class CorporateSoyuzScreen extends AbstractContainerScreen<CorporateSoyuzMenu> {
    private static final int ARRIVAL = 0xFF81E6D0;
    private static final int DISPATCH = 0xFFFFC078;
    private static final int SLOT_BG = 0xFF171E21;
    private static final int EFFECT_MS = 850;

    private Button submit;
    private int seenArrival;
    private int seenDispatch;
    private long landingAt = -EFFECT_MS;
    private long dispatchAt = -EFFECT_MS;
    private long requestAt = -EFFECT_MS;
    private ItemStack[] submitted = new ItemStack[SupplyCargo.CHAMBER_SIZE];

    public CorporateSoyuzScreen(CorporateSoyuzMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = CorporateSoyuzMenu.WIDTH;
        imageHeight = CorporateSoyuzMenu.HEIGHT;
    }

    @Override protected void init() {
        super.init();
        submit = addRenderableWidget(Button.builder(Component.translatable("hbm.supply.send"), button -> {
            for (int i = 0; i < submitted.length; i++) {
                submitted[i] = menu.getSlot(i + SupplyCargo.CHAMBER_SIZE).getItem().copy();
            }
            requestAt = Util.getMillis();
            button.active = false;
            PacketDispatcher.sendToServer(new SupplySubmitPacket(menu.containerId, menu.sendToken()));
        }).bounds(leftPos + 124, topPos + 16, 62, 16).build());
    }

    @Override protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF20292C);
        graphics.renderOutline(leftPos, topPos, imageWidth, imageHeight, 0xFF586569);
        panel(graphics, 17, 15, ARRIVAL);
        panel(graphics, 117, 15, DISPATCH);
        for (int i = CorporateSoyuzMenu.FIRST_PLAYER_SLOT; i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            well(graphics, leftPos + slot.x, topPos + slot.y);
        }
    }

    private void panel(GuiGraphics graphics, int x, int y, int accent) {
        int left = leftPos + x;
        int top = topPos + y;
        graphics.fill(left, top, left + 78, top + 76, 0xFF293437);
        graphics.renderOutline(left, top, 78, 76, 0xFF415256);
        graphics.fill(left, top, left + 2, top + 76, accent);
        int slotX = leftPos + x + 12;
        for (int i = 0; i < SupplyCargo.CHAMBER_SIZE; i++) {
            well(graphics, slotX + i % 3 * CorporateSoyuzMenu.STEP,
                    topPos + CorporateSoyuzMenu.ITEM_Y + i / 3 * CorporateSoyuzMenu.STEP);
        }
    }

    private void well(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, SLOT_BG);
        graphics.renderOutline(x - 1, y - 1, 18, 18, 0xFF4A5A5D);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 4, 0xDFE8E4, false);
        graphics.drawString(font, Component.translatable("hbm.supply.receive"), 29, 21, ARRIVAL, false);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        long now = Util.getMillis();
        if (menu.arrivalRevision() != seenArrival) {
            seenArrival = menu.arrivalRevision();
            landingAt = now;
        }
        if (menu.dispatchRevision() != seenDispatch) {
            seenDispatch = menu.dispatchRevision();
            dispatchAt = now;
            for (int i = 0; i < submitted.length; i++) {
                if ((menu.dispatchMask() & (1 << i)) != 0 && submitted[i] != null) {
                    var current = menu.getSlot(i + SupplyCargo.CHAMBER_SIZE).getItem();
                    if (ItemStack.isSameItemSameTags(current, submitted[i])) submitted[i].shrink(current.getCount());
                }
            }
            requestAt = -EFFECT_MS;
        }
        boolean staged = false;
        for (int i = SupplyCargo.CHAMBER_SIZE; i < CorporateSoyuzMenu.FIRST_PLAYER_SLOT; i++) {
            if (menu.getSlot(i).hasItem()) staged = true;
        }
        submit.active = AddonConfig.enableQuests && staged && menu.sendToken() != 0
                && now - requestAt >= EFFECT_MS && now - dispatchAt >= EFFECT_MS;
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partial);
        if (now - landingAt < EFFECT_MS) animate(graphics, now - landingAt, false);
        if (now - dispatchAt < EFFECT_MS) {
            if (menu.dispatchMask() != 0) animate(graphics, now - dispatchAt, true);
            else graphics.drawCenteredString(font, Component.translatable("hbm.supply.no_demand"),
                    leftPos + imageWidth / 2, topPos + 85, 0xFFFFA991);
        }
        renderTooltip(graphics, mouseX, mouseY);
    }

    private void animate(GuiGraphics graphics, long elapsed, boolean sending) {
        int mask = sending ? menu.dispatchMask() : menu.arrivalMask();
        int color = sending ? DISPATCH : ARRIVAL;
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 320);
        for (int i = 0; i < SupplyCargo.CHAMBER_SIZE; i++) {
            if ((mask & (1 << i)) == 0) continue;
            var slot = menu.getSlot(i + (sending ? SupplyCargo.CHAMBER_SIZE : 0));
            int x = leftPos + slot.x;
            int y = topPos + slot.y;
            float progress = Math.max(0, Math.min(1, (elapsed - 60F * (i / 3)) / 730F));
            if (progress >= 1) continue;
            ItemStack stack = sending ? submitted[i] : slot.getItem();
            if (stack == null || stack.isEmpty()) continue;
            if (!sending) graphics.fill(x, y, x + 16, y + 16, SLOT_BG);
            if (sending || progress >= .2F) {
                graphics.pose().pushPose();
                graphics.pose().translate(0, 0, 12);
                int rise = sending ? 3 + Math.round(15 * progress) : Math.round(13 * (1 - progress));
                graphics.renderItem(stack, x, y - rise);
                if (sending || progress > .65F) graphics.renderItemDecorations(font, stack, x, y - rise);
                graphics.pose().popPose();
            }
            graphics.renderOutline(x - 1, y - 1, 18, 18, color);
            int phase = (int) (elapsed / 70);
            int previous = y + 4;
            for (int segment = 0; segment < 6; segment++) {
                int px = x - 1 + segment * 3;
                int py = y + 3 + ((segment + phase + i) % 3) * 2;
                graphics.fill(px, Math.min(previous, py), px + 1, Math.max(previous, py) + 1, color);
                graphics.fill(px, py, px + 3, py + 1, color);
                previous = py;
            }
        }
        graphics.pose().popPose();
    }
}
