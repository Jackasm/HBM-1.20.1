package com.hbm.datagen.recipes;

import com.hbm.items.ModItems;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Item;

import java.util.function.Consumer;
import java.util.function.Function;

/** Рецепты устройств исследовательского реактора Mk2 для верстака. */
public final class PileRecipes {
    private PileRecipes() {}

    public static void generate(Consumer<FinishedRecipe> writer,
                                Function<Item, InventoryChangeTrigger.TriggerInstance> has) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PILE_MK2_LOADER.get())
                .pattern(" A ").pattern("CBS")
                .define('A', ModItems.PLATE_ALUMINIUM.get())
                .define('C', ModItems.PLATE_CAST_STEEL.get())
                .define('B', ModItems.INGOT_BORON.get())
                .define('S', ModItems.SHELL_STEEL.get())
                .unlockedBy("has_boron", has.apply(ModItems.INGOT_BORON.get()))
                .save(writer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PILE_MK2_VENT.get())
                .pattern(" M ").pattern("ACA").pattern(" S ")
                .define('M', ModItems.MOTOR.get())
                .define('A', ModItems.PLATE_ALUMINIUM.get())
                .define('C', ModItems.SHELL_COPPER.get())
                .define('S', ModItems.PLATE_CAST_STEEL.get())
                .unlockedBy("has_motor", has.apply(ModItems.MOTOR.get()))
                .save(writer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PILE_MK2_CONTROL.get())
                .pattern(" B ").pattern("SBS").pattern("SBS")
                .define('B', ModItems.INGOT_BORON.get())
                .define('S', ModItems.PLATE_STEEL.get())
                .unlockedBy("has_boron", has.apply(ModItems.INGOT_BORON.get()))
                .save(writer);
    }
}
