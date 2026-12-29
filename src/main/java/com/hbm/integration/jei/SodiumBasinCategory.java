package com.hbm.integration.jei;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.Mats;
import com.hbm.tileentity.network.TileEntityFoundryTank;
import com.hbm.util.RefStrings;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class SodiumBasinCategory implements IRecipeCategory<SodiumBasinCategory.Exchange> {
    public enum Exchange { IMPORT, EXPORT }

    public static final RecipeType<Exchange> TYPE =
            RecipeType.create(RefStrings.MODID, "sodium_basin", Exchange.class);
    private final IDrawable icon;

    public SodiumBasinCategory(IGuiHelper helper) {
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.FOUNDRY_TANK.get()));
    }

    @Override public RecipeType<Exchange> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return ModBlocks.FOUNDRY_TANK.get().getName(); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 166; }
    @Override public int getHeight() { return 64; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Exchange recipe, IFocusGroup focuses) {
        boolean input = recipe == Exchange.IMPORT;
        builder.addSlot(input ? RecipeIngredientRole.INPUT : RecipeIngredientRole.OUTPUT, input ? 36 : 114, 3)
                .addIngredient(FluidColorIngredient.TYPE,
                        FluidColorIngredient.fromFluid(Fluids.SODIUM.get(), TileEntityFoundryTank.SODIUM_MB));
        builder.addSlot(input ? RecipeIngredientRole.OUTPUT : RecipeIngredientRole.INPUT, input ? 114 : 36, 3)
                .addIngredient(MaterialIngredient.TYPE,
                        new MaterialIngredient(Mats.MAT_SODIUM, TileEntityFoundryTank.SODIUM_Q));
    }

    @Override
    public void draw(Exchange recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        boolean input = recipe == Exchange.IMPORT;
        graphics.drawString(font, "→", 79, 7, 0x404040, false);
        String liquid = TileEntityFoundryTank.SODIUM_MB + " mB";
        String melt = TileEntityFoundryTank.SODIUM_Q + " q";
        graphics.drawString(font, liquid, (input ? 44 : 122) - font.width(liquid) / 2, 22, 0x404040, false);
        graphics.drawString(font, melt, (input ? 122 : 44) - font.width(melt) / 2, 22, 0x404040, false);
        Component port = Component.translatable(input ? "foundry.sodium.input" : "foundry.sodium.output");
        Component power = Component.translatable(input ? "foundry.sodium.powered" : "foundry.sodium.unpowered");
        graphics.drawString(font, port, (getWidth() - font.width(port)) / 2, 37, 0x404040, false);
        graphics.drawString(font, power, (getWidth() - font.width(power)) / 2, 49, 0x404040, false);
    }
}
