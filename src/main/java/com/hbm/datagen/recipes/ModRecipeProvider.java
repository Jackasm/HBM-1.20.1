package com.hbm.datagen.recipes;

import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;

import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {


    public ModRecipeProvider(PackOutput pOutput) {
        super(pOutput);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> pWriter) {
        SmeltingRecipes.generateSmeltingRecipes(pWriter, RecipeProvider::has);
        WeaponRecipes.generateWeaponRecipes(pWriter, RecipeProvider::has);
        ArmorRecipes.generateArmorRecipes(pWriter, RecipeProvider::has);
        ConsumableRecipes.generateConsumableRecipes(pWriter, RecipeProvider::has);
        PowderRecipes.generatePowderRecipes(pWriter, RecipeProvider::has);
        MineralRecipes.generateMineralRecipes(pWriter, RecipeProvider::has);
        ToolRecipes.generateToolRecipes(pWriter, RecipeProvider::has);
        WorkbenchRecipes.generateWorkbenchRecipes(pWriter, RecipeProvider::has);
        WorkbenchWaveOneRecipes.generate(pWriter, RecipeProvider::has);
        RodRecipes.generateRodRecipes(pWriter, RecipeProvider::has);
        PileRecipes.generate(pWriter, RecipeProvider::has);
    }




    protected static InventoryChangeTrigger.TriggerInstance hasTag(TagKey<Item> tag) {
        var optional = BuiltInRegistries.ITEM.getTag(tag);
        if (optional.isEmpty()) {
            return InventoryChangeTrigger.TriggerInstance.hasItems(Items.OAK_PLANKS);
        }
        var named = optional.get();

        Item[] items = named.stream()
                .map(Holder::value)
                .toArray(Item[]::new);
        return InventoryChangeTrigger.TriggerInstance.hasItems(items);
    }
}