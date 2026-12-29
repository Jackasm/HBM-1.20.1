package com.hbm_addons.test;

import com.hbm.inventory.container.ContainerAnvil;
import com.hbm.inventory.recipes.AnvilRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCassette;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayerFactory;

public final class AnvilSirenRecipesTestRunner extends TestRunner {

    public AnvilSirenRecipesTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        var player = FakePlayerFactory.getMinecraft(level);
        var inventory = player.getInventory();
        var tierOne = new ContainerAnvil(1, inventory, 1);
        var tierTwo = new ContainerAnvil(2, inventory, 2);
        var recipes = AnvilRecipes.getConstruction();
        check("ten_cassette_recipes", recipes.stream()
                .filter(recipe -> recipe.getDisplay().getItem() instanceof ItemCassette)
                .count() == 10);
        check("twenty_cassette_recipes", recipes.stream()
                .filter(recipe -> recipe.getDisplay().getItem() instanceof ItemCassette)
                .count() == 20);

        try {
            for (var track : ModItems.SIREN_TRACKS) {
                inventory.clearContent();
                inventory.setItem(0, new ItemStack(ModItems.PLATE_STEEL.get(), 2));
                inventory.setItem(1, new ItemStack(ModItems.PLATE_POLYMER.get(), 2));
                var output = new ItemStack(track.get());
                int recipeIndex = -1;
                for (int i = 0; i < recipes.size(); i++) {
                    if (ItemStack.matches(recipes.get(i).getDisplay(), output)) {
                        recipeIndex = i;
                        break;
                    }
                }
                String id = track.getId().getPath();
                check(id + "_registered", recipeIndex >= 0);
                tierOne.tryCraft(recipeIndex, false);
                check(id + "_requires_tier_two", inventory.getItem(0).getCount() == 2
                        && inventory.getItem(1).getCount() == 2);
                tierTwo.tryCraft(recipeIndex, false);
                check(id + "_consumes_one_of_each_plate", inventory.getItem(0).getCount() == 1
                        && inventory.getItem(1).getCount() == 1);
                check(id + "_produces_selected_cassette", ItemStack.matches(inventory.getItem(2), output));
            }
        } finally {
            inventory.clearContent();
        }
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
}
