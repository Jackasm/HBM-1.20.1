package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ModItems;
import net.minecraft.world.item.ItemStack;

public final class FusionRecipes extends GenericRecipes<FusionRecipe> {
    public static final FusionRecipes INSTANCE = new FusionRecipes();
    public static final double BREEDER_CAPACITY = 10_000D;
    private FusionRecipes() {}

    @Override public int inputItemLimit() { return 0; }
    @Override public int inputFluidLimit() { return 3; }
    @Override public int outputItemLimit() { return 1; }
    @Override public int outputFluidLimit() { return 1; }
    @Override public String getFileName() { return "hbmFusion.json"; }
    @Override public FusionRecipe instantiateRecipe(String name) { return new FusionRecipe(name); }

    private FusionRecipe recipe(String id, long ignition, long output, double flux, float r, float g, float b) {
        FusionRecipe recipe = new FusionRecipe("fus." + id).parameters(ignition, output, flux, r, g, b);
        recipe.setupNamed(100, 25_000);
        return recipe;
    }

    private void fluid(FusionRecipe recipe, FluidStackHBM output, FluidStackHBM... input) {
        recipe.inputFluids(input).outputFluids(output);
        register(recipe);
    }

    private void item(FusionRecipe recipe, ItemStack output, FluidStackHBM... input) {
        recipe.inputFluids(input).outputItems(output);
        register(recipe);
    }

    @Override public void registerDefaults() {
        if (!recipeOrderedList.isEmpty()) return;
        fluid(recipe("dd", 750_000, 1_000_000, 50, 1F, .2F, .2F),
                new FluidStackHBM(Fluids.HELIUM4.get(), 1000), new FluidStackHBM(Fluids.DEUTERIUM.get(), 20));
        item(recipe("do", 250_000, 1_250_000, 50, 1F, 1F, 1F),
                new ItemStack(ModItems.PELLET_CHARGED.get()), new FluidStackHBM(Fluids.DEUTERIUM.get(), 10),
                new FluidStackHBM(Fluids.OXYGEN.get(), 10));
        fluid(recipe("dt", 750_000, 3_750_000, 100, 1F, 1F, 1F),
                new FluidStackHBM(Fluids.HELIUM4.get(), 1000), new FluidStackHBM(Fluids.DEUTERIUM.get(), 10),
                new FluidStackHBM(Fluids.TRITIUM.get(), 10));
        item(recipe("tcl", 2_500_000, 6_250_000, 500, .8F, .6F, .4F),
                new ItemStack(ModItems.POWDER_CHLOROPHYTE.get()), new FluidStackHBM(Fluids.TRITIUM.get(), 10),
                new FluidStackHBM(Fluids.CHLORINE.get(), 10));
        fluid(recipe("h3", 500_000, 3_750_000, 0, .2F, .2F, 1F),
                new FluidStackHBM(Fluids.HELIUM4.get(), 1000), new FluidStackHBM(Fluids.HELIUM3.get(), 20));
        item(recipe("th4", 875_000, 4_000_000, 500, .2F, .2F, 1F),
                new ItemStack(ModItems.PELLET_CHARGED.get()), new FluidStackHBM(Fluids.TRITIUM.get(), 10),
                new FluidStackHBM(Fluids.HELIUM4.get(), 10));
        item(recipe("cl", 3_750_000, 10_000_000, 1000, 1F, .6F, .2F),
                new ItemStack(ModItems.POWDER_CHLOROPHYTE.get()), new FluidStackHBM(Fluids.CHLORINE.get(), 20));
        item(recipe("dhc", 10_000_000, 25_000_000, 2000, .2F, .8F, .8F),
                new ItemStack(ModItems.POWDER_CHLOROPHYTE.get()), new FluidStackHBM(Fluids.DHC.get(), 20));
        item(recipe("bf", 1_000_000, 12_500_000, 2000, .2F, 1F, .2F),
                new ItemStack(ModItems.POWDER_BALEFIRE.get()), new FluidStackHBM(Fluids.BALEFIRE.get(), 15),
                new FluidStackHBM(Fluids.AMAT.get(), 5));
        item(recipe("stellar", 10_000_000, 50_000_000, 10_000, 1F, .4F, .1F),
                new ItemStack(ModItems.POWDER_GOLD.get()), new FluidStackHBM(Fluids.STELLAR_FLUX.get(), 5));
    }

    @Override public void register(FusionRecipe recipe) {
        if (recipe == null || recipeNameMap.containsKey(recipe.getInternalName()) || !valid(recipe))
            throw new IllegalArgumentException("Некорректный рецепт термоядерного тора");
        super.register(recipe);
    }

    public static boolean valid(FusionRecipe r) {
        if (r == null || r.duration <= 0 || r.power <= 0 || r.ignitionTemp < 0 || r.outputTemp <= 0
                || !Double.isFinite(r.neutronFlux) || r.neutronFlux < 0
                || !validColor(r.r) || !validColor(r.g) || !validColor(r.b)
                || r.inputItem != null && r.inputItem.length != 0
                || r.inputFluid == null || r.inputFluid.length == 0 || r.inputFluid.length > 3
                || r.outputFluid != null && r.outputFluid.length > 1
                || r.outputItem != null && r.outputItem.length > 1) return false;
        for (var f : r.inputFluid) if (!validFluid(f)) return false;
        if (r.outputFluid != null) for (var f : r.outputFluid) if (!validFluid(f)) return false;
        if (r.outputItem != null) for (var out : r.outputItem) {
            if (!(out instanceof ChanceOutput chance) || chance.chance != 1F) return false;
            ItemStack stack = out.getSingle();
            if (stack == null || stack.isEmpty() || stack.getCount() > stack.getMaxStackSize()) return false;
        }
        return true;
    }

    private static boolean validColor(float color) { return Float.isFinite(color) && color >= 0 && color <= 1; }
    private static boolean validFluid(FluidStackHBM f) {
        return f != null && f.type != null && f.type != Fluids.NONE.get() && f.fill > 0 && f.fill <= 4000 && f.pressure == 0;
    }

    @Override public void readExtraData(JsonElement element, FusionRecipe r) {
        var obj = element.getAsJsonObject();
        r.parameters(obj.get("ignitionTemp").getAsLong(), obj.get("outputTemp").getAsLong(),
                obj.get("outputFlux").getAsDouble(), obj.get("r").getAsFloat(),
                obj.get("g").getAsFloat(), obj.get("b").getAsFloat());
    }
    @Override public void writeExtraData(FusionRecipe r, JsonWriter writer) {
        try {
            writer.name("ignitionTemp").value(r.ignitionTemp);
            writer.name("outputTemp").value(r.outputTemp);
            writer.name("outputFlux").value(r.neutronFlux);
            writer.name("r").value(r.r);
            writer.name("g").value(r.g);
            writer.name("b").value(r.b);
        } catch (java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
    }
}
