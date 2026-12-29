package com.hbm.inventory.gui;

import com.hbm.api.pneumatic.PneumaticTransport;
import com.hbm.inventory.container.ContainerPneumoStorage;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumaticStorageBase;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageMono;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.Optional;
import java.util.Locale;

public class GUIPneumoStorage extends AbstractContainerScreen<ContainerPneumoStorage> {
    private static final ResourceLocation MONO = new ResourceLocation("hbm", "textures/gui/storage/gui_pneumatic_mono.png");
    private static final ResourceLocation CLUTTER = new ResourceLocation("hbm", "textures/gui/storage/gui_pneumatic_clutter.png");
    private final TileEntityPneumaticStorageBase storage;

    public GUIPneumoStorage(ContainerPneumoStorage menu, Inventory inv, Component title) {
        super(menu, inv, title);
        storage = menu.getStorage();
        imageWidth = 200;
        imageHeight = menu.isMono() ? 181 : 235;
        inventoryLabelY = imageHeight - 94;
    }

    @Override protected void renderBg(@NotNull GuiGraphics g, float partialTick, int x, int y) {
        ResourceLocation texture = menu.isMono() ? MONO : CLUTTER;
        g.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (menu.isMono()) for (int i = 0; i < 3; i++) {
            int width = (int)(storage.getAmountAt(i) * 124 / TileEntityPneumoStorageMono.CAPACITY);
            if (width > 0) g.blit(texture, leftPos + 44, topPos + 17 + 18 * i, 0, 181, Math.min(124, width), 16);
        }
        g.blit(texture, leftPos + 174 + 4 * (Math.max(1, Math.min(5, storage.compair.getPressure())) - 1), topPos + 36, 200, 0, 4, 8);
        double fill = Math.max(0, Math.min(1, (double)storage.compair.getFill() / Math.max(1, storage.compair.getMaxFill())));
        for (int i = 0; i < 21; i++) {
            double angle = Math.toRadians(135 + i * 270.0 / 20);
            int px = leftPos + 184 + (int)Math.round(Math.cos(angle) * 5);
            int py = topPos + 25 + (int)Math.round(Math.sin(angle) * 5);
            g.fill(px, py, px + 1, py + 1, i / 20.0 < fill ? 0xFFCA6C43 : 0xFF49362E);
        }
    }

    @Override protected void renderLabels(@NotNull GuiGraphics g, int x, int y) {
        g.drawString(font, title, (imageWidth - font.width(title)) / 2, 5, 0x404040, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
        if (menu.isMono()) for (int i = 0; i < 3; i++) {
            if (storage.getSlotAt(i).isEmpty()) continue;
            long amount = storage.getAmountAt(i);
            String label = String.format(Locale.ROOT, "%,d (%.1f%%)", amount, 100.0 * amount / TileEntityPneumoStorageMono.CAPACITY);
            g.drawString(font, label, 50, 22 + 18 * i, 0, false);
        }
    }

    @Override public void render(@NotNull GuiGraphics g, int x, int y, float partialTick) {
        renderBackground(g);
        super.render(g, x, y, partialTick);
        renderTooltip(g, x, y);
        if (isHovering(174, 36, 20, 8, x, y)) g.renderTooltip(font, List.of(
                Component.translatable("hbm.pneumatic.pressure", storage.compair.getPressure()),
                Component.translatable("hbm.pneumatic.range", PneumaticTransport.range(storage.compair.getPressure()))), Optional.empty(), x, y);
        else if (isHovering(175, 16, 18, 18, x, y)) g.renderTooltip(font,
                Component.translatable("hbm.pneumatic.air", storage.compair.getFill(), storage.compair.getMaxFill()), x, y);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && isHovering(174, 36, 20, 8, x, y) && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
}
