package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineGasFlare;
import com.hbm.tileentity.machine.oil.TileEntityMachineGasFlare;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUIMachineGasFlare extends AbstractContainerScreen<ContainerMachineGasFlare> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/generators/gui_flare_stack.png");
    private final TileEntityMachineGasFlare flare;
    public GUIMachineGasFlare(ContainerMachineGasFlare menu, Inventory inv, Component title) {
        super(menu, inv, title);
        flare = menu.getFlare();
        imageWidth = 176;
        imageHeight = 203;
    }
    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        renderBackground(g);
        super.render(g, x, y, partial);
        renderTooltip(g, x, y);
        flare.tank.renderTankInfo(g, x, y, leftPos + 35, topPos + 17, 16, 52);
        if (inside(x, y, 143, 17, 16, 52)) {
            g.renderTooltip(font, java.util.List.of(
                    Component.literal(flare.power + " / " + TileEntityMachineGasFlare.maxPower + " HE"),
                    Component.literal("+" + flare.output + " HE/t")), java.util.Optional.empty(), x, y);
        }
        if (inside(x,y,79,16,35,10)) g.renderTooltip(font, Component.translatable("flare.valve"), x,y);
        if (inside(x,y,79,50,35,14)) g.renderTooltip(font, Component.translatable("flare.ignition"), x,y);
    }
    private boolean inside(double x, double y, int dx, int dy, int w, int h) {
        return x >= leftPos + dx && x < leftPos + dx + w && y >= topPos + dy && y < topPos + dy + h;
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        String key = button != 0 ? null : inside(x,y,89,16,16,10) ? "valve" : inside(x,y,89,50,16,14) ? "dial" : null;
        if (key != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F));
            CompoundTag data = new CompoundTag();
            data.putBoolean(key, true);
            PacketHandler.sendToServer(new NBTControlPacket(data, flare.getBlockPos()));
            return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override protected void renderLabels(GuiGraphics g, int x, int y) {
        g.drawString(font, Component.translatable("container.inventory"), 8, imageHeight - 94, 4210752, false);
    }
    @Override protected void renderBg(GuiGraphics g, float partial, int x, int y) {
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        int j = (int) flare.getPowerScaled(52);
        if (j > 0) g.blit(TEXTURE,leftPos+143,topPos+69-j,176,94-j,16,j);
        if (flare.isOn) g.blit(TEXTURE,leftPos+79,topPos+15,176,0,35,10);
        if (flare.doesBurn) g.blit(TEXTURE,leftPos+79,topPos+49,176,10,35,14);
        if (flare.isOn && flare.doesBurn && flare.tank.getFill()>0 && flare.tank.getTankType().hasTrait(FT_Flammable.class))
            g.blit(TEXTURE,leftPos+88,topPos+29,176,24,18,18);
        flare.tank.renderTank(g,leftPos+35,topPos+69,16,52);
    }
}
