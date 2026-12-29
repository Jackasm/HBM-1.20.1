package com.hbm.inventory.recipes;

import com.hbm.config.GeneralConfig;
import com.hbm.items.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.List;

public final class ExposureChamberRecipes {
    private ExposureChamberRecipes() {}

    public record ExposureChamberRecipe(Ingredient particle, Ingredient ingredient, ItemStack output) {
        @Override
        public ItemStack output() {
            return output.copy();
        }
    }

    private static final List<ExposureChamberRecipe> STANDARD_RECIPES = createRecipes(ModItems.INGOT_SCHRABIDATE.get());
    private static final List<ExposureChamberRecipe> EXPENSIVE_RECIPES = createRecipes(ModItems.ITEM_EXPENSIVE_DEGENERATE_MATTER.get());

    private static List<ExposureChamberRecipe> createRecipes(ItemLike dineutroniumInput) {
        return List.of(
                recipe(ModItems.PARTICLE_HIGGS.get(), ModItems.INGOT_URANIUM.get(), ModItems.INGOT_SCHRARANIUM.get()),
                recipe(ModItems.PARTICLE_HIGGS.get(), ModItems.INGOT_U238.get(), ModItems.INGOT_SCHRABIDIUM.get()),
                recipe(ModItems.PARTICLE_DARK.get(), ModItems.INGOT_PLUTONIUM.get(), ModItems.INGOT_EUPHEMIUM.get()),
                recipe(ModItems.PARTICLE_SPARKTICLE.get(), dineutroniumInput, ModItems.INGOT_DINEUTRONIUM.get()));
    }

    private static ExposureChamberRecipe recipe(ItemLike particle, ItemLike ingredient, ItemLike output) {
        return new ExposureChamberRecipe(Ingredient.of(particle), Ingredient.of(ingredient), new ItemStack(output));
    }

    public static List<ExposureChamberRecipe> getRecipes() {
        return GeneralConfig.ENABLE_EXPENSIVE_MODE ? EXPENSIVE_RECIPES : STANDARD_RECIPES;
    }

    public static ExposureChamberRecipe getRecipe(ItemStack particle, ItemStack ingredient) {
        if (particle.isEmpty() || ingredient.isEmpty()) return null;
        for (var recipe : getRecipes()) {
            if (recipe.particle().test(particle) && recipe.ingredient().test(ingredient)) return recipe;
        }
        return null;
    }
}
