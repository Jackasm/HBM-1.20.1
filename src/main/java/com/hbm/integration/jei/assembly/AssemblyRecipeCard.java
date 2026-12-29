package com.hbm.integration.jei.assembly;

import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.ChemicalPlantRecipeView;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class AssemblyRecipeCard {
    private final ChemicalPlantRecipeView view;

    private final List<Component> outputDetails;

    private AssemblyRecipeCard(com.hbm.inventory.recipes.loader.GenericRecipe recipe) {
        this.view = ChemicalPlantRecipeView.of(recipe);
        this.outputDetails = recipe.outputItem != null && recipe.outputItem.length > 0
                && recipe.outputItem[0].possibleMultiOutput() ? List.copyOf(recipe.outputItem[0].getLabel()) : List.of();
    }

    public static List<AssemblyRecipeCard> getRecipes() {
        return AssemblyMachineRecipes.INSTANCE.recipeOrderedList.stream()
                .map(AssemblyRecipeCard::new).toList();
    }

    public ChemicalPlantRecipeView view() {
        return view;
    }

    public void setRecipe(IRecipeLayoutBuilder builder) {
        for (int i = 0; i < view.inputs().size(); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, 8 + 18 * (i % 6), 30 + 18 * (i / 6))
                    .setStandardSlotBackground().addItemStacks(view.inputs().get(i));
        }
        if (!view.outputs().isEmpty()) {
            var slot = builder.addSlot(RecipeIngredientRole.OUTPUT, 147, 39)
                    .setStandardSlotBackground().addItemStacks(view.outputs());
            if (!outputDetails.isEmpty()) slot.addTooltipCallback((view, tooltip) -> tooltip.addAll(outputDetails));
        }
        for (var fluid : view.inputFluids()) addFluid(builder, fluid, RecipeIngredientRole.INPUT, 8);
        for (var fluid : view.outputFluids()) addFluid(builder, fluid, RecipeIngredientRole.OUTPUT, 147);
        if (!view.blueprints().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 115, 77)
                    .setStandardSlotBackground().addItemStacks(view.blueprints());
        }
    }

    private static void addFluid(IRecipeLayoutBuilder builder, FluidStackHBM fluid, RecipeIngredientRole role, int x) {
        builder.addSlot(role, x, 77).setStandardSlotBackground()
                .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(fluid.type, fluid.fill))
                .addTooltipCallback((slot, tooltip) -> tooltip.add(Component.literal(fluid.pressure + " PU")));
    }
}
