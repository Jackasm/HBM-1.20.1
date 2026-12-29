package com.hbm.integration.jei.rockmill;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.integration.jei.HBMJeiRecipeTypes;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.recipes.RockMillRecipeView;
import com.hbm.inventory.recipes.RockMillRecipes;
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
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class RockMillRecipeCategory implements IRecipeCategory<RockMillRecipeView> {
    private static final int PLASTIC_BACKGROUND = 0xFF948F79;
    private final IDrawable icon;

    public RockMillRecipeCategory(IGuiHelper helper) {
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.MACHINE_ROCKMILL.get()));
    }

    public static List<RockMillRecipeView> getRecipes() {
        return RockMillRecipes.INSTANCE.recipeOrderedList.stream().map(RockMillRecipeView::of).toList();
    }

    @Override public @NotNull RecipeType<RockMillRecipeView> getRecipeType() {
        return HBMJeiRecipeTypes.ROCK_MILL;
    }

    @Override public @NotNull Component getTitle() { return ModBlocks.MACHINE_ROCKMILL.get().getName(); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 176; }
    @Override public int getHeight() { return 118; }

    @Override public void setRecipe(@NotNull IRecipeLayoutBuilder builder,
            @NotNull RockMillRecipeView recipe, @NotNull IFocusGroup focuses) {
        for (int i = 0; i < recipe.inputs().size(); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, 8 + 18 * i, 30)
                    .setStandardSlotBackground().addItemStacks(recipe.inputs().get(i));
        }
        for (int i = 0; i < recipe.outputs().size(); i++) {
            var output = recipe.outputs().get(i);
            // Один слот на группу: JEI индексирует все возможные результаты,
            // а подсказка показывает их реальные вероятности.
            var slot = builder.addSlot(RecipeIngredientRole.OUTPUT, 116 + 18 * i, 30)
                    .setStandardSlotBackground().addItemStacks(output.stacks());
            if (output.random()) slot.addTooltipCallback((view, tooltip) -> tooltip.addAll(output.details()));
        }
        fluids(builder, recipe.inputFluids(), RecipeIngredientRole.INPUT, 8);
        fluids(builder, recipe.outputFluids(), RecipeIngredientRole.OUTPUT, 116);
        if (!recipe.blueprints().isEmpty()) builder.addSlot(RecipeIngredientRole.CATALYST, 80, 76)
                .setStandardSlotBackground().addItemStacks(recipe.blueprints());
    }

    private static void fluids(IRecipeLayoutBuilder builder, List<FluidStackHBM> fluids,
                               RecipeIngredientRole role, int x) {
        for (int i = 0; i < fluids.size(); i++) {
            FluidStackHBM fluid = fluids.get(i);
            builder.addSlot(role, x + 18 * i, 54).setStandardSlotBackground()
                    .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(fluid.type, fluid.fill))
                    .addTooltipCallback((slot, tooltip) -> tooltip.add(Component.literal(fluid.pressure + " PU")));
        }
    }

    @Override public void draw(@NotNull RockMillRecipeView recipe, @NotNull IRecipeSlotsView slots,
            @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.fill(0, 0, getWidth(), getHeight(), PLASTIC_BACKGROUND);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, font.plainSubstrByWidth(recipe.name(), 168), 4, 3, 0x303030, false);
        graphics.drawString(font, Component.translatable("gui.recipe.input"), 8, 17, 0x303030, false);
        graphics.drawString(font, Component.translatable("gui.recipe.output"), 116, 17, 0x303030, false);
        graphics.drawString(font, "→", 81, 43, 0x303030, false);
        if (recipe.outputs().stream().anyMatch(RockMillRecipeView.Output::random)) {
            var label = Component.translatable("hbm.text.one_of").getString();
            graphics.drawString(font, font.plainSubstrByWidth(label, 56), 116, 76, 0x303030, false);
        }
        graphics.drawString(font, Component.translatable("gui.recipe.duration").append(": "
                + recipe.duration() / 20D + " s"), 8, 96, 0x303030, false);
        graphics.drawString(font, Component.translatable("gui.recipe.consumption").append(": "
                + recipe.power() + " HE/t"), 8, 107, 0x303030, false);
    }
}
