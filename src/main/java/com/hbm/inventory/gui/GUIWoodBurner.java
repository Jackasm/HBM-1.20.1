package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerWoodBurner;
import com.hbm.tileentity.machine.TileEntityMachineWoodBurner;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUIWoodBurner extends AbstractContainerScreen<ContainerWoodBurner> {
    private static final ResourceLocation TEXTURE=ResLocation.ResLocation("textures/gui/generators/gui_wood_burner_alt.png");
    private final TileEntityMachineWoodBurner burner;
    public GUIWoodBurner(ContainerWoodBurner menu,Inventory inv,Component title) { super(menu,inv,title); burner=menu.getBurner(); imageHeight=186; inventoryLabelY=92; }
    private boolean inside(double x,double y,int dx,int dy,int w,int h) { return x>=leftPos+dx && x<leftPos+dx+w && y>=topPos+dy && y<topPos+dy+h; }
    @Override public boolean mouseClicked(double x,double y,int button) {
        if(button==0 && (inside(x,y,53,17,16,15)||inside(x,y,46,37,30,14))) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,inside(x,y,53,17,16,15)?0:1); return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial) {
        renderBackground(g); super.render(g,x,y,partial); renderTooltip(g,x,y);
        if(burner.liquidBurn) burner.tank.renderTankInfo(g,x,y,leftPos+80,topPos+18,16,52);
        if(inside(x,y,143,18,16,34)) g.renderTooltip(font,Component.literal(burner.power+" / "+burner.maxPower+" HE"),x,y);
        if(!burner.liquidBurn && inside(x,y,17,18,4,52)) g.renderTooltip(font,Component.translatable("wood_burner.burn",burner.burnTime/20),x,y);
        if(inside(x,y,53,17,16,15)) g.renderTooltip(font,Component.translatable(burner.isOn?"wood_burner.on":"wood_burner.off"),x,y);
        if(inside(x,y,46,37,30,14)) g.renderTooltip(font,Component.translatable(burner.liquidBurn?"wood_burner.liquid":"wood_burner.solid"),x,y);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {
        g.drawCenteredString(font,title,70,6,0xFFFFFF);
        g.drawString(font,playerInventoryTitle,8,92,0x404040,false);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int x,int y) {
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        if(burner.isOn) g.blit(TEXTURE,leftPos+53,topPos+17,196,0,16,15);
        if(burner.liquidBurn) {
            g.blit(TEXTURE,leftPos+16,topPos+17,176,52,60,54);
            g.blit(TEXTURE,leftPos+79,topPos+17,176,106,36,54);
        }
        int p=(int)(burner.power*34/burner.maxPower);
        if(p>0) g.blit(TEXTURE,leftPos+143,topPos+52-p,176,52-p,16,p);
        if(!burner.liquidBurn && burner.maxBurnTime>0) {
            int b=(int)(52L*burner.burnTime/burner.maxBurnTime);
            if(b>0) g.blit(TEXTURE,leftPos+17,topPos+70-b,192,52-b,4,b);
        }
        if(burner.liquidBurn) burner.tank.renderTank(g,leftPos+80,topPos+70,16,52);
    }
}
