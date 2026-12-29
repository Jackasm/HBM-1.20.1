package com.hbm.integration.jei.BlastFurnace;

import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.recipes.BlastFurnaceRecipes;
import com.hbm.items.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class BlastFurnaceRecipeHandler {
    private BlastFurnaceRecipeHandler() {}

    public static List<HBMRecipeWrapper> getRecipes() {
        List<HBMRecipeWrapper> cards = new ArrayList<>();
        var fuels = List.of(new ItemStack(Items.COAL), new ItemStack(Items.CHARCOAL),
                new ItemStack(Items.COAL_BLOCK), new ItemStack(ModItems.COKE_COAL.get()));
        for (var recipe : BlastFurnaceRecipes.getRecipes()) {
            if (BlastFurnaceRecipes.isRecipeHidden(recipe.output())) continue;
            var first = ingredients(recipe.input1(), recipe.count1());
            var second = ingredients(recipe.input2(), recipe.count2());
            if (!first.isEmpty() && !second.isEmpty()) cards.add(new BlastFurnaceRecipeWrapper(first, second, fuels, recipe));
        }
        return cards;
    }

    @SuppressWarnings("unchecked")
    private static List<ItemStack> ingredients(Object input, int count) {
        if (input instanceof Item item) return List.of(new ItemStack(item, count));
        if (input instanceof TagKey<?> tag) {
            List<ItemStack> stacks = new ArrayList<>();
            for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty((TagKey<Item>) tag)) {
                stacks.add(new ItemStack(holder.value(), count));
            }
            return stacks;
        }
        return List.of();
    }
}
