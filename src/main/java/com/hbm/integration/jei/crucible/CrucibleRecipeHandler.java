package com.hbm.integration.jei.crucible;

import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.integration.jei.MaterialIngredient;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.inventory.recipes.CrucibleRecipes.CrucibleRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.util.*;

public class CrucibleRecipeHandler {

    private record SmeltOutput(NTMMaterial material, int amount) {}

    public static List<HBMRecipeWrapper> getRecipes() {
        List<HBMRecipeWrapper> recipes = new ArrayList<>();

        // 1. Рецепты сплавов
        for (CrucibleRecipe recipe : CrucibleRecipes.recipes) {
            List<MaterialIngredient> inputs = new ArrayList<>();
            for (MaterialStack stack : recipe.input) {
                inputs.add(new MaterialIngredient(stack.material, stack.amount));
            }

            List<MaterialIngredient> outputs = new ArrayList<>();
            for (MaterialStack stack : recipe.output) {
                outputs.add(new MaterialIngredient(stack.material, stack.amount));
            }

            recipes.add(new CrucibleRecipeWrapper(inputs, outputs));
        }

        Map<List<SmeltOutput>, List<ItemStack>> groups = new LinkedHashMap<>();
        Set<ComparableStack> candidates = new LinkedHashSet<>();
        BuiltInRegistries.ITEM.forEach(item -> candidates.add(new ComparableStack(item)));
        candidates.addAll(Mats.materialEntries.keySet());
        for (BedrockOreType type : BedrockOreType.values()) {
            for (var output : type.outputs()) {
                candidates.add(new ComparableStack(ItemBedrockOreNew.extract(output, 1.0)).makeSingular());
            }
        }

        for (ComparableStack candidate : candidates) {
            ItemStack stack = candidate.toStack();
            List<SmeltOutput> outputs = Mats.getSmeltingMaterialsFromItem(stack).stream()
                    .map(result -> new SmeltOutput(result.material, result.amount))
                    .toList();
            if (!outputs.isEmpty()) {
                groups.computeIfAbsent(outputs, key -> new ArrayList<>()).add(stack);
            }
        }

        groups.forEach((outputs, inputs) -> recipes.add(new CrucibleSmeltingWrapper(inputs, outputs.stream()
                .map(output -> new MaterialIngredient(output.material(), output.amount()))
                .toList())));

        return recipes;
    }
}