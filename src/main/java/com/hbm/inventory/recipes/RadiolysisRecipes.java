package com.hbm.inventory.recipes;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import java.util.HashMap;
import java.util.Map;

public final class RadiolysisRecipes {
    private RadiolysisRecipes() {}

    public static CrackingRecipes.CrackingRecipe getRadiolysis(FluidTypeHBM input) {
        if (input == Fluids.WATER.get()) {
            return new CrackingRecipes.CrackingRecipe(Fluids.PEROXIDE.get(), 80, Fluids.HYDROGEN.get(), 20);
        }
        return CrackingRecipes.getCracking(input);
    }

    public static Map<FluidTypeHBM, CrackingRecipes.CrackingRecipe> getRecipes() {
        Map<FluidTypeHBM, CrackingRecipes.CrackingRecipe> recipes = new HashMap<>(CrackingRecipes.recipes);
        recipes.put(Fluids.WATER.get(), getRadiolysis(Fluids.WATER.get()));
        return recipes;
    }
}
