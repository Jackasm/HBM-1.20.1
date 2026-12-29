package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.recipes.common.TagStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class OutgasserRecipes extends SerializableRecipe {
    public static final OutgasserRecipes INSTANCE = new OutgasserRecipes();
    public record Recipe(AStack input, ItemStack solidOutput, FluidStackHBM liquidOutput, boolean fusionOnly) {}
    private final Map<AStack, Recipe> recipes = new LinkedHashMap<>();
    private OutgasserRecipes() {}

    public static Recipe getOutput(ItemStack input) {
        if (input.isEmpty()) return null;
        for (var recipe : INSTANCE.recipes.values())
            if (recipe.input() instanceof ComparableStack && recipe.input().matchesRecipe(input, false)) return copy(recipe);
        for (var recipe : INSTANCE.recipes.values())
            if (recipe.input().matchesRecipe(input, false)) return copy(recipe);
        return null;
    }
    @Nullable
    public static Product get(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (var recipe : INSTANCE.recipes.values())
            if (!recipe.fusionOnly() && recipe.input() instanceof ComparableStack && recipe.input().matchesRecipe(stack, false)) return product(recipe);
        for (var recipe : INSTANCE.recipes.values())
            if (!recipe.fusionOnly() && recipe.input().matchesRecipe(stack, false)) return product(recipe);
        return null;
    }

    private static Product product(Recipe recipe) {
        var fluid = recipe.liquidOutput();
        return new Product(recipe.solidOutput().copy(), fluid == null ? null : fluid.type,
                fluid == null ? 0 : fluid.fill, recipe.input().getStackSize());
    }

    @Nullable
    public static Product get(@Nullable Level level, ItemStack stack) {
        if (stack.isEmpty()) return null;
        if (level != null) {
            var custom = level.getRecipeManager().getAllRecipesFor(OutgasserDataRecipe.TYPE).stream()
                    .filter(recipe -> recipe.ingredient().test(stack))
                    .min(Comparator.comparing(OutgasserDataRecipe::id));
            if (custom.isPresent()) return custom.get().product();
        }
        return get(stack);
    }

    public static List<DisplayRecipe> displayRecipes(@Nullable Level level) {
        List<OutgasserDataRecipe> custom = level == null ? List.of()
                : level.getRecipeManager().getAllRecipesFor(OutgasserDataRecipe.TYPE).stream()
                        .sorted(Comparator.comparing(OutgasserDataRecipe::id)).toList();
        List<DisplayRecipe> result = new ArrayList<>();
        List<Ingredient> earlier = new ArrayList<>();
        for (var recipe : custom) {
            List<ItemStack> inputs = Arrays.stream(recipe.ingredient().getItems())
                    .filter(stack -> earlier.stream().noneMatch(ingredient -> ingredient.test(stack))).toList();
            if (!inputs.isEmpty()) result.add(new DisplayRecipe(inputs, recipe.product()));
            earlier.add(recipe.ingredient());
        }
        for (var recipe : INSTANCE.recipes.values()) {
            if (recipe.fusionOnly()) continue;
            Product output = product(recipe);
            List<ItemStack> inputs = recipe.input().extractForNEI().stream()
                    .filter(stack -> earlier.stream().noneMatch(ingredient -> ingredient.test(stack)))
                    .filter(stack -> sameProduct(get(stack), output)).toList();
            if (!inputs.isEmpty()) result.add(new DisplayRecipe(inputs, output));
        }
        return List.copyOf(result);
    }

    private static boolean sameProduct(Product actual, Product expected) {
        return actual != null && actual.fluid() == expected.fluid() && actual.amount() == expected.amount()
                && actual.inputCount() == expected.inputCount()
                && actual.item().getCount() == expected.item().getCount()
                && ItemStack.isSameItemSameTags(actual.item(), expected.item());
    }

    public record DisplayRecipe(List<ItemStack> inputs, Product product) {}
    public record Product(ItemStack item, @Nullable FluidTypeHBM fluid, int amount, int inputCount) {
        public Product(ItemStack item, @Nullable FluidTypeHBM fluid, int amount) {
            this(item, fluid, amount, 1);
        }
    }

    private void tagAlias(Item item, String path) {
        Recipe direct = getOutput(new ItemStack(item));
        if (direct != null) register(new TagStack(TagKey.create(Registries.ITEM,
                new ResourceLocation("forge", path))), direct.solidOutput(), direct.liquidOutput(), direct.fusionOnly());
    }

    private static Recipe copy(Recipe r) {
        return new Recipe(r.input().copy(), r.solidOutput().copy(), r.liquidOutput() == null ? null : r.liquidOutput().copy(), r.fusionOnly());
    }
    public void register(AStack input, ItemStack solid, FluidStackHBM liquid, boolean fusionOnly) {
        if (input == null || input.getStackSize() <= 0 || solid == null
                || solid.isEmpty() && liquid == null
                || !solid.isEmpty() && solid.getCount() > solid.getMaxStackSize()
                || liquid != null && (liquid.type == null || liquid.type == Fluids.NONE.get()
                    || liquid.fill <= 0 || liquid.fill > 16000 || liquid.pressure != 0))
            throw new IllegalArgumentException("Invalid outgasser recipe");
        Recipe recipe = copy(new Recipe(input, solid, liquid, fusionOnly));
        recipes.entrySet().removeIf(e -> e.getKey().isIngredientSame(input));
        recipes.put(recipe.input(), recipe);
    }
    private void add(Item in, ItemStack solid, FluidStackHBM liquid) {
        register(new ComparableStack(in), solid, liquid, false);
    }
    private void solid(Item in, Item out) { add(in, new ItemStack(out), null); }
    private void fluid(Item in, FluidStackHBM out) { add(in, ItemStack.EMPTY, out); }

    @Override public void registerDefaults() {
        fluid(ModItems.BLOCK_LITHIUM.get(), new FluidStackHBM(Fluids.TRITIUM.get(), 10000));
        fluid(ModItems.LITHIUM.get(), new FluidStackHBM(Fluids.TRITIUM.get(), 1000));
        fluid(ModItems.POWDER_LITHIUM.get(), new FluidStackHBM(Fluids.TRITIUM.get(), 1000));
        fluid(ModItems.POWDER_LITHIUM_TINY.get(), new FluidStackHBM(Fluids.TRITIUM.get(), 100));
        solid(Items.GOLD_INGOT, ModItems.INGOT_AU198.get());
        solid(Items.GOLD_NUGGET, ModItems.NUGGET_AU198.get());
        solid(ModItems.POWDER_GOLD.get(), ModItems.POWDER_AU198.get());
        solid(ModItems.INGOT_TH232.get(), ModItems.INGOT_THORIUM_FUEL.get());
        solid(ModItems.NUGGET_TH232.get(), ModItems.NUGGET_THORIUM_FUEL.get());
        solid(ModItems.BILLET_TH232.get(), ModItems.BILLET_THORIUM_FUEL.get());
        solid(Items.BROWN_MUSHROOM, ModItems.MUSH.get());
        solid(Items.RED_MUSHROOM, ModItems.MUSH.get());
        solid(Items.MUSHROOM_STEW, ModItems.GLOWING_STEW.get());
        solid(Items.POTATO, Items.POISONOUS_POTATO);
        add(Items.COAL, new ItemStack(ModItems.OIL_TAR_COAL.get()), new FluidStackHBM(Fluids.SYNGAS.get(), 50));
        add(ModItems.POWDER_COAL.get(), new ItemStack(ModItems.OIL_TAR_COAL.get()), new FluidStackHBM(Fluids.SYNGAS.get(), 50));
        add(Items.COAL_BLOCK, new ItemStack(ModItems.OIL_TAR_COAL.get(), 9), new FluidStackHBM(Fluids.SYNGAS.get(), 500));
        add(ModItems.INGOT_PVC.get(), new ItemStack(ModItems.INGOT_C4.get()), new FluidStackHBM(Fluids.COLLOID.get(), 250));
        fluid(ModItems.OIL_TAR_COAL.get(), new FluidStackHBM(Fluids.COALOIL.get(), 100));
        fluid(ModItems.OIL_TAR_WAX.get(), new FluidStackHBM(Fluids.RADIOSOLVENT.get(), 100));
        tagAlias(ModItems.BLOCK_LITHIUM.get(), "storage_blocks/lithium");
        tagAlias(ModItems.LITHIUM.get(), "ingots/lithium");
        tagAlias(ModItems.POWDER_LITHIUM.get(), "dusts/lithium");
        tagAlias(ModItems.POWDER_LITHIUM_TINY.get(), "tiny_dusts/lithium");
        tagAlias(Items.GOLD_INGOT, "ingots/gold");
        tagAlias(Items.GOLD_NUGGET, "nuggets/gold");
        tagAlias(ModItems.POWDER_GOLD.get(), "dusts/gold");
        tagAlias(ModItems.INGOT_TH232.get(), "ingots/th232");
        tagAlias(ModItems.NUGGET_TH232.get(), "nuggets/th232");
        tagAlias(ModItems.BILLET_TH232.get(), "billets/th232");
        tagAlias(Items.COAL, "gems/coal");
        tagAlias(ModItems.POWDER_COAL.get(), "dusts/coal");
        tagAlias(Items.COAL_BLOCK, "storage_blocks/coal");
        tagAlias(ModItems.INGOT_PVC.get(), "ingots/pvc");
    }

    @Override public void readRecipe(JsonElement element) {
        var obj = element.getAsJsonObject();
        register(readAStack(obj.getAsJsonArray("input")),
                obj.has("solidOutput") ? readItemStack(obj.getAsJsonArray("solidOutput")) : ItemStack.EMPTY,
                obj.has("fluidOutput") ? readFluidStackHBM(obj.getAsJsonArray("fluidOutput")) : null,
                obj.has("fusionOnly") && obj.get("fusionOnly").getAsBoolean());
    }
    @Override public void writeRecipe(Object entry, JsonWriter writer) throws IOException {
        var recipe = (Recipe) ((Map.Entry<?, ?>) entry).getValue();
        writer.name("input"); writeAStack(recipe.input(), writer);
        if (!recipe.solidOutput().isEmpty()) {
            writer.name("solidOutput"); writeItemStack(recipe.solidOutput(), writer);
        }
        if (recipe.liquidOutput() != null) {
            writer.name("fluidOutput"); writeFluidStackHBM(recipe.liquidOutput(), writer);
        }
        writer.name("fusionOnly").value(recipe.fusionOnly());
    }
    @Override public String getFileName() { return "hbmIrradiation.json"; }
    @Override public Object getRecipeObject() { return new LinkedHashMap<>(recipes); }
    @Override public void deleteRecipes() { recipes.clear(); }
}
