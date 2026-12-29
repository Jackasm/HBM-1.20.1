package com.hbm.inventory.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockBobble.BobbleType;
import com.hbm.blocks.generic.BlockOreBasalt.EnumBasaltOreType;
import com.hbm.blocks.generic.BlockResourceStone.EnumStoneType;
import com.hbm.datagen.recipes.ingredient.VariantIngredient;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.inventory.recipes.common.TagStack;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockResourceStone;
import com.hbm.items.block.ItemBlockSellafield;
import com.hbm.items.deco.ItemBobble;
import com.hbm.util.ResLocation;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.hbm.items.ModItemTags.ANY_QUARTZ_BLOCK;
import static com.hbm.items.ModItemTags.ANY_STEEL_SCAFFOLD;
import static com.hbm.util.RefStrings.MODID;

public final class ShredderRecipes {
    private static final Map<AStack, ItemStack> RECIPES = new LinkedHashMap<>();
    private static final Map<Item, ItemStack> RAW_RESULTS = new LinkedHashMap<>();

    private ShredderRecipes() {}

    public static void register() {
        RECIPES.clear();
        RAW_RESULTS.clear();
        registerExplicitRecipes();
        OreClusterRecipes.forEachAlias((crystal, cluster) -> {
            ItemStack output = RECIPES.get(new ComparableStack(crystal));
            if (output != null) RECIPES.put(new ComparableStack(cluster), output.copy());
        });
        registerOreRecipes();
    }

