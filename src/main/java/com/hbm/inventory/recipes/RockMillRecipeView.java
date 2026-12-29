package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.machine.ItemBlueprints;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Карточка камнедробилки с группами альтернативных, а не одновременных выходов. */
public record RockMillRecipeView(String id, String name, List<List<ItemStack>> inputs,
        List<Output> outputs, List<FluidStackHBM> inputFluids, List<FluidStackHBM> outputFluids,
        List<ItemStack> blueprints, int duration, long power) {
    public record Output(List<ItemStack> stacks, boolean random, List<Component> details) {}

    public static RockMillRecipeView of(GenericRecipe recipe) {
        List<List<ItemStack>> inputs = new ArrayList<>();
        if (recipe.inputItem != null) for (var input : recipe.inputItem) {
            inputs.add(input.extractForNEI().stream().filter(stack -> !stack.isEmpty())
                    .map(stack -> stack.copyWithCount(input.getStackSize())).toList());
        }
        List<Output> outputs = new ArrayList<>();
        if (recipe.outputItem != null) for (var output : recipe.outputItem) {
            var possibilities = Arrays.stream(output.getAllPossibilities()).filter(stack -> !stack.isEmpty())
                    .map(ItemStack::copy).toList();
            boolean random = output.possibleMultiOutput()
                    || output instanceof GenericRecipes.ChanceOutput chance && chance.chance < 1F
                    || output instanceof GenericRecipes.ChanceOutputMulti;
            outputs.add(new Output(possibilities, random, random ? List.copyOf(output.getLabel()) : List.of()));
        }
        List<ItemStack> blueprints = new ArrayList<>();
        if (recipe.getPools() != null) for (String pool : recipe.getPools()) {
            blueprints.add(ItemBlueprints.make(pool));
        }
        return new RockMillRecipeView(recipe.getInternalName(), recipe.getLocalizedName(), List.copyOf(inputs),
                List.copyOf(outputs), fluids(recipe.inputFluid), fluids(recipe.outputFluid),
                List.copyOf(blueprints), recipe.duration, recipe.power);
    }

    private static List<FluidStackHBM> fluids(FluidStackHBM[] fluids) {
        return fluids == null ? List.of() : Arrays.stream(fluids).map(FluidStackHBM::copy).toList();
    }
}
