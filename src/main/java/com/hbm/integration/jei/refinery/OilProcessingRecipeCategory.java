package com.hbm.integration.jei.refinery;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.FluidColorIngredient;
import com.hbm.integration.jei.HBMJeiRecipeTypes;
import com.hbm.integration.jei.HBMRecipeWrapper;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.CrackingRecipes;
import com.hbm.inventory.recipes.FractionRecipes;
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
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;

public final class OilProcessingRecipeCategory implements IRecipeCategory<HBMRecipeWrapper> {
    private final boolean cracking;
    private final boolean reforming;
    private final boolean vacuum;
    private final boolean coker;
    private final boolean hydro;
    private final boolean radiolysis;
    private final Block machine;
    private final IDrawable icon;
    private final IDrawable arrow;

    public OilProcessingRecipeCategory(IGuiHelper helper, boolean cracking) {
        this(helper, cracking, false);
    }

    public OilProcessingRecipeCategory(IGuiHelper helper, boolean cracking, boolean reforming) {
        this(helper, cracking, reforming, false, false);
    }

    public OilProcessingRecipeCategory(IGuiHelper helper, boolean cracking, boolean reforming, boolean vacuum, boolean coker) {
        this(helper, cracking, reforming, vacuum, coker, false, false);
    }

    public OilProcessingRecipeCategory(IGuiHelper helper, boolean cracking, boolean reforming, boolean vacuum, boolean coker, boolean hydro, boolean radiolysis) {
        this.cracking = cracking;
        this.hydro = hydro;
        this.radiolysis = radiolysis;
        this.vacuum = vacuum;
        this.coker = coker;
        this.reforming = reforming;
        machine = hydro ? ModBlocks.MACHINE_HYDROTREATER.get() : radiolysis ? ModBlocks.MACHINE_RADIOLYSIS.get() : vacuum ? ModBlocks.MACHINE_VACUUM_DISTILL.get() : coker ? ModBlocks.MACHINE_COKER.get() : reforming ? ModBlocks.MACHINE_CATALYTIC_REFORMER.get() : cracking ? ModBlocks.MACHINE_CATALYTIC_CRACKER.get() : ModBlocks.MACHINE_FRACTION_TOWER.get();
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(machine));
        arrow = helper.getRecipeArrow();
    }

    private static void fluid(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int y,
                              FluidTypeHBM type, int amount) {
        if (amount > 0 && type != null && type != Fluids.NONE.get()) {
            builder.addSlot(role, x, y).setStandardSlotBackground()
                    .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(type, amount));
        }
    }

    public static List<HBMRecipeWrapper> getFractionRecipes() {
        return FractionRecipes.fractions.entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .<HBMRecipeWrapper>map(e -> (builder, focuses) -> {
                    fluid(builder, RecipeIngredientRole.INPUT, 12, 12, e.getKey(), 100);
                    var left = e.getValue().key();
                    var right = e.getValue().value();
                    fluid(builder, RecipeIngredientRole.OUTPUT, 74, 12, left.type, left.fill);
                    fluid(builder, RecipeIngredientRole.OUTPUT, 94, 12, right.type, right.fill);
                }).toList();
    }

    public static List<HBMRecipeWrapper> getCrackingRecipes() {
        return CrackingRecipes.recipes.entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .<HBMRecipeWrapper>map(e -> (builder, focuses) -> {
                    fluid(builder, RecipeIngredientRole.INPUT, 12, 12, e.getKey(), 100);
                    fluid(builder, RecipeIngredientRole.INPUT, 12, 32, Fluids.STEAM.get(), 200);
                    var recipe = e.getValue();
                    fluid(builder, RecipeIngredientRole.OUTPUT, 74, 12, recipe.out1(), recipe.fill1());
                    fluid(builder, RecipeIngredientRole.OUTPUT, 94, 12, recipe.out2(), recipe.fill2());
                    fluid(builder, RecipeIngredientRole.OUTPUT, 74, 32, Fluids.SPENTSTEAM.get(), 2);
                }).toList();
    }

    public static List<HBMRecipeWrapper> getReformingRecipes() {
        return com.hbm.inventory.recipes.ReformingRecipes.recipes.entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .<HBMRecipeWrapper>map(e -> (builder, focuses) -> {
                    fluid(builder, RecipeIngredientRole.INPUT, 12, 12, e.getKey(),
                            com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticReformer.INPUT_PER_OP);
                    builder.addSlot(RecipeIngredientRole.CATALYST, 12, 32).setStandardSlotBackground()
                            .addItemStack(new ItemStack(com.hbm.items.ModItems.CATALYTIC_CONVERTER.get()));
                    var outputs = e.getValue().outputs();
                    for (int i = 0; i < outputs.length; i++) {
                        fluid(builder, RecipeIngredientRole.OUTPUT, 74 + (i % 2) * 20,
                                12 + (i / 2) * 20, outputs[i].type, outputs[i].fill);
                    }
                }).toList();
    }

    public static List<HBMRecipeWrapper> getVacuumRecipes() {
        return com.hbm.inventory.recipes.VacuumRefineryRecipes.recipes.entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .<HBMRecipeWrapper>map(e -> (builder, focuses) -> {
                    fluid(builder, RecipeIngredientRole.INPUT, 12, 12, e.getKey(),
                            com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill.INPUT_PER_OP);
                    var outputs = e.getValue().outputs();
                    for (int i = 0; i < outputs.length; i++) {
                        fluid(builder, RecipeIngredientRole.OUTPUT, 74 + (i % 2) * 20,
                                12 + (i / 2) * 20, outputs[i].type, outputs[i].fill);
                    }
                }).toList();
    }

    public static List<HBMRecipeWrapper> getCokerRecipes() {
        return com.hbm.inventory.recipes.CokerRecipes.getRecipes().entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .<HBMRecipeWrapper>map(e -> (builder, focuses) -> {
                    var recipe = e.getValue();
                    fluid(builder, RecipeIngredientRole.INPUT, 12, 12, e.getKey(), recipe.inputAmount());
                    builder.addSlot(RecipeIngredientRole.OUTPUT, 74, 12).setStandardSlotBackground().addItemStack(recipe.output().copy());
                    fluid(builder, RecipeIngredientRole.OUTPUT, 94, 12, recipe.byproduct(), recipe.byproductAmount());
                }).toList();
    }

    public static List<HBMRecipeWrapper> getHydroRecipes() {
        return com.hbm.inventory.recipes.HydrotreatingRecipes.recipes.entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .<HBMRecipeWrapper>map(e -> (builder, focuses) -> {
                    var r = e.getValue();
                    fluid(builder, RecipeIngredientRole.INPUT, 12, 12, e.getKey(),
                            com.hbm.tileentity.machine.oil.TileEntityMachineHydrotreater.INPUT_PER_OP);
                    builder.addSlot(RecipeIngredientRole.INPUT, 12, 32).setStandardSlotBackground()
                            .addIngredient(FluidColorIngredient.TYPE, FluidColorIngredient.fromFluid(Fluids.HYDROGEN.get(), r.hydrogenFill()))
                            .addTooltipCallback((slotView, tooltip) -> tooltip.add(Component.literal("Pressure: " + r.hydrogenPressure())));
                    builder.addSlot(RecipeIngredientRole.CATALYST, 12, 52).setStandardSlotBackground()
                            .addItemStack(new ItemStack(com.hbm.items.ModItems.CATALYTIC_CONVERTER.get()));
                    fluid(builder, RecipeIngredientRole.OUTPUT, 74, 12, r.out(), r.outFill());
                    fluid(builder, RecipeIngredientRole.OUTPUT, 94, 12, r.gas(), r.gasFill());
                }).toList();
    }

    public static List<HBMRecipeWrapper> getRadiolysisRecipes() {
        return com.hbm.inventory.recipes.RadiolysisRecipes.getRecipes().entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .<HBMRecipeWrapper>map(e -> (builder, focuses) -> {
                    var r = e.getValue();
                    fluid(builder, RecipeIngredientRole.INPUT, 12, 12, e.getKey(), 100);
                    fluid(builder, RecipeIngredientRole.OUTPUT, 74, 12, r.out1(), r.fill1());
                    fluid(builder, RecipeIngredientRole.OUTPUT, 94, 12, r.out2(), r.fill2());
                }).toList();
    }

    @Override public @NotNull RecipeType<HBMRecipeWrapper> getRecipeType() {
        return hydro ? HBMJeiRecipeTypes.HYDROTREATER : radiolysis ? HBMJeiRecipeTypes.RADIOLYSIS : vacuum ? HBMJeiRecipeTypes.VACUUM_DISTILL : coker ? HBMJeiRecipeTypes.COKER : reforming ? HBMJeiRecipeTypes.CATALYTIC_REFORMER : cracking ? HBMJeiRecipeTypes.CATALYTIC_CRACKER : HBMJeiRecipeTypes.FRACTION_TOWER;
    }
    @Override public @NotNull Component getTitle() { return machine.getName(); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 124; }
    @Override public int getHeight() { return hydro ? 76 : cracking || reforming || vacuum ? 56 : 36; }

    @Override
    public void draw(@NotNull HBMRecipeWrapper recipe, @NotNull mezz.jei.api.gui.ingredient.IRecipeSlotsView view,
                     @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, 40, 13);
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, HBMRecipeWrapper recipe, @NotNull IFocusGroup focuses) {
        recipe.setRecipe(builder, focuses);
    }
}
