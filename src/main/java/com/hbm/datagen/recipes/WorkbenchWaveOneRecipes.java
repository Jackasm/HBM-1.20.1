package com.hbm.datagen.recipes;

import com.hbm.blocks.ModBlocks;
import com.google.gson.JsonObject;
import com.hbm.config.GeneralConfig;
import com.hbm.datagen.recipes.ingredient.VariantIngredient;
import com.hbm.datagen.recipes.ingredient.FluidContainerIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import com.hbm.datagen.recipes.ingredient.FluidTankIngredient;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModArmorItems;
import com.hbm.items.ModItemTags;
import com.hbm.items.WorkbenchItems;
import com.hbm.items.ModItems;
import com.hbm.items.ModToolItems;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.hbm.datagen.recipes.ModRecipeProvider.hasTag;

import static com.hbm.util.RefStrings.MODID;

/** Проверенные самостоятельные рецепты первой волны #319. */
public final class WorkbenchWaveOneRecipes {
    public static void generate(Consumer<FinishedRecipe> pWriter,
            Function<Item, InventoryChangeTrigger.TriggerInstance> has) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_CRYSTALLIZER.get())
                .pattern("PHP")
                .pattern("CUC")
                .pattern("DTD")
                .define('P', new FluidContainerIngredient(ModItems.FLUID_BARREL.get(), Fluids.PEROXIDE.get()))
                .define('H', ModItems.CIRCUIT_ADVANCED.get())
                .define('C', ModBlocks.BARREL_STEEL.get())
                .define('U', ModItems.UPGRADE_CENTRIFUGE.get())
                .define('D', ModItems.MOTOR.get())
                .define('T', ModBlocks.MACHINE_TRANSFORMER.get())
                .unlockedBy("has_centrifuge_upgrade", has.apply(ModItems.UPGRADE_CENTRIFUGE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_STACK_1.get())
                .pattern(" C ")
                .pattern("PUP")
                .pattern(" C ")
                .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .define('P', ModItems.PART_GENERIC_PISTON_PNEUMATIC.get())
                .define('U', ModItems.UPGRADE_TEMPLATE.get())
                .unlockedBy("has_previous_upgrade", has.apply(ModItems.UPGRADE_TEMPLATE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_STACK_2.get())
                .pattern(" C ")
                .pattern("PUP")
                .pattern(" C ")
                .define('C', ModItems.CIRCUIT_CAPACITOR.get())
                .define('P', ModItems.PART_GENERIC_PISTON_HYDRAULIC.get())
                .define('U', ModItems.UPGRADE_STACK_1.get())
                .unlockedBy("has_previous_upgrade", has.apply(ModItems.UPGRADE_STACK_1.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_STACK_3.get())
                .pattern(" C ")
                .pattern("PUP")
                .pattern(" C ")
                .define('C', ModItems.CIRCUIT_CHIP.get())
                .define('P', ModItems.PART_GENERIC_PISTON_ELECTRIC.get())
                .define('U', ModItems.UPGRADE_STACK_2.get())
                .unlockedBy("has_previous_upgrade", has.apply(ModItems.UPGRADE_STACK_2.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_EJECTOR_1.get())
                .pattern(" C ")
                .pattern("PUP")
                .pattern(" C ")
                .define('C', ModItems.PLATE_COPPER.get())
                .define('P', ModItems.MOTOR.get())
                .define('U', ModItems.UPGRADE_TEMPLATE.get())
                .unlockedBy("has_previous_upgrade", has.apply(ModItems.UPGRADE_TEMPLATE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_EJECTOR_2.get())
                .pattern(" C ")
                .pattern("PUP")
                .pattern(" C ")
                .define('C', ModItems.PLATE_GOLD.get())
                .define('P', ModItems.MOTOR.get())
                .define('U', ModItems.UPGRADE_EJECTOR_1.get())
                .unlockedBy("has_previous_upgrade", has.apply(ModItems.UPGRADE_EJECTOR_1.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_EJECTOR_3.get())
                .pattern(" C ")
                .pattern("PUP")
                .pattern(" C ")
                .define('C', ModItems.PLATE_SATURNITE.get())
                .define('P', ModItems.MOTOR.get())
                .define('U', ModItems.UPGRADE_EJECTOR_2.get())
                .unlockedBy("has_previous_upgrade", has.apply(ModItems.UPGRADE_EJECTOR_2.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_DUCRETE.get(), 4)
                    .pattern("DSD")
                    .pattern("SUS")
                    .pattern("DSD")
                    .define('D', ModBlocks.BRICK_DUCRETE.get())
                    .define('S', ModItems.PLATE_STEEL.get())
                    .define('U', ModItems.BILLET_U238.get())
                    .unlockedBy("has_ducrete_bricks", has.apply(ModItems.BRICK_DUCRETE.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.METEOR_PILLAR.get(), 2)
                    .pattern("C")
                    .pattern("C")
                    .define('C', ModBlocks.METEOR_POLISHED.get())
                    .unlockedBy("has_meteor_polished", has.apply(ModItems.METEOR_POLISHED.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.GNEISS_TILE.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.STONE_GNEISS.get())
                    .unlockedBy("has_gneiss", has.apply(ModBlocks.STONE_GNEISS.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.GNEISS_BRICK.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.GNEISS_TILE.get())
                    .unlockedBy("has_gneiss_tile", has.apply(ModBlocks.GNEISS_TILE.get().asItem()))
                    .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.GNEISS_CHISELED.get(), 1)
                    .requires(ModBlocks.GNEISS_TILE.get())
                    .unlockedBy("has_gneiss_tile", has.apply(ModBlocks.GNEISS_TILE.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DEPTH_BRICK.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.STONE_DEPTH.get())
                    .unlockedBy("has_depth_stone", has.apply(ModBlocks.STONE_DEPTH.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DEPTH_TILES.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.DEPTH_BRICK.get())
                    .unlockedBy("has_depth_brick", has.apply(ModBlocks.DEPTH_BRICK.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DEPTH_NETHER_BRICK.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.STONE_DEPTH_NETHER.get())
                    .unlockedBy("has_nether_depth_stone", has.apply(ModBlocks.STONE_DEPTH_NETHER.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DEPTH_NETHER_TILES.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.DEPTH_NETHER_BRICK.get())
                    .unlockedBy("has_nether_depth_brick", has.apply(ModBlocks.DEPTH_NETHER_BRICK.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BASALT_POLISHED.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.BASALT_SMOOTH.get())
                    .unlockedBy("has_smooth_basalt", has.apply(ModBlocks.BASALT_SMOOTH.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BASALT_BRICK.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.BASALT_POLISHED.get())
                    .unlockedBy("has_polished_basalt", has.apply(ModBlocks.BASALT_POLISHED.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BASALT_TILES.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.BASALT_BRICK.get())
                    .unlockedBy("has_basalt_brick", has.apply(ModBlocks.BASALT_BRICK.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_LAMINATE_PANE.get(), 16)
                    .pattern("LLL")
                    .pattern("LLL")
                    .define('L', ModBlocks.REINFORCED_LAMINATE.get())
                    .unlockedBy("has_reinforced_laminate", has.apply(ModBlocks.REINFORCED_LAMINATE.get().asItem()))
                    .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.POWDER_ICE.get(), 4)
                    .requires(Items.SNOWBALL)
                    .requires(ModItems.NITER.get())
                    .requires(Items.REDSTONE)
                    .unlockedBy("has_snowball", has.apply(Items.SNOWBALL))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.IGNITER.get(), 1)
                    .pattern(" W")
                    .pattern("SC")
                    .pattern("CE")
                    .define('S', ModItems.PLATE_STEEL.get())
                    .define('W', ModItems.WIRE_FINE_SCHRABIDIUM.get())
                    .define('C', ModItems.CIRCUIT_ADVANCED.get())
                    .define('E', ModItems.INGOT_EUPHEMIUM.get())
                    .unlockedBy("has_advanced_circuit", has.apply(ModItems.CIRCUIT_ADVANCED.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PADLOCK_RUSTY.get(), 1)
                    .pattern("I")
                    .pattern("B")
                    .pattern("I")
                    .define('I', Items.IRON_INGOT)
                    .define('B', ModItems.BOLT_STEEL.get())
                    .unlockedBy("has_steel_bolt", has.apply(ModItems.BOLT_STEEL.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PADLOCK.get(), 1)
                    .pattern(" P ")
                    .pattern("PBP")
                    .pattern("PPP")
                    .define('P', ModItems.PLATE_STEEL.get())
                    .define('B', ModItems.BOLT_STEEL.get())
                    .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PADLOCK_REINFORCED.get(), 1)
                    .pattern(" P ")
                    .pattern("PBP")
                    .pattern("PDP")
                    .define('P', ModItems.PLATE_DURA_STEEL.get())
                    .define('D', ModItems.PLATE_DESH.get())
                    .define('B', ModItems.BOLT_DURA_STEEL.get())
                    .unlockedBy("has_dura_plate", has.apply(ModItems.PLATE_DURA_STEEL.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PADLOCK_UNBREAKABLE.get(), 1)
                    .pattern(" P ")
                    .pattern("PBP")
                    .pattern("PDP")
                    .define('P', ModItems.PLATE_SATURNITE.get())
                    .define('D', Items.DIAMOND)
                    .define('B', ModItems.BOLT_DURA_STEEL.get())
                    .unlockedBy("has_saturnite_plate", has.apply(ModItems.PLATE_SATURNITE.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TEMPLATE_FOLDER.get(), 1)
                    .pattern("LPL")
                    .pattern("BPB")
                    .pattern("LPL")
                    .define('P', Items.PAPER)
                    .define('L', net.minecraftforge.common.Tags.Items.DYES)
                    .define('B', net.minecraftforge.common.Tags.Items.DYES)
                    .unlockedBy("has_paper", has.apply(Items.PAPER))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_KEYFORGE.get(), 1)
                    .pattern("PCP")
                    .pattern("WSW")
                    .pattern("WSW")
                    .define('P', ModItems.PLATE_STEEL.get())
                    .define('S', ModItems.INGOT_TUNGSTEN.get())
                    .define('C', ModItems.PADLOCK.get())
                    .define('W', ItemTags.PLANKS)
                    .unlockedBy("has_tungsten", has.apply(ModItems.INGOT_TUNGSTEN.get()))
                    .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.PINK_PLANKS.get(), 4)
                    .requires(ModItems.PINK_LOG.get())
                    .unlockedBy("has_pink_log", has.apply(ModItems.PINK_LOG.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.PINK_SLAB.get(), 6)
                    .pattern("WWW")
                    .define('W', ModBlocks.PINK_PLANKS.get())
                    .unlockedBy("has_pink_planks", has.apply(ModBlocks.PINK_PLANKS.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.PINK_STAIRS.get(), 6)
                    .pattern("W  ")
                    .pattern("WW ")
                    .pattern("WWW")
                    .define('W', ModBlocks.PINK_PLANKS.get())
                    .unlockedBy("has_pink_planks", has.apply(ModBlocks.PINK_PLANKS.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SEG_10.get(), 1)
                .pattern("P")
                .pattern("S")
                .pattern("B")
                .define('P', ModItems.PLATE_ALUMINIUM.get())
                .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                .define('B', ModItems.STEEL_BEAM.get())
                .unlockedBy("has_steel_beam", has.apply(ModItems.STEEL_BEAM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SEG_15.get(), 1)
                .pattern("PP")
                .pattern("SS")
                .pattern("BB")
                .define('P', ModItems.PLATE_TITANIUM.get())
                .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                .define('B', ModItems.STEEL_BEAM.get())
                .unlockedBy("has_steel_beam", has.apply(ModItems.STEEL_BEAM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SEG_20.get(), 1)
                .pattern("PGP")
                .pattern("SSS")
                .pattern("BBB")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('G', ModItems.PLATE_GOLD.get())
                .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                .define('B', ModItems.STEEL_BEAM.get())
                .unlockedBy("has_steel_beam", has.apply(ModItems.STEEL_BEAM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MECH_KEY.get())
                .pattern("MCM")
                .pattern("MKM")
                .pattern("MMM")
                .define('M', ModItems.INGOT_METEORITE_FORGED.get())
                .define('C', ModItems.COIN_MASKMAN.get())
                .define('K', ModItems.KEY.get())
                .unlockedBy("has_coin_maskman", has.apply(ModItems.COIN_MASKMAN.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DECO_RBMK_SMOOTH.get())
        .requires(ModBlocks.DECO_RBMK.get())
        .unlockedBy("has_deco_rbmk", has.apply(ModBlocks.DECO_RBMK.get().asItem()))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.TELEANCHOR.get())
        .pattern("ODO")
        .pattern("EAE")
        .pattern("ODO")
        .define('O', Blocks.OBSIDIAN)
        .define('D', Items.DIAMOND)
        .define('E', ModItems.POWDER_MAGIC.get())
        .define('A', ModItems.GEM_ALEXANDRITE.get())
        .unlockedBy("has_alexandrite", has.apply(ModItems.GEM_ALEXANDRITE.get()))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GEAR_LARGE_IRON.get())
        .pattern("III")
        .pattern("ICI")
        .pattern("III")
        .define('I', ModItems.PLATE_IRON.get())
        .define('C', Items.COPPER_INGOT)
        .unlockedBy("has_iron_plate", has.apply(ModItems.PLATE_IRON.get()))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GEAR_LARGE_STEEL.get())
        .pattern("III")
        .pattern("ICI")
        .pattern("III")
        .define('I', ModItems.PLATE_STEEL.get())
        .define('C', ModItems.INGOT_TITANIUM.get())
        .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
        .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BOOK_OF_.get())
        .requires(new VariantIngredient(ModItems.PAGE_OF.get(), 0))
        .requires(new VariantIngredient(ModItems.PAGE_OF.get(), 1))
        .requires(new VariantIngredient(ModItems.PAGE_OF.get(), 2))
        .requires(new VariantIngredient(ModItems.PAGE_OF.get(), 3))
        .requires(new VariantIngredient(ModItems.PAGE_OF.get(), 4))
        .requires(new VariantIngredient(ModItems.PAGE_OF.get(), 5))
        .requires(new VariantIngredient(ModItems.PAGE_OF.get(), 6))
        .requires(new VariantIngredient(ModItems.PAGE_OF.get(), 7))
        .requires(ModItems.EGG_BALEFIRE.get())
        .unlockedBy("has_balefire_egg", has.apply(ModItems.EGG_BALEFIRE.get()))
        .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.INGOT_SEMTEX.get(), 3)
                    .requires(Items.SLIME_BALL)
                    .requires(Blocks.TNT)
                    .requires(ModItems.NITER.get())
                    .unlockedBy("has_tnt", has.apply(Blocks.TNT.asItem()))
                    .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CIRCUIT_STAR_COMPONENT.get())
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 9))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 6))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 7))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 8))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 5))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 3))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 4))
        .unlockedBy("has_bridge_bios", has.apply(ModItems.CIRCUIT_STAR_PIECE.get()))
        .save(withVariant(pWriter, 0), MODID + ":circuit_star_component_chipset");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CIRCUIT_STAR_COMPONENT.get())
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 13))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 11))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 14))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 12))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 10))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 15))
        .unlockedBy("has_cpu_cache", has.apply(ModItems.CIRCUIT_STAR_PIECE.get()))
        .save(withVariant(pWriter, 1), MODID + ":circuit_star_component_cpu");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CIRCUIT_STAR_COMPONENT.get())
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 16))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 17))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 18))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 19))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 20))
        .unlockedBy("has_mem_socket", has.apply(ModItems.CIRCUIT_STAR_PIECE.get()))
        .save(withVariant(pWriter, 2), MODID + ":circuit_star_component_ram");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CIRCUIT_STAR_COMPONENT.get())
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 21))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 22))
        .unlockedBy("has_card_board", has.apply(ModItems.CIRCUIT_STAR_PIECE.get()))
        .save(withVariant(pWriter, 3), MODID + ":circuit_star_component_card");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CIRCUIT_STAR.get())
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_COMPONENT.get(), 0))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_COMPONENT.get(), 1))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_COMPONENT.get(), 2))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_COMPONENT.get(), 3))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 1))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 2))
        .requires(new VariantIngredient(ModItems.CIRCUIT_STAR_PIECE.get(), 0))
        .unlockedBy("has_star_chipset", has.apply(ModItems.CIRCUIT_STAR_COMPONENT.get()))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CM_BLOCK_STEEL.get(), 4)
        .pattern(" I ")
        .pattern("IPI")
        .pattern(" I ")
        .define('I', ModItems.INGOT_STEEL.get())
        .define('P', ModItems.PLATE_CAST_STEEL.get())
        .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CM_BLOCK_DESH.get(), 4)
        .pattern(" I ")
        .pattern("IPI")
        .pattern(" I ")
        .define('I', ModItems.INGOT_DESH.get())
        .define('P', ModItems.PLATE_CAST_DESH.get())
        .unlockedBy("has_desh", has.apply(ModItems.INGOT_DESH.get()))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CM_BLOCK_RESISTANT.get(), 4)
        .pattern(" I ")
        .pattern("IPI")
        .pattern(" I ")
        .define('I', ModItemTags.ANY_RESISTANTALLOY_INGOT)
        .define('P', ModItemTags.ANY_RESISTANTALLOY_PLATE_CAST)
        .unlockedBy("has_resistant_plate", has.apply(ModItems.PLATE_CAST_DESH.get()))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CM_BLOCK_BISMOID.get(), 4)
        .pattern(" I ")
        .pattern("IPI")
        .pattern(" I ")
        .define('I', ModItemTags.ANY_BISMOID_BRONZE_INGOT)
        .define('P', ModItemTags.ANY_BISMOID_BRONZE_PLATE_CAST)
        .unlockedBy("has_bismoid_plate", has.apply(ModItems.PLATE_CAST_STEEL.get()))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.PLUSHIE.get())
        .pattern("LCR")
        .define('L', Items.CARROT)
        .define('C', ModItems.RAG.get())
        .define('R', ModItems.CIRCUIT_VACUUM_TUBE.get())
        .unlockedBy("has_rag", has.apply(ModItems.RAG.get()))
        .save(withVariant(pWriter, 1), MODID + ":plushie_yomi");

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.PLUSHIE.get())
        .pattern(" C ")
        .pattern("LCR")
        .pattern(" C ")
        .define('L', ModItems.CIGARETTE.get())
        .define('C', ModItems.RAG.get())
        .define('R', Items.COAL)
        .unlockedBy("has_rag", has.apply(ModItems.RAG.get()))
        .save(withVariant(pWriter, 2), MODID + ":plushie_numbernine");


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WATZ_PUMP.get(), 1)
                    .pattern("MPM")
                    .pattern("PCP")
                    .pattern("PSP")
                    .define('M', ModItems.MOTOR_DESH.get())
                    .define('P', ModItemTags.ANY_RESISTANTALLOY_PLATE_CAST)
                    .define('C', ModItems.CIRCUIT_BISMOID.get())
                    .define('S', ModItems.PIPE_DURA_STEEL.get())
                    .unlockedBy("has_desh_motor", has.apply(ModItems.MOTOR_DESH.get()))
                    .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModBlocks.LAMP_TRITIUM_GREEN_OFF.get(), 1)
                    .requires(ModItemTags.ANY_GLASS_BLOCKS)
                    .requires(ModItems.POWDER_RED_PHOSPHORUS.get())
                    .requires(FluidTankIngredient.of(Fluids.TRITIUM.get()))
                    .requires(ModItems.SULFUR.get())
                    .unlockedBy("has_red_phosphorus", has.apply(ModItems.POWDER_RED_PHOSPHORUS.get()))
                    .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModBlocks.LAMP_TRITIUM_BLUE_OFF.get(), 1)
                    .requires(ModItemTags.ANY_GLASS_BLOCKS)
                    .requires(ModItems.POWDER_RED_PHOSPHORUS.get())
                    .requires(FluidTankIngredient.of(Fluids.TRITIUM.get()))
                    .requires(ModItems.POWDER_ALUMINIUM.get())
                    .unlockedBy("has_red_phosphorus", has.apply(ModItems.POWDER_RED_PHOSPHORUS.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModBlocks.RAIL_BOOSTER.get(), 6)
                    .pattern("S S")
                    .pattern("CIC")
                    .pattern("SRS")
                    .define('S', ModItems.INGOT_STEEL.get())
                    .define('I', ModItems.PLATE_IRON.get())
                    .define('R', ModItems.INGOT_RED_COPPER.get())
                    .define('C', ModItems.COIL_COPPER.get())
                    .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.POLAROID.get(), 1)
                    .pattern(" C ")
                    .pattern("RPY")
                    .pattern(" B ")
                    .define('B', ModItems.POWDER_LAPIS.get())
                    .define('C', ModItems.POWDER_COAL.get())
                    .define('R', ModItems.POWDER_RED_COPPER.get())
                    .define('Y', ModItems.POWDER_GOLD.get())
                    .define('P', Items.PAPER)
                    .unlockedBy("has_paper", has.apply(Items.PAPER))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AMS_CORE_SING.get(), 1)
                    .pattern("EAE")
                    .pattern("ASA")
                    .pattern("EAE")
                    .define('E', ModItems.PLATE_EUPHEMIUM.get())
                    .define('A', ModItems.CELL_ANTI_SCHRABIDIUM.get())
                    .define('S', ModItems.SINGULARITY.get())
                    .unlockedBy("has_singularity", has.apply(ModItems.SINGULARITY.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AMS_CORE_WORMHOLE.get(), 1)
                    .pattern("DPD")
                    .pattern("PSP")
                    .pattern("DPD")
                    .define('D', ModItems.PLATE_DINEUTRONIUM.get())
                    .define('P', ModItems.POWDER_SPARK_MIX.get())
                    .define('S', ModItems.SINGULARITY.get())
                    .unlockedBy("has_singularity", has.apply(ModItems.SINGULARITY.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AMS_CORE_THINGY.get(), 1)
                    .pattern("NSN")
                    .pattern("NGN")
                    .pattern("G G")
                    .define('N', Items.GOLD_NUGGET)
                    .define('G', Items.GOLD_INGOT)
                    .define('S', ModItems.BATTERY_PACK_BATTERY_QUANTUM.get())
                    .unlockedBy("has_quantum_battery_pack", has.apply(ModItems.BATTERY_PACK_BATTERY_QUANTUM.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RAD_ABSORBER_BASE.get(), 1)
                    .pattern("ICI")
                    .pattern("CPC")
                    .pattern("ICI")
                    .define('I', Items.COPPER_INGOT)
                    .define('C', ModItems.POWDER_COAL.get())
                    .define('P', ModItems.POWDER_LEAD.get())
                    .unlockedBy("has_lead_powder", has.apply(ModItems.POWDER_LEAD.get()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RAD_ABSORBER_RED.get(), 1)
                    .pattern("ICI")
                    .pattern("CPC")
                    .pattern("ICI")
                    .define('I', ModItems.INGOT_TITANIUM.get())
                    .define('C', ModItems.POWDER_COAL.get())
                    .define('P', ModBlocks.RAD_ABSORBER_BASE.get())
                    .unlockedBy("has_rad_absorber_base", has.apply(ModBlocks.RAD_ABSORBER_BASE.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RAD_ABSORBER_GREEN.get(), 1)
                    .pattern("ICI")
                    .pattern("CPC")
                    .pattern("ICI")
                    .define('I', ModItemTags.ANY_PLASTIC_INGOT)
                    .define('C', ModItems.POWDER_DESH_MIX.get())
                    .define('P', ModBlocks.RAD_ABSORBER_RED.get())
                    .unlockedBy("has_rad_absorber_red", has.apply(ModBlocks.RAD_ABSORBER_RED.get().asItem()))
                    .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RAD_ABSORBER_PINK.get(), 1)
                    .pattern("ICI")
                    .pattern("CPC")
                    .pattern("ICI")
                    .define('I', ModItems.INGOT_SATURNITE.get())
                    .define('C', ModItems.POWDER_NITAN_MIX.get())
                    .define('P', ModBlocks.RAD_ABSORBER_GREEN.get())
                    .unlockedBy("has_rad_absorber_green", has.apply(ModBlocks.RAD_ABSORBER_GREEN.get().asItem()))
                    .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SAND_MIX_URANIUM.get(), 8)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItems.POWDER_URANIUM.get())
                .unlockedBy("has_uranium_powder", has.apply(ModItems.POWDER_URANIUM.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SAND_MIX_POLONIUM.get(), 8)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItems.POWDER_POLONIUM.get())
                .unlockedBy("has_polonium_powder", has.apply(ModItems.POWDER_POLONIUM.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SAND_MIX_BORON.get(), 8)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItems.POWDER_BORON.get())
                .unlockedBy("has_boron_powder", has.apply(ModItems.POWDER_BORON.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SAND_MIX_LEAD.get(), 8)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItems.POWDER_LEAD.get())
                .unlockedBy("has_lead_powder", has.apply(ModItems.POWDER_LEAD.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SAND_MIX_QUARTZ.get(), 1)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItemTags.ANY_SAND)
                .requires(ModItems.POWDER_QUARTZ.get())
                .requires(ModItems.POWDER_QUARTZ.get())
                .unlockedBy("has_quartz_powder", has.apply(ModItems.POWDER_QUARTZ.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PRESS_PREHEATER.get())
        .pattern("CCC")
        .pattern("SLS")
        .pattern("TST")
        .define('C', ModItems.PLATE_COPPER.get())
        .define('S', Blocks.STONE)
        .define('L', FluidTankIngredient.of(Fluids.LAVA.get()))
        .define('T', ModItems.INGOT_TUNGSTEN.get())
        .unlockedBy("has_tungsten", has.apply(ModItems.INGOT_TUNGSTEN.get()))
        .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ANCHOR_REMOTE.get())
        .requires(Items.DIAMOND)
        .requires(ModItems.DUCTTAPE.get())
        .requires(ModItems.CIRCUIT_BASIC.get())
        .unlockedBy("has_diamond", has.apply(Items.DIAMOND))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FIELD_DISTURBER.get())
        .pattern("ICI")
        .pattern("CAC")
        .pattern("ICI")
        .define('I', ModItems.INGOT_STARMETAL.get())
        .define('C', ModItems.CIRCUIT_BISMOID.get())
        .define('A', ModItems.GEM_ALEXANDRITE.get())
        .unlockedBy("has_alexandrite", has.apply(ModItems.GEM_ALEXANDRITE.get()))
        .save(pWriter);
ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AMS_CORE_EYEOFHARMONY.get(), 1)
                    .pattern("ALA")
                    .pattern("LSL")
                    .pattern("ALA")
                    .define('A', ModItems.PLATE_DALEKANIUM.get())
                    .define('L', new FluidContainerIngredient(ModItems.FLUID_BARREL.get(), Fluids.LAVA.get()))
                    .define('S', ModItems.BLACK_HOLE.get())
                    .unlockedBy("has_black_hole", has.apply(ModItems.BLACK_HOLE.get()))
                    .save(withContainers(pWriter, true));
ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BDCL.get())
        .requires(ModItemTags.ANY_TAR)
        .requires(new FluidContainerIngredient(ModItems.FLUID_TANK.get(), Fluids.WATER.get()))
        .requires(Items.WHITE_DYE)
        .unlockedBy("has_tar", InventoryChangeTrigger.TriggerInstance.hasItems(net.minecraft.advancements.critereon.ItemPredicate.Builder.item().of(ModItemTags.ANY_TAR).build()))
        .save(withContainers(pWriter, false));

            if (!GeneralConfig.ENABLE_528) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.REACTOR_SENSOR.get())
                        .pattern("WPW")
                        .pattern("CMC")
                        .pattern("PPP")
                        .define('W', ModItems.WIRE_FINE_TUNGSTEN.get())
                        .define('P', ModItems.PLATE_LEAD.get())
                        .define('C', ModItems.CIRCUIT_BASIC.get())
                        .define('M', ModItems.MAGNETRON.get())
                        .unlockedBy("has_magnetron", has.apply(ModItems.MAGNETRON.get()))
                        .save(pWriter);

                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.INF_WATER.get(), 1)
                        .pattern("222")
                        .pattern("131")
                        .pattern("222")
                        .define('1', new FluidContainerIngredient(ModItems.FLUID_TANK.get(), Fluids.WATER.get()))
                        .define('2', ModItems.PLATE_ALUMINIUM.get())
                        .define('3', Items.DIAMOND)
                        .unlockedBy("has_diamond", has.apply(Items.DIAMOND))
                        .save(withContainers(pWriter, true));

                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.INF_WATER_MK2.get(), 1)
                        .pattern("BPB")
                        .pattern("PTP")
                        .pattern("BPB")
                        .define('B', ModItems.INF_WATER.get())
                        .define('P', ModItems.PIPE_STEEL.get())
                        .define('T', ModItems.SHELL_STEEL.get())
                        .unlockedBy("has_inf_water", has.apply(ModItems.INF_WATER.get()))
                        .save(pWriter);
            }


ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PART_GENERIC_PISTON_ELECTRIC.get(), 4)
        .pattern(" I ")
        .pattern("CPC")
        .pattern(" I ")
        .define('I', ModItemTags.ANY_RESISTANTALLOY_INGOT)
        .define('C', ModItemTags.ANY_PLASTIC_INGOT)
        .define('P', ModItems.MOTOR.get())
        .unlockedBy("has_motor", has.apply(ModItems.MOTOR.get()))
        .save(pWriter);
        generateCM(pWriter, has);
    }

    private static void generateCM(Consumer<FinishedRecipe> pWriter, Function<Item, InventoryChangeTrigger.TriggerInstance> has) {

Item[] cmBlocks = {
        ModItems.CM_BLOCK_STEEL.get(),
        ModItems.CM_BLOCK_BISMOID.get(),
        ModItems.CM_BLOCK_DESH.get(),
        ModItems.CM_BLOCK_RESISTANT.get()
};

Item[] cmSheets = {
        ModItems.CM_SHEET_STEEL.get(),
        ModItems.CM_SHEET_BISMOID.get(),
        ModItems.CM_SHEET_DESH.get(),
        ModItems.CM_SHEET_RESISTANT.get()
};

Item[] cmTanks = {
        ModItems.CM_TANK_STEEL.get(),
        ModItems.CM_TANK_BISMOID.get(),
        ModItems.CM_TANK_DESH.get(),
        ModItems.CM_TANK_RESISTANT.get()
};





for (int i = 0; i < 4; i++) {
    Item block = cmBlocks[i];

    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cmSheets[i], 16)
            .pattern("BB")
            .pattern("BB")
            .define('B', block)
            .unlockedBy("has_cm_block", has.apply(block))
            .save(pWriter);

    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cmTanks[i], 4)
            .pattern(" B ")
            .pattern("BGB")
            .pattern(" B ")
            .define('B', block)
            .define('G', ModItemTags.ANY_GLASS_BLOCKS)
            .unlockedBy("has_cm_block", has.apply(block))
            .save(pWriter);


}


