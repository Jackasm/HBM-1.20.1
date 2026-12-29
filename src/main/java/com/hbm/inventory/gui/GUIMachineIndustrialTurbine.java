package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineIndustrialTurbine;
import com.hbm.tileentity.machine.TileEntityMachineIndustrialTurbine;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/** GUI индустриальной турбины. Координаты полос черновые. */
public class GUIMachineIndustrialTurbine extends AbstractContainerScreen<ContainerMachineIndustrialTurbine> {

    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/gui_turbine.png");

    public GUIMachineIndustrialTurbine(ContainerMachineIndustrialTurbine menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (!(level.getBlockEntity(menu.getPos()) instanceof TileEntityMachineIndustrialTurbine te)) return;
        // Не рисуем поверх оригинального фона произвольные серые столбцы.
        // Индикаторы должны использовать UV-области исходного GUI-атласа.
    }

}
