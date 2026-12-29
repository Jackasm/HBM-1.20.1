package com.hbm.integration.jei.arcfurnace;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.HBMJeiRecipeTypes;
import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.integration.jei.MaterialIngredient;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.recipes.ArcFurnaceRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemScraps;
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

public final class ArcFurnaceRecipeCategory implements IRecipeCategory<HBMRecipeWrapper> {
    private final IDrawable icon;

    public ArcFurnaceRecipeCategory(IGuiHelper helper) {
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(ModBlocks.MACHINE_ARC_FURNACE_LARGE.get()));
    }

    private record Card(List<ItemStack> input, ItemStack solid, List<MaterialIngredient> melts)
            implements HBMRecipeWrapper {
        @Override public void setRecipe(IRecipeLayoutBuilder builder, IFocusGroup focuses) {
            builder.addSlot(RecipeIngredientRole.INPUT, 8, 24)
                    .setStandardSlotBackground().addItemStacks(input);
            if (!solid.isEmpty()) {
                builder.addSlot(RecipeIngredientRole.OUTPUT, 65, 24)
                        .setStandardSlotBackground().addItemStack(solid);
            }
            for (int i = 0; i < melts.size(); i++) {
                builder.addSlot(RecipeIngredientRole.OUTPUT, 65 + (i % 3) * 32, 24 + (i / 3) * 32)
                        .setStandardSlotBackground().addIngredient(MaterialIngredient.TYPE, melts.get(i));
            }
        }
    }

    public static List<HBMRecipeWrapper> getRecipes() {
        var level = Minecraft.getInstance().level;
        if (level != null) {
            ArcFurnaceRecipes.init();
            ArcFurnaceRecipes.registerFurnaceSmeltables(level.getRecipeManager(), level.registryAccess());
        }
        List<HBMRecipeWrapper> cards = new ArrayList<>();
        for (var entry : ArcFurnaceRecipes.getDisplayEntries()) {
            List<ItemStack> inputs = entry.input().extractForNEI().stream()
                    .filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList();
            addCards(cards, inputs, entry.recipe());
        }
        // NBT-dependent inputs are resolved by the same runtime lookup as the machine.
        for (var mat : Mats.orderedList) {
            ItemStack scrap = ItemScraps.create(new Mats.MaterialStack(mat, MaterialShapes.INGOT.q(1)));
            addCards(cards, List.of(scrap), ArcFurnaceRecipes.getOutput(scrap, true));
            ItemStack fragment = new ItemStack(ModItems.BEDROCK_ORE_FRAGMENT.get());
            fragment.getOrCreateTag().putInt("material", mat.id);
            addCards(cards, List.of(fragment), ArcFurnaceRecipes.getOutput(fragment, true));
        }
        return List.copyOf(cards);
    }

    private static void addCards(List<HBMRecipeWrapper> cards, List<ItemStack> inputs,
                                 ArcFurnaceRecipes.ArcFurnaceRecipe recipe) {
        if (inputs.isEmpty() || recipe == null) return;
        if (recipe.hasSolid()) cards.add(new Card(inputs, recipe.solidOutput().copy(), List.of()));
        if (recipe.hasFluid()) {
            var melts = recipe.fluidOutput().stream()
                    .map(stack -> new MaterialIngredient(stack.material, stack.amount)).toList();
            cards.add(new Card(inputs, ItemStack.EMPTY, melts));
        }
    }

    @Override public @NotNull RecipeType<HBMRecipeWrapper> getRecipeType() {
        return HBMJeiRecipeTypes.ARC_FURNACE;
    }
    @Override public @NotNull Component getTitle() {
        return ModBlocks.MACHINE_ARC_FURNACE_LARGE.get().getName();
    }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 158; }
    @Override public int getHeight() { return 66; }
    @Override public void setRecipe(@NotNull IRecipeLayoutBuilder builder,
                                    @NotNull HBMRecipeWrapper recipe, @NotNull IFocusGroup focuses) {
        recipe.setRecipe(builder, focuses);
    }
    @Override public void draw(@NotNull HBMRecipeWrapper recipe, @NotNull IRecipeSlotsView slots,
                               @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        if (!(recipe instanceof Card card)) return;
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, "→", 38, 28, 0x404040, false);
        for (int i = 0; i < card.melts().size(); i++) {
            var melt = card.melts().get(i);
            String amount = Mats.formatAmount(melt.getAmount(), true);
            int x = 73 + (i % 3) * 32;
            graphics.drawString(font, amount, x - font.width(amount) / 2,
                    44 + (i / 3) * 32, 0x404040, false);
        }
    }
}
