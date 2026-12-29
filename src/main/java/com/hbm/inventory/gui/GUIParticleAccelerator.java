package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerParticleAccelerator;
import com.hbm.tileentity.machine.albion.*;
import com.hbm.items.machine.ItemPACoil;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import java.util.Locale;

public class GUIParticleAccelerator extends AbstractContainerScreen<ContainerParticleAccelerator> {
    private final ResourceLocation texture;
    private final int powerX, coolantX;
    private EditBox threshold;

    public GUIParticleAccelerator(ContainerParticleAccelerator menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 204;
        texture = ResLocation.ResLocation("textures/gui/particleaccelerator/gui_"
                + menu.getModule().name().toLowerCase(Locale.ROOT) + ".png");
        powerX = switch (menu.getModule()) { case RFC -> 53; case QUADRUPOLE -> 26; default -> 8; };
        coolantX = switch (menu.getModule()) { case RFC -> 89; case QUADRUPOLE -> 116; default -> 134; };
        inventoryLabelY = 110;
    }

    @Override protected void init() {
        super.init();
        if (menu.getMachine() instanceof TileEntityPADipole dipole) {
            threshold = new EditBox(font, leftPos + 47, topPos + 77, 66, 10,
                    Component.translatable("gui.hbm.pa.threshold"));
            threshold.setBordered(false);
            threshold.setTextColor(0x00ff00);
            threshold.setMaxLength(9);
            threshold.setFilter(s -> s.matches("[0-9]{0,9}"));
            threshold.setValue(Integer.toString(dipole.threshold));
            threshold.setResponder(s -> {
                CompoundTag data = new CompoundTag();
                data.putInt("threshold", s.isEmpty() ? 0 : Integer.parseInt(s));
                PacketDispatcher.sendToServer(new NBTControlPacket(data, dipole.getBlockPos()));
            });
            addRenderableWidget(threshold);
        }
    }

    private void sprite(GuiGraphics g, int x, int y, int u, int v, int w, int h) {
        g.blit(texture, leftPos + x, topPos + y, u, v, w, h);
    }

    @Override protected void renderBg(@NotNull GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        sprite(g, 0, 0, 0, 0, imageWidth, imageHeight);
        TileEntityCooledBase tile = menu.getMachine();
        int fill = (int) Math.max(0, Math.min(52, tile.getPower() * 52L / tile.getMaxPower()));
        if (fill > 0) sprite(g, powerX, 70 - fill, 184, 52 - fill, 16, fill);
        tile.coolantTanks[0].renderTank(g, leftPos + coolantX, topPos + 88, 16, 52);
        tile.coolantTanks[1].renderTank(g, leftPos + coolantX + 18, topPos + 88, 16, 52);

        if (tile instanceof TileEntityPASource source) {
            if (source.isCool()) sprite(g, 44, 16, 176, 8, 8, 8);
            if (source.power >= TileEntityPASource.USAGE) sprite(g, 44, 41, 176, 8, 8, 8);
            sprite(g, 45, 73, 176, 52, 68, 14);
        } else if (tile instanceof TileEntityPADetector detector) {
            if (detector.isCool()) sprite(g, 43, 18, 176, 8, 8, 8);
            if (detector.power >= TileEntityPADetector.USAGE) sprite(g, 43, 43, 176, 8, 8, 8);
        } else if (tile instanceof TileEntityPAQuadrupole || tile instanceof TileEntityPADipole) {
            boolean dipole = tile instanceof TileEntityPADipole;
            int x = dipole ? 83 : 65, y = dipole ? 54 : 64;
            if (tile.power >= 100000L) sprite(g, x, y, 176, 8, 8, 8);
            if (tile.isCool()) sprite(g, x + 10, y, 176, 8, 8, 8);
            ItemPACoil.CoilType coil = ItemPACoil.getType(tile.getInventory().getStackInSlot(1));
            if (coil != null) {
                sprite(g, x, dipole ? 20 : 30, 200 + (coil.ordinal() % 2) * 28,
                        (dipole ? 96 : 0) + (coil.ordinal() / 2) * 28, 28, 28);
                sprite(g, x + 20, y, 176, 8, 8, 8);
            }
        }
    }

