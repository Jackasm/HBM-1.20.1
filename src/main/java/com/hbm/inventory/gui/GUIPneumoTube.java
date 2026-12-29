package com.hbm.inventory.gui;

import com.hbm.api.pneumatic.PneumaticTransport;
import com.hbm.inventory.container.ContainerPneumoTube;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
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

public class GUIPneumoTube extends AbstractContainerScreen<ContainerPneumoTube> {
    private static final ResourceLocation PIPE = new ResourceLocation("hbm", "textures/gui/storage/gui_pneumatic_pipe.png");
    private static final ResourceLocation ENDPOINT = new ResourceLocation("hbm", "textures/gui/storage/gui_pneumatic_endpoint.png");
    private final TileEntityPneumoTube tube;

    public GUIPneumoTube(ContainerPneumoTube menu, Inventory inv, Component title) {
        super(menu, inv, title);
        tube = menu.getTube();
        imageWidth = 176;
        imageHeight = 185;
        inventoryLabelX = 8;
        inventoryLabelY = 91;
    }

    @Override protected void renderBg(@NotNull GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        ResourceLocation texture = menu.isEndpointOnly() ? ENDPOINT : PIPE;
        g.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        g.blit(texture, leftPos + 139, topPos + (tube.isWhitelist() ? 33 : 47), 176, 0, 3, 6);
        if (!menu.isEndpointOnly()) {
            if (tube.isRedstone()) g.blit(texture, leftPos + 7, topPos + 52, 179, 0, 18, 18);
            g.blit(texture, leftPos + 151, topPos + 16, 197, 18 * tube.getReceiveOrder().ordinal(), 18, 18);
            g.blit(texture, leftPos + 151, topPos + 52, 215, 18 * tube.getSendOrder().ordinal(), 18, 18);
            g.blit(texture, leftPos + 6 + 4 * (Math.max(1, Math.min(5, tube.compair.getPressure())) - 1), topPos + 36, 179, 18, 4, 8);
            double fill = Math.max(0, Math.min(1, (double)tube.compair.getFill() / Math.max(1, tube.compair.getMaxFill())));
            // Малый круговой индикатор воздуха, без изменения глобального состояния рендера.
            for (int i = 0; i < 21; i++) {
                double angle = Math.toRadians(135 + i * 270.0 / 20);
                int x = leftPos + 16 + (int)Math.round(Math.cos(angle) * 5);
                int y = topPos + 25 + (int)Math.round(Math.sin(angle) * 5);
                g.fill(x, y, x + 1, y + 1, i / 20.0 < fill ? 0xFFCA6C43 : 0xFF49362E);
            }
        }
    }

    @Override protected void renderLabels(@NotNull GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, (imageWidth - font.width(title)) / 2, 5, 0x404040, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }

    @Override public void render(@NotNull GuiGraphics g, int x, int y, float partialTick) {
        renderBackground(g);
        super.render(g, x, y, partialTick);
        renderTooltip(g, x, y);
        if (menu.getCarried().isEmpty()) {
            for (int i = 0; i < 15; i++) {
                if (isHovering(35 + i % 5 * 18, 17 + i / 5 * 18, 16, 16, x, y) && tube.pattern.modes[i] != null) {
                    // Предметный тултип остаётся штатным; режим показываем отдельно над ним.
                    g.renderTooltip(font, List.of(Component.translatable("hbm.pneumatic.filter_mode"),
                            Component.literal(ModulePatternMatcher.getLabel(tube.pattern.modes[i]))), Optional.empty(), x, y - 32);
                    return;
                }
            }
        }
        List<Component> info = new ArrayList<>();
        if (isHovering(128, 30, 14, 26, x, y)) info.add(Component.translatable(tube.isWhitelist() ? "hbm.pneumatic.whitelist" : "hbm.pneumatic.blacklist"));
        if (!menu.isEndpointOnly()) {
            if (isHovering(7, 16, 18, 18, x, y))
                info.add(Component.translatable("hbm.pneumatic.air", tube.compair.getFill(), tube.compair.getMaxFill()));
            if (isHovering(6, 36, 20, 8, x, y)) {
                info.add(Component.translatable("hbm.pneumatic.pressure", tube.compair.getPressure()));
                info.add(Component.translatable("hbm.pneumatic.range", PneumaticTransport.range(tube.compair.getPressure())));
            }
            if (isHovering(7, 52, 18, 18, x, y)) info.add(Component.translatable(tube.isRedstone() ? "hbm.pneumatic.redstone_on" : "hbm.pneumatic.redstone_off"));
            if (isHovering(151, 16, 18, 18, x, y)) info.add(Component.translatable("hbm.pneumatic.receive", Component.translatable("hbm.pneumatic.order." + tube.getReceiveOrder().name().toLowerCase(Locale.ROOT))));
            if (isHovering(151, 52, 18, 18, x, y)) info.add(Component.translatable("hbm.pneumatic.send", Component.translatable("hbm.pneumatic.order." + tube.getSendOrder().name().toLowerCase(Locale.ROOT))));
        }
        if (!info.isEmpty()) g.renderTooltip(font, info, Optional.empty(), x, y);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && minecraft != null && minecraft.gameMode != null) {
            int id = -1;
            if (isHovering(128, 30, 14, 26, x, y)) id = 0;
            else if (!menu.isEndpointOnly()) {
                if (isHovering(7, 52, 18, 18, x, y)) id = 1;
                else if (isHovering(6, 36, 20, 8, x, y)) id = 2;
                else if (isHovering(151, 16, 18, 18, x, y)) id = 3;
                else if (isHovering(151, 52, 18, 18, x, y)) id = 4;
            }
            if (id >= 0) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }
}
