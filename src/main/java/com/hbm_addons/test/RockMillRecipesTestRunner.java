package com.hbm_addons.test;

import com.hbm.blocks.generic.BlockResourceStone.EnumStoneType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.RockMillRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipes.ChanceOutputMulti;
import com.hbm.items.block.ItemBlockResourceStone;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public final class RockMillRecipesTestRunner extends TestRunner {
    public RockMillRecipesTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        var catalog = RockMillRecipes.INSTANCE;
        check("catalog_has_twelve_recipes", catalog.recipeOrderedList.size() == 12);
        check("power_cost_matches_original", catalog.recipeOrderedList.stream().allMatch(recipe -> recipe.power == 25));
        var cobble = catalog.recipeNameMap.get("rock.cobble");
        check("cobblestone_tag_matches", cobble.inputItem[0].matchesRecipe(new ItemStack(Blocks.COBBLESTONE), false));
        var gravel = catalog.recipeNameMap.get("rock.gravel");
        var outputs = (ChanceOutputMulti) gravel.outputItem[0];
        check("gravel_weighted_outputs", outputs.pool.size() == 3 && outputs.pool.get(0).itemWeight == 75
                && outputs.pool.get(1).itemWeight == 20 && outputs.pool.get(2).itemWeight == 5);
        check("water_to_colloid", gravel.inputFluid[0].type == Fluids.WATER.get() && gravel.inputFluid[0].fill == 250
                && gravel.outputFluid[0].type == Fluids.COLLOID.get() && gravel.outputFluid[0].fill == 250);
        var bauxite = catalog.recipeNameMap.get("rock.bauxite");
        var hematite = ItemBlockResourceStone.withType(EnumStoneType.HEMATITE);
        check("resource_stone_variants_remain_distinct", !bauxite.inputItem[0].matchesRecipe(hematite, false)
                && bauxite.inputItem[0].matchesRecipe(ItemBlockResourceStone.withType(EnumStoneType.BAUXITE), false)
                && catalog.recipeNameMap.get("rock.hematite").inputItem[0].matchesRecipe(hematite, false));
        check("bauxite_returns_hematite", ItemStack.matches(
                ((ChanceOutputMulti) bauxite.outputItem[0]).pool.get(2).stack, hematite));
        var clay = catalog.recipeNameMap.get("rock.clay");
        check("colloid_and_sand_make_clay", clay.inputItem[0].getStackSize() == 2 && clay.inputFluid[0].fill == 2_500
                && clay.outputItem[0].getSingle().is(Items.CLAY_BALL) && clay.outputItem[0].getSingle().getCount() == 4);
        // Карточки используют тот же каталог, не теряя ниобий среди случайных выходов.
        var views = catalog.recipeOrderedList.stream()
                .map(com.hbm.inventory.recipes.RockMillRecipeView::of).toList();
        check("jei_catalog_all_twelve", views.size() == 12);
        var schist = catalog.recipeNameMap.get("rock.schist");
        var schistView = com.hbm.inventory.recipes.RockMillRecipeView.of(schist);
        var niobium = com.hbm.items.ModItems.POWDER_NIOBIUM.get();
        var pool = (ChanceOutputMulti) schist.outputItem[0];
        check("schist_niobium_weight_five", pool.pool.stream().anyMatch(choice ->
                choice.stack.is(niobium) && choice.itemWeight == 5 && choice.chance == 1F)
                && pool.pool.stream().mapToInt(choice -> choice.itemWeight).sum() == 100);
        check("jei_schist_all_possible_outputs", schistView.outputs().size() == 1
                && schistView.outputs().get(0).random() && schistView.outputs().get(0).stacks().size() == 6
                && schistView.outputs().get(0).stacks().stream().anyMatch(stack -> stack.is(niobium))
                && schistView.outputs().get(0).details().stream().anyMatch(line -> line.getString().contains("5.0%")));
        check("jei_schist_water_and_colloid", schistView.inputFluids().size() == 1
                && schistView.inputFluids().get(0).type == Fluids.WATER.get()
                && schistView.inputFluids().get(0).fill == 250
                && schistView.outputFluids().get(0).type == Fluids.COLLOID.get()
                && schistView.outputFluids().get(0).fill == 250);
        runMachineRecipes(catalog);
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
    private void runMachineRecipes(RockMillRecipes catalog) {
        var block = (com.hbm.blocks.machine.RockMill) com.hbm.blocks.ModBlocks.MACHINE_ROCKMILL.get();
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12);
        var facing = net.minecraft.core.Direction.SOUTH;
        check("rockmill_multiblock_placed", block.placeMultiblock(level, pos, facing));
        level.setBlockAndUpdate(pos, block.getCoreState(facing));
        var mill = (com.hbm.tileentity.machine.TileEntityRockMill) level.getBlockEntity(pos);

        for (var recipe : catalog.recipeOrderedList) {
            mill.output().setFill(0);
            mill.input().setFill(0);
            for (int i = 0; i < 8; i++) mill.inventory().setStackInSlot(i, ItemStack.EMPTY);
            check(recipe.getInternalName() + "_select", mill.selectRecipe(recipe.getInternalName()));
            int slot = 2;
            if (recipe.inputItem != null) for (var ingredient : recipe.inputItem) {
                ItemStack stack = ingredient.extractForNEI().get(0);
                if (ingredient.getStackSize() == 2) {
                    mill.inventory().setStackInSlot(slot++, stack.copyWithCount(1));
                    mill.inventory().setStackInSlot(slot++, stack.copyWithCount(1));
                } else {
                    mill.inventory().setStackInSlot(slot++, stack.copyWithCount(ingredient.getStackSize()));
                }
            }
            if (recipe.inputFluid != null) mill.input().setFill(recipe.inputFluid[0].fill);
            int steps = recipe.duration;
            for (int i = 0; i < steps; i++) {
                mill.setPower(mill.getMaxPower());
                mill.tick();
            }
            ItemStack reward = mill.inventory().getStackInSlot(5);
            check(recipe.getInternalName() + "_produces_one_legal_output",
                    java.util.Arrays.stream(recipe.outputItem[0].getAllPossibilities()).anyMatch(result -> ItemStack.matches(result, reward)));
            check(recipe.getInternalName() + "_consumes_one_operation",
                    mill.inventory().getStackInSlot(2).isEmpty() && mill.inventory().getStackInSlot(3).isEmpty()
                    && mill.input().getFill() == 0 && mill.progress() == 0);
            if (recipe.outputFluid != null) check(recipe.getInternalName() + "_produces_fluid",
                    mill.output().getTankType() == recipe.outputFluid[0].type
                    && mill.output().getFill() == recipe.outputFluid[0].fill);
        }

        mill.inventory().setStackInSlot(5, new ItemStack(Items.DIRT, 64));
        mill.inventory().setStackInSlot(6, new ItemStack(Items.DIRT, 64));
        mill.inventory().setStackInSlot(7, new ItemStack(Items.DIRT, 64));
        mill.input().setFill(1_000);
        mill.setPower(mill.getMaxPower());
        mill.tick();
        check("blocked_output_preserves_input_and_power",
                mill.input().getFill() == 1_000 && mill.getPower() == mill.getMaxPower() && mill.progress() == 0);
        level.removeBlock(pos, false);
    }
}