    @Override protected void renderLabels(@NotNull GuiGraphics g, int mouseX, int mouseY) {
        TileEntityCooledBase tile = menu.getMachine();
        if (menu.getModule() != com.hbm.blocks.machine.albion.BlockParticleAccelerator.Module.RFC)
            g.drawString(font, title, Math.max(4, (imageWidth - font.width(title)) / 2 - 9), 5, 0xffffff, false);
        g.drawString(font, playerInventoryTitle, 8, 110, 0x404040, false);
        String temp = (int) Math.ceil(tile.temperature) + "K";
        g.drawString(font, temp, coolantX + 32 - font.width(temp), 12, tile.isCool() ? 0x55ffff : 0xff5555, false);
        g.drawString(font, "/123K", coolantX + 2, 22, 0x00aaaa, false);
        if (tile instanceof TileEntityPASource source) {
            String state = Component.translatable("gui.hbm.pa.state." + source.state.name().toLowerCase(Locale.ROOT)).getString();
            float scale = Math.min(1F, 66F / Math.max(1, font.width(state)));
            g.pose().pushPose();
            g.pose().translate(79, 76, 0);
            g.pose().scale(scale, scale, 1F);
            g.drawString(font, state, -font.width(state) / 2, 0, source.state.color, false);
            g.pose().popPose();
        } else if (tile instanceof TileEntityPADipole dipole) {
            int[] dirs = {dipole.dirLower, dipole.dirUpper, dipole.dirRedstone};
            float yaw = minecraft != null && minecraft.player != null ? minecraft.player.getYRot() : 0F;
            for (int i = 0; i < 3; i++) {
                drawDirection(g, 68, 35 + 14 * i, 180F, 0xff8080ff);
                drawDirection(g, 68, 35 + 14 * i, yaw - dirs[i] * 90F, 0xffff0000);
            }
        }
    }

    private static void drawDirection(GuiGraphics g, int x, int y, float degrees, int color) {
        double radians = Math.toRadians(degrees);
        for (int i = 0; i <= 6; i++) {
            int px = x + (int) Math.round(-Math.sin(radians) * i);
            int py = y + (int) Math.round(Math.cos(radians) * i);
            g.fill(px, py, px + 1, py + 1, color);
        }
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && minecraft != null && minecraft.gameMode != null) {
            int id = -1;
            if (menu.getMachine() instanceof TileEntityPASource && isHovering(105, 28, 10, 10, x, y)) id = 0;
            if (menu.getMachine() instanceof TileEntityPADipole) {
                for (int i = 0; i < 3; i++) if (isHovering(62, 29 + i * 14, 12, 12, x, y)) id = i + 1;
            }
            if (id >= 0) {
                minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                        net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1F));
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }

    @Override public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (threshold != null && threshold.isFocused() && key != 256
                && threshold.keyPressed(key, scanCode, modifiers)) return true;
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override public void render(@NotNull GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        TileEntityCooledBase tile = menu.getMachine();
        if (isHovering(powerX, 18, 16, 52, mouseX, mouseY))
            g.renderTooltip(font, Component.literal(tile.power + " / " + tile.getMaxPower() + " HE"), mouseX, mouseY);
        for (int i = 0; i < 2; i++) {
            var tank = tile.coolantTanks[i];
            if (isHovering(coolantX + i * 18, 36, 16, 52, mouseX, mouseY))
                g.renderTooltip(font, Component.literal(tank.getTankType().getName() + ": "
                        + tank.getFill() + " / " + tank.getMaxFill() + " mB"), mouseX, mouseY);
        }
        if (tile instanceof TileEntityPASource source) {
            if (isHovering(105, 16, 10, 10, mouseX, mouseY))
                g.renderTooltip(font, Component.translatable("gui.hbm.pa.momentum", source.lastSpeed), mouseX, mouseY);
            if (isHovering(105, 28, 10, 10, mouseX, mouseY))
                g.renderTooltip(font, Component.translatable("gui.hbm.pa.cancel"), mouseX, mouseY);
        } else if (tile instanceof TileEntityPADipole dipole) {
            int[] directions = {dipole.dirLower, dipole.dirUpper, dipole.dirRedstone};
            for (int i = 0; i < directions.length; i++) {
                if (isHovering(62, 29 + i * 14, 12, 12, mouseX, mouseY)) {
                    g.renderTooltip(font, java.util.List.of(
                            Component.translatable("gui.hbm.pa.player_orientation").withStyle(net.minecraft.ChatFormatting.BLUE),
                            Component.translatable("gui.hbm.pa.output_orientation").withStyle(net.minecraft.ChatFormatting.RED),
                            Component.literal(TileEntityPADipole.ditToDirection(directions[i]).name())
                    ), java.util.Optional.empty(), mouseX, mouseY);
                    break;
                }
            }
        }
    }
}
