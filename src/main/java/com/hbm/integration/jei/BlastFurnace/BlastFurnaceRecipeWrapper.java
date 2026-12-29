package com.hbm.integration.jei.BlastFurnace;

import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.recipes.BlastFurnaceRecipes.BlastFurnaceRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record BlastFurnaceRecipeWrapper(List<ItemStack> input1, List<ItemStack> input2,
                                        List<ItemStack> fuels, BlastFurnaceRecipe recipe) implements HBMRecipeWrapper {
    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 80, 81).addItemStacks(fuels);
        builder.addSlot(RecipeIngredientRole.INPUT, 80, 27).addItemStacks(input1);
        builder.addSlot(RecipeIngredientRole.INPUT, 80, 45).addItemStacks(input2);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 134, 72).addItemStack(recipe.output());
        if (!recipe.byproduct().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 134, 90).addItemStack(recipe.byproduct());
        }
    }
}
