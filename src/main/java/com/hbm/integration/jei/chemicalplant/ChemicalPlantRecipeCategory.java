package com.hbm.integration.jei.chemicalplant;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.HBMJeiRecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Химический завод: три предмета и три жидкости с каждой стороны, чертёж не расходуется. */
public final class ChemicalPlantRecipeCategory implements IRecipeCategory<ChemicalPlantRecipeWrapper> {
    private final IDrawable background;
    private final IDrawable icon;
    public ChemicalPlantRecipeCategory(IGuiHelper helper) {
        background = helper.createBlankDrawable(176, 126);
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(ModBlocks.MACHINE_CHEMICAL_PLANT.get()));
    }
    @Override public @NotNull RecipeType<ChemicalPlantRecipeWrapper> getRecipeType() {
        return HBMJeiRecipeTypes.CHEMICAL_PLANT;
    }
    @Override public @NotNull Component getTitle() {
        return ModBlocks.MACHINE_CHEMICAL_PLANT.get().getName();
    }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 176; }
    @Override public int getHeight() { return 126; }
    @Override public void setRecipe(@NotNull IRecipeLayoutBuilder builder,
            @NotNull ChemicalPlantRecipeWrapper recipe, @NotNull IFocusGroup focuses) {
        recipe.setRecipe(builder, focuses);
    }
    @Override public void draw(@NotNull ChemicalPlantRecipeWrapper recipe, @NotNull IRecipeSlotsView slots,
            @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        background.draw(graphics);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, font.plainSubstrByWidth(recipe.view().name(), 172), 2, 1, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.input"), 8, 17, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.output"), 116, 17, 0x404040, false);
        graphics.drawString(font, "→", 81, 43, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.duration").append(": "
                + recipe.view().duration() / 20D + " s"), 8, 100, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.consumption").append(": "
                + recipe.view().power() + " HE/t"), 8, 113, 0x404040, false);
    }
}
