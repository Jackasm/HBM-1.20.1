package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPneumoStorageAccess;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import java.util.Locale;

public class GUIPneumoStorageAccess extends AbstractContainerScreen<ContainerPneumoStorageAccess> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/gui/storage/gui_pneumatic_access.png");
    private EditBox search;
    private String pendingSearch = "";
    private String sentSearch = "";
    private int searchDelay;
    private static int preferredSort;
    private static boolean startFocused;
    private static boolean detailedSearch;
    private int sort = preferredSort;
    private boolean dragging;

    public GUIPneumoStorageAccess(ContainerPneumoStorageAccess menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 210;
        imageHeight = 251;
        inventoryLabelX = 42;
        inventoryLabelY = 157;
    }

    @Override protected void init() {
        super.init();
        search = new EditBox(font, leftPos + 79, topPos + 129, 86, 12, Component.translatable("hbm.pneumatic.search"));
        search.setMaxLength(50);
        search.setBordered(false);
        search.setValue(pendingSearch);
        search.setResponder(value -> { pendingSearch = value; searchDelay = 4; });
        addRenderableWidget(search);
        if (startFocused) setInitialFocus(search);
        menu.configureClient(pendingSearch, sort, detailedSearch);
    }

    private void send(CompoundTag data) {
        data.putInt("menu", menu.containerId);
        PacketHandler.sendToServer(new NBTControlPacket(data, menu.getAccess().getBlockPos()));
    }

    @Override protected void containerTick() {
        super.containerTick();
        if (searchDelay > 0) searchDelay--;
        if (searchDelay == 0 && !sentSearch.equals(pendingSearch)) {
            sentSearch = pendingSearch;
            menu.configureClient(pendingSearch, sort, detailedSearch);
        }
    }

    @Override protected void renderBg(@NotNull GuiGraphics g, float partialTick, int x, int y) {
        g.blit(TEXTURE, leftPos + 34, topPos, 0, 0, 176, 251);
        g.blit(TEXTURE, leftPos, topPos, 176, 15, 32, 122);
        g.blit(TEXTURE, leftPos + 7, topPos + 7 + sort * 18, 208, 0, 18, 18);
        if (detailedSearch) g.blit(TEXTURE, leftPos + 7, topPos + 97, 208, 18, 18, 18);
        if (startFocused) g.blit(TEXTURE, leftPos + 7, topPos + 79, 208, 18, 18, 18);
        int scroll = menu.pages() <= 1 ? 0 : (int)(91.0 * menu.page() / (menu.pages() - 1));
        g.blit(TEXTURE, leftPos + 188, topPos + 17 + scroll, dragging ? 188 : 176, 0, 12, 15);
    }

    @Override protected void renderLabels(@NotNull GuiGraphics g, int x, int y) {
        g.drawString(font, title, 34 + (176 - font.width(title)) / 2, 5, 0x404040, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }

    private static String compact(long n) {
        if (n < 1000) return Long.toString(n);
        String[] units = {"k", "M", "G", "T", "P", "E"};
        double value = n;
        int i = -1;
        while (value >= 1000 && i < units.length - 1) { value /= 1000; i++; }
        return String.format(Locale.ROOT, value < 10 ? "%.1f%s" : "%.0f%s", value, units[i]);
    }

    @Override public void render(@NotNull GuiGraphics g, int x, int y, float partialTick) {
        renderBackground(g);
        super.render(g, x, y, partialTick);
        // Количество отображается независимо от размера ItemStack-прокси.
        for (int i = 0; i < ContainerPneumoStorageAccess.GRID_SIZE; i++) {
            if (!menu.getSlot(i).hasItem() || menu.quantity(i) <= 0) continue;
            String value = compact(menu.quantity(i));
            g.pose().pushPose();
            g.pose().translate(leftPos + menu.getSlot(i).x + 16, topPos + menu.getSlot(i).y + 16, 300);
            g.pose().scale(.5f, .5f, 1);
            g.drawString(font, value, -font.width(value), -font.lineHeight, 0xFFFFFF, true);
            g.pose().popPose();
        }
        renderTooltip(g, x, y);
        for (int i = 0; i < ContainerPneumoStorageAccess.GRID_SIZE; i++) {
            var slot = menu.getSlot(i);
            if (slot.hasItem() && isHovering(slot.x, slot.y, 16, 16, x, y)) {
                if (menu.getCarried().isEmpty()) g.renderTooltip(font, Component.translatable("hbm.pneumatic.quantity", menu.quantity(i)), x, y - 28);
                return;
            }
        }
        if (isHovering(7, 97, 18, 18, x, y)) {
            g.renderTooltip(font, Component.translatable("hbm.pneumatic.detailed_search", Component.translatable(detailedSearch ? "options.on" : "options.off")), x, y);
            return;
        }
        if (isHovering(7, 79, 18, 18, x, y)) {
            g.renderTooltip(font, Component.translatable("hbm.pneumatic.focus_search", Component.translatable(startFocused ? "options.on" : "options.off")), x, y);
            return;
        }
        for (int i = 0; i < 4; i++) if (isHovering(7, 7 + i * 18, 18, 18, x, y)) {
            g.renderTooltip(font, Component.translatable("hbm.pneumatic.sort." + i), x, y);
            return;
        }
    }

    private void page(int value) {
        int wanted = Math.max(0, Math.min(menu.pages() - 1, value));
        if (wanted == menu.page()) return;
        menu.scrollClient(wanted);
    }

    private void scrollTo(double y) {
        double fraction = Math.max(0, Math.min(1, (y - topPos - 24) / 91));
        page((int)Math.round(fraction * (menu.pages() - 1)));
    }

    @Override public boolean mouseScrolled(double x, double y, double delta) {
        if (isHovering(0, 0, imageWidth, imageHeight, x, y)) {
            page(menu.page() + (delta > 0 ? -1 : 1));
            return true;
        }
        return super.mouseScrolled(x, y, delta);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0) {
            for (int i = 0; i < 4; i++) if (isHovering(7, 7 + i * 18, 18, 18, x, y)) {
                sort = preferredSort = i;
                menu.configureClient(pendingSearch, sort, detailedSearch);
                return true;
            }
            if (isHovering(7, 97, 18, 18, x, y)) {
                detailedSearch = !detailedSearch;
                menu.configureClient(pendingSearch, sort, detailedSearch);
                return true;
            }
            if (isHovering(7, 79, 18, 18, x, y)) {
                startFocused = !startFocused;
                return true;
            }
            if (isHovering(188, 16, 14, 108, x, y)) {
                dragging = true;
                scrollTo(y);
                return true;
            }
        }
        if (button == 0 || button == 1) for (int i = 0; i < ContainerPneumoStorageAccess.GRID_SIZE; i++) {
            var slot = menu.getSlot(i);
            if (!isHovering(slot.x, slot.y, 16, 16, x, y)) continue;
            CompoundTag tag = new CompoundTag();
            tag.putInt("slot", i);
            tag.putInt("click", hasShiftDown() && button == 0 ? 2 : button);
            tag.put("sample", slot.getItem().save(new CompoundTag()));
            send(tag);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (dragging && button == 0) { scrollTo(y); return true; }
        return super.mouseDragged(x, y, button, dx, dy);
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        if (dragging && button == 0) { dragging = false; return true; }
        return super.mouseReleased(x, y, button);
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (search != null && search.isFocused() && key != 256) return search.keyPressed(key, scan, modifiers) || search.canConsumeInput();
        return super.keyPressed(key, scan, modifiers);
    }
}
