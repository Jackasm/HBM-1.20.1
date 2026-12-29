package com.hbm.inventory.recipes;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;

import java.util.HashMap;
import java.util.Map;

/**
 * Гидроочистка Oil 4: 100 мБ входа + водород → очищенная жидкость и серный газ.
 *
 * <p>Водород расходуется с давлением 1 — это записано в рецепте отдельным
 * полем. Числа — из 1.7.10 {@code HydrotreatingRecipes}.</p>
 */
public class HydrotreatingRecipes {

    /** hydrogen — сколько H₂ нужно и под каким давлением; out/gas — выходы. */
    public record HydroRecipe(int hydrogenFill, int hydrogenPressure,
                              FluidTypeHBM out, int outFill,
                              FluidTypeHBM gas, int gasFill) {}

    public static final Map<FluidTypeHBM, HydroRecipe> recipes = new HashMap<>();

    public static void register() {
        put(Fluids.OIL, 5, Fluids.OIL_DS, 90, 15);
        put(Fluids.CRACKOIL, 5, Fluids.CRACKOIL_DS, 90, 15);
        put(Fluids.GAS, 5, Fluids.PETROLEUM, 80, 15);
        put(Fluids.DIESEL_CRACK, 10, Fluids.DIESEL, 80, 30);
        put(Fluids.DIESEL_CRACK_REFORM, 10, Fluids.DIESEL_REFORM, 80, 30);
        put(Fluids.COALOIL, 10, Fluids.COALGAS, 80, 15);
    }

    private static void put(net.minecraftforge.registries.RegistryObject<FluidTypeHBM> in,
                            int hydrogen, net.minecraftforge.registries.RegistryObject<FluidTypeHBM> out,
                            int outFill, int gasFill) {
        recipes.put(in.get(), new HydroRecipe(hydrogen, 1, out.get(), outFill, Fluids.SOURGAS.get(), gasFill));
    }

    public static HydroRecipe getOutput(FluidTypeHBM input) {
        return recipes.get(input);
    }
}