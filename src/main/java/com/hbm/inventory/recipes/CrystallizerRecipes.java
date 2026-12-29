package com.hbm.inventory.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.common.TagStack;
import com.hbm.items.ModItemTags;
import com.hbm.items.ModItems;
import com.hbm.items.ModToolItems;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.machine.ItemChemicalDye.EnumChemDye;
import com.hbm.util.HBMEnums;
import com.hbm.items.machine.ItemScraps;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreGrade;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CrystallizerRecipes {

    protected static final Map<Object, CrystallizerRecipe> recipes = new LinkedHashMap<>();
    private static final Map<Object, Integer> amounts = new LinkedHashMap<>();

    private static final int BASE_TIME = 600;
    private static final int UTILITY_TIME = 100;

    public static void register() {
        recipes.clear();
        amounts.clear();
        FluidStackHBM peroxide = new FluidStackHBM(Fluids.PEROXIDE.get(), 500);
        FluidStackHBM sulfuric = new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 500);
        registerRecipe(ModItemTags.ORE_COAL, new CrystallizerRecipe(ModItems.CRYSTAL_COAL.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_IRON, new CrystallizerRecipe(ModItems.CRYSTAL_IRON.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_GOLD, new CrystallizerRecipe(ModItems.CRYSTAL_GOLD.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_REDSTONE, new CrystallizerRecipe(ModItems.CRYSTAL_REDSTONE.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_LAPIS, new CrystallizerRecipe(ModItems.CRYSTAL_LAPIS.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_DIAMOND, new CrystallizerRecipe(ModItems.CRYSTAL_DIAMOND.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_URANIUM, new CrystallizerRecipe(ModItems.CRYSTAL_URANIUM.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItemTags.ORE_THORIUM, new CrystallizerRecipe(ModItems.CRYSTAL_THORIUM.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItemTags.ORE_PLUTONIUM, new CrystallizerRecipe(ModItems.CRYSTAL_PLUTONIUM.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItemTags.ORE_TITANIUM, new CrystallizerRecipe(ModItems.CRYSTAL_TITANIUM.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItemTags.ORE_TUNGSTEN, new CrystallizerRecipe(ModItems.CRYSTAL_TUNGSTEN.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItemTags.ORE_LEAD, new CrystallizerRecipe(ModItems.CRYSTAL_LEAD.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_COBALT, new CrystallizerRecipe(ModItems.CRYSTAL_COBALT.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItemTags.ORE_BERYLLIUM, new CrystallizerRecipe(ModItems.CRYSTAL_BERYLLIUM.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_SCHRABIDIUM, new CrystallizerRecipe(ModItems.CRYSTAL_SCHRABIDIUM.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItemTags.ORE_COPPER, new CrystallizerRecipe(ModItems.CRYSTAL_COPPER.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_ALUMINIUM, new CrystallizerRecipe(ModItems.CRYSTAL_ALUMINIUM.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_NITER, new CrystallizerRecipe(ModItems.CRYSTAL_NITER.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_SULFUR, new CrystallizerRecipe(ModItems.CRYSTAL_SULFUR.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_FLUORITE, new CrystallizerRecipe(ModItems.CRYSTAL_FLUORITE.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_CINNABAR, new CrystallizerRecipe(ModItems.CRYSTAL_CINNABAR.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItemTags.ORE_RARE_EARTH, new CrystallizerRecipe(ModItems.CRYSTAL_RARE.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItems.ORE_METEOR_IRON_ITEM.get(), new CrystallizerRecipe(ModItems.CRYSTAL_IRON.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItems.ORE_METEOR_COPPER_ITEM.get(), new CrystallizerRecipe(ModItems.CRYSTAL_COPPER.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItems.ORE_GNEISS_LITHIUM.get(), new CrystallizerRecipe(ModItems.CRYSTAL_LITHIUM.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItems.RAW_SCHRABIDIUM.get(), new CrystallizerRecipe(ModItems.CRYSTAL_SCHRABIDIUM.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItems.ORE_NETHER_FIRE.get(), new CrystallizerRecipe(ModItems.CRYSTAL_PHOSPHORUS.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItems.ORE_TIKITE.get(), new CrystallizerRecipe(ModItems.CRYSTAL_TRIXITE.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItems.RAW_TIKITE.get(), new CrystallizerRecipe(ModItems.CRYSTAL_TRIXITE.get(), BASE_TIME).prod(0.05F), sulfuric);
        registerRecipe(ModItems.GRAVEL_DIAMOND.get(), new CrystallizerRecipe(ModItems.CRYSTAL_DIAMOND.get(), BASE_TIME).prod(0.05F), peroxide);
        registerRecipe(ModItems.INGOT_SCHRARANIUM.get(), new CrystallizerRecipe(ModItems.CRYSTAL_SCHRARANIUM.get(), BASE_TIME).prod(0.05F), peroxide);

        // Utility and material processing recipes.
        registerRecipe(ModItems.POWDER_CALCIUM.get(), new CrystallizerRecipe(new ItemStack(ModItems.POWDER_CEMENT.get(), 8), UTILITY_TIME).prod(0.1F), new FluidStackHBM(Fluids.REDMUD.get(), 75));
        registerRecipe(net.minecraft.tags.ItemTags.SAND, new CrystallizerRecipe(ModItems.INGOT_FIBERGLASS.get(), UTILITY_TIME).prod(0.15F), peroxide);
        registerRecipe(ModItems.INGOT_SILICON.get(), new CrystallizerRecipe(new ItemStack(Items.QUARTZ, 2), UTILITY_TIME).prod(0.1F), new FluidStackHBM(Fluids.OXYGEN.get(), 250));
        registerRecipe(Items.REDSTONE_BLOCK, new CrystallizerRecipe(ModItems.INGOT_MERCURY.get(), BASE_TIME).prod(0.25F), peroxide);
        registerRecipe(ModItems.CRYSTAL_CINNABAR.get(), new CrystallizerRecipe(new ItemStack(ModItems.INGOT_MERCURY.get(), 3), BASE_TIME).prod(0.25F), peroxide);
        registerRecipe(ModItems.POWDER_BORAX.get(), new CrystallizerRecipe(new ItemStack(ModItems.POWDER_BORON_TINY.get(), 3), BASE_TIME).prod(0.25F), new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 500));
        registerRecipe(Items.COAL_BLOCK, new CrystallizerRecipe(ModBlocks.BLOCK_GRAPHITE.get(), BASE_TIME), peroxide);
        registerRecipe(Items.COBBLESTONE, new CrystallizerRecipe(ModBlocks.REINFORCED_STONE.get(), UTILITY_TIME), peroxide);
        registerRecipe(ModItems.GRAVEL_OBSIDIAN.get(), new CrystallizerRecipe(ModBlocks.BRICK_OBSIDIAN.get(), UTILITY_TIME), peroxide);
        registerRecipe(Items.ROTTEN_FLESH, new CrystallizerRecipe(Items.LEATHER, UTILITY_TIME).prod(0.25F), peroxide);
        registerRecipe(ModItems.COAL_INFERNAL.get(), new CrystallizerRecipe(ModItems.SOLID_FUEL.get(), UTILITY_TIME), peroxide);
        registerRecipe(ModItems.STONE_GNEISS.get(), new CrystallizerRecipe(ModItems.POWDER_LITHIUM.get(), UTILITY_TIME).prod(0.25F), peroxide);
        registerRecipe(Items.BONE_MEAL, new CrystallizerRecipe(new ItemStack(Items.SLIME_BALL, 4), 20), new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 250));
        registerRecipe(Items.BONE, new CrystallizerRecipe(new ItemStack(Items.SLIME_BALL, 16), 20), new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 1000));
        registerRecipe(ModItems.PLANT_ITEM_MUSTARDWILLOW.get(), new CrystallizerRecipe(ModItems.POWDER_CADMIUM.get(), UTILITY_TIME).setReq(10), new FluidStackHBM(Fluids.RADIOSOLVENT.get(), 250));
        registerRecipe(ItemEnumMulti.createStackWithMeta(ModItems.POWDER_ASH, 1, HBMEnums.EnumAshType.FULLERENE.ordinal()), new CrystallizerRecipe(ModItems.INGOT_CFT.get(), BASE_TIME).prod(0.1F).setReq(4), new FluidStackHBM(Fluids.XYLENE.get(), 1000));
        registerRecipe(ModItemTags.DUSTS_DIAMOND, new CrystallizerRecipe(Items.DIAMOND, UTILITY_TIME), peroxide);
        registerRecipe(ModItemTags.DUSTS_EMERALD, new CrystallizerRecipe(Items.EMERALD, UTILITY_TIME), peroxide);
        registerRecipe(ModItemTags.DUSTS_LAPIS, new CrystallizerRecipe(Items.LAPIS_LAZULI, UTILITY_TIME), peroxide);
        registerRecipe(ModItems.POWDER_SEMTEX_MIX.get(), new CrystallizerRecipe(ModItems.INGOT_SEMTEX.get(), BASE_TIME), peroxide);
        registerRecipe(ModItems.POWDER_DESH_READY.get(), new CrystallizerRecipe(ModItems.INGOT_DESH.get(), BASE_TIME), peroxide);
        registerRecipe(ModItems.POWDER_METEORITE.get(), new CrystallizerRecipe(ModItems.FRAGMENT_METEORITE.get(), UTILITY_TIME), peroxide);
        registerRecipe(ModItems.POWDER_CADMIUM.get(), new CrystallizerRecipe(new ItemStack(ModItems.INGOT_RUBBER.get(), 16), UTILITY_TIME), new FluidStackHBM(Fluids.FISHOIL.get(), 4000));
        registerRecipe(ModItems.POWDER_SAWDUST.get(), new CrystallizerRecipe(ModItems.CORDITE.get(), 20).prod(0.25F), new FluidStackHBM(Fluids.NITROGLYCERIN.get(), 250));
        registerRecipe(ModItems.REBAR_ITEM.get(), new CrystallizerRecipe(ModItems.CONCRETE_REBAR.get(), 1), new FluidStackHBM(Fluids.CONCRETE.get(), 1000));
        registerRecipe(ModToolItems.METEORITE_SWORD_TREATED.get(), new CrystallizerRecipe(ModToolItems.METEORITE_SWORD_ETCHED.get(), BASE_TIME), peroxide);
        registerRecipe(ModItems.POWDER_IMPURE_OSMIRIDIUM.get(), new CrystallizerRecipe(ModItems.CRYSTAL_OSMIRIDIUM.get(), BASE_TIME), new FluidStackHBM(Fluids.SCHRABIDIC.get(), 1000));
        registerRecipe(ModItems.OIL_TAR_CRUDE.get(), new CrystallizerRecipe(ModItems.OIL_TAR_WAX.get(), 20), new FluidStackHBM(Fluids.CHLORINE.get(), 250));
        registerRecipe(ModItems.OIL_TAR_CRACK.get(), new CrystallizerRecipe(ModItems.OIL_TAR_WAX.get(), 20), new FluidStackHBM(Fluids.CHLORINE.get(), 100));
        registerRecipe(ModItems.OIL_TAR_PARAFFIN.get(), new CrystallizerRecipe(ModItems.OIL_TAR_WAX.get(), 20), new FluidStackHBM(Fluids.CHLORINE.get(), 100));
        registerRecipe(ModItems.OIL_TAR_WAX.get(), new CrystallizerRecipe(ModItems.PELLET_CHARGED.get(), 200), new FluidStackHBM(Fluids.IONGEL.get(), 500));
        registerRecipe(ModItems.OIL_TAR_PARAFFIN.get(), new CrystallizerRecipe(ModItems.PILL_RED.get(), 200), new FluidStackHBM(Fluids.ESTRADIOL.get(), 250));
        registerRecipe(net.minecraft.tags.ItemTags.SAND, new CrystallizerRecipe(Blocks.CLAY, 20), new FluidStackHBM(Fluids.COLLOID.get(), 1000));
        registerRecipe(ModItems.SAND_MIX_QUARTZ.get(), new CrystallizerRecipe(new ItemStack(ModItems.BALL_DYNAMITE.get(), 16), 20), new FluidStackHBM(Fluids.NITROGLYCERIN.get(), 1000));
        registerRecipe(ModItemTags.DUSTS_NETHER_QUARTZ, new CrystallizerRecipe(new ItemStack(ModItems.BALL_DYNAMITE.get(), 4), 20), new FluidStackHBM(Fluids.NITROGLYCERIN.get(), 250));
        registerRecipe(ModItems.POWDER_CINNABAR.get(), new CrystallizerRecipe(ModItems.CINNABAR.get(), UTILITY_TIME), new FluidStackHBM(Fluids.PEROXIDE.get(), 50));
        registerRecipe(ModItems.MOON_TURF.get(), new CrystallizerRecipe(ModItems.CHUNK_ORE_MOONSTONE.get(), 1200).setReq(16), peroxide);

        for (HBMEnums.ScrapType type : HBMEnums.ScrapType.values()) {
            registerRecipe(ItemEnumMulti.createStackWithMeta(ModItems.SCRAP_PLASTIC, 1, type.ordinal()),
                    new CrystallizerRecipe(ItemEnumMulti.createStackWithMeta(ModItems.CIRCUIT_STAR_PIECE, 1, type.ordinal()), BASE_TIME), peroxide);
        }

        registerRecipe(ModItems.CHUNK_ORE_MALACHITE.get(), new CrystallizerRecipe(
                ItemScraps.create(new Mats.MaterialStack(Mats.MAT_COPPER, MaterialShapes.INGOT.q(1))), 300).prod(0.1F),
                new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 250));

        registerRecipe(ModItems.INGOT_BIORUBBER.get(),
                new CrystallizerRecipe(ModItems.INGOT_RUBBER.get(), 20).prod(0.15F),
                new FluidStackHBM(Fluids.SOURGAS.get(), 25));
        registerRecipe(ModItems.SCRAP_OIL.get(),
                new CrystallizerRecipe(ModItems.NUGGET_ARSENIC.get(), UTILITY_TIME).prod(0.3F).setReq(16),
                new FluidStackHBM(Fluids.RADIOSOLVENT.get(), 100));

        for (FluidTypeHBM oil : new FluidTypeHBM[]{Fluids.WOODOIL.get(), Fluids.FISHOIL.get(), Fluids.LIGHTOIL.get()}) {
            FluidStackHBM dye = new FluidStackHBM(oil, 100);
            registerRecipe(ModItemTags.DUSTS_COAL, new CrystallizerRecipe(ItemEnumMulti.createStackWithMeta(ModItems.CHEMICAL_DYE, 4, EnumChemDye.BLACK.ordinal()), 20).prod(0.15F), dye);
            registerRecipe(ModItemTags.DUSTS_TITANIUM, new CrystallizerRecipe(ItemEnumMulti.createStackWithMeta(ModItems.CHEMICAL_DYE, 4, EnumChemDye.WHITE.ordinal()), 20).prod(0.15F), dye);
            registerRecipe(ModItemTags.DUSTS_IRON, new CrystallizerRecipe(ItemEnumMulti.createStackWithMeta(ModItems.CHEMICAL_DYE, 4, EnumChemDye.RED.ordinal()), 20).prod(0.15F), dye);
            registerRecipe(ModItems.POWDER_TUNGSTEN.get(), new CrystallizerRecipe(ItemEnumMulti.createStackWithMeta(ModItems.CHEMICAL_DYE, 4, EnumChemDye.YELLOW.ordinal()), 20).prod(0.15F), dye);
            registerRecipe(ModItemTags.DUSTS_COPPER, new CrystallizerRecipe(ItemEnumMulti.createStackWithMeta(ModItems.CHEMICAL_DYE, 4, EnumChemDye.GREEN.ordinal()), 20).prod(0.15F), dye);
            registerRecipe(ModItemTags.DUSTS_COBALT, new CrystallizerRecipe(ItemEnumMulti.createStackWithMeta(ModItems.CHEMICAL_DYE, 4, EnumChemDye.BLUE.ordinal()), 20).prod(0.15F), dye);
        }

        registerBedrockOreRecipes();
    }


    /** New bedrock ore crystallizer chain, matching upstream HBM's 37 recipes per ore family. */
    private static void registerBedrockOreRecipes() {
        for (BedrockOreType type : BedrockOreType.values()) {
            registerBedrockRecipe(type, BedrockOreGrade.BASE, BedrockOreGrade.BASE_WASHED, Fluids.WATER.get(), 250, 100, 1);
            registerBedrockRecipe(type, BedrockOreGrade.BASE_ROASTED, BedrockOreGrade.BASE_WASHED, Fluids.WATER.get(), 250, 100, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY, BedrockOreGrade.PRIMARY_SULFURIC, Fluids.SULFURIC_ACID.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_ROASTED, BedrockOreGrade.PRIMARY_SULFURIC, Fluids.SULFURIC_ACID.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY, BedrockOreGrade.PRIMARY_SOLVENT, Fluids.SOLVENT.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_ROASTED, BedrockOreGrade.PRIMARY_SOLVENT, Fluids.SOLVENT.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_NOSULFURIC, BedrockOreGrade.PRIMARY_SOLVENT, Fluids.SOLVENT.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY, BedrockOreGrade.PRIMARY_RAD, Fluids.RADIOSOLVENT.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_ROASTED, BedrockOreGrade.PRIMARY_RAD, Fluids.RADIOSOLVENT.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_NOSULFURIC, BedrockOreGrade.PRIMARY_RAD, Fluids.RADIOSOLVENT.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_NOSOLVENT, BedrockOreGrade.PRIMARY_RAD, Fluids.RADIOSOLVENT.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.SULFURIC_BYPRODUCT, BedrockOreGrade.SULFURIC_WASHED, Fluids.WATER.get(), 250, 100, 4);
            registerBedrockRecipe(type, BedrockOreGrade.SULFURIC_ROASTED, BedrockOreGrade.SULFURIC_WASHED, Fluids.WATER.get(), 250, 100, 4);
            registerBedrockRecipe(type, BedrockOreGrade.SULFURIC_ARC, BedrockOreGrade.SULFURIC_WASHED, Fluids.WATER.get(), 250, 100, 4);
            registerBedrockRecipe(type, BedrockOreGrade.SOLVENT_BYPRODUCT, BedrockOreGrade.SOLVENT_WASHED, Fluids.WATER.get(), 250, 100, 4);
            registerBedrockRecipe(type, BedrockOreGrade.SOLVENT_ROASTED, BedrockOreGrade.SOLVENT_WASHED, Fluids.WATER.get(), 250, 100, 4);
            registerBedrockRecipe(type, BedrockOreGrade.SOLVENT_ARC, BedrockOreGrade.SOLVENT_WASHED, Fluids.WATER.get(), 250, 100, 4);
            registerBedrockRecipe(type, BedrockOreGrade.RAD_BYPRODUCT, BedrockOreGrade.RAD_WASHED, Fluids.WATER.get(), 250, 100, 4);
            registerBedrockRecipe(type, BedrockOreGrade.RAD_ROASTED, BedrockOreGrade.RAD_WASHED, Fluids.WATER.get(), 250, 100, 4);
            registerBedrockRecipe(type, BedrockOreGrade.RAD_ARC, BedrockOreGrade.RAD_WASHED, Fluids.WATER.get(), 250, 100, 4);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY, BedrockOreGrade.PRIMARY_FIRST, Fluids.HYDROGEN.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_ROASTED, BedrockOreGrade.PRIMARY_FIRST, Fluids.HYDROGEN.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_SULFURIC, BedrockOreGrade.PRIMARY_FIRST, Fluids.HYDROGEN.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_NOSULFURIC, BedrockOreGrade.PRIMARY_FIRST, Fluids.HYDROGEN.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_SOLVENT, BedrockOreGrade.PRIMARY_FIRST, Fluids.HYDROGEN.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_NOSOLVENT, BedrockOreGrade.PRIMARY_FIRST, Fluids.HYDROGEN.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_RAD, BedrockOreGrade.PRIMARY_FIRST, Fluids.HYDROGEN.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_NORAD, BedrockOreGrade.PRIMARY_FIRST, Fluids.HYDROGEN.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY, BedrockOreGrade.PRIMARY_SECOND, Fluids.CHLORINE.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_ROASTED, BedrockOreGrade.PRIMARY_SECOND, Fluids.CHLORINE.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_SULFURIC, BedrockOreGrade.PRIMARY_SECOND, Fluids.CHLORINE.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_NOSULFURIC, BedrockOreGrade.PRIMARY_SECOND, Fluids.CHLORINE.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_SOLVENT, BedrockOreGrade.PRIMARY_SECOND, Fluids.CHLORINE.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_NOSOLVENT, BedrockOreGrade.PRIMARY_SECOND, Fluids.CHLORINE.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_RAD, BedrockOreGrade.PRIMARY_SECOND, Fluids.CHLORINE.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.PRIMARY_NORAD, BedrockOreGrade.PRIMARY_SECOND, Fluids.CHLORINE.get(), 250, 200, 1);
            registerBedrockRecipe(type, BedrockOreGrade.CRUMBS, BedrockOreGrade.BASE, Fluids.SLOP.get(), 1000, 200, 64);
        }
    }

    private static void registerBedrockRecipe(BedrockOreType type, BedrockOreGrade input, BedrockOreGrade output,
                                              FluidTypeHBM fluid, int fluidAmount, int duration, int inputCount) {
        CrystallizerRecipe recipe = new CrystallizerRecipe(ItemBedrockOreNew.make(output, type), duration).setReq(inputCount);
        registerRecipe(ItemBedrockOreNew.make(input, type), recipe, new FluidStackHBM(fluid, fluidAmount));
    }

    public static List<CrystallizerRecipe> getAllRecipes() {
        return new ArrayList<>(recipes.values());
    }

    public static CrystallizerRecipe getOutput(ItemStack stack, FluidTypeHBM type) {
        if (stack == null || stack.isEmpty()) return null;

        for (Map.Entry<Object, CrystallizerRecipe> entry : recipes.entrySet()) {
            if (entry.getValue().acid == type && entry.getKey() instanceof ItemStack match && matchesItem(match, stack)) {
                return entry.getValue();
            }
        }
        for (Map.Entry<Object, CrystallizerRecipe> entry : recipes.entrySet()) {
            if (entry.getValue().acid == type && entry.getKey() instanceof TagStack tag && tag.matchesRecipe(stack, true)) {
                return entry.getValue();
            }
        }

        return null;
    }

    /**
     * Required input batch size for the crane partitioner.
     * Matches the original crystallizer's input lookup, independent of acid type.
     * Unknown items return zero and must be routed to the overflow inventory.
     */
    public static int getAmount(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return 0;
        for (Map.Entry<Object, Integer> entry : amounts.entrySet()) {
            Object key = entry.getKey();
            if (key instanceof TagStack tagStack && tagStack.matchesRecipe(stack, true))
                return entry.getValue();
            if (key instanceof ItemStack match && matchesItem(match, stack))
                return entry.getValue();
        }
        return 0;
    }

    private static boolean matchesItem(ItemStack expected, ItemStack actual) {
        if (!ItemStack.isSameItem(expected, actual)) return false;
        if (expected.getItem() instanceof ItemEnumMulti) {
            int expectedMeta = expected.hasTag() ? expected.getTag().getInt("CustomModelData") : 0;
            int actualMeta = actual.hasTag() ? actual.getTag().getInt("CustomModelData") : 0;
            return expectedMeta == actualMeta;
        }
        return ItemStack.isSameItemSameTags(expected, actual);
    }

    public static Map<Object, CrystallizerRecipe> getRecipes() {
        return recipes;
    }

    public static class CrystallizerRecipe {
        public FluidTypeHBM acid;
        public int acidAmount;
        public int itemAmount = 1;
        public int duration;
        public float productivity = 0F;
        public ItemStack output;

        public CrystallizerRecipe(ItemStack output, int duration) {
            this.output = output;
            this.duration = duration;
            this.acidAmount = 500;
            this.acid = Fluids.PEROXIDE.get();
        }

        public CrystallizerRecipe setAcid(FluidTypeHBM acid, int amount) {
            this.acid = acid;
            this.acidAmount = amount;
            return this;
        }

        public CrystallizerRecipe(Item output, int duration) {
            this(new ItemStack(output), duration);
        }

        public CrystallizerRecipe(Block output, int duration) {
            this(new ItemStack(output), duration);
        }

        public CrystallizerRecipe setReq(int amount) {
            this.itemAmount = amount;
            return this;
        }

        public CrystallizerRecipe prod(float productivity) {
            this.productivity = productivity;
            return this;
        }
    }

    private static void registerRecipe(Object input, CrystallizerRecipe recipe, FluidStackHBM stack) {
        recipe.acidAmount = stack.fill;
        recipe.acid = stack.type;
        recipes.put(input, recipe);
        amounts.put(input, recipe.itemAmount);
    }

    private static void registerRecipe(Item input, CrystallizerRecipe recipe, FluidStackHBM stack) {
        registerRecipe(new ItemStack(input), recipe, stack);
    }

    private static void registerRecipe(TagKey<Item> tag, CrystallizerRecipe recipe, FluidStackHBM stack) {
        registerRecipe(new TagStack(tag, 1), recipe, stack);
    }
}
