package com.hbm.inventory.recipes;

import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreGrade;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.hbm.items.ModItems;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.HBMEnums;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import java.util.List;
import java.util.function.Supplier;

import java.util.EnumMap;
import java.util.Map;

/**
 * Pyro Oven recipe definitions. The five roasting transformations apply to all
 * six bedrock ore types (30 recipes), preserving the original 10-tick duration
 * and 50 mB vitriol output.
 */
public final class PyroOvenRecipes {
    public static final int ROASTING_DURATION = 10;
    public static final int ROASTING_VITRIOL = 50;

    private static final Map<BedrockOreGrade, BedrockOreGrade> ROASTING =
            new EnumMap<>(BedrockOreGrade.class);

    static {
        ROASTING.put(BedrockOreGrade.BASE, BedrockOreGrade.BASE_ROASTED);
        ROASTING.put(BedrockOreGrade.PRIMARY, BedrockOreGrade.PRIMARY_ROASTED);
        ROASTING.put(BedrockOreGrade.SULFURIC_BYPRODUCT, BedrockOreGrade.SULFURIC_ROASTED);
        ROASTING.put(BedrockOreGrade.SOLVENT_BYPRODUCT, BedrockOreGrade.SOLVENT_ROASTED);
        ROASTING.put(BedrockOreGrade.RAD_BYPRODUCT, BedrockOreGrade.RAD_ROASTED);
    }

    /** Same flammable fluid whitelist as the original Pyro Oven. */
    private static final List<Supplier<FluidTypeHBM>> SOLID_FUEL_INPUTS = List.of(
            Fluids.SMEAR,
            Fluids.HEATINGOIL,
            Fluids.HEATINGOIL_VACUUM,
            Fluids.RECLAIMED,
            Fluids.PETROIL,
            Fluids.NAPHTHA,
            Fluids.NAPHTHA_CRACK,
            Fluids.DIESEL,
            Fluids.DIESEL_REFORM,
            Fluids.DIESEL_CRACK,
            Fluids.DIESEL_CRACK_REFORM,
            Fluids.LIGHTOIL,
            Fluids.LIGHTOIL_CRACK,
            Fluids.LIGHTOIL_VACUUM,
            Fluids.KEROSENE,
            Fluids.KEROSENE_REFORM,
            Fluids.SOURGAS,
            Fluids.REFORMGAS,
            Fluids.SYNGAS,
            Fluids.PETROLEUM,
            Fluids.LPG,
            Fluids.BIOFUEL,
            Fluids.AROMATICS,
            Fluids.UNSATURATEDS,
            Fluids.REFORMATE,
            Fluids.XYLENE
    );

    private static int solidFuelAmount(long tuPerSolidFuel, FluidTypeHBM fluid) {
        FT_Flammable flammable = fluid.getTrait(FT_Flammable.class);
        if (flammable == null || flammable.getHeatEnergy() <= 0L) return -1;
        int amount = (int) (tuPerSolidFuel * 1000L * 0.5D / flammable.getHeatEnergy());
        if (amount > 10_000) amount -= amount % 1000;
        else if (amount > 1_000) amount -= amount % 100;
        else if (amount > 100) amount -= amount % 10;
        return Math.max(amount, 1);
    }

    private PyroOvenRecipes() {}

    /** Immutable result of a matching recipe, including both possible output channels. */
    public record Recipe(String id, int duration, int inputCount, FluidTypeHBM inputFluid, int inputAmount,
                         ItemStack outputItem, FluidTypeHBM outputFluid, int outputAmount) {}

