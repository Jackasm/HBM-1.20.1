package com.hbm.integration.jei.casting;

import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.integration.jei.MaterialIngredient;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.ItemStack;

public class CastingRecipeWrapper implements HBMRecipeWrapper {

    private final ItemStack mold;
    private final MaterialIngredient material;
    private final ItemStack output;
    private final int coolant;

    public CastingRecipeWrapper(ItemStack mold, MaterialIngredient material, ItemStack output) {
        this(mold, material, output, 0);
    }

    public CastingRecipeWrapper(ItemStack mold, MaterialIngredient material, ItemStack output, int coolant) {
        this.coolant = coolant;
        this.mold = mold;
        this.material = material;
        this.output = output;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, IFocusGroup focuses) {
        // Слот для формы
        if (!mold.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 30, 24)
                    .addItemStack(mold);
        }

        // Слот для материала (жидкость)
        if (material != null) {
            builder.addSlot(RecipeIngredientRole.INPUT, 57, 24)
                    .addIngredient(MaterialIngredient.TYPE, material);
        }

        if (coolant > 0) {
            addFluid(builder, RecipeIngredientRole.INPUT, 57, com.hbm.inventory.fluid.Fluids.WATER.get());
            addFluid(builder, RecipeIngredientRole.OUTPUT, 101, com.hbm.inventory.fluid.Fluids.SPENTSTEAM.get());
        }
        // Выходной предмет
        if (!output.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 101, 24)
                    .addItemStack(output);
        }
    }

    private void addFluid(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x,
                          com.hbm.inventory.fluid.FluidTypeHBM fluid) {
        builder.addSlot(role, x, 44).setStandardSlotBackground().addIngredient(
                com.hbm.integration.jei.FluidColorIngredient.TYPE,
                com.hbm.integration.jei.FluidColorIngredient.fromFluid(fluid, coolant));
    }
}