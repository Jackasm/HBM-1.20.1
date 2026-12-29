package com.hbm.integration.jei.compressor;

import com.hbm.integration.jei.HBMRecipeWrapper;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.ItemStack;

/**
 * Один рецепт сжатия для JEI: входная жидкость с давлением → выходная.
 *
 * <p>Общее правило «та же жидкость, давление +1» в JEI не показывается: оно
 * описывает любое ведро любой жидкости, и списком его не изобразить. В категории
 * только пять записей с особым выходом.</p>
 */
public class CompressorRecipeWrapper implements HBMRecipeWrapper {

    private static final int INPUT_X = 40;
    private static final int INPUT_Y = 30;
    private static final int OUTPUT_X = 100;
    private static final int OUTPUT_Y = 30;

    private final ItemStack input;
    private final ItemStack output;

    public CompressorRecipeWrapper(ItemStack input, ItemStack output) {
        this.input = input;
        this.output = output;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X, INPUT_Y).addItemStack(input);
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y).addItemStack(output);
    }
}