    public static Recipe find(ItemStack input, FluidTypeHBM fluid, int amount) {
        ItemStack roasted = getRoastingOutput(input);
        if (!roasted.isEmpty()) {
            return new Recipe("bedrock:" + ItemBedrockOreNew.encode(((ItemBedrockOreNew) input.getItem()).getGrade(input.hasTag() ? input.getTag().getInt("CustomModelData") : 0), ((ItemBedrockOreNew) input.getItem()).getType(input.hasTag() ? input.getTag().getInt("CustomModelData") : 0)), ROASTING_DURATION, 1, null, 0,
                    roasted, Fluids.VITRIOL.get(), ROASTING_VITRIOL);
        }
        // Original biomass pyrolysis: four biomass -> 1,000 mB syngas + charcoal.
        if (input.is(ModItems.BIOMASS.get())) {
            return new Recipe("biomass", 100, 4, null, 0,
                    new ItemStack(Items.CHARCOAL), Fluids.SYNGAS.get(), 1000);
        }
        // The original recipe calls out(FluidStack) twice; the second call
        // overwrites the first. CO2 is therefore the actual fluid output.
        if (input.is(ModItems.OIL_TAR_CRUDE.get())
                || input.is(ModItems.OIL_TAR_CRACK.get())
                || input.is(ModItems.OIL_TAR_COAL.get())
                || input.is(ModItems.OIL_TAR_WOOD.get())
                || input.is(ModItems.OIL_TAR_WAX.get())) {
            return new Recipe("soot:" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(input.getItem()),
                    40, 4, null, 0,
                    ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), HBMEnums.EnumAshType.SOOT),
                    Fluids.CARBONDIOXIDE.get(), 1000);
        }
        // Original tungsten carbide synthesis: tungsten dust and syngas.
        if (input.is(ModItems.POWDER_TUNGSTEN.get()) && fluid == Fluids.SYNGAS.get()) {
            return new Recipe("tungsten_carbide", 300, 1, fluid, 2000,
                    new ItemStack(ModItems.INGOT_TUNGSTEN_CARBIDE.get()),
                    Fluids.SPENTSTEAM.get(), 1000);
        }
        // Coal and coke gasification/hydrogenation. Explicit registered item
        // variants are used until the corresponding Forge ore tags are audited.
        boolean coal = input.is(Items.COAL);
        boolean coalDust = input.is(ModItems.POWDER_COAL.get());
        boolean coke = input.is(ModItems.COKE_COAL.get())
                || input.is(ModItems.COKE_LIGNITE.get())
                || input.is(ModItems.COKE_PETROLEUM.get());
        if (coal || coalDust || coke) {
            String kind = coal ? "coal" : coalDust ? "coal_dust" : "coke:" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(input.getItem());
            if (fluid == Fluids.STEAM.get()) {
                return new Recipe("syngas:" + kind, 100, 1, fluid, coke ? 250 : 500,
                        ItemStack.EMPTY, Fluids.SYNGAS.get(), 1000);
            }
            if ((coal || coalDust) && fluid == Fluids.HYDROGEN.get()) {
                return new Recipe("heavy_oil:" + kind, 100, 1, fluid, 500,
                        ItemStack.EMPTY, Fluids.HEAVYOIL.get(), 1000);
            }
            if (fluid == Fluids.HEAVYOIL.get()) {
                return new Recipe("coal_gas:" + kind, 50, 1, fluid, 500,
                        ItemStack.EMPTY, Fluids.COALGAS.get(), 1000);
            }
        }
        // Original fluid-only pyrolysis recipes (no item input required).
        if (fluid == Fluids.GAS_COKER.get()) {
            return new Recipe("coker_gas", 60, 0, fluid, 4000,
                    ItemStack.EMPTY, Fluids.REFORMGAS.get(), 100);
        }
        if (fluid == Fluids.GAS.get()) {
            return new Recipe("natural_gas", 60, 0, fluid, 12000,
                    new ItemStack(ModItems.INGOT_GRAPHITE.get()), Fluids.HYDROGEN.get(), 8000);
        }
        if (fluid == Fluids.TITANIUM_TETRACHLORIDE.get()) {
            return new Recipe("titanium_tetrachloride", 60, 0, fluid, 1000,
                    new ItemStack(ModItems.INGOT_TITANIUM.get(), 5), Fluids.CHLORINE.get(), 125);
        }
        // Fluid-only recipes do not require the item slot to be empty.
        // Original fluid-to-solid-fuel recipes: 26 normal fuels and balefire.
        if (fluid != null) {
            boolean balefire = fluid == Fluids.BALEFIRE.get();
            if (balefire || SOLID_FUEL_INPUTS.stream().anyMatch(entry -> entry.get() == fluid)) {
                int required = solidFuelAmount(balefire ? 24_000_000L : 1_440_000L, fluid);
                if (required > 0) {
                    return new Recipe("solid_fuel:" + fluid.getName(), 60, 0, fluid, required,
                            new ItemStack(balefire ? ModItems.SOLID_FUEL_BF.get() : ModItems.SOLID_FUEL.get()),
                            null, 0);
                }
            }
        }
        return null;
    }

    public record DisplayInput(ItemStack item, Recipe recipe) {}

    public static List<DisplayInput> displayInputs() {
        var entries = new java.util.ArrayList<DisplayInput>();
        for (var grade : ROASTING.keySet()) {
            for (var type : BedrockOreType.values()) {
                addDisplayInput(entries, ItemBedrockOreNew.make(grade, type), null);
            }
        }
        for (var item : List.of(ModItems.BIOMASS, ModItems.OIL_TAR_CRUDE, ModItems.OIL_TAR_CRACK,
                ModItems.OIL_TAR_COAL, ModItems.OIL_TAR_WOOD, ModItems.OIL_TAR_WAX)) {
            addDisplayInput(entries, new ItemStack(item.get()), null);
        }
        addDisplayInput(entries, new ItemStack(ModItems.POWDER_TUNGSTEN.get()), Fluids.SYNGAS.get());
        for (var item : List.of(new ItemStack(Items.COAL), new ItemStack(ModItems.POWDER_COAL.get()),
                new ItemStack(ModItems.COKE_COAL.get()), new ItemStack(ModItems.COKE_LIGNITE.get()),
                new ItemStack(ModItems.COKE_PETROLEUM.get()))) {
            for (var fluid : List.of(Fluids.STEAM, Fluids.HYDROGEN, Fluids.HEAVYOIL)) {
                addDisplayInput(entries, item, fluid.get());
            }
        }
        var fluids = new java.util.LinkedHashSet<>(SOLID_FUEL_INPUTS);
        fluids.addAll(List.of(Fluids.GAS_COKER, Fluids.GAS, Fluids.TITANIUM_TETRACHLORIDE, Fluids.BALEFIRE));
        for (var fluid : fluids) addDisplayInput(entries, ItemStack.EMPTY, fluid.get());
        return List.copyOf(entries);
    }

    private static void addDisplayInput(List<DisplayInput> entries, ItemStack item, FluidTypeHBM fluid) {
        Recipe recipe = find(item, fluid, Integer.MAX_VALUE);
        if (recipe != null) entries.add(new DisplayInput(item.copyWithCount(recipe.inputCount()), recipe));
    }

    public static ItemStack getRoastingOutput(ItemStack input) {
        if (input.isEmpty() || !(input.getItem() instanceof ItemBedrockOreNew ore)) {
            return ItemStack.EMPTY;
        }
        int code = input.hasTag() ? input.getTag().getInt("CustomModelData") : 0;
        BedrockOreGrade result = ROASTING.get(ore.getGrade(code));
        if (result == null) return ItemStack.EMPTY;
        BedrockOreType type = ore.getType(code);
        return ItemBedrockOreNew.make(result, type);
    }
}
