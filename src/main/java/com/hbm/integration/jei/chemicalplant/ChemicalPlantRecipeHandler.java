package com.hbm.integration.jei.chemicalplant;

import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.ChemicalPlantRecipeView;
import java.util.List;

public final class ChemicalPlantRecipeHandler {
    private ChemicalPlantRecipeHandler() { }
    public static List<ChemicalPlantRecipeWrapper> getRecipes() {
        return ChemicalPlantRecipes.INSTANCE.recipeOrderedList.stream()
                .map(ChemicalPlantRecipeView::of).map(ChemicalPlantRecipeWrapper::new).toList();
    }
}
