package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerOreSlopper;
import com.hbm.tileentity.machine.TileEntityMachineOreSlopper;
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
public class GUIOreSlopper extends AbstractContainerScreen<ContainerOreSlopper> {
    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/processing/gui_ore_slopper.png");
    private final TileEntityMachineOreSlopper slopper;

    public GUIOreSlopper(ContainerOreSlopper menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.slopper = menu.slopper;
        imageWidth = 176;
        imageHeight = 204;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        slopper.water.renderTankInfo(graphics, mouseX, mouseY, leftPos + 26, topPos + 18, 16, 52);
        slopper.slop.renderTankInfo(graphics, mouseX, mouseY, leftPos + 116, topPos + 18, 16, 52);
        if (isHovering(8, 18, 16, 52, mouseX, mouseY)) {
            graphics.renderTooltip(font,
                    Component.literal(slopper.power + " / " + slopper.getMaxPower() + " HE"),
                    mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, imageWidth / 2 - font.width(title) / 2 - 9, 6, 0x404040, false);
        graphics.drawString(font, Component.translatable("container.inventory"),
                8, imageHeight - 96 + 2, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int progress = Math.min(35, Math.max(0, (int) (slopper.progress * 35)));
        if (progress > 0) {
            graphics.blit(TEXTURE, leftPos + 62, topPos + 52 - progress,
                    176, 34 - progress, 34, progress);
        }
        int power = (int) (Math.max(0, Math.min(slopper.power, slopper.getMaxPower()))
                * 52 / slopper.getMaxPower());
        if (power > 0) {
            graphics.blit(TEXTURE, leftPos + 8, topPos + 70 - power,
                    176, 86 - power, 16, power);
        }
        if (slopper.power >= slopper.consumption) {
            graphics.blit(TEXTURE, leftPos + 12, topPos + 4, 202, 34, 9, 12);
        }
        slopper.water.renderTank(graphics, leftPos + 26, topPos + 70, 16, 52);
        slopper.slop.renderTank(graphics, leftPos + 116, topPos + 70, 16, 52);
    }

    public boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + width
                && mouseY >= topPos + y && mouseY < topPos + y + height;
    }
}
