package com.hbm.integration.jei.refinery;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.integration.jei.HBMJeiRecipeTypes;
import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.recipes.RefineryRecipes;
import com.hbm.tileentity.machine.oil.TileEntityMachineRefinery;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.hbm.util.RefStrings.MODID;
import static com.hbm.util.ResLocation.ResLocation;

public class RefineryRecipeCategory implements IRecipeCategory<HBMRecipeWrapper> {
    private final IDrawable background;
    private final IDrawable icon;

    public RefineryRecipeCategory(IGuiHelper helper) {
        background = helper.createDrawable(ResLocation(MODID, "textures/gui/machine/gui_refinery.png"), 0, 0, 146, 140);
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.MACHINE_REFINERY.get()));
    }

    public static List<HBMRecipeWrapper> getRecipes() {
        int operations = TileEntityMachineRefinery.SOLID_LIMIT;
        return RefineryRecipes.recipes.entrySet().stream()
                .sorted(java.util.Comparator.comparing(entry -> entry.getKey().getName()))
                .<HBMRecipeWrapper>map(entry -> (builder, focuses) -> {
                    builder.addSlot(RecipeIngredientRole.INPUT, 12, 18)
                            .setCustomRenderer(FluidColorIngredient.TYPE, new TankRenderer(70))
                            .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(
                                    entry.getKey(), TileEntityMachineRefinery.INPUT_PER_OP * operations));
                    var recipe = entry.getValue();
                    for (int i = 0; i < recipe.outputs().length; i++) {
                        var output = recipe.outputs()[i];
                        builder.addSlot(RecipeIngredientRole.OUTPUT, 64 + 18 * i, 36)
                                .setCustomRenderer(FluidColorIngredient.TYPE, new TankRenderer(52))
                                .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(output.type, output.fill * operations));
                    }
                    if (!recipe.solid().isEmpty())
                        builder.addSlot(RecipeIngredientRole.OUTPUT, 38, 90).addItemStack(recipe.solid().copy());
                }).toList();
    }

    /** Display the recipe batch, rather than the machine's much larger storage capacity. */
    private static final class TankRenderer extends FluidColorIngredient.Renderer {
        private final int height;

        private TankRenderer(int height) { this.height = height; }

        @Override public int getHeight() { return height; }

        @Override
        public void render(@NotNull GuiGraphics graphics, @org.jetbrains.annotations.Nullable FluidColorIngredient ingredient) {
            if (ingredient == null || ingredient.getAmount() <= 0) return;
            int capacity = TileEntityMachineRefinery.INPUT_PER_OP * TileEntityMachineRefinery.SOLID_LIMIT;
            int fill = Math.max(1, Math.min(height, ingredient.getAmount() * height / capacity));
            int color = ingredient.getColor();
            if (ingredient.getTexture() == null) {
                graphics.fill(0, height - fill, 16, height, 0xFF000000 | color);
                return;
            }
            graphics.setColor(((color >> 16) & 255) / 255F, ((color >> 8) & 255) / 255F, (color & 255) / 255F, 1F);
            for (int remaining = fill; remaining > 0; remaining -= 16) {
                int segment = Math.min(16, remaining);
                graphics.blit(ingredient.getTexture(), 0, height - remaining, 0, 0, 16, segment, 16, 16);
            }
            graphics.setColor(1F, 1F, 1F, 1F);
        }
    }

    @Override public @NotNull RecipeType<HBMRecipeWrapper> getRecipeType() { return HBMJeiRecipeTypes.REFINERY; }
    @Override public @NotNull Component getTitle() { return ModBlocks.MACHINE_REFINERY.get().getName(); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 146; }
    @Override public int getHeight() { return 140; }

    @Override
    public void draw(@NotNull HBMRecipeWrapper recipe, @NotNull mezz.jei.api.gui.ingredient.IRecipeSlotsView view,
                     @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        background.draw(graphics);
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, HBMRecipeWrapper recipe, @NotNull IFocusGroup focuses) {
        recipe.setRecipe(builder, focuses);
    }
}
