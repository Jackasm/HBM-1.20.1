package com.hbm.integration.jei.casting;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.HBMJeiRecipeTypes;
import com.hbm.integration.jei.HBMRecipeWrapper;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.RefStrings.MODID;
import static com.hbm.util.ResLocation.ResLocation;

public class CastingRecipeCategory implements IRecipeCategory<HBMRecipeWrapper> {

    public static final RecipeType<HBMRecipeWrapper> TYPE = HBMJeiRecipeTypes.CASTING;

    public static final RecipeType<HBMRecipeWrapper> STRAND = RecipeType.create(MODID, "strand_casting", HBMRecipeWrapper.class);
    private final boolean continuous;
    private final IDrawable background;
    private final IDrawable icon;

    public CastingRecipeCategory(IGuiHelper guiHelper) {
        this(guiHelper, false);
    }

    public CastingRecipeCategory(IGuiHelper guiHelper, boolean continuous) {
        this.continuous = continuous;
        this.background = guiHelper.createDrawable(
                ResLocation(MODID, "textures/gui/jei/gui_casting.png"),
                0, 0, 158, 64
        );
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                continuous ? com.hbm.items.ModItems.MACHINE_STRAND_CASTER_ITEM.get().getDefaultInstance()
                        : new ItemStack(ModBlocks.FOUNDRY_MOLD.get()));
    }

    @Override
    public @NotNull RecipeType<HBMRecipeWrapper> getRecipeType() {
        return continuous ? STRAND : TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return continuous ? com.hbm.items.ModItems.MACHINE_STRAND_CASTER_ITEM.get().getDescription()
                : Component.translatable("jei.casting");
    }

    @Override
    public void draw(@NotNull HBMRecipeWrapper recipe, @NotNull mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
                     @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY) {
        this.background.draw(guiGraphics);
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, HBMRecipeWrapper recipe, @NotNull IFocusGroup focuses) {
        recipe.setRecipe(builder, focuses);
    }

    @Override
    public int getWidth() {
        return 158;
    }

    @Override
    public int getHeight() {
        return 64;
    }
}