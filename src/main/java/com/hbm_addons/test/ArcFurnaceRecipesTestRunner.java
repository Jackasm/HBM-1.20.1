package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.recipes.ArcFurnaceRecipes;
import com.hbm.inventory.recipes.ArcFurnaceRecipes.ArcFurnaceRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemScraps;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreGrade;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * #341: наборы рецептов дуговой печи.
 *
 * <p>Проверяет количество перенесённых записей, точечные рецепты обеих групп
 * (явный список и залежи), изоляцию режимов, плавку скрапа и защиту от коллизий
 * входов.</p>
 */
public class ArcFurnaceRecipesTestRunner extends TestRunner {

    private static final int EXPLICIT = 12;
    /** Шесть записей 1.7.10 дают пустой расплав: у части материалов выходов нет. */
    private static final int BEDROCK_SKIPPED = 6;
    private static final int BEDROCK_PER_TYPE = 12;

    private static final BedrockOreGrade[] SOLID_INPUTS = {
            BedrockOreGrade.SULFURIC_BYPRODUCT, BedrockOreGrade.SULFURIC_ROASTED,
            BedrockOreGrade.SOLVENT_BYPRODUCT, BedrockOreGrade.SOLVENT_ROASTED,
            BedrockOreGrade.RAD_BYPRODUCT, BedrockOreGrade.RAD_ROASTED
    };
    private static final BedrockOreGrade[] LIQUID_INPUTS = {
            BedrockOreGrade.PRIMARY_FIRST, BedrockOreGrade.PRIMARY_SECOND, BedrockOreGrade.CRUMBS,
            BedrockOreGrade.SULFURIC_WASHED, BedrockOreGrade.SOLVENT_WASHED, BedrockOreGrade.RAD_WASHED
    };

    public ArcFurnaceRecipesTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount < 5) return false;

        int expected = EXPLICIT + BedrockOreType.values().length * BEDROCK_PER_TYPE - BEDROCK_SKIPPED;
        metric("recipes", ArcFurnaceRecipes.size());
        metric("expected", expected);

        int present = 0;
        List<String> missing = new ArrayList<>();
        for (BedrockOreType type : BedrockOreType.values()) {
            for (BedrockOreGrade grade : SOLID_INPUTS) {
                if (ArcFurnaceRecipes.getOutput(ItemBedrockOreNew.make(grade, type), false) != null) present++;
                else missing.add(type.name() + "/" + grade.name());
            }
            for (BedrockOreGrade grade : LIQUID_INPUTS) {
                if (ArcFurnaceRecipes.getOutput(ItemBedrockOreNew.make(grade, type), true) != null) present++;
                else missing.add(type.name() + "/" + grade.name());
            }
        }
        metric("bedrock_present", present);
        metric("bedrock_missing", missing.isEmpty() ? "none" : String.join(" ", missing));
        check("bedrock_all_present", missing.size() == BEDROCK_SKIPPED);
        check("count_at_least_original", ArcFurnaceRecipes.size() >= expected);

        checkIlmenite();
        checkFurnaceAutogen();
        checkAutogen();
        checkSand();
        checkQuartzBlock();
        checkBorax();
        checkSandMixQuartz();
        checkBedrockSolid();
        checkBedrockFluid();
        checkScraps();
        checkCollision();

        boolean ok = true;
        for (CheckResult result : checks) {
            if (!result.pass) { ok = false; break; }
        }
        finish(ok);
        return true;
    }

    private void checkFurnaceAutogen() {
        ArcFurnaceRecipe ironOre = ArcFurnaceRecipes.getOutput(
                new ItemStack(net.minecraft.world.level.block.Blocks.IRON_ORE.asItem()), false);
        check("furnace_iron_ore", ironOre != null && ironOre.hasSolid()
                && ironOre.solidOutput().is(Items.IRON_INGOT));

        ArcFurnaceRecipe rawIron = ArcFurnaceRecipes.getOutput(new ItemStack(Items.RAW_IRON), false);
        check("furnace_raw_iron", rawIron != null && rawIron.hasSolid()
                && rawIron.solidOutput().is(Items.IRON_INGOT));

        ArcFurnaceRecipe goldOre = ArcFurnaceRecipes.getOutput(
                new ItemStack(net.minecraft.world.level.block.Blocks.GOLD_ORE.asItem()), false);
        check("furnace_gold_ore", goldOre != null && goldOre.hasSolid()
                && goldOre.solidOutput().is(Items.GOLD_INGOT));
    }

    private void checkIlmenite() {
        ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(new ItemStack(ModItems.CHUNK_ORE_ILMENITE.get()), false);
        check("ilmenite_solid", recipe != null && recipe.hasSolid()
                && recipe.solidOutput().is(ModItems.INGOT_TITANIUM.get())
                && recipe.solidOutput().getCount() == 3);
        check("ilmenite_fluid", recipe != null && recipe.hasFluid() && recipe.fluidOutput().size() == 2);
    }

    private void checkAutogen() {
        ArcFurnaceRecipe titanium = ArcFurnaceRecipes.getOutput(new ItemStack(ModItems.INGOT_TITANIUM.get()), true);
        check("autogen_ingot_titanium", titanium != null && titanium.hasFluid()
                && titanium.fluidOutput().get(0).material == Mats.MAT_TITANIUM);
        metric("autogen_probe", titanium != null);
    }

    private void checkSand() {
        ArcFurnaceRecipe solid = ArcFurnaceRecipes.getOutput(
                new ItemStack(net.minecraft.world.level.block.Blocks.SAND.asItem()), false);
        check("sand_solid", solid != null && solid.hasSolid()
                && solid.solidOutput().is(ModItems.NUGGET_SILICON.get())
                && solid.solidOutput().getCount() == 1);

        ArcFurnaceRecipe liquid = ArcFurnaceRecipes.getOutput(
                new ItemStack(net.minecraft.world.level.block.Blocks.SAND.asItem()), true);
        check("sand_fluid", liquid != null && liquid.hasFluid()
                && liquid.fluidOutput().size() == 1
                && liquid.fluidOutput().get(0).material == Mats.MAT_SILICON
                && liquid.fluidOutput().get(0).amount == MaterialShapes.NUGGET.q(1));
    }

    private void checkQuartzBlock() {
        ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(
                new ItemStack(net.minecraft.world.level.block.Blocks.QUARTZ_BLOCK.asItem()), false);
        check("quartz_block_solid", recipe != null && recipe.hasSolid()
                && recipe.solidOutput().is(ModItems.NUGGET_SILICON.get())
                && recipe.solidOutput().getCount() == 12);
    }

    private void checkBorax() {
        ArcFurnaceRecipe solid = ArcFurnaceRecipes.getOutput(new ItemStack(ModItems.POWDER_BORAX.get()), false);
        check("borax_solid", solid != null && solid.hasSolid()
                && solid.solidOutput().is(ModItems.POWDER_BORON_TINY.get())
                && solid.solidOutput().getCount() == 3);

        ArcFurnaceRecipe liquid = ArcFurnaceRecipes.getOutput(new ItemStack(ModItems.POWDER_BORAX.get()), true);
        check("borax_fluid", liquid != null && liquid.hasFluid()
                && liquid.fluidOutput().get(0).material == Mats.MAT_BORON
                && liquid.fluidOutput().get(0).amount == MaterialShapes.NUGGET.q(3));
    }

    private void checkSandMixQuartz() {
        ItemStack input = new ItemStack(ModBlocks.SAND_MIX_QUARTZ.get().asItem());
        ArcFurnaceRecipe solid = ArcFurnaceRecipes.getOutput(input, false);
        check("sand_mix_solid", solid != null && solid.hasSolid()
                && solid.solidOutput().is(ModBlocks.GLASS_QUARTZ.get().asItem())
                && !solid.hasFluid());
        check("sand_mix_no_fluid", ArcFurnaceRecipes.getOutput(input, true) == null);
    }

    private void checkBedrockSolid() {
        ItemStack input = ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_BYPRODUCT, BedrockOreType.LIGHT_METAL);
        ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(input, false);
        check("bedrock_solid", recipe != null && recipe.hasSolid() && recipe.solidOutput().getCount() == 2);
        if (recipe != null && recipe.hasSolid()) {
            ItemStack expected = ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_ARC, BedrockOreType.LIGHT_METAL, 2);
            check("bedrock_solid_item", ItemStack.isSameItemSameTags(recipe.solidOutput(), expected));
        }
    }

    private void checkBedrockFluid() {
        ItemStack input = ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_FIRST, BedrockOreType.LIGHT_METAL);
        ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(input, true);
        check("bedrock_fluid", recipe != null && recipe.hasFluid() && recipe.fluidOutput().size() == 2);
        check("bedrock_fluid_no_solid", recipe != null && !recipe.hasSolid());
        check("bedrock_fluid_solid_mode_null", ArcFurnaceRecipes.getOutput(input, false) == null);
    }

    private void checkScraps() {
        ItemStack scraps = ItemScraps.create(new MaterialStack(Mats.MAT_IRON, 20));
        ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(scraps, true);
        check("scraps_fluid", recipe != null && recipe.hasFluid()
                && recipe.fluidOutput().get(0).material == Mats.MAT_IRON
                && recipe.fluidOutput().get(0).amount == 20);
        check("scraps_solid_mode_null", ArcFurnaceRecipes.getOutput(scraps, false) == null);
    }

    private void checkCollision() {
        int before = ArcFurnaceRecipes.size();
        boolean added = ArcFurnaceRecipes.register(
                new com.hbm.inventory.recipes.common.ComparableStack(Items.SAND, 1),
                ArcFurnaceRecipe.solid(new ItemStack(Items.DIRT)));
        check("collision_rejected", !added && ArcFurnaceRecipes.size() == before);
    }
}
