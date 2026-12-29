package com.hbm.integration.jei.solidifier;
import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.recipes.SolidificationRecipes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import java.util.List;

public final class SolidifierRecipeHandler {
    public static List<HBMRecipeWrapper> getRecipes() {
        return SolidificationRecipes.getRecipes().entrySet().stream()
                .<HBMRecipeWrapper>map(entry -> (builder, focuses) -> {
                    builder.addSlot(RecipeIngredientRole.INPUT, 11, 56)
                            .addIngredient(FluidColorIngredient.TYPE,
                                    FluidColorIngredient.fromFluid(entry.getKey(), entry.getValue().amount()));
                    builder.addSlot(RecipeIngredientRole.OUTPUT, 47, 29)
                            .addItemStack(entry.getValue().output().copy());
                }).toList();
    }
}
