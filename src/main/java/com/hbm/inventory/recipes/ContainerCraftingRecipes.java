package com.hbm.inventory.recipes;

import com.google.gson.JsonObject;
import com.hbm.items.fluid.ItemFluidContainer;
import com.hbm.util.RefStrings;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Возврат пустой ёмкости ограничен этими рецептами, старые рецепты не меняются. */
public final class ContainerCraftingRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, RefStrings.MODID);
    public static final RegistryObject<RecipeSerializer<Shaped>> SHAPED = SERIALIZERS.register("container_shaped", () -> new RecipeSerializer<Shaped>() {
        @Override public Shaped fromJson(ResourceLocation id, JsonObject json) { return new Shaped(RecipeSerializer.SHAPED_RECIPE.fromJson(id, json)); }
        @Override public Shaped fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) { return new Shaped(RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, buffer)); }
        @Override public void toNetwork(FriendlyByteBuf buffer, Shaped recipe) { RecipeSerializer.SHAPED_RECIPE.toNetwork(buffer, recipe); }
    });
    public static final RegistryObject<RecipeSerializer<Shapeless>> SHAPELESS = SERIALIZERS.register("container_shapeless", () -> new RecipeSerializer<Shapeless>() {
        @Override public Shapeless fromJson(ResourceLocation id, JsonObject json) { return new Shapeless(RecipeSerializer.SHAPELESS_RECIPE.fromJson(id, json)); }
        @Override public Shapeless fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) { return new Shapeless(RecipeSerializer.SHAPELESS_RECIPE.fromNetwork(id, buffer)); }
        @Override public void toNetwork(FriendlyByteBuf buffer, Shapeless recipe) { RecipeSerializer.SHAPELESS_RECIPE.toNetwork(buffer, recipe); }
    });
    private static NonNullList<ItemStack> remainders(CraftingContainer inventory) {
        NonNullList<ItemStack> result = NonNullList.withSize(inventory.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < result.size(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.getItem() instanceof ItemFluidContainer && !ItemFluidContainer.isEmpty(stack)) result.set(i, ItemFluidContainer.createEmpty(stack.getItem()));
            else if (stack.hasCraftingRemainingItem()) result.set(i, stack.getCraftingRemainingItem());
        }
        return result;
    }
    public static final class Shaped extends ShapedRecipe {
        public Shaped(ShapedRecipe recipe) { super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getWidth(), recipe.getHeight(), recipe.getIngredients(), recipe.getResultItem(net.minecraft.core.RegistryAccess.EMPTY), recipe.showNotification()); }
        @Override public NonNullList<ItemStack> getRemainingItems(CraftingContainer inventory) { return remainders(inventory); }
        @Override public RecipeSerializer<?> getSerializer() { return SHAPED.get(); }
    }
    public static final class Shapeless extends ShapelessRecipe {
        public Shapeless(ShapelessRecipe recipe) { super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getResultItem(net.minecraft.core.RegistryAccess.EMPTY), recipe.getIngredients()); }
        @Override public NonNullList<ItemStack> getRemainingItems(CraftingContainer inventory) { return remainders(inventory); }
        @Override public RecipeSerializer<?> getSerializer() { return SHAPELESS.get(); }
    }
}
