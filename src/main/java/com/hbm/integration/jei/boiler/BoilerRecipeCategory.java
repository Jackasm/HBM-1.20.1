package com.hbm.integration.jei.boiler;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.integration.jei.HBMJeiRecipeTypes;
import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Heatable;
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

import java.util.ArrayList;
import java.util.List;

public class BoilerRecipeCategory implements IRecipeCategory<HBMRecipeWrapper> {
    private final IDrawable icon;
    private final boolean solar;

    public BoilerRecipeCategory(IGuiHelper helper, boolean solar) {
        this.solar = solar;
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(
                solar ? ModBlocks.MACHINE_SOLAR_BOILER.get() : ModBlocks.MACHINE_HEAT_BOILER.get()));
    }

    private record Card(FluidTypeHBM input, int inputAmount, FluidTypeHBM output, int outputAmount,
                        int heat, int industrialHeat) implements HBMRecipeWrapper {
        @Override public void setRecipe(IRecipeLayoutBuilder builder, IFocusGroup focuses) {
            builder.addSlot(RecipeIngredientRole.INPUT, 26, 8).setStandardSlotBackground()
                    .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(input, inputAmount));
            builder.addSlot(RecipeIngredientRole.OUTPUT, 118, 8).setStandardSlotBackground()
                    .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(output, outputAmount));
        }
    }

    public static List<HBMRecipeWrapper> getRecipes() {
        List<HBMRecipeWrapper> recipes = new ArrayList<>();
        for (FluidTypeHBM fluid : Fluids.getAllFluids()) {
            if (!fluid.hasTrait(FT_Heatable.class)) continue;
            FT_Heatable trait = fluid.getTrait(FT_Heatable.class);
            double efficiency = trait.getEfficiency(FT_Heatable.HeatingType.BOILER);
            if (efficiency <= 0) continue;
            FT_Heatable.HeatingStep step = trait.getFirstStep();
            int industrialHeat = (int) Math.max(step.heatReq / efficiency, 1);
            recipes.add(new Card(fluid, step.amountReq, step.typeProduced, step.amountProduced,
                    step.heatReq, industrialHeat));
        }
        return recipes;
    }

    public static List<HBMRecipeWrapper> getSolarRecipes() {
        // Солнечный бойлер использует собственное соотношение из TileEntitySolarBoiler.
        return List.of(new Card(Fluids.WATER.get(), 1, Fluids.STEAM.get(), 100, 50, 50));
    }

    @Override public @NotNull RecipeType<HBMRecipeWrapper> getRecipeType() {
        return solar ? HBMJeiRecipeTypes.SOLAR_BOILER : HBMJeiRecipeTypes.BOILER;
    }
    @Override public @NotNull Component getTitle() {
        return (solar ? ModBlocks.MACHINE_SOLAR_BOILER.get() : ModBlocks.MACHINE_HEAT_BOILER.get()).getName();
    }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 166; }
    @Override public int getHeight() { return 62; }

    @Override public void setRecipe(@NotNull IRecipeLayoutBuilder builder,
                                    @NotNull HBMRecipeWrapper recipe, @NotNull IFocusGroup focuses) {
        recipe.setRecipe(builder, focuses);
    }

    @Override public void draw(@NotNull HBMRecipeWrapper recipe, @NotNull IRecipeSlotsView slots,
                               @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        if (!(recipe instanceof Card card)) return;
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, "→", 79, 12, 0x404040, false);
        String inputAmount = card.inputAmount() + " mB";
        String outputAmount = card.outputAmount() + " mB";
        graphics.drawString(font, inputAmount, 34 - font.width(inputAmount) / 2, 30, 0x404040, false);
        graphics.drawString(font, outputAmount, 126 - font.width(outputAmount) / 2, 30, 0x404040, false);
        if (solar || card.heat() == card.industrialHeat()) {
            String heat = card.heat() + " HU";
            graphics.drawString(font, heat, 83 - font.width(heat) / 2, 44, 0x404040, false);
        } else {
            graphics.drawString(font, ModBlocks.MACHINE_HEAT_BOILER.get().getName().append(": " + card.heat() + " HU"),
                    2, 42, 0x404040, false);
            graphics.drawString(font, ModBlocks.MACHINE_INDUSTRIAL_BOILER.get().getName().append(": " + card.industrialHeat() + " HU"),
                    2, 52, 0x404040, false);
        }
    }
}
