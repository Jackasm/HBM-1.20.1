package com.hbm.inventory.recipes;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemGrenadeUniversal.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

public final class GrenadeCraftingRecipe extends CustomRecipe {
    public static final RecipeSerializer<GrenadeCraftingRecipe> SERIALIZER =
            new SimpleCraftingRecipeSerializer<>(GrenadeCraftingRecipe::new);

    public GrenadeCraftingRecipe(ResourceLocation id, CraftingBookCategory category) { super(id, category); }

    @Override public boolean matches(CraftingContainer grid, Level level) { return readParts(grid) != null; }

    @Override public ItemStack assemble(CraftingContainer grid, RegistryAccess access) {
        Parts parts = readParts(grid);
        return parts == null ? ItemStack.EMPTY : parts.stack();
    }

    private static Parts readParts(CraftingContainer grid) {
        Shell shell = null;
        Filling filling = null;
        Fuze fuze = null;
        Extra extra = null;
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack stack = grid.getItem(i);
            if (stack.isEmpty()) continue;
            int variant = stack.hasTag() ? stack.getTag().getInt("CustomModelData") : 0;
            if (variant < 0) return null;
            if (stack.is(ModItems.GRENADE_SHELL.get()) && shell == null && variant < Shell.values().length) {
                shell = Shell.values()[variant];
            } else if (stack.is(ModItems.GRENADE_FILLING.get()) && filling == null && variant < Filling.values().length) {
                filling = Filling.values()[variant];
            } else if (stack.is(ModItems.GRENADE_FUZE.get()) && fuze == null && variant < Fuze.values().length) {
                fuze = Fuze.values()[variant];
            } else if (stack.is(ModItems.GRENADE_EXTRA.get()) && extra == null && variant < Extra.values().length) {
                extra = Extra.values()[variant];
            } else {
                return null;
            }
        }
        return shell != null && filling != null && fuze != null && filling.fits(shell)
                ? new Parts(shell, filling, fuze, extra) : null;
    }

    @Override public boolean canCraftInDimensions(int width, int height) { return width * height >= 3; }
    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER; }
}