    private static void registerExplicitRecipes() {
        add(ModItems.SCRAP.get(), ModItems.DUST.get());
        add(ModItems.DUST.get(), ModItems.DUST.get());
        add(ModItems.DUST_TINY.get(), ModItems.DUST_TINY.get());
        add(Blocks.GLOWSTONE, Items.GLOWSTONE_DUST, 4);
        add(Items.QUARTZ, ModItems.POWDER_QUARTZ.get());
        add(ModItems.FLUORITE.get(), ModItems.POWDER_FLUORITE.get());
        add(Blocks.PACKED_ICE, ModItems.POWDER_ICE.get());
        add(ModBlocks.BRICK_LIGHT.get(), Items.CLAY_BALL, 4);
        add(ModBlocks.CONCRETE.get(), Blocks.GRAVEL);
        add(ModBlocks.CONCRETE_SMOOTH.get(), Blocks.GRAVEL);
        add(ModBlocks.BRICK_CONCRETE.get(), Blocks.GRAVEL);
        add(ModBlocks.BRICK_CONCRETE_MOSSY.get(), Blocks.GRAVEL);
        add(ModBlocks.BRICK_CONCRETE_CRACKED.get(), Blocks.GRAVEL);
        add(ModBlocks.BRICK_CONCRETE_BROKEN.get(), Blocks.GRAVEL);
        add(ModBlocks.BRICK_OBSIDIAN.get(), ModBlocks.GRAVEL_OBSIDIAN.get());
        add(Blocks.OBSIDIAN, ModBlocks.GRAVEL_OBSIDIAN.get());
        add(Blocks.STONE, Blocks.GRAVEL);
        add(ModBlocks.ORE_OIL_EMPTY.get(), Blocks.GRAVEL);
        add(Blocks.COBBLESTONE, Blocks.GRAVEL);
        add(Blocks.ANDESITE, Blocks.GRAVEL);
        add(Blocks.DIORITE, Blocks.GRAVEL);
        add(Blocks.GRANITE, Blocks.GRAVEL);
        add(Blocks.DEEPSLATE, Blocks.GRAVEL);
        add(Blocks.COBBLED_DEEPSLATE, Blocks.GRAVEL);
        add(Blocks.TUFF, Blocks.GRAVEL);
        add(Blocks.GRAVEL, Blocks.SAND);
        add(Blocks.BRICK_STAIRS, Items.CLAY_BALL, 3);
        add(Items.FLOWER_POT, Items.CLAY_BALL, 3);
        add(Items.BRICK, Items.CLAY_BALL);
        add(Blocks.SANDSTONE, Blocks.SAND, 4);
        add(Blocks.SANDSTONE_STAIRS, Blocks.SAND, 6);
        add(Blocks.CLAY, Items.CLAY_BALL, 4);
        add(ModBlocks.STONE_GNEISS.get(), ModItems.POWDER_LITHIUM_TINY.get());
        add(ModItems.FRAGMENT_NEODYMIUM.get(), ModItems.POWDER_NEODYMIUM_TINY.get());
        add(ModItems.FRAGMENT_COBALT.get(), ModItems.POWDER_COBALT_TINY.get());
        add(ModItems.FRAGMENT_NIOBIUM.get(), ModItems.POWDER_NIOBIUM_TINY.get());
        add(ModItems.FRAGMENT_CERIUM.get(), ModItems.POWDER_CERIUM_TINY.get());
        add(ModItems.FRAGMENT_LANTHANIUM.get(), ModItems.POWDER_LANTHANIUM_TINY.get());
        add(ModItems.FRAGMENT_ACTINIUM.get(), ModItems.POWDER_ACTINIUM_TINY.get());
        add(ModItems.FRAGMENT_BORON.get(), ModItems.POWDER_BORON_TINY.get());
        add(ModItems.FRAGMENT_METEORITE.get(), ModItems.POWDER_METEORITE_TINY.get());
        add(ModBlocks.BLOCK_METEOR.get(), ModItems.POWDER_METEORITE.get(), 10);
        add(Items.ENCHANTED_BOOK, ModItems.POWDER_MAGIC.get());
        add(ModBlocks.METEOR_POLISHED.get(), ModItems.POWDER_METEORITE.get());
        add(ModBlocks.METEOR_BRICK.get(), ModItems.POWDER_METEORITE.get());
        add(ModBlocks.METEOR_BRICK_MOSSY.get(), ModItems.POWDER_METEORITE.get());
        add(ModBlocks.METEOR_BRICK_CRACKED.get(), ModItems.POWDER_METEORITE.get());
        add(ModBlocks.METEOR_BRICK_CHISELED.get(), ModItems.POWDER_METEORITE.get());
        add(ModBlocks.METEOR_PILLAR.get(), ModItems.POWDER_METEORITE.get());
        add(ModBlocks.BOXCAR.get(), ModItems.POWDER_STEEL.get(), 32);
        add(ModItems.INGOT_SCHRABIDATE.get(), ModItems.POWDER_SCHRABIDATE.get());
        add(ModBlocks.BLOCK_SCHRABIDATE.get(), ModItems.POWDER_SCHRABIDATE.get(), 9);
        add(ModItems.COAL_INFERNAL.get(), ModItems.POWDER_COAL.get(), 2);
        add(Items.FERMENTED_SPIDER_EYE, ModItems.POWDER_POISON.get(), 3);
        add(Items.POISONOUS_POTATO, ModItems.POWDER_POISON.get());
        add(Blocks.DIRT, ModItems.DUST.get());
        add(Items.APPLE, Items.SUGAR);
        add(Items.CARROT, Items.SUGAR);
        add(ModItems.CAN_EMPTY.get(), ModItems.POWDER_ALUMINIUM.get(), 2);
        add(Blocks.SAND, ModItems.DUST.get(), 2);
        add(ModBlocks.BLOCK_SLAG.get(), ModItems.POWDER_CEMENT.get(), 4);
        add(ModItems.INGOT_SCHRARANIUM.get(), ModItems.NUGGET_SCHRABIDIUM.get(), 2);
        add(ModItems.CRYSTAL_COAL.get(), ModItems.POWDER_COAL.get(), 3);
        add(ModItems.CRYSTAL_IRON.get(), ModItems.POWDER_IRON.get(), 3);
        add(ModItems.CRYSTAL_GOLD.get(), ModItems.POWDER_GOLD.get(), 3);
        add(ModItems.CRYSTAL_REDSTONE.get(), Items.REDSTONE, 8);
        add(ModItems.CRYSTAL_LAPIS.get(), ModItems.POWDER_LAPIS.get(), 8);
        add(ModItems.CRYSTAL_DIAMOND.get(), ModItems.POWDER_DIAMOND.get(), 3);
        add(ModItems.CRYSTAL_URANIUM.get(), ModItems.POWDER_URANIUM.get(), 3);
        add(ModItems.CRYSTAL_PLUTONIUM.get(), ModItems.POWDER_PLUTONIUM.get(), 3);
        add(ModItems.CRYSTAL_THORIUM.get(), ModItems.POWDER_THORIUM.get(), 3);
        add(ModItems.CRYSTAL_TITANIUM.get(), ModItems.POWDER_TITANIUM.get(), 3);
        add(ModItems.CRYSTAL_SULFUR.get(), ModItems.SULFUR.get(), 8);
        add(ModItems.CRYSTAL_NITER.get(), ModItems.NITER.get(), 8);
        add(ModItems.CRYSTAL_COPPER.get(), ModItems.POWDER_COPPER.get(), 3);
        add(ModItems.CRYSTAL_TUNGSTEN.get(), ModItems.POWDER_TUNGSTEN.get(), 3);
        add(ModItems.CRYSTAL_ALUMINIUM.get(), ModItems.POWDER_ALUMINIUM.get(), 3);
        add(ModItems.CRYSTAL_FLUORITE.get(), ModItems.FLUORITE.get(), 8);
        add(ModItems.CRYSTAL_BERYLLIUM.get(), ModItems.POWDER_BERYLLIUM.get(), 3);
        add(ModItems.CRYSTAL_LEAD.get(), ModItems.POWDER_LEAD.get(), 3);
        add(ModItems.CRYSTAL_SCHRARANIUM.get(), ModItems.NUGGET_SCHRABIDIUM.get(), 3);
        add(ModItems.CRYSTAL_SCHRABIDIUM.get(), ModItems.POWDER_SCHRABIDIUM.get(), 3);
        add(ModItems.CRYSTAL_RARE.get(), ModItems.POWDER_DESH_MIX.get(), 2);
        add(ModItems.CRYSTAL_PHOSPHORUS.get(), ModItems.POWDER_RED_PHOSPHORUS.get(), 8);
        add(ModItems.CRYSTAL_TRIXITE.get(), ModItems.POWDER_PLUTONIUM.get(), 6);
        add(ModItems.CRYSTAL_LITHIUM.get(), ModItems.POWDER_LITHIUM.get(), 3);
        add(ModItems.CRYSTAL_STARMETAL.get(), ModItems.POWDER_DURA_STEEL.get(), 6);
        add(ModItems.CRYSTAL_COBALT.get(), ModItems.POWDER_COBALT.get(), 3);
        add(ModBlocks.STEEL_POLES.get(), ModItems.POWDER_STEEL_TINY.get(), 2);
        add(ModBlocks.STEEL_ROOF.get(), ModItems.POWDER_STEEL_TINY.get(), 9);
        add(ModBlocks.STEEL_WALL.get(), ModItems.POWDER_STEEL_TINY.get(), 9);
        add(ModBlocks.STEEL_CORNER.get(), ModItems.POWDER_STEEL_TINY.get(), 18);
        add(ModBlocks.STEEL_BEAM.get(), ModItems.POWDER_STEEL_TINY.get(), 3);
        add(ModItems.COIL_COPPER.get(), ModItems.POWDER_RED_COPPER.get());
        add(ModItems.COIL_COPPER_TORUS.get(), ModItems.POWDER_RED_COPPER.get(), 2);
        add(ModItems.COIL_GOLD.get(), ModItems.POWDER_GOLD.get());
        add(ModItems.COIL_GOLD_TORUS.get(), ModItems.POWDER_GOLD.get(), 2);
        add(ModItems.COIL_TUNGSTEN.get(), ModItems.POWDER_TUNGSTEN.get());
        add(ModItems.COIL_MAGNETIZED_TUNGSTEN.get(), ModItems.POWDER_MAGNETIZED_TUNGSTEN.get());
        add(ModBlocks.CRATE_IRON.get(), ModItems.POWDER_IRON.get(), 8);
        add(ModBlocks.CRATE_STEEL.get(), ModItems.POWDER_STEEL.get(), 8);
        add(ModBlocks.CRATE_TUNGSTEN.get(), ModItems.POWDER_TUNGSTEN.get(), 36);
        add(Blocks.ANVIL, ModItems.POWDER_IRON.get(), 31);
        add(ModBlocks.STEEL_GRATE.get(), ModItems.POWDER_STEEL_TINY.get(), 3);
        add(ModBlocks.DECO_PIPE.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_RUSTED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_GREEN.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_GREEN_RUSTED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_RED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_MARKED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_RIM.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_RIM_RUSTED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_RIM_GREEN.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_RIM_GREEN_RUSTED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_RIM_RED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_RIM_MARKED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_QUAD.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_QUAD_RUSTED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_QUAD_GREEN.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_QUAD_GREEN_RUSTED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_QUAD_RED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_QUAD_MARKED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_FRAMED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_FRAMED_RUSTED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_FRAMED_GREEN.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_FRAMED_GREEN_RUSTED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_FRAMED_RED.get(), ModItems.POWDER_STEEL.get());
        add(ModBlocks.DECO_PIPE_FRAMED_MARKED.get(), ModItems.POWDER_STEEL.get());
        add(ModItems.DIRT_DEAD.get(), ModItems.SCRAP_OIL.get());
        add(ModItems.DIRT_OILY.get(), ModItems.SCRAP_OIL.get());
        add(ModItems.SAND_DIRTY.get(), ModItems.SCRAP_OIL.get());
        add(ModItems.SAND_DIRTY_RED.get(), ModItems.SCRAP_OIL.get());
        add(ModItems.DEBRIS_CONCRETE.get(), ModItems.SCRAP_NUCLEAR.get(), 2);
        add(ModItems.DEBRIS_SHRAPNEL.get(), ModItems.POWDER_STEEL_TINY.get(), 5);
        add(ModItems.DEBRIS_EXCHANGER.get(), ModItems.POWDER_STEEL.get(), 3);
        add(ModItems.DEBRIS_ELEMENT.get(), ModItems.SCRAP_NUCLEAR.get(), 4);
        add(ModItems.DEBRIS_METAL.get(), ModItems.POWDER_STEEL_TINY.get(), 3);
        add(ModItems.DEBRIS_GRAPHITE.get(), ModItems.POWDER_COAL.get());
        add(Blocks.STONE_BRICKS, Blocks.GRAVEL);
        add(Blocks.BRICKS, Items.CLAY_BALL, 4);
        add(Items.SUGAR_CANE, Items.SUGAR, 3);
        add(Blocks.TNT, Items.GUNPOWDER, 5);
        add(Blocks.QUARTZ_STAIRS, ModItems.POWDER_QUARTZ.get(), 3);
        add(Blocks.QUARTZ_SLAB, ModItems.POWDER_QUARTZ.get(), 2);
        add(ModBlocks.STEEL_CHAIN.get(), ModItems.POWDER_STEEL_TINY.get());
        add(ModItems.PIPE_STEEL.get(), ModItems.POWDER_STEEL.get(), 27);
        add(ModBlocks.SELLAFIELD_SLAKED.get(), Blocks.GRAVEL);
        add(ModItems.RARE_EARTH_CHUNK.get(), ModItems.POWDER_DESH_MIX.get());
        add(ModItems.POWDER_LAPIS.get(), ModItems.POWDER_COBALT_TINY.get());

        add(ItemBlockResourceStone.withType(EnumStoneType.LIMESTONE), ModItems.POWDER_LIMESTONE.get(), 4);
        add(ItemBlockResourceStone.withType(EnumStoneType.SULFUR), ModItems.SULFUR.get(), 2);
        add(ItemBlockResourceStone.withType(EnumStoneType.ASBESTOS), ModItems.POWDER_ASBESTOS.get(), 2);
        add(VariantIngredient.stack(ModItems.ORE_BASALT.get(), EnumBasaltOreType.SULFUR.ordinal()), ModItems.SULFUR.get(), 2);
        add(VariantIngredient.stack(ModItems.ORE_BASALT.get(), EnumBasaltOreType.FLUORITE.ordinal()), ModItems.FLUORITE.get(), 2);
        add(VariantIngredient.stack(ModItems.ORE_BASALT.get(), EnumBasaltOreType.ASBESTOS.ordinal()), ModItems.POWDER_ASBESTOS.get(), 2);
        add(VariantIngredient.stack(ModItems.ORE_BASALT.get(), EnumBasaltOreType.MOLYSITE.ordinal()), ModItems.POWDER_MOLYSITE.get(), 2);
        int[] sellafieldScrap = {1, 2, 3, 5, 7, 15};
        for (int level = 0; level < sellafieldScrap.length; level++) {
            add(ItemBlockSellafield.withLevel(ModBlocks.SELLAFIELD.get(), level), ModItems.SCRAP_NUCLEAR.get(),
                    sellafieldScrap[level]);
        }
        for (BobbleType type : BobbleType.values()) {
            RECIPES.put(new ComparableStack(ItemBobble.withType(type)),
                    ItemEnumMulti.createStackWithMeta(ModItems.SCRAP_PLASTIC, 1, type.scrap.ordinal()));
        }

        tag(ANY_QUARTZ_BLOCK, ModItems.POWDER_QUARTZ.get(), 4);
        tag(ANY_STEEL_SCAFFOLD, ModItems.POWDER_STEEL_TINY.get(), 4);
        tag(ItemTags.LOGS, ModItems.POWDER_SAWDUST.get(), 4);
        tag(ItemTags.PLANKS, ModItems.POWDER_SAWDUST.get(), 1);
        tag(ItemTags.SAPLINGS, Items.STICK, 1);
        tag(ItemTags.WOOL, Items.STRING, 4);
        tag(ItemTags.TERRACOTTA, Items.CLAY_BALL, 4);
        addOres(ModItems.BIOMASS.get(), 4, Items.SKELETON_SKULL, Items.WITHER_SKELETON_SKULL,
                Items.ZOMBIE_HEAD, Items.PLAYER_HEAD, Items.CREEPER_HEAD);
    }

