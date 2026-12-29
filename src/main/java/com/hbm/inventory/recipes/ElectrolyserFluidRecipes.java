package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Жидкостный режим электролизёра: один входной флюид разлагается на два выхода
 * плюс твёрдые побочные. В отличие от металлического режима, рецепт выбирается
 * по типу жидкости в баке.
 */
public final class ElectrolyserFluidRecipes {

    public record ElectrolysisRecipe(int amount, FluidStackHBM output1, FluidStackHBM output2,
                                     ItemStack[] byproducts, int duration) {
    }

    private static final Map<FluidTypeHBM, ElectrolysisRecipe> RECIPES = new LinkedHashMap<>();

    private ElectrolyserFluidRecipes() {
    }

    public static Map<FluidTypeHBM, ElectrolysisRecipe> recipes() {
        return RECIPES;
    }

    public static ElectrolysisRecipe get(FluidTypeHBM type) {
        return type == null ? null : RECIPES.get(type);
    }

    public static void registerDefaults() {
        RECIPES.clear();

        RECIPES.put(Fluids.WATER.get(), new ElectrolysisRecipe(2_000,
                new FluidStackHBM(Fluids.HYDROGEN.get(), 200),
                new FluidStackHBM(Fluids.OXYGEN.get(), 200),
                new ItemStack[0], 10));
        RECIPES.put(Fluids.HEAVYWATER.get(), new ElectrolysisRecipe(2_000,
                new FluidStackHBM(Fluids.DEUTERIUM.get(), 200),
                new FluidStackHBM(Fluids.OXYGEN.get(), 200),
                new ItemStack[0], 10));
        RECIPES.put(Fluids.VITRIOL.get(), new ElectrolysisRecipe(1_000,
                new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 500),
                new FluidStackHBM(Fluids.CHLORINE.get(), 500),
                new ItemStack[]{new ItemStack(ModItems.POWDER_IRON.get()),
                        new ItemStack(ModItems.INGOT_MERCURY.get())}, 20));
        RECIPES.put(Fluids.SLOP.get(), new ElectrolysisRecipe(1_000,
                new FluidStackHBM(Fluids.MERCURY.get(), 250),
                new FluidStackHBM(Fluids.NONE.get(), 0),
                new ItemStack[]{new ItemStack(ModItems.NITER.get(), 2),
                        new ItemStack(ModItems.POWDER_LIMESTONE.get(), 2),
                        new ItemStack(ModItems.SULFUR.get())}, 20));
        RECIPES.put(Fluids.REDMUD.get(), new ElectrolysisRecipe(450,
                new FluidStackHBM(Fluids.MERCURY.get(), 150),
                new FluidStackHBM(Fluids.LYE.get(), 50),
                new ItemStack[]{new ItemStack(ModItems.POWDER_TITANIUM.get(), 3),
                        new ItemStack(ModItems.POWDER_IRON.get(), 3),
                        new ItemStack(ModItems.POWDER_ALUMINIUM.get(), 2)}, 20));
        RECIPES.put(Fluids.ALUMINA.get(), new ElectrolysisRecipe(200,
                new FluidStackHBM(Fluids.CARBONDIOXIDE.get(), 100),
                new FluidStackHBM(Fluids.NONE.get(), 0),
                new ItemStack[]{new ItemStack(ModItems.POWDER_ALUMINIUM.get(), 7),
                        new ItemStack(ModItems.FLUORITE.get(), 2)}, 40));
        RECIPES.put(Fluids.POTASSIUM_CHLORIDE.get(), new ElectrolysisRecipe(250,
                new FluidStackHBM(Fluids.CHLORINE.get(), 125),
                new FluidStackHBM(Fluids.NONE.get(), 0),
                new ItemStack[]{new ItemStack(ModItems.DUST.get())}, 20));
        RECIPES.put(Fluids.CALCIUM_CHLORIDE.get(), new ElectrolysisRecipe(250,
                new FluidStackHBM(Fluids.CHLORINE.get(), 125),
                new FluidStackHBM(Fluids.CALCIUM_SOLUTION.get(), 125),
                new ItemStack[0], 20));
    }
}
