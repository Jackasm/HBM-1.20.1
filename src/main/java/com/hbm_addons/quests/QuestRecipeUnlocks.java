package com.hbm_addons.quests;

import com.hbm_addons.config.AddonConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import java.util.List;

/** Квест выдаёт знание рецептов цели из актуального RecipeManager, а не сам предмет. */
public final class QuestRecipeUnlocks {
    private QuestRecipeUnlocks() {}

    public static List<CraftingRecipe> recipes(ServerPlayer player, QuestDefinition quest) {
        if (quest == null) return List.of();
        List<ItemStack> targets = quest.getCraftTargets();
        if (targets.isEmpty()) return List.of();
        return player.serverLevel().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream()
                .filter(recipe -> !recipe.isSpecial())
                .filter(recipe -> {
                    ItemStack result = recipe.getResultItem(player.level().registryAccess());
                    return !result.isEmpty() && targets.stream().anyMatch(target -> !target.isEmpty()
                            && (target.hasTag() ? ItemStack.isSameItemSameTags(target, result) : result.is(target.getItem())));
                }).toList();
    }

    public static int grant(ServerPlayer player, QuestDefinition quest) {
        if (!AddonConfig.enableAddons || !AddonConfig.enableQuests) return 0;
        var missing = recipes(player, quest).stream().filter(recipe -> !player.getRecipeBook().contains(recipe)).toList();
        return missing.isEmpty() ? 0 : player.awardRecipes(new java.util.ArrayList<net.minecraft.world.item.crafting.Recipe<?>>(missing));
    }
}
