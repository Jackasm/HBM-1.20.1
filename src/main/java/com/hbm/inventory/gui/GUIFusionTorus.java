package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFusionTorus;
import com.hbm.inventory.recipes.FusionRecipes;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import com.hbm.render.util.Needle;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Временное функциональное меню для проверки серверной части. */
public class GUIFusionTorus extends AbstractContainerScreen<ContainerFusionTorus> {
    private static final net.minecraft.resources.ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/reactors/gui_fusion_torus.png");
    private static final int[] TANK_X = {188,206,44,62,80,152};
    private static final int[] TANK_BOTTOM = {98,98,70,70,70,70};
    private ChemicalPlantRecipeSelector selector;

    public GUIFusionTorus(ContainerFusionTorus menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 230;
        imageHeight = 244;
        inventoryLabelX = 35;
        inventoryLabelY = 150;
    }

    @Override protected void init() {
        super.init();
        if (selector != null) selector.init(minecraft, width, height);
    }

    private void openSelector() {
        var torus = menu.getMachine();
        String pool = com.hbm.items.machine.ItemBlueprints.grabPool(menu.getSlot(1).getItem());
        selector = new ChemicalPlantRecipeSelector(new java.util.ArrayList<com.hbm.inventory.recipes.loader.GenericRecipe>(FusionRecipes.INSTANCE.recipeOrderedList),
                torus.fusionModule.selected(), pool, true, chosen -> {
            selector = null;
            if (minecraft == null || minecraft.gameMode == null || chosen.equals(torus.fusionModule.selected())) return;
            if (chosen.isEmpty()) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0); return; }
            var recipes = FusionRecipes.INSTANCE.recipeOrderedList;
            for (int i = 0; i < recipes.size(); i++) {
                if (recipes.get(i).getInternalName().equals(chosen)) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i + 1);
                    break;
                }
            }
        });
        selector.init(minecraft, width, height);
    }

    @Override protected void containerTick() { super.containerTick(); if (selector != null) selector.tick(); }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (selector != null) return selector.mouseClicked(x, y, button);
        if (button == 0 && isHovering(43, 80, 18, 18, x, y)) { openSelector(); return true; }
        return super.mouseClicked(x, y, button);
    }
    @Override public boolean mouseReleased(double x, double y, int button) {
        return selector != null ? selector.mouseReleased(x,y,button) : super.mouseReleased(x,y,button);
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy) {
        return selector != null ? selector.mouseDragged(x,y,button,dx,dy) : super.mouseDragged(x,y,button,dx,dy);
    }
    @Override public boolean mouseScrolled(double x,double y,double delta) {
        return selector != null ? selector.mouseScrolled(x,y,delta) : super.mouseScrolled(x,y,delta);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers) {
        return selector != null ? selector.keyPressed(key,scan,modifiers) : super.keyPressed(key,scan,modifiers);
    }
    @Override public boolean charTyped(char character,int modifiers) {
        return selector != null ? selector.charTyped(character,modifiers) : super.charTyped(character,modifiers);
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        var torus = menu.getMachine();
        int power = (int)(62*Math.max(0D,Math.min(1D,(double)torus.power/Math.max(1L,torus.getMaxPower()))));
        if(power>0)graphics.blit(TEXTURE,leftPos+8,topPos+80-power,230,62-power,16,power);
        var tanks=torus.getAllTanks();
        for(int i=0;i<tanks.length;i++)
            tanks[i].renderTank(graphics,leftPos+TANK_X[i],topPos+TANK_BOTTOM[i],16,52);
        int progress=(int)(70*Math.max(0D,Math.min(1D,torus.fusionModule.progress())));
        int bonus=(int)(70*Math.max(0D,Math.min(1D,torus.fusionModule.bonus())));
        if(progress>0)graphics.blit(TEXTURE,leftPos+98,topPos+81,0,244,progress,6);
        if(bonus>0)graphics.blit(TEXTURE,leftPos+98,topPos+91,0,250,bonus,6);
        var recipe=torus.fusionModule.recipe();
        if(recipe==null) graphics.renderFakeItem(new net.minecraft.world.item.ItemStack(com.hbm.items.ModItems.BLUEPRINT_FOLDER.get()),leftPos+44,topPos+81);
        else ChemicalPlantRecipeSelector.renderRecipeIcon(graphics,recipe,leftPos+44,topPos+81);
        if(recipe!=null&&torus.power>=recipe.power)graphics.blit(TEXTURE,leftPos+160,topPos+115,246,14,8,8);
        if(torus.isCool())graphics.blit(TEXTURE,leftPos+170,topPos+115,246,14,8,8);
        if(torus.didProcess)graphics.blit(TEXTURE,leftPos+180,topPos+115,246,14,8,8);
        Needle.draw(graphics,leftPos+52,topPos+124,recipe==null?0:Needle.ratio(torus.klystronEnergy,recipe.ignitionTemp*1.5D));
        Needle.draw(graphics,leftPos+88,topPos+124,recipe==null?0:Needle.ratio(torus.plasmaEnergy,recipe.outputTemp));
        Needle.draw(graphics,leftPos+124,topPos+124,torus.fuelConsumption);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font,title,Math.max(0,106-font.width(title)/2),6,0x404040,false);
        graphics.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0x404040,false);
        var torus = menu.getMachine();
        graphics.drawString(font,(int)torus.temperature+" K",188,22,0x333333,false);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (selector != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(0,0,400);
            selector.render(graphics,mouseX,mouseY,partialTick);
            graphics.pose().popPose();
            return;
        }
        renderTooltip(graphics, mouseX, mouseY);
        if(isHovering(43,80,18,18,mouseX,mouseY)) {
            var recipe=menu.getMachine().fusionModule.recipe();
            if(recipe==null) graphics.renderTooltip(font,Component.translatable("gui.hbm.assembly_machine.select"),mouseX,mouseY);
            else graphics.renderTooltip(font,recipe.print(),java.util.Optional.empty(),mouseX,mouseY);
        }
        var torus = menu.getMachine();
        if(mouseX>=leftPos+8&&mouseX<leftPos+24&&mouseY>=topPos+18&&mouseY<topPos+80)
            graphics.renderTooltip(font,Component.literal(torus.power+" / "+torus.getMaxPower()+" HE"),mouseX,mouseY);
        var active = torus.fusionModule.recipe();
        if (isHovering(43,115,18,18,mouseX,mouseY))
            graphics.renderTooltip(font,Component.translatable("gui.hbm.fusion.ignition",torus.klystronEnergy,active==null?0:active.ignitionTemp),mouseX,mouseY);
        if (isHovering(79,115,18,18,mouseX,mouseY))
            graphics.renderTooltip(font,Component.translatable("gui.hbm.fusion.plasma_ratio",torus.plasmaEnergy,active==null?0:active.outputTemp),mouseX,mouseY);
        if (isHovering(115,115,18,18,mouseX,mouseY)) {
            var lines = new java.util.ArrayList<Component>();
            lines.add(Component.translatable("gui.hbm.fusion.fuel_usage",Math.round(torus.fuelConsumption*100)));
            if(active!=null)for(var fuel:active.inputFluid)
                lines.add(Component.literal((int)Math.ceil(fuel.fill*torus.fuelConsumption)+" mB/t "+fuel.type.getLocalizedName()));
            graphics.renderComponentTooltip(font,lines,mouseX,mouseY);
        }
        var tanks = torus.getAllTanks();
        for (int i = 0; i < tanks.length; i++)
            tanks[i].renderTankInfo(graphics, mouseX, mouseY, leftPos + TANK_X[i], topPos + TANK_BOTTOM[i] - 52, 16, 52);
    }
}
