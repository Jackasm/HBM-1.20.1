package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;

import java.util.HashMap;
import java.util.Map;

/** Вакуумная переработка Oil 3: вход 100 мБ -> 40/25/20/15 мБ фракций. */
public class VacuumRefineryRecipes {

    public record VacuumRecipe(FluidStackHBM[] outputs) {}

    public static final Map<FluidTypeHBM, VacuumRecipe> recipes = new HashMap<>();

    public static void register() {
        recipes.put(Fluids.OIL.get(), new VacuumRecipe(new FluidStackHBM[]{
                new FluidStackHBM(Fluids.HEAVYOIL_VACUUM.get(), 40),
                new FluidStackHBM(Fluids.REFORMATE.get(), 25),
                new FluidStackHBM(Fluids.LIGHTOIL_VACUUM.get(), 20),
                new FluidStackHBM(Fluids.SOURGAS.get(), 15),
        }));
        recipes.put(Fluids.OIL_DS.get(), new VacuumRecipe(new FluidStackHBM[]{
                new FluidStackHBM(Fluids.HEAVYOIL_VACUUM.get(), 40),
                new FluidStackHBM(Fluids.REFORMATE.get(), 25),
                new FluidStackHBM(Fluids.LIGHTOIL_VACUUM.get(), 20),
                new FluidStackHBM(Fluids.REFORMGAS.get(), 15),
        }));
    }

    public static VacuumRecipe getVacuum(FluidTypeHBM input) {
        return recipes.get(input);
    }
}