package com.hbm.inventory.recipes;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.items.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;

/** Исходные рецепты коксовой установки HBM Oil 2. */
public final class CokerRecipes {
    public record Recipe(int inputAmount, ItemStack output, FluidTypeHBM byproduct, int byproductAmount) {}
    private static final Map<FluidTypeHBM, Recipe> RECIPES = new HashMap<>();
    private CokerRecipes() {}

    public static void register() {
        RECIPES.clear();
        auto(Fluids.HEAVYOIL, Fluids.OIL_COKER);
        auto(Fluids.HEAVYOIL_VACUUM, Fluids.REFORMATE);
        auto(Fluids.COALCREOSOTE, Fluids.NAPHTHA_COKER);
        auto(Fluids.SMEAR, Fluids.OIL_COKER);
        auto(Fluids.HEATINGOIL, Fluids.OIL_COKER);
        auto(Fluids.HEATINGOIL_VACUUM, Fluids.OIL_COKER);
        auto(Fluids.RECLAIMED, Fluids.NAPHTHA_COKER);
        auto(Fluids.NAPHTHA, Fluids.NAPHTHA_COKER);
        auto(Fluids.NAPHTHA_DS, Fluids.NAPHTHA_COKER);
        auto(Fluids.NAPHTHA_CRACK, Fluids.NAPHTHA_COKER);
        auto(Fluids.DIESEL, Fluids.NAPHTHA_COKER);
        auto(Fluids.DIESEL_REFORM, Fluids.NAPHTHA_COKER);
        auto(Fluids.DIESEL_CRACK, Fluids.GAS_COKER);
        auto(Fluids.DIESEL_CRACK_REFORM, Fluids.GAS_COKER);
        auto(Fluids.LIGHTOIL, Fluids.GAS_COKER);
        auto(Fluids.LIGHTOIL_DS, Fluids.GAS_COKER);
        auto(Fluids.LIGHTOIL_CRACK, Fluids.GAS_COKER);
        auto(Fluids.LIGHTOIL_VACUUM, Fluids.GAS_COKER);
        auto(Fluids.BIOFUEL, Fluids.GAS_COKER);
        auto(Fluids.AROMATICS, Fluids.GAS_COKER);
        auto(Fluids.REFORMATE, Fluids.GAS_COKER);
        auto(Fluids.XYLENE, Fluids.GAS_COKER);
        auto(Fluids.FISHOIL, Fluids.MERCURY);
        auto(Fluids.SUNFLOWEROIL, Fluids.GAS_COKER);
        autoWithEnergy(Fluids.WOODOIL, 340_000L, new ItemStack(Items.CHARCOAL), Fluids.GAS_COKER);

        // Специальные рецепты, включая продукцию без жидкого побочного продукта.
        put(Fluids.WATZ, 4_000, new ItemStack(ModItems.INGOT_MUD.get(), 4), null, 0);
        put(Fluids.REDMUD, 450, new ItemStack(Items.IRON_INGOT), Fluids.MERCURY.get(), 50);
        put(Fluids.BITUMEN, 16_000, new ItemStack(ModItems.COKE_PETROLEUM.get()), Fluids.OIL_COKER.get(), 1_600);
        put(Fluids.LUBRICANT, 12_000, new ItemStack(ModItems.COKE_PETROLEUM.get()), Fluids.OIL_COKER.get(), 1_200);
        put(Fluids.CALCIUM_SOLUTION, 125, new ItemStack(ModItems.POWDER_CALCIUM.get()), Fluids.SPENTSTEAM.get(), 100);
        put(Fluids.SOURGAS, 1_000, new ItemStack(ModItems.SULFUR.get()), Fluids.GAS_COKER.get(), 150);
        put(Fluids.SLOP, 1_000, new ItemStack(ModItems.POWDER_LIMESTONE.get()), Fluids.COLLOID.get(), 250);
        put(Fluids.VITRIOL, 4_000, new ItemStack(ModItems.POWDER_IRON.get()), Fluids.SULFURIC_ACID.get(), 500);
    }

    private static void auto(RegistryObject<FluidTypeHBM> input, RegistryObject<FluidTypeHBM> output) {
        autoWithEnergy(input, 820_000L, new ItemStack(ModItems.COKE_PETROLEUM.get()), output);
    }

    private static void autoWithEnergy(RegistryObject<FluidTypeHBM> input, long energy,
            ItemStack output, RegistryObject<FluidTypeHBM> byproduct) {
        FluidTypeHBM type = input.get();
        long flammable = type.hasTrait(FT_Flammable.class)
                ? type.getTrait(FT_Flammable.class).getHeatEnergy() : 0;
        long combustible = type.hasTrait(FT_Combustible.class)
                ? type.getTrait(FT_Combustible.class).getCombustionEnergy() : 0;
        long energyPerBucket = Math.max(flammable, combustible);
        if (energyPerBucket <= 0) return; // У оригинала нет безопасного расчёта без энергии.
        int volume = (int) Math.min(Integer.MAX_VALUE, energy * 1000L / energyPerBucket);
        if (volume > 10_000) volume -= volume % 1000;
        else if (volume > 1_000) volume -= volume % 100;
        else if (volume > 100) volume -= volume % 10;
        put(input, volume, output, byproduct.get(), Math.max(10, volume / 10));
    }

    private static void put(RegistryObject<FluidTypeHBM> input, int volume,
            ItemStack output, FluidTypeHBM byproduct, int byproductAmount) {
        RECIPES.put(input.get(), new Recipe(volume, output, byproduct, byproductAmount));
    }

    public static Recipe getOutput(FluidTypeHBM input) { return RECIPES.get(input); }
    public static Map<FluidTypeHBM, Recipe> getRecipes() { return Map.copyOf(RECIPES); }
}
