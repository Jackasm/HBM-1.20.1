package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerNukeMike;

import com.hbm.tileentity.bomb.TileEntityNukeMike;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public class GUINukeMike extends AbstractContainerScreen<ContainerNukeMike> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/weapon/ivyMikeSchematic.png");

    private static final int[][] COMPONENT_OVERLAYS = {
        {24, 20, 209, 1, 23, 23},
        {24, 43, 209, 24, 23, 23},
        {47, 20, 232, 1, 23, 23},
        {47, 43, 232, 24, 23, 23},
        {75, 25, 176, 49, 80, 36},
        {79, 30, 180, 88, 58, 26},
        {140, 30, 240, 88, 12, 26},
    };

    private final TileEntityNukeMike nukeMike;

    public GUINukeMike(ContainerNukeMike menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 217;
        this.nukeMike = menu.getNukeMike();
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        for (int slot = 0; slot < COMPONENT_OVERLAYS.length; slot++) {
            int component = slot < 4 ? slot : slot + 1;
            if (nukeMike.hasComponent(component)) {
                int[] overlay = COMPONENT_OVERLAYS[slot];
                graphics.blit(TEXTURE, leftPos + overlay[0], topPos + overlay[1],
                        overlay[2], overlay[3], overlay[4], overlay[5]);
            }
        }
        if (nukeMike.isReady()) {
            graphics.blit(TEXTURE, leftPos + 5, topPos + 35, 177, nukeMike.isFilled() ? 19 : 1, 16, 16);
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