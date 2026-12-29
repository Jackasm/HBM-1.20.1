package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerElectrolyserMetal;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityElectrolyser;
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

import java.util.List;
import java.util.Locale;

import static com.hbm.util.ResLocation.ResLocation;

/** Металлический режим электролизёра: энергия, два расплава, кислота и переключатель. */
public class GUIElectrolyserMetal extends AbstractContainerScreen<ContainerElectrolyserMetal> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/processing/gui_electrolyser_metal.png");

    private final TileEntityElectrolyser electrolyser;

    public GUIElectrolyserMetal(ContainerElectrolyserMetal menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.electrolyser = menu.electrolyser;
        this.imageWidth = 210;
        this.imageHeight = 204;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        renderTooltip(graphics, mouseX, mouseY);

        if (isHovering(186, 18, 16, 89, mouseX, mouseY)) {
            graphics.renderComponentTooltip(font, List.of(Component.literal(String.format(Locale.ROOT,
                    "%,d / %,d HE", electrolyser.getPower(), electrolyser.getMaxPower()))), mouseX, mouseY);
        }
        if (isHovering(58, 26, 34, 34, mouseX, mouseY) || isHovering(96, 26, 34, 34, mouseX, mouseY)) {
            graphics.renderComponentTooltip(font, meltTooltip(), mouseX, mouseY);
        }
        if (isHovering(10, 50, 16, 60, mouseX, mouseY)) {
            FluidTankHBM tank = electrolyser.getTank(3);
            graphics.renderComponentTooltip(font, List.of(
                    Component.literal(tank.getTankType().getName()).withStyle(ChatFormatting.AQUA),
                    Component.literal(tank.getFill() + " / " + tank.getMaxFill() + " mB")), mouseX, mouseY);
        }
    }

    private List<Component> meltTooltip() {
        List<Component> lines = new java.util.ArrayList<>();
        if (electrolyser.leftStack == null && electrolyser.rightStack == null) {
            lines.add(Component.translatable("gui.electrolyser.empty").withStyle(ChatFormatting.RED));
            return lines;
        }
        if (electrolyser.leftStack != null) {
            lines.add(Component.literal(electrolyser.leftStack.material.names[0] + ": "
                    + electrolyser.leftStack.amount).withStyle(ChatFormatting.YELLOW));
        }
        if (electrolyser.rightStack != null) {
            lines.add(Component.literal(electrolyser.rightStack.material.names[0] + ": "
                    + electrolyser.rightStack.amount).withStyle(ChatFormatting.YELLOW));
        }
        return lines;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int power = (int) (electrolyser.getPower() * 89 / electrolyser.getMaxPower());
        if (power > 0) {
            graphics.blit(TEXTURE, leftPos + 186, topPos + 107 - power, 210, 89 - power, 16, power);
        }
        int progress = electrolyser.getDurationMetal() == 0 ? 0
                : Math.min(131, electrolyser.progressOre * 131 / electrolyser.getDurationMetal());
        if (progress > 0) {
            graphics.blit(TEXTURE, leftPos + 58, topPos + 60 - progress, 210, 131 - progress, 34, progress);
            graphics.blit(TEXTURE, leftPos + 96, topPos + 60 - progress, 210, 131 - progress, 34, progress);
        }

        FluidTankHBM acid = electrolyser.getTank(3);
        if (acid.getFill() > 0) {
            int height = acid.getFill() * 60 / acid.getMaxFill();
            RenderSystem.setShaderColor(0.4F, 0.8F, 0.3F, 0.7F);
            graphics.fill(leftPos + 10, topPos + 110 - height, leftPos + 26, topPos + 110, 0xFFFFFFFF);
        }
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isHovering(190, 4, 9, 12, mouseX, mouseY)) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F));
            CompoundTag data = new CompoundTag();
            data.putInt("gui", 1);
            PacketDispatcher.sendToServer(new NBTControlPacket(data, electrolyser.getBlockPos()));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth - font.width(title)) / 2 - 16, 7, 0xFFFFFF, false);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
    }
}
