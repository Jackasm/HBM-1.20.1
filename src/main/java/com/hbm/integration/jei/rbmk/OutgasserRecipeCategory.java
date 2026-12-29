package com.hbm.integration.jei.rbmk;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.inventory.recipes.OutgasserRecipes.DisplayRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class OutgasserRecipeCategory implements IRecipeCategory<DisplayRecipe> {
    public static final RecipeType<DisplayRecipe> TYPE = RecipeType.create("hbm", "rbmk_irradiation", DisplayRecipe.class);
    private final IDrawableStatic background;
    private final IDrawable icon;

    public OutgasserRecipeCategory(IGuiHelper gui) {
        background = gui.createDrawable(new ResourceLocation("hbm", "textures/gui/gui_rbmk_outgasser.png"), 39, 20, 98, 68);
        icon = gui.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.RBMK_OUTGASSER.get()));
    }

    @Override public RecipeType<DisplayRecipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return ModBlocks.RBMK_OUTGASSER.get().getName(); }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder layout, DisplayRecipe recipe, IFocusGroup focuses) {
        layout.addSlot(RecipeIngredientRole.INPUT, 9, 25).addItemStacks(recipe.inputs());
        var product = recipe.product();
        if (!product.item().isEmpty()) {
            layout.addSlot(RecipeIngredientRole.OUTPUT, 73, 49).addItemStack(product.item());
        }
        if (product.fluid() != null) {
            layout.addSlot(RecipeIngredientRole.OUTPUT, 73, 14)
                    .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(product.fluid(), product.amount()));
        }
    }
}