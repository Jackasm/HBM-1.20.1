package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerNukeSolinium;

import com.hbm.tileentity.bomb.TileEntityNukeSolinium;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public class GUINukeSolinium extends AbstractContainerScreen<ContainerNukeSolinium> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/weapon/soliniumSchematic.png");

    private static final int[][] COMPONENT_OVERLAYS = {
        {24, 84, 0, 222, 22, 14},
        {46, 84, 22, 222, 18, 14},
        {76, 84, 52, 222, 18, 14},
        {94, 84, 70, 222, 22, 14},
        {64, 84, 40, 222, 12, 28},
        {24, 98, 0, 236, 22, 14},
        {46, 98, 22, 236, 18, 14},
        {76, 98, 52, 236, 18, 14},
        {94, 98, 70, 236, 22, 14},
    };

    private final TileEntityNukeSolinium nukeSolinium;

    public GUINukeSolinium(ContainerNukeSolinium menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 222;
        this.nukeSolinium = menu.getNukeSolinium();
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        for (int slot = 0; slot < COMPONENT_OVERLAYS.length; slot++) {
            if (nukeSolinium.hasComponent(slot)) {
                int[] overlay = COMPONENT_OVERLAYS[slot];
                graphics.blit(TEXTURE, leftPos + overlay[0], topPos + overlay[1],
                        overlay[2], overlay[3], overlay[4], overlay[5]);
            }
        }
        if (nukeSolinium.isReady()) {
            graphics.blit(TEXTURE, leftPos + 134, topPos + 90, 176, 0, 16, 16);
        }
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        String name = this.title.getString();
        graphics.drawString(this.font, name,
                this.imageWidth / 2 - this.font.width(name) / 2, 6, 4210752, false);
        graphics.drawString(this.font, Component.translatable("container.inventory"),
                8, this.imageHeight - 96 + 2, 4210752, false);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}