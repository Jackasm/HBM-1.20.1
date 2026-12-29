package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerNukeFleija;

import com.hbm.tileentity.bomb.TileEntityNukeFleija;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public class GUINukeFleija extends AbstractContainerScreen<ContainerNukeFleija> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/weapon/fleijaSchematic.png");

    private static final int[][] COMPONENT_OVERLAYS = {
        {7, 88, 176, 0, 30, 20},
        {139, 88, 206, 0, 30, 20},
        {57, 77, 176, 62, 18, 14},
        {57, 91, 176, 76, 18, 14},
        {57, 105, 176, 90, 18, 14},
        {85, 77, 176, 20, 18, 15},
        {103, 77, 194, 20, 18, 15},
        {85, 92, 176, 35, 18, 12},
        {103, 92, 194, 35, 18, 12},
        {85, 104, 176, 47, 18, 15},
        {103, 104, 194, 47, 18, 15},
    };

    private final TileEntityNukeFleija nukeFleija;

    public GUINukeFleija(ContainerNukeFleija menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 222;
        this.nukeFleija = menu.getNukeFleija();
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        for (int slot = 0; slot < COMPONENT_OVERLAYS.length; slot++) {
            if (nukeFleija.hasComponent(slot)) {
                int[] overlay = COMPONENT_OVERLAYS[slot];
                graphics.blit(TEXTURE, leftPos + overlay[0], topPos + overlay[1],
                        overlay[2], overlay[3], overlay[4], overlay[5]);
            }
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