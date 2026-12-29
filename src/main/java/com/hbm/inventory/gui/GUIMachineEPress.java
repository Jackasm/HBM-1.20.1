package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineEPress;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public class GUIMachineEPress extends AbstractContainerScreen<ContainerMachineEPress> {

    private static final ResourceLocation texture = ResLocation(RefStrings.MODID, "textures/gui/machine/gui_epress.png");

    public GUIMachineEPress(ContainerMachineEPress container, Inventory inv, Component name) {
        super(container, inv, name);
        this.imageWidth = 176;
        this.imageHeight = 186;
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        int powerPercent = menu.getMachinePowerPercent();

        if(isHovering(152, 18, 16, 34, mouseX, mouseY)) {
            guiGraphics.renderTooltip(this.font, Component.translatable("hbm.text.epress_power", powerPercent), mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, 89 - this.font.width(this.title.getString()) / 2, 6, 0x404040, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(texture, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);

        int powerPercent = menu.getMachinePowerPercent();
        int pressValue = menu.getMachinePress();

        if(powerPercent > 0) {
            int energyProgress = Math.min(34, powerPercent * 34 / 100);
            guiGraphics.blit(texture, this.leftPos + 152, this.topPos + 52 - energyProgress, 176, 34 - energyProgress, 16, energyProgress);
        }

        int pressHeight = pressValue * 16 / 200;
        guiGraphics.blit(texture, this.leftPos + 18, this.topPos + 33, 192, 0, 18, pressHeight);


    }

}
