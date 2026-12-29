package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPneumoDevice;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageExporter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Locale;

public class GUIPneumoDevice extends AbstractContainerScreen<ContainerPneumoDevice> {
    private static final ResourceLocation IMPORTER = new ResourceLocation("hbm", "textures/gui/storage/gui_pneumatic_importer.png");
    private static final ResourceLocation EXPORTER = new ResourceLocation("hbm", "textures/gui/storage/gui_pneumatic_exporter.png");
    private final TileEntityPneumoStorageExporter exporter;

    public GUIPneumoDevice(ContainerPneumoDevice menu, Inventory inv, Component title) {
        super(menu, inv, title);
        exporter = menu.getExporter();
        imageWidth = 176;
        imageHeight = 185;
        inventoryLabelY = 91;
    }

    @Override protected void renderBg(@NotNull GuiGraphics g, float partialTick, int x, int y) {
        var texture = exporter == null ? IMPORTER : EXPORTER;
        g.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (exporter == null) return;
        if (exporter.isRadioMode()) {
            g.blit(texture, leftPos + 142, topPos + 52, 176, 18, 18, 18);
            g.blit(texture, leftPos + 14, topPos + 14, 77, 14, 58, 58);
        }
        if (!exporter.isContinuous()) g.blit(texture, leftPos + 142, topPos + 16, 176, 0, 18, 18);
        if (exporter.getRequestMode().ordinal() > 0) g.blit(texture, leftPos + 142, topPos + 34, 194,
                18 * (exporter.getRequestMode().ordinal() - 1), 18, 18);
    }

    @Override protected void renderLabels(@NotNull GuiGraphics g, int x, int y) {
        g.drawString(font, title, (imageWidth - font.width(title)) / 2, 5, 0x404040, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
    }

    @Override public void render(@NotNull GuiGraphics g, int x, int y, float partialTick) {
        renderBackground(g);
        super.render(g, x, y, partialTick);
        renderTooltip(g, x, y);
        if (exporter == null) return;
        List<Component> info = new ArrayList<>();
        if (isHovering(142, 16, 18, 18, x, y)) info.add(Component.translatable(exporter.isContinuous() ? "hbm.pneumatic.continuous" : "hbm.pneumatic.by_request"));
        if (isHovering(142, 34, 18, 18, x, y)) info.add(Component.translatable("hbm.pneumatic.request." + exporter.getRequestMode().name().toLowerCase(Locale.ROOT)));
        if (isHovering(142, 52, 18, 18, x, y)) {
            info.add(Component.translatable(exporter.isRadioMode() ? "hbm.pneumatic.radio" : "hbm.pneumatic.manual"));
            if (exporter.isRadioMode()) for (int i = 0; i < 9; i++) {
                var filter = exporter.getRadioFilter(i);
                if (!filter.isEmpty()) info.add(Component.literal((i + 1) + ": ").append(filter.getHoverName()).append(" ×" + filter.getCount()));
            }
        }
        if (!info.isEmpty()) g.renderTooltip(font, info, Optional.empty(), x, y);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (exporter != null && button == 0 && minecraft != null && minecraft.gameMode != null) {
            for (int i = 0; i < 3; i++) if (isHovering(142, 16 + 18 * i, 18, 18, x, y)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i);
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }
}
