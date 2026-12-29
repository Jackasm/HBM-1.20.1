package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerNukeTsar;

import com.hbm.tileentity.bomb.TileEntityNukeTsar;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public class GUINukeTsar extends AbstractContainerScreen<ContainerNukeTsar> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/weapon/tsarBombaSchematic.png");

    private static final ResourceLocation SHARED_OVERLAYS =
            ResLocation(RefStrings.MODID, "textures/gui/weapon/ivyMikeSchematic.png");

    private static final int[][] COMPONENT_OVERLAYS = {
        {40, 36, 209, 1},
        {40, 59, 209, 24},
        {63, 36, 232, 1},
        {63, 59, 232, 24},
    };

    private final TileEntityNukeTsar nukeTsar;

    public GUINukeTsar(ContainerNukeTsar menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 256;
        this.imageHeight = 233;
        this.nukeTsar = menu.getNukeTsar();
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        for (int slot = 0; slot < COMPONENT_OVERLAYS.length; slot++) {
            if (nukeTsar.hasComponent(slot)) {
                int[] overlay = COMPONENT_OVERLAYS[slot];
                graphics.blit(SHARED_OVERLAYS, leftPos + overlay[0], topPos + overlay[1],
                        overlay[2], overlay[3], 23, 23);
            }
        }
        if (nukeTsar.hasComponent(5)) {
            graphics.blit(SHARED_OVERLAYS, leftPos + 91, topPos + 41, 176, 220, 80, 36);
        }
        if (nukeTsar.isReady()) {
            graphics.blit(SHARED_OVERLAYS, leftPos + 18, topPos + 50, 176, nukeTsar.isFilled() ? 18 : 0, 16, 16);
        }
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        String name = this.title.getString();
        graphics.drawString(this.font, name,
                this.imageWidth / 2 - this.font.width(name) / 2, 6, 4210752, false);
        graphics.drawString(this.font, Component.translatable("container.inventory"),
                48, this.imageHeight - 96 + 2, 4210752, false);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}