package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineArcFurnaceLarge;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.hbm.util.ResLocation.ResLocation;

/** GUI большой дуговой печи: энергия, прогресс, ванна расплава и режим работы. */
public class GUIMachineArcFurnaceLarge extends AbstractContainerScreen<ContainerMachineArcFurnaceLarge> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/processing/gui_arc_furnace.png");

    private final TileEntityMachineArcFurnaceLarge furnace;

    public GUIMachineArcFurnaceLarge(ContainerMachineArcFurnaceLarge menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.furnace = menu.furnace;
        this.imageWidth = 176;
        this.imageHeight = 256;
        this.inventoryLabelY = this.imageHeight - 96 + 2;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        renderTooltip(graphics, mouseX, mouseY);

        if (isHovering(8, 36, 7, 70, mouseX, mouseY)) {
            graphics.renderComponentTooltip(font, List.of(
                    Component.literal(String.format(Locale.ROOT, "%,d / %,d HE", furnace.getPower(), furnace.getMaxPower()))),
                    mouseX, mouseY);
        }
        if (isHovering(152, 36, 16, 70, mouseX, mouseY)) {
            graphics.renderComponentTooltip(font, liquidTooltip(), mouseX, mouseY);
        }
    }

    private List<Component> liquidTooltip() {
        List<Component> lines = new ArrayList<>();
        if (furnace.liquids.isEmpty()) {
            lines.add(Component.translatable("gui.arcFurnace.empty").withStyle(ChatFormatting.RED));
            return lines;
        }
        for (MaterialStack stack : furnace.liquids) {
            lines.add(Component.literal(stack.material.names != null && stack.material.names.length > 0
                            ? stack.material.names[0] : "material " + stack.material.id)
                    .withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal(": " + stack.amount)));
        }
        return lines;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        if (furnace.liquidMode) {
            graphics.blit(TEXTURE, leftPos + 151, topPos + 17, 190, 18, 18, 18);
        }
        if (furnace.isProgressing) {
            graphics.blit(TEXTURE, leftPos + 7, topPos + 17, 190, 0, 18, 18);
        }

        int power = (int) (furnace.getPower() * 70 / furnace.getMaxPower());
        if (power > 0) {
            graphics.blit(TEXTURE, leftPos + 8, topPos + 106 - power, 176, 70 - power, 7, power);
        }

        int progress = (int) (furnace.progress * 70);
        if (progress > 0) {
            graphics.blit(TEXTURE, leftPos + 17, topPos + 106 - progress, 183, 70 - progress, 7, progress);
        }

        drawLiquid(graphics);
    }

    private void drawLiquid(GuiGraphics graphics) {
        if (furnace.liquids.isEmpty()) return;

        int lastHeight = 0;
        int lastAmount = 0;
        for (MaterialStack stack : furnace.liquids) {
            int targetHeight = (lastAmount + stack.amount) * 70 / TileEntityMachineArcFurnaceLarge.MAX_LIQUID;
            if (targetHeight == lastHeight) continue;

            Color color = new Color(stack.material.moltenColor);
            RenderSystem.setShaderColor(color.getRed() / 255F, color.getGreen() / 255F, color.getBlue() / 255F, 1F);
            graphics.blit(TEXTURE, leftPos + 152, topPos + 106 - targetHeight, 208, 70 - targetHeight,
                    16, targetHeight - lastHeight);
            lastAmount += stack.amount;
            lastHeight = targetHeight;
        }
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isHovering(151, 17, 18, 18, mouseX, mouseY)) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F));
            CompoundTag data = new CompoundTag();
            data.putBoolean("liquid", true);
            PacketDispatcher.sendToServer(new NBTControlPacket(data, menu.furnace.getBlockPos()));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, 0xFFFFFF, false);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
    }
}
