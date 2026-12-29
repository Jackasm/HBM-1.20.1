package com.hbm.inventory.recipes;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;

import java.util.HashMap;
import java.util.Map;

/**
 * Крекинг Oil 2: жидкость + пар → две жидкости и отработанный пар.
 *
 * <p>Расход всегда 100 мБ входа и 200 мБ пара, на выходе 2 мБ SPENTSTEAM.
 * Числа — из 1.7.10 {@code CrackingRecipes}, включая входы, где второго
 * выхода нет ({@code NONE}).</p>
 */
public class CrackingRecipes {

    /** Выход 1 и 2 с объёмами; второй может быть NONE с нулём. */
    public record CrackingRecipe(FluidTypeHBM out1, int fill1, FluidTypeHBM out2, int fill2) {}

    public static final Map<FluidTypeHBM, CrackingRecipe> recipes = new HashMap<>();

    /** Вызывается один раз при инициализации. */
    public static void register() {
        put(Fluids.OIL, Fluids.CRACKOIL, 80, Fluids.PETROLEUM, 20);
        put(Fluids.BITUMEN, Fluids.OIL, 80, Fluids.AROMATICS, 20);
        put(Fluids.SMEAR, Fluids.NAPHTHA, 60, Fluids.PETROLEUM, 40);
        put(Fluids.GAS, Fluids.PETROLEUM, 30, Fluids.UNSATURATEDS, 20);
        put(Fluids.DIESEL, Fluids.KEROSENE, 40, Fluids.PETROLEUM, 30);
        put(Fluids.DIESEL_CRACK, Fluids.KEROSENE, 40, Fluids.PETROLEUM, 30);
        put(Fluids.KEROSENE, Fluids.PETROLEUM, 60, Fluids.NONE, 0);
        put(Fluids.WOODOIL, Fluids.HEATINGOIL, 40, Fluids.AROMATICS, 10);
        put(Fluids.XYLENE, Fluids.AROMATICS, 80, Fluids.PETROLEUM, 20);
        put(Fluids.HEATINGOIL_VACUUM, Fluids.HEATINGOIL, 80, Fluids.REFORMGAS, 20);
        put(Fluids.REFORMATE, Fluids.UNSATURATEDS, 40, Fluids.REFORMGAS, 60);
        put(Fluids.BIOGAS, Fluids.PETROLEUM, 20, Fluids.AROMATICS, 20);
    }

    private static void put(net.minecraftforge.registries.RegistryObject<FluidTypeHBM> in,
                            net.minecraftforge.registries.RegistryObject<FluidTypeHBM> out1, int fill1,
                            net.minecraftforge.registries.RegistryObject<FluidTypeHBM> out2, int fill2) {
        recipes.put(in.get(), new CrackingRecipe(out1.get(), fill1, out2.get(), fill2));
    }

    public static CrackingRecipe getCracking(FluidTypeHBM input) {
        return recipes.get(input);
    }
}
