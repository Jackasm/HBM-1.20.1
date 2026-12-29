package com.hbm.inventory.gui;
import com.hbm.inventory.container.ContainerForceField;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUIForceField extends AbstractContainerScreen<ContainerForceField>{
    private static final ResourceLocation TEXTURE=ResLocation.ResLocation("textures/gui/gui_field.png");
    public GUIForceField(ContainerForceField menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=176;imageHeight=168;inventoryLabelY=74;
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawString(font,title,(imageWidth-font.width(title))/2,6,4210752,false);
        g.drawString(font,playerInventoryTitle,8,inventoryLabelY,4210752,false);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        var tile=menu.tile;
        int p=(int)Math.max(0,Math.min(52,tile.getPowerScaled(52)));
        int h=Math.max(0,Math.min(52,tile.getHealthScaled(52)));
        if(p>0)g.blit(TEXTURE,leftPos+8,topPos+69-p,176,52-p,16,p);
        if(h>0)g.blit(TEXTURE,leftPos+62,topPos+69-h,192,52-h,16,h);
        if(tile.isOn)g.blit(TEXTURE,leftPos+142,topPos+34,176,52,18,18);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==0 && isHovering(142,34,18,18,x,y) && minecraft!=null && minecraft.gameMode!=null){
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK,1F));
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
            return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);super.render(g,mx,my,partial);renderTooltip(g,mx,my);
        var tile=menu.tile;
        if(isHovering(8,17,16,52,mx,my))g.renderTooltip(font,Component.literal(tile.power+" / "+tile.maxPower+" HE"),mx,my);
        if(isHovering(62,17,16,52,mx,my))g.renderTooltip(font,Component.literal(tile.health+" / "+tile.maxHealth+" HP"),mx,my);
    }
}
