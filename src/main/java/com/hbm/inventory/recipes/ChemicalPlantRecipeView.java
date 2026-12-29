package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

/** Снимок каталога для просмотра: не меняет производственный рецепт и не зависит от клиента/JEI. */
public record ChemicalPlantRecipeView(String id, String name, List<List<ItemStack>> inputs,
        List<Output> outputSlots, List<FluidStackHBM> inputFluids, List<FluidStackHBM> outputFluids,
        List<ItemStack> blueprints, int duration, long power) {
    public record Output(List<ItemStack> options, List<Component> details) {}

    public List<ItemStack> outputs() {
        return outputSlots.stream().flatMap(output -> output.options().stream()).toList();
    }

    public static ChemicalPlantRecipeView of(GenericRecipe recipe) {
        List<List<ItemStack>> inputs = new ArrayList<>();
        if (recipe.inputItem != null) for (var input : recipe.inputItem) {
            inputs.add(input.extractForNEI().stream().filter(s -> !s.isEmpty()).map(s -> {
                ItemStack copy = s.copy();
                copy.setCount(input.getStackSize());
                return copy;
            }).toList());
        }
        List<Output> outputs = new ArrayList<>();
        if (recipe.outputItem != null) for (var output : recipe.outputItem) {
            var options = java.util.Arrays.stream(output.getAllPossibilities()).map(ItemStack::copy).toList();
            outputs.add(new Output(options, output.possibleMultiOutput() ? List.copyOf(output.getLabel()) : List.of()));
        }
        List<ItemStack> blueprints = new ArrayList<>();
        if (recipe.getPools() != null) for (String pool : recipe.getPools())
            blueprints.add(ItemBlueprints.make(pool));
        return new ChemicalPlantRecipeView(recipe.getInternalName(), recipe.getLocalizedName(),
                List.copyOf(inputs), List.copyOf(outputs), fluids(recipe.inputFluid), fluids(recipe.outputFluid),
                List.copyOf(blueprints), recipe.duration, recipe.power);
    }

    private static List<FluidStackHBM> fluids(FluidStackHBM[] fluids) {
        if (fluids == null) return List.of();
        return java.util.Arrays.stream(fluids).map(FluidStackHBM::copy).toList();
    }
}
