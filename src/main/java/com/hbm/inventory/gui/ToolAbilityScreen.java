package com.hbm.inventory.gui;

import com.hbm.handler.ability.*;
import com.hbm.items.tool.ItemToolAbility;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.server.ToolPresetPacket;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public final class ToolAbilityScreen extends Screen {
    private final ItemStack stack;
    private final ItemToolAbility tool;
    private final int slot;
    private final ItemToolAbility.Configuration config;
    private boolean saved;

    public ToolAbilityScreen(ItemStack stack, ItemToolAbility tool, int slot) {
        super(stack.getHoverName());
        this.stack = stack; this.tool = tool; this.slot = slot;
        this.config = tool.getConfiguration(stack);
    }

    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/tool/gui_tool_ability.png");
    private static final int W = 206, H = 76;
    private int left() { return (width-W)/2; }
    private int top() { return (height-H)/2; }
    private boolean hit(double mx,double my,int x,int y,int w,int h) {
        return mx>=x && mx<x+w && my>=y && my<y+h;
    }
    private boolean available(IBaseAbility ability) {
        return ability == IToolAreaAbility.NONE || ability == IToolHarvestAbility.NONE
                || (ability.isAllowed() && tool.availableAbilities.maxLevel(ability)>=0
                && (!(ability instanceof IToolHarvestAbility) || config.getActivePreset().areaAbility.allowsHarvest(config.getActivePreset().areaAbilityLevel)));
    }
    private Component label(IBaseAbility a,int level) {
        return a.getName().isEmpty() ? Component.translatable("item.hbm.ability.none") : a.getFullName(level);
    }
    private void move(int delta) { config.currentPreset=Math.floorMod(config.currentPreset+delta,config.presets.size()); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g);
        int x=left(),y=top();
        g.blit(TEXTURE,x,y,0,0,74,H);
        g.blit(TEXTURE,x+74,y,74,0,25,H);
        g.blit(TEXTURE,x+99,y,74,0,20,H);
        g.blit(TEXTURE,x+119,y,99,0,87,H);
        ToolPreset p=config.getActivePreset();
        Component tip=drawRow(g,IToolAreaAbility.ABILITIES,p.areaAbility,p.areaAbilityLevel,91,x+15,y+25,mx,my);
        Component other=drawRow(g,IToolHarvestAbility.ABILITIES,p.harvestAbility,p.harvestAbilityLevel,107,x+15,y+45,mx,my);
        if(other!=null) tip=other;
        digits(g,config.currentPreset+1,x+135,y+25);
        digits(g,config.presets.size(),x+169,y+25);
        String[] names={"Reset all presets","Delete current preset","Add new preset","Select first preset","Next preset","Previous preset","Close window"};
        for(int i=0;i<7;i++) if(hit(mx,my,x+120+i*11,y+11,9,9)) {
            g.blit(TEXTURE,x+120+i*11,y+11,193+i*9,0,9,9);
            tip=Component.literal(names[i]);
        }
        if(tip!=null) g.renderTooltip(font,tip,mx,my);
        super.render(g,mx,my,partial);
    }
    private Component drawRow(GuiGraphics g,IBaseAbility[] row,IBaseAbility selected,int level,int v,int x,int y,int mx,int my) {
        Component tip=null;
        for(int i=0;i<row.length;i++) {
            IBaseAbility a=row[i]; int xx=x+i*20;
            boolean enabled=available(a), active=a==selected, hover=hit(mx,my,xx,y,16,16);
            g.blit(TEXTURE,xx,y,i*32+(enabled?16:0),v,16,16);
            if(a.levels()>1) g.blit(TEXTURE,xx+17,y+1,188+(active?level+1:0)*2,70,2,14);
            if(active || (enabled && hover)) g.blit(TEXTURE,xx-1,y-1,active?220:238,9,18,18);
            if(hover) tip=label(a,active?level:0);
        }
        return tip;
    }
    private void digits(GuiGraphics g,int value,int x,int y) {
        g.blit(TEXTURE,x,y,(value/10%10)*10,123,10,15);
        g.blit(TEXTURE,x+12,y,(value%10)*10,123,10,15);
    }
    private int nextLevel(IBaseAbility a,IBaseAbility previous,int level) {
        return a==previous ? (level+1)%Math.max(1,Math.min(a.levels(),tool.availableAbilities.maxLevel(a)+1)) : 0;
    }
    @Override public boolean mouseClicked(double mx,double my,int button) {
        if(button!=0) return super.mouseClicked(mx,my,button);
        int x=left(),y=top(); ToolPreset p=config.getActivePreset();
        for(int i=0;i<IToolAreaAbility.ABILITIES.length;i++) if(hit(mx,my,x+15+i*20,y+25,16,16)) {
            var a=IToolAreaAbility.ABILITIES[i]; if(available(a)) {
                p.areaAbilityLevel=nextLevel(a,p.areaAbility,p.areaAbilityLevel); p.areaAbility=a;
                if(!a.allowsHarvest(p.areaAbilityLevel)){p.harvestAbility=IToolHarvestAbility.NONE;p.harvestAbilityLevel=0;}
            } return true;
        }
        for(int i=0;i<IToolHarvestAbility.ABILITIES.length;i++) if(hit(mx,my,x+15+i*20,y+45,16,16)) {
            var a=IToolHarvestAbility.ABILITIES[i]; if(available(a)){p.harvestAbilityLevel=nextLevel(a,p.harvestAbility,p.harvestAbilityLevel);p.harvestAbility=a;} return true;
        }
        for(int i=0;i<7;i++) if(hit(mx,my,x+120+i*11,y+11,9,9)) {
            switch(i) {
                case 0 -> config.reset(tool.availableAbilities);
                case 1 -> {if(config.presets.size()>1){config.presets.remove(config.currentPreset);config.currentPreset=Math.min(config.currentPreset,config.presets.size()-1);}}
                case 2 -> {if(config.presets.size()<99)config.presets.add(++config.currentPreset,new ToolPreset());}
                case 3 -> config.currentPreset=0;
                case 4 -> move(1);
                case 5 -> move(-1);
                case 6 -> onClose();
            } return true;
        }
        if(!hit(mx,my,x,y,W,H)){onClose();return true;}
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseScrolled(double mx,double my,double delta) {
        if(delta>0 && config.currentPreset<config.presets.size()-1)config.currentPreset++;
        if(delta<0 && config.currentPreset>0)config.currentPreset--;
        return true;
    }
    @Override public void onClose() {
        if (!saved && minecraft != null && minecraft.player != null
                && minecraft.player.getInventory().selected == slot && minecraft.player.getMainHandItem() == stack) {
            saved=true;
            CompoundTag data=new CompoundTag(); config.writeToNBT(data);
            PacketDispatcher.sendToServer(new ToolPresetPacket(slot, ForgeRegistries.ITEMS.getKey(stack.getItem()), data));
        }
        super.onClose();
    }
}
