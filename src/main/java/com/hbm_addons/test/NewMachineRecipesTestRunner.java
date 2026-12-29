package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import com.hbm.inventory.recipes.PUREXRecipes;
import com.hbm.inventory.recipes.ChemicalPlantRecipeSelection;
import com.hbm.inventory.recipes.PrecAssRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipes.ChanceOutputMulti;
import com.hbm.items.ModItems;
import com.hbm.items.machine.SpentFuelVariants;
import com.hbm.tileentity.machine.TileEntityMachineCrystallizer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.io.StringReader;

/** Проверяет встроенные каталоги и передачу взвешенных результатов клиенту. */
public final class NewMachineRecipesTestRunner extends TestRunner {
    public NewMachineRecipesTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        var purex = PUREXRecipes.INSTANCE;
        var precision = PrecAssRecipes.INSTANCE;
        boolean mode = GeneralConfig.ENABLE_528;
        boolean expensive = GeneralConfig.ENABLE_EXPENSIVE_MODE;
        try {
            checkCrystallizerInput();
            purex.initializeBuiltins();
            check("purex_fifty_builtin_recipes", purex.recipeOrderedList.size() == 50);
            check("watz_external_variants_removed", SpentFuelVariants.Watz.values().length == 10
                    && !purex.recipeNameMap.containsKey("purex.watznaqadah")
                    && !purex.recipeNameMap.containsKey("purex.watznaqadria"));
            check("purex_icf_input", purex.recipeNameMap.get("purex.icf").inputItem[0]
                    .extractForNEI().get(0).is(ModItems.ICF_PELLET_DEPLETED.get()));
            var pwr = purex.recipeNameMap.get("purex.pwrmeu").inputItem[0];
            check("pwr_zero_variant_is_exact", pwr.matchesRecipe(SpentFuelVariants.stack(SpentFuelVariants.Pwr.MEU), false)
                    && !pwr.matchesRecipe(SpentFuelVariants.stack(SpentFuelVariants.Pwr.HEU233), false)
                    && !pwr.matchesRecipe(new ItemStack(ModItems.PWR_FUEL_MEU.get()), false));
            var watz = purex.recipeNameMap.get("purex.watzschrab").inputItem[0];
            check("watz_zero_variant_is_exact", watz.matchesRecipe(SpentFuelVariants.stack(SpentFuelVariants.Watz.SCHRABIDIUM), false)
                    && !watz.matchesRecipe(SpentFuelVariants.stack(SpentFuelVariants.Watz.MEU), false)
                    && !watz.matchesRecipe(new ItemStack(ModItems.WATZ_PELLET_SCHRABIDIUM.get()), false));
            GeneralConfig.ENABLE_528 = false;
            GeneralConfig.ENABLE_EXPENSIVE_MODE = false;
            precision.initializeBuiltins();
            check("precision_forty_eight_recipes_normal", precision.recipeOrderedList.size() == 48);
            var chip = precision.recipeNameMap.get("precass.chip");
            var helmet = precision.recipeNameMap.get("precass.rpahelmet");
            var browser = new ChemicalPlantRecipeSelection(precision.recipeOrderedList, null, "", true);
            browser.scroll(browser.maxRow());
            check("precision_browser_reaches_locked_recipes", browser.size() == 48 && browser.visible().contains(helmet));
            browser.toggle(helmet);
            check("precision_browser_prevents_locked_selection", browser.selected().isEmpty());
            browser.scroll(-browser.maxRow());
            browser.toggle(chip);
            check("precision_chip_selectable_in_normal_mode", browser.selected().equals("precass.chip"));
            GeneralConfig.ENABLE_528 = true;
            GeneralConfig.ENABLE_EXPENSIVE_MODE = true;
            precision.initializeBuiltins();
            check("precision_forty_eight_recipes_in_528", precision.recipeOrderedList.size() == 48);
            check("precision_528_preserves_chip_blueprint", precision.recipeNameMap.get("precass.chip")
                    .isPartOfPool("528.chip"));
            String encoded = precision.serializeCatalog();
            precision.initializeBuiltins();
            precision.readRecipeStream(new StringReader(encoded));
            check("precision_round_trip", encoded.equals(precision.serializeCatalog()));
            var crystal = precision.recipeNameMap.get("precass.crystalcircuit");
            var branches = (ChanceOutputMulti) crystal.outputItem[0];
            var broken = branches.pool.get(1).stack;
            check("crystal_expensive_weight", branches.pool.get(0).itemWeight == 25
                    && branches.pool.get(1).itemWeight == 75);
            check("broken_product_matches_recycling", precision.recipeNameMap.get("precass.crystalcircuit.recycle")
                    .inputItem[0].matchesRecipe(broken, false));
        } catch (RuntimeException failure) {
            failure.printStackTrace();
            check("catalog_exception", false);
        } finally {
            GeneralConfig.ENABLE_528 = mode;
            GeneralConfig.ENABLE_EXPENSIVE_MODE = expensive;
            precision.initializeBuiltins();
        }
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }

    private void checkCrystallizerInput() {
        var machine = new TileEntityMachineCrystallizer(BlockPos.ZERO,
                ModBlocks.MACHINE_CRYSTALLIZER.get().defaultBlockState());
        var inventory = machine.getInventory();
        var flesh = new ItemStack(Items.ROTTEN_FLESH);
        machine.tank.setType(Fluids.SULFURIC_ACID.get());
        check("crystallizer_accepts_flesh_before_reagent_selection",
                inventory.insertItem(0, flesh, false).isEmpty()
                        && inventory.getStackInSlot(0).is(Items.ROTTEN_FLESH));
        check("crystallizer_rejects_non_recipe_input", !inventory.isItemValid(0, new ItemStack(Items.STICK)));
        check("crystallizer_leather_requires_peroxide",
                CrystallizerRecipes.getOutput(flesh, machine.tank.getTankType()) == null);
        machine.tank.setType(Fluids.PEROXIDE.get());
        var recipe = CrystallizerRecipes.getOutput(flesh, machine.tank.getTankType());
        check("crystallizer_peroxide_makes_leather",
                recipe != null && recipe.output.is(Items.LEATHER) && recipe.acidAmount == 500);

        var peroxide = Fluids.PEROXIDE.get();
        var sulfuric = Fluids.SULFURIC_ACID.get();
        checkMeteorOre(machine, ModItems.ORE_METEOR_IRON_ITEM.get(), ModItems.CRYSTAL_IRON.get(), peroxide, sulfuric);
        checkMeteorOre(machine, ModItems.ORE_METEOR_COPPER_ITEM.get(), ModItems.CRYSTAL_COPPER.get(), peroxide, sulfuric);
        checkMeteorOre(machine, ModItems.ORE_METEOR_ALUMINIUM_ITEM.get(), ModItems.CRYSTAL_ALUMINIUM.get(), peroxide, sulfuric);
        checkMeteorOre(machine, ModItems.ORE_METEOR_COBALT_ITEM.get(), ModItems.CRYSTAL_COBALT.get(), sulfuric, peroxide);
        checkMeteorOre(machine, ModItems.ORE_METEOR_RARE_EARTH_ITEM.get(), ModItems.CRYSTAL_RARE.get(), sulfuric, peroxide);
    }

    private void checkMeteorOre(TileEntityMachineCrystallizer machine, Item ore, Item crystal,
                                FluidTypeHBM reagent, FluidTypeHBM wrongReagent) {
        var input = new ItemStack(ore);
        var recipe = CrystallizerRecipes.getOutput(input, reagent);
        check("crystallizer_" + ore.getDescriptionId(),
                machine.getInventory().isItemValid(0, input)
                        && CrystallizerRecipes.getAmount(input) == 1
                        && recipe != null && recipe.output.is(crystal) && recipe.output.getCount() == 1
                        && recipe.acidAmount == 500 && recipe.duration == 600
                        && CrystallizerRecipes.getOutput(input, wrongReagent) == null);
    }
}
