package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerRadiolysis;
import com.hbm.tileentity.machine.TileEntityMachineRadiolysis;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class GUIRadiolysis extends AbstractContainerScreen<ContainerRadiolysis> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_radiolysis.png");
    private final TileEntityMachineRadiolysis machine;

    public GUIRadiolysis(ContainerRadiolysis menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        machine = menu.getRadiolysis();
        imageWidth = 230;
        imageHeight = 166;
    }

    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        machine.tanks[0].renderTankInfo(graphics, mouseX, mouseY, leftPos + 61, topPos + 17, 8, 52);
        for (int i = 0; i < 2; i++)
            machine.tanks[i + 1].renderTankInfo(graphics, mouseX, mouseY, leftPos + 87, topPos + 17 + i * 36, 12, 16);
        if (isHovering(8, 17, 16, 34, mouseX, mouseY))
            graphics.renderTooltip(font, Component.literal(machine.getPower() + " / " + machine.getMaxPower() + " HE"), mouseX, mouseY);
        if (isHovering(-16, 16, 16, 16, mouseX, mouseY))
            graphics.renderTooltip(font, Component.translatable("desc.gui.radiolysis.desc"), mouseX, mouseY);
        if (isHovering(-16, 34, 16, 16, mouseX, mouseY))
            graphics.renderTooltip(font, Component.translatable("desc.gui.rtg.heat", machine.heat), mouseX, mouseY);
        if (isHovering(-16, 52, 16, 16, mouseX, mouseY)) {
            java.util.List<Component> lines = new java.util.ArrayList<>();
            lines.add(Component.translatable("desc.gui.rtg.pellets"));
            for (var pellet : com.hbm.items.machine.ItemRTGPellet.pelletList)
                lines.add(Component.translatable("desc.gui.rtg.pelletPower",
                        Component.translatable(pellet.getDescriptionId()), pellet.getHeat() * 10));
            graphics.renderTooltip(font, lines, java.util.Optional.empty(), mouseX, mouseY);
        }
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 88 - font.width(title) / 2, 6, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, 8, 72, 0x404040, false);
    }

    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        ResourceLocation utility = ResLocation.ResLocation("textures/gui/gui_utility.png");
        graphics.blit(utility, leftPos - 16, topPos + 16, 8, 32, 16, 16);
        graphics.blit(utility, leftPos - 16, topPos + 34, 8, 0, 16, 16);
        graphics.blit(utility, leftPos - 16, topPos + 52, 24, 0, 16, 16);
        int energy = (int) Math.max(0, Math.min(34, machine.getPower() * 34 / machine.getMaxPower()));
        if (energy > 0) graphics.blit(TEXTURE, leftPos + 8, topPos + 51 - energy, 240, 34 - energy, 16, energy);
        machine.tanks[0].renderTank(graphics, leftPos + 61, topPos + 69, 8, 52);
        for (int i = 0; i < 2; i++)
            machine.tanks[i + 1].renderTank(graphics, leftPos + 87, topPos + 33 + i * 36, 12, 16);
    }
}
