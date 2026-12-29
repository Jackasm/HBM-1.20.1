package com.hbm.integration.jei;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.CyclotronRecipes.Entry;
import com.hbm.tileentity.machine.TileEntityMachineCyclotron;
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
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

public final class CyclotronRecipeCategory implements IRecipeCategory<Entry> {
    private final IDrawable background, icon;
    public CyclotronRecipeCategory(IGuiHelper helper) {
        background = helper.createBlankDrawable(160, 76);
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.MACHINE_CYCLOTRON.get()));
    }
    @Override public RecipeType<Entry> getRecipeType() { return HBMJeiRecipeTypes.CYCLOTRON; }
    @Override public Component getTitle() { return ModBlocks.MACHINE_CYCLOTRON.get().getName(); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 160; }
    @Override public int getHeight() { return 76; }
    @Override @SuppressWarnings("unchecked")
    public void setRecipe(IRecipeLayoutBuilder builder, Entry recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 8, 24).setStandardSlotBackground().addItemStack(new ItemStack(recipe.particle()));
        var input = builder.addSlot(RecipeIngredientRole.INPUT, 30, 24).setStandardSlotBackground();
        if (recipe.input() instanceof Item item) input.addItemStack(new ItemStack(item));
        else BuiltInRegistries.ITEM.getTag((TagKey<Item>) recipe.input()).ifPresent(tag ->
                input.addItemStacks(tag.stream().map(h -> new ItemStack(h.value())).toList()));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 104, 24).setStandardSlotBackground().addItemStack(new ItemStack(recipe.output()));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 126, 24).setStandardSlotBackground()
                .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(Fluids.AMAT.get(), recipe.antimatter()));
    }
    @Override public void draw(Entry recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        background.draw(graphics);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, Component.translatable("gui.recipe.input"), 8, 8, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.output"), 104, 8, 0x404040, false);
        graphics.drawString(font, "→", 73, 28, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.duration").append(": " + TileEntityMachineCyclotron.DURATION / 20D + " s"), 8, 49, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.recipe.consumption").append(": " + TileEntityMachineCyclotron.BASE_CONSUMPTION + " HE/t"), 8, 62, 0x404040, false);
    }
}
