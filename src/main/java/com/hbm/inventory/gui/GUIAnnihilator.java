package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerAnnihilator;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityAnnihilator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import static com.hbm.util.ResLocation.ResLocation;

public class GUIAnnihilator extends AbstractContainerScreen<ContainerAnnihilator> {

    private static final ResourceLocation TEXTURE = ResLocation("textures/gui/processing/gui_annihilator.png");

    public GUIAnnihilator(ContainerAnnihilator menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 208;
        inventoryLabelY = 114;
    }

    @Override
    protected void init() {
        super.init();
        EditBox name = new EditBox(font, leftPos + 31, topPos + 85, 80, 10,
                Component.translatable("hbm.annihilator.pool"));
        name.setMaxLength(TileEntityAnnihilator.MAX_POOL_LENGTH);
        name.setBordered(false);
        name.setTextColor(0x00FF00);
        name.setValue(menu.getMachine().getPool());
        name.setResponder(value -> {
            if (!value.isBlank()) {
                CompoundTag data = new CompoundTag();
                data.putString("pool", value);
                PacketHandler.sendToServer(new NBTControlPacket(data, menu.getMachine().getBlockPos()));
            }
        });
        addRenderableWidget(name);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(151, 17, 18, 18, mouseX, mouseY) && menu.getSlot(8).hasItem()) {
            graphics.renderTooltip(font, Component.translatable("hbm.annihilator.monitored",
                    menu.getMachine().getMonitor()), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }
}
