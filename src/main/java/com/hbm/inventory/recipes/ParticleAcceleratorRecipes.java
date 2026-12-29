package com.hbm.inventory.recipes;

import com.hbm.items.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.List;

/** Collision table for the modular particle accelerator, separate from the cyclotron. */
public final class ParticleAcceleratorRecipes {
    private ParticleAcceleratorRecipes() {}

    public record Recipe(Ingredient input1, Ingredient input2, int momentum,
                         ItemStack output1, ItemStack output2) {
        public Recipe {
            output1 = output1.copy();
            output2 = output2.copy();
        }

        public boolean matches(ItemStack first, ItemStack second) {
            return !first.isEmpty() && !second.isEmpty()
                    && ((input1.test(first) && input2.test(second))
                    || (input1.test(second) && input2.test(first)));
        }

        @Override public ItemStack output1() { return output1.copy(); }
        @Override public ItemStack output2() { return output2.copy(); }
    }

    // Lazy initialization: registry objects must be resolved after item registration.
    private static class Defaults {
        private static final List<Recipe> RECIPES = List.of(
            recipe(ModItems.PARTICLE_HYDROGEN.get(), ModItems.PARTICLE_COPPER.get(), 300, ModItems.PARTICLE_AMAT.get()),
            recipe(ModItems.PARTICLE_AMAT.get(), ModItems.PARTICLE_AMAT.get(), 400, ModItems.PARTICLE_ASCHRAB.get()),
            recipe(ModItems.PARTICLE_ASCHRAB.get(), ModItems.PARTICLE_ASCHRAB.get(), 10000, ModItems.PARTICLE_DARK.get()),
            recipe(ModItems.PARTICLE_HYDROGEN.get(), ModItems.PARTICLE_AMAT.get(), 2500, ModItems.PARTICLE_MUON.get()),
            recipe(ModItems.PARTICLE_HYDROGEN.get(), ModItems.PARTICLE_LEAD.get(), 6500, ModItems.PARTICLE_HIGGS.get()),
            recipe(ModItems.PARTICLE_MUON.get(), ModItems.PARTICLE_HIGGS.get(), 5000, ModItems.PARTICLE_TACHYON.get()),
            recipe(ModItems.PARTICLE_MUON.get(), ModItems.PARTICLE_DARK.get(), 12500, ModItems.PARTICLE_STRANGE.get()),
            recipe(ModItems.PARTICLE_STRANGE.get(), ModItems.POWDER_MAGIC.get(), 12500,
                    ModItems.PARTICLE_SPARKTICLE.get(), ModItems.DUST.get()),
            recipe(ModItems.PARTICLE_COPPER.get(), ModItems.BILLET_U238.get(), 10000,
                    ModItems.SINGULARITY.get(), ModItems.NUCLEAR_WASTE_TINY.get()),
            recipe(ModItems.PARTICLE_SPARKTICLE.get(), ModItems.PARTICLE_HIGGS.get(), 70000, ModItems.PARTICLE_DIGAMMA.get()),
            recipe(ModItems.ITEM_EXPENSIVE_GOLD_DUST.get(), ModItems.INGOT_SCHRABIDATE.get(),
                    10000, ModItems.ITEM_EXPENSIVE_DEGENERATE_MATTER.get()),
            recipe(Items.CHICKEN, Items.CHICKEN, 100, ModItems.NUGGET.get(), ModItems.NUGGET.get())
        );
    }

    private static Recipe recipe(Item first, Item second, int momentum, Item output) {
        return new Recipe(Ingredient.of(first), Ingredient.of(second), momentum,
                new ItemStack(output), ItemStack.EMPTY);
    }

    private static Recipe recipe(Item first, Item second, int momentum, Item output, Item extra) {
        return new Recipe(Ingredient.of(first), Ingredient.of(second), momentum,
                new ItemStack(output), new ItemStack(extra));
    }

    public static List<Recipe> getAllRecipes() {
        return Defaults.RECIPES;
    }

    /** Momentum validation is separate so the detector can distinguish insufficient momentum. */
    public static Recipe getOutput(ItemStack first, ItemStack second) {
        for (Recipe recipe : getAllRecipes()) {
            if (recipe.matches(first, second)) return recipe;
        }
        return null;
    }
}
