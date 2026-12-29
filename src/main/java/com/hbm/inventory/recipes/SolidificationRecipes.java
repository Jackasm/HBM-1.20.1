package com.hbm.inventory.recipes;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.items.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import java.util.Map;
import java.util.LinkedHashMap;

public final class SolidificationRecipes {
    public record Output(int amount, ItemStack output) {}
    private static final Map<FluidTypeHBM, Output> RECIPES = new LinkedHashMap<>();
    public static void register() {
        RECIPES.clear();
        add(Fluids.WATER.get(), 1000, new ItemStack(Blocks.ICE));
        add(Fluids.LAVA.get(), 1000, new ItemStack(Blocks.OBSIDIAN));
        add(Fluids.MERCURY.get(), 125, new ItemStack(ModItems.INGOT_MERCURY.get()));
        add(Fluids.BIOGAS.get(), 250, new ItemStack(ModItems.BIOMASS_COMPRESSED.get(), 4));
        add(Fluids.ENDERJUICE.get(), 100, new ItemStack(Items.ENDER_PEARL));
        add(Fluids.WATZ.get(), 1000, new ItemStack(ModItems.INGOT_MUD.get()));
        add(Fluids.REDMUD.get(), 450, new ItemStack(Items.IRON_INGOT));
        add(Fluids.SODIUM.get(), 100, new ItemStack(ModItems.POWDER_SODIUM.get()));
        add(Fluids.LEAD.get(), 100, new ItemStack(ModItems.INGOT_LEAD.get()));
        add(Fluids.SLOP.get(), 250, new ItemStack(ModItems.ORE_OIL_SAND.get()));
        add(Fluids.OIL.get(), 200, new ItemStack(ModItems.OIL_TAR_CRUDE.get()));
        add(Fluids.CRACKOIL.get(), 200, new ItemStack(ModItems.OIL_TAR_CRACK.get()));
        add(Fluids.COALOIL.get(), 200, new ItemStack(ModItems.OIL_TAR_COAL.get()));
        add(Fluids.HEAVYOIL.get(), 150, new ItemStack(ModItems.OIL_TAR_CRUDE.get()));
        add(Fluids.HEAVYOIL_VACUUM.get(), 150, new ItemStack(ModItems.OIL_TAR_CRUDE.get()));
        add(Fluids.BITUMEN.get(), 100, new ItemStack(ModItems.OIL_TAR_CRUDE.get()));
        add(Fluids.COALCREOSOTE.get(), 200, new ItemStack(ModItems.OIL_TAR_COAL.get()));
        add(Fluids.WOODOIL.get(), 1000, new ItemStack(ModItems.OIL_TAR_WOOD.get()));
        add(Fluids.LUBRICANT.get(), 100, new ItemStack(ModItems.OIL_TAR_PARAFFIN.get()));
        add(Fluids.SALIENT.get(), 1280, new ItemStack(ModItems.BIO_WAFER.get(), 8));
        auto(Fluids.SMEAR.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.HEATINGOIL.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.HEATINGOIL_VACUUM.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.RECLAIMED.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.PETROIL.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.NAPHTHA.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.NAPHTHA_CRACK.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.DIESEL.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.DIESEL_REFORM.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.DIESEL_CRACK.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.DIESEL_CRACK_REFORM.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.LIGHTOIL.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.LIGHTOIL_CRACK.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.LIGHTOIL_VACUUM.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.KEROSENE.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.KEROSENE_REFORM.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.SOURGAS.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.REFORMGAS.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.SYNGAS.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.PETROLEUM.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.LPG.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.BIOFUEL.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.AROMATICS.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.UNSATURATEDS.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.REFORMATE.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.XYLENE.get(), 1_440_000L, ModItems.SOLID_FUEL.get());
        auto(Fluids.BALEFIRE.get(), 24_000_000L, ModItems.SOLID_FUEL_BF.get());
    }
    private static void auto(FluidTypeHBM fluid, long energy, Item fuel) {
        FT_Flammable trait = fluid.getTrait(FT_Flammable.class);
        if (trait == null || trait.getHeatEnergy() <= 0) return;
        int mb = (int) (energy * 1000L * 1.25D / trait.getHeatEnergy());
        if (mb > 10_000) mb -= mb % 1000;
        else if (mb > 1_000) mb -= mb % 100;
        else if (mb > 100) mb -= mb % 10;
        add(fluid, Math.max(mb, 1), new ItemStack(fuel));
    }
    private static void add(FluidTypeHBM fluid, int amount, ItemStack output) {
        RECIPES.put(fluid, new Output(amount, output));
    }
    public static Output getOutput(FluidTypeHBM fluid) { return RECIPES.get(fluid); }
    public static Map<FluidTypeHBM, Output> getRecipes() { return Map.copyOf(RECIPES); }
}
