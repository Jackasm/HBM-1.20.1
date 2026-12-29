package com.hbm.inventory.recipes;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.function.Consumer;

/** Both upgrade patterns occupy the full grid with the previous unit in the center. */
public final class MassStorageUpgrade extends ShapedRecipe {
    public static final RecipeSerializer<MassStorageUpgrade> SERIALIZER = new RecipeSerializer<>() {
        @Override public MassStorageUpgrade fromJson(ResourceLocation id, JsonObject json) {
            return new MassStorageUpgrade(SHAPED_RECIPE.fromJson(id, json));
        }
        @Override public MassStorageUpgrade fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new MassStorageUpgrade(SHAPED_RECIPE.fromNetwork(id, buffer));
        }
        @Override public void toNetwork(FriendlyByteBuf buffer, MassStorageUpgrade recipe) {
            SHAPED_RECIPE.toNetwork(buffer, recipe);
        }
    };

    private MassStorageUpgrade(ShapedRecipe recipe) {
        super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getWidth(), recipe.getHeight(),
                recipe.getIngredients(), recipe.getResultItem(RegistryAccess.EMPTY), recipe.showNotification());
    }

    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER; }

    @Override public ItemStack assemble(CraftingContainer grid, RegistryAccess registry) {
        ItemStack result = super.assemble(grid, registry);
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack input = grid.getItem(i);
            if (input.hasTag() && input.getItem() instanceof net.minecraft.world.item.BlockItem item
                    && item.getBlock() instanceof com.hbm.blocks.generic.MassStorage) {
                result.setTag(input.getTag().copy());
                break;
            }
        }
        return result;
    }

    public static Consumer<FinishedRecipe> wrap(Consumer<FinishedRecipe> writer) {
        return recipe -> writer.accept(new FinishedRecipe() {
            @Override public void serializeRecipeData(JsonObject json) { recipe.serializeRecipeData(json); }
            @Override public ResourceLocation getId() { return recipe.getId(); }
            @Override public RecipeSerializer<?> getType() { return SERIALIZER; }
            @Override public JsonObject serializeAdvancement() { return recipe.serializeAdvancement(); }
            @Override public ResourceLocation getAdvancementId() { return recipe.getAdvancementId(); }
        });
    }
}
