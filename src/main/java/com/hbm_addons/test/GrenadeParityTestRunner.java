package com.hbm_addons.test;

import com.hbm.entity.ModEntities;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemGrenadeUniversal;
import com.hbm.items.weapon.ItemGrenadeUniversal.*;
import com.hbm.itempool.ItemPool;
import com.hbm.itempool.ItemPoolsPile;
import com.hbm.util.ResLocation;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;

final class GrenadeParityTestRunner extends TestRunner {
    GrenadeParityTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        var manager = level.getRecipeManager();
        var recipe = (CraftingRecipe) manager.byKey(ResLocation.ResLocation("grenade/assembly")).orElseThrow();
        var grid = new TransientCraftingContainer(new AbstractContainerMenu(null, 0) {
            @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
            @Override public boolean stillValid(Player player) { return true; }
        }, 3, 3);
        grid.setItem(0, ItemEnumMulti.stackFromEnum(ModItems.GRENADE_SHELL.get(), Shell.FRAG));
        grid.setItem(4, ItemEnumMulti.stackFromEnum(ModItems.GRENADE_FILLING.get(), Filling.HE));
        grid.setItem(8, ItemEnumMulti.stackFromEnum(ModItems.GRENADE_FUZE.get(), Fuze.S3));
        var expected = new Parts(Shell.FRAG, Filling.HE, Fuze.S3, null);
        check("grenade_workbench_assembles_three_parts",
                manager.getRecipeFor(RecipeType.CRAFTING, grid, level).filter(recipe::equals).isPresent()
                        && ItemGrenadeUniversal.parts(recipe.assemble(grid, RegistryAccess.EMPTY)).equals(expected));
        grid.setItem(1, ItemEnumMulti.stackFromEnum(ModItems.GRENADE_EXTRA.get(), Extra.FRAG_SLEEVE));
        var supplied = new Parts(Shell.FRAG, Filling.HE, Fuze.S3, Extra.FRAG_SLEEVE);
        var output = recipe.assemble(grid, RegistryAccess.EMPTY);
        check("grenade_extra_matches_original_loot",
                output.is(ModItems.GRENADE_UNIVERSAL.get()) && ItemGrenadeUniversal.parts(output).equals(supplied));
        grid.setItem(2, new ItemStack(Items.STICK));
        check("grenade_rejects_foreign_ingredients", !recipe.matches(grid, level));
        grid.setItem(2, ItemEnumMulti.stackFromEnum(ModItems.GRENADE_EXTRA.get(), Extra.GLUE));
        check("grenade_rejects_duplicate_extra", !recipe.matches(grid, level));
        grid.setItem(2, ItemStack.EMPTY);
        grid.setItem(4, ItemEnumMulti.stackFromEnum(ModItems.GRENADE_FILLING.get(), Filling.NUCLEAR));
        check("grenade_rejects_incompatible_shell", !recipe.matches(grid, level));

        int components = 0;
        for (var entry : manager.getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!entry.getId().getPath().startsWith("grenade/") || entry == recipe) continue;
            var result = entry.getResultItem(level.registryAccess());
            if (!result.isEmpty() && result.hasTag() && result.getTag().contains("CustomModelData")) components++;
        }
        check("grenade_twenty_five_component_recipes_loaded", components == 25);
        check("grenade_combination_catalog", ItemGrenadeUniversal.combinations().size() == 475);
        var napalm = manager.byKey(ResLocation.ResLocation("bomb_caller_napalm")).orElseThrow();
        var incendiary = ItemEnumMulti.stackFromEnum(ModItems.GRENADE_FILLING.get(), Filling.INC);
        var powder = ItemEnumMulti.stackFromEnum(ModItems.GRENADE_FILLING.get(), Filling.POWDER);
        check("napalm_caller_accepts_only_incendiary_filling",
                napalm.getIngredients().stream().anyMatch(ingredient -> ingredient.test(incendiary))
                        && napalm.getIngredients().stream().noneMatch(ingredient -> ingredient.test(powder)));
        var blackHoleMissile = manager.byKey(ResLocation.ResLocation("missile_bhole")).orElseThrow();
        check("black_hole_missile_uses_original_ingredients",
                blackHoleMissile.getIngredients().stream().anyMatch(ingredient -> ingredient.test(new ItemStack(ModItems.BLACK_HOLE.get())))
                        && blackHoleMissile.getIngredients().stream().anyMatch(ingredient ->
                        ingredient.test(new ItemStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get()))));
        check("grenade_preserves_shell_stack_limits", expected.stack().getMaxStackSize() == 4
                && new Parts(Shell.TECH, Filling.EMP, Fuze.S3, null).stack().getMaxStackSize() == 2
                && new Parts(Shell.NUKE, Filling.NUCLEAR, Fuze.S7, null).stack().getMaxStackSize() == 1);
        var loot = ItemPool.getPool(ItemPoolsPile.POOL_PILE_SUPPLIES).generate(RandomSource.create(529), 240);
        List<ItemStack> grenades = loot.stream().filter(stack -> stack.is(ModItems.GRENADE_UNIVERSAL.get())).toList();
        check("grenade_supply_pool_restores_original_variant_and_counts", !grenades.isEmpty()
                && grenades.stream().allMatch(stack -> stack.getCount() >= 3 && stack.getCount() <= 5
                && ItemGrenadeUniversal.parts(stack).equals(supplied)));

        var projectile = ModEntities.GRENADE_UNIVERSAL.get().create(level);
        projectile.setPos(level.getSharedSpawnPos().getX(), 280, level.getSharedSpawnPos().getZ());
        projectile.setItem(new Parts(Shell.FRAG, Filling.POWDER, Fuze.S3, null).stack());
        for (int tick = 0; tick < 59; tick++) projectile.tick();
        check("grenade_timed_fuze_waits", !projectile.isRemoved());
        projectile.tick();
        check("grenade_three_second_fuze_fires", projectile.isRemoved());
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
}
