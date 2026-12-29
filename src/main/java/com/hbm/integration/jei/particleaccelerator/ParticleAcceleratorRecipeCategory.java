package com.hbm.integration.jei.particleaccelerator;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.HBMJeiRecipeTypes;
import com.hbm.inventory.recipes.ParticleAcceleratorRecipes.Recipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class ParticleAcceleratorRecipeCategory implements IRecipeCategory<Recipe> {
    private final IDrawable icon;
    private final IDrawable slot;

    public ParticleAcceleratorRecipeCategory(IGuiHelper helper) {
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.PA_DETECTOR.get()));
        slot = helper.getSlotDrawable();
    }

    @Override public RecipeType<Recipe> getRecipeType() { return HBMJeiRecipeTypes.PARTICLE_ACCELERATOR; }
    @Override public Component getTitle() { return Component.translatable("block.hbm.machines.pa_detector"); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 160; }
    @Override public int getHeight() { return 55; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 17, 7).addIngredients(recipe.input1());
        builder.addSlot(RecipeIngredientRole.INPUT, 53, 7).addIngredients(recipe.input2());
        if (!recipe.output1().isEmpty())
            builder.addSlot(RecipeIngredientRole.OUTPUT, 101, 7).addItemStack(recipe.output1());
        if (!recipe.output2().isEmpty())
            builder.addSlot(RecipeIngredientRole.OUTPUT, 137, 7).addItemStack(recipe.output2());
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        slot.draw(graphics, 16, 6);
        slot.draw(graphics, 52, 6);
        if (!recipe.output1().isEmpty()) slot.draw(graphics, 100, 6);
        if (!recipe.output2().isEmpty()) slot.draw(graphics, 136, 6);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, "+", 38, 11, 0x404040, false);
        graphics.drawString(font, "→", 79, 11, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.hbm.pa.momentum", recipe.momentum()), 6, 34, 0x404040, false);
    }
}
