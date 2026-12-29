package com.hbm.inventory.recipes;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

public record OutgasserDataRecipe(ResourceLocation id, Ingredient ingredient, OutgasserRecipes.Product product)
        implements Recipe<Container> {
    public static final ResourceLocation ID = new ResourceLocation("hbm", "rbmk_irradiation");
    public static final RecipeType<OutgasserDataRecipe> TYPE = RecipeType.simple(ID);
    public static final RecipeSerializer<OutgasserDataRecipe> SERIALIZER = new Serializer();
    public static final int TANK_CAPACITY = 64_000;

    @Override public boolean matches(Container input, Level level) { return ingredient.test(input.getItem(0)); }
    @Override public ItemStack assemble(Container input, RegistryAccess access) { return product.item().copy(); }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public ItemStack getResultItem(RegistryAccess access) { return product.item().copy(); }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER; }
    @Override public RecipeType<?> getType() { return TYPE; }
    @Override public boolean isSpecial() { return true; }

    private static final class Serializer implements RecipeSerializer<OutgasserDataRecipe> {
        @Override
        public OutgasserDataRecipe fromJson(ResourceLocation id, JsonObject json) {
            Ingredient input = Ingredient.fromJson(GsonHelper.getNonNull(json, "ingredient"));
            ItemStack item = json.has("item_result")
                    ? ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "item_result")) : ItemStack.EMPTY;
            if (json.has("item_result") && (item.isEmpty() || item.getCount() > item.getMaxStackSize())) {
                throw new JsonSyntaxException("Invalid item_result stack size");
            }

            FluidTypeHBM fluid = null;
            int amount = 0;
            if (json.has("fluid_result")) {
                JsonObject result = GsonHelper.getAsJsonObject(json, "fluid_result");
                String name = GsonHelper.getAsString(result, "fluid");
                fluid = Fluids.fromName(name);
                if (fluid == Fluids.NONE.get()) throw new JsonSyntaxException("Unknown HBM fluid: " + name);
                amount = GsonHelper.getAsInt(result, "amount");
                if (amount < 1 || amount > TANK_CAPACITY) throw new JsonSyntaxException("fluid_result amount out of range");
            }
            if (item.isEmpty() && fluid == null) throw new JsonSyntaxException("An irradiation recipe requires a result");
            return new OutgasserDataRecipe(id, input, new OutgasserRecipes.Product(item, fluid, amount));
        }

        @Override
        public OutgasserDataRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            Ingredient input = Ingredient.fromNetwork(buffer);
            ItemStack item = buffer.readItem();
            boolean hasFluid = buffer.readBoolean();
            FluidTypeHBM fluid = hasFluid ? Fluids.fromName(buffer.readUtf()) : null;
            int amount = hasFluid ? buffer.readVarInt() : 0;
            return new OutgasserDataRecipe(id, input, new OutgasserRecipes.Product(item, fluid, amount));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, OutgasserDataRecipe recipe) {
            recipe.ingredient.toNetwork(buffer);
            buffer.writeItem(recipe.product.item());
            buffer.writeBoolean(recipe.product.fluid() != null);
            if (recipe.product.fluid() != null) {
                buffer.writeUtf(recipe.product.fluid().getName());
                buffer.writeVarInt(recipe.product.amount());
            }
        }
    }
}