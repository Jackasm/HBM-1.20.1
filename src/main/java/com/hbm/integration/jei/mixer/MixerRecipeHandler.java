package com.hbm.integration.jei.mixer;
import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.recipes.MixerRecipes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import com.hbm.integration.jei.FluidColorIngredient.TankRenderer;
import java.util.*;
public final class MixerRecipeHandler {
    public static List<HBMRecipeWrapper> getRecipes() {
        List<HBMRecipeWrapper> result = new ArrayList<>();
        MixerRecipes.getRecipes().forEach((fluid, recipes) -> {
            for (var r : recipes) result.add((builder, focuses) -> {
                if(r.input1 != null) builder.addSlot(RecipeIngredientRole.INPUT,4,2).setCustomRenderer(FluidColorIngredient.TYPE,new TankRenderer(7, 52, 16_000)).addIngredient(FluidColorIngredient.TYPE,FluidColorIngredient.fromFluid(r.input1.type,r.input1.fill));
                if(r.input2 != null) builder.addSlot(RecipeIngredientRole.INPUT,13,2).setCustomRenderer(FluidColorIngredient.TYPE,new TankRenderer(7, 52, 16_000)).addIngredient(FluidColorIngredient.TYPE,FluidColorIngredient.fromFluid(r.input2.type,r.input2.fill));
                if(r.solidInput != null) builder.addSlot(RecipeIngredientRole.INPUT,4,56).addItemStacks(r.solidInput.extractForNEI());
                builder.addSlot(RecipeIngredientRole.OUTPUT,78,2).setCustomRenderer(FluidColorIngredient.TYPE,new TankRenderer(16, 52, 24_000)).addIngredient(FluidColorIngredient.TYPE,FluidColorIngredient.fromFluid(fluid,r.output));
            });
        });
        return result;
    }
}
