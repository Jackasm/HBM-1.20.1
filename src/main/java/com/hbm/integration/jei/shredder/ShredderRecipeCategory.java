package com.hbm.integration.jei.shredder;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.HBMJeiRecipeTypes;
import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.recipes.ShredderRecipes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ShredderRecipeCategory implements IRecipeCategory<HBMRecipeWrapper> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/machine/gui_shredder.png");
    // Точный цвет фона оригинального фрагмента стрелки (176, 54).
    private static final int PLASTIC_BACKGROUND = 0xFF948F79;

    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable arrow;

    public ShredderRecipeCategory(IGuiHelper helper) {
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(ModBlocks.MACHINE_SHREDDER.get()));
        arrow = helper.createDrawable(TEXTURE, 176, 54, 34, 18);
        slot = helper.createDrawable(TEXTURE, 43, 17, 18, 18);
    }

    public static List<HBMRecipeWrapper> getRecipes() {
        return ShredderRecipes.getDisplayRecipes().stream()
                .<HBMRecipeWrapper>map(recipe -> (builder, focuses) -> {
                    builder.addSlot(RecipeIngredientRole.INPUT, 10, 9)
                            .addItemStack(recipe.input().copy());
                    builder.addSlot(RecipeIngredientRole.OUTPUT, 82, 9)
                            .addItemStack(recipe.output().copy());
                }).toList();
    }

    @Override public @NotNull RecipeType<HBMRecipeWrapper> getRecipeType() {
        return HBMJeiRecipeTypes.SHREDDER;
    }

    @Override public @NotNull Component getTitle() {
        return Component.translatable("block.hbm.machines.machine_shredder");
    }

    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 108; }
    @Override public int getHeight() { return 34; }

    @Override public void setRecipe(@NotNull IRecipeLayoutBuilder builder,
                                    @NotNull HBMRecipeWrapper recipe, @NotNull IFocusGroup focuses) {
        recipe.setRecipe(builder, focuses);
    }

    @Override public void draw(@NotNull HBMRecipeWrapper recipe, @NotNull IRecipeSlotsView slots,
                               @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.fill(0, 0, getWidth(), getHeight(), PLASTIC_BACKGROUND);
        slot.draw(graphics, 9, 8);
        slot.draw(graphics, 81, 8);
        arrow.draw(graphics, 37, 8);
    }
}
