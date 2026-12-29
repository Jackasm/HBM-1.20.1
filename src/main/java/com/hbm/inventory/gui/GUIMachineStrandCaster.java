package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineStrandCaster;
import com.hbm.inventory.material.Mats;
import com.hbm.tileentity.machine.TileEntityMachineStrandCaster;
import com.mojang.blaze3d.systems.RenderSystem;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.ChatFormatting;
import org.jetbrains.annotations.NotNull;

public class GUIMachineStrandCaster extends AbstractContainerScreen<ContainerMachineStrandCaster> {
    private static final ResourceLocation TEXTURE=ResLocation.ResLocation("textures/gui/processing/gui_strand_caster.png");
    public GUIMachineStrandCaster(ContainerMachineStrandCaster menu,Inventory inv,Component title) {
        super(menu,inv,title);
        imageWidth=176;
        imageHeight=214;
        inventoryLabelY=120;
    }
    @Override public void render(@NotNull GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g);
        super.render(g,mx,my,partial);
        renderTooltip(g,mx,my);
        var tile=menu.tile;
        tile.water.renderTankInfo(g,mx,my,leftPos+82,topPos+14,16,24);
        tile.steam.renderTankInfo(g,mx,my,leftPos+82,topPos+65,16,24);
        if(mx>=leftPos+16 && mx<leftPos+52 && my>=topPos+17 && my<topPos+98) {
            Component info=tile.type==null ? Component.translatable("hbm.text.empty").withStyle(ChatFormatting.RED)
                : Component.translatable(tile.type.getUnlocalizedName()).append(": "+Mats.formatAmount(tile.amount,Screen.hasShiftDown())).withStyle(ChatFormatting.YELLOW);
            g.renderTooltip(font,info,mx,my);
        }
    }
    @Override protected void renderLabels(@NotNull GuiGraphics g,int mx,int my) {
        g.drawString(font,title,(imageWidth-font.width(title))/2,4,0xffffff,false);
        g.drawString(font,playerInventoryTitle,8,inventoryLabelY,4210752,false);
    }
    @Override protected void renderBg(@NotNull GuiGraphics g,float partial,int mx,int my) {
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        TileEntityMachineStrandCaster tile=menu.tile;
        if(tile.amount>0 && tile.type!=null && tile.getCapacity()>0) {
            int height=Math.min(tile.amount*79/tile.getCapacity(),92);
            int color=tile.type.moltenColor;
            g.flush();
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA,com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
            g.setColor((color>>16&255)/255F,(color>>8&255)/255F,(color&255)/255F,1F);
            g.blit(TEXTURE,leftPos+17,topPos+93-height,176,89-height,34,height);
            g.flush();
            g.setColor(1F,1F,1F,.3F);
            g.blit(TEXTURE,leftPos+17,topPos+93-height,176,89-height,34,height);
            g.flush();
            g.setColor(1F,1F,1F,1F);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
        tile.water.renderTank(g,leftPos+82,topPos+38,16,24);
        tile.steam.renderTank(g,leftPos+82,topPos+89,16,24);
    }
}
