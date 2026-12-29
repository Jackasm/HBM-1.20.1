package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineExposureChamber;
import com.hbm.tileentity.machine.TileEntityMachineExposureChamber;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GUIMachineExposureChamber extends AbstractContainerScreen<ContainerMachineExposureChamber> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_exposure_chamber.png");
    private final TileEntityMachineExposureChamber chamber;
    public GUIMachineExposureChamber(ContainerMachineExposureChamber menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        chamber = menu.tile;
        imageWidth = 176;
        imageHeight = 186;
    }
    @Override protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        graphics.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        int p = chamber.progress * 42 / (chamber.processTime + 1);
        graphics.blit(TEXTURE,leftPos+36,topPos+39,192,0,p,10);
        int c = chamber.savedParticles * 16 / TileEntityMachineExposureChamber.maxParticles;
        graphics.blit(TEXTURE,leftPos+26,topPos+52-c,192,26-c,9,c);
        int e = (int)(chamber.power * 34 / TileEntityMachineExposureChamber.maxPower);
        graphics.blit(TEXTURE,leftPos+152,topPos+52-e,176,34-e,16,e);
        if(chamber.consumption <= chamber.power)
            graphics.blit(TEXTURE,leftPos+156,topPos+4,176,34,9,12);
    }
    @Override protected void renderLabels(GuiGraphics graphics,int mouseX,int mouseY) {
        graphics.drawString(font,title,70-font.width(title)/2,6,4210752,false);
        graphics.drawString(font,playerInventoryTitle,8,imageHeight-96+2,4210752,false);
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partial) {
        renderBackground(graphics);
        super.render(graphics,mouseX,mouseY,partial);
        renderTooltip(graphics,mouseX,mouseY);
        if(isHovering(152,18,16,34,mouseX,mouseY))
            graphics.renderTooltip(font,Component.literal(chamber.power+" / "+TileEntityMachineExposureChamber.maxPower+" HE"),mouseX,mouseY);
        if(isHovering(26,36,9,16,mouseX,mouseY))
            graphics.renderTooltip(font,Component.literal(chamber.savedParticles+" / "+TileEntityMachineExposureChamber.maxParticles),mouseX,mouseY);
    }
}
