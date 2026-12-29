package com.hbm.integration.jei.intake;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.integration.jei.HBMJeiRecipeTypes;
import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.machine.TileEntityMachineIntake;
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

/** Получение воздуха из окружающей среды без расходуемого ингредиента. */
public class IntakeRecipeCategory implements IRecipeCategory<HBMRecipeWrapper> {
    private final IDrawable icon;

    public IntakeRecipeCategory(IGuiHelper helper) {
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(ModBlocks.MACHINE_INTAKE.get()));
    }

    public static List<HBMRecipeWrapper> getRecipes() {
        HBMRecipeWrapper recipe = (builder, focuses) -> {
            builder.addSlot(RecipeIngredientRole.CATALYST, 14, 8)
                    .setStandardSlotBackground().addItemStack(new ItemStack(ModBlocks.MACHINE_INTAKE.get()));
            builder.addSlot(RecipeIngredientRole.OUTPUT, 112, 8)
                    .setStandardSlotBackground().addIngredient(FluidColorIngredient.TYPE,
                            FluidColorIngredient.fromFluid(Fluids.AIR.get(), TileEntityMachineIntake.AIR_CAPACITY));
        };
        return List.of(recipe);
    }

    @Override public @NotNull RecipeType<HBMRecipeWrapper> getRecipeType() { return HBMJeiRecipeTypes.INTAKE; }
    @Override public @NotNull Component getTitle() {
        return Component.translatable("block.hbm.machines.machine_intake");
    }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 160; }
    @Override public int getHeight() { return 62; }

    @Override public void setRecipe(@NotNull IRecipeLayoutBuilder builder,
                                    @NotNull HBMRecipeWrapper recipe, @NotNull IFocusGroup focuses) {
        recipe.setRecipe(builder, focuses);
    }

    @Override public void draw(@NotNull HBMRecipeWrapper recipe, @NotNull IRecipeSlotsView slots,
                               @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, "→", 65, 12, 0x404040, false);
        graphics.drawString(font, Component.translatable("jei.hbm.intake.ambient"), 5, 30, 0x404040, false);
        graphics.drawString(font, Component.translatable("jei.hbm.intake.power",
                TileEntityMachineIntake.POWER_PER_TICK), 5, 42, 0x404040, false);
        graphics.drawString(font, Component.translatable("jei.hbm.intake.output",
                TileEntityMachineIntake.AIR_CAPACITY), 5, 52, 0x404040, false);
    }
}
