package com.hbm.inventory.recipes;

import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ModItemTags;
import com.hbm.items.ModItems;
import com.hbm.items.ModToolItems;
import com.hbm.items.machine.ItemScraps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class BlastFurnaceRecipes {
    private BlastFurnaceRecipes() {}

    public record BlastFurnaceRecipe(Object input1, int count1, Object input2, int count2,
                                     ItemStack output, ItemStack byproduct, int duration) {
        public boolean matches(ItemStack first, ItemStack second) {
            return matchesInput(first, input1) && first.getCount() >= count1
                    && matchesInput(second, input2) && second.getCount() >= count2;
        }

        public boolean accepts(ItemStack stack) {
            return matchesInput(stack, input1) || matchesInput(stack, input2);
        }
    }

    public static List<BlastFurnaceRecipe> getRecipes() {
        return Catalog.RECIPES;
    }

    private static class Catalog {
        private static final List<BlastFurnaceRecipe> RECIPES = List.of(
                steel(ModItemTags.INGOTS_IRON, 2, ModItemTags.ANY_SAND, 2, 1, 800),
                steel(ModItemTags.DUSTS_IRON, 2, ModItemTags.ANY_SAND, 2, 1, 800),
                steel(ModItemTags.ORES_IRON, 1, ModItemTags.ANY_SAND, 2, 2, 800),
                steel(ModItemTags.ORES_IRON, 1, ModItems.POWDER_FLUX.get(), 3, 2, 1200),
                steel(Items.RAW_IRON, 1, ModItemTags.ANY_SAND, 2, 1, 800),
                steel(Items.RAW_IRON, 1, ModItems.POWDER_FLUX.get(), 3, 1, 1200),
                recipe(ModItemTags.INGOTS_COPPER, 1, ModItemTags.DUSTS_REDSTONE, 1, ModItems.INGOT_RED_COPPER.get(), 2, 400),
                recipe(ModItemTags.DUSTS_COPPER, 1, ModItemTags.DUSTS_REDSTONE, 1, ModItems.INGOT_RED_COPPER.get(), 2, 400),
                recipe(ModItemTags.INGOTS_COPPER, 1, ModItemTags.INGOTS_REDSTONE, 1, ModItems.INGOT_RED_COPPER.get(), 2, 400),
                recipe(ModItemTags.DUSTS_COPPER, 1, ModItemTags.INGOTS_REDSTONE, 1, ModItems.INGOT_RED_COPPER.get(), 2, 400),
                copperOre(ModItemTags.ORE_COPPER),
                copperOre(Items.RAW_COPPER),
                recipe(ModItems.INGOT_COBALT.get(), 1, ModToolItems.METEORITE_SWORD_HARDENED.get(), 1,
                        ModToolItems.METEORITE_SWORD_ALLOYED.get(), 1, 1200),
                recipe(ModItems.INGOT_COBALT.get(), 1, ModItems.POWDER_METEORITE.get(), 1, ModItems.INGOT_METEORITE.get(), 1, 600),
                recipe(ModItems.INGOT_SATURNITE.get(), 1, ModItems.INGOT_METEORITE.get(), 1, ModItems.INGOT_STARMETAL.get(), 1, 600),
                recipe(ModItemTags.INGOTS_GOLD, 1, ModItems.PLATE_MIXED.get(), 1, ModItems.PLATE_PAA.get(), 1, 600),
                recipe(ModItems.POWDER_ALUMINIUM.get(), 1, Items.CLAY_BALL, 7, ModItems.INGOT_FIREBRICK.get(), 8, 800),
                recipe(ModItems.POWDER_LIMESTONE.get(), 1, Items.CLAY_BALL, 6, ModItems.INGOT_FIREBRICK.get(), 8, 800)
        );
    }

    private static BlastFurnaceRecipe steel(Object iron, int count, Object additive, int output, int slag, int duration) {
        return new BlastFurnaceRecipe(iron, count, additive, 1, new ItemStack(ModItems.INGOT_STEEL.get(), output),
                slag(slag), duration);
    }

    private static BlastFurnaceRecipe copperOre(Object ore) {
        return new BlastFurnaceRecipe(ore, 1, ModItemTags.DUSTS_REDSTONE, 6,
                new ItemStack(ModItems.INGOT_RED_COPPER.get(), 6), slag(1), 1200);
    }

    private static ItemStack slag(int count) {
        return ItemScraps.create(new Mats.MaterialStack(Mats.MAT_SLAG, MaterialShapes.INGOT.q(1))).copyWithCount(count);
    }

    private static BlastFurnaceRecipe recipe(Object first, int count1, Object second, int count2, Item result, int count, int duration) {
        return new BlastFurnaceRecipe(first, count1, second, count2, new ItemStack(result, count), ItemStack.EMPTY, duration);
    }

    public static BlastFurnaceRecipe findRecipe(ItemStack first, ItemStack second) {
        return getRecipes().stream().filter(recipe -> recipe.matches(first, second) || recipe.matches(second, first))
                .findFirst().orElse(null);
    }

    public static List<ResourceLocation> getHiddenRecipes() {
        return List.of(BuiltInRegistries.ITEM.getKey(ModToolItems.METEORITE_SWORD_ALLOYED.get()));
    }

    public static boolean isRecipeHidden(ItemStack output) {
        return output.is(ModToolItems.METEORITE_SWORD_ALLOYED.get());
    }

    @SuppressWarnings("unchecked")
    private static boolean matchesInput(ItemStack input, Object ingredient) {
        if (input.isEmpty()) return false;
        if (ingredient instanceof TagKey<?> tag) return input.is((TagKey<Item>) tag);
        return ingredient instanceof Item item && input.is(item);
    }
}
