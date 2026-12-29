package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineRTG;
import com.hbm.items.machine.ItemRTGPellet;
import com.hbm.tileentity.machine.TileEntityMachineRTG;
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

@OnlyIn(Dist.CLIENT)
public class GUIMachineRTG extends AbstractContainerScreen<ContainerMachineRTG> implements IGuiInfoContainer {

    private static final ResourceLocation TEXTURE = ResLocation(RefStrings.MODID, "textures/gui/machine/gui_rtg.png");
    private final TileEntityMachineRTG rtg;

    public GUIMachineRTG(ContainerMachineRTG container, Inventory invPlayer, Component title) {
        super(container, invPlayer, title);
        this.rtg = container.getRtg();
        this.imageWidth = 176;
        this.imageHeight = 188;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(graphics, mouseX, mouseY);
        drawElectricityInfo(graphics, mouseX, mouseY, leftPos + 146, topPos + 9, 16, 51, rtg.power, rtg.powerMax);
        drawCustomInfoStat(graphics, mouseX, mouseY, leftPos + 124, topPos + 9, 16, 51,
                Component.translatable("desc.gui.rtg.heat", rtg.heat).getString(),
                Component.translatable("desc.gui.rtg.generation", rtg.heat * 5L).getString());

        if (mouseX >= leftPos - 12 && mouseX < leftPos + 4 && mouseY >= topPos + 25 && mouseY < topPos + 41) {
            String[] lines = new String[ItemRTGPellet.pelletList.size() + 1];
            lines[0] = Component.translatable("desc.gui.rtg.pellets").getString();
            for (int i = 0; i < ItemRTGPellet.pelletList.size(); i++) {
                ItemRTGPellet pellet = ItemRTGPellet.pelletList.get(i);
                lines[i + 1] = Component.translatable("desc.gui.rtg.pelletPower",
                        Component.translatable(pellet.getDescriptionId()), pellet.getHeat() * 5).getString();
            }
            drawInfo(graphics, lines, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        if (rtg.heat > 0) {
            int i = rtg.getHeatScaled(51);
            graphics.blit(TEXTURE, leftPos + 124, topPos + 61 - i, 176, 10 + (51 - i), 16, i);
        }

        if (rtg.hasPower()) {
            int i = (int) rtg.getPowerScaled(51);
            graphics.blit(TEXTURE, leftPos + 146, topPos + 61 - i, 192, 10 + (51 - i), 16, i);
        }
        drawInfoPanel(graphics, leftPos - 12, topPos + 25, 16, 16, 2);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        String name = Component.translatable("container.rtg").getString();
        graphics.drawString(font, name, 60 - font.width(name) / 2, 7, 10925486, false);
        graphics.drawString(font, Component.translatable("container.inventory"), 8, this.imageHeight - 96 + 2, 0x404040, false);
    }
}