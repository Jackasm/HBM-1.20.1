package com.hbm.integration.jei.chemicalplant;

import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.recipes.ChemicalPlantRecipeView;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.network.chat.Component;
import java.util.List;

/** Все альтернативы тегов, количества и давление берутся из снимка исполняемого рецепта. */
public record ChemicalPlantRecipeWrapper(ChemicalPlantRecipeView view) {
    public void setRecipe(IRecipeLayoutBuilder builder, IFocusGroup focuses) {
        for (int i = 0; i < view.inputs().size(); i++)
            builder.addSlot(RecipeIngredientRole.INPUT, 8 + 18 * i, 30)
                    .setStandardSlotBackground().addItemStacks(view.inputs().get(i));
        for (int i = 0; i < view.outputSlots().size(); i++) {
            var output = view.outputSlots().get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 116 + 18 * i, 30)
                    .setStandardSlotBackground().addItemStacks(output.options())
                    .addTooltipCallback((slot, tooltip) -> tooltip.addAll(output.details()));
        }
        fluids(builder, view.inputFluids(), RecipeIngredientRole.INPUT, 8);
        fluids(builder, view.outputFluids(), RecipeIngredientRole.OUTPUT, 116);
        if (!view.blueprints().isEmpty()) builder.addSlot(RecipeIngredientRole.CATALYST, 80, 76)
                .setStandardSlotBackground().addItemStacks(view.blueprints());
    }

    private static void fluids(IRecipeLayoutBuilder builder, List<FluidStackHBM> fluids,
                               RecipeIngredientRole role, int x) {
        for (int i = 0; i < fluids.size(); i++) {
            FluidStackHBM fluid = fluids.get(i);
            builder.addSlot(role, x + 18 * i, 54).setStandardSlotBackground()
                    .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(fluid.type, fluid.fill))
                    .addTooltipCallback((slot, tooltip) -> tooltip.add(Component.literal(fluid.pressure + " PU")));
        }
    }
}
