package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineCyclotron;
import com.hbm.tileentity.machine.TileEntityMachineCyclotron;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import static com.hbm.util.ResLocation.ResLocation;

/** Оригинальная сетка GUI Cyclotron 190x215. */
public class GUIMachineCyclotron extends AbstractContainerScreen<ContainerMachineCyclotron> {
    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/machine/gui_cyclotron.png");

    public GUIMachineCyclotron(ContainerMachineCyclotron menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 190;
        imageHeight = 215;
    }

    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        TileEntityMachineCyclotron machine = menu.getMachine();
        int powerHeight = (int) Math.min(63, machine.getPower() * 63L / machine.getMaxPower());
        if (powerHeight > 0)
            graphics.blit(TEXTURE, leftPos + 168, topPos + 80 - powerHeight,
                    190, 62 - powerHeight, 16, powerHeight);
        int progressWidth = Math.min(34, machine.progress * 34 / TileEntityMachineCyclotron.DURATION);
        if (progressWidth > 0) {
            // Оригинал: UV (206, 0), полоса 34 px шириной и 34 px высотой.
            graphics.blit(TEXTURE, leftPos + 48, topPos + 27, 206, 0, progressWidth, 34);
            graphics.blit(TEXTURE, leftPos + 172, topPos + 4, 190, 63, 9, 12);
        }
        // Полосы резервуаров, как в оригинальном GUI: текстуры и оттенки жидкостей.
        renderTank(graphics, machine, 0, 11, 81, 34, 7);
        renderTank(graphics, machine, 1, 11, 90, 34, 7);
        renderTank(graphics, machine, 2, 107, 81, 34, 16);
    }

    private void renderTank(GuiGraphics graphics, TileEntityMachineCyclotron machine,
                            int tank, int x, int y, int width, int height) {
        // Оригинал рисует горизонтальную полосу текстурой жидкости, а не сплошным цветом.
        machine.tanks[tank].renderTank(graphics, leftPos + x, topPos + y + height,
                width, height, 1);
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 79 - font.width(title) / 2, 6, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, 15, 120, 0x404040, false);
    }

    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        TileEntityMachineCyclotron machine = menu.getMachine();
        if (isHovering(168, 18, 16, 63, mouseX, mouseY))
            graphics.renderTooltip(font, Component.literal(machine.getPower() + " / " + machine.getMaxPower() + " HE"), mouseX, mouseY);
        for (int i = 0; i < 3; i++) {
            int x = i == 2 ? 107 : 11;
            int y = i == 0 ? 81 : i == 1 ? 90 : 81;
            int height = i == 2 ? 16 : 7;
            if (isHovering(x, y, 34, height, mouseX, mouseY))
                graphics.renderTooltip(font, Component.literal(
                        machine.tanks[i].getTankType().getName() + ": " +
                        machine.tanks[i].getFill() + " / " + machine.tanks[i].getMaxFill() + " mB"), mouseX, mouseY);
        }
    }
}
