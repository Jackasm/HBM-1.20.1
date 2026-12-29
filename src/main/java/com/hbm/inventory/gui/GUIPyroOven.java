package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPyroOven;
import com.hbm.tileentity.machine.oil.TileEntityMachinePyroOven;
import com.hbm.util.RefStrings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

/** Original 176x204 Pyro Oven panel, progress, energy and dual tank indicators. */
@OnlyIn(Dist.CLIENT)
public class GUIPyroOven extends AbstractContainerScreen<ContainerPyroOven> {
    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/processing/gui_pyrooven.png");
    private final TileEntityMachinePyroOven pyro;

    public GUIPyroOven(ContainerPyroOven menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        pyro = menu.pyro;
        imageWidth = 176;
        imageHeight = 204;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        renderTooltip(graphics, mouseX, mouseY);
        if (inside(mouseX, mouseY, 152, 18, 16, 52))
            graphics.renderTooltip(font, Component.literal(pyro.power + " / " +
                    TileEntityMachinePyroOven.MAX_POWER + " HE"), mouseX, mouseY);
        pyro.tanks[0].renderTankInfo(graphics, mouseX, mouseY, leftPos + 8, topPos + 18, 16, 52);
        pyro.tanks[1].renderTankInfo(graphics, mouseX, mouseY, leftPos + 116, topPos + 18, 16, 52);
    }

    private boolean inside(int x, int y, int px, int py, int w, int h) {
        return x >= leftPos + px && x < leftPos + px + w
                && y >= topPos + py && y < topPos + py + h;
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, imageWidth / 2 - font.width(title) / 2 - 18, 6, 4210752, false);
        graphics.drawString(font, Component.translatable("container.inventory"), 8, imageHeight - 96 + 2,
                4210752, false);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int energy = (int) Math.min(52, pyro.power * 52L / TileEntityMachinePyroOven.MAX_POWER);
        if (energy > 0)
            graphics.blit(TEXTURE, leftPos + 152, topPos + 70 - energy,
                    176, 64 - energy, 16, energy);
        int progress = Math.max(0, Math.min(27, (int) (pyro.progress * 27)));
        if (progress > 0)
            graphics.blit(TEXTURE, leftPos + 57, topPos + 47, 176, 0, progress, 12);
        pyro.tanks[0].renderTank(graphics, leftPos + 8, topPos + 70, 16, 52);
        pyro.tanks[1].renderTank(graphics, leftPos + 116, topPos + 70, 16, 52);
    }
}
