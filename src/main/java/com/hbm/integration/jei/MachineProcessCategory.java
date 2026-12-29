package com.hbm.integration.jei;

import com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeWrapper;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.recipes.ChemicalPlantRecipeView;
import com.hbm.inventory.recipes.loader.GenericRecipes;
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

import java.util.List;
import java.util.function.Supplier;

final class MachineProcessCategory implements IRecipeCategory<ChemicalPlantRecipeWrapper> {
    record Machine(RecipeType<ChemicalPlantRecipeWrapper> type, Supplier<ItemStack> stack,
                   Supplier<List<ChemicalPlantRecipeWrapper>> recipes) {
        Machine(String id, Supplier<ItemStack> stack, Supplier<List<ChemicalPlantRecipeWrapper>> recipes) {
            this(RecipeType.create("hbm", id, ChemicalPlantRecipeWrapper.class), stack, recipes);
        }

        Machine(String id, Supplier<ItemStack> stack, GenericRecipes<?> recipes) {
            this(id, stack, () -> recipes.recipeOrderedList.stream()
                    .map(ChemicalPlantRecipeView::of)
                    .map(ChemicalPlantRecipeWrapper::new)
                    .toList());
        }
    }

    private final Machine machine;
    private final IDrawable icon;

    MachineProcessCategory(IGuiHelper helper, Machine machine) {
        this.machine = machine;
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, machine.stack().get());
    }

    @Override public RecipeType<ChemicalPlantRecipeWrapper> getRecipeType() { return machine.type(); }
    @Override public Component getTitle() { return machine.stack().get().getHoverName(); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 176; }
    @Override public int getHeight() { return 139; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ChemicalPlantRecipeWrapper recipe, IFocusGroup focuses) {
        var view = recipe.view();
        int inputColumns = machine.type().getUid().getPath().equals("pedestal") ? 3 : 4;
        for (int i = 0; i < view.inputs().size(); i++) {
            var slot = builder.addSlot(RecipeIngredientRole.INPUT, 8 + 18 * (i % inputColumns),
                    28 + 18 * (i / inputColumns)).setStandardSlotBackground();
            if (!view.inputs().get(i).isEmpty()) slot.addItemStacks(view.inputs().get(i));
        }
        for (int i = 0; i < view.outputSlots().size(); i++) {
            var output = view.outputSlots().get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 116 + 18 * (i % 3), 28 + 18 * (i / 3))
                    .setStandardSlotBackground().addItemStacks(output.options())
                    .addTooltipCallback((slot, tooltip) -> tooltip.addAll(output.details()));
        }
        addFluids(builder, view.inputFluids(), RecipeIngredientRole.INPUT, 8);
        addFluids(builder, view.outputFluids(), RecipeIngredientRole.OUTPUT, 116);
        if (!view.blueprints().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 88, 85)
                    .setStandardSlotBackground().addItemStacks(view.blueprints());
        }
    }

    private static void addFluids(IRecipeLayoutBuilder builder, List<FluidStackHBM> fluids,
                                  RecipeIngredientRole role, int x) {
        for (int i = 0; i < fluids.size(); i++) {
            FluidStackHBM fluid = fluids.get(i);
            builder.addSlot(role, x + 18 * i, 85).setStandardSlotBackground()
                    .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(fluid.type, fluid.fill))
                    .addTooltipCallback((slot, tooltip) -> tooltip.add(Component.literal(fluid.pressure + " PU")));
        }
    }

    @Override
    public void draw(ChemicalPlantRecipeWrapper recipe, IRecipeSlotsView slots,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        var view = recipe.view();
        graphics.drawString(font, font.plainSubstrByWidth(view.name(), getWidth() - 8), 4, 2, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.input"), 8, 15, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.output"), 116, 15, 0x404040, false);
        graphics.drawString(font, "→", 94, 49, 0x404040, false);
        if (view.duration() > 0) graphics.drawString(font, Component.translatable("gui.recipe.duration").append(" · " + view.duration() / 20D + " s"),
                8, 111, 0x404040, false);
        if (view.power() > 0) graphics.drawString(font, Component.translatable("gui.recipe.consumption").append(" · " + view.power() + " HE/t"),
                8, 124, 0x404040, false);
    }
}
