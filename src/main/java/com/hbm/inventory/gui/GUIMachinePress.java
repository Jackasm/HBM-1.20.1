package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachinePress;
import com.hbm.util.RefStrings;
import com.hbm.render.util.Needle;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public class GUIMachinePress extends AbstractContainerScreen<ContainerMachinePress> {

    private static final ResourceLocation texture = ResLocation(RefStrings.MODID, "textures/gui/machine/gui_press.png");

    public GUIMachinePress(ContainerMachinePress container, Inventory inv, Component name) {
        super(container, inv, name);
        this.imageWidth = 204;
        this.imageHeight = 166;
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        int burnTime = menu.getMachineBurnTime();
        int speed = menu.getMachineSpeed();

        if(isHovering(25, 16, 18, 18, mouseX, mouseY)) {
            int speedPercent = (int)(speed * 100 / 400.0f);
            guiGraphics.renderTooltip(this.font, Component.translatable("hbm.text.speed", speedPercent), mouseX, mouseY);
        }

        if(isHovering(25, 34, 18, 18, mouseX, mouseY)) {
            int operationsLeft = burnTime / 200;
            guiGraphics.renderTooltip(this.font, Component.literal(operationsLeft + " operations left"), mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, 176 / 2 - this.font.width(this.title.getString()) / 2, 6, 0x404040, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(texture, this.leftPos, this.topPos, 0, 0, 176, this.imageHeight);
        guiGraphics.blit(texture, leftPos + 176, topPos + 30, 176, 30, 28, 27);
        if (menu.hasStorageUpgrade()) {
            guiGraphics.blit(texture, leftPos + 173, topPos + 52, 204, 30, 31, 82);
        }

        int burnTime = menu.getMachineBurnTime();
        int speed = menu.getMachineSpeed();
        int pressValue = menu.getMachinePress();

        if(burnTime > 0) {
            int burnProgress = getBurnLeftScaled(burnTime);
            guiGraphics.blit(texture, this.leftPos + 27, this.topPos + 36 + 14 - burnProgress, 204, 14 - burnProgress, 14, burnProgress);
        }

        int pressHeight = pressValue * 16 / 200;
        guiGraphics.blit(texture, this.leftPos + 79, this.topPos + 35, 204, 14, 18, pressHeight);

        // Индикатор скорости со стрелкой
        float speedProgress = speed / 400.0f;
        Needle.draw(guiGraphics, this.leftPos + 34, this.topPos + 25, speedProgress, 5, 2, 1, 0x7F0000, 0x000000);
    }

    private int getBurnLeftScaled(int burnTime) {
        int totalBurnTime = 1600;
        if(burnTime <= 0) return 0;
        return Math.min(14, Math.max(1, burnTime * 14 / totalBurnTime));
    }

}
