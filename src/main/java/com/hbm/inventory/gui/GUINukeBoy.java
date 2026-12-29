package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerNukeBoy;

import com.hbm.tileentity.bomb.TileEntityNukeBoy;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public class GUINukeBoy extends AbstractContainerScreen<ContainerNukeBoy> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/weapon/lilBoySchematic.png");

    private static final int[][] COMPONENT_OVERLAYS = {
        {27, 87, 176, 16, 21, 22},
        {27, 89, 176, 38, 21, 18},
        {74, 94, 176, 57, 19, 8},
        {92, 95, 176, 66, 12, 6},
        {107, 91, 176, 75, 16, 14},
    };

    private final TileEntityNukeBoy nukeBoy;

    public GUINukeBoy(ContainerNukeBoy menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 222;
        this.nukeBoy = menu.getNukeBoy();
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        for (int slot = 0; slot < COMPONENT_OVERLAYS.length; slot++) {
            if (nukeBoy.hasComponent(slot)) {
                int[] overlay = COMPONENT_OVERLAYS[slot];
                graphics.blit(TEXTURE, leftPos + overlay[0], topPos + overlay[1],
                        overlay[2], overlay[3], overlay[4], overlay[5]);
            }
        }
        if (nukeBoy.isReady()) {
            graphics.blit(TEXTURE, leftPos + 142, topPos + 90, 176, 0, 16, 16);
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