Item[] cmEngines = {
        ModItems.CM_ENGINE_BASIC.get(),
        ModItems.CM_ENGINE_DESH.get(),
        ModItems.CM_ENGINE_BISMUTH.get()
};

Item[] motors = {
        ModItems.MOTOR.get(),
        ModItems.MOTOR_DESH.get(),
        ModItems.MOTOR_BISMUTH.get()
};



for (int i = 0; i < cmEngines.length; i++) {
    Item motor = motors[i];

    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cmEngines[i])
            .pattern(" I ")
            .pattern("IMI")
            .pattern(" I ")
            .define('I', ModItems.INGOT_STEEL.get())
            .define('M', motor)
            .unlockedBy("has_motor", has.apply(motor))
            .save(pWriter);
}

Item[] cmCircuits = {
        ModItems.CM_CIRCUIT_VACUUM.get(),
        ModItems.CM_CIRCUIT_ANALOG.get(),
        ModItems.CM_CIRCUIT_BASIC.get(),
        ModItems.CM_CIRCUIT_ADVANCED.get(),
        ModItems.CM_CIRCUIT_BISMOID.get()
};

Item[] circuits = {
        ModItems.CIRCUIT_VACUUM_TUBE.get(),
        ModItems.CIRCUIT_ANALOG.get(),
        ModItems.CIRCUIT_BASIC.get(),
        ModItems.CIRCUIT_ADVANCED.get(),
        ModItems.CIRCUIT_BISMOID.get()
};



