package com.hbm.integration.jei;

import com.hbm.datagen.recipes.ingredient.VariantIngredient;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemGrenadeUniversal;
import com.hbm.util.ResLocation;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.List;

final class GrenadeRecipeDisplay {
    private GrenadeRecipeDisplay() {}

    static List<CraftingRecipe> recipes() {
        return ItemGrenadeUniversal.combinations().stream().<CraftingRecipe>map(parts -> {
            var inputs = NonNullList.<Ingredient>create();
            inputs.add(new VariantIngredient(ModItems.GRENADE_SHELL.get(), parts.shell().ordinal()));
            inputs.add(new VariantIngredient(ModItems.GRENADE_FILLING.get(), parts.filling().ordinal()));
            inputs.add(new VariantIngredient(ModItems.GRENADE_FUZE.get(), parts.fuze().ordinal()));
            int extra = parts.extra() == null ? -1 : parts.extra().ordinal();
            if (extra >= 0) inputs.add(new VariantIngredient(ModItems.GRENADE_EXTRA.get(), extra));
            var id = ResLocation.ResLocation("grenade/display/" + parts.shell().ordinal() + "/"
                    + parts.filling().ordinal() + "/" + parts.fuze().ordinal() + "/" + (extra + 1));
            return new ShapelessRecipe(id, "", CraftingBookCategory.EQUIPMENT, parts.stack(), inputs);
        }).toList();
    }
}
