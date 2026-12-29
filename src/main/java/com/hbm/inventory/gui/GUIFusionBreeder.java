package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFusionBreeder;
import com.hbm.tileentity.machine.fusion.TileEntityFusionBreeder;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import com.hbm.render.util.Needle;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Интерфейс бридера с загруженной текстурой. */
public final class GUIFusionBreeder extends AbstractContainerScreen<ContainerFusionBreeder> {
    private static final net.minecraft.resources.ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/reactors/gui_fusion_breeder.png");
    public GUIFusionBreeder(ContainerFusionBreeder menu, Inventory inv, Component title) {
        super(menu,inv,title); imageWidth=176; imageHeight=200; inventoryLabelY=106;
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int x,int y) {
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        var m=menu.getMachine();
        int w=(int)(42*Math.max(0,Math.min(1,m.progress/TileEntityFusionBreeder.CAPACITY)));
        if(w>0) g.blit(TEXTURE,leftPos+67,topPos+48,176,0,w,10);
        Needle.draw(g,leftPos+88,topPos+32,1D-Math.exp(-m.neutronEnergy*10D/TileEntityFusionBreeder.CAPACITY));
        for(int i=0;i<2;i++) {
            int tx=leftPos+(i==0?26:134), ty=topPos+70;
            m.tanks[i].renderTank(g,tx,ty,16,52);
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {
        g.drawString(font,title,Math.max(0,88-font.width(title)/2),6,0x404040,false);
        g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0x404040,false);

    }
    @Override public void render(GuiGraphics g,int x,int y,float p) {
        renderBackground(g); super.render(g,x,y,p); renderTooltip(g,x,y);
        if(x>=leftPos+79&&x<leftPos+97&&y>=topPos+23&&y<topPos+41)
            g.renderTooltip(font,Component.translatable("gui.hbm.fusion.neutron_flux",String.format(java.util.Locale.ROOT,"%.1f",menu.getMachine().neutronEnergy)),x,y);
        for(int i=0;i<2;i++) menu.getMachine().tanks[i].renderTankInfo(g,x,y,leftPos+(i==0?26:134),topPos+18,16,52);
    }
}
