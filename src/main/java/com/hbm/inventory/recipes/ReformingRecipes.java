package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;

import java.util.HashMap;
import java.util.Map;

/**
 * Риформинг Oil 5: 100 мБ входа → три выхода.
 *
 * <p>Каждая запись — три выхода с объёмами; питание 20 000 HE за операцию и
 * каталитический конвертер в слоте 10. Числа — из 1.7.10
 * {@code ReformingRecipes}.</p>
 */
public class ReformingRecipes {

    public record ReformRecipe(FluidStackHBM[] outputs) {}

    public static final Map<FluidTypeHBM, ReformRecipe> recipes = new HashMap<>();

    public static void register() {
        put(Fluids.HEATINGOIL, Fluids.NAPHTHA, 50, Fluids.PETROLEUM, 15, Fluids.HYDROGEN, 10);
        put(Fluids.NAPHTHA, Fluids.REFORMATE, 50, Fluids.PETROLEUM, 15, Fluids.HYDROGEN, 10);
        put(Fluids.NAPHTHA_CRACK, Fluids.REFORMATE, 50, Fluids.AROMATICS, 10, Fluids.HYDROGEN, 5);
        put(Fluids.NAPHTHA_COKER, Fluids.REFORMATE, 50, Fluids.REFORMGAS, 10, Fluids.HYDROGEN, 5);
        put(Fluids.LIGHTOIL, Fluids.AROMATICS, 50, Fluids.REFORMGAS, 10, Fluids.HYDROGEN, 15);
        put(Fluids.LIGHTOIL_CRACK, Fluids.AROMATICS, 50, Fluids.REFORMGAS, 5, Fluids.HYDROGEN, 20);
        put(Fluids.PETROLEUM, Fluids.UNSATURATEDS, 85, Fluids.REFORMGAS, 10, Fluids.HYDROGEN, 5);
        put(Fluids.SOURGAS, Fluids.SULFURIC_ACID, 75, Fluids.PETROLEUM, 10, Fluids.HYDROGEN, 15);
        put(Fluids.CHOLESTEROL, Fluids.ESTRADIOL, 50, Fluids.REFORMGAS, 35, Fluids.HYDROGEN, 15);
    }

    private static void put(net.minecraftforge.registries.RegistryObject<FluidTypeHBM> in,
                            net.minecraftforge.registries.RegistryObject<FluidTypeHBM> out1, int fill1,
                            net.minecraftforge.registries.RegistryObject<FluidTypeHBM> out2, int fill2,
                            net.minecraftforge.registries.RegistryObject<FluidTypeHBM> out3, int fill3) {
        recipes.put(in.get(), new ReformRecipe(new FluidStackHBM[]{
                new FluidStackHBM(out1.get(), fill1),
                new FluidStackHBM(out2.get(), fill2),
                new FluidStackHBM(out3.get(), fill3),
        }));
    }

    public static ReformRecipe getOutput(FluidTypeHBM input) {
        return recipes.get(input);
    }
}