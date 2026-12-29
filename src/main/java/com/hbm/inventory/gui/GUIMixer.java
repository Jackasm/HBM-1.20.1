package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMixer;
import com.hbm.inventory.recipes.MixerRecipes;
import com.hbm.tileentity.machine.TileEntityMachineMixer;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.NotNull;

public class GUIMixer extends AbstractContainerScreen<ContainerMixer> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_mixer.png");
    private final TileEntityMachineMixer mixer;
    public GUIMixer(ContainerMixer menu, Inventory inv, Component title) {
        super(menu, inv, title); mixer = menu.getMixer(); imageWidth = 176; imageHeight = 204;
    }
    @Override public void render(@NotNull GuiGraphics g, int x, int y, float partial) {
        renderBackground(g); super.render(g, x, y, partial); renderTooltip(g, x, y);
        mixer.tanks[0].renderTankInfo(g, x, y, leftPos + 52, topPos + 18, 7, 52);
        mixer.tanks[1].renderTankInfo(g, x, y, leftPos + 61, topPos + 18, 7, 52);
        mixer.tanks[2].renderTankInfo(g, x, y, leftPos + 126, topPos + 18, 16, 52);
        if (isHovering(12,18,16,52,x,y)) g.renderTooltip(font, Component.literal(mixer.power + " / " + mixer.getMaxPower() + " HE"),x,y);
        var recipes = MixerRecipes.getOutput(mixer.tanks[2].getTankType());
        if (recipes.length > 1 && isHovering(71,17,12,12,x,y)) {
            var lines = new java.util.ArrayList<Component>();
            lines.add(Component.translatable("gui.hbm.mixer.recipe", mixer.recipeIndex + 1, recipes.length));
            var recipe = mixer.getRecipe();
            if (recipe != null) {
                if (recipe.input1 != null) lines.add(Component.literal(recipe.input1.type.getLocalizedName()));
                if (recipe.input2 != null) lines.add(Component.literal(recipe.input2.type.getLocalizedName()));
                if (recipe.solidInput != null) lines.add(recipe.solidInput.extractForCyclingDisplay(20).getHoverName());
            }
            lines.add(Component.translatable("gui.hbm.mixer.toggle")); g.renderComponentTooltip(font, lines,x,y);
        }
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        if (button == 0 && x >= leftPos+71 && x < leftPos+83 && y >= topPos+17 && y < topPos+29) {
            CompoundTag tag = new CompoundTag(); tag.putBoolean("toggle",true);
            PacketHandler.sendToServer(new NBTControlPacket(tag, mixer.getBlockPos())); return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override protected void renderLabels(@NotNull GuiGraphics g,int x,int y) {
        g.drawString(font,title,108-font.width(title)/2,6,0x404040,false);
        g.drawString(font,playerInventoryTitle,8,imageHeight-94,0x404040,false);
    }
    @Override protected void renderBg(@NotNull GuiGraphics g,float partial,int x,int y) {
        g.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight);
        int power=(int)Math.max(0,Math.min(52,mixer.power*52/mixer.getMaxPower()));
        if(power>0) g.blit(TEXTURE,leftPos+12,topPos+70-power,176,52-power,16,power);
        int progress=(int)Math.min(52,(long)mixer.progress*52/Math.max(1,mixer.processTime));
        if(progress>0) g.blit(TEXTURE,leftPos+71,topPos+31,192,0,progress,44);
        mixer.tanks[0].renderTank(g,leftPos+52,topPos+70,7,52);
        mixer.tanks[1].renderTank(g,leftPos+61,topPos+70,7,52);
        mixer.tanks[2].renderTank(g,leftPos+126,topPos+70,16,52);
    }
}
