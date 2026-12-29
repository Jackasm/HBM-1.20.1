package com.hbm.inventory.gui;
import com.hbm.inventory.container.ContainerMachineRadGen;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import java.util.List;

public class GUIMachineRadGen extends AbstractContainerScreen<ContainerMachineRadGen>{
    private static final ResourceLocation TEXTURE=ResLocation.ResLocation("textures/gui/reactors/gui_radgen.png");
    public GUIMachineRadGen(ContainerMachineRadGen menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=176;imageHeight=184;inventoryLabelY=90;
    }
    @Override protected void renderLabels(@NotNull GuiGraphics g,int mx,int my){
        g.drawString(font,title,(imageWidth-font.width(title))/2,6,4210752,false);
        g.drawString(font,playerInventoryTitle,8,inventoryLabelY,4210752,false);
    }
    @Override protected void renderBg(@NotNull GuiGraphics g,float partial,int mx,int my){
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        var tile=menu.tile;
        for(int i=0;i<12;i++)if(tile.maxProgress[i]>0){
            int width=Math.min(44,tile.progress[i]*44/tile.maxProgress[i]);
            if(width>0)g.blit(TEXTURE,leftPos+66,topPos+19+i*5,176,0,width,3);
        }
        int width=(int)(tile.power*48/tile.maxPower);
        if(width>0)g.blit(TEXTURE,leftPos+64,topPos+83,176,3,width,4);
    }
    @Override public void render(@NotNull GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);super.render(g,mx,my,partial);renderTooltip(g,mx,my);
        var tile=menu.tile;
        if(isHovering(64,83,48,4,mx,my))g.renderTooltip(font,Component.literal(tile.power+" / "+tile.maxPower+" HE"),mx,my);
        for(int i=0;i<12;i++)if(tile.maxProgress[i]>0&&isHovering(65,18+i*5,46,5,mx,my)){
            int remaining=tile.maxProgress[i]-tile.progress[i];
            g.renderComponentTooltip(font,List.of(Component.translatable("gui.hbm.radgen.slot",i+1),Component.literal(tile.production[i]+" HE/t"),Component.translatable("gui.hbm.radgen.remaining",remaining,remaining*100/tile.maxProgress[i])),mx,my);
        }
    }
}
