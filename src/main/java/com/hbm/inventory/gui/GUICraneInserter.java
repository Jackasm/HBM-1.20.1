package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCraneInserter;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/** Crane inserter storage and original destroyer mode control. */
public class GUICraneInserter extends AbstractContainerScreen<ContainerCraneInserter> {
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/gui/storage/gui_crane_inserter.png");

    public GUICraneInserter(ContainerCraneInserter menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 185;
    }

    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, 176, 185);
        if (menu.getInserter().destroyer())
            graphics.blit(TEXTURE, leftPos + 151, topPos + 34, 176, 0, 18, 18);
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, imageWidth / 2 - font.width(title) / 2 - 18, 5, 4210752, false);
        graphics.drawString(font, playerInventoryTitle, 8, imageHeight - 96 + 2, 4210752, false);
    }

    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= leftPos + 151 && mouseX < leftPos + 169
                && mouseY >= topPos + 34 && mouseY < topPos + 52) {
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("destroyer", true);
            PacketHandler.sendToServer(new NBTControlPacket(tag, menu.getInserter().getBlockPos()));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