    private static void registerOreRecipes() {
        raw(Items.RAW_IRON, ModItems.POWDER_IRON.get(), 2, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE);
        raw(Items.RAW_COPPER, ModItems.POWDER_COPPER.get(), 2, Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE);
        raw(Items.RAW_GOLD, ModItems.POWDER_GOLD.get(), 2, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE);
        raw(ModItems.RAW_ALUMINIUM.get(), ModItems.CHUNK_ORE_CRYOLITE.get(), 2);
        raw(ModItems.RAW_BERYLLIUM.get(), ModItems.POWDER_BERYLLIUM.get(), 2);
        raw(ModItems.RAW_COBALT.get(), ModItems.POWDER_COBALT.get(), 2);
        raw(ModItems.RAW_LEAD.get(), ModItems.POWDER_LEAD.get(), 2);
        raw(ModItems.RAW_PLUTONIUM.get(), ModItems.POWDER_PLUTONIUM.get(), 2);
        raw(ModItems.RAW_THORIUM.get(), ModItems.POWDER_THORIUM.get(), 2);
        raw(ModItems.RAW_TITANIUM.get(), ModItems.POWDER_TITANIUM.get(), 2);
        raw(ModItems.RAW_TUNGSTEN.get(), ModItems.POWDER_TUNGSTEN.get(), 2);
        raw(ModItems.RAW_URANIUM.get(), ModItems.POWDER_URANIUM.get(), 2);
        raw(ModItems.RAW_AUSTRALIUM.get(), ModItems.POWDER_AUSTRALIUM.get(), 2);
        raw(ModItems.RAW_SCHRABIDIUM.get(), ModItems.POWDER_SCHRABIDIUM.get(), 2);
        raw(ModItems.RAW_OSMIRIDIUM.get(), ModItems.POWDER_TEKTITE.get(), 1);
        // Для тикита в эталоне нет особого рецепта дробления.
        raw(ModItems.RAW_TIKITE.get(), ModItems.SCRAP.get(), 1);

        // Привязка по реальному дропу покрывает незерские, глубинные и другие варианты одной руды.
        ModBlocks.BLOCK_LOOT.forEach((block, loot) -> {
            if (loot.getDropItem() != null) {
                ItemStack output = RAW_RESULTS.get(loot.getDropItem().get());
                if (output != null) RECIPES.put(new ComparableStack(block.get()), output);
            }
        });

        addOres(ModBlocks.GRAVEL_DIAMOND.get(), 2, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
                ModBlocks.ORE_SELLAFIELD_DIAMOND.get());
        addOres(ModItems.POWDER_COAL.get(), 2, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE, ModBlocks.ORE_NETHER_COAL.get());
        addOres(ModItems.POWDER_EMERALD.get(), 2, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE);
        addOres(ModItems.POWDER_LAPIS.get(), 2, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE);
        addOres(Items.REDSTONE, 2, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE);
        add(Blocks.NETHER_QUARTZ_ORE, ModItems.POWDER_QUARTZ.get(), 2);
        add(ModBlocks.ORE_NETHER_FIRE.get(), ModItems.POWDER_RED_PHOSPHORUS.get(), 6);
        add(ModBlocks.ORE_RARE.get(), ModItems.POWDER_DESH_MIX.get());
        addOres(ModItems.SULFUR.get(), 2, ModBlocks.ORE_SULFUR.get(), ModBlocks.ORE_SULFUR_DEEPSLATE.get(),
                ModBlocks.ORE_NETHER_SULFUR.get());
        addOres(ModItems.FLUORITE.get(), 2, ModBlocks.ORE_FLUORITE.get(), ModBlocks.ORE_FLUORITE_DEEPSLATE.get());
        addOres(ModItems.NITER.get(), 2, ModBlocks.ORE_NITER.get(), ModBlocks.ORE_NITER_DEEPSLATE.get());
        add(ModBlocks.GRAVEL_DIAMOND.get(), ModItems.POWDER_DIAMOND.get(), 2);
        add(ModBlocks.ORE_SELLAFIELD_EMERALD.get(), ModItems.POWDER_EMERALD.get(), 2);
        add(ModBlocks.ORE_COLTAN.get(), ModItems.POWDER_COLTAN_ORE.get(), 2);
        add(ModBlocks.BLOCK_COLTAN.get(), ModItems.POWDER_COLTAN_ORE.get(), 9);
        add(ModItems.FRAGMENT_COLTAN.get(), ModItems.POWDER_COLTAN_ORE.get());
        add(ModBlocks.ORE_DEPTH_BORAX.get(), ModItems.POWDER_BORAX.get(), 2);
        add(ModBlocks.ORE_DEPTH_ZIRCONIUM.get(), ModItems.POWDER_ZIRCONIUM.get(), 2);
        add(ModBlocks.ORE_DEPTH_NETHER_NEODYMIUM.get(), ModItems.POWDER_NEODYMIUM.get(), 2);
        add(ModBlocks.ORE_GNEISS_LITHIUM.get(), ModItems.POWDER_LITHIUM.get(), 2);
        add(ModBlocks.ORE_GNEISS_ASBESTOS.get(), ModItems.POWDER_ASBESTOS.get(), 2);
        add(ModItems.LITHIUM.get(), ModItems.POWDER_LITHIUM.get());
        add(ModItems.LIGNITE.get(), ModItems.POWDER_LIGNITE.get());
        add(ModItems.INGOT_TH232.get(), ModItems.POWDER_THORIUM.get());
        add(ModBlocks.BLOCK_SULFUR.get(), ModItems.SULFUR.get(), 4);
        add(ModBlocks.BLOCK_FLUORITE.get(), ModItems.FLUORITE.get(), 4);
        add(ModBlocks.BLOCK_NITER.get(), ModItems.NITER.get(), 4);
    }

