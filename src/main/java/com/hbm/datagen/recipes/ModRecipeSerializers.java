package com.hbm.datagen.recipes;

import com.hbm.datagen.recipes.ingredient.*;
import com.hbm.inventory.recipes.RecipeCache;
import com.hbm.inventory.recipes.OutgasserDataRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.RegisterEvent;
import com.hbm.inventory.recipes.RecipeType;
import com.hbm.util.RefStrings;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import static com.hbm.util.ResLocation.ResLocation;

@Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModRecipeSerializers {

    @SubscribeEvent
    public static void registerRecipes(RegisterEvent event) {
        event.register(Registries.RECIPE_SERIALIZER, ResLocation("mass_storage_upgrade"),
                () -> com.hbm.inventory.recipes.MassStorageUpgrade.SERIALIZER);
        event.register(Registries.RECIPE_SERIALIZER, ResLocation("grenade_assembly"),
                () -> com.hbm.inventory.recipes.GrenadeCraftingRecipe.SERIALIZER);
        event.register(Registries.RECIPE_TYPE, OutgasserDataRecipe.ID, () -> OutgasserDataRecipe.TYPE);
        event.register(Registries.RECIPE_SERIALIZER, OutgasserDataRecipe.ID, () -> OutgasserDataRecipe.SERIALIZER);
    }

    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            CraftingHelper.register(ResLocation(RefStrings.MODID, "fluid_container"), FluidContainerIngredient.Serializer.INSTANCE);
            CraftingHelper.register(ResLocation(RefStrings.MODID, "variant"), VariantIngredient.Serializer.INSTANCE);
            CraftingHelper.register(ResLocation(RefStrings.MODID, "fluid_bucket"),
                    FluidBucketIngredient.Serializer.INSTANCE);

            CraftingHelper.register(ResLocation(RefStrings.MODID, "fluid_tank"),
                    FluidTankIngredient.Serializer.INSTANCE);

            CraftingHelper.register(ResLocation(RefStrings.MODID, "any_ash"),
                    AnyAshIngredient.Serializer.INSTANCE);

            CraftingHelper.register(ResLocation(RefStrings.MODID, "scrap_plastic"),
                    ScrapPlasticIngredient.Serializer.INSTANCE);


            // Инициализируем кэш рецептов
            for (RecipeType type : RecipeType.values()) {
                RecipeCache.getDisplayRecipes(type);

            }
        });
    }
}
