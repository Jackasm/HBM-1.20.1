package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Нефтепереработка Oil 1: нагретая нефть → четыре фракции плюс твёрдый остаток.
 *
 * <p>Вход всегда 100 мБ за операцию, 5 HE; выходы — проценты от 100 мБ,
 * поэтому 50/25/15/10 мБ. Числа — из 1.7.10 {@code RefineryRecipes},
 * включая твёрдый побочный продукт: сера на нефти, смола на крекинге.</p>
 */
public class RefineryRecipes {

    public record RefineryRecipe(FluidStackHBM[] outputs, ItemStack solid) {}

    public static final Map<FluidTypeHBM, RefineryRecipe> recipes = new HashMap<>();

    /** Вызывается один раз при инициализации. */
    public static void register() {
        recipes.put(Fluids.HOTOIL.get(), new RefineryRecipe(
                new FluidStackHBM[]{
                        new FluidStackHBM(Fluids.HEAVYOIL.get(), 50),
                        new FluidStackHBM(Fluids.NAPHTHA.get(), 25),
                        new FluidStackHBM(Fluids.LIGHTOIL.get(), 15),
                        new FluidStackHBM(Fluids.PETROLEUM.get(), 10),
                },
                new ItemStack(ModItems.SULFUR.get())));

        recipes.put(Fluids.HOTCRACKOIL.get(), new RefineryRecipe(
                new FluidStackHBM[]{
                        new FluidStackHBM(Fluids.NAPHTHA_CRACK.get(), 40),
                        new FluidStackHBM(Fluids.LIGHTOIL_CRACK.get(), 30),
                        new FluidStackHBM(Fluids.AROMATICS.get(), 15),
                        new FluidStackHBM(Fluids.UNSATURATEDS.get(), 15),
                },
                new ItemStack(ModItems.OIL_TAR_CRACK.get())));

        recipes.put(Fluids.HOTOIL_DS.get(), new RefineryRecipe(
                new FluidStackHBM[]{
                        new FluidStackHBM(Fluids.HEAVYOIL.get(), 30),
                        new FluidStackHBM(Fluids.NAPHTHA_DS.get(), 35),
                        new FluidStackHBM(Fluids.LIGHTOIL_DS.get(), 20),
                        new FluidStackHBM(Fluids.UNSATURATEDS.get(), 15),
                },
                new ItemStack(ModItems.OIL_TAR_PARAFFIN.get())));

        recipes.put(Fluids.HOTCRACKOIL_DS.get(), new RefineryRecipe(
                new FluidStackHBM[]{
                        new FluidStackHBM(Fluids.NAPHTHA_DS.get(), 35),
                        new FluidStackHBM(Fluids.LIGHTOIL_DS.get(), 35),
                        new FluidStackHBM(Fluids.AROMATICS.get(), 15),
                        new FluidStackHBM(Fluids.UNSATURATEDS.get(), 15),
                },
                new ItemStack(ModItems.OIL_TAR_PARAFFIN.get())));
    }

    public static RefineryRecipe getRefinery(FluidTypeHBM input) {
        return recipes.get(input);
    }
}
