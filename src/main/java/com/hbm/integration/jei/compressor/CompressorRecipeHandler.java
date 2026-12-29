package com.hbm.integration.jei.compressor;

import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.recipes.CompressorRecipes;
import com.hbm.items.machine.ItemFluidIcon;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Рецепты сжатия для JEI: пять записей эталона. */
public class CompressorRecipeHandler {

    public static List<HBMRecipeWrapper> getRecipes() {
        List<HBMRecipeWrapper> recipes = new ArrayList<>();

        for (Map.Entry<com.hbm.util.Tuple.Pair<com.hbm.inventory.fluid.FluidTypeHBM, Integer>,
                CompressorRecipes.CompressorRecipe> entry : CompressorRecipes.recipes.entrySet()) {
            ItemStack input = ItemFluidIcon.make(entry.getKey().key(), entry.getValue().inputAmount(), entry.getKey().value());
            FluidStackHBM out = entry.getValue().output();
            ItemStack output = ItemFluidIcon.make(out.type, out.fill, out.pressure);
            recipes.add(new CompressorRecipeWrapper(input, output));
        }

        return recipes;
    }
}
