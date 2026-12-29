package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineLargeTurbine;
import com.hbm.tileentity.machine.TileEntityMachineLargeTurbine;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/** GUI большой паровой турбины. Фон из 1.7.10 (gui_turbine_large.png). */
public class GUIMachineLargeTurbine extends AbstractContainerScreen<ContainerMachineLargeTurbine> {

    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/gui_turbine_large.png");

    public GUIMachineLargeTurbine(ContainerMachineLargeTurbine menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 168;
    }


    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getBlockEntity(menu.getPos()) instanceof TileEntityMachineLargeTurbine te)) return;
        te.tanks[0].renderTankInfo(graphics, mouseX, mouseY, leftPos + 62, topPos + 17, 16, 52);
        te.tanks[1].renderTankInfo(graphics, mouseX, mouseY, leftPos + 134, topPos + 17, 16, 52);
        if (mouseX >= leftPos + 123 && mouseX < leftPos + 130
                && mouseY >= topPos + 35 && mouseY < topPos + 69)
            graphics.renderTooltip(font, Component.literal(te.powerBuffer + " / " + te.getMaxPower() + " HE"), mouseX, mouseY);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (!(level.getBlockEntity(menu.getPos()) instanceof TileEntityMachineLargeTurbine te)) return;
        // Original steam-grade icon, 14x14 in the GUI atlas.
        var input = te.tanks[0].getTankType();
        int steamV = input == com.hbm.inventory.fluid.Fluids.STEAM.get() ? 0
                : input == com.hbm.inventory.fluid.Fluids.HOTSTEAM.get() ? 14
                : input == com.hbm.inventory.fluid.Fluids.SUPERHOTSTEAM.get() ? 28
                : input == com.hbm.inventory.fluid.Fluids.ULTRAHOTSTEAM.get() ? 42 : -1;
        if (steamV >= 0)
            graphics.blit(TEXTURE, leftPos + 99, topPos + 18, 183, steamV, 14, 14);
        // Оригинальный HBM 1.7.10: входной и выходной баки.
        te.tanks[0].renderTank(graphics, leftPos + 62, topPos + 69, 16, 52);
        te.tanks[1].renderTank(graphics, leftPos + 134, topPos + 69, 16, 52);
        // Оригинальный HBM: энергетическая шкала 7x34 в (123,35),
        // текстура шкалы расположена в (176,0) атласа GUI.
        int max = Math.max(0, 34);
        int filled = te.getMaxPower() <= 0 ? 0 : (int) Math.min(max,
                Math.max(0, te.powerBuffer) * (double) max / te.getMaxPower());
        if (filled > 0) graphics.blit(TEXTURE, leftPos + 123, topPos + 69 - filled,
                176, 34 - filled, 7, filled);
    }

}
