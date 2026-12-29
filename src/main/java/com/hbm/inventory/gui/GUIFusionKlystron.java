package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFusionKlystron;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import com.hbm.render.util.Needle;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Диагностическое меню до подключения окончательного оформления. */
public final class GUIFusionKlystron extends AbstractContainerScreen<ContainerFusionKlystron> {
    private static final net.minecraft.resources.ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/reactors/gui_fusion_klystron.png");
    private EditBox outputField;
    public GUIFusionKlystron(ContainerFusionKlystron menu, Inventory inv, Component title) {
        super(menu,inv,title); imageWidth=194; imageHeight=200; inventoryLabelX=17; inventoryLabelY=106;
    }
    @Override protected void init() {
        super.init();
        outputField = new EditBox(font,leftPos+84,topPos+22,102,12,Component.literal("KyU"));
        outputField.setBordered(false);
        outputField.setTextColor(0x00FF00);
        outputField.setMaxLength(7);
        outputField.setFilter(value -> value.isEmpty() || value.matches("[0-9]{1,7}") && Long.parseLong(value)<=com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron.MAX_OUTPUT);
        outputField.setValue(Long.toString(menu.getMachine().outputTarget));
        outputField.setResponder(value -> {
            if(value.isEmpty())return;
            var data=new net.minecraft.nbt.CompoundTag();
            data.putLong("amount",Long.parseLong(value));
            com.hbm.network.PacketHandler.sendToServer(new com.hbm.network.server.NBTControlPacket(data,menu.getMachine().getBlockPos()));
        });
        addRenderableWidget(outputField);
    }
    @Override protected void containerTick(){
        super.containerTick();
        if(outputField!=null){
            outputField.tick();
            if(!outputField.isFocused()){
                String value=Long.toString(menu.getMachine().outputTarget);
                if(!value.equals(outputField.getValue())) {
                    outputField.setResponder(ignored->{});
                    outputField.setValue(value);
                    outputField.setResponder(this::sendOutput);
                }
            }
        }
    }
    private void sendOutput(String value){
        if(value.isEmpty())return;
        var data=new net.minecraft.nbt.CompoundTag();
        data.putLong("amount",Long.parseLong(value));
        com.hbm.network.PacketHandler.sendToServer(new com.hbm.network.server.NBTControlPacket(data,menu.getMachine().getBlockPos()));
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(outputField!=null&&outputField.isFocused()&&key!=256){
            if(key==257||key==335){outputField.setFocused(false);return true;}
            outputField.keyPressed(key,scan,modifiers);
            return true;
        }
        return super.keyPressed(key,scan,modifiers);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int x,int y) {
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        var m=menu.getMachine();
        int power=(int)(52*Math.max(0D,Math.min(1D,(double)m.getPower()/Math.max(1L,m.getMaxPower()))));
        if(power>0)g.blit(TEXTURE,leftPos+8,topPos+70-power,194,52-power,16,power);
        Needle.draw(g,leftPos+52,topPos+80,Needle.ratio(m.output,m.outputTarget));
        Needle.draw(g,leftPos+88,topPos+80,Needle.ratio(m.compair.getFill(),m.compair.getMaxFill()));
        Needle.draw(g,leftPos+124,topPos+80,Needle.ratio(m.getPower(),m.getMaxPower()*.5D));
        if(m.getPower()>0)g.blit(TEXTURE,leftPos+160,topPos+71,210,m.output>0?8:0,8,8);
        if(m.compair.getFill()>0)g.blit(TEXTURE,leftPos+170,topPos+71,210,m.output>0?8:0,8,8);
        if(m.output>0)g.blit(TEXTURE,leftPos+180,topPos+71,210,m.output>=m.outputTarget?8:0,8,8);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {
        g.drawString(font,title,Math.max(0,115-font.width(title)/2),6,0x404040,false);
        g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0x404040,false);
        var m=menu.getMachine();
        String result="= "+m.outputTarget+" KyU";
        g.drawString(font,result,183-font.width(result),40,0x00FF00,false);
    }
    @Override public void render(GuiGraphics g,int x,int y,float p) { renderBackground(g); super.render(g,x,y,p); renderTooltip(g,x,y); menu.getMachine().compair.renderTankInfo(g,x,y,leftPos+76,topPos+71,18,18); var m=menu.getMachine();
        if(isHovering(43,71,18,18,x,y))g.renderTooltip(font,Component.translatable("gui.hbm.fusion.output",m.output,m.outputTarget),x,y);
        if(isHovering(115,71,18,18,x,y))g.renderTooltip(font,Component.translatable("gui.hbm.fusion.power_usage",m.output,m.outputTarget),x,y);
        if(x>=leftPos+8&&x<leftPos+24&&y>=topPos+18&&y<topPos+70)g.renderTooltip(font,Component.literal(m.getPower()+" / "+m.getMaxPower()+" HE"),x,y); }
}
