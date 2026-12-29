package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.hbm.inventory.recipes.loader.GenericRecipes;

public final class SuperComputerRecipes extends GenericRecipes<GenericRecipe> {
    public static final SuperComputerRecipes INSTANCE = new SuperComputerRecipes();
    @Override public int inputItemLimit() { return 3; }
    @Override public int inputFluidLimit() { return 1; }
    @Override public int outputItemLimit() { return 3; }
    @Override public int outputFluidLimit() { return 1; }
    @Override public String getFileName() { return "hbmSuperComputer.json"; }
    @Override public GenericRecipe instantiateRecipe(String name) { return new GenericRecipe(name); }

    @Override
    public void registerDefaults() {
        if (!recipeOrderedList.isEmpty()) return;
        registerSimulations("com.flightcalc", ModItems.DRIVE_FLASH_FLIGHTSIM.get());
        registerSimulations("com.particlecalc", ModItems.DRIVE_FLASH_PARTICLESIM.get());
        registerSimulationCopy("com.copyflightcalc", ModItems.DRIVE_FLASH_FLIGHTSIM.get());
        registerSimulationCopy("com.copyparticlecalc", ModItems.DRIVE_FLASH_PARTICLESIM.get());
        Item raw = ModItems.DRIVE_DISK_FLIGHTDATA.get();
        Item processed = ModItems.DRIVE_DISK_FLIGHTDATA_PROCESSED.get();
        Item broken = ModItems.DRIVE_DISK_BROKEN.get();
        registerDriveOperation("com.processflight_water", raw, processed, broken, 36_000,
                Fluids.WATER.get(), Fluids.SPENTSTEAM.get(), 99);
        registerDriveOperation("com.processflight_pfm", raw, processed, broken, 18_000,
                Fluids.PERFLUOROMETHYL_COLD.get(), Fluids.PERFLUOROMETHYL.get(), 95);
        registerDriveOperation("com.processflight_helium", raw, processed, broken, 2_400,
                Fluids.HELIUM4.get(), null, 90);
        Item orbitalData = ModItems.DRIVE_DISK_ORBITDATA.get();
        Item processedOrbitalData = ModItems.DRIVE_DISK_ORBITDATA_PROCESSED.get();
        registerDriveOperation("com.processorbit_water", orbitalData, processedOrbitalData, broken, 72_000,
                Fluids.WATER.get(), Fluids.SPENTSTEAM.get(), 75);
        registerDriveOperation("com.processorbit_pfm", orbitalData, processedOrbitalData, broken, 36_000,
                Fluids.PERFLUOROMETHYL_COLD.get(), Fluids.PERFLUOROMETHYL.get(), 65);
        registerDriveOperation("com.processorbit_helium", orbitalData, processedOrbitalData, broken, 6_000,
                Fluids.HELIUM4.get(), null, 50);
        registerDriveCopy("com.copyfligthdata", processed, ModItems.DRIVE_DISK_EMPTY.get(), broken, 75);
    }

    private void registerSimulations(String id, Item result) {
        registerSimulation(id + "_water", result, 18_000, Fluids.WATER.get(), Fluids.SPENTSTEAM.get(), 95);
        registerSimulation(id + "_pfm", result, 3_000, Fluids.PERFLUOROMETHYL_COLD.get(), Fluids.PERFLUOROMETHYL.get(), 50);
        registerSimulation(id + "_helium", result, 1_200, Fluids.HELIUM4.get(), null, 25);
    }

    private void registerSimulation(String id, Item result, int ticks,
                                    FluidTypeHBM coolant, FluidTypeHBM spentCoolant, int successWeight) {
        registerDriveOperation(id, ModItems.DRIVE_FLASH_EMPTY.get(), result,
                ModItems.DRIVE_FLASH_BROKEN.get(), ticks, coolant, spentCoolant, successWeight);
    }

    private void registerDriveOperation(String id, Item input, Item result, Item broken, int ticks,
                                        FluidTypeHBM coolant, FluidTypeHBM spentCoolant, int successWeight) {
        var outputs = new ChanceOutputMulti();
        outputs.pool.add(new ChanceOutput(new ItemStack(result), successWeight));
        outputs.pool.add(new ChanceOutput(new ItemStack(broken), 100 - successWeight));
        var recipe = new GenericRecipe(id).setup(ticks, 10_000)
                .setIcon(new ItemStack(result))
                .inputItems(new ComparableStack(input))
                .inputFluids(new FluidStackHBM(coolant, 16_000, 0))
                .outputItems(outputs);
        if (spentCoolant != null) recipe.outputFluids(new FluidStackHBM(spentCoolant, 16_000, 0));
        register(recipe);
    }

    private void registerSimulationCopy(String id, Item simulation) {
        registerDriveCopy(id, simulation, ModItems.DRIVE_FLASH_EMPTY.get(), ModItems.DRIVE_FLASH_BROKEN.get(), 95);
    }

    private void registerDriveCopy(String id, Item source, Item blank, Item broken, int successWeight) {
        var outputs = new ChanceOutputMulti();
        outputs.pool.add(new ChanceOutput(new ItemStack(source, 2), successWeight));
        outputs.pool.add(new ChanceOutput(new ItemStack(broken, 2), 100 - successWeight));
        register(new GenericRecipe(id).setup(18_000, 10_000)
                .setIcon(new ItemStack(source))
                .setNameWrapper("com.copy")
                .inputItems(new ComparableStack(source), new ComparableStack(blank))
                .outputItems(outputs));
    }

}
