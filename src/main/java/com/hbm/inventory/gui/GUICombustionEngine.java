package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCombustionEngine;
import com.hbm.tileentity.machine.TileEntityMachineCombustionEngine;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.items.machine.ItemPistons;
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
import net.minecraft.util.Mth;

public class GUICombustionEngine extends AbstractContainerScreen<ContainerCombustionEngine> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/generators/gui_combustion.png");
    private final TileEntityMachineCombustionEngine engine;
    private boolean dragging;
    private int setting;
    public GUICombustionEngine(ContainerCombustionEngine menu, Inventory inv, Component title) {
        super(menu, inv, title);
        engine = menu.getEngine();
        setting = engine.setting;
        imageWidth = 176;
        imageHeight = 203;
    }
    private boolean inside(double x, double y, int dx, int dy, int w, int h) {
        return x >= leftPos+dx && x < leftPos+dx+w && y >= topPos+dy && y < topPos+dy+h;
    }
    private void send(CompoundTag data) {
        PacketHandler.sendToServer(new NBTControlPacket(data, engine.getBlockPos()));
    }
    private void updateSetting(double x) {
        int next = Mth.clamp((int)((x-leftPos-81)*30/32),0,30);
        if (next != setting) {
            setting = next;
            CompoundTag data = new CompoundTag();
            data.putInt("setting", setting);
            send(data);
        }
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        if (button == 0 && (inside(x,y,89,13,16,14) || inside(x,y,79,38,36,8))) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK,1F));
            if (inside(x,y,89,13,16,14)) {
                CompoundTag data = new CompoundTag();
                data.putBoolean("turnOn",true);
                send(data);
            } else { dragging = true; updateSetting(x); }
            return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy) {
        if (dragging) { updateSetting(x); return true; }
        return super.mouseDragged(x,y,button,dx,dy);
    }
    @Override public boolean mouseReleased(double x,double y,int button) {
        if (dragging) { dragging = false; return true; }
        return super.mouseReleased(x,y,button);
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial) {
        if (!dragging) setting = engine.setting;
        renderBackground(g);
        super.render(g,x,y,partial);
        renderTooltip(g,x,y);
        if (!dragging) {
            engine.tank.renderTankInfo(g,x,y,leftPos+35,topPos+17,16,52);
            if (inside(x,y,143,17,16,52)) g.renderTooltip(font,Component.literal(engine.power+" / "+engine.maxPower+" HE"),x,y);
        }
        if (dragging || inside(x,y,79,38,36,8)) g.renderTooltip(font,Component.literal(setting*0.2+" mB/t"),x,y);
        if (inside(x,y,79,13,35,15)) g.renderTooltip(font,Component.translatable("combustion.ignition"),x,y);
        if (inside(x,y,79,50,35,14) && engine.getItemHandler().getStackInSlot(2).getItem() instanceof ItemPistons) {
            var trait = engine.tank.getTankType().getTrait(FT_Combustible.class);
            double power = trait == null ? 0 : setting*0.2*trait.getCombustionEnergy()/1000D*engine.getEfficiency();
            g.renderTooltip(font,java.util.List.of(Component.literal((long)power+" HE/t"),Component.literal((long)(power*20)+" HE/s")),java.util.Optional.empty(),x,y);
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {
        g.drawString(font,Component.translatable("container.inventory"),8,imageHeight-94,4210752,false);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int x,int y) {
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        var item = engine.getItemHandler().getStackInSlot(2).getItem();
        if (item instanceof ItemPistons piston) g.blit(TEXTURE,leftPos+80,topPos+51,176,52+piston.getPistonType().ordinal()*12,25,12);
        g.blit(TEXTURE,leftPos+79+setting*32/30,topPos+38,192,15,4,8);
        if (engine.isOn) g.blit(TEXTURE,leftPos+79,topPos+13,192,0,35,15);
        int h = (int)(engine.power*53/engine.maxPower);
        if (h>0) g.blit(TEXTURE,leftPos+143,topPos+69-h,176,52-h,16,h);
        engine.tank.renderTank(g,leftPos+35,topPos+69,16,52);
    }
}
