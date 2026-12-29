package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class FluidBreederRecipes extends SerializableRecipe {
    public static final FluidBreederRecipes INSTANCE = new FluidBreederRecipes();
    public record Recipe(int inputAmount, FluidTypeHBM outputType, int outputAmount) {}
    private final Map<FluidTypeHBM, Recipe> recipes = new LinkedHashMap<>();
    private FluidBreederRecipes() {}

    public static Recipe getOutput(FluidTypeHBM input) { return INSTANCE.recipes.get(input); }

    public Map<FluidTypeHBM, Recipe> displayRecipes() {
        return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(recipes));
    }

    public void register(FluidStackHBM input, FluidStackHBM output) {
        if (!valid(input) || !valid(output)) throw new IllegalArgumentException("Invalid breeder fluid recipe");
        recipes.put(input.type, new Recipe(input.fill, output.type, output.fill));
    }
    private static boolean valid(FluidStackHBM stack) {
        return stack != null && stack.type != null && stack.type != Fluids.NONE.get()
                && stack.fill > 0 && stack.fill <= 16000 && stack.pressure == 0;
    }
    @Override public void registerDefaults() {
        register(new FluidStackHBM(Fluids.GAS.get(), 1000), new FluidStackHBM(Fluids.SYNGAS.get(), 1000));
        register(new FluidStackHBM(Fluids.LIGHTOIL.get(), 1000), new FluidStackHBM(Fluids.REFORMGAS.get(), 1000));
        register(new FluidStackHBM(Fluids.LIGHTOIL_CRACK.get(), 1000), new FluidStackHBM(Fluids.REFORMGAS.get(), 1000));
    }
    @Override public void readRecipe(JsonElement element) {
        var obj = element.getAsJsonObject();
        register(readFluidStackHBM(obj.getAsJsonArray("input")), readFluidStackHBM(obj.getAsJsonArray("output")));
    }
    @Override public void writeRecipe(Object entry, JsonWriter writer) throws IOException {
        var pair = (Map.Entry<?, ?>) entry;
        var recipe = (Recipe) pair.getValue();
        writer.name("input");
        writeFluidStackHBM(new FluidStackHBM((FluidTypeHBM) pair.getKey(), recipe.inputAmount()), writer);
        writer.name("output");
        writeFluidStackHBM(new FluidStackHBM(recipe.outputType(), recipe.outputAmount()), writer);
    }
    @Override public String getFileName() { return "hbmIrradiationFluids.json"; }
    @Override public Object getRecipeObject() { return new LinkedHashMap<>(recipes); }
    @Override public void deleteRecipes() { recipes.clear(); }
}
