package com.hbm.items;

import com.hbm.items.weapon.ItemGrenadeUniversal;
import com.hbm.api.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.network.BlockConveyor;
import com.hbm.blocks.generic.*;
import com.hbm.config.VersatileConfig;
import com.hbm.datagen.models.ItemModelFormat;
import com.hbm.datagen.models.ItemModelType;
import com.hbm.entity.ModEntities;
import com.hbm.interfaces.ICustomWarhead;
import com.hbm.items.armor.*;
import com.hbm.items.block.*;
import com.hbm.items.bomb.ItemN2;
import com.hbm.items.deco.*;
import com.hbm.items.fluid.*;
import com.hbm.items.fluid.ItemDisperser;
import com.hbm.items.food.*;
import com.hbm.items.machine.*;
import com.hbm.items.special.*;
import com.hbm.items.storage.*;
import com.hbm.items.tool.*;
import com.hbm.items.weapon.*;
import com.hbm.sound.ModSounds;
import com.hbm.util.HBMEnums;
import com.hbm.util.RTGUtil;
import com.hbm.util.RefStrings;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import com.hbm.items.machine.ItemRBMKFuel;
import com.hbm.items.machine.ItemRBMKFuel.BurnCurve;
import com.hbm.items.machine.ItemRBMKFuel.DepletionCurve;
import com.hbm.items.machine.ItemRBMKFuel.NeutronSpeed;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static com.hbm.util.HBMEnums.CreativeTabRegistry.*;
import static com.hbm.util.ResLocation.ResLocation;

@SuppressWarnings("all")
public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, RefStrings.MODID);

    public static final Map<RegistryObject<Item>, ItemModelType> ITEM_MODELS = new LinkedHashMap<>();
    public static final Map<RegistryObject<Item>, Object[]> ITEM_MODEL_DATA = new LinkedHashMap<>();

    public static RegistryObject<Item> register(String name, Supplier<Item> supplier) {
        return ITEMS.register(name, supplier);
    }

    public static RegistryObject<Item> register(HBMEnums.CreativeTabRegistry tab, String name, Supplier<Item> supplier) {
        return ItemRegistryHelper.register(tab, name, supplier);
    }

    public static RegistryObject<Item> register(HBMEnums.CreativeTabRegistry tab, String name, Supplier<Item> supplier, ItemModelType modelType, Object... modelData) {
        RegistryObject<Item> item = ItemRegistryHelper.register(tab, name, supplier);
        ITEM_MODELS.put(item, modelType);
        if (modelData.length > 0) {
            ITEM_MODEL_DATA.put(item, modelData);
        }
        return item;
    }

    public static RegistryObject<Item> register(String name, Supplier<Item> supplier, ItemModelType modelType, Object... modelData) {
        RegistryObject<Item> item = ITEMS.register(name, supplier);
        ITEM_MODELS.put(item, modelType);
        if (modelData.length > 0) {
            ITEM_MODEL_DATA.put(item, modelData);
        }
        return item;
    }

    // Direct BlockItems for commands, testing and block pick; the existing
    // conveyor_* construction tools remain separate items.
    // Deliberately omitted from creative tabs, matching original HBM.
    public static final RegistryObject<Item> CONVEYOR_BLOCK = register("conveyor",
            () -> new BlockItem(ModBlocks.CONVEYOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONVEYOR_EXPRESS_BLOCK = register("conveyor_express_block",
            () -> new BlockItem(ModBlocks.CONVEYOR_EXPRESS.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONVEYOR_DOUBLE_BLOCK = register("conveyor_double_block",
            () -> new BlockItem(ModBlocks.CONVEYOR_DOUBLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONVEYOR_TRIPLE_BLOCK = register("conveyor_triple_block",
            () -> new BlockItem(ModBlocks.CONVEYOR_TRIPLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONVEYOR_LIFT_BLOCK = register("conveyor_lift",
            () -> new BlockItem(ModBlocks.CONVEYOR_LIFT.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONVEYOR_CHUTE_BLOCK = register("conveyor_chute",
            () -> new BlockItem(ModBlocks.CONVEYOR_CHUTE.get(), new Item.Properties()));

    // Crane blocks are placeable items, distinct from conveyor construction wands.
    public static final RegistryObject<Item> CRANE_PARTITIONER = register(MACHINE_TAB, "crane_partitioner",
            () -> new ItemCranePartitioner(ModBlocks.CRANE_PARTITIONER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CRANE_SPLITTER = register(MACHINE_TAB, "crane_splitter",
            () -> new ItemCraneSplitter(ModBlocks.CRANE_SPLITTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CRANE_UNBOXER = register(MACHINE_TAB, "crane_unboxer",
            () -> new ItemCraneUnboxer(ModBlocks.CRANE_UNBOXER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CRANE_BOXER = register(MACHINE_TAB, "crane_boxer",
            () -> new ItemCraneBoxer(ModBlocks.CRANE_BOXER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CRANE_ROUTER = register(MACHINE_TAB, "crane_router",
            () -> new ItemCraneRouter(ModBlocks.CRANE_ROUTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CRANE_GRABBER = register(MACHINE_TAB, "crane_grabber",
            () -> new ItemCraneGrabber(ModBlocks.CRANE_GRABBER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CRANE_INSERTER = register(MACHINE_TAB, "crane_inserter",
            () -> new ItemCraneInserter(ModBlocks.CRANE_INSERTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CRANE_EXTRACTOR = register(MACHINE_TAB, "crane_extractor",
            () -> new ItemCraneExtractor(ModBlocks.CRANE_EXTRACTOR.get(), new Item.Properties()));

    // ================================================== РУДЫ И БЛОКИ (модель уже есть)================================================

    public static final RegistryObject<Item> ORE_TITANIUM = register(BLOCK_TAB, "ore_titanium",
            () -> new BlockItem(ModBlocks.ORE_TITANIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_TITANIUM_DEEPSLATE = register(BLOCK_TAB, "ore_titanium_deepslate",
            () -> new BlockItem(ModBlocks.ORE_TITANIUM_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_SULFUR = register(BLOCK_TAB, "ore_sulfur",
            () -> new BlockItem(ModBlocks.ORE_SULFUR.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_SULFUR_DEEPSLATE = register(BLOCK_TAB, "ore_sulfur_deepslate",
            () -> new BlockItem(ModBlocks.ORE_SULFUR_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_ALUMINIUM = register(BLOCK_TAB, "ore_aluminium",
            () -> new BlockItem(ModBlocks.ORE_ALUMINIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_ALUMINIUM_DEEPSLATE = register(BLOCK_TAB, "ore_aluminium_deepslate",
            () -> new BlockItem(ModBlocks.ORE_ALUMINIUM_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_FLUORITE = register(BLOCK_TAB, "ore_fluorite",
            () -> new BlockItem(ModBlocks.ORE_FLUORITE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_FLUORITE_DEEPSLATE = register(BLOCK_TAB, "ore_fluorite_deepslate",
            () -> new BlockItem(ModBlocks.ORE_FLUORITE_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_NITER = register(BLOCK_TAB, "ore_niter",
            () -> new BlockItem(ModBlocks.ORE_NITER.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_NITER_DEEPSLATE = register(BLOCK_TAB, "ore_niter_deepslate",
            () -> new BlockItem(ModBlocks.ORE_NITER_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_TUNGSTEN = register(BLOCK_TAB, "ore_tungsten",
            () -> new BlockItem(ModBlocks.ORE_TUNGSTEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_TUNGSTEN_DEEPSLATE = register(BLOCK_TAB, "ore_tungsten_deepslate",
            () -> new BlockItem(ModBlocks.ORE_TUNGSTEN_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_LEAD = register(BLOCK_TAB, "ore_lead",
            () -> new BlockItem(ModBlocks.ORE_LEAD.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_LEAD_DEEPSLATE = register(BLOCK_TAB, "ore_lead_deepslate",
            () -> new BlockItem(ModBlocks.ORE_LEAD_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_BERYLLIUM = register(BLOCK_TAB, "ore_beryllium",
            () -> new BlockItem(ModBlocks.ORE_BERYLLIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_BERYLLIUM_DEEPSLATE = register(BLOCK_TAB, "ore_beryllium_deepslate",
            () -> new BlockItem(ModBlocks.ORE_BERYLLIUM_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_LIGNITE = register(BLOCK_TAB, "ore_lignite",
            () -> new BlockItem(ModBlocks.ORE_LIGNITE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_LIGNITE_DEEPSLATE = register(BLOCK_TAB, "ore_lignite_deepslate",
            () -> new BlockItem(ModBlocks.ORE_LIGNITE_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_ASBESTOS = register(BLOCK_TAB, "ore_asbestos",
            () -> new BlockItem(ModBlocks.ORE_ASBESTOS.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_ASBESTOS_DEEPSLATE = register(BLOCK_TAB, "ore_asbestos_deepslate",
            () -> new BlockItem(ModBlocks.ORE_ASBESTOS_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_GNEISS_ASBESTOS = register(BLOCK_TAB, "ore_gneiss_asbestos",
            () -> new BlockItem(ModBlocks.ORE_GNEISS_ASBESTOS.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_GNEISS_IRON = register(BLOCK_TAB, "ore_gneiss_iron",
            () -> new BlockItem(ModBlocks.ORE_GNEISS_IRON.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_GNEISS_GOLD = register(BLOCK_TAB, "ore_gneiss_gold",
            () -> new BlockItem(ModBlocks.ORE_GNEISS_GOLD.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_GNEISS_COPPER = register(BLOCK_TAB, "ore_gneiss_copper",
            () -> new BlockItem(ModBlocks.ORE_GNEISS_COPPER.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_GNEISS_LITHIUM = register(BLOCK_TAB, "ore_gneiss_lithium",
            () -> new BlockItem(ModBlocks.ORE_GNEISS_LITHIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_RARE = register(BLOCK_TAB, "ore_rare",
            () -> new BlockItem(ModBlocks.ORE_RARE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_RARE_DEEPSLATE = register(BLOCK_TAB, "ore_rare_deepslate",
            () -> new BlockItem(ModBlocks.ORE_RARE_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_CINNABAR = register(BLOCK_TAB, "ore_cinnabar",
            () -> new BlockItem(ModBlocks.ORE_CINNABAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_CINNABAR_DEEPSLATE = register(BLOCK_TAB, "ore_cinnabar_deepslate",
            () -> new BlockItem(ModBlocks.ORE_CINNABAR_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_COBALT = register(BLOCK_TAB, "ore_cobalt",
            () -> new BlockItem(ModBlocks.ORE_COBALT.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_COBALT_DEEPSLATE = register(BLOCK_TAB, "ore_cobalt_deepslate",
            () -> new BlockItem(ModBlocks.ORE_COBALT_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_URANIUM = register(BLOCK_TAB, "ore_uranium",
            () -> new BlockItem(ModBlocks.ORE_URANIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_URANIUM_DEEPSLATE = register(BLOCK_TAB, "ore_uranium_deepslate",
            () -> new BlockItem(ModBlocks.ORE_URANIUM_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_PLUTONIUM = register(BLOCK_TAB, "ore_plutonium",
            () -> new BlockItem(ModBlocks.ORE_NETHER_PLUTONIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_NETHER_SMOLDERING = register(BLOCK_TAB, "ore_nether_smoldering",
            () -> new BlockItem(ModBlocks.ORE_NETHER_SMOLDERING.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_NETHER_TUNGSTEN = register(BLOCK_TAB, "ore_nether_tungsten",
            () -> new BlockItem(ModBlocks.ORE_NETHER_TUNGSTEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_THORIUM = register(BLOCK_TAB, "ore_thorium",
            () -> new BlockItem(ModBlocks.ORE_THORIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_THORIUM_DEEPSLATE = register(BLOCK_TAB, "ore_thorium_deepslate",
            () -> new BlockItem(ModBlocks.ORE_THORIUM_DEEPSLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> STONE_GNEISS = register(BLOCK_TAB, "stone_gneiss",
            () -> new BlockItem(ModBlocks.STONE_GNEISS.get(), new Item.Properties()));
    public static final RegistryObject<Item> STONE_RESOURCE = register("stone_resource",
            () -> new ItemBlockResourceStone(ModBlocks.STONE_RESOURCE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_TIKITE = register(BLOCK_TAB, "ore_tikite",
            () -> new BlockItem(ModBlocks.ORE_TIKITE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_AUSTRALIUM = register(BLOCK_TAB, "ore_australium",
            () -> new BlockItem(ModBlocks.ORE_AUSTRALIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_OIL = register(BLOCK_TAB, "ore_oil",
            () -> new BlockItem(ModBlocks.ORE_OIL.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORE_GNEISS_GAS = register(BLOCK_TAB, "ore_gneiss_gas",
            () -> new BlockItem(ModBlocks.ORE_GNEISS_GAS.get(), new Item.Properties()));
    public static final RegistryObject<Item> CLUSTER_IRON = register(BLOCK_TAB, "cluster_iron",
            () -> new BlockItem(ModBlocks.CLUSTER_IRON.get(), new Item.Properties()));
    public static final RegistryObject<Item> CLUSTER_TITANIUM = register(BLOCK_TAB, "cluster_titanium",
            () -> new BlockItem(ModBlocks.CLUSTER_TITANIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> CLUSTER_ALUMINIUM = register(BLOCK_TAB, "cluster_aluminium",
            () -> new BlockItem(ModBlocks.CLUSTER_ALUMINIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> CLUSTER_COPPER = register(BLOCK_TAB, "cluster_copper",
            () -> new BlockItem(ModBlocks.CLUSTER_COPPER.get(), new Item.Properties()));

    public static final RegistryObject<Item> STONE_BIOME_DESERT_ITEM = register(BLOCK_TAB, "stone_biome_desert",
            () -> new BlockItem(ModBlocks.STONE_BIOME_DESERT.get(), new Item.Properties()));

    public static final RegistryObject<Item> STONE_BIOME_WOODLAND_ITEM = register(BLOCK_TAB, "stone_biome_woodland",
            () -> new BlockItem(ModBlocks.STONE_BIOME_WOODLAND.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_DEPTH_CINNEBAR = register(BLOCK_TAB, "ore_depth_cinnebar",
            () -> new BlockItem(ModBlocks.ORE_DEPTH_CINNEBAR.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_DEPTH_ZIRCONIUM = register(BLOCK_TAB, "ore_depth_zirconium",
            () -> new BlockItem(ModBlocks.ORE_DEPTH_ZIRCONIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_DEPTH_BORAX = register(BLOCK_TAB, "ore_depth_borax",
            () -> new BlockItem(ModBlocks.ORE_DEPTH_BORAX.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_DEPTH_NETHER_NEODYMIUM = register(BLOCK_TAB, "ore_depth_nether_neodymium",
            () -> new BlockItem(ModBlocks.ORE_DEPTH_NETHER_NEODYMIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> CLUSTER_DEPTH_IRON = register(BLOCK_TAB, "cluster_depth_iron",
            () -> new BlockItem(ModBlocks.CLUSTER_DEPTH_IRON.get(), new Item.Properties()));

    public static final RegistryObject<Item> CLUSTER_DEPTH_TITANIUM = register(BLOCK_TAB, "cluster_depth_titanium",
            () -> new BlockItem(ModBlocks.CLUSTER_DEPTH_TITANIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> CLUSTER_DEPTH_TUNGSTEN = register(BLOCK_TAB, "cluster_depth_tungsten",
            () -> new BlockItem(ModBlocks.CLUSTER_DEPTH_TUNGSTEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> WASTE_EARTH = register(BLOCK_TAB, "waste_earth",
            () -> new BlockItem(ModBlocks.WASTE_EARTH.get(), new Item.Properties()));
    public static final RegistryObject<Item> WASTE_MYCELIUM = register(BLOCK_TAB, "waste_mycelium",
            () -> new BlockItem(ModBlocks.WASTE_MYCELIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> FROZEN_GRASS = register(BLOCK_TAB, "frozen_grass",
            () -> new BlockItem(ModBlocks.FROZEN_GRASS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BURNING_EARTH = register(BLOCK_TAB, "burning_earth",
            () -> new BlockItem(ModBlocks.BURNING_EARTH.get(), new Item.Properties()));

    // Декоративные блоки
    public static final RegistryObject<Item> DECO_TITANIUM = register(BLOCK_TAB, "deco/deco_titanium",
            () -> new BlockItem(ModBlocks.DECO_TITANIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_RED_COPPER = register(BLOCK_TAB, "deco/deco_red_copper",
            () -> new BlockItem(ModBlocks.DECO_RED_COPPER.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_TUNGSTEN = register(BLOCK_TAB, "deco/deco_tungsten",
            () -> new BlockItem(ModBlocks.DECO_TUNGSTEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_ALUMINIUM = register(BLOCK_TAB, "deco/deco_aluminium",
            () -> new BlockItem(ModBlocks.DECO_ALUMINIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_STEEL = register(BLOCK_TAB, "deco/deco_steel",
            () -> new BlockItem(ModBlocks.DECO_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_LEAD = register(BLOCK_TAB, "deco/deco_lead",
            () -> new BlockItem(ModBlocks.DECO_LEAD.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_BERYLLIUM = register(BLOCK_TAB, "deco/deco_beryllium",
            () -> new BlockItem(ModBlocks.DECO_BERYLLIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_STAINLESS = register(BLOCK_TAB, "deco/deco_stainless",
            () -> new BlockItem(ModBlocks.DECO_STAINLESS.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_RUSTY_STEEL = register(BLOCK_TAB, "deco/deco_rusty_steel",
            () -> new BlockItem(ModBlocks.DECO_RUSTY_STEEL.get(), new Item.Properties()));

    // Блоки металлов
    public static final RegistryObject<Item> BLOCK_STEEL = register(BLOCK_TAB, "block_steel",
            () -> new BlockItem(ModBlocks.BLOCK_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_DESH = register(BLOCK_TAB, "block_desh",
            () -> new BlockItem(ModBlocks.BLOCK_DESH.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_ALUMINIUM = register(BLOCK_TAB, "block_aluminium",
            () -> new BlockItem(ModBlocks.BLOCK_ALUMINIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_TITANIUM = register(BLOCK_TAB, "block_titanium",
            () -> new BlockItem(ModBlocks.BLOCK_TITANIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_TUNGSTEN = register(BLOCK_TAB, "block_tungsten",
            () -> new BlockItem(ModBlocks.BLOCK_TUNGSTEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_LITHIUM = register(BLOCK_TAB, "block_lithium",
            () -> new BlockItem(ModBlocks.BLOCK_LITHIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_MAGNETIZED_TUNGSTEN = register(BLOCK_TAB, "block_magnetized_tungsten",
            () -> new BlockItem(ModBlocks.BLOCK_MAGNETIZED_TUNGSTEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_LEAD = register(BLOCK_TAB, "block_lead",
            () -> new BlockItem(ModBlocks.BLOCK_LEAD.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_BERYLLIUM = register(BLOCK_TAB, "block_beryllium",
            () -> new BlockItem(ModBlocks.BLOCK_BERYLLIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_BORON = register(BLOCK_TAB, "block_boron",
            () -> new BlockItem(ModBlocks.BLOCK_BORON.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_COBALT = register(BLOCK_TAB, "block_cobalt",
            () -> new BlockItem(ModBlocks.BLOCK_COBALT.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_URANIUM = register(BLOCK_TAB, "block_uranium",
            () -> new BlockItem(ModBlocks.BLOCK_URANIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_U233 = register(BLOCK_TAB, "block_u233",
            () -> new BlockItem(ModBlocks.BLOCK_U233.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_U235 = register(BLOCK_TAB, "block_u235",
            () -> new BlockItem(ModBlocks.BLOCK_U235.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_U238 = register(BLOCK_TAB, "block_u238",
            () -> new BlockItem(ModBlocks.BLOCK_U238.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_PLUTONIUM = register(BLOCK_TAB, "block_plutonium",
            () -> new BlockItem(ModBlocks.BLOCK_PLUTONIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_THORIUM = register(BLOCK_TAB, "block_thorium",
            () -> new BlockItem(ModBlocks.BLOCK_THORIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_POLONIUM = register(BLOCK_TAB, "block_polonium",
            () -> new BlockItem(ModBlocks.BLOCK_POLONIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_TRINITITE = register(BLOCK_TAB, "block_trinitite",
            () -> new BlockItem(ModBlocks.BLOCK_TRINITITE.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_STARMETAL = register(BLOCK_TAB, "block_starmetal",
            () -> new BlockItem(ModBlocks.BLOCK_STARMETAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLOCK_METEOR = register(BLOCK_TAB, "block_meteor",
            () -> new BlockItem(ModBlocks.BLOCK_METEOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> METEOR_POLISHED = register(BLOCK_TAB, "meteor_polished",
            () -> new BlockItem(ModBlocks.METEOR_POLISHED.get(), new Item.Properties()));
    public static final RegistryObject<Item> METEOR_BRICK = register(BLOCK_TAB, "meteor_brick",
            () -> new BlockItem(ModBlocks.METEOR_BRICK.get(), new Item.Properties()));
    public static final RegistryObject<Item> METEOR_BRICK_MOSSY = register(BLOCK_TAB, "meteor_brick_mossy",
            () -> new BlockItem(ModBlocks.METEOR_BRICK_MOSSY.get(), new Item.Properties()));
    public static final RegistryObject<Item> METEOR_BRICK_CRACKED = register(BLOCK_TAB, "meteor_brick_cracked",
            () -> new BlockItem(ModBlocks.METEOR_BRICK_CRACKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> METEOR_BRICK_CHISELED = register(BLOCK_TAB, "meteor_brick_chiseled",
            () -> new BlockItem(ModBlocks.METEOR_BRICK_CHISELED.get(), new Item.Properties()));

    public static final RegistryObject<Item> REINFORCED_STONE = register(BLOCK_TAB, "reinforced_stone",
            () -> new BlockItem(ModBlocks.REINFORCED_STONE.get(), new Item.Properties()));

    // =============================================== Предметы =================================================
    // Порошки
    public static final RegistryObject<Item> POWDER_ALUMINIUM = register(PARTS_TAB, "powder_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_ASBESTOS = register(PARTS_TAB, "powder_asbestos",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_BERYLLIUM = register(PARTS_TAB, "powder_beryllium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_COAL = register(PARTS_TAB, "powder_coal",
            () -> new FuelItem(new Item.Properties(), 1600), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_COBALT = register(PARTS_TAB, "powder_cobalt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_LEAD = register(PARTS_TAB, "powder_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_LIGNITE = register(PARTS_TAB, "powder_lignite",
            () -> new FuelItem(new Item.Properties(), 1200), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_THORIUM = register(PARTS_TAB, "powder_thorium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_TITANIUM = register(PARTS_TAB, "powder_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_LITHIUM = register(PARTS_TAB, "powder_lithium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_TUNGSTEN = register(PARTS_TAB, "powder_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_MAGNETIZED_TUNGSTEN = register(PARTS_TAB, "powder_magnetized_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_URANIUM = register(PARTS_TAB, "powder_uranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_PLUTONIUM = register(PARTS_TAB, "powder_plutonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_EUPHEMIUM = register(PARTS_TAB, "powder_euphemium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_IRON = register(PARTS_TAB, "powder_iron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_GOLD = register(PARTS_TAB, "powder_gold",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_COPPER = register(PARTS_TAB, "powder_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_RED_COPPER = register(PARTS_TAB, "powder_red_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_ADVANCED_ALLOY = register(PARTS_TAB, "powder_advanced_alloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_STEEL = register(PARTS_TAB, "powder_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SULFUR = register(PARTS_TAB, "powder_sulfur",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NITER = register(PARTS_TAB, "powder_niter",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_CINNABAR = register(PARTS_TAB, "powder_cinnabar",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_FLUORITE = register(PARTS_TAB, "powder_fluorite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_DESH = register(PARTS_TAB, "powder_desh",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_DESH_MIX = register(PARTS_TAB, "powder_desh_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_QUARTZ = register(PARTS_TAB, "powder_quartz",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_LAPIS = register(PARTS_TAB, "powder_lapis",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_DIAMOND = register(PARTS_TAB, "powder_diamond",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_EMERALD = register(PARTS_TAB, "powder_emerald",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_SAWDUST = register(PARTS_TAB, "powder_sawdust",
            () -> new FuelItem(new Item.Properties(), 100), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_METEORITE = register(PARTS_TAB, "powder_meteorite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_FLUX = register(PARTS_TAB, "powder_flux",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_RED_PHOSPHORUS = register(PARTS_TAB, "powder_red_phosphorus",
            () -> new FuelItem(new Item.Properties(), 6400), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NITRA = register(PARTS_TAB, "nitra",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_MOLYSITE = register(PARTS_TAB, "powder_molysite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_CHLOROCALCITE = register(PARTS_TAB, "powder_chlorocalcite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_CALCIUM = register(PARTS_TAB, "powder_calcium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_SODIUM = register(PARTS_TAB, "powder_sodium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_LIMESTONE = register(PARTS_TAB, "powder_limestone",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_CEMENT = register(PARTS_TAB, "powder_cement",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_SCHRABIDIUM = register(PARTS_TAB, "powder_schrabidium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_SCHRABIDATE = register(PARTS_TAB, "powder_schrabidate",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_NEPTUNIUM = register(PARTS_TAB, "powder_neptunium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    // Original Chemical Plant materials; recipes are registered separately.
    public static final RegistryObject<Item> POWDER_COLTAN = register(PARTS_TAB, "powder_coltan",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> GEM_TANTALIUM = register(PARTS_TAB, "gem_tantalium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PLATE_ALCLAD = register(PARTS_TAB, "plate_alclad",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_NIOBIUM = register(PARTS_TAB, "powder_niobium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> POWDER_IMPURE_OSMIRIDIUM = register(PARTS_TAB, "powder_impure_osmiridium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_TEKTITE = register(PARTS_TAB, "powder_tektite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_AUSTRALIUM = register(PARTS_TAB, "powder_australium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_POLONIUM = register(PARTS_TAB, "powder_polonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_NITAN_MIX = register(PARTS_TAB, "powder_nitan_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_POWER = register(PARTS_TAB, "powder_power",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_ASTATINE = register(PARTS_TAB, "powder_astatine",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_DURA_STEEL = register(PARTS_TAB, "powder_dura_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_DESH_READY = register(PARTS_TAB, "powder_desh_ready",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_COMBINE_STEEL = register(PARTS_TAB, "powder_combine_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_POLYMER = register(PARTS_TAB, "powder_polymer",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_BAKELITE = register(PARTS_TAB, "powder_bakelite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_ZIRCONIUM = register(PARTS_TAB, "powder_zirconium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_TCALLOY = register(PARTS_TAB, "powder_tcalloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_AU198 = register(PARTS_TAB, "powder_au198",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_RA226 = register(PARTS_TAB, "powder_ra226",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_TANTALIUM = register(PARTS_TAB, "powder_tantalium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_BISMUTH = register(PARTS_TAB, "powder_bismuth",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_CADMIUM = register(PARTS_TAB, "powder_cadmium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_YELLOWCAKE = register(PARTS_TAB, "powder_yellowcake",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_BORAX = register(PARTS_TAB, "powder_borax",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_IODINE = register(PARTS_TAB, "powder_iodine",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_BROMINE = register(PARTS_TAB, "powder_bromine",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_CAESIUM = register(PARTS_TAB, "powder_caesium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_TENNESSINE = register(PARTS_TAB, "powder_tennessine",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_BORON = register(PARTS_TAB, "powder_boron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_CERIUM = register(PARTS_TAB, "powder_cerium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_NEODYMIUM = register(PARTS_TAB, "powder_neodymium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_LANTHANIUM = register(PARTS_TAB, "powder_lanthanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_THERMITE = register(PARTS_TAB, "powder_thermite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_STRONTIUM = register(PARTS_TAB, "powder_strontium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_SPARK_MIX = register(PARTS_TAB, "powder_spark_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_SEMTEX_MIX = register(PARTS_TAB, "powder_semtex_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_MAGIC = register(PARTS_TAB, "powder_magic",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_COLTAN_ORE = register(PARTS_TAB, "powder_coltan_ore",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_POISON = register(PARTS_TAB, "powder_poison",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_CHLOROPHYTE = register(PARTS_TAB, "powder_chlorophyte",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_DINEUTRONIUM = register(PARTS_TAB, "powder_dineutronium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_FERTILIZER = register(PARTS_TAB, "powder_fertilizer",
            () -> new ItemFertilizer(new Item.Properties().stacksTo(64)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_URANIUM_TINY = register(PARTS_TAB, "powder_tiny_uranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_PLUTONIUM_TINY = register(PARTS_TAB, "powder_tiny_plutonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_THORIUM_TINY = register(PARTS_TAB, "powder_tiny_thorium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_IRON_TINY = register(PARTS_TAB, "powder_tiny_iron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_GOLD_TINY = register(PARTS_TAB, "powder_tiny_gold",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_COPPER_TINY = register(PARTS_TAB, "powder_tiny_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_RED_COPPER_TINY = register(PARTS_TAB, "powder_tiny_red_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_STEEL_TINY = register(PARTS_TAB, "powder_tiny_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_ALUMINIUM_TINY = register(PARTS_TAB, "powder_tiny_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_ASBESTOS_TINY = register(PARTS_TAB, "powder_tiny_asbestos",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_BERYLLIUM_TINY = register(PARTS_TAB, "powder_tiny_beryllium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_COAL_TINY = register(PARTS_TAB, "powder_tiny_coal",
            () -> new FuelItem(new Item.Properties(), 178), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_COBALT_TINY = register(PARTS_TAB, "powder_tiny_cobalt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_LEAD_TINY = register(PARTS_TAB, "powder_tiny_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_LIGNITE_TINY = register(PARTS_TAB, "powder_tiny_lignite",
            () -> new FuelItem(new Item.Properties(), 178), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_TITANIUM_TINY = register(PARTS_TAB, "powder_tiny_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_LITHIUM_TINY = register(PARTS_TAB, "powder_tiny_lithium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_TUNGSTEN_TINY = register(PARTS_TAB, "powder_tiny_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_MAGNETIZED_TUNGSTEN_TINY = register(PARTS_TAB, "powder_tiny_magnetized_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_FLUORITE_TINY = register(PARTS_TAB, "powder_tiny_fluorite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_SULFUR_TINY = register(PARTS_TAB, "powder_tiny_sulfur",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_NITER_TINY = register(PARTS_TAB, "powder_tiny_niter",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> NITRA_SMALL = register(PARTS_TAB, "nitra_small",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_CINNABAR_TINY = register(PARTS_TAB, "powder_tiny_cinnabar",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_NEODYMIUM_TINY = register(PARTS_TAB, "powder_tiny_neodymium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_CERIUM_TINY = register(PARTS_TAB, "powder_tiny_cerium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_LANTHANIUM_TINY = register(PARTS_TAB, "powder_tiny_lanthanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_ACTINIUM_TINY = register(PARTS_TAB, "powder_tiny_actinium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> FUEL_ADDITIVE = register(CONTROL_TAB, "fuel_additive",
            () -> new ItemEnumMulti<>(new Item.Properties(), HBMEnums.EnumFuelAdditive.class, true),
            ItemModelType.ENUM_ITEM, HBMEnums.EnumFuelAdditive.class);

    public static final RegistryObject<Item> POWDER_ASH = register("powder_ash",
            () -> new ItemEnumMulti(new Item.Properties(), HBMEnums.EnumAshType.class, true),
            ItemModelType.ENUM_ITEM,
            HBMEnums.EnumAshType.class);

    public static final RegistryObject<Item> POWDER_BORON_TINY = register(PARTS_TAB, "powder_tiny_boron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_NIOBIUM_TINY = register(PARTS_TAB, "powder_tiny_niobium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_METEORITE_TINY = register(PARTS_TAB, "powder_tiny_meteorite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_PALEOGENITE_TINY = register(PARTS_TAB, "powder_tiny_paleogenite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> POWDER_SR90 = register(PARTS_TAB, "powder_sr90",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> POWDER_SR90_TINY = register(PARTS_TAB, "powder_sr90_tiny",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_XE135 = register(PARTS_TAB, "powder_xe135",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> POWDER_XE135_TINY = register(PARTS_TAB, "powder_xe135_tiny",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_CS137 = register(PARTS_TAB, "powder_cs137",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> POWDER_CS137_TINY = register(PARTS_TAB, "powder_cs137_tiny",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_I131 = register(PARTS_TAB, "powder_i131",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> POWDER_I131_TINY = register(PARTS_TAB, "powder_i131_tiny",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> DUST_TINY = register(PARTS_TAB, "powder_tiny_dust",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED_TINY);

    public static final RegistryObject<Item> CRYSTAL_ALUMINIUM = register(PARTS_TAB, "crystal_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_BERYLLIUM = register(PARTS_TAB, "crystal_beryllium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_CHARRED = register(PARTS_TAB, "crystal_charred",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_CINNABAR = register(PARTS_TAB, "crystal_cinnabar",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_COAL = register(PARTS_TAB, "crystal_coal",
            () -> new FuelItem(new Item.Properties(), 6400), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_COBALT = register(PARTS_TAB, "crystal_cobalt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_COPPER = register(PARTS_TAB, "crystal_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_DIAMOND = register(PARTS_TAB, "crystal_diamond",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_EMERALD = register(PARTS_TAB, "crystal_emerald",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_FLUORITE = register(PARTS_TAB, "crystal_fluorite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_GOLD = register(PARTS_TAB, "crystal_gold",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_HORN = register(PARTS_TAB, "crystal_horn",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_IRON = register(PARTS_TAB, "crystal_iron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_LAPIS = register(PARTS_TAB, "crystal_lapis",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_LEAD = register(PARTS_TAB, "crystal_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_LITHIUM = register(PARTS_TAB, "crystal_lithium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_NITER = register(PARTS_TAB, "crystal_niter",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_OSMIRIDIUM = register(PARTS_TAB, "crystal_osmiridium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_PHOSPHORUS = register(PARTS_TAB, "crystal_phosphorus",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_PLUTONIUM = register(PARTS_TAB, "crystal_plutonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_RARE = register(PARTS_TAB, "crystal_rare",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_REDSTONE = register(PARTS_TAB, "crystal_redstone",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_SCHRABIDIUM = register(PARTS_TAB, "crystal_schrabidium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_SCHRARANIUM = register(PARTS_TAB, "crystal_schraranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_STARMETAL = register(PARTS_TAB, "crystal_starmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_SULFUR = register(PARTS_TAB, "crystal_sulfur",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_THORIUM = register(PARTS_TAB, "crystal_thorium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_TITANIUM = register(PARTS_TAB, "crystal_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_TRIXITE = register(PARTS_TAB, "crystal_trixite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_TUNGSTEN = register(PARTS_TAB, "crystal_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_URANIUM = register(PARTS_TAB, "crystal_uranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRYSTAL_XEN = register(PARTS_TAB, "crystal_xen",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CINNABAR = register(PARTS_TAB, "cinnabar",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FLUORITE = register(PARTS_TAB, "fluorite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RARE_EARTH_CHUNK = register(PARTS_TAB, "rare_earth_chunk",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGNITE = register(PARTS_TAB, "lignite",
            () -> new FuelItem(new Item.Properties(), 1200), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_ALUMINIUM = register(PARTS_TAB, "raw_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_BERYLLIUM = register(PARTS_TAB, "raw_beryllium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_COBALT = register(PARTS_TAB, "raw_cobalt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_LEAD = register(PARTS_TAB, "raw_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_PLUTONIUM = register(PARTS_TAB, "raw_plutonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_THORIUM = register(PARTS_TAB, "raw_thorium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_TITANIUM = register(PARTS_TAB, "raw_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_TUNGSTEN = register(PARTS_TAB, "raw_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_URANIUM = register(PARTS_TAB, "raw_uranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_AUSTRALIUM = register(PARTS_TAB, "raw_australium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_SCHRABIDIUM = register(PARTS_TAB, "raw_schrabidium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_TIKITE = register(PARTS_TAB, "raw_tikite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAW_OSMIRIDIUM = register(PARTS_TAB, "raw_osmiridium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_ALUMINIUM = register(PARTS_TAB, "ingot_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_TITANIUM = register(PARTS_TAB, "ingot_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_TUNGSTEN_CARBIDE = register(PARTS_TAB, "ingot_tungsten_carbide",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_TUNGSTEN = register(PARTS_TAB, "ingot_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_LEAD = register(PARTS_TAB, "ingot_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_BERYLLIUM = register(PARTS_TAB, "ingot_beryllium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_GRAPHITE = register(PARTS_TAB, "ingot_graphite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_COBALT = register(PARTS_TAB, "ingot_cobalt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_CALCIUM = register(PARTS_TAB, "ingot_calcium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_BORON = register(PARTS_TAB, "ingot_boron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_STEEL = register(PARTS_TAB, "ingot_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_STAINLESS = register(PARTS_TAB, "ingot_stainless",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_RED_COPPER = register(PARTS_TAB, "ingot_red_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_URANIUM = register(PARTS_TAB, "ingot_uranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_U233 = register(PARTS_TAB, "ingot_u233",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PLUTONIUM = register(PARTS_TAB, "ingot_plutonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);


    public static final RegistryObject<Item> INGOT_DESH = register(PARTS_TAB, "ingot_desh",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_TANTALIUM = register(PARTS_TAB, "ingot_tantalium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_DINEUTRONIUM = register(PARTS_TAB, "ingot_dineutronium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_SATURNITE = register(PARTS_TAB, "ingot_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_FERROURANIUM = register(PARTS_TAB, "ingot_ferrouranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_BISMUTH_BRONZE = register(PARTS_TAB, "ingot_bismuth_bronze",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_ARSENIC_BRONZE = register(PARTS_TAB, "ingot_arsenic_bronze",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_SCHRABIDATE = register(PARTS_TAB, "ingot_schrabidate",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_DNT = register(PARTS_TAB, "ingot_dnt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_OSMIRIDIUM = register(PARTS_TAB, "ingot_osmiridium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_SCHRABIDIUM = register(PARTS_TAB, "ingot_schrabidium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_SCHRARANIUM = register(PARTS_TAB, "ingot_schraranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_LANTHANIUM = register(PARTS_TAB, "ingot_lanthanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_RA226 = register(PARTS_TAB, "ingot_ra226",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_ACTINIUM = register(PARTS_TAB, "ingot_actinium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_SEMTEX = register(PARTS_TAB, "ingot_semtex",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_C4 = register(PARTS_TAB, "ingot_c4",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_POLYMER = register(PARTS_TAB, "ingot_polymer",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_BAKELITE = register(PARTS_TAB, "ingot_bakelite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_RUBBER = register(PARTS_TAB, "ingot_rubber",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_CADMIUM = register(PARTS_TAB, "ingot_cadmium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);


    public static final RegistryObject<Item> INGOT_CDALLOY = register(PARTS_TAB, "ingot_cdalloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_ADVANCED_ALLOY = register(PARTS_TAB, "ingot_advanced_alloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_COMBINE_STEEL = register(PARTS_TAB, "ingot_combine_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_GUNMETAL = register(PARTS_TAB, "ingot_gunmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_WEAPON_STEEL = register(PARTS_TAB, "ingot_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_DURA_STEEL = register(PARTS_TAB, "ingot_dura_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_MAGNETIZED_TUNGSTEN = register(PARTS_TAB, "ingot_magnetized_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_ZIRCONIUM = register(PARTS_TAB, "ingot_zirconium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_FIREBRICK = register(PARTS_TAB, "ingot_firebrick",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_TCALLOY = register(PARTS_TAB, "ingot_tcalloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_STARMETAL = register(PARTS_TAB, "ingot_starmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_EUPHEMIUM = register(PARTS_TAB, "ingot_euphemium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_CMB_STEEL = register(PARTS_TAB, "ingot_cmb_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_AUSTRALIUM = register(PARTS_TAB, "ingot_australium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_BISMUTH = register(PARTS_TAB, "ingot_bismuth",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_FIBERGLASS = register(PARTS_TAB, "ingot_fiberglass",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PC = register(PARTS_TAB, "ingot_pc",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PVC = register(PARTS_TAB, "ingot_pvc",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_ASBESTOS = register(PARTS_TAB, "ingot_asbestos",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_U235 = register(PARTS_TAB, "ingot_u235",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PU239 = register(PARTS_TAB, "ingot_pu239",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_NEPTUNIUM = register(PARTS_TAB, "ingot_neptunium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_U238 = register(PARTS_TAB, "ingot_u238",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PU238 = register(PARTS_TAB, "ingot_pu238",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PU240 = register(PARTS_TAB, "ingot_pu240",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_BIORUBBER = register(PARTS_TAB, "ingot_biorubber",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_MERCURY = register(PARTS_TAB, "ingot_mercury",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PHOSPHORUS = register(PARTS_TAB, "ingot_phosphorus",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_BSCCO = register(PARTS_TAB, "ingot_bscco",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_CFT = register(PARTS_TAB, "ingot_cft",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_METEORITE = register(PARTS_TAB, "ingot_meteorite",
            () -> new ItemHot(new Item.Properties(), 200), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_METEORITE_FORGED = register(PARTS_TAB, "ingot_meteorite_forged",
            () -> new ItemHot(new Item.Properties(), 200), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLADE_METEORITE = register(PARTS_TAB, "blade_meteorite",
            () -> new ItemHot(new Item.Properties(), 200), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_STEEL_DUSTED = register(PARTS_TAB, "ingot_steel_dusted",
            () -> new ItemHotDusted(new Item.Properties(), 200), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_CHAINSTEEL = register(PARTS_TAB, "ingot_chainsteel",
            () -> new ItemHot(new Item.Properties(), 100), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_NIOBIUM = register(PARTS_TAB, "ingot_niobium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_NEODYMIUM = register(PARTS_TAB, "ingot_neodymium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_URANIUM_FUEL = register(PARTS_TAB, "ingot_uranium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_THORIUM_FUEL = register(PARTS_TAB, "ingot_thorium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PLUTONIUM_FUEL = register(PARTS_TAB, "ingot_plutonium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_MOX_FUEL = register(PARTS_TAB, "ingot_mox_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_SILICON = register(PARTS_TAB, "ingot_silicon",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_GH336 = register(PARTS_TAB, "ingot_gh336",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_ELECTRONIUM = register(PARTS_TAB, "ingot_electronium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_TECHNETIUM = register(PARTS_TAB, "nugget_technetium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_LEAD = register(PARTS_TAB, "nugget_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_SCHRABIDIUM = register(PARTS_TAB, "nugget_schrabidium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_MERCURY = register(PARTS_TAB, "nugget_mercury",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_U235 = register(PARTS_TAB, "nugget_u235",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_U233 = register(PARTS_TAB, "nugget_u233",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_PU239 = register(PARTS_TAB, "nugget_pu239",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_PU240 = register(PARTS_TAB, "nugget_pu240",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_NEPTUNIUM = register(PARTS_TAB, "nugget_neptunium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_EUPHEMIUM = register(PARTS_TAB, "nugget_euphemium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_URANIUM = register(PARTS_TAB, "nugget_uranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_URANIUM_FUEL = register(PARTS_TAB, "nugget_uranium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_PLUTONIUM = register(PARTS_TAB, "nugget_plutonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_PLUTONIUM_FUEL = register(PARTS_TAB, "nugget_plutonium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_MOX_FUEL = register(PARTS_TAB, "nugget_mox_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_U238 = register(PARTS_TAB, "nugget_u238",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_TH232 = register(PARTS_TAB, "nugget_th232",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_PU238 = register(PARTS_TAB, "nugget_pu238",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_PU_MIX = register(PARTS_TAB, "nugget_pu_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_ZIRCONIUM = register(PARTS_TAB, "nugget_zirconium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_BISMUTH = register(PARTS_TAB, "nugget_bismuth",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_SOLINIUM = register(PARTS_TAB, "nugget_solinium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_POLONIUM = register(PARTS_TAB, "nugget_polonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_RA226 = register(PARTS_TAB, "nugget_ra226",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_ARSENIC = register(PARTS_TAB, "nugget_arsenic",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_NIOBIUM = register(PARTS_TAB, "nugget_niobium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_TANTALIUM = register(PARTS_TAB, "nugget_tantalium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_AU198 = register(PARTS_TAB, "nugget_au198",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_CO60 = register(PARTS_TAB, "nugget_co60",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_SR90 = register(PARTS_TAB, "nugget_sr90",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_PB209 = register(PARTS_TAB, "nugget_pb209",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_ACTINIUM = register(PARTS_TAB, "nugget_actinium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_PU241 = register(PARTS_TAB, "nugget_pu241",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_AM241 = register(PARTS_TAB, "nugget_am241",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_AM242 = register(PARTS_TAB, "nugget_am242",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_AM_MIX = register(PARTS_TAB, "nugget_am_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_AMERICIUM_FUEL = register(PARTS_TAB, "nugget_americium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_GH336 = register(PARTS_TAB, "nugget_gh336",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_NEPTUNIUM_FUEL = register(PARTS_TAB, "nugget_neptunium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_THORIUM_FUEL = register(PARTS_TAB, "nugget_thorium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_LES = register(PARTS_TAB, "nugget_les",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_SCHRABIDIUM_FUEL = register(PARTS_TAB, "nugget_schrabidium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_HES = register(PARTS_TAB, "nugget_hes",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_AUSTRALIUM = register(PARTS_TAB, "nugget_australium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_AUSTRALIUM_GREATER = register(PARTS_TAB, "nugget_australium_greater",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_AUSTRALIUM_LESSER = register(PARTS_TAB, "nugget_australium_lesser",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_BERYLLIUM = register(PARTS_TAB, "nugget_beryllium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_COBALT = register(PARTS_TAB, "nugget_cobalt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_OSMIRIDIUM = register(PARTS_TAB, "nugget_osmiridium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_SILICON = register(PARTS_TAB, "nugget_silicon",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUGGET_DINEUTRONIUM = register(PARTS_TAB, "nugget_dineutronium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_IRON = register(PARTS_TAB, "plate_iron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_GOLD = register(PARTS_TAB, "plate_gold",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_TITANIUM = register(PARTS_TAB, "plate_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_ALUMINIUM = register(PARTS_TAB, "plate_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_STEEL = register(PARTS_TAB, "plate_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_LEAD = register(PARTS_TAB, "plate_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_COPPER = register(PARTS_TAB, "plate_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_ADVANCED_ALLOY = register(PARTS_TAB, "plate_advanced_alloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_SCHRABIDIUM = register(PARTS_TAB, "plate_schrabidium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_COMBINE_STEEL = register(PARTS_TAB, "plate_combine_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_GUNMETAL = register(PARTS_TAB, "plate_gunmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WEAPON_STEEL = register(PARTS_TAB, "plate_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_SATURNITE = register(PARTS_TAB, "plate_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_DURA_STEEL = register(PARTS_TAB, "plate_dura_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_MIXED = register(PARTS_TAB, "plate_mixed",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_PAA = register(PARTS_TAB, "plate_paa",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_POLYMER = register(PARTS_TAB, "plate_polymer",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_DESH = register(PARTS_TAB, "plate_desh",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_DINEUTRONIUM = register(PARTS_TAB, "plate_dineutronium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_EUPHEMIUM = register(PARTS_TAB, "plate_euphemium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_BISMUTH = register(PARTS_TAB, "plate_bismuth",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_KEVLAR = register(PARTS_TAB, "plate_kevlar",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_ARMOR_TITANIUM = register(PARTS_TAB, "plate_armor_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_ARMOR_AJR = register(PARTS_TAB, "plate_armor_ajr",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_ARMOR_HEV = register(PARTS_TAB, "plate_armor_hev",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_ARMOR_FAU = register(PARTS_TAB, "plate_armor_fau",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_ARMOR_DNT = register(PARTS_TAB, "plate_armor_dnt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_ARMOR_LUNAR = register(PARTS_TAB, "plate_armor_lunar",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_ADVANCED_ALLOY = register(PARTS_TAB, "plate_cast_advanced_alloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_ALUMINIUM = register(PARTS_TAB, "plate_cast_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_ARSENIC_BRONZE = register(PARTS_TAB, "plate_cast_arsenic_bronze",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_BISMUTH_BRONZE = register(PARTS_TAB, "plate_cast_bismuth_bronze",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_CADMIUM_STEEL = register(PARTS_TAB, "plate_cast_cadmium_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_CMB_STEEL = register(PARTS_TAB, "plate_cast_cmb_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_COPPER = register(PARTS_TAB, "plate_cast_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_DESH = register(PARTS_TAB, "plate_cast_desh",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_DURA = register(PARTS_TAB, "plate_cast_dura",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_FERROURANIUM = register(PARTS_TAB, "plate_cast_ferrouranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_GOLD = register(PARTS_TAB, "plate_cast_gold",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_IRON = register(PARTS_TAB, "plate_cast_iron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_LEAD = register(PARTS_TAB, "plate_cast_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_OSMIRIDIUM = register(PARTS_TAB, "plate_cast_osmiridium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_SATURNITE = register(PARTS_TAB, "plate_cast_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_SCHRABIDATE = register(PARTS_TAB, "plate_cast_schrabidate",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_SHRABIDIUM = register(PARTS_TAB, "plate_cast_shrabidium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_STEEL = register(PARTS_TAB, "plate_cast_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_TECHNETIUM = register(PARTS_TAB, "plate_cast_technetium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_TITANIUM = register(PARTS_TAB, "plate_cast_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_TUNGSTEN = register(PARTS_TAB, "plate_cast_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_WEAPON_STEEL = register(PARTS_TAB, "plate_cast_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_CAST_ZIRCONIUM = register(PARTS_TAB, "plate_cast_zirconium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_ALUMINIUM = register(PARTS_TAB, "plate_welded_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_CADMIUM_STEEL = register(PARTS_TAB, "plate_welded_cadmium_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_CMB_STEEL = register(PARTS_TAB, "plate_welded_cmb_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_COPPER = register(PARTS_TAB, "plate_welded_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_IRON = register(PARTS_TAB, "plate_welded_iron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_OSMIRIDIUM = register(PARTS_TAB, "plate_welded_osmiridium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_STEEL = register(PARTS_TAB, "plate_welded_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_TECHNETIUM = register(PARTS_TAB, "plate_welded_technetium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_TITANIUM = register(PARTS_TAB, "plate_welded_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_TUNGSTEN = register(PARTS_TAB, "plate_welded_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLATE_WELDED_ZIRCONIUM = register(PARTS_TAB, "plate_welded_zirconium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_COPPER = register(PARTS_TAB, "wire_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_CARBON = register(PARTS_TAB, "wire_carbon",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_ALUMINIUM = register(PARTS_TAB, "wire_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_RED_COPPER = register(PARTS_TAB, "wire_red_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_GOLD = register(PARTS_TAB, "wire_gold",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_LEAD = register(PARTS_TAB, "wire_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_ZIRCONIUM = register(PARTS_TAB, "wire_zirconium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_TUNGSTEN = register(PARTS_TAB, "wire_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_ADVANCED_ALLOY = register(PARTS_TAB, "wire_advanced_alloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_STEEL = register(PARTS_TAB, "wire_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_SCHRABIDIUM = register(PARTS_TAB, "wire_schrabidium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_FINE_MAGNETIZED_TUNGSTEN = register(PARTS_TAB, "wire_magnetized_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CASING_LARGE = register(PARTS_TAB, "casing_large",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CASING_LARGE_STEEL = register(PARTS_TAB, "casing_large_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CASING_SMALL = register(PARTS_TAB, "casing_small",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CASING_SMALL_STEEL = register(PARTS_TAB, "casing_small_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CASING_SHOTSHELL = register(PARTS_TAB, "casing_shotshell",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CASING_BUCKSHOT = register(PARTS_TAB, "casing_buckshot",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CASING_BUCKSHOT_ADVANCED = register(PARTS_TAB, "casing_buckshot_advanced",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PAGE_OF = register( "page_of",
            () -> new ItemEnumMulti<>(new Item.Properties(), HBMEnums.EnumPages.class, true),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_VACUUM_TUBE = register(PARTS_TAB, "circuit_vacuum_tube",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_CAPACITOR = register(PARTS_TAB, "circuit_capacitor",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_CAPACITOR_TANTALIUM = register(PARTS_TAB, "circuit_capacitor_tantalium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_PCB = register(PARTS_TAB, "circuit_pcb",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_CHIP = register(PARTS_TAB, "circuit_chip",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_CHIP_BISMOID = register(PARTS_TAB, "circuit_chip_bismoid",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_CHIP_QUANTUM = register(PARTS_TAB, "circuit_chip_quantum",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_CONTROLLER_CHASSIS = register(PARTS_TAB, "circuit_controller_chassis",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_ATOMIC_CLOCK = register(PARTS_TAB, "circuit_atomic_clock",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_SILICON = register(PARTS_TAB, "circuit_silicon",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_ANALOG = register(PARTS_TAB, "circuit_analog",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_BASIC = register(PARTS_TAB, "circuit_basic",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_ADVANCED = register(PARTS_TAB, "circuit_advanced",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_CAPACITOR_BOARD = register(PARTS_TAB, "circuit_capacitor_board",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_BISMOID = register(PARTS_TAB, "circuit_bismoid",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_QUANTUM = register(PARTS_TAB, "circuit_quantum",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_CONTROLLER = register(PARTS_TAB, "circuit_controller",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_CONTROLLER_ADVANCED = register(PARTS_TAB, "circuit_controller_advanced",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIRCUIT_CONTROLLER_QUANTUM = register(PARTS_TAB, "circuit_controller_quantum",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRT_DISPLAY = register(PARTS_TAB, "crt_display",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NEUTRON_REFLECTOR = register(PARTS_TAB, "neutron_reflector",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BALL_FIRECLAY = register(PARTS_TAB, "ball_fireclay",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BIOMASS = register(PARTS_TAB, "biomass",
            () -> new FuelItem(new Item.Properties(), 400), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BIO_WAFER = register(PARTS_TAB, "bio_wafer",
            () -> new ItemLemon(ItemLemon.createFoodProperties(4, 2F)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BIOMASS_COMPRESSED = register(PARTS_TAB, "biomass_compressed",
            () -> new FuelItem(new Item.Properties(), 800), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BRIQUETTE_COAL = register(PARTS_TAB, "briquette_coal",
            () -> new FuelItem(new Item.Properties(), 2000), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BRIQUETTE_LIGNITE = register(PARTS_TAB, "briquette_lignite",
            () -> new FuelItem(new Item.Properties(), 1600), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BRIQUETTE_PEAT = register(PARTS_TAB, "briquette_peat",
            () -> new FuelItem(new Item.Properties(), 1200), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BACTERIA = register(PARTS_TAB, "bacteria",
            () -> new ItemEnumMulti<>(new Item.Properties(), HBMEnums.EnumBacteriaType.class, true),
            ItemModelType.ENUM_ITEM, HBMEnums.EnumBacteriaType.class);

    public static final RegistryObject<Item> BRIQUETTE_WOOD = register(PARTS_TAB, "briquette_wood",
            () -> new FuelItem(new Item.Properties(), 400), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COKE_COAL = register(PARTS_TAB, "coke_coal",
            () -> new FuelItem(new Item.Properties(), 32000), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COKE_LIGNITE = register(PARTS_TAB, "coke_lignite",
            () -> new FuelItem(new Item.Properties(), 32000), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_MUD = register(PARTS_TAB, "ingot_mud",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COKE_PETROLEUM = register(PARTS_TAB, "coke_petroleum",
            () -> new FuelItem(new Item.Properties(), 32000), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BALL_RESIN = register(PARTS_TAB, "ball_resin",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SCRAP = register(PARTS_TAB, "scrap",
            () -> new FuelItem(new Item.Properties(), 50), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COAL_INFERNAL = register(PARTS_TAB, "coal_infernal",
            () -> new FuelItem(new Item.Properties(), 4800), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_STONE_FLAT = register(CONTROL_TAB, "stamp_stone_flat",
            () -> new ItemStamp(32, ItemStamp.StampType.FLAT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_STONE_PLATE = register(CONTROL_TAB, "stamp_stone_plate",
            () -> new ItemStamp(32, ItemStamp.StampType.PLATE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_STONE_WIRE = register(CONTROL_TAB, "stamp_stone_wire",
            () -> new ItemStamp(32, ItemStamp.StampType.WIRE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_STONE_CIRCUIT = register(CONTROL_TAB, "stamp_stone_circuit",
            () -> new ItemStamp(32, ItemStamp.StampType.CIRCUIT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_IRON_FLAT = register(CONTROL_TAB, "stamp_iron_flat",
            () -> new ItemStamp(64, ItemStamp.StampType.FLAT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_IRON_PLATE = register(CONTROL_TAB, "stamp_iron_plate",
            () -> new ItemStamp(64, ItemStamp.StampType.PLATE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_IRON_WIRE = register(CONTROL_TAB, "stamp_iron_wire",
            () -> new ItemStamp(64, ItemStamp.StampType.WIRE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_IRON_CIRCUIT = register(CONTROL_TAB, "stamp_iron_circuit",
            () -> new ItemStamp(64, ItemStamp.StampType.CIRCUIT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_STEEL_FLAT = register(CONTROL_TAB, "stamp_steel_flat",
            () -> new ItemStamp(192, ItemStamp.StampType.FLAT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_STEEL_PLATE = register(CONTROL_TAB, "stamp_steel_plate",
            () -> new ItemStamp(192, ItemStamp.StampType.PLATE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_STEEL_WIRE = register(CONTROL_TAB, "stamp_steel_wire",
            () -> new ItemStamp(192, ItemStamp.StampType.WIRE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_STEEL_CIRCUIT = register(CONTROL_TAB, "stamp_steel_circuit",
            () -> new ItemStamp(192, ItemStamp.StampType.CIRCUIT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_TITANIUM_FLAT = register(CONTROL_TAB, "stamp_titanium_flat",
            () -> new ItemStamp(256, ItemStamp.StampType.FLAT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_TITANIUM_PLATE = register(CONTROL_TAB, "stamp_titanium_plate",
            () -> new ItemStamp(256, ItemStamp.StampType.PLATE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_TITANIUM_WIRE = register(CONTROL_TAB, "stamp_titanium_wire",
            () -> new ItemStamp(256, ItemStamp.StampType.WIRE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_TITANIUM_CIRCUIT = register(CONTROL_TAB, "stamp_titanium_circuit",
            () -> new ItemStamp(256, ItemStamp.StampType.CIRCUIT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_OBSIDIAN_FLAT = register(CONTROL_TAB, "stamp_obsidian_flat",
            () -> new ItemStamp(512, ItemStamp.StampType.FLAT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_OBSIDIAN_PLATE = register(CONTROL_TAB, "stamp_obsidian_plate",
            () -> new ItemStamp(512, ItemStamp.StampType.PLATE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_OBSIDIAN_WIRE = register(CONTROL_TAB, "stamp_obsidian_wire",
            () -> new ItemStamp(512, ItemStamp.StampType.WIRE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_OBSIDIAN_CIRCUIT = register(CONTROL_TAB, "stamp_obsidian_circuit",
            () -> new ItemStamp(512, ItemStamp.StampType.CIRCUIT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_DESH_FLAT = register(CONTROL_TAB, "stamp_desh_flat",
            () -> new ItemStamp(0, ItemStamp.StampType.FLAT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_DESH_PLATE = register(CONTROL_TAB, "stamp_desh_plate",
            () -> new ItemStamp(0, ItemStamp.StampType.PLATE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_DESH_WIRE = register(CONTROL_TAB, "stamp_desh_wire",
            () -> new ItemStamp(0, ItemStamp.StampType.WIRE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_DESH_CIRCUIT = register(CONTROL_TAB, "stamp_desh_circuit",
            () -> new ItemStamp(0, ItemStamp.StampType.CIRCUIT, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_357 = register(CONTROL_TAB, "stamp_357",
            () -> new ItemStamp(1000, ItemStamp.StampType.C357, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_DESH_357 = register(CONTROL_TAB, "stamp_desh_357",
            () -> new ItemStamp(0, ItemStamp.StampType.C357, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_44 = register(CONTROL_TAB, "stamp_44",
            () -> new ItemStamp(1000, ItemStamp.StampType.C44, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_DESH_44 = register(CONTROL_TAB, "stamp_desh_44",
            () -> new ItemStamp(0, ItemStamp.StampType.C44, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_9 = register(CONTROL_TAB, "stamp_9",
            () -> new ItemStamp(1000, ItemStamp.StampType.C9, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_DESH_9 = register(CONTROL_TAB, "stamp_desh_9",
            () -> new ItemStamp(0, ItemStamp.StampType.C9, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_50 = register(CONTROL_TAB, "stamp_50",
            () -> new ItemStamp(1000, ItemStamp.StampType.C50, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_DESH_50 = register(CONTROL_TAB, "stamp_desh_50",
            () -> new ItemStamp(0, ItemStamp.StampType.C50, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STAMP_BOOK = register(CONTROL_TAB, "stamp_book",
            () -> new ItemStamp(0, ItemStamp.StampType.PRINTING1, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MACHINE_EPRESS_ITEM = register(MACHINE_TAB, "machines/machine_epress",
            () -> new MachineEPressItem(ModBlocks.MACHINE_EPRESS.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_PRESS_ITEM = register(MACHINE_TAB, "machines/press",
            () -> new MachinePressItem(ModBlocks.MACHINE_PRESS.get(), new Item.Properties()));
    
    public static final RegistryObject<Item> MACHINE_BLAST_FURNACE = register(MACHINE_TAB, "machines/machine_blast_furnace",
            () -> new ItemBlastFurnace(ModBlocks.MACHINE_BLAST_FURNACE.get(), new Item.Properties()));


    public static final RegistryObject<Item> ANVIL_IRON = register(MACHINE_TAB, "machines/anvil_iron",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_IRON.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_LEAD = register(MACHINE_TAB, "machines/anvil_lead",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_LEAD.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_STEEL = register(MACHINE_TAB, "machines/anvil_steel",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_DESH = register(MACHINE_TAB, "machines/anvil_desh",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_DESH.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_SATURNITE = register(MACHINE_TAB, "machines/anvil_saturnite",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_SATURNITE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_FERROURANIUM = register(MACHINE_TAB, "machines/anvil_ferrouranium",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_FERROURANIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_BISMUTH_BRONZE = register(MACHINE_TAB, "machines/anvil_bismuth_bronze",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_BISMUTH_BRONZE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_ARSENIC_BRONZE = register(MACHINE_TAB, "machines/anvil_arsenic_bronze",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_ARSENIC_BRONZE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_SCHRABIDATE = register(MACHINE_TAB, "machines/anvil_schrabidate",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_SCHRABIDATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_DNT = register(MACHINE_TAB, "machines/anvil_dnt",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_DNT.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_OSMIRIDIUM = register(MACHINE_TAB, "machines/anvil_osmiridium",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_OSMIRIDIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANVIL_MURKY = register(MACHINE_TAB, "machines/anvil_murky",
            () -> new SimpleOBJItem(ModBlocks.ANVIL_MURKY.get(), new Item.Properties()));
    public static final RegistryObject<Item> BARREL_STEEL = register(MACHINE_TAB, "storage/barrel_steel",
            () -> new BarrelItem(ModBlocks.BARREL_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> BARREL_ANTIMATTER = register(MACHINE_TAB, "storage/barrel_antimatter",
            () -> new BarrelItem(ModBlocks.BARREL_ANTIMATTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> BARREL_CORRODED = register(MACHINE_TAB, "storage/barrel_corroded",
            () -> new BarrelItem(ModBlocks.BARREL_CORRODED.get(), new Item.Properties()));
    public static final RegistryObject<Item> BARREL_PLASTIC = register(MACHINE_TAB, "storage/barrel_plastic",
            () -> new BarrelItem(ModBlocks.BARREL_PLASTIC.get(), new Item.Properties()));
    public static final RegistryObject<Item> BARREL_TCALLOY = register(MACHINE_TAB, "storage/barrel_tcalloy",
            () -> new BarrelItem(ModBlocks.BARREL_TCALLOY.get(), new Item.Properties()));
    public static final RegistryObject<Item> RED_BARREL = register(BLOCK_TAB, "red_barrel",
            () -> new SimpleOBJItem(ModBlocks.RED_BARREL.get(), new Item.Properties()));
    public static final RegistryObject<Item> PINK_BARREL = register(BLOCK_TAB, "pink_barrel",
            () -> new SimpleOBJItem(ModBlocks.PINK_BARREL.get(), new Item.Properties()));
    public static final RegistryObject<Item> YELLOW_BARREL = register(BLOCK_TAB, "yellow_barrel",
            () -> new SimpleOBJItem(ModBlocks.YELLOW_BARREL.get(), new Item.Properties()));
    public static final RegistryObject<Item> LOX_BARREL = register(BLOCK_TAB, "lox_barrel",
            () -> new SimpleOBJItem(ModBlocks.LOX_BARREL.get(), new Item.Properties()));
    public static final RegistryObject<Item> TAINT_BARREL = register(BLOCK_TAB, "taint_barrel",
            () -> new SimpleOBJItem(ModBlocks.TAINT_BARREL.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_FLUID_TANK = register(MACHINE_TAB, "storage/fluid_tank",
            () -> new MachineFluidTankItem(ModBlocks.MACHINE_FLUIDTANK.get(), new Item.Properties()));
    public static final RegistryObject<Item> FILING_CABINET_ITEM = register(MACHINE_TAB, "storage/filing_cabinet",
            () -> new FilingCabinetItem(ModBlocks.FILING_CABINET.get(), new Item.Properties()));
    public static final RegistryObject<Item> FILING_CABINET_STEEL_ITEM = register(MACHINE_TAB, "storage/filing_cabinet_steel",
            () -> new FilingCabinetItem(ModBlocks.FILING_CABINET_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> STEEL_GRATE = register(BLOCK_TAB, "deco/steel_grate",
            () -> new SteelGrateItem(ModBlocks.STEEL_GRATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> STEEL_GRATE_WIDE = register(BLOCK_TAB, "deco/steel_grate_wide",
            () -> new SteelGrateItem(ModBlocks.STEEL_GRATE_WIDE.get(), new Item.Properties()));
    public static final RegistryObject<Item> STEEL_BEAM = register(BLOCK_TAB, "deco/steel_beam",
            () -> new SimpleOBJItem(ModBlocks.STEEL_BEAM.get(), new Item.Properties()));
    public static final RegistryObject<Item> STEEL_SCAFFOLD_STEEL = register(BLOCK_TAB, "deco/steel_scaffold_steel",
            () -> new SteelScaffoldItem(ModBlocks.STEEL_SCAFFOLD_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> STEEL_SCAFFOLD_RED = register(BLOCK_TAB, "deco/steel_scaffold_red",
            () -> new SteelScaffoldItem(ModBlocks.STEEL_SCAFFOLD_RED.get(), new Item.Properties()));
    public static final RegistryObject<Item> STEEL_SCAFFOLD_WHITE = register(BLOCK_TAB, "deco/steel_scaffold_white",
            () -> new SteelScaffoldItem(ModBlocks.STEEL_SCAFFOLD_WHITE.get(), new Item.Properties()));
    public static final RegistryObject<Item> STEEL_SCAFFOLD_YELLOW = register(BLOCK_TAB, "deco/steel_scaffold_yellow",
            () -> new SteelScaffoldItem(ModBlocks.STEEL_SCAFFOLD_YELLOW.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_ROTARY_FURNACE = register(MACHINE_TAB,"machines/rotary_furnace",
            () -> new ItemRotaryFurnace(ModBlocks.MACHINE_ROTARY_FURNACE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_CRUCIBLE = register(MACHINE_TAB,"machines/machine_crucible",
            () -> new ItemMachineCrucible(ModBlocks.MACHINE_CRUCIBLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_SOLDERING_STATION = register(MACHINE_TAB,"machines/machine_soldering_station",
            () -> new ItemSolderingStation(ModBlocks.MACHINE_SOLDERING_STATION.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_ARC_WELDER = register(MACHINE_TAB,"machines/machine_arc_welder",
            () -> new ItemArcWelder(ModBlocks.MACHINE_ARC_WELDER.get(), new Item.Properties()));

    public static final RegistryObject<Item> FRACTION_SPACER = register(MACHINE_TAB, "machines/fraction_spacer",
            () -> new ItemFractionSpacer(ModBlocks.FRACTION_SPACER.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_COKER_ITEM = register(MACHINE_TAB, "machines/machine_coker",
            () -> new com.hbm.items.machine.MachineCokerItem(ModBlocks.MACHINE_COKER.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_LIQUEFACTOR_ITEM = register(MACHINE_TAB, "machines/machine_liquefactor",
            () -> new com.hbm.items.machine.MachineLiquefactorItem(ModBlocks.MACHINE_LIQUEFACTOR.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_MIXER_ITEM = register(MACHINE_TAB, "machines/machine_mixer",
            () -> new com.hbm.items.machine.MachineMixerItem(ModBlocks.MACHINE_MIXER.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_COMPRESSOR_COMPACT_ITEM = register(MACHINE_TAB, "machines/machine_compressor_compact",
            () -> new com.hbm.items.machine.MachineCompressorCompactItem(ModBlocks.MACHINE_COMPRESSOR_COMPACT.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_SOLIDIFIER_ITEM = register(MACHINE_TAB, "machines/machine_solidifier",
            () -> new com.hbm.items.machine.MachineSolidifierItem(ModBlocks.MACHINE_SOLIDIFIER.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_FEL_ITEM = register(MACHINE_TAB, "machines/machine_fel",
            () -> new com.hbm.items.machine.FELBlockItem(ModBlocks.MACHINE_FEL.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_SILEX_ITEM = register(MACHINE_TAB, "machines/machine_silex",
            () -> new com.hbm.items.machine.SILEXBlockItem(ModBlocks.MACHINE_SILEX.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_WOOD_BURNER_ITEM = register(MACHINE_TAB, "machines/machine_wood_burner",
            () -> new com.hbm.items.machine.WoodBurnerBlockItem(ModBlocks.MACHINE_WOOD_BURNER.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_COMBUSTION_ENGINE_ITEM = register(MACHINE_TAB, "machines/machine_combustion_engine",
            () -> new com.hbm.items.machine.CombustionEngineBlockItem(ModBlocks.MACHINE_COMBUSTION_ENGINE.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_ORBUS_ITEM = register(MACHINE_TAB, "machines/machine_orbus",
            () -> new com.hbm.items.machine.OrbusBlockItem(ModBlocks.MACHINE_ORBUS.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_ANNIHILATOR = register(MACHINE_TAB, "machines/annihilator",
            () -> new com.hbm.items.machine.CondenserMachineItem(ModBlocks.MACHINE_ANNIHILATOR.get(),
                    new Item.Properties(), "annihilator"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_DEUTERIUM_TOWER = register(MACHINE_TAB, "machines/deuterium_tower",
            () -> new com.hbm.items.machine.CondenserMachineItem(ModBlocks.MACHINE_DEUTERIUM_TOWER.get(),
                    new Item.Properties(), "deuterium_tower"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_DEUTERIUM_EXTRACTOR = register(MACHINE_TAB, "machines/deuterium_extractor",
            () -> new BlockItem(ModBlocks.MACHINE_DEUTERIUM_EXTRACTOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_BAT9000 = register("machines/bat9000",
            () -> new com.hbm.items.machine.CondenserMachineItem(ModBlocks.MACHINE_BAT9000.get(),
                    new Item.Properties(), "bat9000"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_BIGASSTANK_ITEM = register(MACHINE_TAB, "machines/machine_bigasstank",
            () -> new com.hbm.items.machine.BigAssTankBlockItem(ModBlocks.MACHINE_BIGASSTANK.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_EXPOSURE_CHAMBER_ITEM = register(MACHINE_TAB, "machines/machine_exposure_chamber",
            () -> new com.hbm.items.machine.ExposureChamberBlockItem(ModBlocks.MACHINE_EXPOSURE_CHAMBER.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_MINING_LASER_ITEM = register(MACHINE_TAB, "machines/machine_mining_laser",
            () -> new com.hbm.items.machine.MiningLaserBlockItem(ModBlocks.MACHINE_MINING_LASER.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_RADIOLYSIS_ITEM = register(MACHINE_TAB, "machines/machine_radiolysis",
            () -> new com.hbm.items.machine.RadiolysisBlockItem(ModBlocks.MACHINE_RADIOLYSIS.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_PUREX_ITEM = register(MACHINE_TAB, "machines/machine_purex",
            () -> new com.hbm.items.machine.PUREXBlockItem(ModBlocks.MACHINE_PUREX.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_SUPERCOMPUTER_ITEM = register(MACHINE_TAB, "machines/machine_supercomputer",
            () -> new com.hbm.items.machine.MachineSuperComputerItem(ModBlocks.MACHINE_SUPERCOMPUTER.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_FRACKING_TOWER = register(MACHINE_TAB, "machines/machine_fracking_tower",
            () -> new com.hbm.items.machine.MachineFrackingTowerItem(ModBlocks.MACHINE_FRACKING_TOWER.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_INTAKE = register(MACHINE_TAB, "machines/machine_intake",
            () -> new com.hbm.items.machine.MachineIntakeItem(ModBlocks.MACHINE_INTAKE.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_FLARE = register(MACHINE_TAB, "machines/machine_flare",
            () -> new com.hbm.items.machine.MachineGasFlareItem(ModBlocks.MACHINE_FLARE.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_FRACTION_TOWER = register(MACHINE_TAB, "machines/machine_fraction_tower",
            () -> new ItemMachineFractionTower(ModBlocks.MACHINE_FRACTION_TOWER.get(), new Item.Properties()));

    public static final RegistryObject<Item> FLUID_CANISTER = register("fluid_canister",
            () -> new ItemFluidCanister(new Item.Properties().stacksTo(16)),
            ItemModelType.GENERATED_LAYERED,
            "fluid_canister_base", "fluid_canister_overlay");

    public static final RegistryObject<Item> GAS_TANK = register("gas_tank",
            () -> new ItemGasTank(new Item.Properties().stacksTo(16)),
            ItemModelType.GENERATED_LAYERED,
            "gas_tank_base", "gas_tank_overlay");

    public static final RegistryObject<Item> CANISTER_NAPALM = register(PARTS_TAB, "canister_napalm",
            () -> new Item(new Item.Properties().craftRemainder(FLUID_CANISTER.get())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> DISPERSER_CANISTER = register("disperser_canister",
            () -> new ItemDisperser(new Item.Properties()), ItemModelType.GENERATED_LAYERED,
            "disperser_canister_base", "disperser_canister_overlay");

    public static final RegistryObject<Item> GLYPHID_GLAND = register("glyphid_gland",
            () -> new ItemDisperserGland(new Item.Properties()), ItemModelType.GENERATED_LAYERED,
            "glyphid_gland_base", "glyphid_gland_overlay");

    public static final RegistryObject<Item> FLUID_TANK_LEAD = register("fluid_tank_lead",
            () -> new ItemFluidTankLead(new Item.Properties()), ItemModelType.GENERATED_LAYERED,
            "fluid_tank_lead_base", "fluid_tank_lead_overlay");

    public static final RegistryObject<Item> FLUID_IDENTIFIER = register(TEMPLATE_TAB, "fluid_identifier",
            () -> new ItemFluidID(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED_LAYERED,
            "fluid_identifier_base", "fluid_identifier_overlay");

    public static final RegistryObject<Item> FLUID_TANK = register("fluid_tank",
            () -> new ItemFluidTank(new Item.Properties().stacksTo(64)),
            ItemModelType.GENERATED_LAYERED,
            "fluid_tank_base", "fluid_tank_overlay");

    public static final RegistryObject<Item> FLUID_BARREL = register("fluid_barrel",
            () -> new ItemFluidBarrel(new Item.Properties().stacksTo(64)),
            ItemModelType.GENERATED_LAYERED,
            "fluid_barrel_base", "fluid_barrel_overlay");

    public static final RegistryObject<Item> FLUID_BUCKET = register("fluid_bucket",
            () -> new ItemFluidBucket(new Item.Properties().stacksTo(64)),
            ItemModelType.GENERATED_LAYERED,
            "fluid_bucket_base", "fluid_bucket_overlay");

    public static final RegistryObject<Item> EGG_GLYPHID = register(CONSUMABLE_TAB, "egg_glyphid",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GLYPHID_MEAT = register(CONSUMABLE_TAB, "glyphid_meat",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GLYPHID_MEAT_GRILLED = register(CONSUMABLE_TAB, "glyphid_meat_grilled",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationMod(0.75F)
                            .meat()
                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 3600, 1), 1.0F)
                            .build())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CHEESE = register(CONSUMABLE_TAB, "cheese",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationMod(0.75F)
                            .meat()
                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 3600, 1), 1.0F)
                            .build())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEFINITELYFOOD = register(CONSUMABLE_TAB, "definitelyfood",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(3)
                            .saturationMod(0.5F)
                            .meat()
                            .build())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_EMPTY = register(CONSUMABLE_TAB, "syringe_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_METAL_STIMPAK = register(CONSUMABLE_TAB, "syringe_metal_stimpak",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_METAL_EMPTY = register(CONSUMABLE_TAB, "syringe_metal_empty",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_METAL_MEDX = register(CONSUMABLE_TAB, "syringe_metal_medx",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_METAL_PSYCHO = register(CONSUMABLE_TAB, "syringe_metal_psycho",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_METAL_SUPER = register(CONSUMABLE_TAB, "syringe_metal_super",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_MKUNICORN = register(CONSUMABLE_TAB, "syringe_mkunicorn",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_TAINT = register(CONSUMABLE_TAB, "syringe_taint",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_ANTIDOTE = register(CONSUMABLE_TAB, "syringe_antidote",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_AWESOME = register(CONSUMABLE_TAB, "syringe_awesome",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> JETPACK_TANK = register(CONSUMABLE_TAB, "jetpack_tank",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SYRINGE_POISON = register(CONSUMABLE_TAB, "syringe_poison",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CBT_DEVICE = register(CONSUMABLE_TAB, "cbt_device",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILL_IODINE = register(CONSUMABLE_TAB, "pill_iodine",
            () -> new ItemPill(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLAN_C = register(CONSUMABLE_TAB, "plan_c",
            () -> new ItemPill(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILL_RED = register(CONSUMABLE_TAB, "pill_red",
            () -> new ItemPill(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RADX = register(CONSUMABLE_TAB, "radx",
            () -> new ItemPill(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SIOX = register(CONSUMABLE_TAB, "siox",
            () -> new ItemPill(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILL_HERBAL = register(CONSUMABLE_TAB, "pill_herbal",
            () -> new ItemPill(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> XANAX = register(CONSUMABLE_TAB, "xanax",
            () -> new ItemPill(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CHOCOLATE = register(CONSUMABLE_TAB, "chocolate",
            () -> new ItemPill(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FMN = register(CONSUMABLE_TAB, "fmn",
            () -> new ItemPill(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FIVE_HTP = register(CONSUMABLE_TAB, "five_htp",
            () -> new ItemPill(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GEIGER_COUNTER = register(CONSUMABLE_TAB, "geiger_counter",
            () -> new ItemGeigerCounter(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MED_BAG = register(CONSUMABLE_TAB, "med_bag",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RADAWAY = register(CONSUMABLE_TAB, "radaway",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RADAWAY_STRONG = register(CONSUMABLE_TAB, "radaway_strong",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RADAWAY_FLUSH = register(CONSUMABLE_TAB, "radaway_flush",
            () -> new ItemSyringe(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLE2_EMPTY = register(CONSUMABLE_TAB, "bottle2_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GAS_MASK_FILTER = register(CONSUMABLE_TAB, "gas_mask_filter",
            () -> new ItemFilter(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GAS_MASK_FILTER_MONO = register(CONSUMABLE_TAB, "gas_mask_filter_mono",
            () -> new ItemFilter(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GAS_MASK_FILTER_COMBO = register(CONSUMABLE_TAB, "gas_mask_filter_combo",
            () -> new ItemFilter(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GAS_MASK_FILTER_RAG = register(CONSUMABLE_TAB, "gas_mask_filter_rag",
            () -> new ItemFilter(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GAS_MASK_FILTER_PISS = register(CONSUMABLE_TAB, "gas_mask_filter_piss",
            () -> new ItemFilter(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GUN_KIT_1 = register(CONSUMABLE_TAB, "gun_kit_1",
            () -> new ItemRepairKit(10), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GUN_KIT_2 = register(CONSUMABLE_TAB, "gun_kit_2",
            () -> new ItemRepairKit(100), ItemModelType.GENERATED);

    // Книги-гайды: в 1.7.10 это был один предмет с разными meta, теперь — отдельные
    // предметы над общим ItemGuideBook. book_guide остаётся стартовой книгой.
    public static final RegistryObject<Item> BOOK_GUIDE = register(CONSUMABLE_TAB, "book_guide",
            ItemGuideBooks.Starter::new, ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOOK_LORE =
            register(CONSUMABLE_TAB,"book_lore", () -> new ItemBookLore(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOOK_OF_ = register(CONSUMABLE_TAB, "book_of_",
            () -> new ItemBook(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RAG = register(CONSUMABLE_TAB, "rag",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HAZMAT_CLOTH = register(CONSUMABLE_TAB, "fabric_hazmat",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HAZMAT_CLOTH_RED = register(CONSUMABLE_TAB, "fabric_hazmat2",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HAZMAT_CLOTH_GREY = register(CONSUMABLE_TAB, "fabric_hazmat3",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ASBESTOS_CLOTH = register(CONSUMABLE_TAB, "asbestos_cloth",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NOTHING = register(WEAPON_TAB, "nothing",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FLUID_ICON = register("fluid_icon",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> AMMO_BAG_INFINITE = register(WEAPON_TAB, "ammo_bag_infinite",
            () -> new ItemAmmoBag(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CONTAINMENT_BOX = register(CONSUMABLE_TAB, "containment_box",
            ItemContainmentBox::new, ItemModelType.GENERATED);

    public static final RegistryObject<Item> CASING_BAG = register(WEAPON_TAB, "casing_bag",
            () -> new ItemCasingBag(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> AMMO_BAG = register(WEAPON_TAB, "ammo_bag",
            () -> new ItemAmmoBag(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRATE_SUPPLIES_ITEM = register(BLOCK_TAB, "block_supply_crate",
            () -> new SupplyCrateItem(ModBlocks.CRATE_SUPPLIES.get(), new Item.Properties()));

    public static final RegistryObject<Item> CRATE_WEAPONS_ITEM = register(BLOCK_TAB, "block_weapon_crate",
            () -> new SupplyCrateItem(ModBlocks.CRATE_WEAPONS.get(), new Item.Properties()));

    public static final RegistryObject<Item> COIL_COPPER = register(PARTS_TAB, "coil_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIL_GOLD = register(PARTS_TAB, "coil_gold",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIL_TUNGSTEN = register(PARTS_TAB, "coil_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIL_ADVANCED_ALLOY = register(PARTS_TAB, "coil_advanced_alloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIL_MAGNETIZED_TUNGSTEN = register(PARTS_TAB, "coil_magnetized_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIL_COPPER_TORUS = register(PARTS_TAB, "coil_copper_torus",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIL_GOLD_TORUS = register(PARTS_TAB, "coil_gold_torus",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIL_ADVANCED_ALLOY_TORUS = register(PARTS_TAB, "coil_advanced_alloy_torus",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIL_MAGNETIZED_TUNGSTEN_TORUS = register(PARTS_TAB, "coil_magnetized_tungsten_torus",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIN_CREEPER = register(PARTS_TAB, "coin_creeper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIN_MASKMAN = register(PARTS_TAB, "coin_maskman",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIN_WORM = register(PARTS_TAB, "coin_worm",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIN_UFO = register(PARTS_TAB, "coin_ufo",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIN_RADIATION = register(PARTS_TAB, "coin_radiation",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> COIN_TOKEN = register(PARTS_TAB, "coin_token",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_ANTIMATTER = register(PARTS_TAB, "pellet_antimatter",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FLAME_PONY = register(PARTS_TAB, "flame_pony",
            () -> new ItemFlamePonyPainting(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> FLAME_CONSPIRACY = register(PARTS_TAB, "flame_conspiracy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> FLAME_POLITICS = register(PARTS_TAB, "flame_politics",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> FLAME_OPINION = register(PARTS_TAB, "flame_opinion",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> TOOTHPICKS = register(PARTS_TAB, "toothpicks",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MAN_CORE = register(PARTS_TAB, "man_core",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STICK_DYNAMITE = register(WEAPON_TAB, "weapon/grenade/stick_dynamite",
            () -> new ItemGrenade(new Item.Properties(), 3), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_SHELL = register(PARTS_TAB, "grenade_shell",
            () -> new ItemEnumMulti<>(new Item.Properties(), ItemGrenadeUniversal.Shell.class, true),
            ItemModelType.ENUM_ITEM, ItemGrenadeUniversal.Shell.class);
    public static final RegistryObject<Item> GRENADE_FILLING = register(PARTS_TAB, "grenade_filling",
            () -> new ItemEnumMulti<>(new Item.Properties(), ItemGrenadeUniversal.Filling.class, true),
            ItemModelType.ENUM_ITEM, ItemGrenadeUniversal.Filling.class);
    public static final RegistryObject<Item> GRENADE_FUZE = register(PARTS_TAB, "grenade_fuze",
            () -> new ItemEnumMulti<>(new Item.Properties(), ItemGrenadeUniversal.Fuze.class, true),
            ItemModelType.ENUM_ITEM, ItemGrenadeUniversal.Fuze.class);
    public static final RegistryObject<Item> GRENADE_EXTRA = register(PARTS_TAB, "grenade_extra",
            () -> new ItemEnumMulti<>(new Item.Properties(), ItemGrenadeUniversal.Extra.class, true),
            ItemModelType.ENUM_ITEM, ItemGrenadeUniversal.Extra.class);
    public static final RegistryObject<Item> GRENADE_UNIVERSAL = register(WEAPON_TAB, "grenade_universal",
            () -> new ItemGrenadeUniversal(new Item.Properties().stacksTo(4)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GRENADE_GENERIC = register("weapon/grenade/grenade_generic",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_STRONG = register("weapon/grenade/grenade_strong",
            () -> new ItemGrenade(new Item.Properties(), 5), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_FRAG = register("weapon/grenade/grenade_frag",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_FIRE = register("weapon/grenade/grenade_fire",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_SHRAPNEL = register("weapon/grenade/grenade_shrapnel",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_CLUSTER = register("weapon/grenade/grenade_cluster",
            () -> new ItemGrenade(new Item.Properties(), 5), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_FLARE = register("weapon/grenade/grenade_flare",
            () -> new ItemGrenade(new Item.Properties(), 0), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_ELECTRIC = register("weapon/grenade/grenade_electric",
            () -> new ItemGrenade(new Item.Properties(), 5), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_POISON = register("weapon/grenade/grenade_poison",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_GAS = register("weapon/grenade/grenade_gas",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_PULSE = register("weapon/grenade/grenade_pulse",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_PLASMA = register("weapon/grenade/grenade_plasma",
            () -> new ItemGrenade(new Item.Properties(), 5), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_TAU = register("weapon/grenade/grenade_tau",
            () -> new ItemGrenade(new Item.Properties(), 5), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_SCHRABIDIUM = register("weapon/grenade/grenade_schrabidium",
            () -> new ItemGrenade(new Item.Properties(), 7), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_LEMON = register("weapon/grenade/grenade_lemon",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_GASCAN = register("weapon/grenade/grenade_gascan",
            () -> new ItemGrenade(new Item.Properties(), -1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_MK2 = register("weapon/grenade/grenade_mk2",
            () -> new ItemGrenade(new Item.Properties(), 5), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_ASCHRAB = register("weapon/grenade/grenade_aschrab",
            () -> new ItemGrenade(new Item.Properties(), -1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_NUKE = register("weapon/grenade/grenade_nuke",
            () -> new ItemGrenade(new Item.Properties(), -1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_NUCLEAR = register("weapon/grenade/grenade_nuclear",
            () -> new ItemGrenade(new Item.Properties(), 7), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_ZOMG = register("weapon/grenade/grenade_zomg",
            () -> new ItemGrenade(new Item.Properties(), 7), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_BLACK_HOLE = register("weapon/grenade/grenade_black_hole",
            () -> new ItemGrenade(new Item.Properties(), 7), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_CLOUD = register("weapon/grenade/grenade_cloud",
            () -> new ItemGrenade(new Item.Properties(), -1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_PINK_CLOUD = register("weapon/grenade/grenade_pink_cloud",
            () -> new ItemGrenade(new Item.Properties(), -1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_GENERIC = register("weapon/grenade/grenade_if_generic",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_HE = register("weapon/grenade/grenade_if_he",
            () -> new ItemGrenade(new Item.Properties(), 5), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_BOUNCY = register("weapon/grenade/grenade_if_bouncy",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_STICKY = register("weapon/grenade/grenade_if_sticky",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_IMPACT = register("weapon/grenade/grenade_if_impact",
            () -> new ItemGrenade(new Item.Properties(), -1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_INCENDIARY = register("weapon/grenade/grenade_if_incendiary",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_TOXIC = register("weapon/grenade/grenade_if_toxic",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_CONCUSSION = register("weapon/grenade/grenade_if_concussion",
            () -> new ItemGrenade(new Item.Properties(), 4), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_BRIMSTONE = register("weapon/grenade/grenade_if_brimstone",
            () -> new ItemGrenade(new Item.Properties(), 5), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_MYSTERY = register("weapon/grenade/grenade_if_mystery",
            () -> new ItemGrenade(new Item.Properties(), 5), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_SPARK = register("weapon/grenade/grenade_if_spark",
            () -> new ItemGrenade(new Item.Properties(), 7), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_HOPWIRE = register("weapon/grenade/grenade_if_hopwire",
            () -> new ItemGrenade(new Item.Properties(), 7), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_IF_NULL = register("weapon/grenade/grenade_if_null",
            () -> new ItemGrenade(new Item.Properties(), 7), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_SMART = register("weapon/grenade/grenade_smart",
            () -> new ItemGrenade(new Item.Properties(), -1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_MIRV = register("weapon/grenade/grenade_mirv",
            () -> new ItemGrenade(new Item.Properties(), 1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_BREACH = register("weapon/grenade/grenade_breach",
            () -> new ItemGrenade(new Item.Properties(), -1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_BURST = register("weapon/grenade/grenade_burst",
            () -> new ItemGrenade(new Item.Properties(), 1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);
    public static final RegistryObject<Item> GRENADE_KYIV = register("grenade_kyiv",
            () -> new ItemGrenade(new Item.Properties(), -1),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> NUCLEAR_WASTE_PEARL = register(PARTS_TAB, "nuclear_waste_pearl",
            () -> new ItemGrenade(new Item.Properties(), -1), ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);

    public static final RegistryObject<Item> TRINITITE = register("trinitite",
            () -> new ItemNuclearWaste(new Item.Properties().stacksTo(64)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FRAGMENT_METEORITE = register(PARTS_TAB, "fragment_meteorite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FRAGMENT_COLTAN = register(PARTS_TAB, "fragment_coltan",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FRAGMENT_COBALT = register(PARTS_TAB, "fragment_cobalt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FRAGMENT_NEODYMIUM = register(PARTS_TAB, "fragment_neodymium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FRAGMENT_NIOBIUM = register(PARTS_TAB, "fragment_niobium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FRAGMENT_CERIUM = register(PARTS_TAB, "fragment_cerium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FRAGMENT_LANTHANIUM = register(PARTS_TAB, "fragment_lanthanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FRAGMENT_ACTINIUM = register(PARTS_TAB, "fragment_actinium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FRAGMENT_BORON = register(PARTS_TAB, "fragment_boron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CHUNK_ORE_MALACHITE = register(PARTS_TAB, "chunk_ore_malachite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CHUNK_ORE_CRYOLITE = register(PARTS_TAB, "chunk_ore_cryolite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CHUNK_ORE_MOONSTONE = register(PARTS_TAB, "chunk_ore_moonstone",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CHUNK_ORE_ILMENITE = register(PARTS_TAB, "chunk_ore_ilmenite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FALLOUT = register(PARTS_TAB, "fallout",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> REACHER = register(CONTROL_TAB, "reacher",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GEM_VOLCANIC = register(PARTS_TAB, "gem_volcanic",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BURNT_BARK = register(PARTS_TAB, "burnt_bark",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GEM_RAD = register(PARTS_TAB, "gem_rad",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLOWTORCH = register(PARTS_TAB, "blowtorch",
            () -> new ItemBlowtorch(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ACETYLENE_TORCH = register(PARTS_TAB, "acetylene_torch",
            () -> new ItemBlowtorch(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FLUID_BARREL_INFINITE = register(PARTS_TAB, "fluid_barrel_infinite",
            () -> new ItemInfiniteFluid(new Item.Properties(), null, 1_000_000_000), ItemModelType.GENERATED);
    public static final RegistryObject<Item> INF_WATER_MK2 = register(PARTS_TAB, "inf_water_mk2",
            () -> new ItemInfiniteFluid(new Item.Properties(), null, 500), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PIPE_ANCHOR_PNEUMATIC = register(MACHINE_TAB, "storage/pipe_anchor_pneumatic",
            () -> new com.hbm.items.machine.ItemPipeAnchor(ModBlocks.PIPE_ANCHOR_PNEUMATIC.get(), new Item.Properties()));

    public static final RegistryObject<Item> PNEUMATIC_TUBE = register(MACHINE_TAB, "storage/pneumatic_tube",
            () -> new BlockItem(ModBlocks.PNEUMATIC_TUBE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PNEUMATIC_TUBE_PAINTABLE = register(MACHINE_TAB, "storage/pneumatic_tube_paintable",
            () -> new BlockItem(ModBlocks.PNEUMATIC_TUBE_PAINTABLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PNEUMATIC_STORAGE_ACCESS = register(MACHINE_TAB, "storage/pneumatic_storage_access",
            () -> new BlockItem(ModBlocks.PNEUMATIC_STORAGE_ACCESS.get(), new Item.Properties()));

    public static final RegistryObject<Item> PNEUMATIC_STORAGE_IMPORTER = register(MACHINE_TAB, "storage/pneumatic_storage_importer",
            () -> new BlockItem(ModBlocks.PNEUMATIC_STORAGE_IMPORTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> PNEUMATIC_STORAGE_EXPORTER = register(MACHINE_TAB, "storage/pneumatic_storage_exporter",
            () -> new BlockItem(ModBlocks.PNEUMATIC_STORAGE_EXPORTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> PNEUMATIC_STORAGE_MONO = register(MACHINE_TAB, "storage/pneumatic_storage_mono",
            () -> new BlockItem(ModBlocks.PNEUMATIC_STORAGE_MONO.get(), new Item.Properties()));

    public static final RegistryObject<Item> PNEUMATIC_STORAGE_CLUTTER = register(MACHINE_TAB, "storage/pneumatic_storage_clutter",
            () -> new BlockItem(ModBlocks.PNEUMATIC_STORAGE_CLUTTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> FLUID_DUCT = register(MACHINE_TAB, "storage/fluid_duct",
            () -> new ItemFluidDuct(ModBlocks.FLUID_DUCT.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLUID_DUCT_SILVER = register(MACHINE_TAB, "storage/fluid_duct_silver",
            () -> new ItemFluidDuct(ModBlocks.FLUID_DUCT_SILVER.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLUID_DUCT_COLORED = register(MACHINE_TAB, "storage/fluid_duct_colored",
            () -> new ItemFluidDuct(ModBlocks.FLUID_DUCT_COLORED.get(), new Item.Properties()));

    public static final RegistryObject<Item> FLUID_DUCT_BOX_SILVER = register(MACHINE_TAB, "storage/fluid_duct_box_silver",
            () -> new ItemFluidDuctBox(ModBlocks.FLUID_DUCT_BOX_SILVER.get(), new Item.Properties()),
            ItemModelType.NONE,
            "storage/fluid_duct_box_silver_end");

    public static final RegistryObject<Item> FLUID_DUCT_BOX_COPPER = register(MACHINE_TAB, "storage/fluid_duct_box_copper",
            () -> new ItemFluidDuctBox(ModBlocks.FLUID_DUCT_BOX_COPPER.get(), new Item.Properties()),
            ItemModelType.NONE,
            "storage/fluid_duct_box_copper_end");

    public static final RegistryObject<Item> FLUID_DUCT_BOX_WHITE = register(MACHINE_TAB, "storage/fluid_duct_box_white",
            () -> new ItemFluidDuctBox(ModBlocks.FLUID_DUCT_BOX_WHITE.get(), new Item.Properties()),
            ItemModelType.NONE,
            "storage/fluid_duct_box_white_end");

    public static final RegistryObject<Item> FLUID_DUCT_EXHAUST = register(MACHINE_TAB, "storage/fluid_duct_exhaust",
            () -> new ItemFluidDuctBox(ModBlocks.FLUID_DUCT_EXHAUST.get(), new Item.Properties()),
            ItemModelType.NONE,
            "storage/fluid_duct_exhaust_end");

    public static final RegistryObject<Item> FLUID_DUCT_GAUGE = register(MACHINE_TAB, "fluid_duct_gauge",
            () -> new BlockItem(ModBlocks.FLUID_DUCT_GAUGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> UPGRADE_TEMPLATE = register(CONTROL_TAB, "upgrade/upgrade_template",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_STORAGE = register(CONTROL_TAB, "upgrade/upgrade_storage",
            () -> new ItemMachineUpgrade(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "upgrade_storage");

    public static final RegistryObject<Item> UPGRADE_SPEED_1 = register(CONTROL_TAB, "upgrade/upgrade_speed_1",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.SPEED, 1), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_SPEED_2 = register(CONTROL_TAB, "upgrade/upgrade_speed_2",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.SPEED, 2), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_SPEED_3 = register(CONTROL_TAB, "upgrade/upgrade_speed_3",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.SPEED, 3), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_EFFECT_1 = register(CONTROL_TAB, "upgrade/upgrade_effect_1",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.EFFECT, 1), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_EFFECT_2 = register(CONTROL_TAB, "upgrade/upgrade_effect_2",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.EFFECT, 2), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_EFFECT_3 = register(CONTROL_TAB, "upgrade/upgrade_effect_3",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.EFFECT, 3), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_POWER_1 = register(CONTROL_TAB, "upgrade/upgrade_power_1",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.POWER, 1), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_POWER_2 = register(CONTROL_TAB, "upgrade/upgrade_power_2",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.POWER, 2), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_POWER_3 = register(CONTROL_TAB, "upgrade/upgrade_power_3",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.POWER, 3), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_FORTUNE_1 = register(CONTROL_TAB, "upgrade/upgrade_fortune_1",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.FORTUNE, 1), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_FORTUNE_2 = register(CONTROL_TAB, "upgrade/upgrade_fortune_2",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.FORTUNE, 2), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_FORTUNE_3 = register(CONTROL_TAB, "upgrade/upgrade_fortune_3",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.FORTUNE, 3), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_AFTERBURN_1 = register(CONTROL_TAB, "upgrade/upgrade_afterburn_1",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.AFTERBURN, 1), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_AFTERBURN_2 = register(CONTROL_TAB, "upgrade/upgrade_afterburn_2",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.AFTERBURN, 2), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_AFTERBURN_3 = register(CONTROL_TAB, "upgrade/upgrade_afterburn_3",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.AFTERBURN, 3), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_OVERDRIVE_1 = register(CONTROL_TAB, "upgrade/upgrade_overdrive_1",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.OVERDRIVE, 1), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_OVERDRIVE_2 = register(CONTROL_TAB, "upgrade/upgrade_overdrive_2",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.OVERDRIVE, 2), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_OVERDRIVE_3 = register(CONTROL_TAB, "upgrade/upgrade_overdrive_3",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_EJECTOR_1 = register(CONTROL_TAB, "upgrade/upgrade_ejector_1",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.SPECIAL, 1), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_EJECTOR_2 = register(CONTROL_TAB, "upgrade/upgrade_ejector_2",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.SPECIAL, 2), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_EJECTOR_3 = register(CONTROL_TAB, "upgrade/upgrade_ejector_3",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.SPECIAL, 3), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_STACK_1 = register(CONTROL_TAB, "upgrade/upgrade_stack_1",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.SPECIAL, 1), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_STACK_2 = register(CONTROL_TAB, "upgrade/upgrade_stack_2",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.SPECIAL, 2), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_STACK_3 = register(CONTROL_TAB, "upgrade/upgrade_stack_3",
            () -> new ItemMachineUpgrade(new Item.Properties(), ItemMachineUpgrade.UpgradeType.SPECIAL, 3), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_RADIUS = register(CONTROL_TAB, "upgrade/upgrade_radius",
            () -> new ItemMachineUpgrade(new Item.Properties().stacksTo(16)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_HEALTH = register(CONTROL_TAB, "upgrade/upgrade_health",
            () -> new ItemMachineUpgrade(new Item.Properties().stacksTo(16)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_SMELTER = register(CONTROL_TAB, "upgrade/upgrade_smelter",
            () -> new ItemMachineUpgrade(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_SHREDDER = register(CONTROL_TAB, "upgrade/upgrade_shredder",
            () -> new ItemMachineUpgrade(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_CENTRIFUGE = register(CONTROL_TAB, "upgrade/upgrade_centrifuge",
            () -> new ItemMachineUpgrade(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_CRYSTALLIZER = register(CONTROL_TAB, "upgrade/upgrade_crystallizer",
            () -> new ItemMachineUpgrade(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_NULLIFIER = register(CONTROL_TAB, "upgrade/upgrade_nullifier",
            () -> new ItemMachineUpgrade(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_SCREM = register(CONTROL_TAB, "upgrade/upgrade_screm",
            () -> new ItemMachineUpgrade(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_GC_SPEED = register(CONTROL_TAB, "upgrade/upgrade_gc_speed",
            () -> new ItemMachineUpgrade(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_5G = register(CONTROL_TAB, "upgrade/upgrade_5g",
            () -> new ItemMachineUpgrade(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> UPGRADE_MUFFLER = register(CONTROL_TAB, "upgrade/upgrade_muffler",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SOLID_FUEL = register(PARTS_TAB, "solid_fuel",
            () -> new FuelItem(new Item.Properties(), 3200), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SOLID_FUEL_PRESTO = register(PARTS_TAB, "solid_fuel_presto",
            () -> new FuelItem(new Item.Properties(), 8000), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SOLID_FUEL_PRESTO_TRIPLET = register(PARTS_TAB, "solid_fuel_presto_triplet",
            () -> new FuelItem(new Item.Properties(), 40000), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SOLID_FUEL_BF = register(PARTS_TAB, "solid_fuel_bf",
            () -> new FuelItem(new Item.Properties(), 32000), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SOLID_FUEL_PRESTO_BF = register(PARTS_TAB, "solid_fuel_presto_bf",
            () -> new FuelItem(new Item.Properties(), 80000), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SOLID_FUEL_PRESTO_TRIPLET_BF = register(PARTS_TAB, "solid_fuel_presto_triplet_bf",
            () -> new FuelItem(new Item.Properties(), 400000), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROCKET_FUEL = register(PARTS_TAB, "rocket_fuel",
            () -> new FuelItem(new Item.Properties(), 6400), ItemModelType.GENERATED);

    public static final RegistryObject<Item> DUST = register(PARTS_TAB, "powder_dust",
            () -> new FuelItem(new Item.Properties(), 25), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MACHINE_ASHPIT = register(MACHINE_TAB, "machines/machine_ashpit",
            () -> new AshpitItem(ModBlocks.MACHINE_ASHPIT.get(), new Item.Properties()));

    public static final RegistryObject<Item> HEATER_FIREBOX = register(MACHINE_TAB, "machines/heater_firebox",
            () -> new HeaterFireboxItem(ModBlocks.HEATER_FIREBOX.get(), new Item.Properties()));

    public static final RegistryObject<Item> HEATER_OVEN = register(MACHINE_TAB, "machines/heater_oven",
            () -> new HeaterOvenItem(ModBlocks.HEATER_OVEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> HEATER_OILBURNER = register(MACHINE_TAB, "machines/heater_oilburner",
            () -> new HeaterOilburnerItem(ModBlocks.HEATER_OILBURNER.get(), new Item.Properties()));
    public static final RegistryObject<Item> HEATER_HEATEX = register(MACHINE_TAB, "machines/heater_heatex",
            () -> new HeaterHeatexItem(ModBlocks.HEATER_HEATEX.get(), new Item.Properties()));

    public static final RegistryObject<Item> SCREWDRIVER = register(CONTROL_TAB, "tools/screwdriver",
            () -> new ItemTooling(IToolable.ToolType.SCREWDRIVER, 100), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SCREWDRIVER_DESH = register(CONTROL_TAB, "tools/screwdriver_desh",
            () -> new ItemTooling(IToolable.ToolType.SCREWDRIVER, 0), ItemModelType.GENERATED);

    public static final RegistryObject<Item> TANK_STEEL = register(PARTS_TAB, "tank_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MOTOR = register(PARTS_TAB, "motor",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MOTOR_DESH = register(PARTS_TAB, "motor_desh",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MOTOR_BISMUTH = register(PARTS_TAB, "motor_bismuth",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PIPE_COPPER = register(PARTS_TAB, "pipe_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PIPE_IRON = register(PARTS_TAB, "pipe_iron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PIPE_ALUMINIUM = register(PARTS_TAB, "pipe_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PIPE_LEAD = register(PARTS_TAB, "pipe_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PIPE_STEEL = register(PARTS_TAB, "pipe_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PIPE_DURA_STEEL = register(PARTS_TAB, "pipe_dura_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PIPE_RUBBER = register(PARTS_TAB, "pipe_rubber",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SHELL_COPPER = register(PARTS_TAB, "shell_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SHELL_ALUMINIUM = register(PARTS_TAB, "shell_aluminium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SHELL_TITANIUM = register(PARTS_TAB, "shell_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SHELL_STEEL = register(PARTS_TAB, "shell_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SHELL_WEAPON_STEEL = register(PARTS_TAB, "shell_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SHELL_SATURNITE = register(PARTS_TAB, "shell_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_GOLD = register(PARTS_TAB, "wire_dense_gold",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_SCHRABIDIUM = register(PARTS_TAB, "wire_dense_schrabidium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_SCHRABIDATE = register(PARTS_TAB, "wire_dense_schrabidate",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_TITANIUM = register(PARTS_TAB, "wire_dense_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_COPPER = register(PARTS_TAB, "wire_dense_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_TUNGSTEN = register(PARTS_TAB, "wire_dense_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_NEODYMIUM = register(PARTS_TAB, "wire_dense_neodymium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_NIOBIUM = register(PARTS_TAB, "wire_dense_niobium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_RED_COPPER = register(PARTS_TAB, "wire_dense_red_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_ADVANCED_ALLOY = register(PARTS_TAB, "wire_dense_advanced_alloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_STARMETAL = register(PARTS_TAB, "wire_dense_starmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_BSCCO = register(PARTS_TAB, "wire_dense_bscco",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_MAGTUNG = register(PARTS_TAB, "wire_dense_magnetized_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRE_DENSE_DNT = register(PARTS_TAB, "wire_dense_dnt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FURNACE_STEEL = register(MACHINE_TAB, "machines/furnace_steel",
            () -> new FurnaceSteelItem(ModBlocks.FURNACE_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> FURNACE_IRON = register(MACHINE_TAB, "machines/furnace_iron",
            () -> new FurnaceIronItem(ModBlocks.FURNACE_IRON.get(), new Item.Properties()));
    public static final RegistryObject<Item> FURNACE_COMBINATION = register(MACHINE_TAB, "machines/furnace_combination",
            () -> new FurnaceCombinationItem(ModBlocks.FURNACE_COMBINATION.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_SAWMILL = register(MACHINE_TAB, "machines/sawmill",
            () -> new SawmillItem(ModBlocks.MACHINE_SAWMILL.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_HEAT_BOILER = register(MACHINE_TAB, "machines/heat_boiler",
            () -> new BoilerItem(ModBlocks.MACHINE_HEAT_BOILER.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_INDUSTRIAL_BOILER = register(MACHINE_TAB, "machines/industrial_boiler",
            () -> new IndustrialBoilerItem(ModBlocks.MACHINE_INDUSTRIAL_BOILER.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_THRESHER = register(MACHINE_TAB, "machines/thresher",
            () -> new ThresherItem(ModBlocks.MACHINE_THRESHER.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_AUTOSAW = register(MACHINE_TAB, "machines/autosaw",
            () -> new AutosawItem(ModBlocks.MACHINE_AUTOSAW.get(), new Item.Properties()));

    public static final RegistryObject<Item> OIL_TAR_CRUDE = register(PARTS_TAB,"oil_tar_crude",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> OIL_TAR_CRACK = register(PARTS_TAB,"oil_tar_crack",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> OIL_TAR_COAL = register(PARTS_TAB,"oil_tar_coal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> OIL_TAR_WOOD = register(PARTS_TAB,"oil_tar_wood",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> OIL_TAR_WAX = register(PARTS_TAB,"oil_tar_wax",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> OIL_TAR_PARAFFIN = register(PARTS_TAB,"oil_tar_paraffin",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GEM_SODALITE = register(PARTS_TAB, "gem_sodalite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAWBLADE = register(PARTS_TAB, "sawblade",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BETA = register(PARTS_TAB, "beta",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> DETONATOR_DEADMAN = register(PARTS_TAB, "detonator_deadman",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> DETONATOR_DE = register(PARTS_TAB, "detonator_de",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CELL_ANTIMATTER = register(PARTS_TAB, "cell_antimatter",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CELL_ANTI_SCHRABIDIUM = register(PARTS_TAB, "cell_antischrabidium",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CELL_EMPTY = register(PARTS_TAB, "cell_empty",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SINGULARITY = register(PARTS_TAB, "singularity",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SINGULARITY_COUNTER_RESONANT = register(PARTS_TAB, "singularity_counter_resonant",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SINGULARITY_SUPER_HEATED = register(PARTS_TAB, "singularity_super_heated",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLACK_HOLE = register(PARTS_TAB, "black_hole",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SINGULARITY_SPARK = register(PARTS_TAB, "singularity_spark",
            () -> new ItemDrop(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CUSTOM_TNT = register(PARTS_TAB, "custom_tnt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CUSTOM_NUKE = register(PARTS_TAB, "custom_nuke",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CELL_DEUTERIUM = register(PARTS_TAB, "cell_deuterium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CELL_TRITIUM = register(PARTS_TAB, "cell_tritium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CELL_UF6 = register(PARTS_TAB, "cell_uf6",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CELL_PUF6 = register(PARTS_TAB, "cell_puf6",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LITHIUM = register(PARTS_TAB, "lithium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> TRITIUM_DEUTERIUM_CAKE = register(PARTS_TAB, "tritium_deuterium_cake",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CUSTOM_HYDRO = register(PARTS_TAB, "custom_hydro",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CUSTOM_AMAT = register(PARTS_TAB, "custom_amat",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> EGG_BALEFIRE_SHARD = register(PARTS_TAB, "egg_balefire_shard",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> EGG_BALEFIRE = register(PARTS_TAB, "egg_balefire",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CUSTOM_DIRTY = register(PARTS_TAB, "custom_dirty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CELL_SAS3 = register(PARTS_TAB, "cell_sas3",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CUSTOM_SCHRAB = register(PARTS_TAB, "custom_schrab",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUCLEAR_WASTE = register(PARTS_TAB, "nuclear_waste",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CUSTOM_FALL = register(PARTS_TAB, "custom_fall",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GEM_ALEXANDRITE = register(PARTS_TAB, "gem_alexandrite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> OIL_DETECTOR = register(CONTROL_TAB, "oil_detector",
            () -> new ItemOilDetector(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BROADCASTER_PC = register(MACHINE_TAB, "broadcaster_pc",
            () -> new BroadcasterItem(ModBlocks.BROADCASTER_PC.get(), new Item.Properties()));

    public static final RegistryObject<Item> RADIOREC = register(MACHINE_TAB, "radiorec",
            () -> new RadiorecItem(ModBlocks.RADIOREC.get(), new Item.Properties()));

    public static final RegistryObject<Item> RADIOBOX = register(MACHINE_TAB, "radiobox",
            () -> new RadiorecItem(ModBlocks.RADIOBOX.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_ARMOR_TABLE = register(MACHINE_TAB, "machines/machine_armor_table",
            () -> new BlockItem(ModBlocks.MACHINE_ARMOR_TABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_WEAPON_TABLE = register(MACHINE_TAB, "machines/machine_weapon_table",
            () -> new BlockItem(ModBlocks.MACHINE_WEAPON_TABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_DIESEL = register(MACHINE_TAB, "machines/machine_diesel",
            () -> new MachineDieselItem(ModBlocks.MACHINE_DIESEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_GAS_CENT = register(MACHINE_TAB, "machines/machine_gas_cent",
            () -> new MachineCentrifugeItem(ModBlocks.MACHINE_GAS_CENT.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_HEPHAESTUS = register(MACHINE_TAB, "machines/machine_hephaestus",
            () -> new OilMachineBlockItem(ModBlocks.MACHINE_HEPHAESTUS.get(), new Item.Properties(), OilMachineBlockItem.Type.HEPHAESTUS));
    public static final RegistryObject<Item> MACHINE_REFINERY = register(MACHINE_TAB, "machines/machine_refinery",
            () -> new OilMachineBlockItem(ModBlocks.MACHINE_REFINERY.get(), new Item.Properties(), OilMachineBlockItem.Type.REFINERY));
    public static final RegistryObject<Item> MACHINE_CATALYTIC_CRACKER = register(MACHINE_TAB, "machines/machine_catalytic_cracker",
            () -> new OilMachineBlockItem(ModBlocks.MACHINE_CATALYTIC_CRACKER.get(), new Item.Properties(), OilMachineBlockItem.Type.CATALYTIC_CRACKER));
    public static final RegistryObject<Item> MACHINE_PUMPJACK = register(MACHINE_TAB, "machines/machine_pumpjack",
            () -> new OilMachineBlockItem(ModBlocks.MACHINE_PUMPJACK.get(), new Item.Properties(), OilMachineBlockItem.Type.PUMPJACK));
    public static final RegistryObject<Item> MACHINE_OIL_WELL = register(MACHINE_TAB, "machines/machine_oil_well",
            () -> new OilMachineBlockItem(ModBlocks.MACHINE_OIL_WELL.get(), new Item.Properties(), OilMachineBlockItem.Type.OIL_WELL));
    public static final RegistryObject<Item> MACHINE_VACUUM_DISTILL = register(MACHINE_TAB, "machines/machine_vacuum_distill",
            () -> new OilMachineBlockItem(ModBlocks.MACHINE_VACUUM_DISTILL.get(), new Item.Properties(), OilMachineBlockItem.Type.VACUUM_DISTILL));
    public static final RegistryObject<Item> MACHINE_HYDROTREATER = register(MACHINE_TAB, "machines/machine_hydrotreater",
            () -> new OilMachineBlockItem(ModBlocks.MACHINE_HYDROTREATER.get(), new Item.Properties(), OilMachineBlockItem.Type.HYDROTREATER));
    public static final RegistryObject<Item> MACHINE_CATALYTIC_REFORMER = register(MACHINE_TAB, "machines/machine_catalytic_reformer",
            () -> new OilMachineBlockItem(ModBlocks.MACHINE_CATALYTIC_REFORMER.get(), new Item.Properties(), OilMachineBlockItem.Type.CATALYTIC_REFORMER));
    public static final RegistryObject<Item> MACHINE_ELECTROLYSER = register(MACHINE_TAB, "machines/machine_electrolyser",
            () -> new com.hbm.items.machine.ItemMachineElectrolyser(ModBlocks.MACHINE_ELECTROLYSER.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_ARC_FURNACE_LARGE = register(MACHINE_TAB, "machines/machine_arc_furnace",
            () -> new com.hbm.items.machine.ItemMachineArcFurnace(ModBlocks.MACHINE_ARC_FURNACE_LARGE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_PYRO_OVEN = register(MACHINE_TAB, "machines/machine_pyro_oven",
            () -> new com.hbm.items.machine.ItemMachinePyroOven(ModBlocks.MACHINE_PYRO_OVEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_EXCAVATOR = register(MACHINE_TAB, "machines/machine_excavator",
            () -> new ItemExcavator(ModBlocks.MACHINE_EXCAVATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_ORE_SLOPPER = register(MACHINE_TAB, "machines/machine_ore_slopper",
            () -> new com.hbm.items.machine.MachineOreSlopperItem(ModBlocks.MACHINE_ORE_SLOPPER.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> MACHINE_CENTRIFUGE = register(MACHINE_TAB, "machines/machine_centrifuge",
            () -> new MachineCentrifugeItem(ModBlocks.MACHINE_CENTRIFUGE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_COMPRESSOR = register(MACHINE_TAB, "machines/machine_compressor",
            () -> new OilMachineBlockItem(ModBlocks.MACHINE_COMPRESSOR.get(), new Item.Properties(), OilMachineBlockItem.Type.COMPRESSOR));
    public static final RegistryObject<Item> PA_BEAMLINE = register(MACHINE_TAB, "machines/pa_beamline",
            () -> new com.hbm.items.machine.ParticleAcceleratorItem(ModBlocks.PA_BEAMLINE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PA_SOURCE = register(MACHINE_TAB, "machines/pa_source",
            () -> new com.hbm.items.machine.ParticleAcceleratorItem(ModBlocks.PA_SOURCE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PA_RFC = register(MACHINE_TAB, "machines/pa_rfc",
            () -> new com.hbm.items.machine.ParticleAcceleratorItem(ModBlocks.PA_RFC.get(), new Item.Properties()));

    public static final RegistryObject<Item> PA_QUADRUPOLE = register(MACHINE_TAB, "machines/pa_quadrupole",
            () -> new com.hbm.items.machine.ParticleAcceleratorItem(ModBlocks.PA_QUADRUPOLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PA_DIPOLE = register(MACHINE_TAB, "machines/pa_dipole",
            () -> new com.hbm.items.machine.ParticleAcceleratorItem(ModBlocks.PA_DIPOLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PA_DETECTOR = register(MACHINE_TAB, "machines/pa_detector",
            () -> new com.hbm.items.machine.ParticleAcceleratorItem(ModBlocks.PA_DETECTOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_CYCLOTRON = register(MACHINE_TAB, "machines/machine_cyclotron",
            () -> new MachineCyclotronItem(ModBlocks.MACHINE_CYCLOTRON.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_PRECASS = register(MACHINE_TAB, "machines/machine_precass",
            () -> new com.hbm.items.machine.MachinePrecAssItem(ModBlocks.MACHINE_PRECASS.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_ASSEMBLY_MACHINE = register(MACHINE_TAB, "machines/machine_assembly_machine",
            () -> new com.hbm.items.machine.MachineAssemblyMachineItem(ModBlocks.MACHINE_ASSEMBLY_MACHINE.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_ASSEMBLY_FACTORY = register(MACHINE_TAB, "machines/machine_assembly_factory",
            () -> new com.hbm.items.machine.MachineAssemblyFactoryItem(ModBlocks.MACHINE_ASSEMBLY_FACTORY.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_CHEMICAL_FACTORY = register(MACHINE_TAB, "machines/machine_chemical_factory",
            () -> new com.hbm.items.machine.MachineChemicalFactoryItem(ModBlocks.MACHINE_CHEMICAL_FACTORY.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_CHEMICAL_PLANT = register(MACHINE_TAB, "machines/machine_chemical_plant",
            () -> new com.hbm.items.machine.MachineChemicalPlantItem(ModBlocks.MACHINE_CHEMICAL_PLANT.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_CRYSTALLIZER = register(MACHINE_TAB, "machines/machine_crystallizer",
            () -> new MachineCrystallizerItem(ModBlocks.MACHINE_CRYSTALLIZER.get(), new Item.Properties()));
    public static final RegistryObject<Item> SPOTLIGHT_INCANDESCENT_ITEM = register(MACHINE_TAB, "spotlight_incandescent",
            () -> new ItemSpotlight(ModBlocks.SPOTLIGHT_INCANDESCENT.get(), new Item.Properties()));
    public static final RegistryObject<Item> SPOTLIGHT_INCANDESCENT_OFF_ITEM = register(MACHINE_TAB, "spotlight_incandescent_off",
            () -> new ItemSpotlight(ModBlocks.SPOTLIGHT_INCANDESCENT_OFF.get(), new Item.Properties()));
    public static final java.util.Map<net.minecraft.world.item.DyeColor, RegistryObject<Item>> COLORED_LAMP_ITEMS = registerColoredLampItems();

    private static java.util.Map<net.minecraft.world.item.DyeColor, RegistryObject<Item>> registerColoredLampItems() {
        // Не трогаем ModBlocks в статическом инициализаторе: иначе ModBlocks грузится
        // внутри ModItems и его лут-таблицы видят ещё не заполненные поля ModItems.
        // Реестр блоков читается лениво, при создании предмета.
        var items = new java.util.EnumMap<net.minecraft.world.item.DyeColor, RegistryObject<Item>>(net.minecraft.world.item.DyeColor.class);
        for (net.minecraft.world.item.DyeColor color : net.minecraft.world.item.DyeColor.values()) {
            items.put(color, register(MACHINE_TAB, "spotlight_incandescent_" + color.getName(),
                    () -> new ItemSpotlight(ModBlocks.COLORED_LAMPS.get(color).get(), new Item.Properties())));
        }
        return java.util.Collections.unmodifiableMap(items);
    }

    public static final RegistryObject<Item> SPOTLIGHT_FLUORO_ITEM = register(MACHINE_TAB, "spotlight_fluoro",
            () -> new ItemSpotlight(ModBlocks.SPOTLIGHT_FLUORO.get(), new Item.Properties()));
    public static final RegistryObject<Item> SPOTLIGHT_FLUORO_OFF_ITEM = register(MACHINE_TAB, "spotlight_fluoro_off",
            () -> new ItemSpotlight(ModBlocks.SPOTLIGHT_FLUORO_OFF.get(), new Item.Properties()));
    public static final RegistryObject<Item> SPOTLIGHT_HALOGEN_ITEM = register(MACHINE_TAB, "spotlight_halogen",
            () -> new ItemSpotlight(ModBlocks.SPOTLIGHT_HALOGEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> SPOTLIGHT_HALOGEN_OFF_ITEM = register(MACHINE_TAB, "spotlight_halogen_off",
            () -> new ItemSpotlight(ModBlocks.SPOTLIGHT_HALOGEN_OFF.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLOODLIGHT_ITEM = register(MACHINE_TAB, "floodlight",
            () -> new SimpleOBJItem(ModBlocks.FLOODLIGHT.get(), new Item.Properties()));
    public static final RegistryObject<Item> CARGO_CONTAINER = register(MACHINE_TAB, "storage/cargo_container",
            () -> new CargoContainerItem(ModBlocks.CARGO_CONTAINER.get(), new Item.Properties()));
    public static final RegistryObject<Item> PUMP_STEAM = register(MACHINE_TAB, "machines/pump_steam",
            () -> new MachinePumpItem(ModBlocks.PUMP_STEAM.get(), new Item.Properties()));
    public static final RegistryObject<Item> PUMP_ELECTRIC = register(MACHINE_TAB, "machines/pump_electric",
            () -> new MachinePumpItem(ModBlocks.PUMP_ELECTRIC.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_STIRLING_ITEM = register(MACHINE_TAB, "machines/machine_stirling",
            () -> new MachineStirlingItem(ModBlocks.MACHINE_STIRLING.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_STIRLING_STEEL_ITEM = register(MACHINE_TAB, "machines/machine_stirling_steel",
            () -> new MachineStirlingItem(ModBlocks.MACHINE_STIRLING_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_STIRLING_CREATIVE_ITEM = register(MACHINE_TAB, "machines/machine_stirling_creative",
            () -> new MachineStirlingItem(ModBlocks.MACHINE_STIRLING_CREATIVE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_STEAM_ENGINE_ITEM = register(MACHINE_TAB, "machines/machine_steam_engine",
            () -> new MachineSteamEngineItem(ModBlocks.MACHINE_STEAM_ENGINE.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_INDUSTRIAL_TURBINE_ITEM = register(MACHINE_TAB, "machines/machine_industrial_turbine",
            () -> new com.hbm.items.machine.MachineIndustrialTurbineItem(ModBlocks.MACHINE_INDUSTRIAL_TURBINE.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_TURBOFAN_ITEM = register(MACHINE_TAB, "machines/machine_turbofan",
            () -> new com.hbm.items.machine.MachineTurbofanItem(ModBlocks.MACHINE_TURBOFAN.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_STRAND_CASTER_ITEM = register(MACHINE_TAB, "machines/machine_strand_caster",
            () -> new com.hbm.items.machine.MachineStrandCasterItem(ModBlocks.MACHINE_STRAND_CASTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_RADGEN_ITEM = register(MACHINE_TAB, "machines/machine_radgen",
            () -> new com.hbm.items.machine.MachineRadGenItem(ModBlocks.MACHINE_RADGEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_FORCEFIELD_ITEM = register(MACHINE_TAB, "machines/machine_forcefield",
            () -> new com.hbm.items.machine.MachineForceFieldItem(ModBlocks.MACHINE_FORCEFIELD.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY, "machines/machine_forcefield_base");

    public static final RegistryObject<Item> MACHINE_RADAR_LARGE_ITEM = register(MACHINE_TAB, "machines/machine_radar_large",
            () -> new com.hbm.items.machine.MachineRadarLargeItem(ModBlocks.MACHINE_RADAR_LARGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> LAUNCH_PAD_LAMBDA = register(MACHINE_TAB, "machines/launch_pad_lambda",
            () -> new BlockItem(ModBlocks.LAUNCH_PAD_LAMBDA.get(), new Item.Properties()));

    public static final RegistryObject<Item> LAUNCH_PAD_SOYUZ = register(MACHINE_TAB, "machines/launch_pad_soyuz",
            () -> new BlockItem(ModBlocks.LAUNCH_PAD_SOYUZ.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_SATLINK_ITEM = register(MACHINE_TAB, "machines/machine_satlink",
            () -> new com.hbm.items.machine.MachineSatLinkItem(ModBlocks.MACHINE_SATLINK.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_LARGE_TURBINE_ITEM = register(MACHINE_TAB, "machines/machine_large_turbine",
            () -> new com.hbm.items.machine.MachineLargeTurbineItem(ModBlocks.MACHINE_LARGE_TURBINE.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_CHUNGUS_ITEM = register(MACHINE_TAB, "machines/machine_chungus",
            () -> new com.hbm.items.machine.MachineChungusItem(ModBlocks.MACHINE_CHUNGUS.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_TURBINEGAS_ITEM = register(MACHINE_TAB, "machines/machine_turbinegas",
            () -> new com.hbm.items.machine.MachineTurbineGasItem(ModBlocks.MACHINE_TURBINEGAS.get(), new Item.Properties()));
    public static final RegistryObject<Item> RED_CONNECTOR = register(MACHINE_TAB,"network/red_connector",
                    () -> new ItemConnectorRedWire(ModBlocks.RED_CONNECTOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> FOUNDRY_MOLD = register(MACHINE_TAB,"network/foundry_mold",
            () -> new ItemFoundryMold(ModBlocks.FOUNDRY_MOLD.get(), new Item.Properties()));
    public static final RegistryObject<Item> FOUNDRY_BASIN = register(MACHINE_TAB,"network/foundry_basin",
            () -> new ItemFoundryBasin(ModBlocks.FOUNDRY_BASIN.get(), new Item.Properties()));
    public static final RegistryObject<Item> FOUNDRY_CHANNEL = register(MACHINE_TAB,"network/foundry_channel",
            () -> new ItemFoundryChannel(ModBlocks.FOUNDRY_CHANNEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> FOUNDRY_TANK = register(MACHINE_TAB,"network/foundry_tank",
            () -> new ItemFoundryTank(ModBlocks.FOUNDRY_TANK.get(), new Item.Properties()));
    public static final RegistryObject<Item> FOUNDRY_OUTLET = register(MACHINE_TAB,"network/foundry_outlet",
            () -> new ItemFoundryOutlet(ModBlocks.FOUNDRY_OUTLET.get(), new Item.Properties()));
    public static final RegistryObject<Item> FOUNDRY_SLAGTAP = register(MACHINE_TAB,"network/foundry_slagtap",
            () -> new ItemFoundryOutlet(ModBlocks.FOUNDRY_SLAGTAP.get(), new Item.Properties()));

    public static final RegistryObject<Item> DEFUSER = register(NUKE_TAB, "defuser",
            () -> new ItemTooling(IToolable.ToolType.DEFUSER, 100), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MINE_AP = register(WEAPON_TAB, "bomb/mine/mine_ap",
            () -> new LandmineItem(ModBlocks.MINE_AP.get(), new Item.Properties()));
    public static final RegistryObject<Item> MINE_SHRAP = register(WEAPON_TAB, "bomb/mine/mine_shrap",
            () -> new LandmineItem(ModBlocks.MINE_SHRAP.get(), new Item.Properties()));
    public static final RegistryObject<Item> MINE_FAT = register(WEAPON_TAB, "bomb/mine/mine_fat",
            () -> new LandmineItem(ModBlocks.MINE_FAT.get(), new Item.Properties()));
    public static final RegistryObject<Item> MINE_NAVAL = register(WEAPON_TAB, "bomb/mine/mine_naval",
            () -> new LandmineItem(ModBlocks.MINE_NAVAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> MINE_HE = register(WEAPON_TAB, "bomb/mine/mine_he",
            () -> new LandmineItem(ModBlocks.MINE_HE.get(), new Item.Properties()));

    public static final RegistryObject<Item> STEEL_POLES = register(MACHINE_TAB, "deco/steel_poles",
            () -> new SimpleOBJItem(ModBlocks.STEEL_POLES.get(), new Item.Properties()));
    public static final RegistryObject<Item> TAPE_RECORDER = register(MACHINE_TAB, "deco/tape_recorder",
            () -> new SimpleOBJItem(ModBlocks.TAPE_RECORDER.get(), new Item.Properties()));
    public static final RegistryObject<Item> POLE_TOP = register(MACHINE_TAB, "deco/pole_top",
            () -> new BlockItem(ModBlocks.POLE_TOP.get(), new Item.Properties()));
    public static final RegistryObject<Item> POLE_SATELLITE_RECEIVER = register(MACHINE_TAB, "deco/pole_satellite_receiver",
            () -> new DecoBlockItem(ModBlocks.POLE_SATELLITE_RECEIVER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CREEPER_TAINTED_SPAWN_EGG = register(CONSUMABLE_TAB, "creeper_tainted_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CREEPER_TAINTED, 0x4A6A3B, 0x8A2BE2, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> CREEPER_NUCLEAR_SPAWN_EGG = register(CONSUMABLE_TAB, "creeper_nuclear_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CREEPER_NUCLEAR, 0x4CFF4C, 0xFFFF00, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> CREEPER_GOLD_SPAWN_EGG = register(CONSUMABLE_TAB, "creeper_gold_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CREEPER_GOLD, 0xFFD700, 0xB8860B, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> CREEPER_PHOSGENE_SPAWN_EGG = register(CONSUMABLE_TAB, "creeper_phosgene_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CREEPER_PHOSGENE, 0x8FBC8F, 0x6B8E23, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> CREEPER_VOLATILE_SPAWN_EGG = register(CONSUMABLE_TAB, "creeper_volatile_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CREEPER_VOLATILE, 0xCD5C5C, 0x8B3A3A, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> CYBER_CRAB_SPAWN_EGG = register(CONSUMABLE_TAB, "cyber_crab_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CYBER_CRAB, 0x484B4E, 0xC83228, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> TESLA_CRAB_SPAWN_EGG = register(CONSUMABLE_TAB, "tesla_crab_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TESLA_CRAB, 0x34383F, 0x83CFFF, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> TAINT_CRAB_SPAWN_EGG = register(CONSUMABLE_TAB, "taint_crab_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TAINT_CRAB, 0x4C355A, 0xCE58C8, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> FBI_SPAWN_EGG = register(CONSUMABLE_TAB, "fbi_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FBI, 0x2B2B2B, 0x8B0000, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> FBI_DRONE_SPAWN_EGG = register(CONSUMABLE_TAB, "fbi_drone_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FBI_DRONE, 0x4A4A4A, 0x00CED1, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> UFO_SPAWN_EGG = register(CONSUMABLE_TAB, "ufo_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.UFO, 0x2F4F4F, 0x9370DB, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> MASKMAN_SPAWN_EGG = register(CONSUMABLE_TAB, "maskman_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MASKMAN, 0x1A1A1A, 0xFF4500, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> GLYPHID_SPAWN_EGG = register(CONSUMABLE_TAB, "glyphid_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLYPHID, 0x4A6A3B, 0x8A2BE2, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> GLYPHID_DIGGER_SPAWN_EGG = register(CONSUMABLE_TAB, "glyphid_digger_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLYPHID_DIGGER, 0x6B8E23, 0x8B4513, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> GLYPHID_NUCLEAR_SPAWN_EGG = register(CONSUMABLE_TAB, "glyphid_nuclear_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLYPHID_NUCLEAR, 0x4CFF4C, 0xFF4500, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> GLYPHID_SCOUT_SPAWN_EGG = register(CONSUMABLE_TAB, "glyphid_scout_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLYPHID_SCOUT, 0x8FBC8F, 0x00CED1, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> GLYPHID_BRAWLER_SPAWN_EGG = register(CONSUMABLE_TAB, "glyphid_brawler_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLYPHID_BRAWLER, 0x8B0000, 0x2F4F4F, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> GLYPHID_BOMBARDIER_SPAWN_EGG = register(CONSUMABLE_TAB, "glyphid_bombardier_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLYPHID_BOMBARDIER, 0xCD853F, 0x8B0000, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> GLYPHID_BLASTER_SPAWN_EGG = register(CONSUMABLE_TAB, "glyphid_blaster_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLYPHID_BLASTER, 0x1A1A1A, 0xFF4500, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> GLYPHID_BEHEMOTH_SPAWN_EGG = register(CONSUMABLE_TAB, "glyphid_behemoth_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLYPHID_BEHEMOTH, 0x556B2F, 0x8B4513, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> GLYPHID_BRENDA_SPAWN_EGG = register(CONSUMABLE_TAB, "glyphid_brenda_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLYPHID_BRENDA, 0x9370DB, 0x8B008B, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> DUCK_SPAWN_EGG = register(CONSUMABLE_TAB, "duck_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.DUCK, 0x8B6914, 0xFFD700, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> QUACKOS_SPAWN_EGG = register(CONSUMABLE_TAB, "quackos_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.QUACKOS, 0x8B6914, 0xFF4500, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> GHOST_SPAWN_EGG = register(CONSUMABLE_TAB, "ghost_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GHOST, 0x808080, 0xC0C0C0, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> RADBEAST_SPAWN_EGG = register(CONSUMABLE_TAB, "radbeast_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.RADBEAST, 0x004000, 0x00FF00, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> UNDEAD_SOLDIER_SPAWN_EGG = register(CONSUMABLE_TAB, "undead_soldier_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.UNDEAD_SOLDIER, 0x2F4F4F, 0x8B0000, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> PIGEON_SPAWN_EGG = register(CONSUMABLE_TAB, "pigeon_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.PIGEON, 0x858894, 0x4E4755, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> PLASTIC_BAG_SPAWN_EGG = register(CONSUMABLE_TAB, "plastic_bag_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.PLASTIC_BAG, 0x808080, 0x0026FF, new Item.Properties()),
            ItemModelType.SPAWN_EGG);

    public static final RegistryObject<Item> STICK_TNT = register(PARTS_TAB, "stick_tnt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STICK_SEMTEX = register(PARTS_TAB, "stick_semtex",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STICK_C4 = register(PARTS_TAB, "stick_c4",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CARD_AOS = register(PARTS_TAB, "card_aos",
            () -> new ItemModCard(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CARD_QOS = register(PARTS_TAB, "card_qos",
            () -> new ItemModCard(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CLADDING_IRON = register(PARTS_TAB, "cladding_iron",
            () -> new ItemModIron(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CLADDING_OBSIDIAN = register(PARTS_TAB, "cladding_obsidian",
            () -> new ItemModObsidian(new Item.Properties().stacksTo(64)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CLADDING_PAINT = register(PARTS_TAB, "cladding_paint",
            () -> new ItemModCladding(0.025),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CLADDING_RUBBER = register(PARTS_TAB, "cladding_rubber",
            () -> new ItemModCladding(0.005),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CLADDING_LEAD = register(PARTS_TAB, "cladding_lead",
            () -> new ItemModCladding(0.1),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CLADDING_DESH = register(PARTS_TAB, "cladding_desh",
            () -> new ItemModCladding(0.2),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CLADDING_GHIORSIUM = register(PARTS_TAB, "cladding_ghiorsium",
            () -> new ItemModCladding(0.5),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLE_CAP = register(CONSUMABLE_TAB, "bottle_cap",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLOCK_COKE_COAL = register(BLOCK_TAB, "block_coke_coal",
            () -> new ItemBlockCoke(ModBlocks.BLOCK_COKE_COAL.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_COKE_LIGNITE = register(BLOCK_TAB, "block_coke_lignite",
            () -> new ItemBlockCoke(ModBlocks.BLOCK_COKE_LIGNITE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_COKE_PETROLEUM = register(BLOCK_TAB, "block_coke_petroleum",
            () -> new ItemBlockCoke(ModBlocks.BLOCK_COKE_PETROLEUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> ANCIENT_SCRAP = register(BLOCK_TAB, "ancient_scrap",
            () -> new BlockItem(ModBlocks.ANCIENT_SCRAP.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_CORIUM = register(BLOCK_TAB, "block_corium",
            () -> new BlockItem(ModBlocks.BLOCK_CORIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_CORIUM_COBBLE = register(BLOCK_TAB, "block_corium_cobble",
            () -> new BlockItem(ModBlocks.BLOCK_CORIUM_COBBLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_ASBESTOS = register(BLOCK_TAB, "block_asbestos",
            () -> new BlockItem(ModBlocks.BLOCK_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_ASBESTOS = register(BLOCK_TAB, "deco/deco_asbestos",
            () -> new BlockItem(ModBlocks.DECO_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_ASBESTOS = register(BLOCK_TAB, "brick_asbestos",
            () -> new BlockItem(ModBlocks.BRICK_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> TILE_LAB = register(BLOCK_TAB, "tile_lab",
            () -> new BlockItem(ModBlocks.TILE_LAB.get(), new Item.Properties()));

    public static final RegistryObject<Item> TILE_LAB_CRACKED = register(BLOCK_TAB, "tile_lab_cracked",
            () -> new BlockItem(ModBlocks.TILE_LAB_CRACKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> TILE_LAB_BROKEN = register(BLOCK_TAB, "tile_lab_broken",
            () -> new BlockItem(ModBlocks.TILE_LAB_BROKEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_COAL_OIL_BURNING = register(BLOCK_TAB, "ore_coal_oil_burning",
            () -> new BlockItem(ModBlocks.ORE_COAL_OIL_BURNING.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_NETHER_COAL = register(BLOCK_TAB, "ore_nether_coal",
            () -> new BlockItem(ModBlocks.ORE_NETHER_COAL.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_COLTAN = register(BLOCK_TAB, "ore_coltan",
            () -> new BlockItem(ModBlocks.ORE_COLTAN.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_JUNGLE_OOZE = register(BLOCK_TAB, "brick_jungle_ooze",
            () -> new BlockItem(ModBlocks.BRICK_JUNGLE_OOZE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_JUNGLE_MYSTIC = register(BLOCK_TAB, "brick_jungle_mystic",
            () -> new BlockItem(ModBlocks.BRICK_JUNGLE_MYSTIC.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_NETHER_COBALT = register(BLOCK_TAB, "ore_nether_cobalt",
            () -> new BlockItem(ModBlocks.ORE_NETHER_COBALT.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_METEOR_MOLTEN = register(BLOCK_TAB, "block_meteor_molten",
            () -> new BlockItem(ModBlocks.BLOCK_METEOR_MOLTEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> IMPACT_DIRT = register(BLOCK_TAB, "impact_dirt",
            () -> new BlockItem(ModBlocks.IMPACT_DIRT.get(), new Item.Properties()));

    public static final RegistryObject<Item> MUSH = register(BLOCK_TAB, "mush",
            () -> new BlockItem(ModBlocks.MUSH.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAND_DIRTY = register(BLOCK_TAB, "sand_dirty",
            () -> new BlockItem(ModBlocks.SAND_DIRTY.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAND_BORON = register(BLOCK_TAB, "sand_boron",
            () -> new BlockItem(ModBlocks.SAND_BORON.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAND_LEAD = register(BLOCK_TAB, "sand_lead",
            () -> new BlockItem(ModBlocks.SAND_LEAD.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAND_URANIUM = register(BLOCK_TAB, "sand_uranium",
            () -> new BlockItem(ModBlocks.SAND_URANIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAND_POLONIUM = register(BLOCK_TAB, "sand_polonium",
            () -> new BlockItem(ModBlocks.SAND_POLONIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAND_QUARTZ = register(BLOCK_TAB, "sand_quartz",
            () -> new BlockItem(ModBlocks.SAND_QUARTZ.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAND_DIRTY_RED = register(BLOCK_TAB, "sand_dirty_red",
            () -> new BlockItem(ModBlocks.SAND_DIRTY_RED.get(), new Item.Properties()));

    public static final RegistryObject<Item> REINFORCED_SAND = register(BLOCK_TAB, "reinforced_sand",
            () -> new BlockItem(ModBlocks.REINFORCED_SAND.get(), new Item.Properties()));
    public static final RegistryObject<Item> REINFORCED_LIGHT = register(BLOCK_TAB, "reinforced_light",
            () -> new BlockItem(ModBlocks.REINFORCED_LIGHT.get(), new Item.Properties()));

    public static final RegistryObject<Item> BASALT_SMOOTH = register(BLOCK_TAB, "basalt_smooth",
            () -> new BlockItem(ModBlocks.BASALT_SMOOTH.get(), new Item.Properties()));

    public static final RegistryObject<Item> ASH_DIGAMMA = register(BLOCK_TAB, "ash_digamma",
            () -> new BlockItem(ModBlocks.ASH_DIGAMMA.get(), new Item.Properties()));

    public static final RegistryObject<Item> NTM_DIRT = register(BLOCK_TAB, "ntm_dirt",
            () -> new BlockItem(ModBlocks.NTM_DIRT.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_FOAM = register(BLOCK_TAB, "block_foam",
            () -> new BlockItem(ModBlocks.BLOCK_FOAM.get(), new Item.Properties()));
    public static final RegistryObject<Item> OIL_SPILL = register(BLOCK_TAB, "oil_spill",
            () -> new BlockItem(ModBlocks.OIL_SPILL.get(), new Item.Properties()));
    public static final RegistryObject<Item> LEAVES_LAYER = register(BLOCK_TAB, "leaves_layer",
            () -> new BlockItem(ModBlocks.LEAVES_LAYER.get(), new Item.Properties()));

    public static final RegistryObject<Item> WASTE_LEAVES = register(BLOCK_TAB, "waste_leaves",
            () -> new BlockItem(ModBlocks.WASTE_LEAVES.get(), new Item.Properties()));

    public static final RegistryObject<Item> TAINT = register(BLOCK_TAB, "taint",
            () -> new BlockItem(ModBlocks.TAINT.get(), new Item.Properties()));

    public static final RegistryObject<Item> WASTE_LOG = register(BLOCK_TAB, "waste_log",
            () -> new BlockItem(ModBlocks.WASTE_LOG.get(), new Item.Properties()));

    public static final RegistryObject<Item> WASTE_PLANKS = register(BLOCK_TAB, "waste_planks",
            () -> new BlockItem(ModBlocks.WASTE_PLANKS.get(), new Item.Properties()));

    public static final RegistryObject<Item> PINK_LOG = register(BLOCK_TAB, "pink_log",
            () -> new BlockItem(ModBlocks.PINK_LOG.get(), new Item.Properties()));

    public static final RegistryObject<Item> GLYPHID_BASE = register(BLOCK_TAB, "glyphid_base",
            () -> new ItemGlyphid(ModBlocks.GLYPHID_BASE.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> GLYPHID_SPAWNER = register(BLOCK_TAB, "glyphid_spawner",
            () -> new ItemBlockGlyphidSpawner(ModBlocks.GLYPHID_SPAWNER.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> ORE_NETHER_URANIUM = register(BLOCK_TAB, "ore_nether_uranium",
            () -> new BlockItem(ModBlocks.ORE_NETHER_URANIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_NETHER_SCHRABIDIUM = register(BLOCK_TAB, "ore_nether_schrabidium",
            () -> new BlockItem(ModBlocks.ORE_NETHER_SCHRABIDIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_NETHER_SULFUR = register(BLOCK_TAB, "ore_nether_sulfur",
            () -> new BlockItem(ModBlocks.ORE_NETHER_SULFUR.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_SELLAFIELD_DIAMOND = register(BLOCK_TAB, "ore_sellafield_diamond",
            () -> new BlockItem(ModBlocks.ORE_SELLAFIELD_DIAMOND.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_SELLAFIELD_EMERALD = register(BLOCK_TAB, "ore_sellafield_emerald",
            () -> new BlockItem(ModBlocks.ORE_SELLAFIELD_EMERALD.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_SELLAFIELD_SCHRABIDIUM = register(BLOCK_TAB, "ore_sellafield_schrabidium",
            () -> new BlockItem(ModBlocks.ORE_SELLAFIELD_SCHRABIDIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_SELLAFIELD_RADGEM = register(BLOCK_TAB, "ore_sellafield_radgem",
            () -> new BlockItem(ModBlocks.ORE_SELLAFIELD_RADGEM.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_NETHER_URANIUM_SCORCHED = register(BLOCK_TAB, "ore_nether_uranium_scorched",
            () -> new BlockItem(ModBlocks.ORE_NETHER_URANIUM_SCORCHED.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_SELLAFIELD_URANIUM_SCORCHED = register(BLOCK_TAB, "ore_sellafield_uranium_scorched",
            () -> new BlockItem(ModBlocks.ORE_SELLAFIELD_URANIUM_SCORCHED.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_BEDROCK_OIL = register(BLOCK_TAB, "ore_bedrock_oil",
            () -> new BlockItem(ModBlocks.ORE_BEDROCK_OIL.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_GNEISS_URANIUM = register(BLOCK_TAB, "ore_gneiss_uranium",
            () -> new BlockItem(ModBlocks.ORE_GNEISS_URANIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_NETHER_FIRE = register(BLOCK_TAB, "ore_nether_fire",
            () -> new BlockItem(ModBlocks.ORE_NETHER_FIRE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_METEOR_COBBLE = register(BLOCK_TAB, "block_meteor_cobble",
            () -> new BlockItem(ModBlocks.BLOCK_METEOR_COBBLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_METEOR_BROKEN = register(BLOCK_TAB, "block_meteor_broken",
            () -> new BlockItem(ModBlocks.BLOCK_METEOR_BROKEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_GNEISS_RARE = register(BLOCK_TAB, "ore_gneiss_rare",
            () -> new BlockItem(ModBlocks.ORE_GNEISS_RARE.get(), new Item.Properties()));

    public static final RegistryObject<Item> WASTE_TRINITITE = register(BLOCK_TAB, "waste_trinitite",
            () -> new BlockItem(ModBlocks.WASTE_TRINITITE.get(), new Item.Properties()));

    public static final RegistryObject<Item> WASTE_TRINITITE_RED = register(BLOCK_TAB, "waste_trinitite_red",
            () -> new BlockItem(ModBlocks.WASTE_TRINITITE_RED.get(), new Item.Properties()));

    public static final RegistryObject<Item> VOLCANO_CORE = register(BLOCK_TAB, "volcano_core",
            () -> new BlockItem(ModBlocks.VOLCANO_CORE.get(), new Item.Properties()));

    public static final RegistryObject<Item> VOLCANO_RAD_CORE = register(BLOCK_TAB, "volcano_rad_core",
            () -> new BlockItem(ModBlocks.VOLCANO_RAD_CORE.get(), new Item.Properties()));

    public static final RegistryObject<Item> STATUE_ELB_F = register(BLOCK_TAB, "deco/statue_elb_f",
            () -> new DecoBlockAltItem(ModBlocks.STATUE_ELB_F.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> PLASMA = register(BLOCK_TAB, "plasma",
            () -> new BlockItem(ModBlocks.PLASMA.get(), new Item.Properties()));

    public static final RegistryObject<Item> FROZEN_DIRT = register(BLOCK_TAB, "frozen_dirt",
            () -> new BlockItem(ModBlocks.FROZEN_DIRT.get(), new Item.Properties()));

    public static final RegistryObject<Item> FROZEN_LOG = register(BLOCK_TAB, "frozen_log",
            () -> new BlockItem(ModBlocks.FROZEN_LOG.get(), new Item.Properties()));

    public static final RegistryObject<Item> FROZEN_PLANKS = register(BLOCK_TAB, "frozen_planks",
            () -> new BlockItem(ModBlocks.FROZEN_PLANKS.get(), new Item.Properties()));

    public static final RegistryObject<Item> GRAVEL_OBSIDIAN = register(BLOCK_TAB, "gravel_obsidian",
            () -> new BlockItem(ModBlocks.GRAVEL_OBSIDIAN.get(), new Item.Properties()));

    public static final RegistryObject<Item> GRAVEL_DIAMOND = register(BLOCK_TAB, "gravel_diamond",
            () -> new BlockItem(ModBlocks.GRAVEL_DIAMOND.get(), new Item.Properties()));

    public static final RegistryObject<Item> GAS_RADON = register(BLOCK_TAB, "gas_radon",
            () -> new BlockItem(ModBlocks.GAS_RADON.get(), new Item.Properties()));

    public static final RegistryObject<Item> GAS_RADON_DENSE = register(BLOCK_TAB, "gas_radon_dense",
            () -> new BlockItem(ModBlocks.GAS_RADON_DENSE.get(), new Item.Properties()));

    public static final RegistryObject<Item> GAS_RADON_TOMB = register(BLOCK_TAB, "gas_radon_tomb",
            () -> new BlockItem(ModBlocks.GAS_RADON_TOMB.get(), new Item.Properties()));

    public static final RegistryObject<Item> GAS_MONOXIDE = register(BLOCK_TAB, "gas_monoxide",
            () -> new BlockItem(ModBlocks.GAS_MONOXIDE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_CONCRETE = register(BLOCK_TAB, "brick_concrete",
            () -> new BlockItem(ModBlocks.BRICK_CONCRETE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE = register(BLOCK_TAB, "concrete",
            () -> new BlockItem(ModBlocks.CONCRETE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_SMOOTH = register(BLOCK_TAB, "concrete_smooth",
            () -> new BlockItem(ModBlocks.CONCRETE_SMOOTH.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_CONCRETE_BROKEN = register(BLOCK_TAB, "brick_concrete_broken",
            () -> new BlockItem(ModBlocks.BRICK_CONCRETE_BROKEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_CONCRETE_CRACKED = register(BLOCK_TAB, "brick_concrete_cracked",
            () -> new BlockItem(ModBlocks.BRICK_CONCRETE_CRACKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> BALEFIRE = register(BLOCK_TAB, "balefire",
            () -> new BlockItem(ModBlocks.BALEFIRE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_LIGHT = register(BLOCK_TAB, "brick_light",
            () -> new BlockItem(ModBlocks.BRICK_LIGHT.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SCRAP = register(BLOCK_TAB, "block_scrap",
            () -> new FuelBlockItem(ModBlocks.BLOCK_SCRAP.get(), new Item.Properties(), 400));

    public static final RegistryObject<Item> BRICK_OBSIDIAN = register(BLOCK_TAB, "brick_obsidian",
            () -> new BlockItem(ModBlocks.BRICK_OBSIDIAN.get(), new Item.Properties()));

    public static final RegistryObject<Item> RED_CABLE = register(MACHINE_TAB, "red_cable",
            () -> new ItemRedCable(ModBlocks.RED_CABLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> RED_CABLE_GAUGE = register(MACHINE_TAB, "red_cable_gauge",
            () -> new BlockItem(ModBlocks.RED_CABLE_GAUGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CABLE_SWITCH = register(MACHINE_TAB, "cable_switch",
            () -> new BlockItem(ModBlocks.CABLE_SWITCH.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_SCHRABIDIUM = register(BLOCK_TAB, "ore_schrabidium",
            () -> new BlockItem(ModBlocks.ORE_SCHRABIDIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_URANIUM_SCORCHED = register(BLOCK_TAB, "ore_uranium_scorched",
            () -> new BlockItem(ModBlocks.ORE_URANIUM_SCORCHED.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_GNEISS_SCHRABIDIUM = register(BLOCK_TAB, "ore_gneiss_schrabidium",
            () -> new BlockItem(ModBlocks.ORE_GNEISS_SCHRABIDIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_GNEISS_URANIUM_SCORCHED = register(BLOCK_TAB, "ore_gneiss_uranium_scorched",
            () -> new BlockItem(ModBlocks.ORE_GNEISS_URANIUM_SCORCHED.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_ELECTRICAL_SCRAP = register(BLOCK_TAB, "block_electrical_scrap",
            () -> new BlockItem(ModBlocks.BLOCK_ELECTRICAL_SCRAP.get(), new Item.Properties()));

    public static final RegistryObject<Item> FUSION_TORUS = register(MACHINE_TAB, "machines/fusion_torus",
            () -> new com.hbm.items.machine.FusionMachineItem(ModBlocks.FUSION_TORUS.get(), new Item.Properties(), "torus", "torus", 0.035F), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> FUSION_KLYSTRON = register(MACHINE_TAB, "machines/fusion_klystron",
            () -> new com.hbm.items.machine.FusionMachineItem(ModBlocks.FUSION_KLYSTRON.get(), new Item.Properties(), "klystron", "klystron", 0.12F), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> FUSION_KLYSTRON_CREATIVE = register(MACHINE_TAB, "machines/fusion_klystron_creative",
            () -> new com.hbm.items.machine.FusionMachineItem(ModBlocks.FUSION_KLYSTRON_CREATIVE.get(), new Item.Properties(), "klystron", "klystron_creative", 0.12F), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> FUSION_COUPLER = register(MACHINE_TAB, "machines/fusion_coupler",
            () -> new com.hbm.items.machine.FusionMachineItem(ModBlocks.FUSION_COUPLER.get(), new Item.Properties(), "coupler", "coupler", 0.22F), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> FUSION_COLLECTOR = register(MACHINE_TAB, "machines/fusion_collector",
            () -> new com.hbm.items.machine.FusionMachineItem(ModBlocks.FUSION_COLLECTOR.get(), new Item.Properties(), "collector", "collector", 0.18F), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> FUSION_BOILER = register(MACHINE_TAB, "machines/fusion_boiler",
            () -> new com.hbm.items.machine.FusionMachineItem(ModBlocks.FUSION_BOILER.get(), new Item.Properties(), "boiler", "boiler", 0.09F), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> FUSION_MHDT = register(MACHINE_TAB, "machines/fusion_mhdt",
            () -> new com.hbm.items.machine.FusionMachineItem(ModBlocks.FUSION_MHDT.get(), new Item.Properties(), "mhdt", "mhdt", 0.065F), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> FUSION_BREEDER = register(MACHINE_TAB, "machines/fusion_breeder",
            () -> new com.hbm.items.machine.FusionMachineItem(ModBlocks.FUSION_BREEDER.get(), new Item.Properties(), "breeder", "breeder", 0.14F), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> FUSION_PLASMA_FORGE = register(MACHINE_TAB, "machines/fusion_plasma_forge",
            () -> new com.hbm.items.machine.FusionMachineItem(ModBlocks.FUSION_PLASMA_FORGE.get(), new Item.Properties(), "plasma_forge", "plasma_forge", 0.075F), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> FUSION_CONDUCTOR = register(BLOCK_TAB, "fusion_conductor",
            () -> new BlockItem(ModBlocks.FUSION_CONDUCTOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> FUSION_MOTOR = register(BLOCK_TAB, "fusion_motor",
            () -> new BlockItem(ModBlocks.FUSION_MOTOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> FUSION_HEATER = register(BLOCK_TAB, "fusion_heater",
            () -> new BlockItem(ModBlocks.FUSION_HEATER.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_WASTE = register(BLOCK_TAB, "block_waste",
            () -> new BlockItem(ModBlocks.BLOCK_WASTE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_WASTE_PAINTED = register(BLOCK_TAB, "block_waste_painted",
            () -> new BlockItem(ModBlocks.BLOCK_WASTE_PAINTED.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_WASTE_VITRIFIED = register(BLOCK_TAB, "block_waste_vitrified",
            () -> new BlockItem(ModBlocks.BLOCK_WASTE_VITRIFIED.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SCHRARANIUM = register(BLOCK_TAB, "block_schraranium",
            () -> new BlockItem(ModBlocks.BLOCK_SCHRARANIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SCHRABIDIUM = register(BLOCK_TAB, "block_schrabidium",
            () -> new BlockItem(ModBlocks.BLOCK_SCHRABIDIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SCHRABIDATE = register(BLOCK_TAB, "block_schrabidate",
            () -> new BlockItem(ModBlocks.BLOCK_SCHRABIDATE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SOLINIUM = register(BLOCK_TAB, "block_solinium",
            () -> new BlockItem(ModBlocks.BLOCK_SOLINIUM.get(), new Item.Properties()));

    // ==================== ПРЕДМЕТЫ ДЛЯ БЛОКОВ ====================

    public static final RegistryObject<Item> BLOCK_LANTHANIUM = register(BLOCK_TAB, "block_lanthanium",
            () -> new BlockItem(ModBlocks.BLOCK_LANTHANIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_RA226 = register(BLOCK_TAB, "block_ra226",
            () -> new BlockItem(ModBlocks.BLOCK_RA226.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_ACTINIUM = register(BLOCK_TAB, "block_actinium",
            () -> new BlockItem(ModBlocks.BLOCK_ACTINIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_COLTAN = register(BLOCK_TAB, "block_coltan",
            () -> new BlockItem(ModBlocks.BLOCK_COLTAN.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SMORE = register(BLOCK_TAB, "block_smore",
            () -> new BlockItem(ModBlocks.BLOCK_SMORE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SEMTEX = register(BLOCK_TAB, "block_semtex",
            () -> new BlockItem(ModBlocks.BLOCK_SEMTEX.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_C4 = register(BLOCK_TAB, "block_c4",
            () -> new BlockItem(ModBlocks.BLOCK_C4.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_POLYMER = register(BLOCK_TAB, "block_polymer",
            () -> new BlockItem(ModBlocks.BLOCK_POLYMER.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_BAKELITE = register(BLOCK_TAB, "block_bakelite",
            () -> new BlockItem(ModBlocks.BLOCK_BAKELITE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_RUBBER = register(BLOCK_TAB, "block_rubber",
            () -> new BlockItem(ModBlocks.BLOCK_RUBBER.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_CADMIUM = register(BLOCK_TAB, "block_cadmium",
            () -> new BlockItem(ModBlocks.BLOCK_CADMIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_TCALLOY = register(BLOCK_TAB, "block_tcalloy",
            () -> new BlockItem(ModBlocks.BLOCK_TCALLOY.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_CDALLOY = register(BLOCK_TAB, "block_cdalloy",
            () -> new BlockItem(ModBlocks.BLOCK_CDALLOY.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SCHRABIDIUM_FUEL = register(BLOCK_TAB, "block_schrabidium_fuel",
            () -> new BlockItem(ModBlocks.BLOCK_SCHRABIDIUM_FUEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> BASALT = register(BLOCK_TAB, "basalt",
            () -> new BlockItem(ModBlocks.BASALT.get(), new Item.Properties()));

    public static final RegistryObject<Item> GAS_ASBESTOS = register(BLOCK_TAB, "gas_asbestos",
            () -> new BlockItem(ModBlocks.GAS_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_BASALT = register("ore_basalt",
            () -> new ItemBlockOreBasalt(ModBlocks.ORE_BASALT.get(), new Item.Properties()));

    public static final RegistryObject<Item> VOLCANIC_LAVA_BLOCK = register(BLOCK_TAB, "volcanic_lava_block",
            () -> new BlockItem(ModBlocks.VOLCANIC_LAVA_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> RAD_LAVA_BLOCK = register(BLOCK_TAB, "rad_lava_block",
            () -> new BlockItem(ModBlocks.RAD_LAVA_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> MUD_BLOCK = register(BLOCK_TAB, "mud_block",
            () -> new BlockItem(ModBlocks.MUD_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> SELLAFIELD_BEDROCK = register(BLOCK_TAB, "sellafield_bedrock",
            () -> new BlockItem(ModBlocks.SELLAFIELD_BEDROCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> SELLAFIELD_SLAKED = register(BLOCK_TAB, "sellafield_slaked",
            () -> new BlockItem(ModBlocks.SELLAFIELD_SLAKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> SELLAFIELD_ITEM = register("sellafield",
            () -> new ItemBlockSellafield(ModBlocks.SELLAFIELD.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> PWR_CASING = register(BLOCK_TAB, "pwr_casing",
            () -> new BlockItem(ModBlocks.PWR_CASING.get(), new Item.Properties()));

    public static final RegistryObject<Item> DIRT_DEAD = register(BLOCK_TAB, "dirt_dead",
            () -> new BlockItem(ModBlocks.DIRT_DEAD.get(), new Item.Properties()));

    public static final RegistryObject<Item> DIRT_OILY = register(BLOCK_TAB, "dirt_oily",
            () -> new BlockItem(ModBlocks.DIRT_OILY.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_ALEXANDRITE = register(BLOCK_TAB, "ore_alexandrite",
            () -> new BlockItem(ModBlocks.ORE_ALEXANDRITE.get(), new Item.Properties()));

    public static final RegistryObject<Item> GAS_FLAMMABLE = register(BLOCK_TAB, "gas_flammable",
            () -> new BlockItem(ModBlocks.GAS_FLAMMABLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> GAS_EXPLOSIVE = register(BLOCK_TAB, "gas_explosive",
            () -> new BlockItem(ModBlocks.GAS_EXPLOSIVE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SCHRABIDIUM_CLUSTER = register(BLOCK_TAB, "block_schrabidium_cluster",
            () -> new BlockItem(ModBlocks.BLOCK_SCHRABIDIUM_CLUSTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_EUPHEMIUM_CLUSTER = register(BLOCK_TAB, "block_euphemium_cluster",
            () -> new BlockItem(ModBlocks.BLOCK_EUPHEMIUM_CLUSTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> DET_CORD = register(BLOCK_TAB, "det_cord",
            () -> new ItemDetCord(ModBlocks.DET_CORD.get(), new Item.Properties()));

    public static final RegistryObject<Item> TNT_NTM = register(NUKE_TAB, "tnt_ntm",
            () -> new BlockItem(ModBlocks.TNT_NTM.get(), new Item.Properties()));

    public static final RegistryObject<Item> DET_CHARGE = register(BLOCK_TAB, "det_charge",
            () -> new BlockItem(ModBlocks.DET_CHARGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> TOXIC_BLOCK = register(BLOCK_TAB, "toxic_block",
            () -> new BlockItem(ModBlocks.TOXIC_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> NUKE_CUSTOM = register(NUKE_TAB, "bomb/nuke_custom",
            () -> new ItemBlockNukeCustom(ModBlocks.NUKE_CUSTOM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SLAG = register(BLOCK_TAB, "block_slag",
            () -> new BlockItem(ModBlocks.BLOCK_SLAG.get(), new Item.Properties()));

    public static final RegistryObject<Item> BOBBLEHEAD = register("deco/bobblehead",
            () -> new ItemBobble(ModBlocks.BOBBLEHEAD.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_COLORED_WHITE = register(BLOCK_TAB, "concrete_colored_white",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_WHITE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_ORANGE = register(BLOCK_TAB, "concrete_colored_orange",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_ORANGE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_MAGENTA = register(BLOCK_TAB, "concrete_colored_magenta",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_MAGENTA.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_LIGHT_BLUE = register(BLOCK_TAB, "concrete_colored_light_blue",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_LIGHT_BLUE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_YELLOW = register(BLOCK_TAB, "concrete_colored_yellow",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_YELLOW.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_LIME = register(BLOCK_TAB, "concrete_colored_lime",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_LIME.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_PINK = register(BLOCK_TAB, "concrete_colored_pink",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_PINK.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_GRAY = register(BLOCK_TAB, "concrete_colored_gray",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_GRAY.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_LIGHT_GRAY = register(BLOCK_TAB, "concrete_colored_light_gray",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_LIGHT_GRAY.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_CYAN = register(BLOCK_TAB, "concrete_colored_cyan",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_CYAN.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_PURPLE = register(BLOCK_TAB, "concrete_colored_purple",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_PURPLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_BLUE = register(BLOCK_TAB, "concrete_colored_blue",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_BLUE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_BROWN = register(BLOCK_TAB, "concrete_colored_brown",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_BROWN.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_GREEN = register(BLOCK_TAB, "concrete_colored_green",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_GREEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_RED = register(BLOCK_TAB, "concrete_colored_red",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_RED.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_BLACK = register(BLOCK_TAB, "concrete_colored_black",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_BLACK.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_COLORED_EXT_MACHINE = register(BLOCK_TAB, "concrete_colored_ext_machine",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_EXT_MACHINE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_EXT_MACHINE_STRIPE = register(BLOCK_TAB, "concrete_colored_ext_machine_stripe",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_EXT_MACHINE_STRIPE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_EXT_INDIGO = register(BLOCK_TAB, "concrete_colored_ext_indigo",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_EXT_INDIGO.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_EXT_PURPLE = register(BLOCK_TAB, "concrete_colored_ext_purple",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_EXT_PURPLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_EXT_PINK = register(BLOCK_TAB, "concrete_colored_ext_pink",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_EXT_PINK.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_EXT_HAZARD = register(BLOCK_TAB, "concrete_colored_ext_hazard",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_EXT_HAZARD.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_EXT_SAND = register(BLOCK_TAB, "concrete_colored_ext_sand",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_EXT_SAND.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_COLORED_EXT_BRONZE = register(BLOCK_TAB, "concrete_colored_ext_bronze",
            () -> new BlockItem(ModBlocks.CONCRETE_COLORED_EXT_BRONZE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_ASBESTOS = register(BLOCK_TAB,"concrete_asbestos",
            () -> new BlockItem(ModBlocks.CONCRETE_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_REBAR = register(BLOCK_TAB,"concrete_rebar",
            () -> new BlockItem(ModBlocks.CONCRETE_REBAR.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_SUPER = register(BLOCK_TAB,"concrete_super",
            () -> new BlockItem(ModBlocks.CONCRETE_SUPER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_SUPER_BROKEN = register(BLOCK_TAB,"concrete_super_broken",
            () -> new BlockItem(ModBlocks.CONCRETE_SUPER_BROKEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_PILLAR = register(BLOCK_TAB,"concrete_pillar",
            () -> new BlockItem(ModBlocks.CONCRETE_PILLAR.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_CONCRETE_MARKED = register(BLOCK_TAB, "brick_concrete_marked",
            () -> new BlockItem(ModBlocks.BRICK_CONCRETE_MARKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> PIN = register(PARTS_TAB, "pin",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> KEY_RED = register(PARTS_TAB, "key_red",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> KEY_RED_CRACKED = register(PARTS_TAB, "key_red_cracked",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> KEY_FAKE = register(PARTS_TAB, "key_fake",
            () -> new ItemKey(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> KEY = register(CONSUMABLE_TAB, "key",
            () -> new ItemKey(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> TRAPDOOR_STEEL = register(MACHINE_TAB, "trapdoor_steel",
            () -> new BlockItem(ModBlocks.TRAPDOOR_STEEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> DOOR_METAL_ITEM = register(MACHINE_TAB, "door_metal",
            () -> new BlockItem(ModBlocks.DOOR_METAL.get(), new Item.Properties()));

    public static final RegistryObject<Item> DOOR_OFFICE_ITEM = register(MACHINE_TAB,"door_office",
            () -> new BlockItem(ModBlocks.DOOR_OFFICE.get(), new Item.Properties()));

    public static final RegistryObject<Item> DOOR_BUNKER_ITEM = register(MACHINE_TAB,"door_bunker",
            () -> new BlockItem(ModBlocks.DOOR_BUNKER.get(), new Item.Properties()));

    public static final RegistryObject<Item> DOOR_RED_ITEM = register(MACHINE_TAB,"door_red",
            () -> new BlockItem(ModBlocks.DOOR_RED.get(), new Item.Properties()));

    public static final RegistryObject<Item> TRANSITION_SEAL = register(MACHINE_TAB, "transition_seal",
            () -> new ItemDoorGeneric(ModBlocks.TRANSITION_SEAL.get(), new Item.Properties()));

    public static final RegistryObject<Item> VERTICAL_BLAST_DOOR = register(MACHINE_TAB, "blast_door",
            () -> new ItemDoorGeneric(ModBlocks.VERTICAL_BLAST_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> SLIDING_BLAST_DOOR = register(MACHINE_TAB, "sliding_blast_door",
            () -> new ItemDoorGeneric(ModBlocks.SLIDING_BLAST_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> FIRE_DOOR = register(MACHINE_TAB, "fire_door",
            () -> new ItemDoorGeneric(ModBlocks.FIRE_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> SILO_HATCH = register(MACHINE_TAB, "silo_hatch",
            () -> new ItemDoorGeneric(ModBlocks.SILO_HATCH.get(), new Item.Properties()));

    public static final RegistryObject<Item> SILO_HATCH_LARGE = register(MACHINE_TAB, "silo_hatch_large",
            () -> new ItemDoorGeneric(ModBlocks.SILO_HATCH_LARGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SECURE_ACCESS_DOOR = register(MACHINE_TAB, "secure_access_door",
            () -> new ItemDoorGeneric(ModBlocks.SECURE_ACCESS_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> LARGE_VEHICLE_DOOR = register(MACHINE_TAB, "large_vehicle_door",
            () -> new ItemDoorGeneric(ModBlocks.LARGE_VEHICLE_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> QE_CONTAINMENT = register(MACHINE_TAB, "qe_containment",
            () -> new ItemDoorGeneric(ModBlocks.QE_CONTAINMENT.get(), new Item.Properties()));

    public static final RegistryObject<Item> QE_SLIDING_DOOR = register(MACHINE_TAB, "qe_sliding_door",
            () -> new ItemDoorGeneric(ModBlocks.QE_SLIDING_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> ROUND_AIRLOCK_DOOR = register(MACHINE_TAB, "round_airlock_door",
            () -> new ItemDoorGeneric(ModBlocks.ROUND_AIRLOCK_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> SLIDING_SEAL_DOOR = register(MACHINE_TAB, "sliding_seal_door",
            () -> new ItemDoorGeneric(ModBlocks.SLIDING_SEAL_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> WATER_DOOR = register(MACHINE_TAB, "water_door",
            () -> new ItemDoorGeneric(ModBlocks.WATER_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> CARGO_DOOR = register(MACHINE_TAB, "cargo_door",
            () -> new ItemDoorGeneric(ModBlocks.CARGO_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> VAULT_DOOR = register(MACHINE_TAB, "vault_door",
            () -> new ItemDoorGeneric(ModBlocks.VAULT_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> BATTERY_CREATIVE = register(PARTS_TAB, "battery_creative",
            () -> new ItemBatteryCreative(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUCLEAR_WASTE_TINY = register(PARTS_TAB, "nuclear_waste_tiny",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOLT_STEEL = register(PARTS_TAB, "bolt_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOLT_LEAD = register(PARTS_TAB, "bolt_lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOLT_TUNGSTEN = register(PARTS_TAB, "bolt_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOLT_DURA_STEEL = register(PARTS_TAB, "bolt_dura_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LEGACY_GEAR_LARGE = register("gear_large",
            () -> new ItemGear(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WIRING_RED_COPPER = register(MACHINE_TAB,"tools/wiring_red_copper",
                    () -> new ItemWiring(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SCRAPS = register("scraps",
            () -> new ItemScraps(new Item.Properties()),
            ItemModelType.PROPERTY_VARIANTS, "hbm:scrap_type",
            new String[]{"scraps", "scraps_liquid", "scraps_additive", "scraps_bismuth"});


    public static final List<RegistryObject<Item>> SIREN_TRACKS = Arrays.stream(ItemCassette.Track.values())
            .map(track -> register(TEMPLATE_TAB, "siren_track_" + track.id(),
                    () -> new ItemCassette(track), ItemModelType.GENERATED_LAYERED,
                    "cassette", "cassette_overlay"))
            .toList();

    public static final RegistryObject<Item> MOLD_NUGGET = register(TEMPLATE_TAB, "mold_nugget",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.NUGGET), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_BILLET = register(TEMPLATE_TAB, "mold_billet",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.BILLET), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_INGOT = register(TEMPLATE_TAB, "mold_ingot",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.INGOT), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_PLATE = register(TEMPLATE_TAB, "mold_plate",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.PLATE), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_WIRE = register(TEMPLATE_TAB, "mold_wire",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.WIRE), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_PLATE_CAST = register(TEMPLATE_TAB, "mold_plate_cast",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.PLATE_CAST), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_WIRE_DENSE = register(TEMPLATE_TAB, "mold_wire_dense",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.WIRE_DENSE), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_BLADE = register(TEMPLATE_TAB, "mold_blade",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.BLADE), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_BLADES = register(TEMPLATE_TAB, "mold_blades",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.BLADES), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_STAMP = register(TEMPLATE_TAB, "mold_stamp",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.STAMP), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_SHELL = register(TEMPLATE_TAB, "mold_shell",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.SHELL), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_PIPE = register(TEMPLATE_TAB, "mold_pipe",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.PIPE), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_PIPES = register(TEMPLATE_TAB, "mold_pipes",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.PIPES), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_INGOTS = register(TEMPLATE_TAB, "mold_ingots",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.INGOTS), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_PLATES = register(TEMPLATE_TAB, "mold_plates",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.PLATES), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_PLATES_CAST = register(TEMPLATE_TAB, "mold_plates_cast",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.PLATES_CAST), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_WIRES_DENSE = register(TEMPLATE_TAB, "mold_wires_dense",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.WIRES_DENSE), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_BLOCK = register(TEMPLATE_TAB, "mold_block",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.BLOCK), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_BARREL_LIGHT = register(TEMPLATE_TAB, "mold_barrel_light",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.BARREL_LIGHT), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_BARREL_HEAVY = register(TEMPLATE_TAB, "mold_barrel_heavy",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.BARREL_HEAVY), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_RECEIVER_LIGHT = register(TEMPLATE_TAB, "mold_receiver_light",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.RECEIVER_LIGHT), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_RECEIVER_HEAVY = register(TEMPLATE_TAB, "mold_receiver_heavy",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.RECEIVER_HEAVY), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_MECHANISM = register(TEMPLATE_TAB, "mold_mechanism",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.MECHANISM), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_STOCK = register(TEMPLATE_TAB, "mold_stock",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.STOCK), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_C9 = register(TEMPLATE_TAB, "mold_c9",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.C9), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_C50 = register(TEMPLATE_TAB, "mold_c50",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.C50), ItemModelType.GENERATED);
    public static final RegistryObject<Item> MOLD_GRIP = register(TEMPLATE_TAB, "mold_grip",
            () -> new ItemMold(new Item.Properties(), ItemMold.MoldType.GRIP), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MOLD_BASE = register(PARTS_TAB,"mold_base",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLADE_TITANIUM = register(PARTS_TAB,"blade_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> BLADE_TUNGSTEN = register(PARTS_TAB,"blade_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLADES_STEEL = register(PARTS_TAB,"blades_steel",
            () -> new ItemBlades(new Item.Properties(), 200), ItemModelType.GENERATED);
    public static final RegistryObject<Item> BLADES_TITANIUM = register(PARTS_TAB,"blades_titanium",
            () -> new ItemBlades(new Item.Properties(), 350), ItemModelType.GENERATED);
    public static final RegistryObject<Item> BLADES_ADVANCED_ALLOY = register(PARTS_TAB,"blades_advanced_alloy",
            () -> new ItemBlades(new Item.Properties(), 700), ItemModelType.GENERATED);
    public static final RegistryObject<Item> BLADES_DESH = register(PARTS_TAB,"blades_desh",
            () -> new ItemBlades(new Item.Properties(), 0), ItemModelType.GENERATED);

    public static final RegistryObject<Item> DUCTTAPE = register(PARTS_TAB, "duct_tape",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SC_TECHNETIUM = register("battery_sc_technetium",
            () -> new ItemSelfcharger(500, new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SC_PLUTONIUM = register("battery_sc_plutonium",
            () -> new ItemSelfcharger(1000, new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SC_WASTE = register("battery_sc_waste",
            () -> new ItemSelfcharger(150, new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SC_RADIUM = register("battery_sc_radium",
            () -> new ItemSelfcharger(200, new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SC_POLONIUM = register("battery_sc_polonium",
            () -> new ItemSelfcharger(1250, new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SC_COBALT = register("battery_sc_cobalt",
            () -> new ItemSelfcharger(750, new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SC_GOLD = register("battery_sc_gold",
            () -> new ItemSelfcharger(1500, new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SC_LEAD = register("battery_sc_lead",
            () -> new ItemSelfcharger(2000, new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SC_AMERICIUM = register("battery_sc_americium",
            () -> new ItemSelfcharger(2500, new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SC_EMPTY = register(PARTS_TAB, "battery_sc_empty",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BALL_TNT = register(PARTS_TAB, "ball_tnt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BALL_DYNAMITE = register(PARTS_TAB, "ball_dynamite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PISTON_SET_STEEL = register(PARTS_TAB, "piston_set_steel",
            () -> new com.hbm.items.machine.ItemPistons(new Item.Properties(), com.hbm.items.machine.ItemPistons.EnumPistonType.STEEL), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PISTON_SET_DURA = register(PARTS_TAB, "piston_set_dura",
            () -> new com.hbm.items.machine.ItemPistons(new Item.Properties(), com.hbm.items.machine.ItemPistons.EnumPistonType.DURA), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PISTON_SET_DESH = register(PARTS_TAB, "piston_set_desh",
            () -> new com.hbm.items.machine.ItemPistons(new Item.Properties(), com.hbm.items.machine.ItemPistons.EnumPistonType.DESH), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PISTON_SET_STARMETAL = register(PARTS_TAB, "piston_set_starmetal",
            () -> new com.hbm.items.machine.ItemPistons(new Item.Properties(), com.hbm.items.machine.ItemPistons.EnumPistonType.STARMETAL), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PISTON_PNEUMATIC = register(PARTS_TAB, "piston_pneumatic",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PISTON_HYDRAULIC = register(PARTS_TAB, "piston_hydraulic",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PISTON_ELECTRIC = register(PARTS_TAB, "piston_electric",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LDE = register(PARTS_TAB, "low_density_element",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HDE = register(PARTS_TAB, "heavy_duty_element",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BALL_TATB = register(PARTS_TAB, "ball_tatb",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FUEL_TANK_SMALL = register(PARTS_TAB, "fuel_tank_small",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FUEL_TANK_MEDIUM = register(PARTS_TAB, "fuel_tank_medium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FUEL_TANK_LARGE = register(PARTS_TAB, "fuel_tank_large",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> THRUSTER_SMALL = register(PARTS_TAB, "thruster_small",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> THRUSTER_MEDIUM = register(PARTS_TAB, "thruster_medium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> THRUSTER_LARGE = register(PARTS_TAB, "thruster_large",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_HEAD_MAPPER = register(PARTS_TAB, "sat_head_mapper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_HEAD_SCANNER = register(PARTS_TAB, "sat_head_scanner",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_HEAD_RADAR = register(PARTS_TAB, "sat_head_radar",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_HEAD_LASER = register(PARTS_TAB, "sat_head_laser",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_HEAD_RESONATOR = register(PARTS_TAB, "sat_head_resonator",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MISSILE_ASSEMBLY = register(PARTS_TAB, "missile_assembly",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MISSILE_TEST = register(MISSILE_TAB, "missile_test",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_GENERIC = register(MISSILE_TAB, "missile_generic",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.V2, ItemMissile.MissileTier.TIER1),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_ANTI_BALLISTIC = register(MISSILE_TAB, "missile_anti_ballistic",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.ABM, ItemMissile.MissileTier.TIER1),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_INCENDIARY = register(MISSILE_TAB, "missile_incendiary",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.V2, ItemMissile.MissileTier.TIER1),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_CLUSTER = register(MISSILE_TAB, "missile_cluster",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.V2, ItemMissile.MissileTier.TIER1),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_BUSTER = register(MISSILE_TAB, "missile_buster",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.V2, ItemMissile.MissileTier.TIER1),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_DECOY = register(MISSILE_TAB, "missile_decoy",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.V2, ItemMissile.MissileTier.TIER1),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_STRONG = register(MISSILE_TAB, "missile_strong",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER2),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_INCENDIARY_STRONG = register(MISSILE_TAB, "missile_incendiary_strong",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER2),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_CLUSTER_STRONG = register(MISSILE_TAB, "missile_cluster_strong",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER2),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_BUSTER_STRONG = register(MISSILE_TAB, "missile_buster_strong",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER2),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_EMP_STRONG = register(MISSILE_TAB, "missile_emp_strong",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER2),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_BURST = register(MISSILE_TAB, "missile_burst",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.HUGE, ItemMissile.MissileTier.TIER3),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_INFERNO = register(MISSILE_TAB, "missile_inferno",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.HUGE, ItemMissile.MissileTier.TIER3),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_RAIN = register(MISSILE_TAB, "missile_rain",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.HUGE, ItemMissile.MissileTier.TIER3),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_DRILL = register(MISSILE_TAB, "missile_drill",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.HUGE, ItemMissile.MissileTier.TIER3),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_NUCLEAR = register(MISSILE_TAB, "missile_nuclear",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.ATLAS, ItemMissile.MissileTier.TIER4),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_NUCLEAR_CLUSTER = register(MISSILE_TAB, "missile_nuclear_cluster",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.ATLAS, ItemMissile.MissileTier.TIER4),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_VOLCANO = register(MISSILE_TAB, "missile_volcano",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.ATLAS, ItemMissile.MissileTier.TIER4),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_DOOMSDAY = register(MISSILE_TAB, "missile_doomsday",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.ATLAS, ItemMissile.MissileTier.TIER4),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_DOOMSDAY_RUSTED = register(MISSILE_TAB, "missile_doomsday_rusted",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.ATLAS, ItemMissile.MissileTier.TIER4).notLaunchable(),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_TAINT = register(MISSILE_TAB, "missile_taint",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_MICRO = register(MISSILE_TAB, "missile_micro",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_BHOLE = register(MISSILE_TAB, "missile_bhole",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_SCHRABIDIUM = register(MISSILE_TAB, "missile_schrabidium",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_EMP = register(MISSILE_TAB, "missile_emp",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_SHUTTLE = register(MISSILE_TAB, "missile_shuttle",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.OTHER, ItemMissile.MissileTier.TIER3, ItemMissile.MissileFuel.KEROSENE_PEROXIDE),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MISSILE_STEALTH = register(MISSILE_TAB, "missile_stealth",
            () -> new ItemMissile(new Item.Properties().stacksTo(1), ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER1),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> WARHEAD_GENERIC_SMALL = register(PARTS_TAB, "warhead_generic_small",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_GENERIC_MEDIUM = register(PARTS_TAB, "warhead_generic_medium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_GENERIC_LARGE = register(PARTS_TAB, "warhead_generic_large",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_INCENDIARY_SMALL = register(PARTS_TAB, "warhead_incendiary_small",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_INCENDIARY_MEDIUM = register(PARTS_TAB, "warhead_incendiary_medium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_INCENDIARY_LARGE = register(PARTS_TAB, "warhead_incendiary_large",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_CLUSTER_SMALL = register(PARTS_TAB, "warhead_cluster_small",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_CLUSTER_MEDIUM = register(PARTS_TAB, "warhead_cluster_medium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_CLUSTER_LARGE = register(PARTS_TAB, "warhead_cluster_large",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_BUSTER_SMALL = register(PARTS_TAB, "warhead_buster_small",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_BUSTER_MEDIUM = register(PARTS_TAB, "warhead_buster_medium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_BUSTER_LARGE = register(PARTS_TAB, "warhead_buster_large",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_NUCLEAR = register(PARTS_TAB, "warhead_nuclear",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_MIRV = register(PARTS_TAB, "warhead_mirv",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WARHEAD_VOLCANO = register(PARTS_TAB, "warhead_volcano",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_MAPPER = register(MISSILE_TAB, "sat_mapper",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_SCANNER = register(MISSILE_TAB, "sat_scanner",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_RADAR = register(MISSILE_TAB, "sat_radar",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_LASER = register(MISSILE_TAB, "sat_laser",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_FOEQ = register(MISSILE_TAB, "sat_foeq",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_RESONATOR = register(MISSILE_TAB, "sat_resonator",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_MINER = register(MISSILE_TAB, "sat_miner",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_LUNAR_MINER = register(MISSILE_TAB, "sat_lunar_miner",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_GERALD = register(MISSILE_TAB, "sat_gerald",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_SCIENCE = register(MISSILE_TAB, "sat_science",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_DETECTOR = register(MISSILE_TAB, "sat_detector",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_RAY_SCAN = register(MISSILE_TAB, "sat_ray_scan",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_SCIENCE_SENSOR = register(MISSILE_TAB, "sat_science_sensor",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_SCIENCE_ASSEMBLER = register(MISSILE_TAB, "sat_science_assembler",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_PRECISION_LASER = register(MISSILE_TAB, "sat_precision_laser",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_ASAT = register(MISSILE_TAB, "sat_asat",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_ASAT_AMMO = register(MISSILE_TAB, "sat_asat_ammo",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_DEATH_RAY = register(MISSILE_TAB, "sat_death_ray",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_COORD = register(MISSILE_TAB, "sat_coord",
            () -> new ItemSatInterface(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_CHIP = register(MISSILE_TAB, "sat_chip",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_RELAY = register(MISSILE_TAB, "sat_relay",
            () -> new ItemSatChip(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAT_BASE = register(MISSILE_TAB, "sat_base",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_CHARGED = register(PARTS_TAB, "pellet_charged",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);



    public static final RegistryObject<Item> PELLET_BUCKSHOT = register(PARTS_TAB, "pellet_buckshot",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_GAS = register(PARTS_TAB, "pellet_gas",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_CLUSTER = register(PARTS_TAB, "pellet_cluster",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_BAKELITE = register(PARTS_TAB, "part_grip_bakelite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_DESH = register(PARTS_TAB, "part_grip_desh",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_DURA_STEEL = register(PARTS_TAB, "part_grip_dura_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_GUNMETAL = register(PARTS_TAB, "part_grip_gunmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_POLYCARBONATE = register(PARTS_TAB, "part_grip_polycarbonate",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_IVORY = register(PARTS_TAB, "part_grip_ivory",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_POLYMER = register(PARTS_TAB, "part_grip_polymer",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_PVC = register(PARTS_TAB, "part_grip_pvc",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_RUBBER = register(PARTS_TAB, "part_grip_rubber",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_SATURNITE = register(PARTS_TAB, "part_grip_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_STEEL = register(PARTS_TAB, "part_grip_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_WEAPON_STEEL = register(PARTS_TAB, "part_grip_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GRIP_WOOD = register(PARTS_TAB, "part_grip_wood",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_STOCK_BAKELITE = register(PARTS_TAB, "part_stock_bakelite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_STOCK_DESH = register(PARTS_TAB, "part_stock_desh",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_STOCK_GUNMETAL = register(PARTS_TAB, "part_stock_gunmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_STOCK_POLYCARBONATE = register(PARTS_TAB, "part_stock_polycarbonate",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_STOCK_POLYMER = register(PARTS_TAB, "part_stock_polymer",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_STOCK_PVC = register(PARTS_TAB, "part_stock_pvc",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_STOCK_SATURNITE = register(PARTS_TAB, "part_stock_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_STOCK_WEAPON_STEEL = register(PARTS_TAB, "part_stock_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_STOCK_WOOD = register(PARTS_TAB, "part_stock_wood",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_BARREL_CADMIUM_STEEL = register(PARTS_TAB, "heavy_barrel_cadmium_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_BARREL_DESH = register(PARTS_TAB, "heavy_barrel_desh",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_BARREL_DURA_STEEL = register(PARTS_TAB, "heavy_barrel_dura_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_BARREL_FERROURANIUM = register(PARTS_TAB, "heavy_barrel_ferrouranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_BARREL_GUNMETAL = register(PARTS_TAB, "heavy_barrel_gunmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_BARREL_STEEL = register(PARTS_TAB, "heavy_barrel_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_BARREL_TECHNETIUM = register(PARTS_TAB, "heavy_barrel_technetium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_BARREL_SATURNITE = register(PARTS_TAB, "heavy_barrel_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_BARREL_WEAPON_STEEL = register(PARTS_TAB, "heavy_barrel_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_BARREL_ARSENIC_BRONZE = register(PARTS_TAB, "light_barrel_arsenic_bronze",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_BARREL_BISMUTH_BRONZE = register(PARTS_TAB, "light_barrel_bismuth_bronze",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_BARREL_CADMIUM_STEEL = register(PARTS_TAB, "light_barrel_cadmium_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_BARREL_DESH = register(PARTS_TAB, "light_barrel_desh",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_BARREL_DURA_STEEL = register(PARTS_TAB, "light_barrel_dura_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_BARREL_GUNMETAL = register(PARTS_TAB, "light_barrel_gunmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_BARREL_SATURNITE = register(PARTS_TAB, "light_barrel_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_BARREL_STEEL = register(PARTS_TAB, "light_barrel_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_BARREL_TECHNETIUM = register(PARTS_TAB, "light_barrel_technetium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_BARREL_WEAPON_STEEL = register(PARTS_TAB, "light_barrel_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GUN_MECHANISM_GUNMETAL = register(PARTS_TAB, "gun_mechanism_gunmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GUN_MECHANISM_SATURNITE = register(PARTS_TAB, "gun_mechanism_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GUN_MECHANISM_WEAPON_STEEL = register(PARTS_TAB, "gun_mechanism_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_RECEIVER_ARSENIC_BRONZE = register(PARTS_TAB, "heavy_receiver_arsenic_bronze",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_RECEIVER_BISMUTH_BRONZE = register(PARTS_TAB, "heavy_receiver_bismuth_bronze",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_RECEIVER_CADMIUM_STEEL = register(PARTS_TAB, "heavy_receiver_cadmium_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_RECEIVER_DURA_STEEL = register(PARTS_TAB, "heavy_receiver_dura_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_RECEIVER_FERROURANIUM = register(PARTS_TAB, "heavy_receiver_ferrouranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_RECEIVER_GUNMETAL = register(PARTS_TAB, "heavy_receiver_gunmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_RECEIVER_SATURNITE = register(PARTS_TAB, "heavy_receiver_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_RECEIVER_TECHNETIUM = register(PARTS_TAB, "heavy_receiver_technetium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEAVY_RECEIVER_WEAPON_STEEL = register(PARTS_TAB, "heavy_receiver_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_RECEIVER_ARSENIC_BRONZE = register(PARTS_TAB, "light_receiver_arsenic_bronze",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_RECEIVER_BISMUTH_BRONZE = register(PARTS_TAB, "light_receiver_bismuth_bronze",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_RECEIVER_CADMIUM_STEEL = register(PARTS_TAB, "light_receiver_cadmium_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_RECEIVER_DESH = register(PARTS_TAB, "light_receiver_desh",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_RECEIVER_DURA_STEEL = register(PARTS_TAB, "light_receiver_dura_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_RECEIVER_GUNMETAL = register(PARTS_TAB, "light_receiver_gunmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_RECEIVER_SATURNITE = register(PARTS_TAB, "light_receiver_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_RECEIVER_STEEL = register(PARTS_TAB, "light_receiver_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_RECEIVER_TECHNETIUM = register(PARTS_TAB, "light_receiver_technetium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> LIGHT_RECEIVER_WEAPON_STEEL = register(PARTS_TAB, "light_receiver_weapon_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    // Weapon Mod Calibers
    public static final RegistryObject<Item> WEAPON_MOD_CALIBER_P9 = register(PARTS_TAB, "weapon_mod_caliber_p9",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_CALIBER_P45 = register(PARTS_TAB, "weapon_mod_caliber_p45",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_CALIBER_P22 = register(PARTS_TAB, "weapon_mod_caliber_p22",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_CALIBER_M357 = register(PARTS_TAB, "weapon_mod_caliber_m357",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_CALIBER_M44 = register(PARTS_TAB, "weapon_mod_caliber_m44",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_CALIBER_R556 = register(PARTS_TAB, "weapon_mod_caliber_r556",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_CALIBER_R762 = register(PARTS_TAB, "weapon_mod_caliber_r762",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_CALIBER_BMG50 = register(PARTS_TAB, "weapon_mod_caliber_bmg50",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    // Weapon Mod Specials
    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_SILENCER = register(PARTS_TAB, "weapon_mod_special_silencer",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_SCOPE = register(PARTS_TAB, "weapon_mod_special_scope",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_SAW = register(PARTS_TAB, "weapon_mod_special_saw",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_GREASEGUN = register(PARTS_TAB, "weapon_mod_special_greasegun",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_SLOWDOWN = register(PARTS_TAB, "weapon_mod_special_slowdown",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_SPEEDUP = register(PARTS_TAB, "weapon_mod_special_speedup",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_CHOKE = register(PARTS_TAB, "weapon_mod_special_choke",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_SPEEDLOADER = register(PARTS_TAB, "weapon_mod_special_speedloader",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_FURNITURE_GREEN = register(PARTS_TAB, "weapon_mod_special_furniture_green",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_FURNITURE_BLACK = register(PARTS_TAB, "weapon_mod_special_furniture_black",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_BAYONET = register(PARTS_TAB, "weapon_mod_special_bayonet",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_STACK_MAG = register(PARTS_TAB, "weapon_mod_special_stack_mag",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_SKIN_SATURNITE = register(PARTS_TAB, "weapon_mod_special_skin_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_LAS_SHOTGUN = register(PARTS_TAB, "weapon_mod_special_las_shotgun",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_LAS_CAPACITOR = register(PARTS_TAB, "weapon_mod_special_las_capacitor",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_LAS_AUTO = register(PARTS_TAB, "weapon_mod_special_las_auto",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_NICKEL = register(PARTS_TAB, "weapon_mod_special_nickel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_DOUBLOONS = register(PARTS_TAB, "weapon_mod_special_doubloons",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_MAGNET = register(PARTS_TAB, "weapon_mod_magnet",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SIFTER = register(PARTS_TAB, "weapon_mod_sifter",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_CANISTERS = register(PARTS_TAB, "weapon_mod_canisters",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_DRILL_HSS = register(PARTS_TAB, "weapon_mod_special_drill_hss",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_DRILL_WEAPONSTEEL = register(PARTS_TAB, "weapon_mod_special_drill_weaponsteel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_DRILL_TCALLOY = register(PARTS_TAB, "weapon_mod_special_drill_tcalloy",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_DRILL_SATURNITE = register(PARTS_TAB, "weapon_mod_special_drill_saturnite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_ENGINE_DIESEL = register(PARTS_TAB, "weapon_mod_special_engine_diesel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_ENGINE_AVIATION = register(PARTS_TAB, "weapon_mod_special_engine_aviation",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_ENGINE_ELECTRIC = register(PARTS_TAB, "weapon_mod_special_engine_electric",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_SPECIAL_ENGINE_TURBO = register(PARTS_TAB, "weapon_mod_special_engine_turbo",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SECRET_CANISTER = register(PARTS_TAB, "secret_canister",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SECRET_CONTROLLER = register(PARTS_TAB, "secret_controller",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SECRET_SELENIUM_STEEL = register(PARTS_TAB, "secret_selenium_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SECRET_ABERRATOR = register(PARTS_TAB, "secret_aberrator",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SECRET_FOLLY = register(PARTS_TAB, "secret_folly",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_IRON_DAMAGE = register(PARTS_TAB, "weapon_mod_generic_iron_damage",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_IRON_DURA = register(PARTS_TAB, "weapon_mod_generic_iron_dura",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_STEEL_DAMAGE = register(PARTS_TAB, "weapon_mod_generic_steel_damage",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_STEEL_DURA = register(PARTS_TAB, "weapon_mod_generic_steel_dura",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_DURA_DAMAGE = register(PARTS_TAB, "weapon_mod_generic_dura_damage",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_DURA_DURA = register(PARTS_TAB, "weapon_mod_generic_dura_dura",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_DESH_DAMAGE = register(PARTS_TAB, "weapon_mod_generic_desh_damage",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_DESH_DURA = register(PARTS_TAB, "weapon_mod_generic_desh_dura",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_WSTEEL_DAMAGE = register(PARTS_TAB, "weapon_mod_generic_wsteel_damage",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_WSTEEL_DURA = register(PARTS_TAB, "weapon_mod_generic_wsteel_dura",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_FERRO_DAMAGE = register(PARTS_TAB, "weapon_mod_generic_ferro_damage",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_FERRO_DURA = register(PARTS_TAB, "weapon_mod_generic_ferro_dura",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_TCALLOY_DAMAGE = register(PARTS_TAB, "weapon_mod_generic_tcalloy_damage",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_TCALLOY_DURA = register(PARTS_TAB, "weapon_mod_generic_tcalloy_dura",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_BIGMT_DAMAGE = register(PARTS_TAB, "weapon_mod_generic_bigmt_damage",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_BIGMT_DURA = register(PARTS_TAB, "weapon_mod_generic_bigmt_dura",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_BRONZE_DAMAGE = register(PARTS_TAB, "weapon_mod_generic_bronze_damage",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WEAPON_MOD_GENERIC_BRONZE_DURA = register(PARTS_TAB, "weapon_mod_generic_bronze_dura",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MISSILE_CUSTOM = register(MISSILE_TAB, "missile_custom",
            () -> new ItemCustomMissile(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    // MP Thrusters - Size 10
    public static final RegistryObject<Item> MP_THRUSTER_10_KEROSENE = register(MISSILE_TAB, "mp_thruster_10_kerosene",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(10F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_10_kerosene");

    public static final RegistryObject<Item> MP_THRUSTER_10_SOLID = register(MISSILE_TAB, "mp_thruster_10_solid",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(15F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_10_solid");

    public static final RegistryObject<Item> MP_THRUSTER_10_XENON = register(MISSILE_TAB, "mp_thruster_10_xenon",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.XENON, 1F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(5F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_10_xenon");

    // MP Thrusters - Size 15
    public static final RegistryObject<Item> MP_THRUSTER_15_KEROSENE = register(MISSILE_TAB, "mp_thruster_15_kerosene",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(15F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_kerosene");

    public static final RegistryObject<Item> MP_THRUSTER_15_KEROSENE_DUAL = register(MISSILE_TAB, "mp_thruster_15_kerosene_dual",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1F, 2.5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(15F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_kerosene_dual");

    public static final RegistryObject<Item> MP_THRUSTER_15_KEROSENE_TRIPLE = register(MISSILE_TAB, "mp_thruster_15_kerosene_triple",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1F, 5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(15F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_kerosene_triple");

    public static final RegistryObject<Item> MP_THRUSTER_15_SOLID = register(MISSILE_TAB, "mp_thruster_15_solid",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1F, 5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(20F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_solid");

    public static final RegistryObject<Item> MP_THRUSTER_15_SOLID_HEXADECUPLE = register(MISSILE_TAB, "mp_thruster_15_solid_hexadecuple",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1F, 5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(25F).setRarity(ItemCustomMissilePart.Rarity.UNCOMMON),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_solid_hexdecuple");

    public static final RegistryObject<Item> MP_THRUSTER_15_HYDROGEN = register(MISSILE_TAB, "mp_thruster_15_hydrogen",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.HYDROGEN, 1F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(20F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_kerosene");

    public static final RegistryObject<Item> MP_THRUSTER_15_HYDROGEN_DUAL = register(MISSILE_TAB, "mp_thruster_15_hydrogen_dual",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.HYDROGEN, 1F, 2.5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(15F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_kerosene_dual");

    public static final RegistryObject<Item> MP_THRUSTER_15_BALEFIRE_SHORT = register(MISSILE_TAB, "mp_thruster_15_balefire_short",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.BALEFIRE, 1F, 5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(25F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_balefire_short");

    public static final RegistryObject<Item> MP_THRUSTER_15_BALEFIRE = register(MISSILE_TAB, "mp_thruster_15_balefire",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.BALEFIRE, 1F, 5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(25F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_balefire");

    public static final RegistryObject<Item> MP_THRUSTER_15_BALEFIRE_LARGE = register(MISSILE_TAB, "mp_thruster_15_balefire_large",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.BALEFIRE, 1F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(35F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_balefire_large");

    public static final RegistryObject<Item> MP_THRUSTER_15_BALEFIRE_LARGE_RAD = register(MISSILE_TAB, "mp_thruster_15_balefire_large_rad",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.BALEFIRE, 1F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(35F).setAuthor("The Master").setRarity(ItemCustomMissilePart.Rarity.UNCOMMON),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_15_balefire_large");

    // MP Thrusters - Size 20
    public static final RegistryObject<Item> MP_THRUSTER_20_KEROSENE = register(MISSILE_TAB, "mp_thruster_20_kerosene",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1F, 100F, ItemCustomMissilePart.PartSize.SIZE_20).setHealth(30F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_20_kerosene");

    public static final RegistryObject<Item> MP_THRUSTER_20_KEROSENE_DUAL = register(MISSILE_TAB, "mp_thruster_20_kerosene_dual",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1F, 100F, ItemCustomMissilePart.PartSize.SIZE_20).setHealth(30F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_20_kerosene_dual");

    public static final RegistryObject<Item> MP_THRUSTER_20_KEROSENE_TRIPLE = register(MISSILE_TAB, "mp_thruster_20_kerosene_triple",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1F, 100F, ItemCustomMissilePart.PartSize.SIZE_20).setHealth(30F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_20_kerosene_triple");

    public static final RegistryObject<Item> MP_THRUSTER_20_SOLID = register(MISSILE_TAB, "mp_thruster_20_solid",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1F, 100F, ItemCustomMissilePart.PartSize.SIZE_20).setHealth(35F).setWittyText("It's basically just a big hole at the end of the fuel tank."),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_20_solid");

    public static final RegistryObject<Item> MP_THRUSTER_20_SOLID_MULTI = register(MISSILE_TAB, "mp_thruster_20_solid_multi",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1F, 100F, ItemCustomMissilePart.PartSize.SIZE_20).setHealth(35F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_20_solid_multi");

    public static final RegistryObject<Item> MP_THRUSTER_20_SOLID_MULTIER = register(MISSILE_TAB, "mp_thruster_20_solid_multier",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1F, 100F, ItemCustomMissilePart.PartSize.SIZE_20).setHealth(35F).setWittyText("Did I miscount? Hope not."),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_t_20_solid_multi");

    // MP Stability - Size 10
    public static final RegistryObject<Item> MP_STABILITY_10_FLAT = register(MISSILE_TAB, "mp_stability_10_flat",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeStability(0.5F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(10F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_s_10_flat");

    public static final RegistryObject<Item> MP_STABILITY_10_CRUISE = register(MISSILE_TAB, "mp_stability_10_cruise",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeStability(0.25F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(5F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_s_10_cruise");

    public static final RegistryObject<Item> MP_STABILITY_10_SPACE = register(MISSILE_TAB, "mp_stability_10_space",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeStability(0.35F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(5F).setRarity(ItemCustomMissilePart.Rarity.COMMON).setWittyText("Standing there alone, the ship is waiting / All systems are go, are you sure?"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_s_10_space");

    // MP Stability - Size 15
    public static final RegistryObject<Item> MP_STABILITY_15_FLAT = register(MISSILE_TAB, "mp_stability_15_flat",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeStability(0.5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(10F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_s_15_flat");

    public static final RegistryObject<Item> MP_STABILITY_15_THIN = register(MISSILE_TAB, "mp_stability_15_thin",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeStability(0.35F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(5F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_s_15_thin");

    public static final RegistryObject<Item> MP_STABILITY_15_SOYUZ = register(MISSILE_TAB, "mp_stability_15_soyuz",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeStability(0.25F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(15F).setRarity(ItemCustomMissilePart.Rarity.COMMON).setWittyText("Союз!"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_s_15_soyuz");

    // MP Stability - Size 20
    public static final RegistryObject<Item> MP_STABILITY_20_FLAT = register(MISSILE_TAB, "mp_stability_20_flat",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeStability(0.5F, ItemCustomMissilePart.PartSize.SIZE_20),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_s_20");

    // MP Fuselage - Size 10 Kerosene
    public static final RegistryObject<Item> MP_FUSELAGE_10_KEROSENE = register(MISSILE_TAB, "mp_fuselage_10_kerosene",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(20F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_KEROSENE_CAMO = register(MISSILE_TAB, "mp_fuselage_10_kerosene_camo",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(20F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Camo"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_KEROSENE_DESERT = register(MISSILE_TAB, "mp_fuselage_10_kerosene_desert",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(20F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Desert Camo"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_KEROSENE_SKY = register(MISSILE_TAB, "mp_fuselage_10_kerosene_sky",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(20F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Sky Camo"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_KEROSENE_FLAMES = register(MISSILE_TAB, "mp_fuselage_10_kerosene_flames",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(20F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setTitle("Sick Flames"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_KEROSENE_INSULATION = register(MISSILE_TAB, "mp_fuselage_10_kerosene_insulation",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(20F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Orange Insulation").setHealth(25F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_KEROSENE_SLEEK = register(MISSILE_TAB, "mp_fuselage_10_kerosene_sleek",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(20F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setTitle("IF-R&D").setHealth(35F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_KEROSENE_METAL = register(MISSILE_TAB, "mp_fuselage_10_kerosene_metal",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(20F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setTitle("Bolted Metal").setHealth(30F).setAuthor("Hoboy"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_KEROSENE_TAINT = register(MISSILE_TAB, "mp_fuselage_10_kerosene_taint",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(20F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("Sam").setTitle("Tainted"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    // MP Fuselage - Size 10 Solid
    public static final RegistryObject<Item> MP_FUSELAGE_10_SOLID = register(MISSILE_TAB, "mp_fuselage_10_solid",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(25F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_SOLID_FLAMES = register(MISSILE_TAB, "mp_fuselage_10_solid_flames",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(25F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setTitle("Sick Flames"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_SOLID_INSULATION = register(MISSILE_TAB, "mp_fuselage_10_solid_insulation",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(25F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Orange Insulation").setHealth(30F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_SOLID_SLEEK = register(MISSILE_TAB, "mp_fuselage_10_solid_sleek",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(25F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setTitle("IF-R&D").setHealth(35F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_SOLID_SOVIET_GLORY = register(MISSILE_TAB, "mp_fuselage_10_solid_soviet_glory",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(25F))
                    .setRarity(ItemCustomMissilePart.Rarity.EPIC).setAuthor("Hoboy").setHealth(35F).setTitle("Soviet Glory"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_SOLID_CATHEDRAL = register(MISSILE_TAB, "mp_fuselage_10_solid_cathedral",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(25F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setAuthor("Satan").setTitle("Unholy Cathedral").setWittyText("Quakeesque!"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_SOLID_MOONLIT = register(MISSILE_TAB, "mp_fuselage_10_solid_moonlit",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(25F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("The Master & Hoboy").setTitle("Moonlit"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_SOLID_BATTERY = register(MISSILE_TAB, "mp_fuselage_10_solid_battery",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(25F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("wolfmonster222").setHealth(30F).setTitle("Ecstatic").setWittyText("I got caught eating batteries again :("),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_SOLID_DURACELL = register(MISSILE_TAB, "mp_fuselage_10_solid_duracell",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 2500F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(25F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setAuthor("Hoboy").setTitle("Duracell").setHealth(30F).setWittyText("The crunchiest battery on the market!"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    // MP Fuselage - Size 10 Xenon
    public static final RegistryObject<Item> MP_FUSELAGE_10_XENON = register(MISSILE_TAB, "mp_fuselage_10_xenon",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.XENON, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(20F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_XENON_BHOLE = register(MISSILE_TAB, "mp_fuselage_10_xenon_bhole",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.XENON, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(20F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setAuthor("Sten89").setTitle("Morceus-1457"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_kerosene");

    // MP Fuselage - Size 10 Long Kerosene
    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE_CAMO = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene_camo",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Camo"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE_DESERT = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene_desert",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Desert Camo"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE_SKY = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene_sky",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Sky Camo"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE_FLAMES = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene_flames",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setTitle("Sick Flames"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE_INSULATION = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene_insulation",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Orange Insulation").setHealth(35F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE_SLEEK = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene_sleek",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setTitle("IF-R&D").setHealth(40F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE_METAL = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene_metal",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("Hoboy").setHealth(35F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE_DASH = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene_dash",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F))
                    .setRarity(ItemCustomMissilePart.Rarity.EPIC).setAuthor("Sam").setTitle("Dash").setWittyText("I wash my hands of it."),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE_TAINT = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene_taint",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("Sam").setTitle("Tainted"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_KEROSENE_VAP = register(MISSILE_TAB, "mp_fuselage_10_long_kerosene_vap",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setAuthor("Hoboy").setHealth(30F))
                    .setRarity(ItemCustomMissilePart.Rarity.EPIC).setAuthor("VT-6/24").setTitle("Minty Contrail").setWittyText("Upper rivet!"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    // MP Fuselage - Size 10 Long Solid
    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_SOLID = register(MISSILE_TAB, "mp_fuselage_10_long_solid",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(35F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_SOLID_FLAMES = register(MISSILE_TAB, "mp_fuselage_10_long_solid_flames",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(35F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setTitle("Sick Flames"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_SOLID_INSULATION = register(MISSILE_TAB, "mp_fuselage_10_long_solid_insulation",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(35F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Orange Insulation").setHealth(40F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_SOLID_SLEEK = register(MISSILE_TAB, "mp_fuselage_10_long_solid_sleek",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(35F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setTitle("IF-R&D").setHealth(45F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_SOLID_SOVIET_GLORY = register(MISSILE_TAB, "mp_fuselage_10_long_solid_soviet_glory",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(35F))
                    .setRarity(ItemCustomMissilePart.Rarity.EPIC).setAuthor("Hoboy").setHealth(45F).setTitle("Soviet Glory").setWittyText("Fully Automated Luxury Gay Space Communism!"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_SOLID_BULLET = register(MISSILE_TAB, "mp_fuselage_10_long_solid_bullet",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(35F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setAuthor("Sam").setTitle("Bullet Bill"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_LONG_SOLID_SILVERMOONLIGHT = register(MISSILE_TAB, "mp_fuselage_10_long_solid_silvermoonlight",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 5000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(35F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("The Master").setTitle("Silver Moonlight"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_long_kerosene");

    // MP Fuselage - Size 10 to 15
    public static final RegistryObject<Item> MP_FUSELAGE_10_15_KEROSENE = register(MISSILE_TAB, "mp_fuselage_10_15_kerosene",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 10000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(40F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_15_SOLID = register(MISSILE_TAB, "mp_fuselage_10_15_solid",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 10000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(40F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_15_HYDROGEN = register(MISSILE_TAB, "mp_fuselage_10_15_hydrogen",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.HYDROGEN, 10000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(40F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_10_15_BALEFIRE = register(MISSILE_TAB, "mp_fuselage_10_15_balefire",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.BALEFIRE, 10000F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(40F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_10_15_kerosene");

    // MP Fuselage - Size 15 Kerosene
    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE = register(MISSILE_TAB, "mp_fuselage_15_kerosene",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_CAMO = register(MISSILE_TAB, "mp_fuselage_15_kerosene_camo",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Camo"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_DESERT = register(MISSILE_TAB, "mp_fuselage_15_kerosene_desert",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Desert Camo"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_SKY = register(MISSILE_TAB, "mp_fuselage_15_kerosene_sky",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Sky Camo"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_INSULATION = register(MISSILE_TAB, "mp_fuselage_15_kerosene_insulation",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Orange Insulation").setHealth(55F).setWittyText("Rest in spaghetti Columbia :("),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_METAL = register(MISSILE_TAB, "mp_fuselage_15_kerosene_metal",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("Hoboy").setTitle("Bolted Metal").setHealth(60F).setWittyText("Metal frame with metal plating reinforced with bolted metal sheets and metal."),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_DECORATED = register(MISSILE_TAB, "mp_fuselage_15_kerosene_decorated",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("Hoboy").setTitle("Decorated").setHealth(60F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_STEAMPUNK = register(MISSILE_TAB, "mp_fuselage_15_kerosene_steampunk",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setAuthor("Hoboy").setTitle("Steampunk").setHealth(60F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_POLITE = register(MISSILE_TAB, "mp_fuselage_15_kerosene_polite",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.LEGENDARY).setAuthor("Hoboy").setTitle("Polite").setHealth(60F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_BLACKJACK = register(MISSILE_TAB, "mp_fuselage_15_kerosene_blackjack",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.LEGENDARY).setTitle("Queen Whiskey").setHealth(100F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_LAMBDA = register(MISSILE_TAB, "mp_fuselage_15_kerosene_lambda",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setAuthor("VT-6/24").setTitle("Lambda Complex").setHealth(75F).setWittyText("MAGNIFICENT MICROWAVE CASSEROLE"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_MINUTEMAN = register(MISSILE_TAB, "mp_fuselage_15_kerosene_minuteman",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("Spexta").setTitle("MX 1702"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_PIP = register(MISSILE_TAB, "mp_fuselage_15_kerosene_pip",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.EPIC).setAuthor("The Doctor").setTitle("LittlePip").setWittyText("31!"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_TAINT = register(MISSILE_TAB, "mp_fuselage_15_kerosene_taint",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("Sam").setTitle("Tainted").setWittyText("DUN-DUN!"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_KEROSENE_YUCK = register(MISSILE_TAB, "mp_fuselage_15_kerosene_yuck",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setAuthor("Hoboy").setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.EPIC).setAuthor("Hoboy").setTitle("Flesh").setWittyText("Note: Never clean DNA vials with your own spit.").setHealth(60F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    // MP Fuselage - Size 15 Solid
    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID = register(MISSILE_TAB, "mp_fuselage_15_solid",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID_INSULATION = register(MISSILE_TAB, "mp_fuselage_15_solid_insulation",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F))
                    .setRarity(ItemCustomMissilePart.Rarity.COMMON).setTitle("Orange Insulation").setHealth(65F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID_DESH = register(MISSILE_TAB, "mp_fuselage_15_solid_desh",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setAuthor("Hoboy").setTitle("Desh Plating").setHealth(80F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID_SOVIET_GLORY = register(MISSILE_TAB, "mp_fuselage_15_solid_soviet_glory",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setAuthor("Hoboy").setTitle("Soviet Glory").setHealth(70F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID_SOVIET_STANK = register(MISSILE_TAB, "mp_fuselage_15_solid_soviet_stank",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F))
                    .setRarity(ItemCustomMissilePart.Rarity.EPIC).setAuthor("Hoboy").setTitle("Soviet Stank").setHealth(15F).setWittyText("Aged like a fine wine! Well, almost."),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID_FAUST = register(MISSILE_TAB, "mp_fuselage_15_solid_faust",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F))
                    .setRarity(ItemCustomMissilePart.Rarity.LEGENDARY).setAuthor("Dr.Nostalgia").setTitle("Mighty Lauren").setHealth(250F).setWittyText("Welcome to Subway, may I take your order?"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID_SILVERMOONLIGHT = register(MISSILE_TAB, "mp_fuselage_15_solid_silvermoonlight",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("The Master").setTitle("Silver Moonlight"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID_SNOWY = register(MISSILE_TAB, "mp_fuselage_15_solid_snowy",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("Dr.Nostalgia").setTitle("Chilly Day"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID_PANORAMA = register(MISSILE_TAB, "mp_fuselage_15_solid_panorama",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setAuthor("Hoboy").setTitle("Panorama"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID_ROSES = register(MISSILE_TAB, "mp_fuselage_15_solid_roses",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("Hoboy").setTitle("Bed of roses"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_SOLID_MIMI = register(MISSILE_TAB, "mp_fuselage_15_solid_mimi",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(60F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setTitle("Mimi-chan"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_kerosene");

    // MP Fuselage - Size 15 Hydrogen
    public static final RegistryObject<Item> MP_FUSELAGE_15_HYDROGEN = register(MISSILE_TAB, "mp_fuselage_15_hydrogen",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.HYDROGEN, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(50F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_hydrogen");

    public static final RegistryObject<Item> MP_FUSELAGE_15_HYDROGEN_CATHEDRAL = register(MISSILE_TAB, "mp_fuselage_15_hydrogen_cathedral",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.HYDROGEN, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(50F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setAuthor("Satan").setTitle("Unholy Cathedral"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_hydrogen");

    // MP Fuselage - Size 15 Balefire
    public static final RegistryObject<Item> MP_FUSELAGE_15_BALEFIRE = register(MISSILE_TAB, "mp_fuselage_15_balefire",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.BALEFIRE, 15000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(75F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_hydrogen");

    // MP Fuselage - Size 15 to 20
    public static final RegistryObject<Item> MP_FUSELAGE_15_20_KEROSENE = register(MISSILE_TAB, "mp_fuselage_15_20_kerosene",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 20000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_20).setAuthor("Hoboy").setHealth(70F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_20_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_20_KEROSENE_MAGNUSSON = register(MISSILE_TAB, "mp_fuselage_15_20_kerosene_magnusson",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 20000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_20).setAuthor("Hoboy").setHealth(70F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setAuthor("VT-6/24").setTitle("White Forest Rocket").setWittyText("And get your cranio-conjugal parasite away from my nose cone!"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_20_kerosene");

    public static final RegistryObject<Item> MP_FUSELAGE_15_20_SOLID = register(MISSILE_TAB, "mp_fuselage_15_20_solid",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 20000F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_20).setHealth(70F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_f_15_20_kerosene");

    // MP Warheads - Size 10
    public static final RegistryObject<Item> MP_WARHEAD_10_HE = register(MISSILE_TAB, "mp_warhead_10_he",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.HE, 15F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(5F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_10_he");

    public static final RegistryObject<Item> MP_WARHEAD_10_INCENDIARY = register(MISSILE_TAB, "mp_warhead_10_incendiary",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.INC, 15F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(5F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_10_incendiary");

    public static final RegistryObject<Item> MP_WARHEAD_10_BUSTER = register(MISSILE_TAB, "mp_warhead_10_buster",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.BUSTER, 5F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(5F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_10_buster");

    public static final RegistryObject<Item> MP_WARHEAD_10_NUCLEAR = register(MISSILE_TAB, "mp_warhead_10_nuclear",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.NUCLEAR, 35F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10).setTitle("Tater Tot").setHealth(10F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_10_nuclear");

    public static final RegistryObject<Item> MP_WARHEAD_10_NUCLEAR_LARGE = register(MISSILE_TAB, "mp_warhead_10_nuclear_large",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.NUCLEAR, 75F, 2.5F, ItemCustomMissilePart.PartSize.SIZE_10).setTitle("Chernobyl Boris").setHealth(15F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_10_nuclear_large");

    public static final RegistryObject<Item> MP_WARHEAD_10_TAINT = register(MISSILE_TAB, "mp_warhead_10_taint",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.TAINT, 15F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(20F).setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setWittyText("Eat my taint! Bureaucracy is dead and we killed it!"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_10_taint");

    public static final RegistryObject<Item> MP_WARHEAD_10_CLOUD = register(MISSILE_TAB, "mp_warhead_10_cloud",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.CLOUD, 15F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10).setHealth(20F).setRarity(ItemCustomMissilePart.Rarity.RARE),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_10_taint");

    // MP Warheads - Size 15
    public static final RegistryObject<Item> MP_WARHEAD_15_HE = register(MISSILE_TAB, "mp_warhead_15_he",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.HE, 50F, 2.5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(10F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_15_he");

    public static final RegistryObject<Item> MP_WARHEAD_15_INCENDIARY = register(MISSILE_TAB, "mp_warhead_15_incendiary",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.INC, 35F, 2.5F, ItemCustomMissilePart.PartSize.SIZE_15).setHealth(10F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_15_incendiary");

    public static final RegistryObject<Item> MP_WARHEAD_15_NUCLEAR = register(MISSILE_TAB, "mp_warhead_15_nuclear",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.NUCLEAR, 125F, 5F, ItemCustomMissilePart.PartSize.SIZE_15).setTitle("Auntie Bertha").setHealth(15F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_15_nuclear");

    public static final RegistryObject<Item> MP_WARHEAD_15_NUCLEAR_SHARK = register(MISSILE_TAB, "mp_warhead_15_nuclear_shark",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.NUCLEAR, 125F, 5F, ItemCustomMissilePart.PartSize.SIZE_15).setTitle("Auntie Bertha").setHealth(15F))
                    .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON).setTitle("Discount Bullet Bill").setWittyText("Nose art on a cannon bullet? Who does that?"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_15_nuclear");

    public static final RegistryObject<Item> MP_WARHEAD_15_NUCLEAR_MIMI = register(MISSILE_TAB, "mp_warhead_15_nuclear_mimi",
            () -> (new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.NUCLEAR, 125F, 5F, ItemCustomMissilePart.PartSize.SIZE_15).setTitle("Auntie Bertha").setHealth(15F))
                    .setRarity(ItemCustomMissilePart.Rarity.RARE).setTitle("FASHIONABLE MISSILE"),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_15_nuclear");

    public static final RegistryObject<Item> MP_WARHEAD_15_BOXCAR = register(MISSILE_TAB, "mp_warhead_15_boxcar",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.TX, 250F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15).setWittyText("?!?!").setHealth(35F).setRarity(ItemCustomMissilePart.Rarity.LEGENDARY),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_15_boxcar");

    public static final RegistryObject<Item> MP_WARHEAD_15_N2 = register(MISSILE_TAB, "mp_warhead_15_n2",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.N2, 100F, 5F, ItemCustomMissilePart.PartSize.SIZE_15).setWittyText("[screams geometrically]").setHealth(20F).setRarity(ItemCustomMissilePart.Rarity.RARE),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_15_n2");

    public static final RegistryObject<Item> MP_WARHEAD_15_BALEFIRE = register(MISSILE_TAB, "mp_warhead_15_balefire",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.BALEFIRE, 100F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15).setRarity(ItemCustomMissilePart.Rarity.LEGENDARY).setAuthor("VT-6/24").setHealth(15F).setWittyText("Hightower, never forgetti."),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_15_balefire");

    public static final RegistryObject<Item> MP_WARHEAD_15_TURBINE = register(MISSILE_TAB, "mp_warhead_15_turbine",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeWarhead(ItemCustomMissilePart.WarheadType.TURBINE, 200F, 5F, ItemCustomMissilePart.PartSize.SIZE_15).setRarity(ItemCustomMissilePart.Rarity.SEWS_CLOTHES_AND_SUCKS_HORSE_COCK).setHealth(250F),
            ItemModelType.OBJ_ITEM, "models/item/missile_parts/mp_w_15_turbine");

    // MP Chips
    public static final RegistryObject<Item> MP_CHIP_1 = register(MISSILE_TAB, "mp_c_1",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeChip(0.1F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MP_CHIP_2 = register(MISSILE_TAB, "mp_c_2",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeChip(0.05F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MP_CHIP_3 = register(MISSILE_TAB, "mp_c_3",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeChip(0.01F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MP_CHIP_4 = register(MISSILE_TAB, "mp_c_4",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeChip(0.005F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MP_CHIP_5 = register(MISSILE_TAB, "mp_c_5",
            () -> new ItemCustomMissilePart(new Item.Properties()).makeChip(0.0F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BALLISTITE = register(PARTS_TAB, "ballistite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CORDITE = register(PARTS_TAB, "cordite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOY_BULLET = register(PARTS_TAB, "boy_bullet",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> BOY_TARGET = register(PARTS_TAB, "boy_target",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> BOY_SHIELDING = register(PARTS_TAB, "boy_shielding",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SPHERE_STEEL = register(PARTS_TAB, "sphere_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    // Billets
    public static final RegistryObject<Item> BILLET_URANIUM = register(PARTS_TAB, "billet_uranium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_U233 = register(PARTS_TAB, "billet_u233",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_U235 = register(PARTS_TAB, "billet_u235",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_U238 = register(PARTS_TAB, "billet_u238",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_TH232 = register(PARTS_TAB, "billet_th232",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_PLUTONIUM = register(PARTS_TAB, "billet_plutonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_PU238 = register(PARTS_TAB, "billet_pu238",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_PU239 = register(PARTS_TAB, "billet_pu239",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_PU240 = register(PARTS_TAB, "billet_pu240",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_PU241 = register(PARTS_TAB, "billet_pu241",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_PU_MIX = register(PARTS_TAB, "billet_pu_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_AM241 = register(PARTS_TAB, "billet_am241",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_AM242 = register(PARTS_TAB, "billet_am242",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_AM_MIX = register(PARTS_TAB, "billet_am_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_NEPTUNIUM = register(PARTS_TAB, "billet_neptunium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_POLONIUM = register(PARTS_TAB, "billet_polonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_TECHNETIUM = register(PARTS_TAB, "billet_technetium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_COBALT = register(PARTS_TAB, "billet_cobalt",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_CO60 = register(PARTS_TAB, "billet_co60",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_SR90 = register(PARTS_TAB, "billet_sr90",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_AU198 = register(PARTS_TAB, "billet_au198",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_PB209 = register(PARTS_TAB, "billet_pb209",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_RA226 = register(PARTS_TAB, "billet_ra226",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_ACTINIUM = register(PARTS_TAB, "billet_actinium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_SCHRABIDIUM = register(PARTS_TAB, "billet_schrabidium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_SOLINIUM = register(PARTS_TAB, "billet_solinium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_GH336 = register(PARTS_TAB, "billet_gh336",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_AUSTRALIUM = register(PARTS_TAB, "billet_australium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_AUSTRALIUM_LESSER = register(PARTS_TAB, "billet_australium_lesser",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_AUSTRALIUM_GREATER = register(PARTS_TAB, "billet_australium_greater",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_URANIUM_FUEL = register(PARTS_TAB, "billet_uranium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_THORIUM_FUEL = register(PARTS_TAB, "billet_thorium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_PLUTONIUM_FUEL = register(PARTS_TAB, "billet_plutonium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_NEPTUNIUM_FUEL = register(PARTS_TAB, "billet_neptunium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_MOX_FUEL = register(PARTS_TAB, "billet_mox_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_AMERICIUM_FUEL = register(PARTS_TAB, "billet_americium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_LES = register(PARTS_TAB, "billet_les",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_SCHRABIDIUM_FUEL = register(PARTS_TAB, "billet_schrabidium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_HES = register(PARTS_TAB, "billet_hes",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_PO210BE = register(PARTS_TAB, "billet_po210be",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_RA226BE = register(PARTS_TAB, "billet_ra226be",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_PU238BE = register(PARTS_TAB, "billet_pu238be",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_YHARONITE = register(PARTS_TAB, "billet_yharonite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_BALEFIRE_GOLD = register(PARTS_TAB, "billet_balefire_gold",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_FLASHLEAD = register(PARTS_TAB, "billet_flashlead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_ZFB_BISMUTH = register(PARTS_TAB, "billet_zfb_bismuth",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_ZFB_PU241 = register(PARTS_TAB, "billet_zfb_pu241",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_ZFB_AM_MIX = register(PARTS_TAB, "billet_zfb_am_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_BERYLLIUM = register(PARTS_TAB, "billet_beryllium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_BISMUTH = register(PARTS_TAB, "billet_bismuth",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_ZIRCONIUM = register(PARTS_TAB, "billet_zirconium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_NUCLEAR_WASTE = register(PARTS_TAB, "billet_nuclear_waste",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BILLET_SILICON = register(PARTS_TAB, "billet_silicon",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEMON_CORE_OPEN = register(PARTS_TAB, "demon_core_open",
            () -> new ItemDemonCore(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DEMON_CORE_CLOSED = register(PARTS_TAB, "demon_core_closed",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ASSEMBLY_NUKE = register(PARTS_TAB, "assembly_nuke",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GUN_B92 = register(WEAPON_TAB, "gun_b92",
            GunB92::new, ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> GUN_B92_AMMO = register(WEAPON_TAB, "gun_b92_ammo",
            () -> new GunB92Cell(new Item.Properties(), GUN_B92::get),
            ItemModelType.PROPERTY_VARIANTS, "hbm:b92_cell_charge",
            new String[]{"gun_b92_ammo", "gun_b92_ammo_alt", "gun_b92_ammo_weaponized"});

    public static final RegistryObject<Item> WEAPONIZED_STARBLASTER_CELL = register(WEAPON_TAB, "weaponized_starblaster_cell",
            () -> new WeaponizedCell(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> N2_CHARGE = register(NUKE_TAB, "bomb/n2",
            () -> new ItemN2(ModBlocks.NUKE_N2.get(), new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> DET_NUKE = register(BLOCK_TAB, "det_nuke",
            () -> new BlockItem(ModBlocks.DET_NUKE.get(), new Item.Properties()));

    public static final RegistryObject<Item> ARC_ELECTRODE_GRAPHITE = register(MACHINE_TAB, "arc_electrode_graphite",
            () -> new ItemArcElectrode(new Item.Properties(), 10),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARC_ELECTRODE_LANTHANIUM = register(MACHINE_TAB, "arc_electrode_lanthanium",
            () -> new ItemArcElectrode(new Item.Properties(), 100),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARC_ELECTRODE_DESH = register(MACHINE_TAB, "arc_electrode_desh",
            () -> new ItemArcElectrode(new Item.Properties(), 500),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARC_ELECTRODE_SATURNITE = register(MACHINE_TAB, "arc_electrode_saturnite",
            () -> new ItemArcElectrode(new Item.Properties(), 1500),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARC_ELECTRODE_BURNT_GRAPHITE = register(MACHINE_TAB, "arc_electrode_burnt_graphite",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARC_ELECTRODE_BURNT_LANTHANIUM = register(MACHINE_TAB, "arc_electrode_burnt_lanthanium",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARC_ELECTRODE_BURNT_DESH = register(MACHINE_TAB, "arc_electrode_burnt_desh",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARC_ELECTRODE_BURNT_SATURNITE = register(MACHINE_TAB, "arc_electrode_burnt_saturnite",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LAMP_DEMON = register(MACHINE_TAB, "machines/lamp_demon",
            () -> new DemonLampItem(ModBlocks.LAMP_DEMON.get(), new Item.Properties()));

    public static final RegistryObject<Item> BOXCAR_ITEM = register(MACHINE_TAB, "boxcar",
            () -> new BoxcarItem(ModBlocks.BOXCAR.get(), new Item.Properties()));

    public static final RegistryObject<Item> BOAT_ITEM = register(MACHINE_TAB, "boat",
            () -> new BoatItem(ModBlocks.BOAT.get(), new Item.Properties()));

    public static final RegistryObject<Item> WATCH = register(PARTS_TAB, "watch",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    // Drill bits
    public static final RegistryObject<Item> DRILLBIT_STEEL = register(MACHINE_TAB, "drillbit_steel",
            () -> new ItemDrillbit(new Item.Properties().durability(500), ItemDrillbit.EnumDrillType.STEEL),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DRILLBIT_STEEL_DIAMOND = register(MACHINE_TAB, "drillbit_steel_diamond",
            () -> new ItemDrillbit(new Item.Properties().durability(1200), ItemDrillbit.EnumDrillType.STEEL_DIAMOND),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DRILLBIT_HSS = register(MACHINE_TAB, "drillbit_hss",
            () -> new ItemDrillbit(new Item.Properties().durability(1500), ItemDrillbit.EnumDrillType.HSS),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DRILLBIT_HSS_DIAMOND = register(MACHINE_TAB, "drillbit_hss_diamond",
            () -> new ItemDrillbit(new Item.Properties().durability(2500), ItemDrillbit.EnumDrillType.HSS_DIAMOND),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DRILLBIT_DESH = register(MACHINE_TAB, "drillbit_desh",
            () -> new ItemDrillbit(new Item.Properties().durability(3000), ItemDrillbit.EnumDrillType.DESH),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DRILLBIT_DESH_DIAMOND = register(MACHINE_TAB, "drillbit_desh_diamond",
            () -> new ItemDrillbit(new Item.Properties().durability(5000), ItemDrillbit.EnumDrillType.DESH_DIAMOND),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DRILLBIT_TCALLOY = register(MACHINE_TAB, "drillbit_tcalloy",
            () -> new ItemDrillbit(new Item.Properties().durability(6000), ItemDrillbit.EnumDrillType.TCALLOY),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DRILLBIT_TCALLOY_DIAMOND = register(MACHINE_TAB, "drillbit_tcalloy_diamond",
            () -> new ItemDrillbit(new Item.Properties().durability(10000), ItemDrillbit.EnumDrillType.TCALLOY_DIAMOND),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DRILLBIT_FERRO = register(MACHINE_TAB, "drillbit_ferro",
            () -> new ItemDrillbit(new Item.Properties().durability(8000), ItemDrillbit.EnumDrillType.FERRO),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DRILLBIT_FERRO_DIAMOND = register(MACHINE_TAB, "drillbit_ferro_diamond",
            () -> new ItemDrillbit(new Item.Properties().durability(15000), ItemDrillbit.EnumDrillType.FERRO_DIAMOND),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> STONE_DEPTH_ITEM = register(BLOCK_TAB, "stone_depth",
            () -> new BlockItem(ModBlocks.STONE_DEPTH.get(), new Item.Properties()));

    public static final RegistryObject<Item> STONE_DEPTH_NETHER_ITEM = register(BLOCK_TAB, "stone_depth_nether",
            () -> new BlockItem(ModBlocks.STONE_DEPTH_NETHER.get(), new Item.Properties()));

    public static final RegistryObject<Item> TURRET_SENTRY = ModItems.register(WEAPON_TAB, "turrets/turret_sentry",
            () -> new TurretSentryItem(ModBlocks.TURRET_SENTRY.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_SENTRY_DAMAGED = ModItems.register(WEAPON_TAB, "turrets/turret_sentry_damaged",
            () -> new TurretSentryDamagedItem(ModBlocks.TURRET_SENTRY_DAMAGED.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_CHEKHOV = register(WEAPON_TAB, "turrets/turret_chekhov",
            () -> new com.hbm.items.machine.StandardTurretItem(ModBlocks.TURRET_CHEKHOV.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_FRIENDLY = register(WEAPON_TAB, "turrets/turret_friendly",
            () -> new com.hbm.items.machine.StandardTurretItem(ModBlocks.TURRET_FRIENDLY.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_JEREMY = register(WEAPON_TAB, "turrets/turret_jeremy",
            () -> new com.hbm.items.machine.StandardTurretItem(ModBlocks.TURRET_JEREMY.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_TAUON = register(WEAPON_TAB, "turrets/turret_tauon",
            () -> new com.hbm.items.machine.StandardTurretItem(ModBlocks.TURRET_TAUON.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_RICHARD = register(WEAPON_TAB, "turrets/turret_richard",
            () -> new com.hbm.items.machine.StandardTurretItem(ModBlocks.TURRET_RICHARD.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_MAXWELL = register(WEAPON_TAB, "turrets/turret_maxwell",
            () -> new com.hbm.items.machine.StandardTurretItem(ModBlocks.TURRET_MAXWELL.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_FRITZ = register(WEAPON_TAB, "turrets/turret_fritz",
            () -> new com.hbm.items.machine.StandardTurretItem(ModBlocks.TURRET_FRITZ.get(), new Item.Properties()));
    public static final RegistryObject<Item> AMMO_HIMARS_STANDARD = register(CONSUMABLE_TAB, "ammo/ammo_himars_standard",
            () -> new ItemAmmoHIMARS(new Item.Properties(), "himars_standard", false), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> AMMO_HIMARS_STANDARD_HE = register(CONSUMABLE_TAB, "ammo/ammo_himars_standard_he",
            () -> new ItemAmmoHIMARS(new Item.Properties(), "himars_standard_he", false), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> AMMO_HIMARS_STANDARD_WP = register(CONSUMABLE_TAB, "ammo/ammo_himars_standard_wp",
            () -> new ItemAmmoHIMARS(new Item.Properties(), "himars_standard_wp", false), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> AMMO_HIMARS_STANDARD_TB = register(CONSUMABLE_TAB, "ammo/ammo_himars_standard_tb",
            () -> new ItemAmmoHIMARS(new Item.Properties(), "himars_standard_tb", false), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> AMMO_HIMARS_STANDARD_MINI_NUKE = register(CONSUMABLE_TAB, "ammo/ammo_himars_standard_mini_nuke",
            () -> new ItemAmmoHIMARS(new Item.Properties(), "himars_standard_mini_nuke", false), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> AMMO_HIMARS_STANDARD_LAVA = register(CONSUMABLE_TAB, "ammo/ammo_himars_standard_lava",
            () -> new ItemAmmoHIMARS(new Item.Properties(), "himars_standard_lava", false), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> AMMO_HIMARS_SINGLE_TB = register(CONSUMABLE_TAB, "ammo/ammo_himars_single_tb",
            () -> new ItemAmmoHIMARS(new Item.Properties(), "himars_single_tb", true), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> AMMO_HIMARS_SINGLE = register(CONSUMABLE_TAB, "ammo/ammo_himars_single",
            () -> new ItemAmmoHIMARS(new Item.Properties(), "himars_single", true), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> TURRET_ARTY = register(WEAPON_TAB, "turrets/turret_arty",
            () -> new com.hbm.items.machine.StandardTurretItem(ModBlocks.TURRET_ARTY.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_HIMARS = register(WEAPON_TAB, "turrets/turret_himars",
            () -> new com.hbm.items.machine.StandardTurretItem(ModBlocks.TURRET_HIMARS.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_HOWARD = register(WEAPON_TAB,"turrets/turret_howard",
            () -> new ItemBlockTurretHoward(ModBlocks.TURRET_HOWARD.get(), new Item.Properties()));
    public static final RegistryObject<Item> TURRET_HOWARD_DAMAGED = register(WEAPON_TAB,"turrets/turret_howard_damaged",
            () -> new ItemBlockTurretHowardDamaged(ModBlocks.TURRET_HOWARD_DAMAGED.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_TRANSFORMER = ModItems.register(MACHINE_TAB, "machine_transformer",
            () -> new BlockItem(ModBlocks.MACHINE_TRANSFORMER.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_TRANSFORMER_DNT = ModItems.register(MACHINE_TAB, "machine_transformer_dnt",
            () -> new BlockItem(ModBlocks.MACHINE_TRANSFORMER_DNT.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_SHREDDER = ModItems.register(MACHINE_TAB, "machines/machine_shredder",
            () -> new BlockItem(ModBlocks.MACHINE_SHREDDER.get(), new Item.Properties()));

    public static final RegistryObject<Item> EMP_BOMB = ModItems.register(NUKE_TAB, "emp_bomb",
            () -> new BlockItem(ModBlocks.EMP_BOMB.get(), new Item.Properties()));

    public static final RegistryObject<Item> FLOAT_BOMB = ModItems.register(NUKE_TAB, "float_bomb",
            () -> new BlockItem(ModBlocks.FLOAT_BOMB.get(), new Item.Properties()));

    public static final RegistryObject<Item> STEEL_CHAIN = ModItems.register(NUKE_TAB, "steel_chain",
            () -> new ItemBlockChain(ModBlocks.STEEL_CHAIN.get(), new Item.Properties()), ItemModelType.OBJ_ITEM, "models/block/steel_chain");

    public static final RegistryObject<Item> CRATE_ITEM = ModItems.register(MACHINE_TAB, "storage/crate",
            () -> new BlockItem(ModBlocks.CRATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_WEAPON_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_weapon",
            () -> new BlockItem(ModBlocks.CRATE_WEAPON.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_AMMO = register(MACHINE_TAB, "storage/crate_ammo",
            () -> new BlockItem(ModBlocks.CRATE_AMMO.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_CAN_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_can",
            () -> new BlockItem(ModBlocks.CRATE_CAN.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_LEAD_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_lead",
            () -> new BlockItem(ModBlocks.CRATE_LEAD.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_METAL_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_metal",
            () -> new BlockItem(ModBlocks.CRATE_METAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_RED_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_red",
            () -> new BlockItem(ModBlocks.CRATE_RED.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_JUNGLE_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_jungle",
            () -> new BlockItem(ModBlocks.CRATE_JUNGLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CRATE_IRON_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_iron",
            () -> new BlockItem(ModBlocks.CRATE_IRON.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_STEEL_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_steel",
            () -> new BlockItem(ModBlocks.CRATE_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_DESH_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_desh",
            () -> new BlockItem(ModBlocks.CRATE_DESH.get(), new Item.Properties()));
    public static final RegistryObject<Item> DFC_EMITTER = register(MACHINE_TAB, "dfc_emitter",
            () -> new BlockItem(ModBlocks.DFC_EMITTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_TUNGSTEN_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_tungsten",
            () -> new BlockItem(ModBlocks.CRATE_TUNGSTEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRATE_TEMPLATE_ITEM = ModItems.register(MACHINE_TAB, "storage/crate_template",
            () -> new BlockItem(ModBlocks.CRATE_TEMPLATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> SAFE_ITEM = ModItems.register(MACHINE_TAB, "storage/safe",
            () -> new ItemBlockStorageCrate(ModBlocks.SAFE.get(), new Item.Properties()));


    public static final RegistryObject<Item> TURRET_CHIP = register(WEAPON_TAB, "turret_chip",
            () -> new ItemTurretChip(ItemTurretChip.createProperties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> TURRET_BIOMETRY = register(WEAPON_TAB, "turret_biometry",
            () -> new ItemTurretBiometry(ItemTurretBiometry.createProperties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> STEEL_WALL = register(BLOCK_TAB, "steel_wall",
            () -> new BlockItem(ModBlocks.STEEL_WALL.get(), new Item.Properties()));

    public static final RegistryObject<Item> STEEL_CORNER = register(BLOCK_TAB, "steel_corner",
            () -> new BlockItem(ModBlocks.STEEL_CORNER.get(), new Item.Properties()));

    public static final RegistryObject<Item> STEEL_ROOF = register(BLOCK_TAB, "steel_roof",
            () -> new BlockItem(ModBlocks.STEEL_ROOF.get(), new Item.Properties()));

    public static final RegistryObject<Item> MUSH_BLOCK = ModItems.register(MACHINE_TAB, "mush_block",
            () -> new BlockItem(ModBlocks.MUSH_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> MUSH_BLOCK_STEM = ModItems.register(MACHINE_TAB, "mush_block_stem",
            () -> new BlockItem(ModBlocks.MUSH_BLOCK_STEM.get(), new Item.Properties()));

    public static final RegistryObject<Item> NUGGET = register(CONSUMABLE_TAB, "nugget",
            () -> new ItemLemon(ItemLemon.createFoodProperties(200, 1F)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LEMON = register(CONSUMABLE_TAB, "lemon",
            () -> new ItemLemon(ItemLemon.createFoodProperties(4, 0.3F)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MED_IPECAC = register(CONSUMABLE_TAB, "med_ipecac",
            () -> new ItemLemon(ItemLemon.createFoodProperties(0, 0, true)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MED_PTSD = register(CONSUMABLE_TAB, "med_ptsd",
            () -> new ItemLemon(ItemLemon.createFoodProperties(0, 0, true)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MED_SCHIZOPHRENIA = register(CONSUMABLE_TAB, "med_schizophrenia",
            () -> new ItemLemon(ItemLemon.createFoodProperties(0, 0, true)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LOOPS = register(CONSUMABLE_TAB, "loops",
            () -> new ItemLemon(ItemLemon.createFoodProperties(5, 0.6F)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LOOP_STEW = register(CONSUMABLE_TAB, "loop_stew",
            () -> new ItemLemon(ItemLemon.createFoodProperties(10, 1.2F)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> TWINKIE = register(CONSUMABLE_TAB, "twinkie",
            () -> new ItemLemon(ItemLemon.createFoodProperties(6, 0.5F)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PUDDING = register(CONSUMABLE_TAB, "pudding",
            () -> new ItemLemon(ItemLemon.createFoodProperties(4, 0.4F)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PEAS = register(CONSUMABLE_TAB, "peas",
            () -> new ItemLemon(ItemLemon.createFoodProperties(3, 0.3F)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> QUESADILLA = register(CONSUMABLE_TAB, "quesadilla",
            () -> new ItemLemon(ItemLemon.createFoodProperties(8, 0.8F)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLOCK_FALLOUT = ModItems.register(BLOCK_TAB, "block_fallout",
            () -> new BlockItem(ModBlocks.BLOCK_FALLOUT.get(), new Item.Properties()));

    public static final RegistryObject<Item> GLASS_BORON = register(BLOCK_TAB, "glass_boron",
            () -> new BlockItem(ModBlocks.GLASS_BORON.get(), new Item.Properties()));

    public static final RegistryObject<Item> GLASS_LEAD = register(BLOCK_TAB, "glass_lead",
            () -> new BlockItem(ModBlocks.GLASS_LEAD.get(), new Item.Properties()));

    public static final RegistryObject<Item> GLASS_URANIUM = register(BLOCK_TAB, "glass_uranium",
            () -> new BlockItem(ModBlocks.GLASS_URANIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> GLASS_TRINITITE = register(BLOCK_TAB, "glass_trinitite",
            () -> new BlockItem(ModBlocks.GLASS_TRINITITE.get(), new Item.Properties()));

    public static final RegistryObject<Item> GLASS_POLONIUM = register(BLOCK_TAB, "glass_polonium",
            () -> new BlockItem(ModBlocks.GLASS_POLONIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> GLASS_ASH = register(BLOCK_TAB, "glass_ash",
            () -> new BlockItem(ModBlocks.GLASS_ASH.get(), new Item.Properties()));

    public static final RegistryObject<Item> GLASS_QUARTZ = register(BLOCK_TAB, "glass_quartz",
            () -> new BlockItem(ModBlocks.GLASS_QUARTZ.get(), new Item.Properties()));

    public static final RegistryObject<Item> GLASS_POLARIZED = register(BLOCK_TAB, "glass_polarized",
            () -> new BlockItem(ModBlocks.GLASS_POLARIZED.get(), new Item.Properties()));

    public static final RegistryObject<Item> BOTTLE_MERCURY = register(CONSUMABLE_TAB, "bottle_mercury",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> IV_BLOOD = register(CONSUMABLE_TAB, "iv_blood",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> IV_XP = register(CONSUMABLE_TAB, "iv_xp",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> IV_EMPTY = register(CONSUMABLE_TAB, "iv_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> IV_XP_EMPTY = register(CONSUMABLE_TAB, "iv_xp_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_ZIRNOX_TRITIUM = register(PARTS_TAB, "rod_zirnox_tritium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_ZIRNOX_EMPTY = register(PARTS_TAB, "rod_zirnox_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PA_COIL_GOLD = register(PARTS_TAB, "pa_coil_gold",
            () -> new ItemPACoil(new Item.Properties(), ItemPACoil.CoilType.GOLD), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PA_COIL_NIOBIUM = register(PARTS_TAB, "pa_coil_niobium",
            () -> new ItemPACoil(new Item.Properties(), ItemPACoil.CoilType.NIOBIUM), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PA_COIL_BSCCO = register(PARTS_TAB, "pa_coil_bscco",
            () -> new ItemPACoil(new Item.Properties(), ItemPACoil.CoilType.BSCCO), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PA_COIL_CHLOROPHYTE = register(PARTS_TAB, "pa_coil_chlorophyte",
            () -> new ItemPACoil(new Item.Properties(), ItemPACoil.CoilType.CHLOROPHYTE), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_EMPTY = register(CONTROL_TAB, "particle_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_HYDROGEN = register(CONTROL_TAB, "particle_hydrogen",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_COPPER = register(CONTROL_TAB, "particle_copper",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_LEAD = register(CONTROL_TAB, "particle_lead",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_APROTON = register(CONTROL_TAB, "particle_aproton",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_AELECTRON = register(CONTROL_TAB, "particle_aelectron",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_AMAT = register(CONTROL_TAB, "particle_amat",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_ASCHRAB = register(CONTROL_TAB, "particle_aschrab",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_HIGGS = register(CONTROL_TAB, "particle_higgs",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_MUON = register(CONTROL_TAB, "particle_muon",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_TACHYON = register(CONTROL_TAB, "particle_tachyon",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_STRANGE = register(CONTROL_TAB, "particle_strange",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_DARK = register(CONTROL_TAB, "particle_dark",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_SPARKTICLE = register(CONTROL_TAB, "particle_sparkticle",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_DIGAMMA = register(CONTROL_TAB, "particle_digamma",
            () -> new ItemDigamma(new Item.Properties().stacksTo(1), 60) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTICLE_LUTECE = register(CONTROL_TAB, "particle_lutece",
            () -> new Item(new Item.Properties()) {
                @Override
                public ItemStack getCraftingRemainingItem(ItemStack stack) {
                    return new ItemStack(PARTICLE_EMPTY.get());
                }
            }, ItemModelType.GENERATED);

    public static final RegistryObject<Item> RING_PULL = register(CONSUMABLE_TAB, "ring_pull",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAN_EMPTY = register(CONSUMABLE_TAB, "can_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAN_SMART = register(CONSUMABLE_TAB, "can_smart",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)).makeCan(() -> CAN_EMPTY.get(), () -> RING_PULL.get()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAN_CREATURE = register(CONSUMABLE_TAB, "can_creature",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)).makeCan(() -> CAN_EMPTY.get(), () -> RING_PULL.get()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAN_REDBOMB = register(CONSUMABLE_TAB, "can_redbomb",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)).makeCan(() -> CAN_EMPTY.get(), () -> RING_PULL.get()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAN_MRSUGAR = register(CONSUMABLE_TAB, "can_mrsugar",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)).makeCan(() -> CAN_EMPTY.get(), () -> RING_PULL.get()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAN_OVERCHARGE = register(CONSUMABLE_TAB, "can_overcharge",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)).makeCan(() -> CAN_EMPTY.get(), () -> RING_PULL.get()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAN_LUNA = register(CONSUMABLE_TAB, "can_luna",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)).makeCan(() -> CAN_EMPTY.get(), () -> RING_PULL.get()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAN_BEPIS = register(CONSUMABLE_TAB, "can_bepis",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)).makeCan(() -> CAN_EMPTY.get(), () -> RING_PULL.get()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAN_BREEN = register(CONSUMABLE_TAB, "can_breen",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)).makeCan(() -> CAN_EMPTY.get(), () -> RING_PULL.get()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAN_MUG = register(CONSUMABLE_TAB, "can_mug",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)).makeCan(() -> CAN_EMPTY.get(), () -> RING_PULL.get()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAP_NUKA = register(CONSUMABLE_TAB, "cap_nuka",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAP_QUANTUM = register(CONSUMABLE_TAB, "cap_quantum",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAP_SPARKLE = register(CONSUMABLE_TAB, "cap_sparkle",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAP_RAD = register(CONSUMABLE_TAB, "cap_rad",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAP_KORL = register(CONSUMABLE_TAB, "cap_korl",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CAP_FRITZ = register(CONSUMABLE_TAB, "cap_fritz",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLE_EMPTY = register(CONSUMABLE_TAB, "bottle_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FLASK_INFUSION_SHIELD = register(CONSUMABLE_TAB, "flask_infusion_shield",
            () -> new ItemShieldInfusion(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLE_NUKA = register(CONSUMABLE_TAB, "bottle_nuka",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16))
                    .makeBottle(() -> BOTTLE_EMPTY.get(), () -> CAP_NUKA.get()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLE_CHERRY = register(CONSUMABLE_TAB, "bottle_cherry",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16))
                    .makeBottle(() -> BOTTLE_EMPTY.get(), () -> CAP_NUKA.get()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLE_QUANTUM = register(CONSUMABLE_TAB, "bottle_quantum",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16))
                    .makeBottle(() -> BOTTLE_EMPTY.get(), () -> CAP_QUANTUM.get()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLE_SPARKLE = register(CONSUMABLE_TAB, "bottle_sparkle",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16))
                    .makeBottle(() -> BOTTLE_EMPTY.get(), () -> CAP_SPARKLE.get()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLE_RAD = register(CONSUMABLE_TAB, "bottle_rad",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16))
                    .makeBottle(() -> BOTTLE_EMPTY.get(), () -> CAP_RAD.get()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLE2_KORL = register(CONSUMABLE_TAB, "bottle2_korl",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16))
                    .makeBottle(() -> BOTTLE2_EMPTY.get(), () -> CAP_KORL.get()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLE2_FRITZ = register(CONSUMABLE_TAB, "bottle2_fritz",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16))
                    .makeBottle(() -> BOTTLE2_EMPTY.get(), () -> CAP_FRITZ.get()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CHOCOLATE_MILK = register(CONSUMABLE_TAB, "chocolate_milk",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> COFFEE = register(CONSUMABLE_TAB, "coffee",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> COFFEE_RADIUM = register(CONSUMABLE_TAB, "coffee_radium",
            () -> new ItemEnergy(new Item.Properties().stacksTo(16)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_SPARK = register(NUKE_TAB, "battery_spark",
            () -> new Item(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_POTATO = register(CONTROL_TAB, "battery_potato",
            () -> new ItemBattery(new Item.Properties().stacksTo(1), 1000, 0, 100),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_POTATOS = register(CONTROL_TAB, "battery_potatos",
            () -> new ItemPotatos(new Item.Properties().stacksTo(1), 500000, 0, 100),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATTERY_TRIXITE = register(NUKE_TAB, "battery_trixite",
            () -> new Item(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CUBE_POWER = register(CONTROL_TAB, "cube_power",
            () -> new ItemBattery(new Item.Properties().stacksTo(1), 1000000000000000000L, 1000000000000000L, 1000000000000000L),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEV_BATTERY = register(CONTROL_TAB, "hev_battery",
            () -> new ItemFusionCore(new Item.Properties().stacksTo(4), 150000),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> FUSION_CORE = register(CONTROL_TAB, "fusion_core",
            () -> new ItemFusionCore(new Item.Properties().stacksTo(1), 2500000),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ENERGY_CORE = register(CONTROL_TAB, "energy_core",
            () -> new ItemBattery(new Item.Properties().stacksTo(1), 10000000, 0, 1000),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BOTTLED_CLOUD = register(CONSUMABLE_TAB, "bottle_cloud",
            () -> new ItemModCloud(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> WASTE_NATURAL_URANIUM = register(PARTS_TAB, "waste_natural_uranium",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED, "waste_uranium");

    public static final RegistryObject<Item> WASTE_URANIUM = register(PARTS_TAB, "waste_uranium",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WASTE_THORIUM = register(PARTS_TAB, "waste_thorium",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WASTE_MOX = register(PARTS_TAB, "waste_mox",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WASTE_PLUTONIUM = register(PARTS_TAB, "waste_plutonium",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WASTE_U233 = register(PARTS_TAB, "waste_u233",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED, "waste_uranium");

    public static final RegistryObject<Item> WASTE_U235 = register(PARTS_TAB, "waste_u235",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED, "waste_uranium");

    public static final RegistryObject<Item> WASTE_SCHRABIDIUM = register(PARTS_TAB, "waste_schrabidium",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WASTE_ZFB_MOX = register(PARTS_TAB, "waste_zfb_mox",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WASTE_PLATE_U233 = register(PARTS_TAB, "waste_plate_u233",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED, "waste_plate_uranium");

    public static final RegistryObject<Item> WASTE_PLATE_U235 = register(PARTS_TAB, "waste_plate_u235",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED, "waste_plate_uranium");

    public static final RegistryObject<Item> WASTE_PLATE_MOX = register(PARTS_TAB, "waste_plate_mox",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WASTE_PLATE_PU239 = register(PARTS_TAB, "waste_plate_pu239",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED, "waste_plate_mox");

    public static final RegistryObject<Item> WASTE_PLATE_SA326 = register(PARTS_TAB, "waste_plate_sa326",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WASTE_PLATE_RA226BE = register(PARTS_TAB, "waste_plate_ra226be",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> WASTE_PLATE_PU238BE = register(PARTS_TAB, "waste_plate_pu238be",
            () -> new ItemDepletedFuel(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_ZIRNOX_URANIUM_FUEL_DEPLETED = register(CONTROL_TAB, "rod_zirnox_uranium_fuel_depleted",
            () -> new Item(new Item.Properties().stacksTo(64).craftRemainder(ModItems.ROD_ZIRNOX_EMPTY.get())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_ZIRNOX_THORIUM_FUEL_DEPLETED = register(CONTROL_TAB, "rod_zirnox_thorium_fuel_depleted",
            () -> new Item(new Item.Properties().stacksTo(64).craftRemainder(ModItems.ROD_ZIRNOX_EMPTY.get())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_ZIRNOX_MOX_FUEL_DEPLETED = register(CONTROL_TAB, "rod_zirnox_mox_fuel_depleted",
            () -> new Item(new Item.Properties().stacksTo(64).craftRemainder(ModItems.ROD_ZIRNOX_EMPTY.get())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_ZIRNOX_PLUTONIUM_FUEL_DEPLETED = register(CONTROL_TAB, "rod_zirnox_plutonium_fuel_depleted",
            () -> new Item(new Item.Properties().stacksTo(64).craftRemainder(ModItems.ROD_ZIRNOX_EMPTY.get())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_ZIRNOX_U233_FUEL_DEPLETED = register(CONTROL_TAB, "rod_zirnox_u233_fuel_depleted",
            () -> new Item(new Item.Properties().stacksTo(64).craftRemainder(ModItems.ROD_ZIRNOX_EMPTY.get())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_ZIRNOX_U235_FUEL_DEPLETED = register(CONTROL_TAB, "rod_zirnox_u235_fuel_depleted",
            () -> new Item(new Item.Properties().stacksTo(64).craftRemainder(ModItems.ROD_ZIRNOX_EMPTY.get())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_ZIRNOX_LES_FUEL_DEPLETED = register(CONTROL_TAB, "rod_zirnox_les_fuel_depleted",
            () -> new Item(new Item.Properties().stacksTo(64).craftRemainder(ModItems.ROD_ZIRNOX_EMPTY.get())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_ZIRNOX_ZFB_MOX_DEPLETED = register(CONTROL_TAB, "rod_zirnox_zfb_mox_depleted",
            () -> new Item(new Item.Properties().stacksTo(64).craftRemainder(ModItems.ROD_ZIRNOX_EMPTY.get())), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PROTECTION_CHARM = register(WEAPON_TAB, "protection_charm",
            () -> new ItemModCharm(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> METEOR_CHARM = register(WEAPON_TAB, "meteor_charm",
            () -> new ItemModCharm(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILE_MK2_ROD_RA226BE = register(CONTROL_TAB, "pile_rod_mk2_ra226be",
            () -> new ItemPileRodMK2(ItemPileRodMK2.Kind.RA226BE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILE_MK2_ROD_PO210BE = register(CONTROL_TAB, "pile_rod_mk2_po210be",
            () -> new ItemPileRodMK2(ItemPileRodMK2.Kind.PO210BE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILE_MK2_ROD_ZR = register(CONTROL_TAB, "pile_rod_mk2_zr",
            () -> new ItemPileRodMK2(ItemPileRodMK2.Kind.ZR, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILE_MK2_ROD_NU = register(CONTROL_TAB, "pile_rod_mk2_nu",
            () -> new ItemPileRodMK2(ItemPileRodMK2.Kind.NU, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILE_MK2_ROD_PU239 = register(CONTROL_TAB, "pile_rod_mk2_pu239",
            () -> new ItemPileRodMK2(ItemPileRodMK2.Kind.PU239, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILE_MK2_ROD_RGP = register(CONTROL_TAB, "pile_rod_mk2_rgp",
            () -> new ItemPileRodMK2(ItemPileRodMK2.Kind.RGP, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILE_MK2_ROD_WASTE = register(CONTROL_TAB, "pile_rod_mk2_waste",
            () -> new ItemPileRodMK2(ItemPileRodMK2.Kind.WASTE, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILE_MK2_ROD_THORIUM = register(CONTROL_TAB, "pile_rod_mk2_thorium",
            () -> new ItemPileRodMK2(ItemPileRodMK2.Kind.THORIUM, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILE_MK2_ROD_THORIUM_FUEL = register(CONTROL_TAB, "pile_rod_mk2_thorium_fuel",
            () -> new ItemPileRodMK2(ItemPileRodMK2.Kind.THORIUM_FUEL, new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLOCK_METEOR_TREASURE = register(BLOCK_TAB, "block_meteor_treasure",
            () -> new BlockItem(ModBlocks.BLOCK_METEOR_TREASURE.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_OIL_EMPTY = register(BLOCK_TAB, "ore_oil_empty",
            () -> new BlockItem(ModBlocks.ORE_OIL_EMPTY.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_METEOR_IRON_ITEM = register(BLOCK_TAB, "ore_meteor_iron",
            () -> new BlockItem(ModBlocks.ORE_METEOR_IRON.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_METEOR_COPPER_ITEM = register(BLOCK_TAB, "ore_meteor_copper",
            () -> new BlockItem(ModBlocks.ORE_METEOR_COPPER.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_METEOR_ALUMINIUM_ITEM = register(BLOCK_TAB, "ore_meteor_aluminium",
            () -> new BlockItem(ModBlocks.ORE_METEOR_ALUMINIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_METEOR_RARE_EARTH_ITEM = register(BLOCK_TAB, "ore_meteor_rare_earth",
            () -> new BlockItem(ModBlocks.ORE_METEOR_RARE_EARTH.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_METEOR_COBALT_ITEM = register(BLOCK_TAB, "ore_meteor_cobalt",
            () -> new BlockItem(ModBlocks.ORE_METEOR_COBALT.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_CRT = register(MACHINE_TAB, "deco_crt",
            () -> new SimpleOBJItem(ModBlocks.DECO_CRT.get(), new Item.Properties()));

    public static final RegistryObject<Item> BOMB_CALLER_CARPET = register(CONSUMABLE_TAB, "bomb_caller_carpet",
            () -> new ItemBombCaller(new Item.Properties().stacksTo(1), ItemBombCaller.Type.CARPET),
            ItemModelType.GENERATED, "bomb_caller");

    public static final RegistryObject<Item> BOMB_CALLER_NAPALM = register(CONSUMABLE_TAB, "bomb_caller_napalm",
            () -> new ItemBombCaller(new Item.Properties().stacksTo(1), ItemBombCaller.Type.NAPALM),
            ItemModelType.GENERATED, "bomb_caller");

    public static final RegistryObject<Item> BOMB_CALLER_GAS = register(CONSUMABLE_TAB, "bomb_caller_gas",
            () -> new ItemBombCaller(new Item.Properties().stacksTo(1), ItemBombCaller.Type.GAS),
            ItemModelType.GENERATED, "bomb_caller");

    public static final RegistryObject<Item> BOMB_CALLER_ORANGE = register(CONSUMABLE_TAB, "bomb_caller_orange",
            () -> new ItemBombCaller(new Item.Properties().stacksTo(1), ItemBombCaller.Type.ORANGE),
            ItemModelType.GENERATED, "bomb_caller");

    public static final RegistryObject<Item> BOMB_CALLER_NUKE = register(CONSUMABLE_TAB, "bomb_caller_nuke",
            () -> new ItemBombCaller(new Item.Properties().stacksTo(1), ItemBombCaller.Type.NUKE),
            ItemModelType.GENERATED, "bomb_caller");

    public static final RegistryObject<Item> BOMB_CALLER_STINGER = register(CONSUMABLE_TAB, "bomb_caller_stinger",
            () -> new ItemBombCaller(new Item.Properties().stacksTo(1), ItemBombCaller.Type.STINGER),
            ItemModelType.GENERATED, "bomb_caller");

    public static final RegistryObject<Item> BOMB_CALLER_BOXCAR = register(CONSUMABLE_TAB, "bomb_caller_boxcar",
            () -> new ItemBombCaller(new Item.Properties().stacksTo(1), ItemBombCaller.Type.BOXCAR),
            ItemModelType.GENERATED, "bomb_caller");

    public static final RegistryObject<Item> BOMB_CALLER_CLOUD = register(CONSUMABLE_TAB, "bomb_caller_cloud",
            () -> new ItemBombCaller(new Item.Properties().stacksTo(1), ItemBombCaller.Type.CLOUD),
            ItemModelType.GENERATED, "bomb_caller");

    public static final RegistryObject<Item> STEALTH_BOY = register(CONSUMABLE_TAB, "stealth_boy",
            () -> new ItemStealthBoy(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SERUM = register(WEAPON_TAB, "serum",
            () -> new ItemModSerum(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEART_PIECE = register(WEAPON_TAB, "heart_piece",
            () -> new ItemModHealth(new Item.Properties().stacksTo(1), 5F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEART_CONTAINER = register(WEAPON_TAB, "heart_container",
            () -> new ItemModHealth(new Item.Properties().stacksTo(1), 20F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEART_BOOSTER = register(WEAPON_TAB, "heart_booster",
            () -> new ItemModHealth(new Item.Properties().stacksTo(1), 40F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> HEART_FAB = register(WEAPON_TAB, "heart_fab",
            () -> new ItemModHealth(new Item.Properties().stacksTo(1), 60F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLACK_DIAMOND = register(WEAPON_TAB, "black_diamond",
            () -> new ItemModHealth(new Item.Properties().stacksTo(1), 40F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SCRUMPY = register(WEAPON_TAB, "scrumpy",
            () -> new ItemModRevive(new Item.Properties().stacksTo(1).durability(1), 1),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> WILD_P = register(WEAPON_TAB, "wild_p",
            () -> new ItemModRevive(new Item.Properties().stacksTo(1).durability(3), 3),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LAUNCH_CODE_PIECE = register(PARTS_TAB, "launch_code_piece",
            () -> new Item(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LAUNCH_CODE = register(PARTS_TAB, "launch_code",
            () -> new Item(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LAUNCH_KEY = register(PARTS_TAB, "launch_key",
            () -> new Item(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CANNED_CONSERVE = register("canned_conserve",
            () -> new ItemConserve(new Item.Properties().stacksTo(64)),
            ItemModelType.ENUM_ITEM,
            ItemConserve.EnumFoodType.class);

    public static final RegistryObject<Item> CAN_KEY = register(CONSUMABLE_TAB, "can_key",
            () -> new Item(new Item.Properties().stacksTo(64)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLUEPRINT_FOLDER = register(TEMPLATE_TAB, "blueprint_folder",
            () -> new ItemBlueprintFolder(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLUEPRINTS = register(TEMPLATE_TAB, "blueprints",
            () -> new ItemBlueprints(new Item.Properties().stacksTo(64)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SPIDER_MILK = register(WEAPON_TAB, "spider_milk",
            () -> new ItemModMilk(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BANDAID = register(WEAPON_TAB, "bandaid",
            () -> new ItemModBandaid(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> WD40 = register(WEAPON_TAB, "wd40",
            () -> new ItemModWD40(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PILE_BRICK = register(BLOCK_TAB, "pile_brick",
            () -> new BlockItem(ModBlocks.PILE_BRICK.get(), new Item.Properties()));

    public static final RegistryObject<Item> PILE_MK2_LOADER = register(MACHINE_TAB, "pile_device_loader",
            () -> new ItemPileDevice(ModBlocks.PILE_MK2_LOADER.get(),
                    com.hbm.blocks.machine.pile.PileDeviceKind.LOADER, new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> PILE_MK2_VENT = register(MACHINE_TAB, "pile_device_vent",
            () -> new ItemPileDevice(ModBlocks.PILE_MK2_VENT.get(),
                    com.hbm.blocks.machine.pile.PileDeviceKind.VENT, new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> PILE_MK2_CONTROL = register(MACHINE_TAB, "pile_device_control",
            () -> new ItemPileDevice(ModBlocks.PILE_MK2_CONTROL.get(),
                    com.hbm.blocks.machine.pile.PileDeviceKind.CONTROL, new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> BLOCK_GRAPHITE = register(BLOCK_TAB, "block_graphite",
            () -> new BlockItem(ModBlocks.BLOCK_GRAPHITE.get(), new Item.Properties()));









    public static final RegistryObject<Item> SAT_MAPPER_ITEM = register(MISSILE_TAB, "sat/sat_mapper",
            () -> new SatItem(ModBlocks.SAT_MAPPER.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAT_RADAR_ITEM = register(MISSILE_TAB, "sat/sat_radar",
            () -> new SatItem(ModBlocks.SAT_RADAR.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAT_SCANNER_ITEM = register(MISSILE_TAB, "sat/sat_scanner",
            () -> new SatItem(ModBlocks.SAT_SCANNER.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAT_LASER_ITEM = register(MISSILE_TAB, "sat/sat_laser",
            () -> new SatItem(ModBlocks.SAT_LASER.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAT_FOEQ_ITEM = register(MISSILE_TAB, "sat/sat_foeq",
            () -> new SatItem(ModBlocks.SAT_FOEQ.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAT_RESONATOR_ITEM = register(MISSILE_TAB, "sat/sat_resonator",
            () -> new SatItem(ModBlocks.SAT_RESONATOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAT_DOCK = register(MISSILE_TAB, "sat/sat_dock",
            () -> new SatItem(ModBlocks.SAT_DOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> TEKTITE = register(BLOCK_TAB, "tektite",
            () -> new BlockItem(ModBlocks.TEKTITE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PRIBRIS_BURNING = register(BLOCK_TAB, "rbmk/rbmk_debris_burning",
            () -> new BlockItem(ModBlocks.PRIBRIS_BURNING.get(), new Item.Properties()));
    public static final RegistryObject<Item> PRIBRIS_RADIATING = register(BLOCK_TAB, "rbmk/rbmk_debris_radiating",
            () -> new BlockItem(ModBlocks.PRIBRIS_RADIATING.get(), new Item.Properties()));

    public static final RegistryObject<Item> PRIBRIS = register(BLOCK_TAB, "rbmk/rbmk_debris",
            () -> new BlockItem(ModBlocks.PRIBRIS.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_TEKTITE_OSMIRIDIUM = register(BLOCK_TAB, "ore_tektite_osmiridium",
            () -> new BlockItem(ModBlocks.ORE_TEKTITE_OSMIRIDIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> RING_STARMETAL = register(PARTS_TAB, "ring_starmetal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MYSTERYSHOVEL = register(CONTROL_TAB, "mystery_shovel",
            () -> new ItemMS(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_U238M2 = register(PARTS_TAB, "ingot_u238m2",
            () -> new ItemUnstable(new Item.Properties().stacksTo(1), 350, 200),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEBRIS_GRAPHITE = register(CONTROL_TAB, "debris_graphite",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEBRIS_METAL = register(CONTROL_TAB, "debris_metal",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEBRIS_FUEL = register(CONTROL_TAB, "debris_fuel",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEBRIS_CONCRETE = register(CONTROL_TAB, "debris_concrete",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEBRIS_EXCHANGER = register(CONTROL_TAB, "debris_exchanger",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEBRIS_SHRAPNEL = register(CONTROL_TAB, "debris_shrapnel",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEBRIS_ELEMENT = register(CONTROL_TAB, "debris_element",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> FINS_FLAT = register(PARTS_TAB, "fins_flat",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FINS_SMALL_STEEL = register(PARTS_TAB, "fins_small_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FINS_BIG_STEEL = register(PARTS_TAB, "fins_big_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FINS_TRI_STEEL = register(PARTS_TAB, "fins_tri_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FINS_QUAD_TITANIUM = register(PARTS_TAB, "fins_quad_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTS_LEGENDARY_T1 = register(PARTS_TAB, "parts_legendary_t1",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTS_LEGENDARY_T2 = register(PARTS_TAB, "parts_legendary_t2",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PARTS_LEGENDARY_T3 = register(PARTS_TAB, "parts_legendary_t3",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LASER_CRYSTAL_CO2 = register(CONTROL_TAB, "laser_crystal_co2",
            () -> new ItemFELCrystal(new Item.Properties().stacksTo(1), ItemFELCrystal.EnumWavelengths.IR),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LASER_CRYSTAL_BISMUTH = register(CONTROL_TAB, "laser_crystal_bismuth",
            () -> new ItemFELCrystal(new Item.Properties().stacksTo(1), ItemFELCrystal.EnumWavelengths.VISIBLE),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LASER_CRYSTAL_CMB = register(CONTROL_TAB, "laser_crystal_cmb",
            () -> new ItemFELCrystal(new Item.Properties().stacksTo(1), ItemFELCrystal.EnumWavelengths.UV),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LASER_CRYSTAL_DNT = register(CONTROL_TAB, "laser_crystal_dnt",
            () -> new ItemFELCrystal(new Item.Properties().stacksTo(1), ItemFELCrystal.EnumWavelengths.GAMMA),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LASER_CRYSTAL_DIGAMMA = register(CONTROL_TAB, "laser_crystal_digamma",
            () -> new ItemFELCrystal(new Item.Properties().stacksTo(1), ItemFELCrystal.EnumWavelengths.DRX),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> RANGEFINDER = register(WEAPON_TAB, "rangefinder",
            () -> new ItemRangefinder(new Item.Properties().stacksTo(1)),
            ItemModelType.HANDHELD);

    public static final RegistryObject<Item> BOMB_WAFFLE = register(CONSUMABLE_TAB, "bomb_waffle",
            () -> new ItemWaffle(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(20)
                            .saturationMod(0.6F)
                            .build())
                    .stacksTo(16)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SCHNITZEL_VEGAN = register(CONSUMABLE_TAB, "schnitzel_vegan",
            () -> new ItemSchnitzelVegan(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(0)
                            .saturationMod(0.1F)
                            .alwaysEat()
                            .build())
                    .stacksTo(64)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> COTTON_CANDY = register(CONSUMABLE_TAB, "cotton_candy",
            () -> new ItemCottonCandy(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(5)
                            .saturationMod(0.6F)
                            .alwaysEat()
                            .build())
                    .stacksTo(64)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> APPLE_SCHRABIDIUM_NUGGET = register(CONSUMABLE_TAB, "apple_schrabidium_nugget",
            () -> new ItemAppleSchrabidium(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(20).saturationMod(100).alwaysEat().build())
                    .stacksTo(64), 0),
            ItemModelType.GENERATED, "apple_schrabidium");

    public static final RegistryObject<Item> APPLE_SCHRABIDIUM_INGOT = register(CONSUMABLE_TAB, "apple_schrabidium_ingot",
            () -> new ItemAppleSchrabidium(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(20).saturationMod(100).alwaysEat().build())
                    .stacksTo(64), 1),
            ItemModelType.GENERATED, "apple_schrabidium");

    public static final RegistryObject<Item> APPLE_SCHRABIDIUM_BLOCK = register(CONSUMABLE_TAB, "apple_schrabidium_block",
            () -> new ItemAppleSchrabidium(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(20).saturationMod(100).alwaysEat().build())
                    .stacksTo(64), 2),
            ItemModelType.GENERATED, "apple_schrabidium");

    public static final RegistryObject<Item> APPLE_LEAD_NUGGET = register(CONSUMABLE_TAB, "apple_lead_nugget",
            () -> new ItemAppleSchrabidium(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(20).saturationMod(100).alwaysEat().build())
                    .stacksTo(64), 0),
            ItemModelType.GENERATED, "apple_lead");

    public static final RegistryObject<Item> APPLE_LEAD_INGOT = register(CONSUMABLE_TAB, "apple_lead_ingot",
            () -> new ItemAppleSchrabidium(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(20).saturationMod(100).alwaysEat().build())
                    .stacksTo(64), 1),
            ItemModelType.GENERATED, "apple_lead");

    public static final RegistryObject<Item> APPLE_LEAD_BLOCK = register(CONSUMABLE_TAB, "apple_lead_block",
            () -> new ItemAppleSchrabidium(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(20).saturationMod(100).alwaysEat().build())
                    .stacksTo(64), 2),
            ItemModelType.GENERATED, "apple_lead");

    public static final RegistryObject<Item> APPLE_EUPHEMIUM = register(CONSUMABLE_TAB, "apple_euphemium",
            () -> new ItemAppleEuphemium(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(20)
                            .saturationMod(100)
                            .alwaysEat()
                            .build())
                    .stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> TEM_FLAKES_CHEAP = register(CONSUMABLE_TAB, "tem_flakes_cheap",
            () -> new ItemTemFlakes(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(0)
                            .saturationMod(0)
                            .alwaysEat()
                            .build())
                    .stacksTo(64), 0),
            ItemModelType.GENERATED, "tem_flakes");

    public static final RegistryObject<Item> TEM_FLAKES_NORMAL = register(CONSUMABLE_TAB, "tem_flakes_normal",
            () -> new ItemTemFlakes(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(0)
                            .saturationMod(0)
                            .alwaysEat()
                            .build())
                    .stacksTo(64), 1),
            ItemModelType.GENERATED, "tem_flakes");

    public static final RegistryObject<Item> TEM_FLAKES_EXPENSIVE = register(CONSUMABLE_TAB, "tem_flakes_expensive",
            () -> new ItemTemFlakes(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(0)
                            .saturationMod(0)
                            .alwaysEat()
                            .build())
                    .stacksTo(64), 2),
            ItemModelType.GENERATED, "tem_flakes");

    public static final RegistryObject<Item> GLOWING_STEW = register(CONSUMABLE_TAB, "glowing_stew",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationMod(0.6F)
                            .build())
                    .stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BALEFIRE_SCRAMBLED = register(CONSUMABLE_TAB, "balefire_scrambled",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationMod(0.6F)
                            .build())
                    .stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BALEFIRE_AND_HAM = register(CONSUMABLE_TAB, "balefire_and_ham",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationMod(0.6F)
                            .build())
                    .stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PANCAKE = register(CONSUMABLE_TAB, "pancake",
            () -> new ItemPancake(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(20)
                            .saturationMod(20)
                            .alwaysEat()
                            .build())
                    .stacksTo(16)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_SMORE = register(PARTS_TAB, "ingot_smore",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(10)
                            .saturationMod(20)
                            .build())
                    .stacksTo(64)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MARSHMALLOW_NORMAL = register(CONSUMABLE_TAB, "marshmallow_normal",
            () -> new ItemMarshmallow(new Item.Properties()
                    .stacksTo(1), 0),
            ItemModelType.GENERATED, "marshmallow");

    public static final RegistryObject<Item> MARSHMALLOW_ROASTED = register(CONSUMABLE_TAB, "marshmallow_roasted",
            () -> new ItemMarshmallow(new Item.Properties()
                    .stacksTo(1), 1),
            ItemModelType.GENERATED, "marshmallow_roasted");

    public static final RegistryObject<Item> MUCHO_MANGO = register(CONSUMABLE_TAB, "mucho_mango",
            () -> new ItemMuchoMango(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(10)
                            .saturationMod(0.6F)
                            .alwaysEat()
                            .build())
                    .stacksTo(16)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CANTEEN_VODKA = register(CONSUMABLE_TAB, "canteen_vodka",
            () -> new ItemCanteen(new Item.Properties()
                    .durability(180)),
            ItemModelType.GENERATED);


    // RodRecipes: distinct registry identities replace legacy metadata variants.
    public static final RegistryObject<Item> ROD_ZIRNOX_NATURAL_URANIUM = register(PARTS_TAB, "rod_zirnox_natural_uranium", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_URANIUM = register(PARTS_TAB, "rod_zirnox_uranium", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_TH232 = register(PARTS_TAB, "rod_zirnox_th232", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_THORIUM = register(PARTS_TAB, "rod_zirnox_thorium", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_MOX = register(PARTS_TAB, "rod_zirnox_mox", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_PLUTONIUM = register(PARTS_TAB, "rod_zirnox_plutonium", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_U233 = register(PARTS_TAB, "rod_zirnox_u233", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_U235 = register(PARTS_TAB, "rod_zirnox_u235", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_LES = register(PARTS_TAB, "rod_zirnox_les", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_LITHIUM = register(PARTS_TAB, "rod_zirnox_lithium", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_ZFB_MOX = register(PARTS_TAB, "rod_zirnox_zfb_mox", () -> new com.hbm.items.machine.ItemZirnoxRod(new Item.Properties()), ItemModelType.GENERATED);

    // Breeding rod variants: separate registry IDs instead of damage metadata.
    public static final RegistryObject<Item> ROD_LITHIUM = register(PARTS_TAB, "rod_lithium", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_TRITIUM = register(PARTS_TAB, "rod_tritium", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_CO = register(PARTS_TAB, "rod_co", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_CO60 = register(PARTS_TAB, "rod_co60", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_RA226 = register(PARTS_TAB, "rod_ra226", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_AC227 = register(PARTS_TAB, "rod_ac227", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_TH232 = register(PARTS_TAB, "rod_th232", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_THF = register(PARTS_TAB, "rod_thf", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_U235 = register(PARTS_TAB, "rod_u235", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_NP237 = register(PARTS_TAB, "rod_np237", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_U238 = register(PARTS_TAB, "rod_u238", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_PU238 = register(PARTS_TAB, "rod_pu238", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_PU239 = register(PARTS_TAB, "rod_pu239", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_RGP = register(PARTS_TAB, "rod_rgp", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_WASTE = register(PARTS_TAB, "rod_waste", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_LEAD = register(PARTS_TAB, "rod_lead", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_URANIUM = register(PARTS_TAB, "rod_uranium", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_LITHIUM = register(PARTS_TAB, "rod_dual_lithium", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_TRITIUM = register(PARTS_TAB, "rod_dual_tritium", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_CO = register(PARTS_TAB, "rod_dual_co", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_CO60 = register(PARTS_TAB, "rod_dual_co60", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_RA226 = register(PARTS_TAB, "rod_dual_ra226", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_AC227 = register(PARTS_TAB, "rod_dual_ac227", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_TH232 = register(PARTS_TAB, "rod_dual_th232", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_THF = register(PARTS_TAB, "rod_dual_thf", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_U235 = register(PARTS_TAB, "rod_dual_u235", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_NP237 = register(PARTS_TAB, "rod_dual_np237", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_U238 = register(PARTS_TAB, "rod_dual_u238", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_PU238 = register(PARTS_TAB, "rod_dual_pu238", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_PU239 = register(PARTS_TAB, "rod_dual_pu239", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_RGP = register(PARTS_TAB, "rod_dual_rgp", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_WASTE = register(PARTS_TAB, "rod_dual_waste", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_LEAD = register(PARTS_TAB, "rod_dual_lead", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_URANIUM = register(PARTS_TAB, "rod_dual_uranium", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_LITHIUM = register(PARTS_TAB, "rod_quad_lithium", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_TRITIUM = register(PARTS_TAB, "rod_quad_tritium", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_CO = register(PARTS_TAB, "rod_quad_co", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_CO60 = register(PARTS_TAB, "rod_quad_co60", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_RA226 = register(PARTS_TAB, "rod_quad_ra226", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_AC227 = register(PARTS_TAB, "rod_quad_ac227", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_TH232 = register(PARTS_TAB, "rod_quad_th232", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_THF = register(PARTS_TAB, "rod_quad_thf", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_U235 = register(PARTS_TAB, "rod_quad_u235", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_NP237 = register(PARTS_TAB, "rod_quad_np237", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_U238 = register(PARTS_TAB, "rod_quad_u238", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_PU238 = register(PARTS_TAB, "rod_quad_pu238", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_PU239 = register(PARTS_TAB, "rod_quad_pu239", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_RGP = register(PARTS_TAB, "rod_quad_rgp", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_WASTE = register(PARTS_TAB, "rod_quad_waste", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_LEAD = register(PARTS_TAB, "rod_quad_lead", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_URANIUM = register(PARTS_TAB, "rod_quad_uranium", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);


    // Distinct Watz pellets and PWR fuel cartridges; no legacy metadata.
    public static final RegistryObject<Item> WATZ_PELLET_SCHRABIDIUM = register(PARTS_TAB, "watz_pellet_schrabidium", () -> new ItemWatzPellet(SpentFuelVariants.Watz.SCHRABIDIUM, new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> WATZ_PELLET_HES = register(PARTS_TAB, "watz_pellet_hes", () -> new ItemWatzPellet(SpentFuelVariants.Watz.HES, new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> WATZ_PELLET_MES = register(PARTS_TAB, "watz_pellet_mes", () -> new ItemWatzPellet(SpentFuelVariants.Watz.MES, new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> WATZ_PELLET_LES = register(PARTS_TAB, "watz_pellet_les", () -> new ItemWatzPellet(SpentFuelVariants.Watz.LES, new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> WATZ_PELLET_HEN = register(PARTS_TAB, "watz_pellet_hen", () -> new ItemWatzPellet(SpentFuelVariants.Watz.HEN, new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> WATZ_PELLET_MEU = register(PARTS_TAB, "watz_pellet_meu", () -> new ItemWatzPellet(SpentFuelVariants.Watz.MEU, new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> WATZ_PELLET_MEP = register(PARTS_TAB, "watz_pellet_mep", () -> new ItemWatzPellet(SpentFuelVariants.Watz.MEP, new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> WATZ_PELLET_LEAD = register(PARTS_TAB, "watz_pellet_lead", () -> new ItemWatzPellet(SpentFuelVariants.Watz.LEAD, new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> WATZ_PELLET_BORON = register(PARTS_TAB, "watz_pellet_boron", () -> new ItemWatzPellet(SpentFuelVariants.Watz.BORON, new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> WATZ_PELLET_DU = register(PARTS_TAB, "watz_pellet_du", () -> new ItemWatzPellet(SpentFuelVariants.Watz.DU, new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_MEU = register(PARTS_TAB, "pwr_fuel_meu", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_HEU233 = register(PARTS_TAB, "pwr_fuel_heu233", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_HEU235 = register(PARTS_TAB, "pwr_fuel_heu235", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_MEN = register(PARTS_TAB, "pwr_fuel_men", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_HEN237 = register(PARTS_TAB, "pwr_fuel_hen237", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_MOX = register(PARTS_TAB, "pwr_fuel_mox", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_MEP = register(PARTS_TAB, "pwr_fuel_mep", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_HEP239 = register(PARTS_TAB, "pwr_fuel_hep239", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_HEP241 = register(PARTS_TAB, "pwr_fuel_hep241", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_MEA = register(PARTS_TAB, "pwr_fuel_mea", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_HEA242 = register(PARTS_TAB, "pwr_fuel_hea242", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_HES326 = register(PARTS_TAB, "pwr_fuel_hes326", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_HES327 = register(PARTS_TAB, "pwr_fuel_hes327", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_BFB_AM_MIX = register(PARTS_TAB, "pwr_fuel_bfb_am_mix", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_BFB_PU241 = register(PARTS_TAB, "pwr_fuel_bfb_pu241", () -> new ItemPWRFuel(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ICF_PELLET_EMPTY = register(PARTS_TAB, "icf_pellet_empty", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ICF_PELLET_DEPLETED = register(PARTS_TAB, "icf_pellet_depleted",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_HOT = register(CONTROL_TAB, "pwr_fuel_hot",
            () -> new ItemEnumMulti<>(new Item.Properties(), com.hbm.items.machine.SpentFuelVariants.Pwr.class, true),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> PWR_FUEL_DEPLETED = register("pwr_fuel_depleted",
            () -> new ItemEnumMulti<>(new Item.Properties(), com.hbm.items.machine.SpentFuelVariants.Pwr.class, true),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> WATZ_PELLET_DEPLETED = register("watz_pellet_depleted",
            () -> new ItemEnumMulti<>(new Item.Properties().stacksTo(16), com.hbm.items.machine.SpentFuelVariants.Watz.class, true),
            ItemModelType.ENUM_ITEM, SpentFuelVariants.Watz.class);

    // Missing original RodRecipes materials and spent-fuel identity.
    // SA326/SA327 в 1.7.10 — это шрабидий и солиний: отдельные billet_sa326/sa327/ingot_sa326
    // дублировали бы уже зарегистрированные предметы, поэтому рецепты ссылаются на них напрямую.
    public static final RegistryObject<Item> BILLET_UZH = register(PARTS_TAB, "billet_uzh", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> CIRCUIT_CRYSTAL = register(PARTS_TAB, "circuit_crystal",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ORBITAL_CRYSTAL_CIRCUIT = register(PARTS_TAB, "orbital_crystal_circuit",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> BROKEN_ASSEMBLY_PART = register(PARTS_TAB, "broken_assembly_part",
            () -> new BrokenAssemblyPart(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_ZIRNOX_NATURAL_URANIUM_FUEL_DEPLETED = register(PARTS_TAB, "rod_zirnox_natural_uranium_fuel_depleted", () -> new Item(new Item.Properties().craftRemainder(ModItems.ROD_ZIRNOX_EMPTY.get())), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_DUAL_EMPTY = register(PARTS_TAB, "rod_dual_empty", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> ROD_QUAD_EMPTY = register(PARTS_TAB, "rod_quad_empty", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_EMPTY = register(PARTS_TAB, "rbmk_fuel_empty", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_UEU = register(PARTS_TAB, "rbmk_fuel_ueu",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100_000_000D)
                    .setStats(15)
                    .setFunction(BurnCurve.LOG_TEN)
                    .setDepletionFunction(DepletionCurve.RAISING_SLOPE)
                    .setHeat(0.65)
                    .setMeltingPoint(2865),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_MEU = register(PARTS_TAB, "rbmk_fuel_meu",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100_000_000D)
                    .setStats(20)
                    .setFunction(BurnCurve.LOG_TEN)
                    .setDepletionFunction(DepletionCurve.RAISING_SLOPE)
                    .setHeat(0.65)
                    .setMeltingPoint(2865),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_HEU233 = register(PARTS_TAB, "rbmk_fuel_heu233",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100_000_000D)
                    .setStats(27.5D)
                    .setFunction(BurnCurve.LINEAR)
                    .setHeat(1.25D)
                    .setMeltingPoint(2865),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_HEU235 = register(PARTS_TAB, "rbmk_fuel_heu235",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100_000_000D)
                    .setStats(50)
                    .setFunction(BurnCurve.SQUARE_ROOT)
                    .setMeltingPoint(2865),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_UZH = register(PARTS_TAB, "rbmk_fuel_uzh",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(50_000_000D)
                    .setStats(30)
                    .setFunction(BurnCurve.LOG_TEN)
                    .setDepletionFunction(DepletionCurve.GENTLE_SLOPE)
                    .setHeat(0.75)
                    .setHeatCoeff(1_000D, 500D)
                    .setDiffusion(0.1D)
                    .setMeltingPoint(1845),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_THMEU = register(PARTS_TAB, "rbmk_fuel_thmeu",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(20)
                    .setFunction(BurnCurve.PLATEAU)
                    .setDepletionFunction(DepletionCurve.BOOSTED_SLOPE)
                    .setHeat(0.65D)
                    .setMeltingPoint(3350),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_MOX = register(PARTS_TAB, "rbmk_fuel_mox",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(40)
                    .setFunction(BurnCurve.LOG_TEN)
                    .setDepletionFunction(DepletionCurve.RAISING_SLOPE)
                    .setMeltingPoint(2815),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_LEP = register(PARTS_TAB, "rbmk_fuel_lep",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(35)
                    .setFunction(BurnCurve.LOG_TEN)
                    .setDepletionFunction(DepletionCurve.RAISING_SLOPE)
                    .setHeat(0.75D)
                    .setMeltingPoint(2744),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_MEP = register(PARTS_TAB, "rbmk_fuel_mep",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(35)
                    .setFunction(BurnCurve.SQUARE_ROOT)
                    .setMeltingPoint(2744),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_HEP239 = register(PARTS_TAB, "rbmk_fuel_hep239",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(30)
                    .setFunction(BurnCurve.LINEAR)
                    .setHeat(1.25D)
                    .setMeltingPoint(2744),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_HEP241 = register(PARTS_TAB, "rbmk_fuel_hep241",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(40)
                    .setFunction(BurnCurve.LINEAR)
                    .setHeat(1.75D)
                    .setMeltingPoint(2744),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_LEA = register(PARTS_TAB, "rbmk_fuel_lea",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(60, 10)
                    .setFunction(BurnCurve.SQUARE_ROOT)
                    .setDepletionFunction(DepletionCurve.RAISING_SLOPE)
                    .setHeat(1.5D)
                    .setMeltingPoint(2386),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_MEA = register(PARTS_TAB, "rbmk_fuel_mea",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(35D, 20)
                    .setFunction(BurnCurve.ARCH)
                    .setHeat(1.75D)
                    .setMeltingPoint(2386),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_HEA241 = register(PARTS_TAB, "rbmk_fuel_hea241",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(65, 15)
                    .setFunction(BurnCurve.SQUARE_ROOT)
                    .setHeat(1.85D)
                    .setMeltingPoint(2386)
                    .setNeutronTypes(NeutronSpeed.FAST, NeutronSpeed.FAST),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_HEA242 = register(PARTS_TAB, "rbmk_fuel_hea242",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(45)
                    .setFunction(BurnCurve.LINEAR)
                    .setHeat(2D)
                    .setMeltingPoint(2386),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_MEN = register(PARTS_TAB, "rbmk_fuel_men",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(30)
                    .setFunction(BurnCurve.SQUARE_ROOT)
                    .setDepletionFunction(DepletionCurve.RAISING_SLOPE)
                    .setHeat(0.75)
                    .setMeltingPoint(2800)
                    .setNeutronTypes(NeutronSpeed.ANY, NeutronSpeed.FAST),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_HEN = register(PARTS_TAB, "rbmk_fuel_hen",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(40)
                    .setFunction(BurnCurve.SQUARE_ROOT)
                    .setMeltingPoint(2800)
                    .setNeutronTypes(NeutronSpeed.FAST, NeutronSpeed.FAST),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_PO210BE = register(PARTS_TAB, "rbmk_fuel_po210be",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(25000000D)
                    .setStats(0D, 50)
                    .setFunction(BurnCurve.PASSIVE)
                    .setDepletionFunction(DepletionCurve.LINEAR)
                    .setXenon(0.0D, 50D)
                    .setHeat(0.1D)
                    .setDiffusion(0.05D)
                    .setMeltingPoint(1287)
                    .setNeutronTypes(NeutronSpeed.SLOW, NeutronSpeed.SLOW),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_RA226BE = register(PARTS_TAB, "rbmk_fuel_ra226be",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(0D, 20)
                    .setFunction(BurnCurve.PASSIVE)
                    .setDepletionFunction(DepletionCurve.LINEAR)
                    .setXenon(0.0D, 50D)
                    .setHeat(0.035D)
                    .setDiffusion(0.5D)
                    .setMeltingPoint(700)
                    .setNeutronTypes(NeutronSpeed.SLOW, NeutronSpeed.SLOW),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_PU238BE = register(PARTS_TAB, "rbmk_fuel_pu238be",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(50000000D)
                    .setStats(40, 40)
                    .setFunction(BurnCurve.SQUARE_ROOT)
                    .setHeat(0.1D)
                    .setDiffusion(0.05D)
                    .setMeltingPoint(1287)
                    .setNeutronTypes(NeutronSpeed.SLOW, NeutronSpeed.SLOW),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_LEAUS = register(PARTS_TAB, "rbmk_fuel_leaus",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(30)
                    .setFunction(BurnCurve.SIGMOID)
                    .setDepletionFunction(DepletionCurve.LINEAR)
                    .setXenon(0.05D, 50D)
                    .setHeat(1.5D)
                    .setMeltingPoint(7029),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_HEAUS = register(PARTS_TAB, "rbmk_fuel_heaus",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(35)
                    .setFunction(BurnCurve.LINEAR)
                    .setXenon(0.05D, 50D)
                    .setHeat(1.5D)
                    .setMeltingPoint(5211),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_BALEFIRE = register(PARTS_TAB, "rbmk_fuel_balefire",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(100, 35)
                    .setFunction(BurnCurve.LINEAR)
                    .setXenon(0.0D, 50D)
                    .setHeat(3D)
                    .setMeltingPoint(3652),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_LES = register(PARTS_TAB, "rbmk_fuel_les",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(50)
                    .setFunction(BurnCurve.SQUARE_ROOT)
                    .setHeat(1.25D)
                    .setMeltingPoint(2500)
                    .setNeutronTypes(NeutronSpeed.SLOW, NeutronSpeed.SLOW),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_MES = register(PARTS_TAB, "rbmk_fuel_mes",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(75D)
                    .setFunction(BurnCurve.ARCH)
                    .setHeat(1.5D)
                    .setMeltingPoint(2750),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_HES = register(PARTS_TAB, "rbmk_fuel_hes",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(90)
                    .setFunction(BurnCurve.LINEAR)
                    .setDepletionFunction(DepletionCurve.LINEAR)
                    .setHeat(1.75D)
                    .setMeltingPoint(3000),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_BALEFIRE_GOLD = register(PARTS_TAB, "rbmk_fuel_balefire_gold",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(100000000D)
                    .setStats(50, 10)
                    .setFunction(BurnCurve.ARCH)
                    .setDepletionFunction(DepletionCurve.LINEAR)
                    .setXenon(0.0D, 50D)
                    .setMeltingPoint(2000),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_FLASHLEAD = register(PARTS_TAB, "rbmk_fuel_flashlead",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(250000000D)
                    .setStats(40, 50)
                    .setFunction(BurnCurve.ARCH)
                    .setDepletionFunction(DepletionCurve.LINEAR)
                    .setXenon(0.0D, 50D)
                    .setMeltingPoint(2050),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_ZFB_BISMUTH = register(PARTS_TAB, "rbmk_fuel_zfb_bismuth",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(50000000D)
                    .setStats(20)
                    .setFunction(BurnCurve.SQUARE_ROOT)
                    .setHeat(1.75D)
                    .setMeltingPoint(2744),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_ZFB_PU241 = register(PARTS_TAB, "rbmk_fuel_zfb_pu241",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(50000000D)
                    .setStats(20)
                    .setFunction(BurnCurve.SQUARE_ROOT)
                    .setMeltingPoint(2865),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_ZFB_AM_MIX = register(PARTS_TAB, "rbmk_fuel_zfb_am_mix",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(50000000D)
                    .setStats(20)
                    .setFunction(BurnCurve.LINEAR)
                    .setHeat(1.75D)
                    .setMeltingPoint(2744),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_FUEL_DRX = register(PARTS_TAB, "rbmk_fuel_drx",
            () -> new ItemRBMKFuel(new Item.Properties())
                    .setYield(10000000D)
                    .setStats(1000, 10)
                    .setFunction(BurnCurve.QUADRATIC)
                    .setHeat(0.1D)
                    .setMeltingPoint(100000),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ROD_EMPTY = register(PARTS_TAB, "rod_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CIGARETTE = register(CONSUMABLE_TAB, "cigarette",
            () -> new ItemCigarette(new Item.Properties()
                    .stacksTo(16), false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CRACKPIPE = register(CONSUMABLE_TAB, "crackpipe",
            () -> new ItemCigarette(new Item.Properties()
                    .stacksTo(16), true),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PLANT_ITEM_TOBACCO = register(PARTS_TAB, "plant_tobacco",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED, "plant_tobacco");

    public static final RegistryObject<Item> PLANT_ITEM_ROPE = register(PARTS_TAB, "plant_rope",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED, "plant_rope");

    public static final RegistryObject<Item> PLANT_ITEM_MUSTARDWILLOW = register(PARTS_TAB, "plant_mustardwillow",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED, "plant_mustardwillow");

    public static final RegistryObject<Item> CATALYTIC_CONVERTER = register(PARTS_TAB, "catalytic_converter",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_KEVLAR = register(PARTS_TAB, "insert_kevlar",
            () -> new ItemModInsert(new Item.Properties().durability(1500), 1F, 0.9F, 1F, 1F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_SAPI = register(PARTS_TAB, "insert_sapi",
            () -> new ItemModInsert(new Item.Properties().durability(1750), 1F, 0.85F, 1F, 1F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_ESAPI = register(PARTS_TAB, "insert_esapi",
            () -> new ItemModInsert(new Item.Properties().durability(2000), 0.95F, 0.8F, 1F, 1F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_XSAPI = register(PARTS_TAB, "insert_xsapi",
            () -> new ItemModInsert(new Item.Properties().durability(2500), 0.9F, 0.75F, 1F, 1F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_STEEL = register(PARTS_TAB, "insert_steel",
            () -> new ItemModInsert(new Item.Properties().durability(1000), 1F, 0.95F, 0.75F, 0.95F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_DU = register(PARTS_TAB, "insert_du",
            () -> new ItemModInsert(new Item.Properties().durability(1500), 0.9F, 0.85F, 0.5F, 0.9F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_POLONIUM = register(PARTS_TAB, "insert_polonium",
            () -> new ItemModInsert(new Item.Properties().durability(500), 0.9F, 1F, 0.95F, 0.9F, true),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_GHIORSIUM = register(PARTS_TAB, "insert_ghiorsium",
            () -> new ItemModInsert(new Item.Properties().durability(2000), 0.8F, 0.75F, 0.35F, 0.9F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_ERA = register(PARTS_TAB, "insert_era",
            () -> new ItemModInsert(new Item.Properties().durability(25), 0.5F, 1F, 0.25F, 1F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_YHARONITE = register(PARTS_TAB, "insert_yharonite",
            () -> new ItemModInsert(new Item.Properties().durability(9999), 0.01F, 1F, 1F, 1F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INSERT_DOXIUM = register(PARTS_TAB, "insert_doxium",
            () -> new ItemModInsert(new Item.Properties().durability(9999), 5.0F, 1F, 1F, 1F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> AUSTRALIUM_III = register(PARTS_TAB, "australium_iii",
            () -> new ItemModShield(new Item.Properties().stacksTo(1), 25F),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SERVO_SET = register(PARTS_TAB, "servo_set",
            () -> new ItemModServos(new Item.Properties().stacksTo(1), false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SERVO_SET_DESH = register(PARTS_TAB, "servo_set_desh",
            () -> new ItemModServos(new Item.Properties().stacksTo(1), true),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PADS_RUBBER = register(PARTS_TAB, "pads_rubber",
            () -> new ItemModPads(new Item.Properties().stacksTo(1), 0.5F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PADS_SLIME = register(PARTS_TAB, "pads_slime",
            () -> new ItemModPads(new Item.Properties().stacksTo(1), 0.25F, false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PADS_STATIC = register(PARTS_TAB, "pads_static",
            () -> new ItemModPads(new Item.Properties().stacksTo(1), 0.75F, true),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARMOR_BATTERY = register(PARTS_TAB, "armor_battery",
            () -> new ItemModBattery(1.25D),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARMOR_BATTERY_MK2 = register(PARTS_TAB, "armor_battery_mk2",
            () -> new ItemModBattery(1.5D),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARMOR_BATTERY_MK3 = register(PARTS_TAB, "armor_battery_mk3",
            () -> new ItemModBattery(2D),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MACHINE_BATTERY_SOCKET = register(MACHINE_TAB, "machine_battery_socket",
            () -> new com.hbm.items.block.EnergyNetworkItem(ModBlocks.MACHINE_BATTERY_SOCKET.get(), new Item.Properties(),
                    com.hbm.items.block.EnergyNetworkItem.Shape.SOCKET));

    public static final RegistryObject<Item> MACHINE_BATTERY_REDD = register(MACHINE_TAB, "machine_battery_redd",
            () -> new com.hbm.items.block.EnergyNetworkItem(ModBlocks.MACHINE_BATTERY_REDD.get(), new Item.Properties().stacksTo(1),
                    com.hbm.items.block.EnergyNetworkItem.Shape.REDD));

    public static final RegistryObject<Item> NETWORK_SEPARATOR = register(MACHINE_TAB, "network_separator",
            () -> new com.hbm.items.block.EnergyNetworkItem(ModBlocks.NETWORK_SEPARATOR.get(), new Item.Properties(),
                    com.hbm.items.block.EnergyNetworkItem.Shape.SEPARATOR));

    public static final RegistryObject<Item> RED_PYLON_LARGE = register(MACHINE_TAB, "machines/pylon_large",
            () -> new com.hbm.items.machine.CondenserMachineItem(ModBlocks.RED_PYLON_LARGE.get(), new Item.Properties(), "pylon_large"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> SUBSTATION = register(MACHINE_TAB, "substation",
            () -> new com.hbm.items.block.EnergyNetworkItem(ModBlocks.SUBSTATION.get(), new Item.Properties(),
                    com.hbm.items.block.EnergyNetworkItem.Shape.SUBSTATION));

    public static final RegistryObject<Item> MACHINE_CONVERTER_RF_HE = register(MACHINE_TAB, "machine_converter_rf_he",
            () -> new BlockItem(ModBlocks.MACHINE_CONVERTER_RF_HE.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_CONVERTER_HE_RF = register(MACHINE_TAB, "machine_converter_he_rf",
            () -> new BlockItem(ModBlocks.MACHINE_CONVERTER_HE_RF.get(), new Item.Properties()));

    public static final RegistryObject<Item> CAPACITOR_COPPER = register(MACHINE_TAB, "capacitor_copper",
            () -> new CapacitorItem(ModBlocks.CAPACITOR_COPPER.get(), new Item.Properties()));

    public static final RegistryObject<Item> LODESTONE = register(PARTS_TAB, "lodestone",
            () -> new ItemModLodestone(new Item.Properties().stacksTo(1), 5),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> HORSESHOE_MAGNET = register(PARTS_TAB, "horseshoe_magnet",
            () -> new ItemModLodestone(new Item.Properties().stacksTo(1), 8),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INDUSTRIAL_MAGNET = register(PARTS_TAB, "industrial_magnet",
            () -> new ItemModLodestone(new Item.Properties().stacksTo(1), 12),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> QUARTZ_PLUTONIUM = register(PARTS_TAB, "quartz_plutonium",
            () -> new ItemModQuartz(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MORNING_GLORY = register(PARTS_TAB, "morning_glory",
            () -> new ItemModMorningGlory(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INK = register(PARTS_TAB, "ink",
            () -> new ItemModInk(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> ARMOR_POLISH = register(PARTS_TAB, "armor_polish",
            () -> new ItemModPolish(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATHWATER = register(PARTS_TAB, "bathwater",
            () -> new ItemModBathwater(new Item.Properties().stacksTo(1), false),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BATHWATER_MK2 = register(PARTS_TAB, "bathwater_mk2",
            () -> new ItemModBathwater(new Item.Properties().stacksTo(1), true),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> TESLA = register(MACHINE_TAB, "tesla",
            () -> new TeslaItem(ModBlocks.TESLA.get(), new Item.Properties()));

    public static final RegistryObject<Item> METEOR_SPAWNER = register(BLOCK_TAB, "meteor_spawner",
            () -> new BlockItem(ModBlocks.METEOR_SPAWNER.get(), new Item.Properties()));

    public static final RegistryObject<Item> METEOR_BATTERY = register(BLOCK_TAB, "meteor_battery",
            () -> new BlockItem(ModBlocks.METEOR_BATTERY.get(), new Item.Properties()));

    public static final RegistryObject<Item> MEDAL_LIQUIDATOR = register(PARTS_TAB, "medal_liquidator",
            () -> new ItemModMedal(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INJECTOR_5HTP = register(PARTS_TAB, "injector_5htp",
            () -> new ItemModAuto(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> INJECTOR_KNIFE = register(PARTS_TAB, "injector_knife",
            () -> new ItemModKnife(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SHACKLES = register(PARTS_TAB, "shackles",
            () -> new ItemModShackles(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> NEUTRINO_LENS = register(PARTS_TAB, "neutrino_lens",
            () -> new ItemModLens(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> GAS_TESTER = register(PARTS_TAB, "gas_tester",
            () -> new ItemModSensor(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEFUSER_GOLD = register(PARTS_TAB, "defuser_gold",
            () -> new ItemModDefuser(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SAFETY_FUSE = register(PARTS_TAB, "safety_fuse",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BALLISTIC_GAUNTLET = register(PARTS_TAB, "ballistic_gauntlet",
            () -> new ItemModTwoKick(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> NIGHT_VISION = register(PARTS_TAB, "night_vision",
            () -> new ItemModNightVision(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> FILTER_COAL = register(PARTS_TAB, "filter_coal",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DEUTERIUM_FILTER = register(PARTS_TAB, "deuterium_filter",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CATALYST_CLAY = register(PARTS_TAB, "catalyst_clay",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CHEMISTRY_SET = register(CONTROL_TAB, "chemistry_set",
            () -> new ItemCraftingDegradation(100),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CHEMISTRY_SET_BORON = register(CONTROL_TAB, "chemistry_set_boron",
            () -> new ItemCraftingDegradation(0),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CENTRIFUGE_ELEMENT = register(PARTS_TAB, "centrifuge_element",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SHIMMER_HANDLE = register(PARTS_TAB, "shimmer_handle",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> PISTON_SELENIUM = register(PARTS_TAB, "piston_selenium",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MATCHSTICK = register(WEAPON_TAB, "matchstick",
            () -> new ItemMatch(new Item.Properties().stacksTo(64)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DESIGNATOR = register(MISSILE_TAB, "designator",
            () -> new ItemDesignator(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DESIGNATOR_RANGE = register(MISSILE_TAB, "designator_range",
            () -> new ItemDesignatorRange(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DESIGNATOR_MANUAL = register(MISSILE_TAB, "designator_manual",
            () -> new ItemDesignatorManual(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DESIGNATOR_ARTY_RANGE = register(MISSILE_TAB, "designator_arty_range",
            () -> new ItemDesignatorArtyRange(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LAUNCH_PAD = register(MISSILE_TAB, "launch_pad",
            () -> new ItemLaunchPad(ModBlocks.LAUNCH_PAD.get(), new Item.Properties()));

    public static final RegistryObject<Item> LAUNCH_PAD_LARGE = register(MISSILE_TAB, "machines/launch_pad_large",
            () -> new ItemLaunchPadLarge(ModBlocks.LAUNCH_PAD_LARGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> LAUNCH_PAD_RUSTED = register(MISSILE_TAB, "machines/launch_pad_rusted",
            () -> new ItemLaunchPadRusted(ModBlocks.LAUNCH_PAD_RUSTED.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_RADAR = register(MACHINE_TAB, "machines/machine_radar",
            () -> new RadarItem(ModBlocks.MACHINE_RADAR.get(), new Item.Properties()));

    public static final RegistryObject<Item> RADAR_SCREEN = register(MACHINE_TAB, "machines/radar_screen",
            () -> new RadarScreenItem(ModBlocks.RADAR_SCREEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_TELEPORTER = register(MACHINE_TAB, "machines/machine_teleporter",
            () -> new BlockItem(ModBlocks.MACHINE_TELEPORTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> GEIGER = register(MACHINE_TAB, "geiger",
            () -> new GeigerItem(ModBlocks.GEIGER.get(), new Item.Properties()));

    public static final RegistryObject<Item> RADAR_LINKER = register(CONSUMABLE_TAB, "radar_linker",
            () -> new ItemRadarLinker(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "radar_linker");

    public static final RegistryObject<Item> LINKER = register(CONSUMABLE_TAB,"linker",
            () -> new ItemTeleLink(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "linker");

    public static final RegistryObject<Item> SURVEY_SCANNER = register(CONSUMABLE_TAB,"survey_scanner",
            () -> new ItemSurveyScanner(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "survey_scanner");

    public static final RegistryObject<Item> ENTANGLEMENT_KIT = register(CONSUMABLE_TAB,"entanglement_kit",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED,
            "entanglement_kit");

    public static final RegistryObject<Item> DOSIMETER = register(CONSUMABLE_TAB,"dosimeter",
            () -> new ItemDosimeter(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "dosimeter");

    public static final RegistryObject<Item> DIGAMMA_DIAGNOSTIC = register(CONSUMABLE_TAB,"digamma_diagnostic",
            () -> new ItemDigammaDiagnostic(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "digamma_diagnostic");

    public static final RegistryObject<Item> POLLUTION_DETECTOR = register(CONSUMABLE_TAB,"pollution_detector",
            () -> new ItemPollutionDetector(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "pollution_detector");

    public static final RegistryObject<Item> ORE_DENSITY_SCANNER = register(CONSUMABLE_TAB,"ore_density_scanner",
            () -> new ItemOreDensityScanner(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "ore_density_scanner");

    public static final RegistryObject<Item> BEDROCK_ORE_BASE = register(PARTS_TAB, "bedrock_ore_base",
            () -> new ItemBedrockOreBase(new Item.Properties().stacksTo(64)),
            ItemModelType.GENERATED,
            "bedrock_ore");

    public static final RegistryObject<Item> BEDROCK_ORE = register("bedrock_ore",
            () -> new ItemBedrockOreNew(new Item.Properties().stacksTo(64)),
            ItemModelType.ENUM_ITEM_TINTED,
            "bedrock_ore");

    public static final RegistryObject<Item> BEDROCK_ORE_FRAGMENT = register(PARTS_TAB, "bedrock_ore_fragment",
            () -> new com.hbm.items.special.ItemBedrockOreFragment(new Item.Properties()),
            ItemModelType.GENERATED,
            "bedrock_ore_fragment");

    public static final RegistryObject<Item> COLTAN_TOOL = register(CONSUMABLE_TAB,"coltan_tool",
            () -> new ItemColtanCompass(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "coltan_tool");

    public static final RegistryObject<Item> SAT_DESIGNATOR = register(CONSUMABLE_TAB,"sat_designator",
            () -> new ItemSatDesignator(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "sat_designator");

    public static final RegistryObject<Item> SETTINGS_TOOL = register(CONSUMABLE_TAB,"settings_tool",
            () -> new ItemSettingsTool(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "settings_tool");

    public static final RegistryObject<Item> PIPETTE = register(CONTROL_TAB, "pipette",
            () -> new ItemPipette(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED_LAYERED,
            "pipette", "pipette_overlay");

    public static final RegistryObject<Item> PIPETTE_BORON = register(CONTROL_TAB,"pipette_boron",
            () -> new ItemPipette(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "pipette_boron");

    public static final RegistryObject<Item> PIPETTE_LABORATORY = register(CONTROL_TAB,"pipette_laboratory",
            () -> new ItemPipette(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED_LAYERED,
            "pipette_laboratory", "pipette_laboratory_overlay");

    public static final RegistryObject<Item> SIPHON = register(CONTROL_TAB,"siphon",
            () -> new ItemFluidSiphon(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "siphon");

    public static final RegistryObject<Item> MIRROR_TOOL = register(CONSUMABLE_TAB, "mirror_tool",
            () -> new ItemMirrorTool(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "mirror_tool");

    public static final RegistryObject<Item> SOLAR_MIRROR = register(MACHINE_TAB, "machines/solar_mirror",
            () -> new SolarMirrorItem(ModBlocks.SOLAR_MIRROR.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_SOLAR_BOILER = register(MACHINE_TAB, "machines/machine_solar_boiler",
            () -> new SolarBoilerItem(ModBlocks.MACHINE_SOLAR_BOILER.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_BLANK = register(MACHINE_TAB, "rbmk/rbmk_blank",
            () -> new BlockItem(ModBlocks.RBMK_BLANK.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_ABSORBER = register(MACHINE_TAB, "rbmk/rbmk_absorber",
            () -> new BlockItem(ModBlocks.RBMK_ABSORBER.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_MODERATOR = register(MACHINE_TAB, "rbmk/rbmk_moderator",
            () -> new BlockItem(ModBlocks.RBMK_MODERATOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_REFLECTOR = register(MACHINE_TAB, "rbmk/rbmk_reflector",
            () -> new BlockItem(ModBlocks.RBMK_REFLECTOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_ROD = register(MACHINE_TAB, "rbmk/rbmk_rod",
            () -> new BlockItem(ModBlocks.RBMK_ROD.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_ROD_MOD = register(MACHINE_TAB, "rbmk/rbmk_rod_mod",
            () -> new BlockItem(ModBlocks.RBMK_ROD_MOD.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_CONTROL = register(MACHINE_TAB, "rbmk/rbmk_control",
            () -> new BlockItem(ModBlocks.RBMK_CONTROL.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_CONTROL_MOD = register(MACHINE_TAB, "rbmk/rbmk_control_mod",
            () -> new BlockItem(ModBlocks.RBMK_CONTROL_MOD.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_BOILER = register(MACHINE_TAB, "rbmk/rbmk_boiler",
            () -> new BlockItem(ModBlocks.RBMK_BOILER.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_COOLER = register(MACHINE_TAB, "rbmk/rbmk_cooler",
            () -> new BlockItem(ModBlocks.RBMK_COOLER.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_STEAM_INLET = register(MACHINE_TAB, "rbmk/rbmk_steam_inlet",
            () -> new BlockItem(ModBlocks.RBMK_STEAM_INLET.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_STEAM_OUTLET = register(MACHINE_TAB, "rbmk/rbmk_steam_outlet",
            () -> new BlockItem(ModBlocks.RBMK_STEAM_OUTLET.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_STORAGE = register(MACHINE_TAB, "rbmk/rbmk_storage",
            () -> new BlockItem(ModBlocks.RBMK_STORAGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_AUTOLOADER = register(MACHINE_TAB, "rbmk/rbmk_autoloader",
            () -> new BlockItem(ModBlocks.RBMK_AUTOLOADER.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_LOADER = register(MACHINE_TAB, "rbmk/rbmk_loader",
            () -> new BlockItem(ModBlocks.RBMK_LOADER.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_CONTROL_AUTO = register(MACHINE_TAB, "rbmk/rbmk_control_auto",
            () -> new BlockItem(ModBlocks.RBMK_CONTROL_AUTO.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_DISPLAY_BLANK = register(MACHINE_TAB, "rbmk/rbmk_display_blank",
            () -> new BlockItem(ModBlocks.RBMK_DISPLAY_BLANK.get(), new Item.Properties()));
    public static final RegistryObject<Item> RBMK_DISPLAY = register(MACHINE_TAB, "rbmk/rbmk_display",
            () -> new BlockItem(ModBlocks.RBMK_DISPLAY.get(), new Item.Properties()));
    public static final RegistryObject<Item> RBMK_KEY_PAD = register(MACHINE_TAB, "rbmk/rbmk_key_pad",
            () -> new BlockItem(ModBlocks.RBMK_KEY_PAD.get(), new Item.Properties()));
    public static final RegistryObject<Item> RBMK_LEVER = register(MACHINE_TAB, "rbmk/rbmk_lever",
            () -> new BlockItem(ModBlocks.RBMK_LEVER.get(), new Item.Properties()));
    public static final RegistryObject<Item> RBMK_INDICATOR = register(MACHINE_TAB, "rbmk/rbmk_indicator",
            () -> new BlockItem(ModBlocks.RBMK_INDICATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> RBMK_GAUGE = register(MACHINE_TAB, "rbmk/rbmk_gauge",
            () -> new BlockItem(ModBlocks.RBMK_GAUGE.get(), new Item.Properties()));
    public static final RegistryObject<Item> RBMK_NUMITRON = register(MACHINE_TAB, "rbmk/rbmk_numitron",
            () -> new BlockItem(ModBlocks.RBMK_NUMITRON.get(), new Item.Properties()));
    public static final RegistryObject<Item> RBMK_GRAPH = register(MACHINE_TAB, "rbmk/rbmk_graph",
            () -> new BlockItem(ModBlocks.RBMK_GRAPH.get(), new Item.Properties()));
    public static final RegistryObject<Item> RBMK_TERMINAL = register(MACHINE_TAB, "rbmk/rbmk_terminal",
            () -> new BlockItem(ModBlocks.RBMK_TERMINAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> RBMK_CRANE = register(MACHINE_TAB, "rbmk/rbmk_crane_console",
            () -> new BlockItem(ModBlocks.RBMK_CRANE.get(), new Item.Properties()));
    public static final RegistryObject<Item> RBMK_CONSOLE = register(MACHINE_TAB, "rbmk/rbmk_console",
            () -> new BlockItem(ModBlocks.RBMK_CONSOLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_HEATER = register(MACHINE_TAB, "rbmk/rbmk_heater",
            () -> new BlockItem(ModBlocks.RBMK_HEATER.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_OUTGASSER = register(MACHINE_TAB, "rbmk/rbmk_outgasser",
            () -> new BlockItem(ModBlocks.RBMK_OUTGASSER.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_ROD_REASIM = register(MACHINE_TAB, "rbmk/rbmk_rod_reasim",
            () -> new BlockItem(ModBlocks.RBMK_ROD_REASIM.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_ROD_REASIM_MOD = register(MACHINE_TAB, "rbmk/rbmk_rod_reasim_mod",
            () -> new BlockItem(ModBlocks.RBMK_ROD_REASIM_MOD.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_CONTROL_REASIM = register(MACHINE_TAB, "rbmk/rbmk_control_reasim",
            () -> new BlockItem(ModBlocks.RBMK_CONTROL_REASIM.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_CONTROL_REASIM_AUTO = register(MACHINE_TAB, "rbmk/rbmk_control_reasim_auto",
            () -> new BlockItem(ModBlocks.RBMK_CONTROL_REASIM_AUTO.get(), new Item.Properties()));

    public static final RegistryObject<Item> RBMK_LID = register(PARTS_TAB, "rbmk_lid",
            () -> new com.hbm.items.machine.ItemRBMKLid(new Item.Properties(), com.hbm.blocks.machine.rbmk.RBMKColumn.Lid.OPAQUE),
            ItemModelType.GENERATED);
    public static final RegistryObject<Item> RBMK_LID_GLASS = register(PARTS_TAB, "rbmk_lid_glass",
            () -> new com.hbm.items.machine.ItemRBMKLid(new Item.Properties(), com.hbm.blocks.machine.rbmk.RBMKColumn.Lid.GLASS),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> RBMK_TOOL = register(CONSUMABLE_TAB, "rbmk_tool",
            () -> new com.hbm.items.tool.ItemRBMKTool(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "rbmk_tool");

    public static final RegistryObject<Item> POWER_NET_TOOL = register(CONSUMABLE_TAB, "power_net_tool",
            () -> new ItemPowerNetTool(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "power_net_tool");

    public static final RegistryObject<Item> ANALYSIS_TOOL = register(CONSUMABLE_TAB, "analysis_tool",
            () -> new ItemAnalysisTool(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "analysis_tool");

    public static final RegistryObject<Item> TOOLBOX = register(CONSUMABLE_TAB, "toolbox",
            () -> new ItemToolBox(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "toolbox");

    public static final RegistryObject<Item> BOLT_SPIKE = register(PARTS_TAB, "bolt_spike",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED,
            "bolt_spike");

    public static final RegistryObject<Item> REBAR_ITEM = register(BLOCK_TAB, "rebar",
            () -> new BlockItem(ModBlocks.REBAR.get(), new Item.Properties()));

    public static final RegistryObject<Item> BOBMAZON = register(CONSUMABLE_TAB, "bobmazon",
            () -> new ItemCatalog(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "bobmazon");

    public static final RegistryObject<Item> BOBMAZON_HIDDEN = register(CONSUMABLE_TAB,"bobmazon_hidden",
            () -> new ItemCatalog(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "bobmazon_hidden");

    public static final RegistryObject<Item> KIT_CUSTOM = register(CONSUMABLE_TAB, "kit_custom",
            () -> new ItemKitCustom(new Item.Properties()),
            ItemModelType.GENERATED,
            "kit_custom");

    public static final RegistryObject<Item> LEGACY_TOOLBOX = register(CONSUMABLE_TAB, "toolbox_legacy",
            () -> new ItemKitNBT(new Item.Properties().stacksTo(1).craftRemainder(ModItems.TOOLBOX.get())),
            ItemModelType.GENERATED,
            "toolbox_legacy");

    public static final RegistryObject<Item> BOAT_RUBBER = register(CONSUMABLE_TAB, "boat_rubber",
            () -> new ItemBoatRubber(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "boat_rubber");

    public static final RegistryObject<Item> PLANT_DEAD_GENERIC = register(BLOCK_TAB, "plant_dead_generic",
            () -> new BlockItem(ModBlocks.PLANT_DEAD_GENERIC.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_DEAD_GRASS = register(BLOCK_TAB, "plant_dead_grass",
            () -> new BlockItem(ModBlocks.PLANT_DEAD_GRASS.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_DEAD_FLOWER = register(BLOCK_TAB, "plant_dead_flower",
            () -> new BlockItem(ModBlocks.PLANT_DEAD_FLOWER.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_DEAD_BIGFLOWER = register(BLOCK_TAB, "plant_dead_bigflower",
            () -> new BlockItem(ModBlocks.PLANT_DEAD_BIGFLOWER.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_DEAD_FERN = register(BLOCK_TAB, "plant_dead_fern",
            () -> new BlockItem(ModBlocks.PLANT_DEAD_FERN.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_FLOWER_FOXGLOVE = register(BLOCK_TAB, "plant_flower_foxglove",
            () -> new BlockItem(ModBlocks.PLANT_FLOWER_FOXGLOVE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_FLOWER_TOBACCO = register(BLOCK_TAB, "plant_flower_tobacco",
            () -> new BlockItem(ModBlocks.PLANT_FLOWER_TOBACCO.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_FLOWER_NIGHTSHADE = register(BLOCK_TAB, "plant_flower_nightshade",
            () -> new BlockItem(ModBlocks.PLANT_FLOWER_NIGHTSHADE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_FLOWER_WEED = register(BLOCK_TAB, "plant_flower_weed",
            () -> new BlockItem(ModBlocks.PLANT_FLOWER_WEED.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_FLOWER_CD0 = register(BLOCK_TAB, "plant_flower_cd0",
            () -> new BlockItem(ModBlocks.PLANT_FLOWER_CD0.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_FLOWER_CD1 = register(BLOCK_TAB, "plant_flower_cd1",
            () -> new BlockItem(ModBlocks.PLANT_FLOWER_CD1.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_TALL_WEED = register(BLOCK_TAB, "plant_tall_weed",
            () -> new BlockItem(ModBlocks.PLANT_TALL_WEED.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_TALL_CD2 = register(BLOCK_TAB, "plant_tall_cd2",
            () -> new BlockItem(ModBlocks.PLANT_TALL_CD2.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_TALL_CD3 = register(BLOCK_TAB, "plant_tall_cd3",
            () -> new BlockItem(ModBlocks.PLANT_TALL_CD3.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLANT_TALL_CD4 = register(BLOCK_TAB, "plant_tall_cd4",
            () -> new BlockItem(ModBlocks.PLANT_TALL_CD4.get(), new Item.Properties()));

    public static final RegistryObject<Item> REEDS_BOTTOM = register(BLOCK_TAB, "reeds_bottom",
            () -> new BlockItem(ModBlocks.REEDS_BOTTOM.get(), new Item.Properties()));

    public static final RegistryObject<Item> REEDS_MID = register(BLOCK_TAB, "reeds_mid",
            () -> new BlockItem(ModBlocks.REEDS_MID.get(), new Item.Properties()));

    public static final RegistryObject<Item> REEDS_TOP = register(BLOCK_TAB, "reeds_top",
            () -> new BlockItem(ModBlocks.REEDS_TOP.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLUSHIE = register("plushie",
            () -> new ItemPlushie(ModBlocks.PLUSHIE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SNOWGLOBE = register("snowglobe",
            () -> new ItemSnowglobe(ModBlocks.SNOWGLOBE.get(), new Item.Properties()));

    public static final RegistryObject<Item> AMMO_CONTAINER = register(WEAPON_TAB, "ammo_container",
            () -> new ItemAmmoContainer(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "ammo_container");

    public static final RegistryObject<Item> NUKE_STARTER_KIT = register(CONSUMABLE_TAB, "nuke_starter_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "nuke_starter_kit");

    public static final RegistryObject<Item> NUKE_ADVANCED_KIT = register(CONSUMABLE_TAB, "nuke_advanced_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "nuke_advanced_kit");

    public static final RegistryObject<Item> NUKE_COMMERCIALLY_KIT = register(CONSUMABLE_TAB, "nuke_commercially_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "nuke_commercially_kit");

    public static final RegistryObject<Item> NUKE_ELECTRIC_KIT = register(CONSUMABLE_TAB, "nuke_electric_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "nuke_electric_kit");

    public static final RegistryObject<Item> GADGET_KIT = register(CONSUMABLE_TAB, "gadget_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "gadget_kit");

    public static final RegistryObject<Item> BOY_KIT = register(CONSUMABLE_TAB, "boy_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "boy_kit");

    public static final RegistryObject<Item> MAN_KIT = register(CONSUMABLE_TAB, "man_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "man_kit");

    public static final RegistryObject<Item> MIKE_KIT = register(CONSUMABLE_TAB, "mike_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "mike_kit");

    public static final RegistryObject<Item> TSAR_KIT = register(CONSUMABLE_TAB, "tsar_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "tsar_kit");

    public static final RegistryObject<Item> MULTI_KIT = register(CONSUMABLE_TAB, "multi_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "multi_kit");

    public static final RegistryObject<Item> CUSTOM_KIT = register(CONSUMABLE_TAB, "custom_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "custom_kit");

    public static final RegistryObject<Item> GRENADE_KIT = register(CONSUMABLE_TAB, "grenade_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "grenade_kit");

    public static final RegistryObject<Item> FLEIJA_KIT = register(CONSUMABLE_TAB, "fleija_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "fleija_kit");

    public static final RegistryObject<Item> SOLINIUM_KIT = register(CONSUMABLE_TAB, "solinium_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "solinium_kit");

    public static final RegistryObject<Item> PROTOTYPE_KIT = register(CONSUMABLE_TAB, "prototype_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "prototype_kit");

    public static final RegistryObject<Item> MISSILE_KIT = register(CONSUMABLE_TAB, "missile_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "missile_kit");

    public static final RegistryObject<Item> EUPHEMIUM_KIT = register(CONSUMABLE_TAB, "euphemium_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "euphemium_kit");

    public static final RegistryObject<Item> HAZMAT_KIT = register(CONSUMABLE_TAB, "hazmat_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "hazmat_kit");

    public static final RegistryObject<Item> HAZMAT_RED_KIT = register(CONSUMABLE_TAB, "hazmat_red_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "hazmat_red_kit");

    public static final RegistryObject<Item> HAZMAT_GREY_KIT = register(CONSUMABLE_TAB, "hazmat_grey_kit",
            () -> new ItemStarterKit(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "hazmat_grey_kit");

    public static final RegistryObject<Item> STRUCT_LAUNCHER = register(MISSILE_TAB, "struct_launcher",
            () -> new BlockItem(ModBlocks.STRUCT_LAUNCHER.get(), new Item.Properties()));

    public static final RegistryObject<Item> STRUCT_SCAFFOLD = register(MISSILE_TAB, "struct_scaffold",
            () -> new BlockItem(ModBlocks.STRUCT_SCAFFOLD.get(), new Item.Properties()));

    public static final RegistryObject<Item> STRUCT_LAUNCHER_CORE = register(MISSILE_TAB, "struct_launcher_core",
            () -> new BlockItem(ModBlocks.STRUCT_LAUNCHER_CORE.get(), new Item.Properties()));

    public static final RegistryObject<Item> STRUCT_LAUNCHER_CORE_LARGE = register(MISSILE_TAB, "struct_launcher_core_large",
            () -> new BlockItem(ModBlocks.STRUCT_LAUNCHER_CORE_LARGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> LOOT_10 = register(MISSILE_TAB, "loot_10",
            () -> new ItemLootCrate(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LOOT_15 = register(MISSILE_TAB, "loot_15",
            () -> new ItemLootCrate(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> LOOT_MISC = register(MISSILE_TAB, "loot_misc",
            () -> new ItemLootCrate(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SPAWN_CHOPPER = register(CONSUMABLE_TAB, "spawn_chopper",
            () -> new ItemChopper(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SPAWN_WORM = register(CONSUMABLE_TAB, "spawn_worm",
            () -> new ItemChopper(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SPAWN_UFO = register(CONSUMABLE_TAB, "spawn_ufo",
            () -> new ItemChopper(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SPAWN_DUCK = register(CONSUMABLE_TAB, "spawn_duck",
            () -> new ItemChopper(new Item.Properties().stacksTo(16)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> COMBINE_SCRAP = register(PARTS_TAB, "combine_scrap",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> BALEFIRE_AND_STEEL = register(CONSUMABLE_TAB, "balefire_and_steel",
            () -> new ItemBalefireMatch(new Item.Properties().stacksTo(1).durability(256)),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> MAGNETRON = register(PARTS_TAB, "magnetron",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> DETONATOR = register(MISSILE_TAB, "detonator",
            () -> new ItemDetonator(new Item.Properties()),
            ItemModelType.GENERATED);



    public static final RegistryObject<Item> GEYSIR_WATER = register(BLOCK_TAB, "geysir_water",
            () -> new BlockItem(ModBlocks.GEYSIR_WATER.get(), new Item.Properties()));
    public static final RegistryObject<Item> GEYSIR_CHLORINE = register(BLOCK_TAB, "geysir_chlorine",
            () -> new BlockItem(ModBlocks.GEYSIR_CHLORINE.get(), new Item.Properties()));
    public static final RegistryObject<Item> GEYSIR_VAPOR = register(BLOCK_TAB, "geysir_vapor",
            () -> new BlockItem(ModBlocks.GEYSIR_VAPOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> GEYSIR_NETHER = register(BLOCK_TAB, "geysir_nether",
            () -> new BlockItem(ModBlocks.GEYSIR_NETHER.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_NIOBIUM = register(BLOCK_TAB, "block_niobium",
            () -> new BlockItem(ModBlocks.BLOCK_NIOBIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_BISMUTH = register(BLOCK_TAB, "block_bismuth",
            () -> new BlockItem(ModBlocks.BLOCK_BISMUTH.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_TANTALIUM = register(BLOCK_TAB, "block_tantalium",
            () -> new BlockItem(ModBlocks.BLOCK_TANTALIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_ZIRCONIUM = register(BLOCK_TAB, "block_zirconium",
            () -> new BlockItem(ModBlocks.BLOCK_ZIRCONIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_DINEUTRONIUM = register(BLOCK_TAB, "block_dineutronium",
            () -> new BlockItem(ModBlocks.BLOCK_DINEUTRONIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> NUCLEAR_WASTE_VITRIFIED_TINY = register(PARTS_TAB, "nuclear_waste_vitrified_tiny",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> NUCLEAR_WASTE_VITRIFIED = register(PARTS_TAB, "nuclear_waste_vitrified",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_TECHNETIUM = register(PARTS_TAB, "ingot_technetium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_CO60 = register(PARTS_TAB, "ingot_co60",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_SR90 = register(PARTS_TAB, "ingot_sr90",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_AU198 = register(PARTS_TAB, "ingot_au198",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PB209 = register(PARTS_TAB, "ingot_pb209",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_ARSENIC = register(PARTS_TAB, "ingot_arsenic",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PU241 = register(PARTS_TAB, "ingot_pu241",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_AM241 = register(PARTS_TAB, "ingot_am241",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_AM242 = register(PARTS_TAB, "ingot_am242",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_AM_MIX = register(PARTS_TAB, "ingot_am_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_AMERICIUM_FUEL = register(PARTS_TAB, "ingot_americium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_PU_MIX = register(PARTS_TAB, "ingot_pu_mix",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_NEPTUNIUM_FUEL = register(PARTS_TAB, "ingot_neptunium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_TH232 = register(PARTS_TAB, "ingot_th232",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_POLONIUM = register(PARTS_TAB, "ingot_polonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_SOLINIUM = register(PARTS_TAB, "ingot_solinium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_LES = register(PARTS_TAB, "ingot_les",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_HES = register(PARTS_TAB, "ingot_hes",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> INGOT_SCHRABIDIUM_FUEL = register(PARTS_TAB, "ingot_schrabidium_fuel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);


    public static final RegistryObject<Item> PELLET_RTG_RADIUM = register(CONTROL_TAB, "pellet_rtg_radium",
            () -> new ItemRTGPellet(3, new Item.Properties())
                    .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.LEAD, (long) (RTGUtil.getLifespan(16.0F, ICustomWarhead.SaltedFuel.HalfLifeType.LONG, false) * 1.5)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_RTG_WEAK = register(CONTROL_TAB, "pellet_rtg_weak",
            () -> new ItemRTGPellet(5, new Item.Properties())
                    .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.LEAD, (long) (RTGUtil.getLifespan(1.0F, ICustomWarhead.SaltedFuel.HalfLifeType.LONG, false) * 1.5)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_RTG = register(CONTROL_TAB, "pellet_rtg",
            () -> new ItemRTGPellet(10, new Item.Properties())
                    .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.LEAD, (long) (RTGUtil.getLifespan(87.7F, ICustomWarhead.SaltedFuel.HalfLifeType.MEDIUM, false) * 1.5)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_RTG_STRONTIUM = register(CONTROL_TAB, "pellet_rtg_strontium",
            () -> new ItemRTGPellet(15, new Item.Properties())
                    .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.ZIRCONIUM, (long) (RTGUtil.getLifespan(29.0F, ICustomWarhead.SaltedFuel.HalfLifeType.MEDIUM, false) * 1.5)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_RTG_COBALT = register(CONTROL_TAB, "pellet_rtg_cobalt",
            () -> new ItemRTGPellet(15, new Item.Properties())
                    .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.NICKEL, (long) (RTGUtil.getLifespan(5.3F, ICustomWarhead.SaltedFuel.HalfLifeType.MEDIUM, false) * 1.5)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_RTG_ACTINIUM = register(CONTROL_TAB, "pellet_rtg_actinium",
            () -> new ItemRTGPellet(20, new Item.Properties())
                    .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.LEAD, (long) (RTGUtil.getLifespan(21.8F, ICustomWarhead.SaltedFuel.HalfLifeType.MEDIUM, false) * 1.5)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_RTG_AMERICIUM = register(CONTROL_TAB, "pellet_rtg_americium",
            () -> new ItemRTGPellet(20, new Item.Properties())
                    .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.NEPTUNIUM, (long) (RTGUtil.getLifespan(4.7F, ICustomWarhead.SaltedFuel.HalfLifeType.LONG, false) * 1.5)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_RTG_POLONIUM = register(CONTROL_TAB, "pellet_rtg_polonium",
            () -> new ItemRTGPellet(50, new Item.Properties())
                    .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.LEAD, (long) (RTGUtil.getLifespan(138.0F, ICustomWarhead.SaltedFuel.HalfLifeType.SHORT, false) * 1.5)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_RTG_GOLD = register(CONTROL_TAB, "pellet_rtg_gold",
            () -> new ItemRTGPellet(VersatileConfig.rtgDecay() ? 200 : 100, new Item.Properties())
                    .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.MERCURY, (long) (RTGUtil.getLifespan(2.7F, ICustomWarhead.SaltedFuel.HalfLifeType.SHORT, false) * 1.5)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PELLET_RTG_LEAD = register(CONTROL_TAB, "pellet_rtg_lead",
            () -> new ItemRTGPellet(VersatileConfig.rtgDecay() ? 600 : 200, new Item.Properties())
                    .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.BISMUTH, (long) (RTGUtil.getLifespan(0.3F, ICustomWarhead.SaltedFuel.HalfLifeType.SHORT, false) * 1.5)), ItemModelType.GENERATED);


    public static final RegistryObject<Item> PELLET_RTG_DEPLETED = register("pellet_rtg_depleted",
            () -> new ItemRTGPelletDepleted(new Item.Properties()),
            ItemModelType.ENUM_ITEM,
            ItemRTGPelletDepleted.DepletedRTGMaterial.class);
    public static final RegistryObject<Item> PELLET_RTG_AMERICIUM_TIER2 = register(PARTS_TAB, "pellet_rtg_americium_tier2",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PELLET_RTG_BERKELIUM = register(PARTS_TAB, "pellet_rtg_berkelium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PELLET_RTG_DEPLETED_BISMUTH = register(PARTS_TAB, "pellet_rtg_depleted.bismuth",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PELLET_RTG_DEPLETED_LEAD = register(PARTS_TAB, "pellet_rtg_depleted.lead",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PELLET_RTG_DEPLETED_MERCURY = register(PARTS_TAB, "pellet_rtg_depleted.mercury",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PELLET_RTG_DEPLETED_NEPTUNIUM = register(PARTS_TAB, "pellet_rtg_depleted.neptunium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PELLET_RTG_DEPLETED_NICKEL = register(PARTS_TAB, "pellet_rtg_depleted.nickel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PELLET_RTG_DEPLETED_ZIRCONIUM = register(PARTS_TAB, "pellet_rtg_depleted.zirconium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> BLOCK_FLUORITE = register(BLOCK_TAB, "block_fluorite",
            () -> new BlockItem(ModBlocks.BLOCK_FLUORITE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_NITER = register(BLOCK_TAB, "block_niter",
            () -> new BlockItem(ModBlocks.BLOCK_NITER.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_RED_COPPER = register(BLOCK_TAB, "block_red_copper",
            () -> new BlockItem(ModBlocks.BLOCK_RED_COPPER.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_SULFUR = register(BLOCK_TAB, "block_sulfur",
            () -> new BlockItem(ModBlocks.BLOCK_SULFUR.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_EUPHEMIUM = register(BLOCK_TAB, "block_euphemium",
            () -> new BlockItem(ModBlocks.BLOCK_EUPHEMIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_ADVANCED_ALLOY = register(BLOCK_TAB, "block_advanced_alloy",
            () -> new BlockItem(ModBlocks.BLOCK_ADVANCED_ALLOY.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_COMBINE_STEEL = register(BLOCK_TAB, "block_combine_steel",
            () -> new BlockItem(ModBlocks.BLOCK_COMBINE_STEEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_AUSTRALIUM = register(BLOCK_TAB, "block_australium",
            () -> new BlockItem(ModBlocks.BLOCK_AUSTRALIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_DURA_STEEL = register(BLOCK_TAB, "block_dura_steel",
            () -> new BlockItem(ModBlocks.BLOCK_DURA_STEEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_YELLOWCAKE = register(BLOCK_TAB, "block_yellowcake",
            () -> new BlockItem(ModBlocks.BLOCK_YELLOWCAKE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_URANIUM_FUEL = register(BLOCK_TAB, "block_uranium_fuel",
            () -> new BlockItem(ModBlocks.BLOCK_URANIUM_FUEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_NEPTUNIUM = register(BLOCK_TAB, "block_neptunium",
            () -> new BlockItem(ModBlocks.BLOCK_NEPTUNIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_PU238 = register(BLOCK_TAB, "block_pu238",
            () -> new BlockItem(ModBlocks.BLOCK_PU238.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_PU_MIX = register(BLOCK_TAB, "block_pu_mix",
            () -> new BlockItem(ModBlocks.BLOCK_PU_MIX.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_PU239 = register(BLOCK_TAB, "block_pu239",
            () -> new BlockItem(ModBlocks.BLOCK_PU239.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_PU240 = register(BLOCK_TAB, "block_pu240",
            () -> new BlockItem(ModBlocks.BLOCK_PU240.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_MOX_FUEL = register(BLOCK_TAB, "block_mox_fuel",
            () -> new BlockItem(ModBlocks.BLOCK_MOX_FUEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_PLUTONIUM_FUEL = register(BLOCK_TAB, "block_plutonium_fuel",
            () -> new BlockItem(ModBlocks.BLOCK_PLUTONIUM_FUEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_THORIUM_FUEL = register(BLOCK_TAB, "block_thorium_fuel",
            () -> new BlockItem(ModBlocks.BLOCK_THORIUM_FUEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_WHITE_PHOSPHORUS = register(BLOCK_TAB, "block_white_phosphorus",
            () -> new BlockItem(ModBlocks.BLOCK_WHITE_PHOSPHORUS.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_RED_PHOSPHORUS = register(BLOCK_TAB, "block_red_phosphorus",
            () -> new BlockItem(ModBlocks.BLOCK_RED_PHOSPHORUS.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_INSULATOR = register(BLOCK_TAB, "block_insulator",
            () -> new BlockItem(ModBlocks.BLOCK_INSULATOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_FIBERGLASS = register(BLOCK_TAB, "block_fiberglass",
            () -> new BlockItem(ModBlocks.BLOCK_FIBERGLASS.get(), new Item.Properties()));

    public static final RegistryObject<Item> POWDER_ACTINIUM = register(PARTS_TAB, "powder_actinium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_PALEOGENITE = register(PARTS_TAB, "powder_paleogenite",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GENERIC_PISTON_PNEUMATIC = register(PARTS_TAB, "part_generic_piston_pneumatic",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GENERIC_PISTON_HYDRAULIC = register(PARTS_TAB, "part_generic_piston_hydraulic",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GENERIC_PISTON_ELECTRIC = register(PARTS_TAB, "part_generic_piston_electric",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GENERIC_LDE = register(PARTS_TAB, "part_generic_lde",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GENERIC_HDE = register(PARTS_TAB, "part_generic_hde",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GENERIC_GLASS_POLARIZED = register(PARTS_TAB, "part_generic_glass_polarized",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PART_GENERIC_ALCLAD = register(PARTS_TAB, "part_generic_alclad",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> POWDER_BALEFIRE = register(PARTS_TAB, "powder_balefire",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CELL_BALEFIRE = register(PARTS_TAB, "cell_balefire",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ITEM_SECRET_ABERRATOR = register(PARTS_TAB, "item_secret_aberrator",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ITEM_SECRET_CANISTER = register(PARTS_TAB, "item_secret_canister",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ITEM_SECRET_CONTROLLER = register(PARTS_TAB, "item_secret_controller",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ITEM_SECRET_FOLLY = register(PARTS_TAB, "item_secret_folly",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> ITEM_SECRET_SELENIUM_STEEL = register(PARTS_TAB, "item_secret_selenium_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MACHINE_AMMO_PRESS = register(MACHINE_TAB, "machines/machine_ammo_press",
            () -> new ItemAmmoPress(ModBlocks.MACHINE_AMMO_PRESS.get(), new Item.Properties()));

    /** Пластиковый пакет — дроп мусорного пакета (EntityPlasticBag). */
    public static final RegistryObject<Item> PLASTIC_BAG = register(CONSUMABLE_TAB, "plastic_bag",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> SCRAP_PLASTIC = register("scrap_plastic",
            () -> new ItemPlasticScrap(new Item.Properties()),
            ItemModelType.GENERATED);

    public static final RegistryObject<Item> CLAY_TABLET = register(BLOCK_TAB, "clay_tablet",
            () -> new ItemClayTablet(new Item.Properties().stacksTo(1)),
            ItemModelType.GENERATED,
            "clay_tablet");

    public static final RegistryObject<Item> SKELETON_HOLDER = register(BLOCK_TAB, "skeleton_holder",
            () -> new ItemSkeletonHolder(ModBlocks.SKELETON_HOLDER.get(), new Item.Properties()));

    public static final RegistryObject<Item> DUNGEON_SPAWNER = register(BLOCK_TAB, "dungeon_spawner",
            () -> new BlockItem(ModBlocks.DUNGEON_SPAWNER.get(), new Item.Properties()));

    public static final RegistryObject<Item> LIGHTSTONE_UNREFINED = register(BLOCK_TAB, "lightstone_unrefined",
            () -> new BlockItem(ModBlocks.LIGHTSTONE_UNREFINED.get(), new Item.Properties()));

    public static final RegistryObject<Item> LIGHTSTONE_TILE = register(BLOCK_TAB, "lightstone_tile",
            () -> new BlockItem(ModBlocks.LIGHTSTONE_TILE.get(), new Item.Properties()));

    public static final RegistryObject<Item> LIGHTSTONE_BRICKS = register(BLOCK_TAB, "lightstone_bricks",
            () -> new BlockItem(ModBlocks.LIGHTSTONE_BRICKS.get(), new Item.Properties()));

    public static final RegistryObject<Item> LIGHTSTONE_BRICKS_CHISELED = register(BLOCK_TAB, "lightstone_bricks_chiseled",
            () -> new BlockItem(ModBlocks.LIGHTSTONE_BRICKS_CHISELED.get(), new Item.Properties()));

    public static final RegistryObject<Item> LIGHTSTONE_CHISELED = register(BLOCK_TAB, "lightstone_chiseled",
            () -> new BlockItem(ModBlocks.LIGHTSTONE_CHISELED.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_SMOOTH_STAIRS = register(BLOCK_TAB, "concrete_smooth_stairs",
            () -> new BlockItem(ModBlocks.CONCRETE_SMOOTH_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_STAIRS = register(BLOCK_TAB, "concrete_stairs",
            () -> new BlockItem(ModBlocks.CONCRETE_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_ASBESTOS_STAIRS = register(BLOCK_TAB, "concrete_asbestos_stairs",
            () -> new BlockItem(ModBlocks.CONCRETE_ASBESTOS_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> DUCRETE_SMOOTH_STAIRS = register(BLOCK_TAB, "ducrete_smooth_stairs",
            () -> new BlockItem(ModBlocks.DUCRETE_SMOOTH_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> DUCRETE_STAIRS = register(BLOCK_TAB, "ducrete_stairs",
            () -> new BlockItem(ModBlocks.DUCRETE_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BRICK_CONCRETE_STAIRS = register(BLOCK_TAB, "brick_concrete_stairs",
            () -> new BlockItem(ModBlocks.BRICK_CONCRETE_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BRICK_CONCRETE_MOSSY_STAIRS = register(BLOCK_TAB, "brick_concrete_mossy_stairs",
            () -> new BlockItem(ModBlocks.BRICK_CONCRETE_MOSSY_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BRICK_CONCRETE_CRACKED_STAIRS = register(BLOCK_TAB, "brick_concrete_cracked_stairs",
            () -> new BlockItem(ModBlocks.BRICK_CONCRETE_CRACKED_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BRICK_CONCRETE_BROKEN_STAIRS = register(BLOCK_TAB, "brick_concrete_broken_stairs",
            () -> new BlockItem(ModBlocks.BRICK_CONCRETE_BROKEN_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BRICK_DUCRETE_STAIRS = register(BLOCK_TAB, "brick_ducrete_stairs",
            () -> new BlockItem(ModBlocks.BRICK_DUCRETE_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> REINFORCED_STONE_STAIRS = register(BLOCK_TAB, "reinforced_stone_stairs",
            () -> new BlockItem(ModBlocks.REINFORCED_STONE_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> REINFORCED_BRICK_STAIRS = register(BLOCK_TAB, "reinforced_brick_stairs",
            () -> new BlockItem(ModBlocks.REINFORCED_BRICK_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BRICK_OBSIDIAN_STAIRS = register(BLOCK_TAB, "brick_obsidian_stairs",
            () -> new BlockItem(ModBlocks.BRICK_OBSIDIAN_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BRICK_LIGHT_STAIRS = register(BLOCK_TAB, "brick_light_stairs",
            () -> new BlockItem(ModBlocks.BRICK_LIGHT_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BRICK_COMPOUND_STAIRS = register(BLOCK_TAB, "brick_compound_stairs",
            () -> new BlockItem(ModBlocks.BRICK_COMPOUND_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BRICK_ASBESTOS_STAIRS = register(BLOCK_TAB, "brick_asbestos_stairs",
            () -> new BlockItem(ModBlocks.BRICK_ASBESTOS_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> BRICK_FIRE_STAIRS = register(BLOCK_TAB, "brick_fire_stairs",
            () -> new BlockItem(ModBlocks.BRICK_FIRE_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> ASPHALT_STAIRS = register(BLOCK_TAB, "asphalt_stairs",
            () -> new BlockItem(ModBlocks.ASPHALT_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> LIGHTSTONE_TILE_STAIRS = register(BLOCK_TAB, "lightstone_tile_stairs",
            () -> new BlockItem(ModBlocks.LIGHTSTONE_TILE_STAIRS.get(), new Item.Properties()));

    public static final RegistryObject<Item> LIGHTSTONE_BRICKS_STAIRS = register(BLOCK_TAB, "lightstone_bricks_stairs",
            () -> new BlockItem(ModBlocks.LIGHTSTONE_BRICKS_STAIRS.get(), new Item.Properties()));

    public static final RegistryObject<Item> BARBED_WIRE = register(BLOCK_TAB, "barbed_wire",
            () -> new SimpleOBJItem(ModBlocks.BARBED_WIRE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BARBED_WIRE_FIRE = register(BLOCK_TAB, "barbed_wire_fire",
            () -> new SimpleOBJItem(ModBlocks.BARBED_WIRE_FIRE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BARBED_WIRE_POISON = register(BLOCK_TAB, "barbed_wire_poison",
            () -> new SimpleOBJItem(ModBlocks.BARBED_WIRE_POISON.get(), new Item.Properties()));

    public static final RegistryObject<Item> BARBED_WIRE_ACID = register(BLOCK_TAB, "barbed_wire_acid",
            () -> new SimpleOBJItem(ModBlocks.BARBED_WIRE_ACID.get(), new Item.Properties()));

    public static final RegistryObject<Item> BARBED_WIRE_WITHER = register(BLOCK_TAB, "barbed_wire_wither",
            () -> new SimpleOBJItem(ModBlocks.BARBED_WIRE_WITHER.get(), new Item.Properties()));

    public static final RegistryObject<Item> BARBED_WIRE_ULTRA_DEATH = register(BLOCK_TAB, "barbed_wire_ultradeath",
            () -> new SimpleOBJItem(ModBlocks.BARBED_WIRE_ULTRA_DEATH.get(), new Item.Properties()));

    public static final RegistryObject<Item> SCRAP_OIL = register(PARTS_TAB, "scrap_oil",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CHEMICAL_DYE = register("chemical_dye",
            () -> new ItemChemicalDye(new Item.Properties()), ItemModelType.ENUM_ITEM_TINTED,
            "chemical_dye", "chemical_dye_overlay");

    public static final RegistryObject<Item> SCRAP_NUCLEAR = register(PARTS_TAB, "scrap_nuclear",
            () -> new Item(new Item.Properties()),
            ItemModelType.GENERATED,
            "scrap_nuclear");

    public static final RegistryObject<Item> CONCRETE_BRICK_SLAB_BRICK_CONCRETE = register(BLOCK_TAB, "concrete_brick_slab_brick_concrete",
            () -> new BlockItem(ModBlocks.CONCRETE_BRICK_SLAB_BRICK_CONCRETE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_BRICK_SLAB_BRICK_CONCRETE_MOSSY = register(BLOCK_TAB, "concrete_brick_slab_brick_concrete_mossy",
            () -> new BlockItem(ModBlocks.CONCRETE_BRICK_SLAB_BRICK_CONCRETE_MOSSY.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_BRICK_SLAB_BRICK_CONCRETE_CRACKED = register(BLOCK_TAB, "concrete_brick_slab_brick_concrete_cracked",
            () -> new BlockItem(ModBlocks.CONCRETE_BRICK_SLAB_BRICK_CONCRETE_CRACKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_BRICK_SLAB_BRICK_CONCRETE_BROKEN = register(BLOCK_TAB, "concrete_brick_slab_brick_concrete_broken",
            () -> new BlockItem(ModBlocks.CONCRETE_BRICK_SLAB_BRICK_CONCRETE_BROKEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_BRICK_SLAB_BRICK_DUCRETE = register(BLOCK_TAB, "concrete_brick_slab_brick_ducrete",
            () -> new BlockItem(ModBlocks.CONCRETE_BRICK_SLAB_BRICK_DUCRETE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_SLAB_CONCRETE_SMOOTH = register(BLOCK_TAB, "concrete_slab_concrete_smooth",
            () -> new BlockItem(ModBlocks.CONCRETE_SLAB_CONCRETE_SMOOTH.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_SLAB_CONCRETE = register(BLOCK_TAB, "concrete_slab_concrete",
            () -> new BlockItem(ModBlocks.CONCRETE_SLAB_CONCRETE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_SLAB_CONCRETE_ASBESTOS = register(BLOCK_TAB, "concrete_slab_concrete_asbestos",
            () -> new BlockItem(ModBlocks.CONCRETE_SLAB_CONCRETE_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_SLAB_DUCRETE_SMOOTH = register(BLOCK_TAB, "concrete_slab_ducrete_smooth",
            () -> new BlockItem(ModBlocks.CONCRETE_SLAB_DUCRETE_SMOOTH.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_SLAB_DUCRETE = register(BLOCK_TAB, "concrete_slab_ducrete",
            () -> new BlockItem(ModBlocks.CONCRETE_SLAB_DUCRETE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_SLAB_ASPHALT = register(BLOCK_TAB, "concrete_slab_asphalt",
            () -> new BlockItem(ModBlocks.CONCRETE_SLAB_ASPHALT.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_DOUBLE_SLAB_CONCRETE_SMOOTH = register(BLOCK_TAB, "concrete_double_slab_concrete_smooth",
            () -> new BlockItem(ModBlocks.CONCRETE_DOUBLE_SLAB_CONCRETE_SMOOTH.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_DOUBLE_SLAB_CONCRETE = register(BLOCK_TAB, "concrete_double_slab_concrete",
            () -> new BlockItem(ModBlocks.CONCRETE_DOUBLE_SLAB_CONCRETE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_DOUBLE_SLAB_CONCRETE_ASBESTOS = register(BLOCK_TAB, "concrete_double_slab_concrete_asbestos",
            () -> new BlockItem(ModBlocks.CONCRETE_DOUBLE_SLAB_CONCRETE_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_DOUBLE_SLAB_DUCRETE_SMOOTH = register(BLOCK_TAB, "concrete_double_slab_ducrete_smooth",
            () -> new BlockItem(ModBlocks.CONCRETE_DOUBLE_SLAB_DUCRETE_SMOOTH.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_DOUBLE_SLAB_DUCRETE = register(BLOCK_TAB, "concrete_double_slab_ducrete",
            () -> new BlockItem(ModBlocks.CONCRETE_DOUBLE_SLAB_DUCRETE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_DOUBLE_SLAB_ASPHALT = register(BLOCK_TAB, "concrete_double_slab_asphalt",
            () -> new BlockItem(ModBlocks.CONCRETE_DOUBLE_SLAB_ASPHALT.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE = register(BLOCK_TAB, "concrete_brick_double_slab_brick_concrete",
            () -> new BlockItem(ModBlocks.CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE_MOSSY = register(BLOCK_TAB, "concrete_brick_double_slab_brick_concrete_mossy",
            () -> new BlockItem(ModBlocks.CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE_MOSSY.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE_CRACKED = register(BLOCK_TAB, "concrete_brick_double_slab_brick_concrete_cracked",
            () -> new BlockItem(ModBlocks.CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE_CRACKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE_BROKEN = register(BLOCK_TAB, "concrete_brick_double_slab_brick_concrete_broken",
            () -> new BlockItem(ModBlocks.CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE_BROKEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> CONCRETE_BRICK_DOUBLE_SLAB_BRICK_DUCRETE = register(BLOCK_TAB, "concrete_brick_double_slab_brick_ducrete",
            () -> new BlockItem(ModBlocks.CONCRETE_BRICK_DOUBLE_SLAB_BRICK_DUCRETE.get(), new Item.Properties()));

    // === DUCRETE ===
    public static final RegistryObject<Item> DUCRETE_SMOOTH = register(BLOCK_TAB, "ducrete_smooth",
            () -> new BlockItem(ModBlocks.DUCRETE_SMOOTH.get(), new Item.Properties()));
    public static final RegistryObject<Item> DUCRETE = register(BLOCK_TAB, "ducrete",
            () -> new BlockItem(ModBlocks.DUCRETE.get(), new Item.Properties()));

    // === BRICK CONCRETE MOSSY ===
    public static final RegistryObject<Item> BRICK_CONCRETE_MOSSY = register(BLOCK_TAB, "brick_concrete_mossy",
            () -> new BlockItem(ModBlocks.BRICK_CONCRETE_MOSSY.get(), new Item.Properties()));

    // === BRICK DUCRETE ===
    public static final RegistryObject<Item> BRICK_DUCRETE = register(BLOCK_TAB, "brick_ducrete",
            () -> new BlockItem(ModBlocks.BRICK_DUCRETE.get(), new Item.Properties()));

    // === REINFORCED BRICK ===
    public static final RegistryObject<Item> REINFORCED_BRICK = register(BLOCK_TAB, "reinforced_brick",
            () -> new BlockItem(ModBlocks.REINFORCED_BRICK.get(), new Item.Properties()));

    // === BRICK COMPOUND ===
    public static final RegistryObject<Item> BRICK_COMPOUND = register(BLOCK_TAB, "brick_compound",
            () -> new BlockItem(ModBlocks.BRICK_COMPOUND.get(), new Item.Properties()));

    // === BRICK FIRE ===
    public static final RegistryObject<Item> BRICK_FIRE = register(BLOCK_TAB, "brick_fire",
            () -> new BlockItem(ModBlocks.BRICK_FIRE.get(), new Item.Properties()));

    public static final RegistryObject<Item> ASPHALT = register(BLOCK_TAB, "asphalt",
            () -> new BlockItem(ModBlocks.ASPHALT.get(), new Item.Properties()));

    public static final RegistryObject<Item> ASPHALT_LIGHT = register(BLOCK_TAB, "asphalt_light",
            () -> new BlockItem(ModBlocks.ASPHALT_LIGHT.get(), new Item.Properties()));

    public static final RegistryObject<Item> WAND_LOOT = register("wand_loot",
            () -> new BlockItem(ModBlocks.WAND_LOOT.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE = register(BLOCK_TAB, "deco_pipe",
            () -> new PipeItem(ModBlocks.DECO_PIPE.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_RUSTED = register(BLOCK_TAB, "deco_pipe_rusted",
            () -> new PipeItem(ModBlocks.DECO_PIPE_RUSTED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_GREEN = register(BLOCK_TAB, "deco_pipe_green",
            () -> new PipeItem(ModBlocks.DECO_PIPE_GREEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_GREEN_RUSTED = register(BLOCK_TAB, "deco_pipe_green_rusted",
            () -> new PipeItem(ModBlocks.DECO_PIPE_GREEN_RUSTED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_RED = register(BLOCK_TAB, "deco_pipe_red",
            () -> new PipeItem(ModBlocks.DECO_PIPE_RED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_MARKED = register(BLOCK_TAB, "deco_pipe_marked",
            () -> new PipeItem(ModBlocks.DECO_PIPE_MARKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_RIM = register(BLOCK_TAB, "deco_pipe_rim",
            () -> new PipeItem(ModBlocks.DECO_PIPE_RIM.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_RIM_RUSTED = register(BLOCK_TAB, "deco_pipe_rim_rusted",
            () -> new PipeItem(ModBlocks.DECO_PIPE_RIM_RUSTED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_RIM_GREEN = register(BLOCK_TAB, "deco_pipe_rim_green",
            () -> new PipeItem(ModBlocks.DECO_PIPE_RIM_GREEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_RIM_GREEN_RUSTED = register(BLOCK_TAB, "deco_pipe_rim_green_rusted",
            () -> new PipeItem(ModBlocks.DECO_PIPE_RIM_GREEN_RUSTED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_RIM_RED = register(BLOCK_TAB, "deco_pipe_rim_red",
            () -> new PipeItem(ModBlocks.DECO_PIPE_RIM_RED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_RIM_MARKED = register(BLOCK_TAB, "deco_pipe_rim_marked",
            () -> new PipeItem(ModBlocks.DECO_PIPE_RIM_MARKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_QUAD = register(BLOCK_TAB, "deco_pipe_quad",
            () -> new PipeItem(ModBlocks.DECO_PIPE_QUAD.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_QUAD_RUSTED = register(BLOCK_TAB, "deco_pipe_quad_rusted",
            () -> new PipeItem(ModBlocks.DECO_PIPE_QUAD_RUSTED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_QUAD_GREEN = register(BLOCK_TAB, "deco_pipe_quad_green",
            () -> new PipeItem(ModBlocks.DECO_PIPE_QUAD_GREEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_QUAD_GREEN_RUSTED = register(BLOCK_TAB, "deco_pipe_quad_green_rusted",
            () -> new PipeItem(ModBlocks.DECO_PIPE_QUAD_GREEN_RUSTED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_QUAD_RED = register(BLOCK_TAB, "deco_pipe_quad_red",
            () -> new PipeItem(ModBlocks.DECO_PIPE_QUAD_RED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_QUAD_MARKED = register(BLOCK_TAB, "deco_pipe_quad_marked",
            () -> new PipeItem(ModBlocks.DECO_PIPE_QUAD_MARKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_FRAMED = register(BLOCK_TAB, "deco_pipe_framed",
            () -> new PipeItem(ModBlocks.DECO_PIPE_FRAMED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_FRAMED_RUSTED = register(BLOCK_TAB, "deco_pipe_framed_rusted",
            () -> new PipeItem(ModBlocks.DECO_PIPE_FRAMED_RUSTED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_FRAMED_GREEN = register(BLOCK_TAB, "deco_pipe_framed_green",
            () -> new PipeItem(ModBlocks.DECO_PIPE_FRAMED_GREEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_FRAMED_GREEN_RUSTED = register(BLOCK_TAB, "deco_pipe_framed_green_rusted",
            () -> new PipeItem(ModBlocks.DECO_PIPE_FRAMED_GREEN_RUSTED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_FRAMED_RED = register(BLOCK_TAB, "deco_pipe_framed_red",
            () -> new PipeItem(ModBlocks.DECO_PIPE_FRAMED_RED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_PIPE_FRAMED_MARKED = register(BLOCK_TAB, "deco_pipe_framed_marked",
            () -> new PipeItem(ModBlocks.DECO_PIPE_FRAMED_MARKED.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_SLAB_REINFORCED_STONE = register(BLOCK_TAB, "brick_slab_reinforced_stone",
            () -> new BlockItem(ModBlocks.BRICK_SLAB_REINFORCED_STONE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_SLAB_REINFORCED_BRICK = register(BLOCK_TAB, "brick_slab_reinforced_brick",
            () -> new BlockItem(ModBlocks.BRICK_SLAB_REINFORCED_BRICK.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_SLAB_BRICK_OBSIDIAN = register(BLOCK_TAB, "brick_slab_brick_obsidian",
            () -> new BlockItem(ModBlocks.BRICK_SLAB_BRICK_OBSIDIAN.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_SLAB_BRICK_LIGHT = register(BLOCK_TAB, "brick_slab_brick_light",
            () -> new BlockItem(ModBlocks.BRICK_SLAB_BRICK_LIGHT.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_SLAB_BRICK_COMPOUND = register(BLOCK_TAB, "brick_slab_brick_compound",
            () -> new BlockItem(ModBlocks.BRICK_SLAB_BRICK_COMPOUND.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_SLAB_BRICK_ASBESTOS = register(BLOCK_TAB, "brick_slab_brick_asbestos",
            () -> new BlockItem(ModBlocks.BRICK_SLAB_BRICK_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_SLAB_BRICK_FIRE = register(BLOCK_TAB, "brick_slab_brick_fire",
            () -> new BlockItem(ModBlocks.BRICK_SLAB_BRICK_FIRE.get(), new Item.Properties()));

    // === BRICK DOUBLE SLAB ===
    public static final RegistryObject<Item> BRICK_DOUBLE_SLAB_REINFORCED_STONE = register(BLOCK_TAB, "brick_double_slab_reinforced_stone",
            () -> new BlockItem(ModBlocks.BRICK_DOUBLE_SLAB_REINFORCED_STONE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_DOUBLE_SLAB_REINFORCED_BRICK = register(BLOCK_TAB, "brick_double_slab_reinforced_brick",
            () -> new BlockItem(ModBlocks.BRICK_DOUBLE_SLAB_REINFORCED_BRICK.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_DOUBLE_SLAB_BRICK_OBSIDIAN = register(BLOCK_TAB, "brick_double_slab_brick_obsidian",
            () -> new BlockItem(ModBlocks.BRICK_DOUBLE_SLAB_BRICK_OBSIDIAN.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_DOUBLE_SLAB_BRICK_LIGHT = register(BLOCK_TAB, "brick_double_slab_brick_light",
            () -> new BlockItem(ModBlocks.BRICK_DOUBLE_SLAB_BRICK_LIGHT.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_DOUBLE_SLAB_BRICK_COMPOUND = register(BLOCK_TAB, "brick_double_slab_brick_compound",
            () -> new BlockItem(ModBlocks.BRICK_DOUBLE_SLAB_BRICK_COMPOUND.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_DOUBLE_SLAB_BRICK_ASBESTOS = register(BLOCK_TAB, "brick_double_slab_brick_asbestos",
            () -> new BlockItem(ModBlocks.BRICK_DOUBLE_SLAB_BRICK_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_DOUBLE_SLAB_BRICK_FIRE = register(BLOCK_TAB, "brick_double_slab_brick_fire",
            () -> new BlockItem(ModBlocks.BRICK_DOUBLE_SLAB_BRICK_FIRE.get(), new Item.Properties()));

    public static final RegistryObject<Item> REINFORCED_GLASS = register(BLOCK_TAB, "reinforced_glass",
            () -> new BlockItem(ModBlocks.REINFORCED_GLASS.get(), new Item.Properties()));

    public static final RegistryObject<Item> RED_WIRE_COATED = register(BLOCK_TAB, "red_wire_coated",
            () -> new BlockItem(ModBlocks.RED_WIRE_COATED.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_COMPUTER = register(BLOCK_TAB, "deco/deco_computer",
            () -> new ItemDecoComputer(ModBlocks.DECO_COMPUTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> FENCE_METAL = register(BLOCK_TAB, "fence_metal",
            () -> new BlockItem(ModBlocks.FENCE_METAL.get(), new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FENCE_METAL_POST = register(BLOCK_TAB, "fence_metal_post",
            () -> new BlockItem(ModBlocks.FENCE_METAL_POST.get(), new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MACHINE_FUNNEL = register(MACHINE_TAB, "machines/machine_funnel",
            () -> new FunnelItem(ModBlocks.MACHINE_FUNNEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> SPIKES = register(BLOCK_TAB, "spikes",
            () -> new SpikeItem(ModBlocks.SPIKES.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_ELECTRIC_FURNACE = register(MACHINE_TAB, "machines/machine_electric_furnace",
            () -> new BlockItem(ModBlocks.MACHINE_ELECTRIC_FURNACE.get(), new Item.Properties()));

    public static final RegistryObject<Item> LADDER_STURDY = register(BLOCK_TAB, "ladder_sturdy",
            () -> new BlockItem(ModBlocks.LADDER_STURDY.get(), new Item.Properties()));

    public static final RegistryObject<Item> LADDER_IRON = register(BLOCK_TAB, "ladder_iron",
            () -> new BlockItem(ModBlocks.LADDER_IRON.get(), new Item.Properties()));

    public static final RegistryObject<Item> LADDER_GOLD = register(BLOCK_TAB, "ladder_gold",
            () -> new BlockItem(ModBlocks.LADDER_GOLD.get(), new Item.Properties()));

    public static final RegistryObject<Item> LADDER_ALUMINIUM = register(BLOCK_TAB, "ladder_aluminium",
            () -> new BlockItem(ModBlocks.LADDER_ALUMINIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> LADDER_COPPER = register(BLOCK_TAB, "ladder_copper",
            () -> new BlockItem(ModBlocks.LADDER_COPPER.get(), new Item.Properties()));

    public static final RegistryObject<Item> LADDER_TITANIUM = register(BLOCK_TAB, "ladder_titanium",
            () -> new BlockItem(ModBlocks.LADDER_TITANIUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> LADDER_LEAD = register(BLOCK_TAB, "ladder_lead",
            () -> new BlockItem(ModBlocks.LADDER_LEAD.get(), new Item.Properties()));

    public static final RegistryObject<Item> LADDER_COBALT = register(BLOCK_TAB, "ladder_cobalt",
            () -> new BlockItem(ModBlocks.LADDER_COBALT.get(), new Item.Properties()));

    public static final RegistryObject<Item> LADDER_STEEL = register(BLOCK_TAB, "ladder_steel",
            () -> new BlockItem(ModBlocks.LADDER_STEEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> LADDER_TUNGSTEN = register(BLOCK_TAB, "ladder_tungsten",
            () -> new BlockItem(ModBlocks.LADDER_TUNGSTEN.get(), new Item.Properties()));

    public static final RegistryObject<Item> REINFORCED_LAMP = register(MACHINE_TAB,"reinforced_lamp",
            () -> new BlockItem(ModBlocks.REINFORCED_LAMP.get(), new Item.Properties()));

    public static final RegistryObject<Item> REINFORCED_GLASS_PANE = register(BLOCK_TAB,"reinforced_glass_pane",
            () -> new BlockItem(ModBlocks.REINFORCED_GLASS_PANE.get(), new Item.Properties()));

    public static final RegistryObject<Item> REINFORCED_LAMINATE_PANE = register(BLOCK_TAB,"reinforced_laminate_pane",
            () -> new BlockItem(ModBlocks.REINFORCED_LAMINATE_PANE.get(), new Item.Properties()));

    public static final RegistryObject<Item> CHARGER = register(MACHINE_TAB, "machines/charger",
            () -> new ItemCharger(ModBlocks.CHARGER.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_MICROWAVE = register(MACHINE_TAB, "machines/machine_microwave",
            () -> new ItemMachineMicrowave(ModBlocks.MACHINE_MICROWAVE.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECO_TOASTER_IRON = register(BLOCK_TAB, "deco/deco_toaster_iron",
            () -> new ItemDecoToaster(ModBlocks.DECO_TOASTER_IRON.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_TOASTER_STEEL = register(BLOCK_TAB, "deco/deco_toaster_steel",
            () -> new ItemDecoToaster(ModBlocks.DECO_TOASTER_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_TOASTER_WOOD = register(BLOCK_TAB, "deco/deco_toaster_wood",
            () -> new ItemDecoToaster(ModBlocks.DECO_TOASTER_WOOD.get(), new Item.Properties()));

    public static final RegistryObject<Item> RAIL_WOOD = register(TRANSPORT_TAB, "rail_wood",
            () -> new BlockItem(ModBlocks.RAIL_WOOD.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAIL_NARROW = register(TRANSPORT_TAB, "rail_narrow",
            () -> new BlockItem(ModBlocks.RAIL_NARROW.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAIL_HIGHSPEED = register(TRANSPORT_TAB, "rail_highspeed",
            () -> new BlockItem(ModBlocks.RAIL_HIGHSPEED.get(), new Item.Properties()));

    // #248: блок уже существует и выдаётся спутниковым лутом, но его предмет не был зарегистрирован.
    public static final RegistryObject<Item> MOON_TURF = register(BLOCK_TAB, "moon_turf",
            () -> new BlockItem(ModBlocks.MOON_TURF.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORE_OIL_SAND = register(BLOCK_TAB, "ore_oil_sand",
            () -> new BlockItem(ModBlocks.ORE_OIL_SAND.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_RTG_GREY = register(MACHINE_TAB, "machines/machine_rtg_grey",
            () -> new ItemMachineRTG(ModBlocks.MACHINE_RTG_GREY.get(), new Item.Properties()));

    public static final RegistryObject<Item> STALACTITE_SULFUR = register("stalactite_sulfur",
            () -> new BlockItem(ModBlocks.STALACTITE_SULFUR.get(), new Item.Properties()));

    public static final RegistryObject<Item> STALACTITE_ASBESTOS = register("stalactite_asbestos",
            () -> new BlockItem(ModBlocks.STALACTITE_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> STALAGMITE_SULFUR = register("stalagmite_sulfur",
            () -> new BlockItem(ModBlocks.STALAGMITE_SULFUR.get(), new Item.Properties()));

    public static final RegistryObject<Item> STALAGMITE_ASBESTOS = register("stalagmite_asbestos",
            () -> new BlockItem(ModBlocks.STALAGMITE_ASBESTOS.get(), new Item.Properties()));

    public static final RegistryObject<Item> PLATEMETAL_BASE = register(BLOCK_TAB, "platemetal_base",
            () -> new BlockItem(ModBlocks.PLATEMETAL_BASE.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_BLACK = register(BLOCK_TAB, "platemetal_black",
            () -> new BlockItem(ModBlocks.PLATEMETAL_BLACK.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_WHITE = register(BLOCK_TAB, "platemetal_white",
            () -> new BlockItem(ModBlocks.PLATEMETAL_WHITE.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_RED = register(BLOCK_TAB, "platemetal_red",
            () -> new BlockItem(ModBlocks.PLATEMETAL_RED.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_GREEN = register(BLOCK_TAB, "platemetal_green",
            () -> new BlockItem(ModBlocks.PLATEMETAL_GREEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_LIGHT_GRAY = register(BLOCK_TAB, "platemetal_light_gray",
            () -> new BlockItem(ModBlocks.PLATEMETAL_LIGHT_GRAY.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_BLUE = register(BLOCK_TAB, "platemetal_blue",
            () -> new BlockItem(ModBlocks.PLATEMETAL_BLUE.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_PURPLE = register(BLOCK_TAB, "platemetal_purple",
            () -> new BlockItem(ModBlocks.PLATEMETAL_PURPLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_CYAN = register(BLOCK_TAB, "platemetal_cyan",
            () -> new BlockItem(ModBlocks.PLATEMETAL_CYAN.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_PINK = register(BLOCK_TAB, "platemetal_pink",
            () -> new BlockItem(ModBlocks.PLATEMETAL_PINK.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_LIME = register(BLOCK_TAB, "platemetal_lime",
            () -> new BlockItem(ModBlocks.PLATEMETAL_LIME.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_YELLOW = register(BLOCK_TAB, "platemetal_yellow",
            () -> new BlockItem(ModBlocks.PLATEMETAL_YELLOW.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_LIGHT_BLUE = register(BLOCK_TAB, "platemetal_light_blue",
            () -> new BlockItem(ModBlocks.PLATEMETAL_LIGHT_BLUE.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_MAGENTA = register(BLOCK_TAB, "platemetal_magenta",
            () -> new BlockItem(ModBlocks.PLATEMETAL_MAGENTA.get(), new Item.Properties()));
    public static final RegistryObject<Item> PLATEMETAL_ORANGE = register(BLOCK_TAB, "platemetal_orange",
            () -> new BlockItem(ModBlocks.PLATEMETAL_ORANGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> WOOD_BARRIER = register(BLOCK_TAB, "wood_barrier",
            () -> new ItemWoodBarrier(ModBlocks.WOOD_BARRIER.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY,
            "wood_barrier");

    public static final RegistryObject<Item> WOOD_STRUCTURE_ROOF = register(BLOCK_TAB, "wood_structure_roof",
            () -> new ItemWoodStructure(ModBlocks.WOOD_STRUCTURE_ROOF.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY, "wood_structure_roof");

    public static final RegistryObject<Item> WOOD_STRUCTURE_SCAFFOLD = register(BLOCK_TAB, "wood_structure_scaffold",
            () -> new ItemWoodStructure(ModBlocks.WOOD_STRUCTURE_SCAFFOLD.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY, "wood_structure_scaffold");

    public static final RegistryObject<Item> WOOD_STRUCTURE_CEILING = register(BLOCK_TAB, "wood_structure_ceiling",
            () -> new ItemWoodStructure(ModBlocks.WOOD_STRUCTURE_CEILING.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY, "wood_structure_ceiling");

    public static final RegistryObject<Item> VENDING_MACHINE_SODA = register(MACHINE_TAB, "vending_machine_soda",
            () -> new ItemVendingMachine(ModBlocks.VENDING_MACHINE_SODA.get(), new Item.Properties()));

    public static final RegistryObject<Item> VENDING_MACHINE_OBAMNA = register(MACHINE_TAB, "vending_machine_obamna",
            () -> new ItemVendingMachine(ModBlocks.VENDING_MACHINE_OBAMNA.get(), new Item.Properties()));

    public static final RegistryObject<Item> SANDBAGS = register(BLOCK_TAB, "sandbags",
            () -> new ItemSandbags(ModBlocks.SANDBAGS.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY, "sandbags");

    public static final RegistryObject<Item> RADIO_TELEX = register(MACHINE_TAB, "machines/radio_telex",
            () -> new ItemMachineRadioTelex(ModBlocks.RADIO_TELEX.get(), new Item.Properties()));

    public static final RegistryObject<Item> HEV_BATTERY_BLOCK = register(MACHINE_TAB, "hev_battery_block",
            () -> new ItemHEVBattery(ModBlocks.HEV_BATTERY.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY, "hev_battery");

    public static final RegistryObject<Item> WAND_LOGIC = register(MACHINE_TAB, "wand_logic",
            () -> new BlockItem(ModBlocks.WAND_LOGIC.get(), new Item.Properties()));

    public static final RegistryObject<Item> LOGIC_BLOCK = register(MACHINE_TAB, "logic_block",
            () -> new BlockItem(ModBlocks.LOGIC_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> LOGIC_BLOCK_INVIS = register(MACHINE_TAB, "logic_block_invis",
            () -> new BlockItem(ModBlocks.LOGIC_BLOCK_INVIS.get(), new Item.Properties()));

    public static final RegistryObject<Item> PEDESTAL = register(MACHINE_TAB, "pedestal",
            () -> new BlockItem(ModBlocks.PEDESTAL.get(), new Item.Properties()));

    public static final RegistryObject<Item> CHARGE_DYNAMITE = register(NUKE_TAB, "charge_dynamite",
            () -> new ItemBlockCharge(ModBlocks.CHARGE_DYNAMITE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CHARGE_MINER = register(NUKE_TAB, "charge_miner",
            () -> new ItemBlockCharge(ModBlocks.CHARGE_MINER.get(), new Item.Properties()));
    public static final RegistryObject<Item> CHARGE_C4 = register(NUKE_TAB, "charge_c4",
            () -> new ItemBlockCharge(ModBlocks.CHARGE_C4.get(), new Item.Properties()));
    public static final RegistryObject<Item> CHARGE_SEMTEX = register(NUKE_TAB, "charge_semtex",
            () -> new ItemBlockCharge(ModBlocks.CHARGE_SEMTEX.get(), new Item.Properties()));

    public static final RegistryObject<Item> BATTERY_PACK_BATTERY_REDSTONE = register(CONTROL_TAB, "battery_pack_battery_redstone",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.BATTERY_REDSTONE, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_BATTERY_LEAD = register(CONTROL_TAB, "battery_pack_battery_lead",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_BATTERY_LITHIUM = register(CONTROL_TAB, "battery_pack_battery_lithium",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.BATTERY_LITHIUM, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_BATTERY_SODIUM = register(CONTROL_TAB, "battery_pack_battery_sodium",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.BATTERY_SODIUM, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_BATTERY_SCHRABIDIUM = register(CONTROL_TAB, "battery_pack_battery_schrabidium",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.BATTERY_SCHRABIDIUM, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_BATTERY_QUANTUM = register(CONTROL_TAB, "battery_pack_battery_quantum",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.BATTERY_QUANTUM, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_CAPACITOR_COPPER = register(CONTROL_TAB, "battery_pack_capacitor_copper",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.CAPACITOR_COPPER, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_CAPACITOR_GOLD = register(CONTROL_TAB, "battery_pack_capacitor_gold",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.CAPACITOR_GOLD, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_CAPACITOR_NIOBIUM = register(CONTROL_TAB, "battery_pack_capacitor_niobium",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.CAPACITOR_NIOBIUM, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_CAPACITOR_TANTALUM = register(CONTROL_TAB, "battery_pack_capacitor_tantalum",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.CAPACITOR_TANTALUM, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_CAPACITOR_BISMUTH = register(CONTROL_TAB, "battery_pack_capacitor_bismuth",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.CAPACITOR_BISMUTH, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> BATTERY_PACK_CAPACITOR_SPARK = register(CONTROL_TAB, "battery_pack_capacitor_spark",
            () -> new ItemBatteryPack(ItemBatteryPack.EnumBatteryPack.CAPACITOR_SPARK, new Item.Properties()),
            ItemModelType.OBJ_ITEM, "models/item/machines/battery_socket");

    public static final RegistryObject<Item> SOYUZ_CAPSULE_ITEM = register(MISSILE_TAB, "soyuz_capsule",
            () -> new ItemBlockSoyuzCapsule(ModBlocks.SOYUZ_CAPSULE.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> LANTERN = register(BLOCK_TAB, "lantern",
            () -> new ItemBlockLantern(ModBlocks.LANTERN.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> LANTERN_BEHEMOTH = register(BLOCK_TAB, "lantern_behemoth",
            () -> new ItemBlockLanternBehemoth(ModBlocks.LANTERN_BEHEMOTH.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_KEYFORGE = register(MACHINE_TAB, "machine_keyforge",
            () -> new BlockItem(ModBlocks.MACHINE_KEYFORGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> KEY_KIT = register(CONSUMABLE_TAB, "key_kit",
            () -> new ItemCounterfeitKeys(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> STONE_KEYHOLE_ITEM = register(BLOCK_TAB, "stone_keyhole",
            () -> new BlockItem(ModBlocks.STONE_KEYHOLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> STONE_KEYHOLE_META_ITEM = register(BLOCK_TAB, "stone_keyhole_meta",
            () -> new BlockItem(ModBlocks.STONE_KEYHOLE_META.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRICK_RED_ITEM = register(BLOCK_TAB, "brick_red",
            () -> new BlockItem(ModBlocks.BRICK_RED.get(), new Item.Properties()));

    public static final RegistryObject<Item> RECORD_LC = register(CONSUMABLE_TAB, "record_lc",
            () -> new ItemModRecord("lc", ModSounds.RECORD_LAMBDA_CORE.get(),
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RECORD_SS = register(CONSUMABLE_TAB, "record_ss",
            () -> new ItemModRecord("ss", ModSounds.RECORD_SECTOR_SWEEP.get(),
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RECORD_VC = register(CONSUMABLE_TAB, "record_vc",
            () -> new ItemModRecord("vc", ModSounds.RECORD_VORTAL_COMBAT.get(),
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RECORD_GLASS = register(CONSUMABLE_TAB, "record_glass",
            () -> new ItemModRecord("glass", ModSounds.RECORD_TRANSMISSION.get(),
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PWR_FUEL_ITEM = register(MACHINE_TAB, "pwr_fuel",
            () -> new BlockItem(ModBlocks.PWR_FUEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> PWR_CONTROL_ITEM = register(MACHINE_TAB, "pwr_control",
            () -> new BlockItem(ModBlocks.PWR_CONTROL.get(), new Item.Properties()));

    public static final RegistryObject<Item> PWR_CHANNEL_ITEM = register(MACHINE_TAB, "pwr_channel",
            () -> new BlockItem(ModBlocks.PWR_CHANNEL.get(), new Item.Properties()));

    public static final RegistryObject<Item> PWR_HEATEX_ITEM = register(MACHINE_TAB, "pwr_heatex",
            () -> new BlockItem(ModBlocks.PWR_HEATEX.get(), new Item.Properties()));

    public static final RegistryObject<Item> PWR_HEATSINK_ITEM = register(MACHINE_TAB, "pwr_heatsink",
            () -> new BlockItem(ModBlocks.PWR_HEATSINK.get(), new Item.Properties()));

    public static final RegistryObject<Item> PWR_NEUTRON_SOURCE_ITEM = register(MACHINE_TAB, "pwr_neutron_source",
            () -> new BlockItem(ModBlocks.PWR_NEUTRON_SOURCE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PWR_REFLECTOR_ITEM = register(MACHINE_TAB, "pwr_reflector",
            () -> new BlockItem(ModBlocks.PWR_REFLECTOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> PWR_PORT_ITEM = register(MACHINE_TAB, "pwr_port",
            () -> new BlockItem(ModBlocks.PWR_PORT.get(), new Item.Properties()));

    public static final RegistryObject<Item> PWR_PRINTER = register(CONTROL_TAB, "pwr_printer",
            () -> new ItemPWRPrinter(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MACHINE_WASTE_DRUM = register(MACHINE_TAB, "machine_waste_drum",
            () -> new BlockItem(ModBlocks.MACHINE_WASTE_DRUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> PWR_CONTROLLER_ITEM = register(MACHINE_TAB, "pwr_controller",
            () -> new BlockItem(ModBlocks.PWR_CONTROLLER.get(), new Item.Properties()));

    public static final RegistryObject<Item> FUSION_HATCH_ITEM = register(MACHINE_TAB, "fusion_hatch",
            () -> new BlockItem(ModBlocks.FUSION_HATCH.get(), new Item.Properties()));











    public static final RegistryObject<Item> HADRON_COIL_ALLOY_ITEM = register(MACHINE_TAB, "hadron_coil_alloy",
            () -> new BlockItem(ModBlocks.HADRON_COIL_ALLOY.get(), new Item.Properties()));

    public static final RegistryObject<Item> NUKE_MAN = register(NUKE_TAB, "nuke_man",
            () -> new ItemBlockNukeMan(ModBlocks.NUKE_MAN.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> NUKE_FLEIJA = register(NUKE_TAB, "nuke_fleija",
            () -> new ItemBlockNukeFleija(ModBlocks.NUKE_FLEIJA.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> NUKE_FSTBMB = register(NUKE_TAB, "nuke_fstbmb",
            () -> new ItemBlockNukeFstbmb(ModBlocks.NUKE_FSTBMB.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> NUKE_PROTOTYPE = register(NUKE_TAB, "nuke_prototype",
            () -> new ItemBlockNukePrototype(ModBlocks.NUKE_PROTOTYPE.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> THERM_ENDO = register(NUKE_TAB, "therm_endo",
            () -> new BlockItem(ModBlocks.THERM_ENDO.get(), new Item.Properties()));

    public static final RegistryObject<Item> THERM_EXO = register(NUKE_TAB, "therm_exo",
            () -> new BlockItem(ModBlocks.THERM_EXO.get(), new Item.Properties()));

    public static final RegistryObject<Item> NUKE_SOLINIUM = register(NUKE_TAB, "nuke_solinium",
            () -> new ItemBlockNukeSolinium(ModBlocks.NUKE_SOLINIUM.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> NUKE_BOY = register(NUKE_TAB, "nuke_boy",
            () -> new ItemBlockNukeBoy(ModBlocks.NUKE_BOY.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> NUKE_MIKE = register(NUKE_TAB, "nuke_mike",
            () -> new ItemBlockNukeMike(ModBlocks.NUKE_MIKE.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> NUKE_TSAR = register(NUKE_TAB, "nuke_tsar",
            () -> new ItemBlockNukeTsar(ModBlocks.NUKE_TSAR.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> NUKE_GADGET = register(NUKE_TAB, "nuke_gadget",
            () -> new ItemBlockNukeGadget(ModBlocks.NUKE_GADGET.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> UNDEFINED = register(PARTS_TAB, "undefined",
            () -> new ItemCustomLore(new Item.Properties())
                    .setScramblingName(), ItemModelType.GENERATED);

    public static final RegistryObject<Item> EARLY_EXPLOSIVE_LENSES = register(NUKE_TAB, "early_explosive_lenses",
            () -> new ItemCustomLore(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> EXPLOSIVE_LENSES = register(NUKE_TAB, "explosive_lenses",
            () -> new ItemCustomLore(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GADGET_WIREING = register(NUKE_TAB, "gadget_wireing",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GADGET_CORE = register(NUKE_TAB, "gadget_core",
            () -> new ItemCustomLore(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MAN_IGNITER = register(NUKE_TAB, "man_igniter",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);

    public static final RegistryObject<Item> MACHINE_UF6_TANK_ITEM = register(BLOCK_TAB, "machine_uf6_tank",
            () -> new ItemBlockUF6Tank(ModBlocks.MACHINE_UF6_TANK.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_PUF6_TANK_ITEM = register(BLOCK_TAB, "machine_puf6_tank",
            () -> new ItemBlockUF6Tank(ModBlocks.MACHINE_PUF6_TANK.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> VINYL_TILE_LARGE_ITEM = register(BLOCK_TAB, "vinyl_tile_large",
            () -> new BlockItem(ModBlocks.VINYL_TILE_LARGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> VINYL_TILE_SMALL_ITEM = register(BLOCK_TAB, "vinyl_tile_small",
            () -> new BlockItem(ModBlocks.VINYL_TILE_SMALL.get(), new Item.Properties()));

    public static final RegistryObject<Item> FAN_ITEM = register(MACHINE_TAB, "fan",
            () -> new ItemBlockMachineFan(ModBlocks.FAN.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_ROCKMILL = register(MACHINE_TAB, "machines/rockmill",
            () -> new com.hbm.items.machine.CondenserMachineItem(ModBlocks.MACHINE_ROCKMILL.get(), new Item.Properties(), "rockmill"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> HEATER_ELECTRIC_ITEM = register(MACHINE_TAB, "machines/electric_heater",
            () -> new com.hbm.items.machine.CondenserMachineItem(ModBlocks.HEATER_ELECTRIC.get(), new Item.Properties(), "electric_heater"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> CHIMNEY_BRICK_ITEM = register(MACHINE_TAB, "machines/chimney_brick",
            () -> new com.hbm.items.machine.CondenserMachineItem(ModBlocks.CHIMNEY_BRICK.get(), new Item.Properties(), "chimney_brick"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> CHIMNEY_INDUSTRIAL_ITEM = register(MACHINE_TAB, "machines/chimney_industrial",
            () -> new com.hbm.items.machine.CondenserMachineItem(ModBlocks.CHIMNEY_INDUSTRIAL.get(), new Item.Properties(), "chimney_industrial"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_TOWER_SMALL_ITEM = register(MACHINE_TAB, "machines/machine_tower_small",
            () -> new com.hbm.items.machine.CondenserMachineItem(ModBlocks.MACHINE_TOWER_SMALL.get(), new Item.Properties(), "machine_tower_small"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_TOWER_LARGE_ITEM = register(MACHINE_TAB, "machines/machine_tower_large",
            () -> new com.hbm.items.machine.CondenserMachineItem(ModBlocks.MACHINE_TOWER_LARGE.get(), new Item.Properties(), "machine_tower_large"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_CONDENSER_POWERED_ITEM = register(MACHINE_TAB, "machines/machine_condenser_powered",
            () -> new com.hbm.items.machine.CondenserMachineItem(
                    ModBlocks.MACHINE_CONDENSER_POWERED.get(), new Item.Properties(), "machine_condenser_powered"), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> MACHINE_CONDENSER_ITEM = register(MACHINE_TAB, "machine_condenser",
            () -> new BlockItem(ModBlocks.MACHINE_CONDENSER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CABLE_DETECTOR_ITEM = register(MACHINE_TAB, "cable_detector",
            () -> new BlockItem(ModBlocks.CABLE_DETECTOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> CABLE_DIODE_ITEM = register(MACHINE_TAB, "cable_diode",
            () -> new ItemBlockCableDiode(ModBlocks.CABLE_DIODE.get(), new Item.Properties()),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> RADIO_TORCH_SENDER_ITEM = register(MACHINE_TAB, "radio_torch_sender",
            () -> new ItemBlockRadioTorch(ModBlocks.RADIO_TORCH_SENDER.get(), new Item.Properties(),
                    ResLocation(RefStrings.MODID, "textures/block/rtty_sender_off.png")),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> RADIO_TORCH_RECEIVER_ITEM = register(MACHINE_TAB, "radio_torch_receiver",
            () -> new ItemBlockRadioTorch(ModBlocks.RADIO_TORCH_RECEIVER.get(), new Item.Properties(),
                    ResLocation(RefStrings.MODID, "textures/block/rtty_rec_off.png")),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> RADIO_TORCH_LOGIC_ITEM = register(MACHINE_TAB, "radio_torch_logic",
            () -> new ItemBlockRadioTorch(ModBlocks.RADIO_TORCH_LOGIC.get(), new Item.Properties(),
                    ResLocation(RefStrings.MODID, "textures/block/rtty_logic_off.png")),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> RADIO_TORCH_COUNTER_ITEM = register(MACHINE_TAB, "radio_torch_counter",
            () -> new ItemBlockRadioTorch(ModBlocks.RADIO_TORCH_COUNTER.get(), new Item.Properties(),
                    ResLocation(RefStrings.MODID, "textures/block/rtty_counter.png")),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> RADIO_TORCH_READER_ITEM = register(MACHINE_TAB, "radio_torch_reader",
            () -> new ItemBlockRadioTorch(ModBlocks.RADIO_TORCH_READER.get(), new Item.Properties(),
                    ResLocation(RefStrings.MODID, "textures/block/rtty_reader.png")),
            ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> RADIO_TORCH_CONTROLLER_ITEM = register(MACHINE_TAB, "radio_torch_controller",
            () -> new ItemBlockRadioTorch(ModBlocks.RADIO_TORCH_CONTROLLER.get(), new Item.Properties(),
                    ResLocation(RefStrings.MODID, "textures/block/rtty_controller.png")),
            ItemModelType.BUILTIN_ENTITY);

    // Новые книги регистрируем В КОНЦЕ: вставка в середину сдвигает числовые ID
    // всех последующих предметов и ломает совместимость сохранений.
    public static final RegistryObject<Item> BOOK_GUIDE_RBMK = register(CONSUMABLE_TAB, "book_guide_rbmk",
            ItemGuideBooks.Rbmk::new, ItemModelType.GENERATED);


    public static final RegistryObject<Item> BOOK_GUIDE_STARTER = register(CONSUMABLE_TAB, "book_guide_starter",
            ItemGuideBooks.Starter::new, ItemModelType.GENERATED);

    public static final RegistryObject<Item> TURBINE_TUNGSTEN = register(PARTS_TAB, "turbine_tungsten",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> TURBINE_TITANIUM = register(PARTS_TAB, "turbine_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SHIMMER_HEAD = register(PARTS_TAB, "shimmer_head",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> SHIMMER_AXE_HEAD = register(PARTS_TAB, "shimmer_axe_head",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FLYWHEEL_BERYLLIUM = register(PARTS_TAB, "flywheel_beryllium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> PHOTO_PANEL = register(PARTS_TAB, "photo_panel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> CONVEYOR_REGULAR = register(MACHINE_TAB, "conveyor_regular",
            () -> new ItemConveyorWand(BlockConveyor.Kind.REGULAR), ItemModelType.HANDHELD, "wand_s");

    public static final RegistryObject<Item> CONVEYOR_EXPRESS = register(MACHINE_TAB, "conveyor_express",
            () -> new ItemConveyorWand(BlockConveyor.Kind.EXPRESS), ItemModelType.HANDHELD, "wand_s");

    public static final RegistryObject<Item> CONVEYOR_DOUBLE = register(MACHINE_TAB, "conveyor_double",
            () -> new ItemConveyorWand(BlockConveyor.Kind.DOUBLE), ItemModelType.HANDHELD, "wand_s");

    public static final RegistryObject<Item> CONVEYOR_TRIPLE = register(MACHINE_TAB, "conveyor_triple",
            () -> new ItemConveyorWand(BlockConveyor.Kind.TRIPLE), ItemModelType.HANDHELD, "wand_s");






    // #319: самостоятельные детали и семейства первой волны.

    public static final RegistryObject<Item> TEMPLATE_FOLDER = register(PARTS_TAB, "template_folder", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PLATE_DALEKANIUM = register(PARTS_TAB, "plate_dalekanium", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PEDESTAL_STEEL = register(PARTS_TAB, "pedestal_steel", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> SEG_10 = register(PARTS_TAB, "seg_10", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> SEG_15 = register(PARTS_TAB, "seg_15", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> SEG_20 = register(PARTS_TAB, "seg_20", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> HOLOTAPE_DAMAGED = register(PARTS_TAB, "holotape_damaged", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> REACTOR_CORE = register(PARTS_TAB, "reactor_core", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> CIRCUIT_NUMITRON = register(PARTS_TAB, "circuit_numitron", () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> POWDER_ICE = register(PARTS_TAB, "powder_ice", () -> new ItemCustomLore(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> IGNITER = register(NUKE_TAB, "igniter", () -> new ItemCustomLore(new Item.Properties().stacksTo(1)), ItemModelType.HANDHELD);
    public static final RegistryObject<Item> MECH_KEY = register("mech_key", () -> new ItemCustomLore(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);
    public static final RegistryObject<Item> CIRCUIT_STAR = register("circuit_star", () -> new ItemCustomLore(new Item.Properties().rarity(Rarity.UNCOMMON)), ItemModelType.GENERATED);
    public static final RegistryObject<Item> CIRCUIT_STAR_PIECE = register("circuit_star_piece", () -> new ItemEnumMulti<>(new Item.Properties(), HBMEnums.ScrapType.class, true), ItemModelType.ENUM_ITEM, HBMEnums.ScrapType.class);
    public static final RegistryObject<Item> CIRCUIT_STAR_COMPONENT = register("circuit_star_component", () -> new ItemEnumMulti<>(new Item.Properties(), HBMEnums.StarComponent.class, true), ItemModelType.ENUM_ITEM, HBMEnums.StarComponent.class);
    public static final RegistryObject<Item> PADLOCK_RUSTY = register(CONSUMABLE_TAB, "padlock_rusty", () -> new ItemLock(new Item.Properties().stacksTo(1), 1.0D), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PADLOCK = register(CONSUMABLE_TAB, "padlock", () -> new ItemLock(new Item.Properties().stacksTo(1), 0.1D), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PADLOCK_REINFORCED = register(CONSUMABLE_TAB, "padlock_reinforced", () -> new ItemLock(new Item.Properties().stacksTo(1), 0.02D), ItemModelType.GENERATED);
    public static final RegistryObject<Item> PADLOCK_UNBREAKABLE = register("padlock_unbreakable", () -> new ItemLock(new Item.Properties().stacksTo(1), 0.0D), ItemModelType.GENERATED);
    public static final RegistryObject<Item> INF_WATER = register(CONTROL_TAB, "inf_water", () -> ItemInfiniteFluid.fixed(new Item.Properties().stacksTo(1), com.hbm.inventory.fluid.Fluids.WATER, 50, 1), ItemModelType.GENERATED);
    public static final RegistryObject<Item> CHLORINE_PINWHEEL = register(PARTS_TAB, "chlorine_pinwheel", () -> ItemInfiniteFluid.fixed(new Item.Properties(), com.hbm.inventory.fluid.Fluids.CHLORINE, 1, 2), ItemModelType.GENERATED);

    public static final RegistryObject<Item> GNEISS_TILE = register(BLOCK_TAB, "gneiss_tile", () -> new BlockItem(ModBlocks.GNEISS_TILE.get(), new Item.Properties()));
    public static final RegistryObject<Item> GNEISS_BRICK = register(BLOCK_TAB, "gneiss_brick", () -> new BlockItem(ModBlocks.GNEISS_BRICK.get(), new Item.Properties()));
    public static final RegistryObject<Item> BASALT_POLISHED = register(BLOCK_TAB, "basalt_polished", () -> new BlockItem(ModBlocks.BASALT_POLISHED.get(), new Item.Properties()));
    public static final RegistryObject<Item> BASALT_BRICK = register(BLOCK_TAB, "basalt_brick", () -> new BlockItem(ModBlocks.BASALT_BRICK.get(), new Item.Properties()));
    public static final RegistryObject<Item> BASALT_TILES = register(BLOCK_TAB, "basalt_tiles", () -> new BlockItem(ModBlocks.BASALT_TILES.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEPTH_BRICK = register(BLOCK_TAB, "depth_brick", () -> new BlockItem(ModBlocks.DEPTH_BRICK.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEPTH_DNT = register(BLOCK_TAB, "depth_dnt", () -> new BlockItem(ModBlocks.DEPTH_DNT.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEPTH_TILES = register(BLOCK_TAB, "depth_tiles", () -> new BlockItem(ModBlocks.DEPTH_TILES.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEPTH_NETHER_BRICK = register(BLOCK_TAB, "depth_nether_brick", () -> new BlockItem(ModBlocks.DEPTH_NETHER_BRICK.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEPTH_NETHER_TILES = register(BLOCK_TAB, "depth_nether_tiles", () -> new BlockItem(ModBlocks.DEPTH_NETHER_TILES.get(), new Item.Properties()));
    public static final RegistryObject<Item> METEOR_PILLAR = register(BLOCK_TAB, "meteor_pillar", () -> new BlockItem(ModBlocks.METEOR_PILLAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> GNEISS_CHISELED = register(BLOCK_TAB, "gneiss_chiseled", () -> new BlockItem(ModBlocks.GNEISS_CHISELED.get(), new Item.Properties()));
    public static final RegistryObject<Item> STRUCT_WATZ_CORE = register(MACHINE_TAB, "struct_watz_core", () -> new BlockItem(ModBlocks.STRUCT_WATZ_CORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> WATZ_ELEMENT = register(BLOCK_TAB, "watz_element", () -> new BlockItem(ModBlocks.WATZ_ELEMENT.get(), new Item.Properties()));
    public static final RegistryObject<Item> WATZ_END = register(BLOCK_TAB, "watz_end", () -> new BlockItem(ModBlocks.WATZ_END.get(), new Item.Properties()));
    public static final RegistryObject<Item> WATZ_END_BOLTED = register(BLOCK_TAB, "watz_end_bolted", () -> new BlockItem(ModBlocks.WATZ_END_BOLTED.get(), new Item.Properties()));
    public static final RegistryObject<Item> WATZ_COOLER = register(BLOCK_TAB, "watz_cooler", () -> new BlockItem(ModBlocks.WATZ_COOLER.get(), new Item.Properties()));
    public static final RegistryObject<Item> TELEANCHOR = register(BLOCK_TAB, "teleanchor", () -> new BlockItem(ModBlocks.TELEANCHOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> REINFORCED_DUCRETE = register(BLOCK_TAB, "reinforced_ducrete", () -> new BlockItem(ModBlocks.REINFORCED_DUCRETE.get(), new Item.Properties()));
    public static final RegistryObject<Item> REINFORCED_LAMINATE = register(BLOCK_TAB, "reinforced_laminate", () -> new BlockItem(ModBlocks.REINFORCED_LAMINATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_RBMK = register(BLOCK_TAB, "deco_rbmk", () -> new BlockItem(ModBlocks.DECO_RBMK.get(), new Item.Properties()));
    public static final RegistryObject<Item> DECO_RBMK_SMOOTH = register(BLOCK_TAB, "deco_rbmk_smooth", () -> new BlockItem(ModBlocks.DECO_RBMK_SMOOTH.get(), new Item.Properties()));
    public static final RegistryObject<Item> PINK_PLANKS = register("pink_planks", () -> new BlockItem(ModBlocks.PINK_PLANKS.get(), new Item.Properties()));
    public static final RegistryObject<Item> PINK_SLAB = register("pink_slab", () -> new BlockItem(ModBlocks.PINK_SLAB.get(), new Item.Properties()));
    public static final RegistryObject<Item> PINK_STAIRS = register("pink_stairs", () -> new BlockItem(ModBlocks.PINK_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_BLOCK_STEEL = register(MACHINE_TAB, "cm_block_steel", () -> new BlockItem(ModBlocks.CM_BLOCK_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_BLOCK_BISMOID = register(MACHINE_TAB, "cm_block_bismoid", () -> new BlockItem(ModBlocks.CM_BLOCK_BISMOID.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_BLOCK_DESH = register(MACHINE_TAB, "cm_block_desh", () -> new BlockItem(ModBlocks.CM_BLOCK_DESH.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_BLOCK_RESISTANT = register(MACHINE_TAB, "cm_block_resistant", () -> new BlockItem(ModBlocks.CM_BLOCK_RESISTANT.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_SHEET_STEEL = register(MACHINE_TAB, "cm_sheet_steel", () -> new BlockItem(ModBlocks.CM_SHEET_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_SHEET_BISMOID = register(MACHINE_TAB, "cm_sheet_bismoid", () -> new BlockItem(ModBlocks.CM_SHEET_BISMOID.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_SHEET_DESH = register(MACHINE_TAB, "cm_sheet_desh", () -> new BlockItem(ModBlocks.CM_SHEET_DESH.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_SHEET_RESISTANT = register(MACHINE_TAB, "cm_sheet_resistant", () -> new BlockItem(ModBlocks.CM_SHEET_RESISTANT.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_TANK_STEEL = register(MACHINE_TAB, "cm_tank_steel", () -> new BlockItem(ModBlocks.CM_TANK_STEEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_TANK_BISMOID = register(MACHINE_TAB, "cm_tank_bismoid", () -> new BlockItem(ModBlocks.CM_TANK_BISMOID.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_TANK_DESH = register(MACHINE_TAB, "cm_tank_desh", () -> new BlockItem(ModBlocks.CM_TANK_DESH.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_TANK_RESISTANT = register(MACHINE_TAB, "cm_tank_resistant", () -> new BlockItem(ModBlocks.CM_TANK_RESISTANT.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_ENGINE_BASIC = register(MACHINE_TAB, "cm_engine_basic", () -> new BlockItem(ModBlocks.CM_ENGINE_BASIC.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_ENGINE_DESH = register(MACHINE_TAB, "cm_engine_desh", () -> new BlockItem(ModBlocks.CM_ENGINE_DESH.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_ENGINE_BISMUTH = register(MACHINE_TAB, "cm_engine_bismuth", () -> new BlockItem(ModBlocks.CM_ENGINE_BISMUTH.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_CIRCUIT_VACUUM = register(MACHINE_TAB, "cm_circuit_vacuum", () -> new BlockItem(ModBlocks.CM_CIRCUIT_VACUUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_CIRCUIT_ANALOG = register(MACHINE_TAB, "cm_circuit_analog", () -> new BlockItem(ModBlocks.CM_CIRCUIT_ANALOG.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_CIRCUIT_BASIC = register(MACHINE_TAB, "cm_circuit_basic", () -> new BlockItem(ModBlocks.CM_CIRCUIT_BASIC.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_CIRCUIT_ADVANCED = register(MACHINE_TAB, "cm_circuit_advanced", () -> new BlockItem(ModBlocks.CM_CIRCUIT_ADVANCED.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_CIRCUIT_BISMOID = register(MACHINE_TAB, "cm_circuit_bismoid", () -> new BlockItem(ModBlocks.CM_CIRCUIT_BISMOID.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_FLUX = register(MACHINE_TAB, "cm_flux", () -> new BlockItem(ModBlocks.CM_FLUX.get(), new Item.Properties()));
    public static final RegistryObject<Item> CM_HEAT = register(MACHINE_TAB, "cm_heat", () -> new BlockItem(ModBlocks.CM_HEAT.get(), new Item.Properties()));

    public static final RegistryObject<Item> AMS_CORE_SING = register(CONTROL_TAB, "ams_core_sing", () -> new ItemAMSCore(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON), 1000000000L, 200, 10), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CORE_WORMHOLE = register(CONTROL_TAB, "ams_core_wormhole", () -> new ItemAMSCore(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON), 1500000000L, 200, 15), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CORE_EYEOFHARMONY = register(CONTROL_TAB, "ams_core_eyeofharmony", () -> new ItemAMSCore(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON), 2500000000L, 300, 10), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CORE_THINGY = register("ams_core_thingy", () -> new ItemAMSCore(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), 5000000000L, 250, 5), ItemModelType.GENERATED);
    public static final RegistryObject<Item> POLAROID = register(CONSUMABLE_TAB, "polaroid", () -> new ItemPolaroid(new Item.Properties().stacksTo(1)), ItemModelType.PROPERTY_VARIANTS, "hbm:polaroid", new String[]{"polaroid_1","polaroid_2","polaroid_3","polaroid_4","polaroid_5","polaroid_6","polaroid_7","polaroid_8","polaroid_9","polaroid_10","polaroid_11","polaroid_12","polaroid_13","polaroid_14","polaroid_15","polaroid_16","polaroid_17","polaroid_18"});

    public static final RegistryObject<Item> RAD_ABSORBER_BASE = register(MACHINE_TAB, "rad_absorber_base", () -> new BlockItem(ModBlocks.RAD_ABSORBER_BASE.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAD_ABSORBER_RED = register(MACHINE_TAB, "rad_absorber_red", () -> new BlockItem(ModBlocks.RAD_ABSORBER_RED.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAD_ABSORBER_GREEN = register(MACHINE_TAB, "rad_absorber_green", () -> new BlockItem(ModBlocks.RAD_ABSORBER_GREEN.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAD_ABSORBER_PINK = register(MACHINE_TAB, "rad_absorber_pink", () -> new BlockItem(ModBlocks.RAD_ABSORBER_PINK.get(), new Item.Properties()));
    public static final RegistryObject<Item> FIELD_DISTURBER = register(MACHINE_TAB, "field_disturber", () -> new BlockItem(ModBlocks.FIELD_DISTURBER.get(), new Item.Properties()));
    public static final RegistryObject<Item> PRESS_PREHEATER = register(MACHINE_TAB, "press_preheater", () -> new BlockItem(ModBlocks.PRESS_PREHEATER.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAIL_BOOSTER = register(MACHINE_TAB, "rail_booster", () -> new BlockItem(ModBlocks.RAIL_BOOSTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> SAND_MIX_BORON = register(MACHINE_TAB, "sand_mix_boron", () -> new BlockItem(ModBlocks.SAND_MIX_BORON.get(), new Item.Properties()));
    public static final RegistryObject<Item> SAND_MIX_LEAD = register(MACHINE_TAB, "sand_mix_lead", () -> new BlockItem(ModBlocks.SAND_MIX_LEAD.get(), new Item.Properties()));
    public static final RegistryObject<Item> SAND_MIX_URANIUM = register(MACHINE_TAB, "sand_mix_uranium", () -> new BlockItem(ModBlocks.SAND_MIX_URANIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> SAND_MIX_POLONIUM = register(MACHINE_TAB, "sand_mix_polonium", () -> new BlockItem(ModBlocks.SAND_MIX_POLONIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> SAND_MIX_QUARTZ = register(MACHINE_TAB, "sand_mix_quartz", () -> new BlockItem(ModBlocks.SAND_MIX_QUARTZ.get(), new Item.Properties()));

    public static final RegistryObject<Item> ANCHOR_REMOTE = register(CONSUMABLE_TAB, "anchor_remote", () -> new ItemAnchorRemote(new Item.Properties().stacksTo(1)), ItemModelType.HANDHELD);
    public static final RegistryObject<Item> LAMP_TRITIUM_GREEN_OFF = register(BLOCK_TAB, "lamp_tritium_green_off", () -> new BlockItem(ModBlocks.LAMP_TRITIUM_GREEN_OFF.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAMP_TRITIUM_BLUE_OFF = register(BLOCK_TAB, "lamp_tritium_blue_off", () -> new BlockItem(ModBlocks.LAMP_TRITIUM_BLUE_OFF.get(), new Item.Properties()));

    public static final RegistryObject<Item> REACTOR_ZIRNOX = register(MACHINE_TAB, "reactor_zirnox",
            () -> new SimpleOBJItem(ModBlocks.REACTOR_ZIRNOX.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> WATZ_PUMP = register(MACHINE_TAB, "watz_pump", () -> new SimpleOBJItem(ModBlocks.WATZ_PUMP.get(), new Item.Properties()), ItemModelType.BUILTIN_ENTITY);

    public static final RegistryObject<Item> BDCL = register(CONSUMABLE_TAB, "bdcl", () -> new ItemBDCL(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> RED_CABLE_BOX = register(MACHINE_TAB, "red_cable_box",
            () -> new BlockItem(ModBlocks.RED_CABLE_BOX.get(), new Item.Properties()));

    public static final RegistryObject<Item> RED_CABLE_BOX_1 = register(MACHINE_TAB, "red_cable_box_1",
            () -> new BlockItem(ModBlocks.RED_CABLE_BOX_1.get(), new Item.Properties()));

    public static final RegistryObject<Item> RED_CABLE_BOX_2 = register(MACHINE_TAB, "red_cable_box_2",
            () -> new BlockItem(ModBlocks.RED_CABLE_BOX_2.get(), new Item.Properties()));

    public static final RegistryObject<Item> RED_CABLE_BOX_3 = register(MACHINE_TAB, "red_cable_box_3",
            () -> new BlockItem(ModBlocks.RED_CABLE_BOX_3.get(), new Item.Properties()));

    public static final RegistryObject<Item> RED_CABLE_BOX_4 = register(MACHINE_TAB, "red_cable_box_4",
            () -> new BlockItem(ModBlocks.RED_CABLE_BOX_4.get(), new Item.Properties()));


    public static final RegistryObject<Item> GEAR_LARGE_IRON = register(PARTS_TAB, "gear_large_iron",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "gear_large");

    public static final RegistryObject<Item> GEAR_LARGE_STEEL = register(PARTS_TAB, "gear_large_steel",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "gear_large");


    // ==== Группа 1 #247: обычные предметы и блоки ====

    public static final RegistryObject<Item> THERMO_ELEMENT = register(CONTROL_TAB, "thermo_element",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "thermo_element");

    public static final RegistryObject<Item> DRILL_TITANIUM = register(PARTS_TAB, "drill_titanium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "drill_titanium");

    public static final RegistryObject<Item> DYSFUNCTIONAL_REACTOR = register(PARTS_TAB, "dysfunctional_reactor",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "dysfunctional_reactor");

    public static final RegistryObject<Item> RTG_UNIT = register(PARTS_TAB, "rtg_unit",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "rtg_unit");

    public static final RegistryObject<Item> THRUSTER_NUCLEAR = register(PARTS_TAB, "thruster_nuclear",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "thruster_nuclear");

    public static final RegistryObject<Item> MISSILE_LAMBDA = register(MISSILE_TAB, "missile_lambda",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "missile_lambda");

    public static final RegistryObject<Item> MISSILE_SOYUZ_ORIG = register(MISSILE_TAB, "missile_soyuz_orig",
            () -> new ItemCustomLore(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "missile_soyuz_orig");

    public static final RegistryObject<Item> MISSILE_SOYUZ_LUNA = register(MISSILE_TAB, "missile_soyuz_luna",
            () -> new ItemCustomLore(new Item.Properties().stacksTo(1)).setRarity(Rarity.RARE), ItemModelType.GENERATED, "missile_soyuz_luna");

    public static final RegistryObject<Item> MISSILE_SOYUZ_WAR = register(MISSILE_TAB, "missile_soyuz_war",
            () -> new ItemCustomLore(new Item.Properties().stacksTo(1)).setRarity(Rarity.EPIC), ItemModelType.GENERATED, "missile_soyuz_war");

    public static final RegistryObject<Item> MISSILE_SOYUZ_LANDER = register(MISSILE_TAB, "missile_soyuz_lander",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "missile_soyuz_lander");

    public static final RegistryObject<Item> DRIVE_FLASH_EMPTY = register(CONTROL_TAB, "drive_flash_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRIVE_DISK_EMPTY = register(CONTROL_TAB, "drive_disk_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRIVE_DISK_ORBITDATA = register(CONTROL_TAB, "drive_disk_orbitdata",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRIVE_DISK_ORBITDATA_PROCESSED = register(CONTROL_TAB, "drive_disk_orbitdata_processed",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRIVE_DISK_FLIGHTDATA = register(CONTROL_TAB, "drive_disk_flightdata",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRIVE_DISK_FLIGHTDATA_PROCESSED = register(CONTROL_TAB, "drive_disk_flightdata_processed",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRIVE_DISK_BROKEN = register(CONTROL_TAB, "drive_disk_broken",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRIVE_FLASH_BROKEN = register(CONTROL_TAB, "drive_flash_broken",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRIVE_FLASH_PARTICLESIM = register(CONTROL_TAB, "drive_flash_particlesim",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRIVE_FLASH_FLIGHTSIM = register(CONTROL_TAB, "drive_flash_flightsim",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> FLUID_PACK_EMPTY = register(CONTROL_TAB, "fluid_pack_empty",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "fluid_pack_empty");
    public static final RegistryObject<Item> FLUID_PACK_FULL = register(CONTROL_TAB, "fluid_pack_full",
            () -> new com.hbm.items.fluid.ItemFluidPack(new Item.Properties()), ItemModelType.GENERATED, "fluid_pack_empty");


    public static final RegistryObject<Item> PART_LITHIUM = register(CONTROL_TAB, "part_lithium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "part_lithium");

    public static final RegistryObject<Item> PART_BERYLLIUM = register(CONTROL_TAB, "part_beryllium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "part_beryllium");

    public static final RegistryObject<Item> PART_CARBON = register(CONTROL_TAB, "part_carbon",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "part_carbon");

    public static final RegistryObject<Item> PART_COPPER = register(CONTROL_TAB, "part_copper",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "part_copper");

    public static final RegistryObject<Item> PART_PLUTONIUM = register(CONTROL_TAB, "part_plutonium",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED, "part_plutonium");

    public static final RegistryObject<Item> TSAR_CORE = register(NUKE_TAB, "tsar_core",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "tsar_core");

    public static final RegistryObject<Item> MIKE_CORE = register(NUKE_TAB, "mike_core",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "mike_core");

    public static final RegistryObject<Item> MIKE_DEUT = register(NUKE_TAB, "mike_deut",
            () -> new Item(new Item.Properties().stacksTo(1).craftRemainder(ModItems.TANK_STEEL.get())), ItemModelType.GENERATED, "mike_deut");

    public static final RegistryObject<Item> FLEIJA_IGNITER = register(NUKE_TAB, "fleija_igniter",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "fleija_igniter");

    public static final RegistryObject<Item> FLEIJA_CORE = register(NUKE_TAB, "fleija_core",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "fleija_core");

    public static final RegistryObject<Item> FLEIJA_PROPELLANT = register(NUKE_TAB, "fleija_propellant",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "fleija_propellant");

    public static final RegistryObject<Item> SOLINIUM_IGNITER = register(NUKE_TAB, "solinium_igniter",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "solinium_igniter");

    public static final RegistryObject<Item> SOLINIUM_CORE = register(NUKE_TAB, "solinium_core",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "solinium_core");

    public static final RegistryObject<Item> SOLINIUM_PROPELLANT = register(NUKE_TAB, "solinium_propellant",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "solinium_propellant");

    public static final RegistryObject<Item> MIKE_COOLING_UNIT = register(NUKE_TAB, "mike_cooling_unit",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "mike_cooling_unit");

    public static final RegistryObject<Item> BOY_PROPELLANT = register(NUKE_TAB, "boy_propellant",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "boy_propellant");

    public static final RegistryObject<Item> BOY_IGNITER = register(NUKE_TAB, "boy_igniter",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED, "boy_igniter");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_STEEL_PLATING = register(PARTS_TAB, "item_expensive_steel_plating",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_steel_plating");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_HEAVY_FRAME = register(PARTS_TAB, "item_expensive_heavy_frame",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_heavy_frame");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_CIRCUIT = register(PARTS_TAB, "item_expensive_circuit",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_circuit");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_LEAD_PLATING = register(PARTS_TAB, "item_expensive_lead_plating",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_lead_plating");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_FERRO_PLATING = register(PARTS_TAB, "item_expensive_ferro_plating",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_ferro_plating");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_COMPUTER = register(PARTS_TAB, "item_expensive_computer",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_computer");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_BRONZE_TUBES = register(PARTS_TAB, "item_expensive_bronze_tubes",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_bronze_tubes");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_PLASTIC = register(PARTS_TAB, "item_expensive_plastic",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_plastic");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_GOLD_DUST = register(PARTS_TAB, "item_expensive_gold_dust",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_gold_dust");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_DEGENERATE_MATTER = register(PARTS_TAB, "item_expensive_degenerate_matter",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_degenerate_matter");

    public static final RegistryObject<Item> ITEM_EXPENSIVE_CMB_TUBES = register(PARTS_TAB, "item_expensive_cmb_tubes",
            () -> new ItemExpensive(new Item.Properties()), ItemModelType.GENERATED, "item_expensive_cmb_tubes");

    public static final RegistryObject<Item> CMB_BRICK = register(BLOCK_TAB, "cmb_brick",
            () -> new BlockItem(ModBlocks.CMB_BRICK.get(), new Item.Properties()));

    public static final RegistryObject<Item> CMB_BRICK_REINFORCED = register(BLOCK_TAB, "cmb_brick_reinforced",
            () -> new BlockItem(ModBlocks.CMB_BRICK_REINFORCED.get(), new Item.Properties()));
    public static final RegistryObject<Item> VITRIFIED_BARREL = register(BLOCK_TAB, "vitrified_barrel",
            () -> new SimpleOBJItem(ModBlocks.VITRIFIED_BARREL.get(), new Item.Properties()));

    public static final RegistryObject<Item> SEAL_CONTROLLER = register(MACHINE_TAB, "seal_controller",
            () -> new BlockItem(ModBlocks.SEAL_CONTROLLER.get(), new Item.Properties()));

    public static final RegistryObject<Item> SEAL_FRAME = register(MACHINE_TAB, "seal_frame",
            () -> new BlockItem(ModBlocks.SEAL_FRAME.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_CAP_NUKA = register(BLOCK_TAB, "block_cap_nuka",
            () -> new BlockItem(ModBlocks.BLOCK_CAP_NUKA.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_CAP_QUANTUM = register(BLOCK_TAB, "block_cap_quantum",
            () -> new BlockItem(ModBlocks.BLOCK_CAP_QUANTUM.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_CAP_SPARKLE = register(BLOCK_TAB, "block_cap_sparkle",
            () -> new BlockItem(ModBlocks.BLOCK_CAP_SPARKLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_CAP_RAD = register(BLOCK_TAB, "block_cap_rad",
            () -> new BlockItem(ModBlocks.BLOCK_CAP_RAD.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_CAP_KORL = register(BLOCK_TAB, "block_cap_korl",
            () -> new BlockItem(ModBlocks.BLOCK_CAP_KORL.get(), new Item.Properties()));

    public static final RegistryObject<Item> BLOCK_CAP_FRITZ = register(BLOCK_TAB, "block_cap_fritz",
            () -> new BlockItem(ModBlocks.BLOCK_CAP_FRITZ.get(), new Item.Properties()));


    // Материалы переработки SILEX; варианты хранятся в CustomModelData.
    public static final RegistryObject<Item> NUCLEAR_WASTE_LONG = register(PARTS_TAB, "nuclear_waste_long",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 5, false));
    public static final RegistryObject<Item> NUCLEAR_WASTE_LONG_DEPLETED = register(PARTS_TAB, "nuclear_waste_long_depleted",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 5, false));
    public static final RegistryObject<Item> NUCLEAR_WASTE_LONG_DEPLETED_TINY = register(PARTS_TAB, "nuclear_waste_long_depleted_tiny",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 5, false));
    public static final RegistryObject<Item> NUCLEAR_WASTE_LONG_TINY = register(PARTS_TAB, "nuclear_waste_long_tiny",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 5, false));
    public static final RegistryObject<Item> NUCLEAR_WASTE_SHORT = register(PARTS_TAB, "nuclear_waste_short",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 8, false));
    public static final RegistryObject<Item> NUCLEAR_WASTE_SHORT_DEPLETED = register(PARTS_TAB, "nuclear_waste_short_depleted",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 8, false));
    public static final RegistryObject<Item> NUCLEAR_WASTE_SHORT_DEPLETED_TINY = register(PARTS_TAB, "nuclear_waste_short_depleted_tiny",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 8, false));
    public static final RegistryObject<Item> NUCLEAR_WASTE_SHORT_TINY = register(PARTS_TAB, "nuclear_waste_short_tiny",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 8, false));
    public static final RegistryObject<Item> RBMK_PELLET_BALEFIRE = register(PARTS_TAB, "rbmk_pellet_balefire",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 5, true));
    public static final RegistryObject<Item> RBMK_PELLET_BALEFIRE_GOLD = register(PARTS_TAB, "rbmk_pellet_balefire_gold",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 5, true));
    public static final RegistryObject<Item> RBMK_PELLET_DRX = register(PARTS_TAB, "rbmk_pellet_drx",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_FLASHLEAD = register(PARTS_TAB, "rbmk_pellet_flashlead",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 5, true));
    public static final RegistryObject<Item> RBMK_PELLET_HEAUS = register(PARTS_TAB, "rbmk_pellet_heaus",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_HEN = register(PARTS_TAB, "rbmk_pellet_hen",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_HEP239 = register(PARTS_TAB, "rbmk_pellet_hep239",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_HEP241 = register(PARTS_TAB, "rbmk_pellet_hep241",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_HES = register(PARTS_TAB, "rbmk_pellet_hes",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_HEU233 = register(PARTS_TAB, "rbmk_pellet_heu233",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_HEU235 = register(PARTS_TAB, "rbmk_pellet_heu235",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_LEAUS = register(PARTS_TAB, "rbmk_pellet_leaus",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_LEP = register(PARTS_TAB, "rbmk_pellet_lep",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_LES = register(PARTS_TAB, "rbmk_pellet_les",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_MEN = register(PARTS_TAB, "rbmk_pellet_men",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_MEP = register(PARTS_TAB, "rbmk_pellet_mep",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_MES = register(PARTS_TAB, "rbmk_pellet_mes",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_MEU = register(PARTS_TAB, "rbmk_pellet_meu",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_MOX = register(PARTS_TAB, "rbmk_pellet_mox",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_PO210BE = register(PARTS_TAB, "rbmk_pellet_po210be",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 5, true));
    public static final RegistryObject<Item> RBMK_PELLET_PU238BE = register(PARTS_TAB, "rbmk_pellet_pu238be",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_RA226BE = register(PARTS_TAB, "rbmk_pellet_ra226be",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 5, true));
    public static final RegistryObject<Item> RBMK_PELLET_THMEU = register(PARTS_TAB, "rbmk_pellet_thmeu",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_UEU = register(PARTS_TAB, "rbmk_pellet_ueu",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_UZH = register(PARTS_TAB, "rbmk_pellet_uzh",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_ZFB_AM_MIX = register(PARTS_TAB, "rbmk_pellet_zfb_am_mix",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_ZFB_BISMUTH = register(PARTS_TAB, "rbmk_pellet_zfb_bismuth",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));
    public static final RegistryObject<Item> RBMK_PELLET_ZFB_PU241 = register(PARTS_TAB, "rbmk_pellet_zfb_pu241",
            () -> new com.hbm.items.machine.ItemSilexMaterial(new Item.Properties(), 10, true));

    public static void register(IEventBus eventBus) {
        WorkbenchItems.bootstrap();
        ITEMS.register(eventBus);
    }
}
