package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMiningLaser;
import com.hbm.tileentity.machine.TileEntityMachineMiningLaser;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GUIMiningLaser extends AbstractContainerScreen<ContainerMiningLaser> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/machine/gui_laser_miner.png");
    public GUIMiningLaser(ContainerMiningLaser menu, Inventory inv, Component title) {
        super(menu,inv,title);
        imageWidth=176; imageHeight=222; inventoryLabelY=128;
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int x,int y) {
        var tile=menu.tile;
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        if(tile.isOn) g.blit(TEXTURE,leftPos+61,topPos+17,200,0,18,18);
        int p=(int)(tile.power*88/ TileEntityMachineMiningLaser.MAX_POWER);
        g.blit(TEXTURE,leftPos+8,topPos+106-p,176,88-p,16,p);
        int progress=(int)(Math.min(1,tile.breakProgress)*34);
        g.blit(TEXTURE,leftPos+66,topPos+36,192,0,8,progress);
        g.blit(TEXTURE,leftPos+87,topPos+31,218,0,8,8);
        tile.tank.renderTank(g,leftPos+35,topPos+124,7,52);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {
        g.drawString(font,title,(176-font.width(title))/2,4,0x404040,false);
        g.drawString(font,playerInventoryTitle,8,128,0x404040,false);
        String width=Integer.toString(1+menu.tile.getRange()*2);
        g.drawString(font,width,43-font.width(width)/2,26,0xffffff,false);
    }
    @Override public void render(@NotNull GuiGraphics g, int x, int y, float partial) {
        renderBackground(g); super.render(g,x,y,partial); renderTooltip(g,x,y);
        if(isHovering(87,31,8,8,x,y)) {
            List<Component> info = List.of(
                    Component.literal("Acceptable upgrades:"),
                    Component.literal(" -Speed (stacks to level 12)"),
                    Component.literal(" -Effectiveness (stacks to level 12)"),
                    Component.literal(" -Overdrive (stacks to level 3)"),
                    Component.literal(" -Fortune (stacks to level 3)"),
                    Component.literal(" -Smelter (exclusive)"),
                    Component.literal(" -Shredder (exclusive)"),
                    Component.literal(" -Centrifuge (exclusive)"),
                    Component.literal(" -Crystallizer (exclusive)"),
                    Component.literal(" -Nullifier"));
            g.renderComponentTooltip(font, info, x, y);
        }
        if(isHovering(8,18,16,88,x,y)) g.renderTooltip(font,Component.literal(menu.tile.power+"/"+ TileEntityMachineMiningLaser.MAX_POWER +" HE"),x,y);
        menu.tile.tank.renderTankInfo(g,x,y,leftPos+35,topPos+72,7,52);
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        if(button==0 && isHovering(61,17,18,18,x,y) && minecraft!=null && minecraft.gameMode!=null) {
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0); return true;
        }
        return super.mouseClicked(x,y,button);
    }
}