for (int i = 0; i < cmCircuits.length; i++) {
    Item circuit = circuits[i];

    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cmCircuits[i])
            .pattern(" I ")
            .pattern("IMI")
            .pattern(" I ")
            .define('I', ModItems.INGOT_STEEL.get())
            .define('M', circuit)
            .unlockedBy("has_circuit", has.apply(circuit))
            .save(pWriter);
}

ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CM_FLUX.get())
        .pattern("NNN")
        .pattern("ZCZ")
        .pattern("NNN")
        .define('Z', ModItems.PLATE_CAST_ZIRCONIUM.get())
        .define('N', ModItems.NEUTRON_REFLECTOR.get())
        .define('C', ModItems.REACTOR_CORE.get())
        .unlockedBy("has_neutron_reflector", has.apply(ModItems.NEUTRON_REFLECTOR.get()))
        .save(pWriter);

ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CM_HEAT.get())
        .pattern("PCP")
        .pattern("PCP")
        .pattern("PCP")
        .define('P', ModItems.PLATE_POLYMER.get())
        .define('C', Items.COPPER_INGOT)
        .unlockedBy("has_polymer_plate", has.apply(ModItems.PLATE_POLYMER.get()))
        .save(pWriter);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CELL_DEUTERIUM.get(), 8)
                .pattern("DDD")
                .pattern("DTD")
                .pattern("DDD")
                .define('D', ModItems.CELL_EMPTY.get())
                .define('T', ModItems.MIKE_DEUT.get())
                .unlockedBy("has_cell_empty", has.apply(ModItems.CELL_EMPTY.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PART_GENERIC_PISTON_HYDRAULIC.get(), 4)
                .pattern(" I ")
                .pattern("CPC")
                .pattern(" I ")
                .define('I', ModItems.INGOT_STEEL.get())
                .define('C', ModItems.INGOT_TITANIUM.get())
                .define('P', FluidTankIngredient.of(Fluids.LUBRICANT.get()))
                .unlockedBy("has_titanium", has.apply(ModItems.INGOT_TITANIUM.get()))
                .save(withContainers(pWriter, true));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.MACHINE_DRAIN.get())
                .pattern("PPP")
                .pattern("T  ")
                .pattern("PPP")
                .define('P', ModItems.PLATE_CAST_STEEL.get())
                .define('T', ModItems.TANK_STEEL.get())
                .unlockedBy("has_steel_tank", has.apply(ModItems.TANK_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_REQUEST.get())
                .pattern("E")
                .pattern("D")
                .define('E', ModItems.CIRCUIT_CHIP.get())
                .define('D', WorkbenchItems.DRONE_PATROL.get())
                .unlockedBy("has_patrol_drone", has.apply(WorkbenchItems.DRONE_PATROL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_WAYPOINT_REQUEST.get(), 4)
                .pattern("G")
                .pattern("T")
                .pattern("C")
                .define('G', Items.BLUE_DYE)
                .define('T', Blocks.REDSTONE_TORCH)
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .unlockedBy("has_basic_circuit", has.apply(ModItems.CIRCUIT_BASIC.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_CRATE_REQUESTER.get())
                .pattern("T")
                .pattern("C")
                .pattern("B")
                .define('T', WorkbenchItems.DRONE_WAYPOINT_REQUEST.get())
                .define('C', ModItems.CRATE_STEEL_ITEM.get())
                .define('B', Items.YELLOW_DYE)
                .unlockedBy("has_request_waypoint", has.apply(WorkbenchItems.DRONE_WAYPOINT_REQUEST.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_CRATE_PROVIDER.get())
                .pattern("T")
                .pattern("C")
                .pattern("B")
                .define('T', WorkbenchItems.DRONE_WAYPOINT_REQUEST.get())
                .define('C', ModItems.CRATE_STEEL_ITEM.get())
                .define('B', Items.ORANGE_DYE)
                .unlockedBy("has_request_waypoint", has.apply(WorkbenchItems.DRONE_WAYPOINT_REQUEST.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_DOCK.get())
                .pattern("T")
                .pattern("C")
                .pattern("B")
                .define('T', WorkbenchItems.DRONE_WAYPOINT_REQUEST.get())
                .define('C', ModItems.CRATE_STEEL_ITEM.get())
                .define('B', ModItems.CIRCUIT_ADVANCED.get())
                .unlockedBy("has_request_waypoint", has.apply(WorkbenchItems.DRONE_WAYPOINT_REQUEST.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_PATROL.get(), 2)
                .pattern(" P ")
                .pattern("HCH")
                .pattern(" B ")
                .define('P', ModItemTags.ANY_PLASTIC_INGOT)
                .define('H', ModItems.PIPE_STEEL.get())
                .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .define('B', ModItems.SHELL_STEEL.get())
                .unlockedBy("has_vacuum_tube", has.apply(ModItems.CIRCUIT_VACUUM_TUBE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_PATROL_CHUNKLOADING.get())
                .pattern("E")
                .pattern("D")
                .define('E', Items.ENDER_PEARL)
                .define('D', WorkbenchItems.DRONE_PATROL.get())
                .unlockedBy("has_patrol_drone", has.apply(WorkbenchItems.DRONE_PATROL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_PATROL_EXPRESS.get())
                .pattern(" P ")
                .pattern("KDK")
                .pattern(" P ")
                .define('P', ModItems.PLATE_WELDED_TITANIUM.get())
                .define('K', new FluidContainerIngredient(ModItems.FLUID_TANK.get(), Fluids.KEROSENE.get()))
                .define('D', WorkbenchItems.DRONE_PATROL.get())
                .unlockedBy("has_patrol_drone", has.apply(WorkbenchItems.DRONE_PATROL.get()))
                .save(withContainers(pWriter, true));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_PATROL_EXPRESS_CHUNKLOADING.get())
                .pattern("E")
                .pattern("D")
                .define('E', Items.ENDER_PEARL)
                .define('D', WorkbenchItems.DRONE_PATROL_EXPRESS.get())
                .unlockedBy("has_express_drone", has.apply(WorkbenchItems.DRONE_PATROL_EXPRESS.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_PATROL_EXPRESS_CHUNKLOADING.get())
                .pattern(" P ")
                .pattern("KDK")
                .pattern(" P ")
                .define('P', ModItems.PLATE_WELDED_TITANIUM.get())
                .define('K', new FluidContainerIngredient(ModItems.FLUID_TANK.get(), Fluids.KEROSENE.get()))
                .define('D', WorkbenchItems.DRONE_PATROL_CHUNKLOADING.get())
                .unlockedBy("has_chunkloading_drone", has.apply(WorkbenchItems.DRONE_PATROL_CHUNKLOADING.get()))
                .save(withContainers(pWriter, true), MODID + ":drone_express_chunkloading_from_chunkloading");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.DRONE_PATROL.get())
                .requires(WorkbenchItems.DRONE_PATROL_CHUNKLOADING.get())
                .unlockedBy("has_chunkloading_drone", has.apply(WorkbenchItems.DRONE_PATROL_CHUNKLOADING.get()))
                .save(pWriter, MODID + ":drone_patrol_without_chunkloading");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.DRONE_PATROL_EXPRESS.get())
                .requires(WorkbenchItems.DRONE_PATROL_EXPRESS_CHUNKLOADING.get())
                .unlockedBy("has_express_chunkloading_drone", has.apply(WorkbenchItems.DRONE_PATROL_EXPRESS_CHUNKLOADING.get()))
                .save(pWriter, MODID + ":drone_patrol_express_without_chunkloading");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_LINKER.get())
                .pattern("T")
                .pattern("C")
                .define('T', WorkbenchItems.DRONE_WAYPOINT.get())
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .unlockedBy("has_drone_waypoint", has.apply(WorkbenchItems.DRONE_WAYPOINT.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_WAYPOINT.get(), 4)
                .pattern("G")
                .pattern("T")
                .pattern("C")
                .define('G', Items.GREEN_DYE)
                .define('T', Blocks.REDSTONE_TORCH)
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .unlockedBy("has_basic_circuit", has.apply(ModItems.CIRCUIT_BASIC.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.DRONE_CRATE.get())
                .pattern("T")
                .pattern("C")
                .define('T', WorkbenchItems.DRONE_WAYPOINT.get())
                .define('C', ModItems.CRATE_STEEL_ITEM.get())
                .unlockedBy("has_drone_waypoint", has.apply(WorkbenchItems.DRONE_WAYPOINT.get()))
                .save(pWriter);

        Ingredient[] craneCasings = {
                Ingredient.of(Blocks.STONE_BRICKS),
                Ingredient.of(Items.IRON_INGOT),
                Ingredient.of(ModItems.INGOT_STEEL.get())
        };

        String[] craneCasingNames = {
                "stone",
                "iron",
                "steel"
        };

        int[] craneAmounts = {1, 2, 4};

        for (int i = 0; i < craneCasings.length; i++) {
            Ingredient casing = craneCasings[i];
            String suffix = craneCasingNames[i];
            int amount = craneAmounts[i];

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRANE_INSERTER.get(), amount)
                    .pattern("CCC")
                    .pattern("C C")
                    .pattern("CBC")
                    .define('C', casing)
                    .define('B', ModItems.CONVEYOR_REGULAR.get())
                    .unlockedBy("has_conveyor_wand", has.apply(ModItems.CONVEYOR_REGULAR.get()))
                    .save(pWriter, MODID + ":crane_inserter_" + suffix + "_wand");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRANE_EXTRACTOR.get(), amount)
                    .pattern("CCC")
                    .pattern("CPC")
                    .pattern("CBC")
                    .define('C', casing)
                    .define('B', ModItems.CONVEYOR_REGULAR.get())
                    .define('P', ModItems.PART_GENERIC_PISTON_PNEUMATIC.get())
                    .unlockedBy("has_conveyor_wand", has.apply(ModItems.CONVEYOR_REGULAR.get()))
                    .save(pWriter, MODID + ":crane_extractor_" + suffix + "_wand");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRANE_GRABBER.get(), amount)
                    .pattern("C C")
                    .pattern("P P")
                    .pattern("CBC")
                    .define('C', casing)
                    .define('B', ModItems.CONVEYOR_REGULAR.get())
                    .define('P', ModItems.PART_GENERIC_PISTON_PNEUMATIC.get())
                    .unlockedBy("has_conveyor_wand", has.apply(ModItems.CONVEYOR_REGULAR.get()))
                    .save(pWriter, MODID + ":crane_grabber_" + suffix + "_wand");
        }

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRANE_BOXER.get())
                .pattern("WWW")
                .pattern("WPW")
                .pattern("CCC")
                .define('W', ItemTags.PLANKS)
                .define('P', ModItems.PART_GENERIC_PISTON_PNEUMATIC.get())
                .define('C', ModItems.CONVEYOR_REGULAR.get())
                .unlockedBy("has_conveyor_wand", has.apply(ModItems.CONVEYOR_REGULAR.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRANE_UNBOXER.get())
                .pattern("WWW")
                .pattern("WPW")
                .pattern("CCC")
                .define('W', Items.STICK)
                .define('P', Items.SHEARS)
                .define('C', ModItems.CONVEYOR_REGULAR.get())
                .unlockedBy("has_conveyor_wand", has.apply(ModItems.CONVEYOR_REGULAR.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRANE_ROUTER.get())
                .pattern("PIP")
                .pattern("ICI")
                .pattern("PIP")
                .define('P', ModItems.PART_GENERIC_PISTON_PNEUMATIC.get())
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .unlockedBy("has_basic_circuit", has.apply(ModItems.CIRCUIT_BASIC.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRANE_SPLITTER.get())
                .pattern("III")
                .pattern("PCP")
                .pattern("III")
                .define('P', ModItems.PART_GENERIC_PISTON_PNEUMATIC.get())
                .define('I', ModItems.INGOT_STEEL.get())
                .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .unlockedBy("has_vacuum_tube", has.apply(ModItems.CIRCUIT_VACUUM_TUBE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRANE_PARTITIONER.get())
                .pattern(" M ")
                .pattern("BCB")
                .define('M', ModItems.CIRCUIT_CHIP.get())
                .define('B', ModItems.CONVEYOR_REGULAR.get())
                .define('C', ModItems.CRATE_STEEL_ITEM.get())
                .unlockedBy("has_conveyor_wand", has.apply(ModItems.CONVEYOR_REGULAR.get()))
                .save(pWriter);

    }

    private static Consumer<FinishedRecipe> withContainers(Consumer<FinishedRecipe> writer, boolean shaped) {
        return recipe -> writer.accept(new FinishedRecipe() {
            @Override public void serializeRecipeData(JsonObject json) { recipe.serializeRecipeData(json); }
            @Override public ResourceLocation getId() { return recipe.getId(); }
            @Override public RecipeSerializer<?> getType() { return shaped ? com.hbm.inventory.recipes.ContainerCraftingRecipes.SHAPED.get() : com.hbm.inventory.recipes.ContainerCraftingRecipes.SHAPELESS.get(); }
            @Override public JsonObject serializeAdvancement() { return recipe.serializeAdvancement(); }
            @Override public ResourceLocation getAdvancementId() { return recipe.getAdvancementId(); }
        });
    }

    /** Ванильный сериализатор Forge поддерживает NBT результата, builder его не записывает. */
    private static Consumer<FinishedRecipe> withVariant(Consumer<FinishedRecipe> writer, int variant) {
        return recipe -> writer.accept(new FinishedRecipe() {
            @Override public void serializeRecipeData(JsonObject json) {
                recipe.serializeRecipeData(json);
                json.getAsJsonObject("result").addProperty("nbt", "{CustomModelData:" + variant + "}");
            }
            @Override public ResourceLocation getId() { return recipe.getId(); }
            @Override public RecipeSerializer<?> getType() { return recipe.getType(); }
            @Override public JsonObject serializeAdvancement() { return recipe.serializeAdvancement(); }
            @Override public ResourceLocation getAdvancementId() { return recipe.getAdvancementId(); }
        });
    }
}
