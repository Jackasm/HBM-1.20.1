package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.util.Tuple.Pair;

import java.util.HashMap;
import java.util.Map;

/**
 * Сжатие жидкостей: что компрессор делает с жидкостью при заданном давлении.
 *
 * <p>Ключ — пара «жидкость + давление на входе», значение — что получится на выходе.
 * Нет записи — работает общее правило эталона: та же жидкость, но давление на единицу
 * выше (1.7.10, {@code TileEntityMachineCompressorBase.setupTanks}).</p>
 *
 * <p>Набор записей — из 1.7.10 {@code CompressorRecipes.registerDefaults()}, байт в байт.</p>
 */
public class CompressorRecipes {

    public static final Map<Pair<FluidTypeHBM, Integer>, CompressorRecipe> recipes = new HashMap<>();

    /** Вызывается один раз при инициализации, как {@link FractionRecipes#register()}. */
    public static void register() {
        recipes.put(Pair.of(Fluids.PETROLEUM.get(), 0),
                new CompressorRecipe(2_000, new FluidStackHBM(Fluids.PETROLEUM.get(), 2_000, 1), 20));
        recipes.put(Pair.of(Fluids.PETROLEUM.get(), 1),
                new CompressorRecipe(2_000, new FluidStackHBM(Fluids.LPG.get(), 1_000, 0), 20));

        recipes.put(Pair.of(Fluids.BLOOD.get(), 3),
                new CompressorRecipe(1_000, new FluidStackHBM(Fluids.HEAVYOIL.get(), 250, 0), 200));

        recipes.put(Pair.of(Fluids.PERFLUOROMETHYL.get(), 0),
                new CompressorRecipe(1_000, new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 1_000, 1), 50));
        recipes.put(Pair.of(Fluids.PERFLUOROMETHYL.get(), 1),
                new CompressorRecipe(1_000, new FluidStackHBM(Fluids.PERFLUOROMETHYL_COLD.get(), 1_000, 0), 50));
    }

    public static CompressorRecipe get(FluidTypeHBM type, int pressure) {
        return recipes.get(Pair.of(type, pressure));
    }

    /** Давление на выходе: у рецепта своё, иначе вход + 1. */
    public static int outputPressure(FluidTypeHBM type, int pressure) {
        CompressorRecipe recipe = get(type, pressure);
        return recipe == null ? pressure + 1 : recipe.output().pressure;
    }

    /** Тип на выходе: у рецепта свой, иначе тот же. */
    public static FluidTypeHBM outputType(FluidTypeHBM type, int pressure) {
        CompressorRecipe recipe = get(type, pressure);
        return recipe == null ? type : recipe.output().type;
    }

    public record CompressorRecipe(int inputAmount, FluidStackHBM output, int duration) {}
}
