package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineExcavator;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.server.NBTControlPacket;
import net.minecraft.nbt.CompoundTag;
import com.hbm.tileentity.machine.TileEntityMachineExcavator;
import com.hbm.util.RefStrings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

/** Интерфейс экскаватора. Базовая разметка соответствует слотовой схеме контейнера. */
@OnlyIn(Dist.CLIENT)
public class GUIMachineExcavator extends AbstractContainerScreen<ContainerMachineExcavator> {
    private static final ResourceLocation TEXTURE = ResLocation(RefStrings.MODID, "textures/gui/machine/gui_mining_drill.png");
    private final TileEntityMachineExcavator excavator;

    public GUIMachineExcavator(ContainerMachineExcavator menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.excavator = menu.excavator;
        this.imageWidth = 242;
        this.imageHeight = 204;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        renderTooltip(graphics, mouseX, mouseY);
        // Each mode switch has its own translated name and explanation.
        String[] modes = {"drill", "crusher", "walling", "veinminer", "silktouch"};
        for (int i = 0; i < modes.length; i++) {
            int x = leftPos + 6 + i * 24;
            if (mouseX >= x && mouseX < x + 20
                    && mouseY >= topPos + 42 && mouseY < topPos + 82) {
                String key = "gui.hbm.excavator.mode." + modes[i];
                graphics.renderComponentTooltip(font, List.of(
                        Component.translatable(key),
                        Component.translatable(key + ".desc")), mouseX, mouseY);
                break;
            }
        }
        if (mouseX >= leftPos + 220 && mouseX <= leftPos + 236 &&
                mouseY >= topPos + 18 && mouseY <= topPos + 70) {
            graphics.renderTooltip(font, Component.literal(excavator.power + " / " +
                    TileEntityMachineExcavator.MAX_POWER + " HE"), mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        // Original GUI has no title in the machine panel.
        graphics.drawString(font, Component.translatable("container.inventory"), 41, imageHeight - 96 + 2, 4210752, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseY >= topPos + 42 && mouseY < topPos + 82) {
            String[] toggles = {"drill", "crusher", "walling", "veinminer", "silktouch"};
            for (int i = 0; i < toggles.length; i++) {
                int x = leftPos + 6 + i * 24;
                if (mouseX >= x && mouseX < x + 20) {
                    CompoundTag packet = new CompoundTag();
                    packet.putString("toggle", toggles[i]);
                    PacketDispatcher.sendToServer(new NBTControlPacket(packet, excavator.getBlockPos()));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        // The 256x256 atlas stores overlays below the main panel; do not blit them as background.
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, 242, 96);
        graphics.blit(TEXTURE, leftPos + 33, topPos + 104, 33, 104, 176, 100);
        // Original 256x256 atlas: selected lever overlay and status lamps.
        boolean[] active = {excavator.enableDrill, excavator.enableCrusher,
                excavator.enableWalling, excavator.enableVeinMiner, excavator.enableSilkTouch};
        for (int i = 0; i < active.length; i++) {
            if (active[i]) {
                int x = leftPos + 6 + i * 24;
                graphics.blit(TEXTURE, x, topPos + 42, 209, 114, 20, 40);
                graphics.blit(TEXTURE, x + 5, topPos + 5, 209, 104, 10, 10);
            }
        }
        // Drillbit missing: red outlined warning from the original atlas.
        if (menu.getSlot(4).getItem().isEmpty()) {
            graphics.blit(TEXTURE, leftPos + 171, topPos + 74, 209, 154, 18, 18);
        }

        int energyHeight = (int) Math.min(52, excavator.power * 52L / TileEntityMachineExcavator.MAX_POWER);
        if (energyHeight > 0) {
            graphics.blit(TEXTURE, leftPos + 220, topPos + 70 - energyHeight,
                    229, 156 - energyHeight, 16, energyHeight);
        }
        if (excavator.power > TileEntityMachineExcavator.BASE_CONSUMPTION) {
            graphics.blit(TEXTURE, leftPos + 224, topPos + 4, 239, 156, 9, 12);
        }
        int fluidHeight = Math.min(52, excavator.tank.getFill() * 52 / Math.max(1, excavator.tank.getMaxFill()));
        if (fluidHeight > 0) {
            graphics.fill(leftPos + 202, topPos + 70 - fluidHeight,
                    leftPos + 218, topPos + 70, 0xFF5599DD);
        }
    }
}
