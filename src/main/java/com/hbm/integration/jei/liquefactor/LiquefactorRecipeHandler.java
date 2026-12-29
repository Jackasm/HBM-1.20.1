package com.hbm.integration.jei.liquefactor;

import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.recipes.LiquefactionRecipes;
import com.hbm.tileentity.machine.oil.TileEntityMachineLiquefactor;
import mezz.jei.api.recipe.RecipeIngredientRole;
import java.util.List;

public final class LiquefactorRecipeHandler {
    private static final FluidColorIngredient.TankRenderer TANK =
            new FluidColorIngredient.TankRenderer(16, 52, TileEntityMachineLiquefactor.TANK_CAPACITY);

    public static List<HBMRecipeWrapper> getRecipes() {
        return LiquefactionRecipes.getDisplayRecipes().stream()
                .filter(recipe -> recipe.output() != null && recipe.output().fill() > 0)
                .<HBMRecipeWrapper>map(recipe -> (builder, focuses) -> {
                    builder.addSlot(RecipeIngredientRole.INPUT, 11, 38).addItemStacks(recipe.inputs());
                    builder.addSlot(RecipeIngredientRole.OUTPUT, 47, 20)
                            .setCustomRenderer(FluidColorIngredient.TYPE, TANK)
                            .addIngredient(FluidColorIngredient.TYPE,
                                    FluidColorIngredient.fromFluid(recipe.output().type(), recipe.output().fill()));
                }).toList();
    }
}
