package com.hbm.integration.jei.assembly;

import com.hbm.integration.jei.HBMJeiRecipeTypes;
import com.hbm.items.ModItems;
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
import org.jetbrains.annotations.NotNull;

public final class AssemblyRecipeCategory implements IRecipeCategory<AssemblyRecipeCard> {
    private final IDrawable icon;

    public AssemblyRecipeCategory(IGuiHelper helper) {
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                ModItems.MACHINE_ASSEMBLY_MACHINE.get().getDefaultInstance());
    }

    @Override public @NotNull RecipeType<AssemblyRecipeCard> getRecipeType() {
        return HBMJeiRecipeTypes.ASSEMBLY_MACHINE;
    }

    @Override public @NotNull Component getTitle() {
        return ModItems.MACHINE_ASSEMBLY_MACHINE.get().getDefaultInstance().getHoverName();
    }

    @Override public @NotNull IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 176; }
    @Override public int getHeight() { return 124; }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull AssemblyRecipeCard card,
                          @NotNull IFocusGroup focuses) {
        card.setRecipe(builder);
    }

    @Override
    public void draw(@NotNull AssemblyRecipeCard card, @NotNull IRecipeSlotsView slots,
                     @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        var view = card.view();
        graphics.drawString(font, font.plainSubstrByWidth(view.name(), 170), 3, 2, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.input"), 8, 17, 0x404040, false);
        Component output = Component.translatable("gui.recipe.output");
        graphics.drawString(font, output, 172 - font.width(output), 17, 0x404040, false);
        graphics.drawString(font, "→", 120, 43, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.duration")
                .append(": " + view.duration() / 20D + " s"), 8, 99, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.consumption")
                .append(": " + view.power() + " HE/t"), 8, 112, 0x404040, false);
    }
}
