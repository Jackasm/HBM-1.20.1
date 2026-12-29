package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFusionPlasmaForge;
import com.hbm.inventory.recipes.PlasmaForgeRecipes;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import com.hbm.render.util.Needle;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Temporary diagnostic screen. */
public final class GUIFusionPlasmaForge extends AbstractContainerScreen<ContainerFusionPlasmaForge> {
    private static final net.minecraft.resources.ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/reactors/gui_fusion_plasmaforge.png");
    private ChemicalPlantRecipeSelector selector;
    public GUIFusionPlasmaForge(ContainerFusionPlasmaForge menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=176;imageHeight=244;inventoryLabelY=150;
    }
    @Override protected void init() {
        super.init();
        if(selector!=null)selector.init(minecraft,width,height);
    }
    private void openSelector() {
        var machine=menu.getMachine();
        String pool=com.hbm.items.machine.ItemBlueprints.grabPool(menu.getSlot(1).getItem());
        selector=new ChemicalPlantRecipeSelector(new java.util.ArrayList<com.hbm.inventory.recipes.loader.GenericRecipe>(PlasmaForgeRecipes.INSTANCE.recipeOrderedList),machine.selectedRecipe,pool,true,chosen->{
            selector=null;
            if(minecraft==null||minecraft.gameMode==null||chosen.equals(machine.selectedRecipe))return;
            if(chosen.isEmpty()){minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);return;}
            var recipes=PlasmaForgeRecipes.INSTANCE.recipeOrderedList;
            for(int i=0;i<recipes.size();i++)if(recipes.get(i).getInternalName().equals(chosen)){
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId,i+1);break;
            }
        });
        selector.init(minecraft,width,height);
    }
    @Override protected void containerTick(){super.containerTick();if(selector!=null)selector.tick();}
    @Override public boolean mouseClicked(double x,double y,int button){
        if(selector!=null)return selector.mouseClicked(x,y,button);
        if(button==0&&isHovering(7,80,18,18,x,y)){openSelector();return true;}
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseReleased(double x,double y,int button){return selector!=null?selector.mouseReleased(x,y,button):super.mouseReleased(x,y,button);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){return selector!=null?selector.mouseDragged(x,y,button,dx,dy):super.mouseDragged(x,y,button,dx,dy);}
    @Override public boolean mouseScrolled(double x,double y,double delta){return selector!=null?selector.mouseScrolled(x,y,delta):super.mouseScrolled(x,y,delta);}
    @Override public boolean keyPressed(int key,int scan,int modifiers){return selector!=null?selector.keyPressed(key,scan,modifiers):super.keyPressed(key,scan,modifiers);}
    @Override public boolean charTyped(char character,int modifiers){return selector!=null?selector.charTyped(character,modifiers):super.charTyped(character,modifiers);}
    @Override protected void renderBg(GuiGraphics g,float partial,int x,int y){
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        var m=menu.getMachine();var r=m.getRecipe();
        if(r==null)g.renderFakeItem(new net.minecraft.world.item.ItemStack(com.hbm.items.ModItems.BLUEPRINT_FOLDER.get()),leftPos+8,topPos+81);
        else ChemicalPlantRecipeSelector.renderRecipeIcon(g,r,leftPos+8,topPos+81);
        int w=r==null?0:(int)(70*Math.max(0,Math.min(1,m.getProgress()/r.duration)));
        int power=(int)(62*Math.max(0D,Math.min(1D,(double)m.getPower()/Math.max(1L,m.getMaxPower()))));
        if(power>0)g.blit(TEXTURE,leftPos+152,topPos+80-power,176,62-power,16,power);
        if(w>0)g.blit(TEXTURE,leftPos+62,topPos+81,176,62,w,16);
        m.tanks[0].renderTank(g,leftPos+80,topPos+70,16,52);
        Needle.draw(g,leftPos+34,topPos+124,r==null?0:Needle.ratio(m.plasmaEnergy,r.ignitionTemp*1.5D));
        Needle.draw(g,leftPos+70,topPos+124,Needle.ratio(m.booster,m.maxBooster));
        if(r!=null){
            g.blit(TEXTURE,leftPos+51,topPos+76,m.didProcess?195:192,0,3,6);
            if(m.didProcess||m.getPower()>=r.power)g.blit(TEXTURE,leftPos+56,topPos+76,m.didProcess?195:192,0,3,6);
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){
        g.drawString(font,title,Math.max(0,70-font.width(title)/2),6,0x404040,false);
        g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0x404040,false);
    }
    @Override public void render(GuiGraphics g,int x,int y,float p){renderBackground(g);super.render(g,x,y,p);
        if(selector!=null){g.pose().pushPose();g.pose().translate(0,0,400);selector.render(g,x,y,p);g.pose().popPose();return;}
        renderTooltip(g,x,y);
        if(isHovering(7,80,18,18,x,y)){
            var recipe=menu.getMachine().getRecipe();
            if(recipe==null)g.renderTooltip(font,Component.translatable("gui.hbm.assembly_machine.select"),x,y);
            else g.renderTooltip(font,recipe.print(),java.util.Optional.empty(),x,y);
        }
        var m=menu.getMachine();m.tanks[0].renderTankInfo(g,x,y,leftPos+80,topPos+18,16,52);if(x>=leftPos+152&&x<leftPos+168&&y>=topPos+18&&y<topPos+80)g.renderTooltip(font,Component.literal(m.getPower()+" / "+m.getMaxPower()+" HE"),x,y);if(x>=leftPos+25&&x<leftPos+43&&y>=topPos+115&&y<topPos+133)g.renderTooltip(font,Component.translatable("gui.hbm.fusion.plasma_ratio",m.plasmaEnergy,m.getRecipe()==null?0:m.getRecipe().ignitionTemp),x,y);
        if(isHovering(61,115,18,18,x,y))g.renderTooltip(font,Component.translatable("gui.hbm.fusion.booster",m.booster,m.maxBooster),x,y);
    }
}
