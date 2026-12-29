package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerElectrolyserFluid;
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

/** Жидкостный режим электролизёра: энергия, прогресс, четыре бака и переключатель. */
public class GUIElectrolyserFluid extends AbstractContainerScreen<ContainerElectrolyserFluid> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/processing/gui_electrolyser_fluid.png");

    private final TileEntityElectrolyser electrolyser;

    public GUIElectrolyserFluid(ContainerElectrolyserFluid menu, Inventory inventory, Component title) {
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
        for (int i = 0; i < 4; i++) {
            if (isHovering(6 + i * 24, 18, 16, 54, mouseX, mouseY)) {
                FluidTankHBM tank = electrolyser.getTank(i);
                graphics.renderComponentTooltip(font, List.of(
                        Component.literal(tank.getTankType().getName()).withStyle(ChatFormatting.AQUA),
                        Component.literal(tank.getFill() + " / " + tank.getMaxFill() + " mB")), mouseX, mouseY);
            }
        }
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int power = (int) (electrolyser.getPower() * 89 / electrolyser.getMaxPower());
        if (power > 0) {
            graphics.blit(TEXTURE, leftPos + 186, topPos + 107 - power, 210, 89 - power, 16, power);
        }
        int progress = electrolyser.getDurationFluid() == 0 ? 0
                : Math.min(89, electrolyser.progressFluid * 89 / electrolyser.getDurationFluid());
        if (progress > 0) {
            graphics.blit(TEXTURE, leftPos + 186, topPos + 107 - progress, 226, 0, 12, progress);
        }

        for (int i = 0; i < 4; i++) {
            FluidTankHBM tank = electrolyser.getTank(i);
            if (tank.getFill() <= 0) continue;
            int height = tank.getFill() * 54 / tank.getMaxFill();
            int color = tank.getTankType().getColor();
            RenderSystem.setShaderColor(((color >> 16) & 0xFF) / 255F, ((color >> 8) & 0xFF) / 255F,
                    (color & 0xFF) / 255F, 0.75F);
            graphics.fill(leftPos + 6 + i * 24, topPos + 72 - height, leftPos + 22 + i * 24, topPos + 72, 0xFFFFFFFF);
        }
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isHovering(190, 4, 9, 12, mouseX, mouseY)) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F));
            CompoundTag data = new CompoundTag();
            data.putInt("gui", 2);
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