    private static void raw(Item input, ItemLike output, int count, ItemLike... ores) {
        RAW_RESULTS.put(input, new ItemStack(output, count));
        add(input, output, count);
        addOres(output, count, ores);
    }

    private static void addOres(ItemLike output, int count, ItemLike... ores) {
        for (ItemLike ore : ores) add(ore, output, count);
    }

    private static void add(ItemLike input, ItemLike output) {
        add(input, output, 1);
    }

    private static void add(ItemLike input, ItemLike output, int count) {
        if (input.asItem() != Items.AIR) RECIPES.put(new ComparableStack(input.asItem()), new ItemStack(output, count));
    }

    private static void add(ItemStack input, ItemLike output, int count) {
        RECIPES.put(new ComparableStack(input), new ItemStack(output, count));
    }

    private static void tag(TagKey<Item> input, ItemLike output, int count) {
        RECIPES.put(new TagStack(input), new ItemStack(output, count));
    }

    public record DisplayRecipe(ItemStack input, ItemStack output) {}

    /** Снимок действующих рецептов для JEI; универсальный выход утиля не засоряет каталог. */
    public static List<DisplayRecipe> getDisplayRecipes() {
        var result = new java.util.ArrayList<DisplayRecipe>();
        var seen = new java.util.HashSet<ComparableStack>();
        for (AStack ingredient : RECIPES.keySet()) {
            for (ItemStack input : ingredient.extractForNEI()) {
                if (input.isEmpty()) continue;
                ItemStack one = input.copy();
                one.setCount(1);
                if (seen.add(new ComparableStack(one)))
                    result.add(new DisplayRecipe(one, getShredderResult(one)));
            }
        }
        // Материальные правила также действуют для предметов из тегов других модов.
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack input = new ItemStack(item);
            if (input.isEmpty() || !seen.add(new ComparableStack(input))) continue;
            if (!materialResult(input).isEmpty())
                result.add(new DisplayRecipe(input, getShredderResult(input)));
        }
        return List.copyOf(result);
    }

    public static ItemStack getShredderResult(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            for (var entry : RECIPES.entrySet()) {
                AStack input = entry.getKey();
                boolean matches = input instanceof ComparableStack exact
                        ? stack.is(exact.item) && NbtUtils.compareNbt(exact.nbt, stack.getTag(), true)
                        : input.matchesRecipe(stack, true);
                if (matches) return entry.getValue().copy();
            }
            ItemStack materialResult = materialResult(stack);
            if (!materialResult.isEmpty()) return materialResult;
        }
        return new ItemStack(ModItems.SCRAP.get());
    }

    // Forge-теги заменяют рудный словарь и доступны после загрузки набора данных.
    private static ItemStack materialResult(ItemStack input) {
        List<ResourceLocation> tags = input.getTags().map(TagKey::location)
                .filter(id -> id.getNamespace().equals("forge")).sorted().toList();
        for (ResourceLocation tag : tags) {
            String[] parts = tag.getPath().split("/", 2);
            if (parts.length != 2 || parts[1].startsWith("any_")) continue;
            String material = parts[1];
            switch (parts[0]) {
                case "dusts" -> {
                    return new ItemStack(material.startsWith("tiny_") ? ModItems.DUST_TINY.get() : ModItems.DUST.get());
                }
                case "tiny_dusts" -> {
                    return new ItemStack(ModItems.DUST_TINY.get());
                }
                case "ingots", "plates", "gems", "crystals", "ores", "raw_materials", "storage_blocks" -> {
                    Item dust = dust(material);
                    if (dust != Items.AIR) {
                        int count = switch (parts[0]) {
                            case "ores", "raw_materials" -> 2;
                            case "storage_blocks" -> hasMetalOrGem(material) ? 9 : 4;
                            default -> 1;
                        };
                        return new ItemStack(dust, count);
                    }
                }
            }
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(input.getItem());
        if (!id.getNamespace().equals(MODID)) return ItemStack.EMPTY;
        String path = id.getPath();
        if (path.startsWith("powder_")) {
            return new ItemStack(path.startsWith("powder_tiny_") ? ModItems.DUST_TINY.get() : ModItems.DUST.get());
        }
        int separator = path.indexOf('_');
        if (separator <= 0) return ItemStack.EMPTY;
        String material = path.substring(separator + 1);
        int count = switch (path.substring(0, separator)) {
            case "ingot", "plate", "gem", "crystal" -> 1;
            case "ore" -> 2;
            case "block" -> hasMetalOrGem(material) ? 9 : 4;
            default -> 0;
        };
        if (count == 0) return ItemStack.EMPTY;
        Item dust = dust(material.replaceFirst("_deepslate$", ""));
        return dust == Items.AIR ? ItemStack.EMPTY : new ItemStack(dust, count);
    }

    private static Item dust(String material) {
        Item hbmDust = BuiltInRegistries.ITEM.get(ResLocation.ResLocation(MODID, "powder_" + material));
        if (hbmDust != Items.AIR) return hbmDust;
        return BuiltInRegistries.ITEM.getTag(ItemTags.create(ResLocation.ResLocation("forge", "dusts/" + material)))
                .flatMap(holders -> holders.stream().map(Holder::value).findFirst()).orElse(Items.AIR);
    }

    private static boolean hasMetalOrGem(String material) {
        return BuiltInRegistries.ITEM.get(ResLocation.ResLocation(MODID, "ingot_" + material)) != Items.AIR
                || BuiltInRegistries.ITEM.getTag(ItemTags.create(ResLocation.ResLocation("forge", "ingots/" + material)))
                        .filter(holders -> holders.size() > 0).isPresent()
                || BuiltInRegistries.ITEM.getTag(ItemTags.create(ResLocation.ResLocation("forge", "gems/" + material)))
                        .filter(holders -> holders.size() > 0).isPresent();
    }
}
