package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerHeaterHeatex;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUIHeaterHeatex extends AbstractContainerScreen<ContainerHeaterHeatex> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/machine/gui_heatex.png");
    public GUIHeaterHeatex(ContainerHeaterHeatex menu, Inventory inv, Component title) {
        super(menu,inv,title);
        imageWidth=176; imageHeight=204;
    }
    @Override protected void init() {
        super.init();
        addField(31,"toCool",menu.getHeater().amountToCool);
        addField(49,"delay",menu.getHeater().tickDelay);
    }
    private void addField(int y,String key,int value) {
        EditBox field = new EditBox(font,leftPos+73,topPos+y,30,10,Component.translatable("gui.hbm.heatex."+key));
        field.setBordered(false);
        field.setTextColor(0x00ff00);
        field.setMaxLength(5);
        field.setFilter(s -> s.matches("[0-9]*"));
        field.setValue(Integer.toString(value));
        field.setResponder(s -> {
            if(s.isEmpty()) return;
            CompoundTag tag=new CompoundTag();
            tag.putInt(key,Integer.parseInt(s));
            PacketHandler.sendToServer(new NBTControlPacket(tag,menu.getHeater().getBlockPos()));
        });
        addRenderableWidget(field);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my) {
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        menu.getHeater().tanks[0].renderTank(g,leftPos+44,topPos+88,16,52);
        menu.getHeater().tanks[1].renderTank(g,leftPos+116,topPos+88,16,52);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my) {
        g.drawString(font,title,(imageWidth-font.width(title))/2,6,4210752,false);
        g.drawString(font,playerInventoryTitle,8,imageHeight-94,4210752,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g); super.render(g,mx,my,partial); renderTooltip(g,mx,my);
        menu.getHeater().tanks[0].renderTankInfo(g,mx,my,leftPos+44,topPos+36,16,52);
        menu.getHeater().tanks[1].renderTankInfo(g,mx,my,leftPos+116,topPos+36,16,52);
        if(mx>=leftPos+70 && mx<leftPos+106) {
            if(my>=topPos+26 && my<topPos+44) g.renderTooltip(font,Component.translatable("gui.hbm.heatex.toCool"),mx,my);
            if(my>=topPos+44 && my<topPos+62) g.renderTooltip(font,Component.translatable("gui.hbm.heatex.delay"),mx,my);
        }
    }
}
