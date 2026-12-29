package com.hbm.blocks;

import com.hbm.blocks.bomb.*;
import com.hbm.blocks.conduit.ConduitBlock;
import com.hbm.blocks.deco.*;
import com.hbm.blocks.fluid.*;
import com.hbm.blocks.gas.*;
import com.hbm.blocks.generic.*;
import com.hbm.blocks.generic.BlockPipe.PipeColor;
import com.hbm.blocks.generic.BlockPipe.PipeType;
import com.hbm.blocks.machine.*;
import com.hbm.blocks.machine.pile.*;
import com.hbm.blocks.machine.rbmk.RBMKColumn;

import com.hbm.blocks.machine.rbmk.RBMKConsole;
import com.hbm.blocks.machine.rbmk.RBMKCraneConsole;
import com.hbm.blocks.machine.rbmk.RBMKMiniPanel;
import com.hbm.blocks.machine.rbmk.RBMKDebris;
import com.hbm.blocks.network.*;
import com.hbm.blocks.turret.TurretHoward;
import com.hbm.blocks.turret.TurretHowardDamaged;
import com.hbm.blocks.turret.TurretSentry;
import com.hbm.blocks.turret.TurretSentryDamaged;
import com.hbm.datagen.LootInfo;
import com.hbm.datagen.ToolInfo;
import com.hbm.datagen.models.BlockModel;
import com.hbm.entity.logic.EntityC130;
import com.hbm.items.ModItems;
import com.hbm.tileentity.DoorDecl;
import com.hbm.util.HBMEnums;
import com.hbm.util.RefStrings;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import static com.hbm.util.ResLocation.ResLocation;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, RefStrings.MODID);
    public static final RegistryObject<Block> TEMPORARY_LIGHT =
            BLOCKS.register("temporary_light", TemporaryLightBlock::new);

    public static final Map<RegistryObject<Block>, BlockModel> BLOCK_MODELS = new LinkedHashMap<>();
    public static final Map<RegistryObject<Block>, Object[]> MODEL_DATA = new LinkedHashMap<>();
    public static final Map<RegistryObject<Block>, LootInfo> BLOCK_LOOT = new LinkedHashMap<>();
    public static final Map<RegistryObject<Block>, ToolInfo> BLOCK_TOOL = new LinkedHashMap<>();

    public static RegistryObject<Block> registerBlock(String name, Supplier<Block> supplier,
                                                      BlockModel blockModel, LootInfo loot, ToolInfo tool,
                                                      Object... modelData) {
        RegistryObject<Block> block = registerBlock(name, supplier, blockModel, modelData);
        BLOCK_LOOT.put(block, loot);
        BLOCK_TOOL.put(block, tool);
        return block;
    }

    public static RegistryObject<Block> registerBlock(String name, Supplier<Block> supplier,
                                                      BlockModel blockModel, ToolInfo tool,
                                                      Object... modelData) {
        RegistryObject<Block> block = registerBlock(name, supplier, blockModel, modelData);
        BLOCK_TOOL.put(block, tool);
        return block;
    }

    public static RegistryObject<Block> registerBlock(String name, Supplier<Block> supplier, BlockModel type, Object... data) {
        RegistryObject<Block> block = BLOCKS.register(name, supplier);
        BLOCK_MODELS.put(block, type);
        if (data.length > 0) {
            MODEL_DATA.put(block, data);
        }
        return block;
    }

    public static RegistryObject<Block> registerBlock(String name, Supplier<Block> supplier,
                                                      BlockModel type, LootInfo loot, ToolInfo tool,
                                                      String texturePrefix, Class<? extends Enum<?>> enumClass) {
        return registerBlock(name, supplier, type, loot, tool, texturePrefix, (Object) enumClass);
    }

    public static final RegistryObject<Block> CRANE_PARTITIONER = registerBlock("crane_partitioner",
            CranePartitioner::new, BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "crane_buffer", "crane_top");

    public static final RegistryObject<Block> CRANE_SPLITTER = registerBlock("crane_splitter",
            CraneSplitter::new, BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "splitter", "crane_splitter_top_left");

    public static final RegistryObject<Block> CRANE_UNBOXER = registerBlock("crane_unboxer",
            CraneUnboxer::new, BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE), "crane_side", "crane_top", "crane_top");

    public static final RegistryObject<Block> CRANE_BOXER = registerBlock("crane_boxer",
            CraneBoxer::new, BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE), "crane_side", "crane_top", "crane_top");

    public static final RegistryObject<Block> CRANE_ROUTER = registerBlock("crane_router",
            CraneRouter::new, BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE), "crane_side", "crane_top", "crane_top");

    public static final RegistryObject<Block> CRANE_GRABBER = registerBlock("crane_grabber",
            CraneGrabber::new, BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE), "crane_side", "crane_top", "crane_top");

    public static final RegistryObject<Block> CRANE_INSERTER = registerBlock("crane_inserter",
            CraneInserter::new, BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE), "crane_side", "crane_top", "crane_top");

    public static final RegistryObject<Block> CRANE_EXTRACTOR = registerBlock("crane_extractor",
            CraneExtractor::new, BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE), "crane_side", "crane_top", "crane_top");

    // Конвейеры возвращают расходуемый предмет соответствующего типа.
    public static final RegistryObject<Block> CONVEYOR = registerBlock("conveyor",
            () -> new BlockConveyor(BlockConveyor.Kind.REGULAR), BlockModel.NONE,
            LootInfo.item(ModItems.CONVEYOR_REGULAR, 1, 1), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE));
    public static final RegistryObject<Block> CONVEYOR_EXPRESS = registerBlock("conveyor_express",
            () -> new BlockConveyor(BlockConveyor.Kind.EXPRESS), BlockModel.NONE,
            LootInfo.item(ModItems.CONVEYOR_EXPRESS, 1, 1), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE));
    public static final RegistryObject<Block> CONVEYOR_DOUBLE = registerBlock("conveyor_double",
            () -> new BlockConveyor(BlockConveyor.Kind.DOUBLE), BlockModel.NONE,
            LootInfo.item(ModItems.CONVEYOR_DOUBLE, 1, 1), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE));
    public static final RegistryObject<Block> CONVEYOR_TRIPLE = registerBlock("conveyor_triple",
            () -> new BlockConveyor(BlockConveyor.Kind.TRIPLE), BlockModel.NONE,
            LootInfo.item(ModItems.CONVEYOR_TRIPLE, 1, 1), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE));
    public static final RegistryObject<Block> CONVEYOR_LIFT = registerBlock("conveyor_lift",
            () -> new BlockConveyor(BlockConveyor.Kind.LIFT), BlockModel.NONE,
            LootInfo.item(ModItems.CONVEYOR_REGULAR, 1, 1), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE));
    public static final RegistryObject<Block> CONVEYOR_CHUTE = registerBlock("conveyor_chute",
            () -> new BlockConveyor(BlockConveyor.Kind.CHUTE), BlockModel.NONE,
            LootInfo.item(ModItems.CONVEYOR_REGULAR, 1, 1), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE));

    // Регистрация блоков
    public static final RegistryObject<Block> ORE_ALUMINIUM = registerBlock("ore_aluminium",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_ALUMINIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_aluminium");

    public static final RegistryObject<Block> ORE_ALUMINIUM_DEEPSLATE = registerBlock("ore_aluminium_deepslate",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_ALUMINIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_aluminium", "deepslate");

    public static final RegistryObject<Block> ORE_TITANIUM = registerBlock("ore_titanium",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_TITANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_titanium");

    public static final RegistryObject<Block> ORE_TITANIUM_DEEPSLATE = registerBlock("ore_titanium_deepslate",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_TITANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_titanium", "deepslate");

    public static final RegistryObject<Block> ORE_SULFUR = registerBlock("ore_sulfur",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.SULFUR, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_sulfur");

    public static final RegistryObject<Block> ORE_SULFUR_DEEPSLATE = registerBlock("ore_sulfur_deepslate",
            () -> new Block(ModBlockProperties.DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.SULFUR, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_sulfur", "deepslate");

    public static final RegistryObject<Block> ORE_ASBESTOS = registerBlock("ore_asbestos",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 5F, 15F, true), 5, true),
            BlockModel.ORE,
            LootInfo.item(ModItems.POWDER_ASBESTOS, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_asbestos");

    public static final RegistryObject<Block> ORE_ASBESTOS_DEEPSLATE = registerBlock("ore_asbestos_deepslate",
            () -> new Block(ModBlockProperties.DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.POWDER_ASBESTOS, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_asbestos", "deepslate");

    public static final RegistryObject<Block> ORE_METEOR_IRON = registerBlock("ore_meteor_iron",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1.5F, 10.0F, true), 5, true),
            BlockModel.ORE,
            LootInfo.item(() -> Items.RAW_IRON, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_meteor_iron");

    public static final RegistryObject<Block> ORE_METEOR_COPPER = registerBlock("ore_meteor_copper",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1.5F, 10.0F, true), 5, true),
            BlockModel.ORE,
            LootInfo.item(() -> Items.RAW_COPPER, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_meteor_copper");

    public static final RegistryObject<Block> ORE_METEOR_ALUMINIUM = registerBlock("ore_meteor_aluminium",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1.5F, 10.0F, true), 5, true),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_ALUMINIUM, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_meteor_aluminium");

    public static final RegistryObject<Block> ORE_METEOR_RARE_EARTH = registerBlock("ore_meteor_rare_earth",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1.5F, 10.0F, true), 5, true),
            BlockModel.ORE,
            LootInfo.item(ModItems.RARE_EARTH_CHUNK, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_meteor_rare_earth");

    public static final RegistryObject<Block> ORE_METEOR_COBALT = registerBlock("ore_meteor_cobalt",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1.5F, 10.0F, true), 5, true),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_COBALT, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_meteor_cobalt");

    public static final RegistryObject<Block> ORE_TIKITE = registerBlock("ore_tikite",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.itemSilk(ModItems.RAW_TIKITE, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_tikite");

    public static final RegistryObject<Block> ORE_AUSTRALIUM = registerBlock("ore_australium",
            () -> new BlockGeneric(Block.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()),
            BlockModel.ORE,
            LootInfo.itemSilk(ModItems.RAW_AUSTRALIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_australium");

    public static final RegistryObject<Block> DFC_EMITTER = registerBlock("dfc_emitter",
            () -> new CoreEmitter(BlockBehaviour.Properties.of().strength(5F, 10F).noOcclusion().requiresCorrectToolForDrops()),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> DECO_EMITTER = registerBlock("deco_emitter",
            () -> new DecoEmitter(BlockBehaviour.Properties.of().strength(5F, 20F).noOcclusion()),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "emitter");

    public static final RegistryObject<Block> CRYSTAL_VIRUS = registerBlock("crystal_virus",
            () -> new DarkCrystal(BlockBehaviour.Properties.of().strength(15F, Float.POSITIVE_INFINITY).requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "crystal_virus");

    public static final RegistryObject<Block> CRYSTAL_PULSAR = registerBlock("crystal_pulsar",
            () -> new DarkCrystal.Pulsar(BlockBehaviour.Properties.of().strength(15F, Float.POSITIVE_INFINITY).requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "crystal_pulsar");

    public static final RegistryObject<Block> CRYSTAL_HARDENED = registerBlock("crystal_hardened",
            () -> new Block(BlockBehaviour.Properties.of().strength(15F, Float.POSITIVE_INFINITY).requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "crystal_hardened");

    public static final RegistryObject<Block> ANCIENT_SCRAP = registerBlock("ancient_scrap",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.RAW_IRON, 100F, 6000.0F, true), 1, true, true),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ancient_scrap");

    public static final RegistryObject<Block> BLOCK_CORIUM = registerBlock("block_corium",
            () -> new BlockHazard(BlockBehaviour.Properties.of().mapColor(MapColor.RAW_IRON)
                    .strength(100F, 6000F).requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_corium");

    public static final RegistryObject<Block> BLOCK_CORIUM_COBBLE = registerBlock("block_corium_cobble",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.RAW_IRON, 100F, 6000.0F, true), 1, true, true),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_corium_cobble");

    public static final RegistryObject<Block> BLOCK_ASBESTOS = registerBlock("block_asbestos",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.SNOW, 5F, 15.0F, true), 5, true),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_asbestos");

    public static final RegistryObject<Block> BLOCK_LITHIUM = registerBlock("block_lithium",
            BlockLithium::new,
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_lithium");

    public static final RegistryObject<Block> DECO_ASBESTOS = registerBlock("deco/deco_asbestos",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.SNOW, 5F, 10.0F, true), 5, true),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco_asbestos");

    public static final RegistryObject<Block> BRICK_ASBESTOS = registerBlock("brick_asbestos",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.SNOW, 5F, 1000.0F, true), 5, true),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_asbestos");

    public static final RegistryObject<Block> TILE_LAB = registerBlock("tile_lab",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1F, 20.0F, false), 5, true),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "tile_lab");

    public static final RegistryObject<Block> TILE_LAB_CRACKED = registerBlock("tile_lab_cracked",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1F, 20.0F, false), 5, true),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "tile_lab_cracked");

    public static final RegistryObject<Block> TILE_LAB_BROKEN = registerBlock("tile_lab_broken",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1F, 20.0F, true), 5, true),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "tile_lab_broken");

    public static final RegistryObject<Block> ORE_COAL_OIL_BURNING = registerBlock("ore_coal_oil_burning",
            () -> new BlockCoalBurning(BlockOutgas.createProperties(MapColor.STONE, 5F, 15.0F)
                    .lightLevel(state -> 10)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_coal_oil_burning");

    public static final RegistryObject<Block> ORE_NETHER_COAL = registerBlock("ore_nether_coal",
            () -> new BlockNetherCoal(BlockOutgas.createProperties(MapColor.NETHER, 0.4F, 10.0F, false).lightLevel(state -> 10), 5, true),
            BlockModel.CUBE_ALL,
            LootInfo.item(ModItems.COAL_INFERNAL, 1, 3),  // адский уголь
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_nether_coal");

    public static final RegistryObject<Block> ORE_COLTAN = registerBlock("ore_coltan",
            () -> new BlockOre(BlockOre.createOreProperties(MapColor.STONE, 15.0F, 10.0F).sound(SoundType.STONE), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.item(ModItems.FRAGMENT_COLTAN, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_coltan");

    public static final RegistryObject<Block> BRICK_JUNGLE_OOZE = registerBlock("brick_jungle_ooze",
            () -> new BlockOre(BlockOre.createOreProperties(MapColor.STONE, 15.0F, 10.0F).sound(SoundType.STONE), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_coltan");

    public static final RegistryObject<Block> BRICK_JUNGLE_MYSTIC = registerBlock("brick_jungle_mystic",
            () -> new BlockOre(BlockOre.createOreProperties(MapColor.STONE, 15.0F, 10.0F).sound(SoundType.STONE), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_coltan");

    public static final RegistryObject<Block> ORE_NETHER_COBALT = registerBlock("ore_nether_cobalt",
            () -> new BlockOre(BlockOre.createOreProperties(MapColor.NETHER, 0.4F, 10.0F).sound(SoundType.NETHER_GOLD_ORE), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.item(ModItems.RAW_COBALT, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),  // кобальт требует алмазную кирку
            "ore_nether_cobalt");

    public static final RegistryObject<Block> BLOCK_METEOR_MOLTEN = registerBlock("block_meteor_molten",
            () -> new BlockOre(BlockOre.createOreProperties(MapColor.COLOR_GRAY, 15.0F, 360.0F).sound(SoundType.STONE).lightLevel(state -> 12).randomTicks(), 0.0F).noFortune(),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_meteor_molten");

    public static final RegistryObject<Block> ORE_FLUORITE = registerBlock("ore_fluorite",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.FLUORITE, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_fluorite", "stone");

    public static final RegistryObject<Block> ORE_FLUORITE_DEEPSLATE = registerBlock("ore_fluorite_deepslate",
            () -> new Block(ModBlockProperties.DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.FLUORITE, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_fluorite", "deepslate");

    public static final RegistryObject<Block> ORE_NITER = registerBlock("ore_niter",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.NITER, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_niter", "stone");

    public static final RegistryObject<Block> ORE_NITER_DEEPSLATE = registerBlock("ore_niter_deepslate",
            () -> new Block(ModBlockProperties.DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.NITER, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_niter", "deepslate");

    public static final RegistryObject<Block> ORE_TUNGSTEN = registerBlock("ore_tungsten",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_TUNGSTEN, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_tungsten", "stone");

    public static final RegistryObject<Block> ORE_TUNGSTEN_DEEPSLATE = registerBlock("ore_tungsten_deepslate",
            () -> new Block(ModBlockProperties.DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_TUNGSTEN, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_tungsten", "deepslate");

    public static final RegistryObject<Block> ORE_LEAD = registerBlock("ore_lead",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_LEAD, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_lead", "stone");

    public static final RegistryObject<Block> ORE_LEAD_DEEPSLATE = registerBlock("ore_lead_deepslate",
            () -> new Block(ModBlockProperties.DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_LEAD, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_lead", "deepslate");

    public static final RegistryObject<Block> ORE_LIGNITE = registerBlock("ore_lignite",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.LIGNITE, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_lignite", "stone");

    public static final RegistryObject<Block> ORE_LIGNITE_DEEPSLATE = registerBlock("ore_lignite_deepslate",
            () -> new Block(ModBlockProperties.DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.LIGNITE, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_lignite", "deepslate");

    public static final RegistryObject<Block> ORE_BERYLLIUM = registerBlock("ore_beryllium",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_BERYLLIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_beryllium", "stone");

    public static final RegistryObject<Block> ORE_BERYLLIUM_DEEPSLATE = registerBlock("ore_beryllium_deepslate",
            () -> new Block(ModBlockProperties.DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_BERYLLIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_beryllium", "deepslate");

    public static final RegistryObject<Block> ORE_RARE = registerBlock("ore_rare",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RARE_EARTH_CHUNK, 1, 2),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_rare", "stone");

    public static final RegistryObject<Block> ORE_RARE_DEEPSLATE = registerBlock("ore_rare_deepslate",
            () -> new Block(ModBlockProperties.DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RARE_EARTH_CHUNK, 1, 2),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_rare", "deepslate");

    public static final RegistryObject<Block> ORE_CINNABAR = registerBlock("ore_cinnabar",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.CINNABAR, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_cinnabar", "stone");

    public static final RegistryObject<Block> ORE_CINNABAR_DEEPSLATE = registerBlock("ore_cinnabar_deepslate",
            () -> new Block(ModBlockProperties.DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.CINNABAR, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_cinnabar", "deepslate");

    public static final RegistryObject<Block> ORE_COBALT = registerBlock("ore_cobalt",
            () -> new Block(ModBlockProperties.HARD_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_COBALT, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_cobalt", "stone");

    public static final RegistryObject<Block> ORE_COBALT_DEEPSLATE = registerBlock("ore_cobalt_deepslate",
            () -> new Block(ModBlockProperties.HARD_DEEPSLATE_ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_COBALT, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_cobalt", "deepslate");

    public static final RegistryObject<Block> ORE_URANIUM = registerBlock("ore_uranium",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 5F, 10.0F, true), 5, true),
            BlockModel.ORE,
            LootInfo.itemSilk(ModItems.RAW_URANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_uranium", "stone");

    public static final RegistryObject<Block> ORE_URANIUM_DEEPSLATE = registerBlock("ore_uranium_deepslate",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 5F, 10.0F, true), 5, true),
            BlockModel.ORE,
            LootInfo.itemSilk(ModItems.RAW_URANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_uranium", "deepslate");

    public static final RegistryObject<Block> ORE_NETHER_PLUTONIUM = registerBlock("ore_plutonium",
            () -> new BlockOre(BlockOre.createProperties(MapColor.NETHER, 0.4F, 10F)),
            BlockModel.ORE,
            LootInfo.itemSilk(ModItems.RAW_PLUTONIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_plutonium", "netherrack");

    public static final RegistryObject<Block> ORE_NETHER_TUNGSTEN = registerBlock("ore_nether_tungsten",
            () -> new BlockOre(BlockOre.createProperties(MapColor.NETHER, 0.4F, 10F)),
            BlockModel.ORE,
            LootInfo.itemSilk(ModItems.RAW_TUNGSTEN, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_tungsten", "netherrack");

    public static final RegistryObject<Block> ORE_NETHER_SMOLDERING = registerBlock("ore_nether_smoldering",
            () -> new BlockSmolder(BlockSmolder.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.item(ModItems.POWDER_RED_PHOSPHORUS, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_nether_smoldering");

    public static final RegistryObject<Block> ORE_THORIUM = registerBlock("ore_thorium",
            () -> new BlockOre(BlockOre.createProperties(MapColor.STONE, 5.0F, 10F)),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_THORIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_thorium", "stone");

    public static final RegistryObject<Block> ORE_THORIUM_DEEPSLATE = registerBlock("ore_thorium_deepslate",
            () -> new BlockOre(BlockOre.createProperties(MapColor.STONE, 5.0F, 10F)),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_THORIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_thorium", "deepslate");

    public static final RegistryObject<Block> STONE_GNEISS = registerBlock("stone_gneiss",
            () -> new BlockGeneric(Block.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.5F, 10.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD));

    public static final RegistryObject<Block> WASTE_EARTH = registerBlock("waste_earth",
            () -> new WasteEarth(WasteEarth.wasteEarthProps()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "waste_earth_side", "waste_earth_top", "waste_earth_bottom");

    public static final RegistryObject<Block> WASTE_MYCELIUM = registerBlock("waste_mycelium",
            () -> new WasteEarth(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "waste_mycelium_side", "waste_mycelium_top", "waste_mycelium_bottom");

    public static final RegistryObject<Block> FROZEN_GRASS = registerBlock("frozen_grass",
            () -> new WasteEarth(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "frozen_grass_side", "frozen_grass_top", "frozen_grass_bottom");

    public static final RegistryObject<Block> BURNING_EARTH = registerBlock("burning_earth",
            () -> new WasteEarth(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "burning_grass_side", "burning_grass_top", "burning_grass_bottom");

    public static final RegistryObject<Block> IMPACT_DIRT = registerBlock("impact_dirt",
            () -> new BlockDirt(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.5F)
                    .sound(SoundType.GRAVEL)
                    .randomTicks()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "impact_dirt");

    public static final RegistryObject<Block> MUSH = registerBlock("mush",
            () -> new BlockMush(BlockMush.createProperties()),
            BlockModel.CROSS,
            LootInfo.self(),
            ToolInfo.none(),
            "mush");

    public static final RegistryObject<Block> WASTE_LEAVES = registerBlock("waste_leaves",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.none(),
            "waste_leaves");

    public static final RegistryObject<Block> STONE_CRACKED = registerBlock("stone_cracked",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(0.5F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "stone_cracked");

    public static final RegistryObject<Block> SAND_DIRTY = registerBlock("sand_dirty",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "sand_dirty");

    public static final RegistryObject<Block> SAND_DIRTY_RED = registerBlock("sand_dirty_red",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "sand_dirty_red");

    public static final RegistryObject<Block> ANVIL_IRON = registerBlock("machines/anvil_iron",
            () -> new NTMAnvil(NTMAnvil.TIER_IRON),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_LEAD = registerBlock("machines/anvil_lead",
            () -> new NTMAnvil(NTMAnvil.TIER_IRON),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_STEEL = registerBlock("machines/anvil_steel",
            () -> new NTMAnvil(NTMAnvil.TIER_STEEL),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_DESH = registerBlock("machines/anvil_desh",
            () -> new NTMAnvil(NTMAnvil.TIER_OIL),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_SATURNITE = registerBlock("machines/anvil_saturnite",
            () -> new NTMAnvil(NTMAnvil.TIER_NUCLEAR),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_FERROURANIUM = registerBlock("machines/anvil_ferrouranium",
            () -> new NTMAnvil(NTMAnvil.TIER_RBMK),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_BISMUTH_BRONZE = registerBlock("machines/anvil_bismuth_bronze",
            () -> new NTMAnvil(NTMAnvil.TIER_RBMK),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_ARSENIC_BRONZE = registerBlock("machines/anvil_arsenic_bronze",
            () -> new NTMAnvil(NTMAnvil.TIER_RBMK),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_SCHRABIDATE = registerBlock("machines/anvil_schrabidate",
            () -> new NTMAnvil(NTMAnvil.TIER_FUSION),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_DNT = registerBlock("machines/anvil_dnt",
            () -> new NTMAnvil(NTMAnvil.TIER_PARTICLE),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_OSMIRIDIUM = registerBlock("machines/anvil_osmiridium",
            () -> new NTMAnvil(NTMAnvil.TIER_GERALD),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> ANVIL_MURKY = registerBlock("machines/anvil_murky",
            () -> new NTMAnvil(1916169),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/anvil");

    public static final RegistryObject<Block> DECO_TITANIUM = registerBlock("deco/deco_titanium",
            BlockDecoCT::new,
            BlockModel.DECO_CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_titanium");

    public static final RegistryObject<Block> DECO_RED_COPPER = registerBlock("deco/deco_red_copper",
            BlockDecoCT::new,
            BlockModel.DECO_CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_red_copper");

    public static final RegistryObject<Block> DECO_TUNGSTEN = registerBlock("deco/deco_tungsten",
            BlockDecoCT::new,
            BlockModel.DECO_CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_tungsten");

    public static final RegistryObject<Block> DECO_ALUMINIUM = registerBlock("deco/deco_aluminium",
            BlockDecoCT::new,
            BlockModel.DECO_CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_aluminium");

    public static final RegistryObject<Block> DECO_STEEL = registerBlock("deco/deco_steel",
            BlockDecoCT::new,
            BlockModel.DECO_CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_steel");

    public static final RegistryObject<Block> DECO_LEAD = registerBlock("deco/deco_lead",
            BlockDecoCT::new,
            BlockModel.DECO_CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_lead");

    public static final RegistryObject<Block> DECO_BERYLLIUM = registerBlock("deco/deco_beryllium",
            BlockDecoCT::new,
            BlockModel.DECO_CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_beryllium");

    public static final RegistryObject<Block> DECO_STAINLESS = registerBlock("deco/deco_stainless",
            BlockDecoCT::new,
            BlockModel.DECO_CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_stainless");

    public static final RegistryObject<Block> DECO_RUSTY_STEEL = registerBlock("deco/deco_rusty_steel",
            BlockDecoCT::new,
            BlockModel.DECO_CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_rusty_steel");

    public static final RegistryObject<Block> BLOCK_STEEL = registerBlock("block_steel",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_steel");

    public static final RegistryObject<Block> BLOCK_DESH = registerBlock("block_desh",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_desh");

    public static final RegistryObject<Block> BLOCK_ALUMINIUM = registerBlock("block_aluminium",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_aluminium");

    public static final RegistryObject<Block> BLOCK_TITANIUM = registerBlock("block_titanium",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_titanium");

    public static final RegistryObject<Block> BLOCK_TUNGSTEN = registerBlock("block_tungsten",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_tungsten");

    public static final RegistryObject<Block> BLOCK_MAGNETIZED_TUNGSTEN = registerBlock("block_magnetized_tungsten",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_magnetized_tungsten");

    public static final RegistryObject<Block> BLOCK_LEAD = registerBlock("block_lead",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_lead");

    public static final RegistryObject<Block> BLOCK_BERYLLIUM = registerBlock("block_beryllium",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_beryllium");

    public static final RegistryObject<Block> BLOCK_BORON = registerBlock("block_boron",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_boron");

    public static final RegistryObject<Block> BLOCK_COBALT = registerBlock("block_cobalt",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_cobalt");

    public static final RegistryObject<Block> BLOCK_URANIUM = registerBlock("block_uranium",
            () -> new BlockHazard(BlockHazard.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_uranium");

    public static final RegistryObject<Block> BLOCK_U233 = registerBlock("block_u233",
            () -> new BlockHazard(BlockHazard.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_uranium");

    public static final RegistryObject<Block> BLOCK_U235 = registerBlock("block_u235",
            () -> new BlockHazard(BlockHazard.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_uranium");

    public static final RegistryObject<Block> BLOCK_U238 = registerBlock("block_u238",
            () -> new BlockHazard(BlockHazard.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_uranium");

    public static final RegistryObject<Block> BLOCK_PLUTONIUM = registerBlock("block_plutonium",
            () -> new BlockHazard(BlockHazard.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_plutonium");

    public static final RegistryObject<Block> BLOCK_THORIUM = registerBlock("block_thorium",
            () -> new BlockHazard(BlockHazard.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_thorium");

    public static final RegistryObject<Block> BLOCK_POLONIUM = registerBlock("block_polonium",
            () -> new BlockHotHazard(BlockHazard.createProperties()
                    .strength(5.0F, 50.0F)
                    .sound(SoundType.METAL)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_polonium");

    public static final RegistryObject<Block> BLOCK_TRINITITE = registerBlock("block_trinitite",
            () -> new BlockHazard(BlockHazard.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_trinitite");

    public static final RegistryObject<Block> BLOCK_STARMETAL = registerBlock("block_starmetal",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_starmetal");

    public static final RegistryObject<Block> STEEL_GRATE = registerBlock("deco/steel_grate",
            BlockSteelGrate::new,
            BlockModel.GRATE,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/steel_grate");

    public static final RegistryObject<Block> STEEL_GRATE_WIDE = registerBlock("deco/steel_grate_wide",
            BlockSteelGrateWide::new,
            BlockModel.GRATE,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/steel_grate_wide");

    public static final RegistryObject<Block> STEEL_BEAM = registerBlock("deco/steel_beam",
            BlockSteelBeam::new,
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/steel_beam");

    public static final RegistryObject<Block> STEEL_SCAFFOLD_STEEL = registerBlock("deco/steel_scaffold_steel",
            () -> new BlockSteelScaffold(BlockSteelScaffold.ScaffoldType.STEEL),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/steel_scaffold");

    public static final RegistryObject<Block> STEEL_SCAFFOLD_RED = registerBlock("deco/steel_scaffold_red",
            () -> new BlockSteelScaffold(BlockSteelScaffold.ScaffoldType.RED),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/steel_scaffold");

    public static final RegistryObject<Block> STEEL_SCAFFOLD_WHITE = registerBlock("deco/steel_scaffold_white",
            () -> new BlockSteelScaffold(BlockSteelScaffold.ScaffoldType.WHITE),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/steel_scaffold");

    public static final RegistryObject<Block> STEEL_SCAFFOLD_YELLOW = registerBlock("deco/steel_scaffold_yellow",
            () -> new BlockSteelScaffold(BlockSteelScaffold.ScaffoldType.YELLOW),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/steel_scaffold");

    public static final RegistryObject<Block> FILING_CABINET = registerBlock("storage/filing_cabinet",
            BlockFilingCabinet::new,
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/filing_cabinet");

    public static final RegistryObject<Block> FILING_CABINET_STEEL = registerBlock("storage/filing_cabinet_steel",
            BlockFilingCabinetSteel::new,
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/filing_cabinet");

    public static final RegistryObject<Block> PA_BEAMLINE = registerBlock("machines/pa_beamline",
            () -> new com.hbm.blocks.machine.albion.BlockParticleAccelerator(BlockDummyable.createProperties().noLootTable(),
                    com.hbm.blocks.machine.albion.BlockParticleAccelerator.Module.BEAMLINE),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/pa_beamline");

    public static final RegistryObject<Block> PA_SOURCE = registerBlock("machines/pa_source",
            () -> new com.hbm.blocks.machine.albion.BlockParticleAccelerator(BlockDummyable.createProperties().noLootTable(),
                    com.hbm.blocks.machine.albion.BlockParticleAccelerator.Module.SOURCE),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/pa_source");

    public static final RegistryObject<Block> FUSION_KLYSTRON_CREATIVE = registerBlock("machines/fusion_klystron_creative",
            () -> new com.hbm.blocks.machine.fusion.MachineFusionKlystronCreative(BlockDummyable.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radgen");

    public static final RegistryObject<Block> FUSION_COUPLER = registerBlock("machines/fusion_coupler",
            () -> new com.hbm.blocks.machine.fusion.MachineFusionCoupler(BlockDummyable.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radgen");

    public static final RegistryObject<Block> FUSION_COLLECTOR = registerBlock("machines/fusion_collector",
            () -> new com.hbm.blocks.machine.fusion.MachineFusionCollector(BlockDummyable.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radgen");

    public static final RegistryObject<Block> FUSION_BOILER = registerBlock("machines/fusion_boiler",
            () -> new com.hbm.blocks.machine.fusion.MachineFusionBoiler(BlockDummyable.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radgen");

    public static final RegistryObject<Block> FUSION_PLASMA_FORGE = registerBlock("machines/fusion_plasma_forge",
            () -> new com.hbm.blocks.machine.fusion.MachineFusionPlasmaForge(BlockDummyable.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radgen");

    public static final RegistryObject<Block> FUSION_BREEDER = registerBlock("machines/fusion_breeder",
            () -> new com.hbm.blocks.machine.fusion.MachineFusionBreeder(BlockDummyable.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radgen");

    public static final RegistryObject<Block> FUSION_MHDT = registerBlock("machines/fusion_mhdt",
            () -> new com.hbm.blocks.machine.fusion.MachineFusionMHDT(BlockDummyable.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radgen");

    public static final RegistryObject<Block> FUSION_KLYSTRON = registerBlock("machines/fusion_klystron",
            () -> new com.hbm.blocks.machine.fusion.MachineFusionKlystron(BlockDummyable.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radgen");

    public static final RegistryObject<Block> FUSION_TORUS = registerBlock("machines/fusion_torus",
            () -> new com.hbm.blocks.machine.fusion.MachineFusionTorus(BlockDummyable.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radgen");

    public static final RegistryObject<Block> PA_RFC = registerBlock("machines/pa_rfc",
            () -> new com.hbm.blocks.machine.albion.BlockParticleAccelerator(BlockDummyable.createProperties().noLootTable(),
                    com.hbm.blocks.machine.albion.BlockParticleAccelerator.Module.RFC),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/pa_rfc");

    public static final RegistryObject<Block> PA_QUADRUPOLE = registerBlock("machines/pa_quadrupole",
            () -> new com.hbm.blocks.machine.albion.BlockParticleAccelerator(BlockDummyable.createProperties().noLootTable(),
                    com.hbm.blocks.machine.albion.BlockParticleAccelerator.Module.QUADRUPOLE),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/pa_quadrupole");

    public static final RegistryObject<Block> PA_DIPOLE = registerBlock("machines/pa_dipole",
            () -> new com.hbm.blocks.machine.albion.BlockParticleAccelerator(BlockDummyable.createProperties().noLootTable(),
                    com.hbm.blocks.machine.albion.BlockParticleAccelerator.Module.DIPOLE),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/pa_dipole");

    public static final RegistryObject<Block> PA_DETECTOR = registerBlock("machines/pa_detector",
            () -> new com.hbm.blocks.machine.albion.BlockParticleAccelerator(BlockDummyable.createProperties().noLootTable(),
                    com.hbm.blocks.machine.albion.BlockParticleAccelerator.Module.DETECTOR),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/pa_detector");

    public static final RegistryObject<Block> MACHINE_CYCLOTRON = registerBlock("machines/machine_cyclotron",
            () -> new MachineCyclotron(MachineCyclotron.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_cyclotron");

    public static final RegistryObject<Block> MACHINE_EPRESS = registerBlock("machines/machine_epress",
            () -> new MachineEPress(MachineEPress.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_epress");

    public static final RegistryObject<Block> MACHINE_PRESS = registerBlock("machines/press",
            () -> new MachinePress(MachinePress.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/press");

    public static final RegistryObject<Block> MACHINE_BLAST_FURNACE = registerBlock("machines/machine_blast_furnace",
            () -> new MachineBlastFurnace(MachineBlastFurnace.createProperties()),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_blast_furnace");

    public static final RegistryObject<Block> MACHINE_FLUIDTANK = registerBlock("storage/fluid_tank",
            () -> new MachineFluidTank(MachineFluidTank.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/fluid_tank");

    public static final RegistryObject<Block> MACHINE_STIRLING = registerBlock("machines/machine_stirling",
            () -> new MachineStirling(MachineStirling.createProperties().noLootTable(), MachineStirling.StirlingType.NORMAL),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/stirling");

    public static final RegistryObject<Block> MACHINE_STIRLING_STEEL = registerBlock("machines/machine_stirling_steel",
            () -> new MachineStirling(MachineStirling.createProperties().noLootTable(), MachineStirling.StirlingType.STEEL),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/stirling");

    public static final RegistryObject<Block> MACHINE_STIRLING_CREATIVE = registerBlock("machines/machine_stirling_creative",
            () -> new MachineStirling(MachineStirling.createProperties().noLootTable(), MachineStirling.StirlingType.CREATIVE),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/stirling");

    public static final RegistryObject<Block> MACHINE_STEAM_ENGINE = registerBlock("machines/machine_steam_engine",
            () -> new MachineSteamEngine(MachineSteamEngine.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_steam_engine");

    public static final RegistryObject<Block> MACHINE_INDUSTRIAL_TURBINE = registerBlock("machines/machine_industrial_turbine",
            () -> new MachineIndustrialTurbine(MachineIndustrialTurbine.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_industrial_turbine");

    public static final RegistryObject<Block> MACHINE_TURBOFAN = registerBlock("machines/machine_turbofan",
            () -> new MachineTurbofan(MachineTurbofan.createProperties()), BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "turbofan");

    public static final RegistryObject<Block> MACHINE_STRAND_CASTER = registerBlock("machines/machine_strand_caster",
            () -> new MachineStrandCaster(MachineStrandCaster.createProperties().noLootTable()), BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "strand_caster");

    public static final RegistryObject<Block> MACHINE_RADGEN = registerBlock("machines/machine_radgen",
            () -> new MachineRadGen(MachineRadGen.createProperties()), BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radgen");

    public static final RegistryObject<Block> MACHINE_FORCEFIELD = registerBlock("machines/machine_forcefield",
            () -> new com.hbm.blocks.machine.MachineForceField(com.hbm.blocks.machine.MachineForceField.createProperties()), BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/machine_forcefield_base", "machines/machine_forcefield_base");

    public static final RegistryObject<Block> MACHINE_RADAR_LARGE = registerBlock("machines/machine_radar_large",
            () -> new MachineRadarLarge(MachineRadarLarge.createProperties()), BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "radar_large");

    public static final RegistryObject<Block> MACHINE_SATLINK = registerBlock("machines/machine_satlink",
            () -> new com.hbm.blocks.machine.MachineSatLink(com.hbm.blocks.machine.MachineSatLink.createProperties()), BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "satlink");

    public static final RegistryObject<Block> MACHINE_LARGE_TURBINE = registerBlock("machines/machine_large_turbine",
            () -> new MachineLargeTurbine(MachineSteamEngine.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_large_turbine");

    public static final RegistryObject<Block> MACHINE_CHUNGUS = registerBlock("machines/machine_chungus",
            () -> new MachineChungus(MachineSteamEngine.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_chungus");

    public static final RegistryObject<Block> MACHINE_TURBINEGAS = registerBlock("machines/machine_turbinegas",
            () -> new MachineTurbineGas(MachineSteamEngine.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_turbinegas");

    public static final RegistryObject<Block> MACHINE_SOLDERING_STATION = registerBlock("machines/machine_soldering_station",
            () -> new MachineSolderingStation(MachineSolderingStation.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_soldering_station");

    public static final RegistryObject<Block> MACHINE_ARC_WELDER = registerBlock("machines/machine_arc_welder",
            () -> new MachineArcWelder(BlockDummyable.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_arc_welder");

    public static final RegistryObject<Block> MACHINE_PRECASS = registerBlock("machines/machine_precass",
            () -> new com.hbm.blocks.machine.MachinePrecAss(com.hbm.blocks.machine.MachinePrecAss.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_assembly_machine");

    public static final RegistryObject<Block> MACHINE_ASSEMBLY_MACHINE = registerBlock("machines/machine_assembly_machine",
            () -> new MachineAssemblyMachine(MachineAssemblyMachine.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_assembly_machine");

    public static final RegistryObject<Block> MACHINE_ASSEMBLY_FACTORY = registerBlock("machines/machine_assembly_factory",
            () -> new MachineAssemblyFactory(MachineAssemblyFactory.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_assembly_factory");

    public static final RegistryObject<Block> MACHINE_CHEMICAL_FACTORY = registerBlock("machines/machine_chemical_factory",
            () -> new MachineChemicalFactory(MachineChemicalFactory.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_chemical_factory");

    public static final RegistryObject<Block> MACHINE_CHEMICAL_PLANT = registerBlock("machines/machine_chemical_plant",
            () -> new MachineChemicalPlant(MachineChemicalPlant.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_chemical_plant");

    public static final RegistryObject<Block> MACHINE_ORE_SLOPPER = registerBlock("machines/machine_ore_slopper",
            () -> new com.hbm.blocks.machine.MachineOreSlopper(com.hbm.blocks.machine.MachineOreSlopper.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/machine_ore_slopper");

    public static final RegistryObject<Block> MACHINE_CRYSTALLIZER = registerBlock("machines/machine_crystallizer",
            () -> new MachineCrystallizer(MachineCrystallizer.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_crystallizer");

    public static final RegistryObject<Block> PIPE_ANCHOR = registerBlock("pipe_anchor",
            () -> new FluidPipeAnchor(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).noOcclusion()),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "storage/fluid_duct");

    public static final RegistryObject<Block> PIPE_ANCHOR_EXHAUST = registerBlock("pipe_anchor_exhaust",
            () -> new FluidPipeAnchor(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).noOcclusion()),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "storage/fluid_duct");

    public static final RegistryObject<Block> PIPE_ANCHOR_PNEUMATIC = registerBlock("storage/pipe_anchor_pneumatic",
            () -> new com.hbm.blocks.network.pneumatic.PneumoPipeAnchor(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).noOcclusion()),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "storage/pneumatic_tube");

    public static final RegistryObject<Block> PNEUMATIC_STORAGE_ACCESS = registerBlock("storage/pneumatic_storage_access",
            () -> new com.hbm.blocks.network.pneumatic.PneumoAccessBlock(BlockBehaviour.Properties.of().strength(5.0F, 10.0F)),
            BlockModel.CUBE_FRONT_SIDE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/pneumatic_storage_access_front", "storage/pneumatic_storage_access", "storage/pneumatic_storage_access");

    public static final RegistryObject<Block> PNEUMATIC_STORAGE_IMPORTER = registerBlock("storage/pneumatic_storage_importer",
            () -> new com.hbm.blocks.network.pneumatic.PneumoDeviceBlock(BlockBehaviour.Properties.of().strength(5.0F, 10.0F),
                    com.hbm.blocks.network.pneumatic.PneumoDeviceBlock.Kind.IMPORTER),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "storage/pneumatic_storage_importer");

    public static final RegistryObject<Block> PNEUMATIC_STORAGE_EXPORTER = registerBlock("storage/pneumatic_storage_exporter",
            () -> new com.hbm.blocks.network.pneumatic.PneumoDeviceBlock(BlockBehaviour.Properties.of().strength(5.0F, 10.0F),
                    com.hbm.blocks.network.pneumatic.PneumoDeviceBlock.Kind.EXPORTER),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "storage/pneumatic_storage_exporter");

    public static final RegistryObject<Block> PNEUMATIC_STORAGE_MONO = registerBlock("storage/pneumatic_storage_mono",
            () -> new com.hbm.blocks.network.pneumatic.PneumoStorageBlock(BlockBehaviour.Properties.of().strength(5.0F, 10.0F), true),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "storage/pneumatic_storage_mono");

    public static final RegistryObject<Block> PNEUMATIC_STORAGE_CLUTTER = registerBlock("storage/pneumatic_storage_clutter",
            () -> new com.hbm.blocks.network.pneumatic.PneumoStorageBlock(BlockBehaviour.Properties.of().strength(5.0F, 10.0F), false),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "storage/pneumatic_storage_clutter");

    public static final RegistryObject<Block> PNEUMATIC_TUBE = registerBlock("storage/pneumatic_tube",
            () -> new com.hbm.blocks.network.pneumatic.PneumoTube(BlockBehaviour.Properties.of().strength(2.0F, 10.0F).noOcclusion()),
            BlockModel.PNEUMATIC_TUBE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "storage/pneumatic_tube");

    public static final RegistryObject<Block> PNEUMATIC_TUBE_PAINTABLE = registerBlock("storage/pneumatic_tube_paintable",
            () -> new com.hbm.blocks.network.pneumatic.PneumoTube(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).noOcclusion()),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "storage/pneumatic_tube_paintable");

    public static final RegistryObject<Block> FLUID_VALVE = registerBlock("fluid_valve",
            () -> new FluidValve(FluidValve.Control.MANUAL), BlockModel.NONE,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> FLUID_SWITCH = registerBlock("fluid_switch",
            () -> new FluidValve(FluidValve.Control.REDSTONE), BlockModel.NONE,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> FLUID_COUNTER_VALVE = registerBlock("fluid_counter_valve",
            () -> new FluidValve(FluidValve.Control.COUNTER), BlockModel.NONE,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> FLUID_DUCT = registerBlock("storage/fluid_duct",
            () -> new FluidDuctStandard(BlockBehaviour.Properties.of().strength(5.0F, 10.0F), FluidDuctStandard.FluidDuctType.FLUID_DUCT),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/fluid_duct");

    public static final RegistryObject<Block> FLUID_DUCT_SILVER = registerBlock("storage/fluid_duct_silver",
            () -> new FluidDuctStandard(BlockBehaviour.Properties.of().strength(5.0F, 10.0F), FluidDuctStandard.FluidDuctType.FLUID_DUCT_SILVER),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/fluid_duct");

    public static final RegistryObject<Block> FLUID_DUCT_COLORED = registerBlock("storage/fluid_duct_colored",
            () -> new FluidDuctStandard(BlockBehaviour.Properties.of().strength(5.0F, 10.0F), FluidDuctStandard.FluidDuctType.FLUID_DUCT_COLORED),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/fluid_duct");


    public static final RegistryObject<Block> FLUID_DUCT_BOX_SILVER = registerBlock("storage/fluid_duct_box_silver",
            () -> new FluidDuctBox(Block.Properties.of().strength(5.0F, 10.0F), FluidDuctBox.FluidDuctBoxMaterial.SILVER),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/fluid_duct_box_silver_end");

    public static final RegistryObject<Block> FLUID_DUCT_BOX_COPPER = registerBlock("storage/fluid_duct_box_copper",
            () -> new FluidDuctBox(Block.Properties.of().strength(5.0F, 10.0F), FluidDuctBox.FluidDuctBoxMaterial.COPPER),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/fluid_duct_box_copper_end");

    public static final RegistryObject<Block> FLUID_DUCT_BOX_WHITE = registerBlock("storage/fluid_duct_box_white",
            () -> new FluidDuctBox(Block.Properties.of().strength(5.0F, 10.0F), FluidDuctBox.FluidDuctBoxMaterial.WHITE),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/fluid_duct_box_white_end");

    public static final RegistryObject<Block> FLUID_DUCT_EXHAUST = registerBlock("storage/fluid_duct_exhaust",
            () -> new FluidDuctExhaust(Block.Properties.of().strength(5.0F, 10.0F), FluidDuctExhaust.FluidDuctBoxMaterial.WHITE),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/fluid_duct_exhaust_end");

    public static final RegistryObject<Block> FLUID_DUCT_GAUGE = registerBlock("fluid_duct_gauge",
            () -> new FluidDuctGauge(FluidDuctGauge.createProperties()),
            BlockModel.CUBE_FRONT_SIDE,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "fluid_duct_gauge_front", "fluid_duct_gauge_side", "fluid_duct_gauge_side");

    public static final RegistryObject<Block> BARREL_PLASTIC = registerBlock("storage/barrel_plastic",
            () -> new BlockBarrel(
                    BlockBarrel.createProperties(MapColor.METAL, SoundType.STONE),
                    12000,
                    BlockBarrel.BarrelType.PLASTIC
            ),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> BARREL_CORRODED = registerBlock("storage/barrel_corroded",
            () -> new BlockBarrel(
                    BlockBarrel.createProperties(MapColor.METAL, SoundType.METAL),
                    6000,
                    BlockBarrel.BarrelType.CORRODED
            ),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> BARREL_STEEL = registerBlock("storage/barrel_steel",
            () -> new BlockBarrel(
                    BlockBarrel.createProperties(MapColor.METAL, SoundType.METAL),
                    16000,
                    BlockBarrel.BarrelType.STEEL
            ),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> BARREL_TCALLOY = registerBlock("storage/barrel_tcalloy",
            () -> new BlockBarrel(
                    BlockBarrel.createProperties(MapColor.METAL, SoundType.METAL),
                    24000,
                    BlockBarrel.BarrelType.TCALLOY
            ),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> BARREL_ANTIMATTER = registerBlock("storage/barrel_antimatter",
            () -> new BlockBarrel(
                    BlockBarrel.createProperties(MapColor.METAL, SoundType.METAL),
                    16000,
                    BlockBarrel.BarrelType.ANTIMATTER
            ),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> CRATE_SUPPLIES = registerBlock("block_supply_crate",
            () -> new BlockSupplyCrate(EntityC130.C130PayloadType.SUPPLIES),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "conserve_crate");

    public static final RegistryObject<Block> CRATE_WEAPONS = registerBlock("block_weapon_crate",
            () -> new BlockSupplyCrate(EntityC130.C130PayloadType.WEAPONS),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "conserve_crate");

    public static final RegistryObject<Block> MACHINE_DIESEL = registerBlock("machines/machine_diesel",
            () -> new MachineDiesel(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_diesel");

    public static final RegistryObject<Block> TAINT = registerBlock("taint",
            () -> new BlockTaint(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "taint");

    public static final RegistryObject<Block> WASTE_LOG = registerBlock("waste_log",
            () -> new WasteLog(WasteLog.createPropertiesWasteLog(),
                    ResLocation(RefStrings.MODID, "block/waste_log_top"),
                    ResLocation(RefStrings.MODID, "block/waste_log_side")),
            BlockModel.PILLAR,
            LootInfo.self(),
            ToolInfo.axe(ToolInfo.ToolLevel.IRON),
            "waste_log_side", "waste_log_top");

    public static final RegistryObject<Block> WASTE_PLANKS = registerBlock("waste_planks",
            () -> new BlockOre(BlockOre.createProperties(MapColor.WOOD, 0.5F, 2.5F)
                    .sound(SoundType.WOOD)
                    .requiresCorrectToolForDrops(), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.axe(ToolInfo.ToolLevel.IRON),
            "waste_planks");

    public static final RegistryObject<Block> GLYPHID_BASE = registerBlock("glyphid_base",
            () -> new BlockGlyphid(BlockGlyphid.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            ToolInfo.none(),
            "glyphid_base");

    public static final RegistryObject<Block> GLYPHID_SPAWNER = registerBlock("glyphid_spawner",
            () -> new BlockGlyphidSpawner(BlockGlyphidSpawner.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            ToolInfo.none(),
            "glyphid_eggs");

    public static final RegistryObject<Block> ORE_NETHER_URANIUM = registerBlock("ore_nether_uranium",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.NETHER, 0.4F, 10.0F, true), 5, true),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_URANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_nether_uranium", "netherrack");

    public static final RegistryObject<Block> ORE_NETHER_SCHRABIDIUM = registerBlock("ore_nether_schrabidium",
            () -> new BlockGeneric(BlockGeneric.createOreProperties(MapColor.NETHER, 15.0F, 600.0F).sound(SoundType.STONE)),
            BlockModel.ORE,
            LootInfo.itemSilk(ModItems.RAW_SCHRABIDIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_nether_schrabidium", "netherrack");

    public static final RegistryObject<Block> ORE_NETHER_SULFUR = registerBlock("ore_nether_sulfur",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NETHER)
                    .strength(0.4F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 0.0F),
            BlockModel.ORE,
            LootInfo.item(ModItems.SULFUR, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_nether_sulfur", "netherrack");

    public static final RegistryObject<Block> ORE_SELLAFIELD_DIAMOND = registerBlock("ore_sellafield_diamond",
            () -> new BlockSellafieldOre(BlockSellafieldOre.createProperties()),
            BlockModel.ORE,
            LootInfo.item(ModItems.ORE_SELLAFIELD_DIAMOND, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_overlay_diamond", "sellafield_base");

    public static final RegistryObject<Block> ORE_SELLAFIELD_EMERALD = registerBlock("ore_sellafield_emerald",
            () -> new BlockSellafieldOre(BlockSellafieldOre.createProperties()),
            BlockModel.ORE,
            LootInfo.item(ModItems.ORE_SELLAFIELD_EMERALD, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_overlay_emerald", "sellafield_base");

    public static final RegistryObject<Block> ORE_SELLAFIELD_SCHRABIDIUM = registerBlock("ore_sellafield_schrabidium",
            () -> new BlockSellafieldOre(BlockSellafieldOre.createProperties()),
            BlockModel.ORE,
            LootInfo.itemSilk(ModItems.RAW_SCHRABIDIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_overlay_schrabidium", "sellafield_base");

    public static final RegistryObject<Block> ORE_SELLAFIELD_RADGEM = registerBlock("ore_sellafield_radgem",
            () -> new BlockSellafieldOre(BlockSellafieldOre.createProperties()),
            BlockModel.ORE,
            LootInfo.item(ModItems.ORE_SELLAFIELD_RADGEM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_overlay_radgem", "sellafield_base");

    public static final RegistryObject<Block> ORE_NETHER_URANIUM_SCORCHED = registerBlock("ore_nether_uranium_scorched",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.NETHER, 0.4F, 10F, true), 5, true),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_URANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_nether_uranium_scorched", "netherrack");

    public static final RegistryObject<Block> ORE_SELLAFIELD_URANIUM_SCORCHED = registerBlock("ore_sellafield_uranium_scorched",
            () -> new BlockSellafieldOre(BlockSellafieldOre.createProperties()),
            BlockModel.ORE,
            LootInfo.item(ModItems.RAW_URANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_overlay_uranium_scorched", "sellafield_base");

    public static final RegistryObject<Block> ORE_BEDROCK = registerBlock("ore_bedrock",
            () -> new BlockBedrockOreTE(BlockBedrockOreTE.createProperties()),
            BlockModel.BEDROCK_ORE,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.NONE),
            "minecraft:block/bedrock", "ore_random_");

    public static final RegistryObject<Block> ORE_BEDROCK_OIL = registerBlock("ore_bedrock_oil",
            () -> new BlockGeneric(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(-1.0F, 3600000.0F)
                    .pushReaction(PushReaction.BLOCK)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_bedrock_oil");

    public static final RegistryObject<Block> ORE_GNEISS_IRON = registerBlock("ore_gneiss_iron",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.5F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.item(() -> Items.RAW_IRON, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_gneiss_iron");

    public static final RegistryObject<Block> ORE_GNEISS_GOLD = registerBlock("ore_gneiss_gold",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.5F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.item(() -> Items.RAW_GOLD, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_gneiss_gold");

    public static final RegistryObject<Block> ORE_GNEISS_COPPER = registerBlock("ore_gneiss_copper",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.5F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.item(() -> Items.RAW_COPPER, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_gneiss_copper");

    public static final RegistryObject<Block> ORE_GNEISS_LITHIUM = registerBlock("ore_gneiss_lithium",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.5F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.item(ModItems.LITHIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_gneiss_lithium");

    public static final RegistryObject<Block> ORE_GNEISS_URANIUM = registerBlock("ore_gneiss_uranium",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1.5F, 10F, true), 5, true),
            BlockModel.CUBE_ALL,
            LootInfo.item(ModItems.RAW_URANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_gneiss_uranium");

    public static final RegistryObject<Block> ORE_GNEISS_ASBESTOS = registerBlock("ore_gneiss_asbestos",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1.5F, 10.0F, true), 5, true),
            BlockModel.ORE,
            LootInfo.item(ModItems.POWDER_ASBESTOS, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ore_gneiss_asbestos");

    public static final RegistryObject<Block> ORE_GNEISS_RARE = registerBlock("ore_gneiss_rare",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.5F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 0.0F),
            BlockModel.ORE,
            LootInfo.item(ModItems.RARE_EARTH_CHUNK, 1, 2),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_gneiss_rare", "stone");

    public static final RegistryObject<Block> ORE_GNEISS_SCHRABIDIUM = registerBlock("ore_gneiss_schrabidium",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.5F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 0.0F),
            BlockModel.ORE,
            LootInfo.itemSilk(ModItems.RAW_SCHRABIDIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_schrabidium", "stone");

    public static final RegistryObject<Block> ORE_GNEISS_URANIUM_SCORCHED = registerBlock("ore_gneiss_uranium_scorched",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 1.5F, 10F, true), 5, true),
            BlockModel.CUBE_ALL,
            LootInfo.item(ModItems.RAW_URANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_gneiss_uranium_scorched");

    public static final RegistryObject<Block> ORE_GNEISS_GAS = registerBlock("ore_gneiss_gas",
            () -> new BlockOre(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_gneiss_gas");

    public static final RegistryObject<Block> ORE_NETHER_FIRE = registerBlock("ore_nether_fire",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NETHER)
                    .strength(0.4F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 0.0F),
            BlockModel.ORE,
            LootInfo.item(ModItems.POWDER_RED_PHOSPHORUS, 1, 3),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_nether_fire", "netherrack");

    public static final RegistryObject<Block> BLOCK_METEOR_COBBLE = registerBlock("block_meteor_cobble",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 360.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 0.0F).noFortune(),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_meteor_cobble");

    public static final RegistryObject<Block> BLOCK_METEOR_BROKEN = registerBlock("block_meteor_broken",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 360.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 0.0F).noFortune(),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_meteor_broken");

    public static final RegistryObject<Block> WASTE_TRINITITE = registerBlock("waste_trinitite",
            () -> new BlockOre(BlockOre.createRadioactiveProperties(MapColor.COLOR_GREEN, 0.5F, 2.5F)
                    .sound(SoundType.SAND), 0.0F).noFortune(),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "waste_trinitite");

    public static final RegistryObject<Block> WASTE_TRINITITE_RED = registerBlock("waste_trinitite_red",
            () -> new BlockOre(BlockOre.createRadioactiveProperties(MapColor.COLOR_RED, 0.5F, 2.5F)
                    .sound(SoundType.SAND), 0.0F).noFortune(),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "waste_trinitite_red");

    public static final RegistryObject<Block> FALLOUT = registerBlock("fallout",
            () -> new BlockFallout(BlockFallout.createProperties()),
            BlockModel.LAYERED, LootInfo.self(), ToolInfo.shovel(ToolInfo.ToolLevel.STONE), "fallout");

    public static final RegistryObject<Block> VOLCANO_CORE = registerBlock("volcano_core",
            () -> new BlockVolcano(BlockVolcano.createProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "volcano_core");

    public static final RegistryObject<Block> VOLCANO_RAD_CORE = registerBlock("volcano_rad_core",
            () -> new BlockVolcano(BlockVolcano.createProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "volcano_rad_core");

    public static final RegistryObject<Block> STATUE_ELB_F = registerBlock("deco/statue_elb_f",
            () -> new DecoBlockAlt(DecoBlockAlt.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/statue_elb_f");

    public static final RegistryObject<Block> PLASMA = registerBlock("plasma",
            () -> new BlockPlasma(BlockPlasma.createProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "plasma");

    public static final RegistryObject<Block> RADIOREC = registerBlock("radiorec",
            () -> new RadioRec(RadioRec.createProperties()),
            BlockModel.MODEL_ITEM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "radiorec");

    public static final RegistryObject<Block> RADIOBOX = registerBlock("radiobox",
            () -> new BlockRadiobox(BlockRadiobox.createProperties()),
            BlockModel.MODEL_ITEM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "radiobox");

    public static final RegistryObject<Block> BROADCASTER_PC = registerBlock("broadcaster_pc",
            () -> new PinkCloudBroadcaster(PinkCloudBroadcaster.createProperties()),
            BlockModel.MODEL_ITEM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "broadcaster_pc");

    public static final RegistryObject<Block> FROZEN_DIRT = registerBlock("frozen_dirt",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.5F, 2.5F)
                    .sound(SoundType.GLASS)
                    .requiresCorrectToolForDrops(), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "frozen_dirt");

    public static final RegistryObject<Block> FROZEN_LOG = registerBlock("frozen_log",
            () -> new WasteLog(WasteLog.createPropertiesWasteLog(),
                    ResLocation(RefStrings.MODID, "block/frozen_log_top"),
                    ResLocation(RefStrings.MODID, "block/frozen_log")),
            BlockModel.PILLAR,
            LootInfo.self(),
            ToolInfo.axe(ToolInfo.ToolLevel.IRON),
            "frozen_log_side", "frozen_log_top");

    public static final RegistryObject<Block> FROZEN_PLANKS = registerBlock("frozen_planks",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(0.5F, 2.5F)
                    .sound(SoundType.GLASS)
                    .requiresCorrectToolForDrops(), 0.0F),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.axe(ToolInfo.ToolLevel.IRON),
            "frozen_planks");

    public static final RegistryObject<Block> GRAVEL_OBSIDIAN = registerBlock("gravel_obsidian",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(5.0F, 240.0F)
                    .sound(SoundType.GRAVEL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "gravel_obsidian");

    public static final RegistryObject<Block> GRAVEL_DIAMOND = registerBlock("gravel_diamond",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(5.0F, 240.0F)
                    .sound(SoundType.GRAVEL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "gravel_diamond");

    public static final RegistryObject<Block> MOON_TURF = registerBlock("moon_turf",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(5.0F, 240.0F)
                    .sound(SoundType.GRAVEL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "moon_turf");

    public static final RegistryObject<Block> GAS_RADON = registerBlock("gas_radon",
            () -> new BlockGasRadon(BlockGasRadon.createGasProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "gas_radon");

    public static final RegistryObject<Block> GAS_RADON_DENSE = registerBlock("gas_radon_dense",
            () -> new BlockGasRadonDense(BlockGasRadonDense.createGasProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "gas_radon_dense");

    public static final RegistryObject<Block> GAS_RADON_TOMB = registerBlock("gas_radon_tomb",
            () -> new BlockGasRadonTomb(BlockGasRadon.createGasProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "gas_radon_tomb");

    public static final RegistryObject<Block> GAS_MONOXIDE = registerBlock("gas_monoxide",
            () -> new BlockGasMonoxide(BlockGasBase.createGasProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "gas_monoxide");

    public static final RegistryObject<Block> GAS_COAL = registerBlock("gas_coal",
            () -> new BlockGasCoal(BlockGasBase.createGasProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "gas_coal");

    public static final RegistryObject<Block> GAS_ASBESTOS = registerBlock("gas_asbestos",
            () -> new BlockGasAsbestos(BlockGasAsbestos.createGasProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "gas_asbestos");

    public static final RegistryObject<Block> GAS_FLAMMABLE = registerBlock("gas_flammable",
            () -> new BlockGasFlammable(BlockGasBase.createGasProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "gas_flammable");

    public static final RegistryObject<Block> GAS_EXPLOSIVE = registerBlock("gas_explosive",
            () -> new BlockGasExplosive(BlockGasBase.createGasProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "gas_explosive");

    public static final RegistryObject<Block> GAS_MELTDOWN = registerBlock("gas_meltdown",
            () -> new BlockGasMeltdown(BlockGasMeltdown.createProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "gas_meltdown");

    public static final RegistryObject<Block> CHLORINE_GAS = registerBlock("chlorine_gas",
            () -> new BlockGasChlorine(BlockGasChlorine.createProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "chlorine_gas");

    public static final RegistryObject<Block> BRICK_CONCRETE = registerBlock("brick_concrete",
            () -> new BlockGeneric(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete");


    public static final RegistryObject<Block> REINFORCED_STONE = registerBlock("reinforced_stone",
            () -> new BlockGeneric(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 100.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_stone");

    public static final RegistryObject<Block> CONCRETE = registerBlock("concrete",
            () -> new BlockGeneric(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete");

    public static final RegistryObject<Block> CONCRETE_SMOOTH = registerBlock("concrete_smooth",
            () -> new BlockRadResistant(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_smooth");

    public static final RegistryObject<Block> BRICK_CONCRETE_BROKEN = registerBlock("brick_concrete_broken",
            () -> new BlockGeneric(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 45.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_broken");

    public static final RegistryObject<Block> BRICK_CONCRETE_CRACKED = registerBlock("brick_concrete_cracked",
            () -> new BlockGeneric(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_cracked");

    public static final RegistryObject<Block> BALEFIRE = registerBlock("balefire",
            () -> new Balefire(Balefire.createBalefireProperties()),
            BlockModel.CROSS,
            ToolInfo.none(),
            "balefire");

    public static final RegistryObject<Block> BRICK_LIGHT = registerBlock("brick_light",
            () -> new BlockGeneric(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(5.0F, 20.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_light");

    public static final RegistryObject<Block> BLOCK_SCRAP = registerBlock("block_scrap",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(2.5F, 5.0F)
                    .sound(SoundType.GRAVEL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "block_scrap");

    public static final RegistryObject<Block> BRICK_OBSIDIAN = registerBlock("brick_obsidian",
            () -> new BlockGeneric(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 120.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 0)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "brick_obsidian");

    public static final RegistryObject<Block> RED_CABLE_PAINTABLE = registerBlock("red_cable_paintable",
            () -> new com.hbm.blocks.network.PaintableCable(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F).noOcclusion().requiresCorrectToolForDrops()),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> RED_CABLE = registerBlock("red_cable",
            () -> new BlockCable(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cable_neo");

    public static final RegistryObject<Block> ORE_SCHRABIDIUM = registerBlock("ore_schrabidium",
            () -> new BlockOre(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 600.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)
                    .randomTicks(), 0.1F),
            BlockModel.ORE,
            LootInfo.itemSilk(ModItems.RAW_SCHRABIDIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ore_schrabidium", "stone");

    public static final RegistryObject<Block> ORE_URANIUM_SCORCHED = registerBlock("ore_uranium_scorched",
            () -> new BlockOutgas(BlockOutgas.createProperties(MapColor.STONE, 5.0F, 10.0F, true), 5, true),
            BlockModel.CUBE_ALL,
            LootInfo.item(ModItems.RAW_URANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_uranium_scorched");

    public static final RegistryObject<Block> BLOCK_ELECTRICAL_SCRAP = registerBlock("block_electrical_scrap",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.5F, 5.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_electrical_scrap");

    public static final RegistryObject<Block> FUSION_CONDUCTOR = registerBlock("fusion_conductor",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "fusion_conductor_side", "fusion_conductor_top");

    public static final RegistryObject<Block> FUSION_MOTOR = registerBlock("fusion_motor",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "fusion_motor_side", "fusion_motor_top");

    public static final RegistryObject<Block> FUSION_HEATER = registerBlock("fusion_heater",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "fusion_heater_side", "fusion_heater_top");

    public static final RegistryObject<Block> BLOCK_WASTE = registerBlock("block_waste",
            () -> new BlockNuclearWaste(BlockNuclearWaste.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_waste");

    public static final RegistryObject<Block> BLOCK_WASTE_PAINTED = registerBlock("block_waste_painted",
            () -> new BlockNuclearWaste(BlockNuclearWaste.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_waste_painted");

    public static final RegistryObject<Block> BLOCK_WASTE_VITRIFIED = registerBlock("block_waste_vitrified",
            () -> new BlockNuclearWaste(BlockNuclearWaste.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_waste_vitrified");

    public static final RegistryObject<Block> BLOCK_SCHRARANIUM = registerBlock("block_schraranium",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 250.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .makeBeaconable()
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.SCHRAB),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_schraranium");

    public static final RegistryObject<Block> BLOCK_SCHRABIDIUM = registerBlock("block_schrabidium",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 600.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .makeBeaconable()
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.SCHRAB),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_schrabidium");

    public static final RegistryObject<Block> BLOCK_SCHRABIDATE = registerBlock("block_schrabidate",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 600.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .makeBeaconable()
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.SCHRAB),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_schrabidate");

    public static final RegistryObject<Block> BLOCK_LANTHANIUM = registerBlock("block_lanthanium",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_lanthanium");

    public static final RegistryObject<Block> BLOCK_RA226 = registerBlock("block_ra226",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .makeBeaconable()
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_ra226");

    public static final RegistryObject<Block> BLOCK_ACTINIUM = registerBlock("block_actinium",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .makeBeaconable()
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.SCHRAB),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_actinium");

    public static final RegistryObject<Block> BLOCK_COLTAN = registerBlock("block_coltan",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_coltan");

    public static final RegistryObject<Block> BLOCK_SMORE = registerBlock("block_smore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_smore_side", "block_smore","block_smore");

    public static final RegistryObject<Block> BLOCK_SEMTEX = registerBlock("block_semtex",
            () -> new BlockPlasticExplosive(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_FRONT_SIDE,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_semtex_front", "block_semtex", "block_semtex");

    public static final RegistryObject<Block> BLOCK_C4 = registerBlock("block_c4",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_c4");

    public static final RegistryObject<Block> BLOCK_POLYMER = registerBlock("block_polymer",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_polymer");

    public static final RegistryObject<Block> BLOCK_BAKELITE = registerBlock("block_bakelite",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_bakelite");

    public static final RegistryObject<Block> BLOCK_RUBBER = registerBlock("block_rubber",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_rubber");

    public static final RegistryObject<Block> BLOCK_CADMIUM = registerBlock("block_cadmium",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_cadmium");

    public static final RegistryObject<Block> BLOCK_TCALLOY = registerBlock("block_tcalloy",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_tcalloy");

    public static final RegistryObject<Block> BLOCK_CDALLOY = registerBlock("block_cdalloy",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_cdalloy");

    // ==================== БЛОКИ ДЛЯ MINERAL SET ====================

    public static final RegistryObject<Block> BLOCK_NIOBIUM = registerBlock("block_niobium",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_niobium");

    public static final RegistryObject<Block> BLOCK_BISMUTH = registerBlock("block_bismuth",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_bismuth");

    public static final RegistryObject<Block> BLOCK_TANTALIUM = registerBlock("block_tantalium",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_tantalium");

    public static final RegistryObject<Block> BLOCK_ZIRCONIUM = registerBlock("block_zirconium",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_zirconium");

    public static final RegistryObject<Block> BLOCK_DINEUTRONIUM = registerBlock("block_dineutronium",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_dineutronium");

    public static final RegistryObject<Block> BLOCK_PU_MIX = registerBlock("block_pu_mix",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_pu_mix");

    public static final RegistryObject<Block> BLOCK_FLUORITE = registerBlock("block_fluorite",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_fluorite");

    public static final RegistryObject<Block> BLOCK_NITER = registerBlock("block_niter",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_niter");

    public static final RegistryObject<Block> BLOCK_RED_COPPER = registerBlock("block_red_copper",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_red_copper");

    public static final RegistryObject<Block> BLOCK_SULFUR = registerBlock("block_sulfur",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_sulfur");

    public static final RegistryObject<Block> BLOCK_EUPHEMIUM = registerBlock("block_euphemium",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.0F, 600.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .makeBeaconable()
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.SCHRAB),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_euphemium");

    public static final RegistryObject<Block> BLOCK_ADVANCED_ALLOY = registerBlock("block_advanced_alloy",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_advanced_alloy");

    public static final RegistryObject<Block> BLOCK_COMBINE_STEEL = registerBlock("block_combine_steel",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_combine_steel");

    public static final RegistryObject<Block> BLOCK_AUSTRALIUM = registerBlock("block_australium",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_australium");

    public static final RegistryObject<Block> BLOCK_URANIUM_FUEL = registerBlock("block_uranium_fuel",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_uranium_fuel");

    public static final RegistryObject<Block> BLOCK_NEPTUNIUM = registerBlock("block_neptunium",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_neptunium");

    public static final RegistryObject<Block> BLOCK_PU238 = registerBlock("block_pu238",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_pu238");

    public static final RegistryObject<Block> BLOCK_PU239 = registerBlock("block_pu239",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_pu239");

    public static final RegistryObject<Block> BLOCK_PU240 = registerBlock("block_pu240",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_pu240");

    public static final RegistryObject<Block> BLOCK_MOX_FUEL = registerBlock("block_mox_fuel",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_mox_fuel");

    public static final RegistryObject<Block> BLOCK_PLUTONIUM_FUEL = registerBlock("block_plutonium_fuel",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_plutonium_fuel");

    public static final RegistryObject<Block> BLOCK_THORIUM_FUEL = registerBlock("block_thorium_fuel",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_thorium_fuel");

    public static final RegistryObject<Block> BLOCK_WHITE_PHOSPHORUS = registerBlock("block_white_phosphorus",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.FLAMES),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_white_phosphorus");

    public static final RegistryObject<Block> BLOCK_RED_PHOSPHORUS = registerBlock("block_red_phosphorus",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_red_phosphorus");

    public static final RegistryObject<Block> BLOCK_INSULATOR = registerBlock("block_insulator",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_insulator_side", "block_insulator_top", "block_insulator_top");

    public static final RegistryObject<Block> BLOCK_FIBERGLASS = registerBlock("block_fiberglass",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_fiberglass_side", "block_fiberglass_top","block_fiberglass_top");

    public static final RegistryObject<Block> BLOCK_DURA_STEEL = registerBlock("block_dura_steel",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_dura_steel");

    public static final RegistryObject<Block> BLOCK_YELLOWCAKE = registerBlock("block_yellowcake",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.RADFOG),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_yellowcake");

    public static final RegistryObject<Block> BLOCK_SOLINIUM = registerBlock("block_solinium",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 600.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .makeBeaconable()
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.SCHRAB),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_solinium");

    public static final RegistryObject<Block> BLOCK_SCHRABIDIUM_FUEL = registerBlock("block_schrabidium_fuel",
            () -> new BlockHazard(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 600.0F)
                    .sound(SoundType.METAL)
                    .randomTicks())
                    .makeBeaconable()
                    .setDisplayEffect(BlockHazard.ExtDisplayEffect.SCHRAB),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "block_schrabidium_fuel");

    public static final RegistryObject<Block> BASALT = registerBlock("basalt",
            () -> new BlockPillar(BlockPillar.createProperties()),
            BlockModel.PILLAR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> ORE_BASALT = registerBlock("ore_basalt",
            BlockOreBasalt::new,
            BlockModel.ENUM_PILLAR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_basalt", new String[]{"asbestos", "fluorite", "gem", "molysite", "sulfur"});

    public static final RegistryObject<Block> VOLCANIC_LAVA_BLOCK = registerBlock("volcanic_lava_block",
            () -> new VolcanicBlock(ModFluids.VOLCANIC_LAVA_FLUID.get(), VolcanicBlock.createProperties()),
            BlockModel.CUBE_ALL,
            "volcanic_lava_still");

    public static final RegistryObject<Block> RAD_LAVA_BLOCK = registerBlock("rad_lava_block",
            () -> new RadBlock(ModFluids.RAD_LAVA_FLUID.get(), RadBlock.createProperties()),
            BlockModel.CUBE_ALL,
            "rad_lava_still");

    public static final RegistryObject<Block> CORIUM_BLOCK = registerBlock("corium_block",
            () -> new CoriumBlock(ModFluids.CORIUM_FLUID.get(), CoriumBlock.createProperties()),
            BlockModel.CUBE_ALL,
            "corium_still");

    public static final RegistryObject<Block> MUD_BLOCK = registerBlock("mud_block",
            () -> new MudBlock(ModFluids.MUD_FLUID.get(), MudBlock.createProperties()),
            BlockModel.CUBE_ALL,
            "mud_still");

    public static final RegistryObject<Block> TOXIC_BLOCK = registerBlock("toxic_block",
            () -> new ToxicBlock(ModFluids.TOXIC_FLUID.get(), ToxicBlock.createProperties()),
            BlockModel.CUBE_ALL,
            "toxic_still");

    public static final RegistryObject<Block> SELLAFIELD_BEDROCK = registerBlock("sellafield_bedrock",
            () -> new BlockSellafieldSlaked(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(-1.0F, 3600000.0F)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "sellafield_bedrock");

    public static final RegistryObject<Block> SELLAFIELD_SLAKED = registerBlock("sellafield_slaked",
            () -> new BlockSellafieldSlaked(BlockSellafieldSlaked.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "sellafield_slaked");

    public static final RegistryObject<Block> SELLAFIELD = registerBlock("sellafield",
            () -> new BlockSellafield(BlockSellafield.createProperties().noLootTable()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "sellafield_0");

    public static final RegistryObject<Block> PWR_CASING = registerBlock("pwr_casing",
            () -> new BlockPWRComponent(BlockPWRComponent.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pwr_casing");

    public static final RegistryObject<Block> PWR_HEATEX = registerBlock("pwr_heatex",
            () -> new BlockPWRComponent(BlockPWRComponent.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pwr_heatex");

    public static final RegistryObject<Block> PWR_HEATSINK = registerBlock("pwr_heatsink",
            () -> new BlockPWRComponent(BlockPWRComponent.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pwr_heatsink");

    public static final RegistryObject<Block> PWR_NEUTRON_SOURCE = registerBlock("pwr_neutron_source",
            () -> new BlockPWRComponent(BlockPWRComponent.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pwr_neutron_source");

    public static final RegistryObject<Block> PWR_REFLECTOR = registerBlock("pwr_reflector",
            () -> new BlockPWRComponent(BlockPWRComponent.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pwr_reflector");

    public static final RegistryObject<Block> PWR_PORT = registerBlock("pwr_port",
            () -> new BlockPWRComponent(BlockPWRComponent.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pwr_port");

    public static final RegistryObject<Block> REFUELER = registerBlock("refueler",
            BlockRefueler::new, BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "block_steel");

    public static final RegistryObject<Block> MACHINE_STORAGE_DRUM = registerBlock("machine_storage_drum",
            StorageDrum::new, BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machine_storage_drum");

    public static final RegistryObject<Block> MACHINE_WASTE_DRUM = registerBlock("machine_waste_drum",
            WasteDrum::new, BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "waste_drum_side", "waste_drum", "waste_drum");

    public static final RegistryObject<Block> PWR_CONTROLLER = registerBlock("pwr_controller",
            MachinePWRController::new, BlockModel.CUBE_FRONT_SIDE_HORIZONTAL,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pwr_controller", "pwr_casing_blank", "pwr_casing_blank", "pwr_casing_blank");

    public static final RegistryObject<Block> PWR_BLOCK = registerBlock("pwr_block",
            BlockPWR::new, BlockModel.PWR_CT, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> DUMMY_BLOCK = registerBlock("dummy_block",
            () -> new Block(Block.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(-1.0F, 3600000.0F)
                    .noOcclusion()
                    .noLootTable()
                    .noCollission()
                    .air()),
            BlockModel.AIR,
            "dummy_block");

    public static final RegistryObject<Block> BLOCK_COKE_COAL = registerBlock("block_coke_coal",
            BlockCoke::new,
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_coke_coal");

    public static final RegistryObject<Block> BLOCK_COKE_LIGNITE = registerBlock("block_coke_lignite",
            BlockCoke::new,
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_coke_lignite");

    public static final RegistryObject<Block> BLOCK_COKE_PETROLEUM = registerBlock("block_coke_petroleum",
            BlockCoke::new,
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_coke_petroleum");

    public static final RegistryObject<Block> HEATER_FIREBOX = registerBlock("machines/heater_firebox",
            () -> new HeaterFirebox(HeaterFirebox.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/heater_firebox");

    public static final RegistryObject<Block> MACHINE_ASHPIT = registerBlock("machines/machine_ashpit",
            () -> new MachineAshpit(MachineAshpit.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/heater_oven");

    public static final RegistryObject<Block> HEATER_OVEN = registerBlock("machines/heater_oven",
            () -> new HeaterOven(HeaterOven.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/heater_oven");

    public static final RegistryObject<Block> HEATER_OILBURNER = registerBlock("machines/heater_oilburner",
            () -> new HeaterOilburner(HeaterOilburner.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/heater_oilburner");
    public static final RegistryObject<Block> HEATER_HEATEX = registerBlock("machines/heater_heatex",
            () -> new HeaterHeatex(HeaterHeatex.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/heater_heatex");

    public static final RegistryObject<Block> FURNACE_STEEL = registerBlock("machines/furnace_steel",
            () -> new FurnaceSteel(FurnaceSteel.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/furnace_steel");

    public static final RegistryObject<Block> FURNACE_IRON = registerBlock("machines/furnace_iron",
            () -> new FurnaceIron(FurnaceIron.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/furnace_iron");

    public static final RegistryObject<Block> FURNACE_COMBINATION = registerBlock("machines/furnace_combination",
            () -> new FurnaceCombination(FurnaceCombination.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/furnace_combination");

    public static final RegistryObject<Block> MACHINE_SAWMILL = registerBlock("machines/sawmill",
            () -> new MachineSawmill(MachineSawmill.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/sawmill");

    public static final RegistryObject<Block> MACHINE_HEAT_BOILER = registerBlock("machines/heat_boiler",
            () -> new MachineHeatBoiler(MachineHeatBoiler.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/heat_boiler");
    public static final RegistryObject<Block> MACHINE_ANNIHILATOR = registerBlock("machines/annihilator",
            () -> new MachineAnnihilator(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).noOcclusion()),
            BlockModel.MULTIBLOCK, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/annihilator");

    public static final RegistryObject<Block> MACHINE_DEUTERIUM_TOWER = registerBlock("machines/deuterium_tower",
            () -> new DeuteriumTower(BlockBehaviour.Properties.of().strength(10.0F, 20.0F).noOcclusion()),
            BlockModel.MULTIBLOCK, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/deuterium_tower");

    public static final RegistryObject<Block> MACHINE_DEUTERIUM_EXTRACTOR = registerBlock("machines/deuterium_extractor",
            () -> new MachineDeuteriumExtractor(BlockBehaviour.Properties.of().strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/deuterium_extractor_side", "machines/deuterium_extractor_top", "machines/deuterium_extractor_top");

    public static final RegistryObject<Block> MACHINE_INDUSTRIAL_BOILER = registerBlock("machines/industrial_boiler",
            () -> new MachineHeatBoilerIndustrial(MachineHeatBoilerIndustrial.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/industrial_boiler");

    public static final RegistryObject<Block> MACHINE_AUTOSAW = registerBlock("machines/autosaw",
            () -> new MachineAutosaw(MachineAutosaw.createProperties()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/autosaw");

    public static final RegistryObject<Block> MACHINE_THRESHER = registerBlock("machines/thresher",
            () -> new MachineThresher(MachineAutosaw.createProperties()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/thresher");

    public static final RegistryObject<Block> MACHINE_CRUCIBLE = registerBlock("machines/machine_crucible",
            () -> new MachineCrucible(MachineCrucible.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_crucible");

    public static final RegistryObject<Block> PLANT_TALL_WEED = registerBlock("plant_tall_weed",
            () -> new BlockTallPlant(BlockTallPlant.createProperties(), BlockTallPlant.PlantVariant.WEED),
            BlockModel.TALL_PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_tall_weed");

    public static final RegistryObject<Block> PLANT_TALL_CD2 = registerBlock("plant_tall_cd2",
            () -> new BlockTallPlant(BlockTallPlant.createProperties(), BlockTallPlant.PlantVariant.CD2),
            BlockModel.TALL_PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_tall_cd2");

    public static final RegistryObject<Block> PLANT_TALL_CD3 = registerBlock("plant_tall_cd3",
            () -> new BlockTallPlant(BlockTallPlant.createProperties(), BlockTallPlant.PlantVariant.CD3),
            BlockModel.TALL_PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_tall_cd3");

    public static final RegistryObject<Block> PLANT_TALL_CD4 = registerBlock("plant_tall_cd4",
            () -> new BlockTallPlant(BlockTallPlant.createProperties(), BlockTallPlant.PlantVariant.CD4),
            BlockModel.TALL_PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_tall_cd4");

    public static final RegistryObject<Block> DIRT_DEAD = registerBlock("dirt_dead",
            () -> new FallingBlock(Block.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.5F)
                    .sound(SoundType.GRAVEL)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "dirt_dead");

    public static final RegistryObject<Block> DIRT_OILY = registerBlock("dirt_oily",
            () -> new FallingBlock(Block.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.5F)
                    .sound(SoundType.GRAVEL)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "dirt_oily");

    public static final RegistryObject<Block> ORE_ALEXANDRITE = registerBlock("ore_alexandrite",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.item(ModItems.GEM_ALEXANDRITE, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_alexandrite");

    public static final RegistryObject<Block> ORE_OIL = registerBlock("ore_oil",
            () -> new BlockOre(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_oil", "stone");

    public static final RegistryObject<Block> ORE_OIL_EMPTY = registerBlock("ore_oil_empty",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.ORE,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_oil_empty", "stone");

    public static final RegistryObject<Block> MACHINE_HEPHAESTUS = registerBlock("machines/machine_hephaestus",
            () -> new MachineHephaestus(MachineHephaestus.createProperties()),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/hephaestus");

    /** Нефтепереработка: предмет с NBT (пять танков) выдаёт playerWillDestroy, лут-таблицы нет. */
    public static final RegistryObject<Block> MACHINE_REFINERY = registerBlock("machines/machine_refinery",
            () -> new MachineRefinery(MachineRefinery.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/refinery");

    /** Качалка: предмет с NBT выдаёт playerWillDestroy, лут-таблицы нет — как у вышки (#251). */
    public static final RegistryObject<Block> MACHINE_PUMPJACK = registerBlock("machines/machine_pumpjack",
            () -> new MachinePumpjack(MachinePumpjack.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/pumpjack");

    public static final RegistryObject<Block> MACHINE_FRACKING_TOWER = registerBlock("machines/machine_fracking_tower",
            () -> new com.hbm.blocks.machine.MachineFrackingTower(com.hbm.blocks.machine.MachineFrackingTower.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/fracking_tower");

    public static final RegistryObject<Block> MACHINE_COKER = registerBlock("machines/machine_coker",
            () -> new com.hbm.blocks.machine.MachineCoker(com.hbm.blocks.machine.MachineCoker.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/coker");

    public static final RegistryObject<Block> MACHINE_LIQUEFACTOR = registerBlock("machines/machine_liquefactor",
            () -> new com.hbm.blocks.machine.MachineLiquefactor(com.hbm.blocks.machine.MachineLiquefactor.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/liquefactor");
    public static final RegistryObject<Block> MACHINE_MIXER = registerBlock("machines/machine_mixer",
            () -> new com.hbm.blocks.machine.MachineMixer(com.hbm.blocks.machine.MachineMixer.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/mixer");

    public static final RegistryObject<Block> MACHINE_COMPRESSOR_COMPACT = registerBlock("machines/machine_compressor_compact",
            () -> new com.hbm.blocks.machine.MachineCompressorCompact(com.hbm.blocks.machine.MachineCompressorCompact.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_compressor");

    public static final RegistryObject<Block> MACHINE_SOLIDIFIER = registerBlock("machines/machine_solidifier",
            () -> new com.hbm.blocks.machine.MachineSolidifier(com.hbm.blocks.machine.MachineSolidifier.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/solidifier");

    public static final RegistryObject<Block> MACHINE_FEL = registerBlock("machines/machine_fel",
            () -> new com.hbm.blocks.machine.MachineFEL(com.hbm.blocks.machine.MachineFEL.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_fel");

    public static final RegistryObject<Block> MACHINE_SILEX = registerBlock("machines/machine_silex",
            () -> new com.hbm.blocks.machine.MachineSILEX(com.hbm.blocks.machine.MachineSILEX.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_silex");

    public static final RegistryObject<Block> MACHINE_WOOD_BURNER = registerBlock("machines/machine_wood_burner",
            () -> new com.hbm.blocks.machine.MachineWoodBurner(com.hbm.blocks.machine.MachineWoodBurner.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/wood_burner");
    public static final RegistryObject<Block> MACHINE_COMBUSTION_ENGINE = registerBlock("machines/machine_combustion_engine",
            () -> new com.hbm.blocks.machine.MachineCombustionEngine(com.hbm.blocks.machine.MachineCombustionEngine.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/machine_combustion_engine");
    public static final RegistryObject<Block> MACHINE_ORBUS = registerBlock("machines/machine_orbus",
            () -> new com.hbm.blocks.machine.MachineOrbus(com.hbm.blocks.machine.MachineOrbus.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/machine_orbus");
    public static final RegistryObject<Block> MACHINE_BAT9000 = registerBlock("machines/bat9000",
            () -> new MachineBat9000(MachineBigAssTank.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/bat9000");

    public static final RegistryObject<Block> MACHINE_BIGASSTANK = registerBlock("machines/machine_bigasstank",
            () -> new com.hbm.blocks.machine.MachineBigAssTank(com.hbm.blocks.machine.MachineBigAssTank.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/machine_bigasstank");
    public static final RegistryObject<Block> MACHINE_EXPOSURE_CHAMBER = registerBlock("machines/machine_exposure_chamber",
            () -> new com.hbm.blocks.machine.MachineExposureChamber(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.METAL).strength(5.0F, 10.0F).noOcclusion().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/machine_exposure_chamber");

    public static final RegistryObject<Block> MACHINE_MINING_LASER = registerBlock("machines/machine_mining_laser",
            () -> new com.hbm.blocks.machine.MachineMiningLaser(com.hbm.blocks.machine.MachineMiningLaser.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_mining_laser", "machines/mining_laser_base");

    public static final RegistryObject<Block> MACHINE_RADIOLYSIS = registerBlock("machines/machine_radiolysis",
            () -> new com.hbm.blocks.machine.MachineRadiolysis(com.hbm.blocks.machine.MachineRadiolysis.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_radiolysis");

    public static final RegistryObject<Block> MACHINE_INTAKE = registerBlock("machines/machine_intake",
            () -> new MachineIntake(BlockBehaviour.Properties.of().strength(5F, 10F).noOcclusion().requiresCorrectToolForDrops()),
            BlockModel.MULTIBLOCK, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/intake");

    public static final RegistryObject<Block> MACHINE_FLARE = registerBlock("machines/machine_flare",
            () -> new com.hbm.blocks.machine.MachineGasFlare(com.hbm.blocks.machine.MachineGasFlare.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/flare_stack");

    /** Вышка: предмет с NBT (питание и танки) выдаёт playerWillDestroy, лут-таблицы нет — как getDrops эталона. */
    public static final RegistryObject<Block> MACHINE_OIL_WELL = registerBlock("machines/machine_oil_well",
            () -> new MachineOilWell(MachineOilWell.createProperties()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/derrick");

    /** Скважинная труба: её ставит бурильная основа, дропа нет — как BlockNoDrop в 1.7.10. */
    public static final RegistryObject<Block> OIL_PIPE = registerBlock("oil_pipe",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noLootTable()),
            BlockModel.CUBE_ALL,
            "oil_pipe");

    public static final RegistryObject<Block> CLUSTER_IRON = registerBlock("cluster_iron",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.CRYSTAL_IRON, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cluster_iron");

    public static final RegistryObject<Block> CLUSTER_TITANIUM = registerBlock("cluster_titanium",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.CRYSTAL_TITANIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cluster_titanium");

    public static final RegistryObject<Block> CLUSTER_ALUMINIUM = registerBlock("cluster_aluminium",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.CRYSTAL_ALUMINIUM, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cluster_aluminium");

    public static final RegistryObject<Block> CLUSTER_COPPER = registerBlock("cluster_copper",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.CRYSTAL_COPPER, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cluster_copper");

    public static final RegistryObject<Block> MINE_AP = registerBlock("bomb/mine/mine_ap",
            () -> new Landmine(Landmine.createProperties(), 1.5D, 1D),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/mine/mine_ap");

    public static final RegistryObject<Block> MINE_HE = registerBlock("bomb/mine/mine_he",
            () -> new Landmine(Landmine.createProperties(), 2D, 5D),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/mine/mine_he");

    public static final RegistryObject<Block> MINE_SHRAP = registerBlock("bomb/mine/mine_shrap",
            () -> new Landmine(Landmine.createProperties(), 1.5D, 1D),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/mine/mine_ap");

    public static final RegistryObject<Block> MINE_FAT = registerBlock("bomb/mine/mine_fat",
            () -> new Landmine(Landmine.createProperties(), 2.5D, 1D),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/mine/mine_fat");

    public static final RegistryObject<Block> MINE_NAVAL = registerBlock("bomb/mine/mine_naval",
            () -> new Landmine(Landmine.createProperties(), 2.5D, 1D),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/mine/mine_naval");

    public static final RegistryObject<Block> BLOCK_SCHRABIDIUM_CLUSTER = registerBlock("block_schrabidium_cluster",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND));

    public static final RegistryObject<Block> BLOCK_EUPHEMIUM_CLUSTER = registerBlock("block_euphemium_cluster",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND));

    public static final RegistryObject<Block> DET_CORD = registerBlock("det_cord",
            () -> new DetCord(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cable_neo");

    public static final RegistryObject<Block> RED_BARREL = registerBlock("red_barrel",
            RedBarrel::createFlammable,
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> PINK_BARREL = registerBlock("pink_barrel",
            RedBarrel::createFlammable,
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> YELLOW_BARREL = registerBlock("yellow_barrel",
            YellowBarrel::create,
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> VITRIFIED_BARREL = registerBlock("vitrified_barrel",
            YellowBarrel::create,
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> LOX_BARREL = registerBlock("lox_barrel",
            RedBarrel::createNonFlammable,
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> TAINT_BARREL = registerBlock("taint_barrel",
            RedBarrel::createNonFlammable,
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/barrel");

    public static final RegistryObject<Block> NUKE_CUSTOM = registerBlock("bomb/nuke_custom",
            () -> new NukeCustom(NukeCustom.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/nuke_custom");

    public static final RegistryObject<Block> STEEL_POLES = registerBlock("deco/steel_poles",
            () -> new DecoSteelPoles(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/steel_beam");

    public static final RegistryObject<Block> TAPE_RECORDER = registerBlock("deco/tape_recorder",
            () -> new DecoTapeRecorder(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/tape_recorder");

    public static final RegistryObject<Block> POLE_TOP = registerBlock("deco/pole_top",
            () -> new DecoPoleTop(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.MODEL_ITEM_STATIC,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pole_top");

    public static final RegistryObject<Block> POLE_SATELLITE_RECEIVER = registerBlock("deco/pole_satellite_receiver",
            () -> new DecoPoleSatelliteReceiver(ModBlockProperties.ORE_PROPERTIES()),
            BlockModel.MODEL_ITEM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pole_satellite_receiver");

    public static final RegistryObject<Block> BLOCK_SLAG = registerBlock("block_slag",
            () -> new BlockSlag(BlockSlag.createProperties()),
            BlockModel.SLAG,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_slag");

    public static final RegistryObject<Block> BOBBLEHEAD = registerBlock("deco/bobblehead",
            () -> new BlockBobble(BlockBobble.createProperties()),
            BlockModel.STATIC_OBJ,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/bobble", "deco/vaultboy");

    public static final RegistryObject<Block> MACHINE_ARMOR_TABLE = registerBlock("machines/machine_armor_table",
            () -> new BlockArmorTable(BlockBehaviour.Properties.of().strength(5.0F).noOcclusion()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/armor_table_side", "machines/armor_table_top", "machines/armor_table_bottom");

    public static final RegistryObject<Block> MACHINE_WEAPON_TABLE = registerBlock("machines/machine_weapon_table",
            () -> new BlockWeaponTable(BlockBehaviour.Properties.of().strength(5.0F).noOcclusion()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/weapon_table_side", "machines/weapon_table_top", "machines/weapon_table_bottom");

    public static final RegistryObject<Block> CONCRETE_COLORED_WHITE = registerBlock("concrete_colored_white",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_white");

    public static final RegistryObject<Block> CONCRETE_COLORED_ORANGE = registerBlock("concrete_colored_orange",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_orange");

    public static final RegistryObject<Block> CONCRETE_COLORED_MAGENTA = registerBlock("concrete_colored_magenta",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_magenta");

    public static final RegistryObject<Block> CONCRETE_COLORED_LIGHT_BLUE = registerBlock("concrete_colored_light_blue",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_light_blue");

    public static final RegistryObject<Block> CONCRETE_COLORED_YELLOW = registerBlock("concrete_colored_yellow",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_yellow");

    public static final RegistryObject<Block> CONCRETE_COLORED_LIME = registerBlock("concrete_colored_lime",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_lime");

    public static final RegistryObject<Block> CONCRETE_COLORED_PINK = registerBlock("concrete_colored_pink",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PINK)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_pink");

    public static final RegistryObject<Block> CONCRETE_COLORED_GRAY = registerBlock("concrete_colored_gray",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_gray");

    public static final RegistryObject<Block> CONCRETE_COLORED_LIGHT_GRAY = registerBlock("concrete_colored_light_gray",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_light_gray");

    public static final RegistryObject<Block> CONCRETE_COLORED_CYAN = registerBlock("concrete_colored_cyan",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_cyan");

    public static final RegistryObject<Block> CONCRETE_COLORED_PURPLE = registerBlock("concrete_colored_purple",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_purple");

    public static final RegistryObject<Block> CONCRETE_COLORED_BLUE = registerBlock("concrete_colored_blue",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_blue");

    public static final RegistryObject<Block> CONCRETE_COLORED_BROWN = registerBlock("concrete_colored_brown",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_brown");

    public static final RegistryObject<Block> CONCRETE_COLORED_GREEN = registerBlock("concrete_colored_green",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_green");

    public static final RegistryObject<Block> CONCRETE_COLORED_RED = registerBlock("concrete_colored_red",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_red");

    public static final RegistryObject<Block> CONCRETE_COLORED_BLACK = registerBlock("concrete_colored_black",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_black");

    public static final RegistryObject<Block> CONCRETE_COLORED_EXT_MACHINE = registerBlock("concrete_colored_ext_machine",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_ext_machine");

    public static final RegistryObject<Block> CONCRETE_COLORED_EXT_MACHINE_STRIPE = registerBlock("concrete_colored_ext_machine_stripe",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_ext_machine_stripe");

    public static final RegistryObject<Block> CONCRETE_COLORED_EXT_INDIGO = registerBlock("concrete_colored_ext_indigo",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_ext_indigo");

    public static final RegistryObject<Block> CONCRETE_COLORED_EXT_PURPLE = registerBlock("concrete_colored_ext_purple",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_ext_purple");

    public static final RegistryObject<Block> CONCRETE_COLORED_EXT_PINK = registerBlock("concrete_colored_ext_pink",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PINK)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_ext_pink");

    public static final RegistryObject<Block> CONCRETE_COLORED_EXT_HAZARD = registerBlock("concrete_colored_ext_hazard",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_ext_hazard");

    public static final RegistryObject<Block> CONCRETE_COLORED_EXT_SAND = registerBlock("concrete_colored_ext_sand",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_ext_sand");

    public static final RegistryObject<Block> CONCRETE_COLORED_EXT_BRONZE = registerBlock("concrete_colored_ext_bronze",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(15.0F, 140.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_colored_ext_bronze");

    public static final RegistryObject<Block> CONCRETE_ASBESTOS = registerBlock("concrete_asbestos",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 150.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_asbestos");

    public static final RegistryObject<Block> CONCRETE_REBAR = registerBlock("concrete_rebar",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(50.0F, 240.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_rebar");

    public static final RegistryObject<Block> CONCRETE_SUPER = registerBlock("concrete_super",
            () -> new BlockUberConcrete(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(150.0F, 1000.0F)
                    .sound(SoundType.STONE)
                    .randomTicks()),
            BlockModel.CONCRETE_SUPER,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "concrete_super");

    public static final RegistryObject<Block> CONCRETE_SUPER_BROKEN = registerBlock("concrete_super_broken",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(10.0F, 20.0F)
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_super_broken");

    public static final RegistryObject<Block> CONCRETE_PILLAR = registerBlock("concrete_pillar",
            () -> new BlockRotatablePillar(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 180.0F)
                    .sound(SoundType.STONE)),
            BlockModel.PILLAR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> DOOR_METAL = registerBlock("door_metal",
            () -> new BlockModDoor(BlockModDoor.createDoorProperties(5.0F, 5.0F)),
            BlockModel.DOOR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "door_metal");

    public static final RegistryObject<Block> DOOR_OFFICE = registerBlock("door_office",
            () -> new BlockModDoor(BlockModDoor.createDoorProperties(10.0F, 10.0F)),
            BlockModel.DOOR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "door_office");

    public static final RegistryObject<Block> DOOR_BUNKER = registerBlock("door_bunker",
            () -> new BlockModDoor(BlockModDoor.createDoorProperties(10.0F, 100.0F)),
            BlockModel.DOOR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "door_bunker");

    public static final RegistryObject<Block> DOOR_RED = registerBlock("door_red",
            () -> new BlockModDoor(BlockModDoor.createDoorProperties(10.0F, 100.0F)),
            BlockModel.DOOR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "door_red");

    public static final RegistryObject<Block> SPOTLIGHT_INCANDESCENT = registerBlock("spotlight_incandescent",
            () -> new BlockSpotlight(2, HBMEnums.LightType.INCANDESCENT, true),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cage_lamp", "spotlight_incandescent"); // OBJ имя, текстура для particle

    public static final RegistryObject<Block> SPOTLIGHT_INCANDESCENT_OFF = registerBlock("spotlight_incandescent_off",
            () -> new BlockSpotlight(2, HBMEnums.LightType.INCANDESCENT, false),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cage_lamp", "spotlight_incandescent_off");

    public static final java.util.Map<net.minecraft.world.item.DyeColor, RegistryObject<Block>> COLORED_LAMPS = registerColoredLamps();

    private static java.util.Map<net.minecraft.world.item.DyeColor, RegistryObject<Block>> registerColoredLamps() {
        var lamps = new java.util.EnumMap<net.minecraft.world.item.DyeColor, RegistryObject<Block>>(net.minecraft.world.item.DyeColor.class);
        for (var color : net.minecraft.world.item.DyeColor.values()) {
            lamps.put(color, registerBlock("spotlight_incandescent_" + color.getName(),
                    () -> new BlockSpotlight(0, HBMEnums.LightType.INCANDESCENT, true, color),
                    BlockModel.OBJ_MODEL_FULL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
                    "cage_lamp", "spotlight_incandescent"));
        }
        return java.util.Collections.unmodifiableMap(lamps);
    }

    public static final RegistryObject<Block> SPOTLIGHT_FLUORO = registerBlock("spotlight_fluoro",
            () -> new BlockSpotlight(8, HBMEnums.LightType.FLUORESCENT, true),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "fluorescent_lamp", "spotlight_fluoro");

    public static final RegistryObject<Block> SPOTLIGHT_FLUORO_OFF = registerBlock("spotlight_fluoro_off",
            () -> new BlockSpotlight(8, HBMEnums.LightType.FLUORESCENT, false),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "fluorescent_lamp", "spotlight_fluoro_off");

    public static final RegistryObject<Block> SPOTLIGHT_HALOGEN = registerBlock("spotlight_halogen",
            () -> new BlockSpotlight(32, HBMEnums.LightType.HALOGEN, true),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "flood_lamp", "spotlight_halogen");

    public static final RegistryObject<Block> SPOTLIGHT_HALOGEN_OFF = registerBlock("spotlight_halogen_off",
            () -> new BlockSpotlight(32, HBMEnums.LightType.HALOGEN, false),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "flood_lamp", "spotlight_halogen_off");

    public static final RegistryObject<Block> SPOTLIGHT_BEAM = registerBlock("spotlight_beam",
            BlockSpotlightBeam::new,
            BlockModel.AIR,
            "spotlight_beam");

    public static final RegistryObject<Block> FLOODLIGHT = registerBlock("floodlight",
            BlockFloodlight::new,
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "floodlight");

    public static final RegistryObject<Block> FLOODLIGHT_BEAM = registerBlock("machines/floodlight_beam",
            BlockFloodlightBeam::new,
            BlockModel.AIR,
            "machines/floodlight_beam");

    public static final RegistryObject<Block> CARGO_CONTAINER = registerBlock("storage/cargo_container",
            () -> new CargoContainer(CargoContainer.createProperties().noLootTable()),
            BlockModel.OBJ_MODEL_FULL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/cargo_container");

    public static final RegistryObject<Block> MACHINE_GAS_CENT = registerBlock("machines/machine_gas_cent",
            () -> new MachineGasCent(MachineGasCent.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_gas_cent");

    /** Temporary sandbag wall placed by the Excavator; deliberately drops nothing. */
    public static final RegistryObject<Block> BARRICADE = registerBlock("barricade",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(1.0F, 2.5F)
                    .sound(SoundType.SAND)
                    .noLootTable()),
            BlockModel.CUBE_ALL,
            ToolInfo.shovel(ToolInfo.ToolLevel.NONE),
            "barricade");

    public static final RegistryObject<Block> MACHINE_ARC_FURNACE_LARGE = registerBlock("machines/machine_arc_furnace",
            () -> new MachineArcFurnaceLarge(MachineArcFurnaceLarge.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_arc_furnace");

    public static final RegistryObject<Block> MACHINE_ELECTROLYSER = registerBlock("machines/machine_electrolyser",
            () -> new com.hbm.blocks.machine.MachineElectrolyser(com.hbm.blocks.machine.MachineElectrolyser.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_electrolyser");

    public static final RegistryObject<Block> MACHINE_PYRO_OVEN = registerBlock("machines/machine_pyro_oven",
            () -> new MachinePyroOven(MachinePyroOven.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_pyro_oven");

    public static final RegistryObject<Block> MACHINE_EXCAVATOR = registerBlock("machines/machine_excavator",
            () -> new MachineExcavator(MachineExcavator.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_excavator");

    public static final RegistryObject<Block> MACHINE_CENTRIFUGE = registerBlock("machines/machine_centrifuge",
            () -> new MachineCentrifuge(MachineCentrifuge.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_centrifuge");

    public static final RegistryObject<Block> MACHINE_COMPRESSOR = registerBlock("machines/machine_compressor",
            () -> new MachineCompressor(MachineCompressor.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/compressor");

    public static final RegistryObject<Block> PUMP_STEAM = registerBlock("machines/pump_steam",
            () -> new MachinePump(MachinePump.createProperties().noLootTable(), false),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/pump", "machines/pump_steam");

    public static final RegistryObject<Block> PUMP_ELECTRIC = registerBlock("machines/pump_electric",
            () -> new MachinePump(MachinePump.createProperties().noLootTable(), true),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/pump", "machines/pump_electric");

    public static final RegistryObject<Block> CONDUIT = registerBlock("storage/conduit",
            () -> new ConduitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(2f, 6f)
                    .noOcclusion()
                    .noLootTable()),
            BlockModel.STATIC_OBJ,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/conduit");

    public static final RegistryObject<Block> MACHINE_FURNACE_BRICK = registerBlock("machine_furnace_brick",
            MachineBrickFurnace::new, BlockModel.BRICK_FURNACE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE));

    public static final RegistryObject<Block> FLAME_WAR = registerBlock("flame_war",
            BombFlameWar::new, BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "flame_war");

    public static final RegistryObject<Block> DET_MINER = registerBlock("det_miner",
            DetMiner::new, BlockModel.PILLAR, ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE));

    public static final RegistryObject<Block> BOMB_MULTI = registerBlock("bomb_multi",
            BombMulti::new, BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> MACHINE_MISSILE_ASSEMBLY = registerBlock("machine_missile_assembly",
            MachineMissileAssembly::new, BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machine_missile_assembly");

    public static final RegistryObject<Block> DRONE_WAYPOINT_REQUEST = registerBlock("drone_waypoint_request",
            () -> new DroneWaypoint(true), BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(), ToolInfo.none(), "drone_waypoint_request");
    public static final RegistryObject<Block> DRONE_WAYPOINT = registerBlock("drone_waypoint",
            DroneWaypoint::new, BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(), ToolInfo.none(), "drone_waypoint");
    public static final RegistryObject<Block> DRONE_CRATE_REQUESTER = registerBlock("drone_crate_requester",
            DroneStation::new, BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "drone_crate_requester_side", "drone_crate_requester_top", "drone_crate_requester_bottom");
    public static final RegistryObject<Block> DRONE_CRATE_PROVIDER = registerBlock("drone_crate_provider",
            DroneStation::new, BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "drone_crate_provider_side", "drone_crate_provider_top", "drone_crate_provider_bottom");
    public static final RegistryObject<Block> DRONE_DOCK = registerBlock("drone_dock",
            DroneStation::new, BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "drone_dock_side", "drone_dock_top", "drone_dock_bottom");
    public static final RegistryObject<Block> DRONE_CRATE = registerBlock("drone_crate",
            DroneCrate::new, BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "drone_crate_side", "drone_crate_top", "drone_crate_bottom");

    public static final RegistryObject<Block> MACHINE_DRAIN = registerBlock("machine_drain",
            MachineDrain::new, BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/drain", "machines/drain");
    public static final RegistryObject<Block> MACHINE_CONVEYOR_PRESS = registerBlock("machine_conveyor_press",
            MachineConveyorPress::new, BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/conveyor_press", "machines/conveyor_press");

    public static final RegistryObject<Block> CARGO_ELEVATOR = registerBlock("cargo_elevator",
            BlockCargoElevator::new, BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/elevator", "machines/elevator");

    public static final RegistryObject<Block> FIREWORKS = registerBlock("fireworks",
            BlockFireworks::new, BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "fireworks_side", "fireworks_top", "fireworks_bottom");

    public static final RegistryObject<Block> DECON = registerBlock("decon",
            BlockDecon::new, BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "decon_side", "decon_top", "decon_side");

    public static final RegistryObject<Block> VENT_CHLORINE = registerBlock("vent_chlorine",
            () -> new BlockChlorineVent(false), BlockModel.CUBE_TOP_BOTTOM, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "vent_chlorine", "vent_blank", "vent_blank");

    public static final RegistryObject<Block> VENT_CHLORINE_SEAL = registerBlock("vent_chlorine_seal",
            () -> new BlockChlorineVent(true), BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "vent_chlorine_seal_side", "vent_chlorine_seal_top", "vent_chlorine_seal_side");

    public static final RegistryObject<Block> MACHINE_TAPE_DRIVE = registerBlock("machine_tape_drive",
            MachineTapeDrive::new, BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> MACHINE_SATLINKER = registerBlock("machine_satlinker",
            MachineSatLinker::new, BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machine_satlinker_side", "machine_satlinker_top", "machine_satlinker_top");

    public static final RegistryObject<Block> MACHINE_SIREN = registerBlock("machine_siren",
            MachineSiren::new, BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machine_siren");

    public static final RegistryObject<Block> MACHINE_AUTOCRAFTER = registerBlock("machine_autocrafter",
            MachineAutocrafter::new, BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machine_autocrafter_side", "machine_autocrafter_top", "machine_autocrafter_bottom");

    public static final RegistryObject<Block> MACHINE_DETECTOR = registerBlock("machine_detector",
            () -> new PowerDetector(BlockBehaviour.Properties.of().strength(5F, 10F).sound(SoundType.METAL).requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL_SWITCH, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machine_detector_off", "machine_detector");

    public static final RegistryObject<Block> RED_CONNECTOR_SUPER = registerBlock("red_connector_super",
            () -> new ConnectorRedWire(BlockBehaviour.Properties.of().strength(5F, 10F).noOcclusion().requiresCorrectToolForDrops(), true),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/connector_super");

    public static final RegistryObject<Block> RED_CONNECTOR =
            registerBlock("network/red_connector",
                    () -> new ConnectorRedWire(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(5.0F, 10.0F)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "network/red_connector");

    public static final RegistryObject<Block> MACHINE_ROTARY_FURNACE = registerBlock("machines/rotary_furnace",
            () -> new MachineRotaryFurnace(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()
                    .noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/rotary_furnace");

    public static final RegistryObject<Block> STONE_RESOURCE = registerBlock("stone_resource",
            () -> new BlockResourceStone(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()),
            BlockModel.ENUM_BLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "stone_resource",
            BlockResourceStone.EnumStoneType.class);

    public static final RegistryObject<Block> FOUNDRY_MOLD = registerBlock("network/foundry_mold",
            () -> new FoundryMold(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "network/foundry_mold");

    public static final RegistryObject<Block> FOUNDRY_BASIN = registerBlock("network/foundry_basin",
            () -> new FoundryBasin(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "network/foundry_basin");

    public static final RegistryObject<Block> FOUNDRY_CHANNEL = registerBlock("network/foundry_channel",
            () -> new FoundryChannel(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "network/foundry_channel");

    public static final RegistryObject<Block> FOUNDRY_TANK = registerBlock("network/foundry_tank",
            () -> new FoundryTank(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "network/foundry_tank/side");

    public static final RegistryObject<Block> FOUNDRY_OUTLET = registerBlock("network/foundry_outlet",
            () -> new FoundryOutlet(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "network/foundry_outlet");

    public static final RegistryObject<Block> FOUNDRY_SLAGTAP = registerBlock("network/foundry_slagtap",
            () -> new FoundrySlagtap(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "network/foundry_outlet");

    public static final RegistryObject<Block> SLAG = registerBlock("network/slag",
            () -> new BlockDynamicSlag(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "network/slag");

    public static final RegistryObject<Block> EMP_BOMB = registerBlock("emp_bomb",
            () -> new BombFloat(BombFloat.createEMPProperties()),
            BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "emp_bomb_side","emp_bomb_top", "emp_bomb_top");

    public static final RegistryObject<Block> FLOAT_BOMB = registerBlock("float_bomb",
            () -> new BombFloat(BombFloat.createFloatProperties()),
            BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "float_bomb_side", "float_bomb_top", "float_bomb_top");

    public static final RegistryObject<Block> NUKE_N2 = registerBlock("bomb/n2",
            () -> new NukeN2(NukeN2.createProperties()),
            BlockModel.STATIC_OBJ, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "bomb/n2");

    public static final RegistryObject<Block> LAMP_DEMON = registerBlock("machines/lamp_demon",
            () -> new DemonLamp(DemonLamp.createProperties()),
            BlockModel.STATIC_OBJ, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/lamp_demon");

    public static final RegistryObject<Block> TNT_NTM = registerBlock("tnt_ntm",
            () -> new BlockActualTnt(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE)
                    .instabreak().sound(SoundType.GRASS)),
            BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.none(),
            "tnt_side", "tnt_top", "tnt_bottom");

    public static final RegistryObject<Block> DET_CHARGE = registerBlock("det_charge",
            () -> new ExplosiveCharge(ExplosiveCharge.createChargeProperties()),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "det_charge");

    public static final RegistryObject<Block> DET_NUKE = registerBlock("det_nuke",
            () -> new ExplosiveCharge(ExplosiveCharge.createNukeProperties()),
            BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "det_nuke_side", "det_nuke_top", "det_nuke_top");

    public static final RegistryObject<Block> BOXCAR = registerBlock("boxcar",
            () -> new DecoBlock(DecoBlock.createProperties()),
            BlockModel.STATIC_OBJ, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "boxcar");

    public static final RegistryObject<Block> BOAT = registerBlock("boat",
            () -> new DecoBlock(DecoBlock.createProperties()),
            BlockModel.STATIC_OBJ, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "boat");

    public static final RegistryObject<Block> STEEL_WALL = registerBlock("steel_wall",
            () -> new DecoBlock(DecoBlock.createProperties()),
            BlockModel.MODEL_ITEM_STATIC, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "steel_wall");

    public static final RegistryObject<Block> STEEL_CORNER = registerBlock("steel_corner",
            () -> new DecoBlock(DecoBlock.createProperties()),
            BlockModel.MODEL_ITEM_STATIC, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "steel_corner");

    public static final RegistryObject<Block> STEEL_ROOF = registerBlock("steel_roof",
            () -> new DecoBlock(DecoBlock.createProperties()),
            BlockModel.MODEL_ITEM_STATIC, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "steel_roof");

    public static final RegistryObject<Block> FOAM_LAYER = registerBlock("foam_layer",
            () -> new BlockLayering(BlockLayering.createFoamProperties()),
            BlockModel.LAYERED, LootInfo.self(), ToolInfo.shovel(ToolInfo.ToolLevel.WOOD), "foam");

    public static final RegistryObject<Block> SAND_BORON_LAYER = registerBlock("sand_boron_layer",
            () -> new BlockLayering(BlockLayering.createSandProperties()),
            BlockModel.LAYERED, LootInfo.self(), ToolInfo.shovel(ToolInfo.ToolLevel.WOOD), "sand_boron");

    public static final RegistryObject<Block> BLOCK_FOAM = registerBlock("block_foam",
            () -> new Block(ModBlockProperties.ORE_PROPERTIES().noLootTable()),
            BlockModel.CUBE_ALL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ore_aluminium");

    public static final RegistryObject<Block> OIL_SPILL = registerBlock("oil_spill",
            () -> new BlockLayering(BlockLayering.createFoamProperties()
                    .mapColor(MapColor.COLOR_BLACK)
                    .sound(SoundType.SNOW)),
            BlockModel.LAYERED,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.WOOD),
            "oil_spill");

    public static final RegistryObject<Block> LEAVES_LAYER = registerBlock("leaves_layer",
            () -> new BlockLayering(BlockLayering.createFoamProperties()
                    .mapColor(MapColor.PLANT)
                    .sound(SoundType.GRASS)),
            BlockModel.LAYERED,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.WOOD),
            "waste_leaves");

    public static final RegistryObject<Block> TURRET_SENTRY = registerBlock("turrets/turret_sentry",
            () -> new TurretSentry(TurretSentry.createProperties()),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "turrets/turret_sentry");

    public static final RegistryObject<Block> TURRET_SENTRY_DAMAGED = registerBlock("turrets/turret_sentry_damaged",
            () -> new TurretSentryDamaged(TurretSentryDamaged.createProperties()),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "turrets/turret_sentry");

    public static final RegistryObject<Block> MACHINE_TRANSFORMER = registerBlock("machine_transformer",
            () -> new MachineTransformer(MachineTransformer.createProperties(), 10000L, 1),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "machine_transformer", "machine_transformer_top", "machine_transformer_top");

    public static final RegistryObject<Block> MACHINE_TRANSFORMER_DNT = registerBlock("machine_transformer_dnt",
            () -> new MachineTransformer(MachineTransformer.createProperties(), 1000000000000000L, 1),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "machine_transformer_iron", "machine_transformer_iron_top", "machine_transformer_iron_top");

    public static final RegistryObject<Block> STONE_DEPTH = registerBlock("stone_depth",
            () -> new BlockDepth(BlockDepth.createProperties()),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.NONE), "stone_depth");

    public static final RegistryObject<Block> STONE_DEPTH_NETHER = registerBlock("stone_depth_nether",
            () -> new BlockDepth(BlockDepth.createProperties()),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.NONE), "stone_depth_nether");

    public static final RegistryObject<Block> CABLE_SWITCH = registerBlock("cable_switch",
            () -> new CableSwitch(CableSwitch.createProperties()),
            BlockModel.CUBE_ALL_SWITCH,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cable_switch_off", "cable_switch_on");

    public static final RegistryObject<Block> CRASHED_BALEFIRE = registerBlock("bomb/crashed_balefire",
            () -> new BlockCrashedBomb(BlockCrashedBomb.createProperties()),
            BlockModel.ENUM_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.NONE),
            "bomb/dud",
            BlockCrashedBomb.EnumDudType.class);

    public static final RegistryObject<Block> MACHINE_ROCKMILL = registerBlock("machines/rockmill",
            () -> new com.hbm.blocks.machine.RockMill(Block.Properties.of().strength(5.0F, 60.0F).noOcclusion()),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/rockmill");

    public static final RegistryObject<Block> MACHINE_SHREDDER = registerBlock("machines/machine_shredder",
            () -> new MachineShredder(MachineShredder.createProperties()),
            BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/machine_shredder_side", "machines/machine_shredder_top", "machines/machine_shredder_bottom");

    public static final RegistryObject<Block> BLOCK_METEOR = registerBlock("block_meteor",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_meteor");

    public static final RegistryObject<Block> METEOR_POLISHED = registerBlock("meteor_polished",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "meteor_polished");

    public static final RegistryObject<Block> METEOR_BRICK = registerBlock("meteor_brick",
            () -> new Block(ModBlockProperties.METAL_BLOCK_PROPERTIES()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "meteor_brick");

    public static final RegistryObject<Block> METEOR_BRICK_MOSSY = registerBlock("meteor_brick_mossy",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 360.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "meteor_brick_mossy");

    public static final RegistryObject<Block> METEOR_BRICK_CRACKED = registerBlock("meteor_brick_cracked",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 360.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "meteor_brick_cracked");

    public static final RegistryObject<Block> METEOR_BRICK_CHISELED = registerBlock("meteor_brick_chiseled",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 360.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "meteor_brick_chiseled");

    public static final RegistryObject<Block> STEEL_CHAIN = registerBlock("steel_chain",
            () -> new BlockChain(Block.Properties.of().strength(0.5F, 3.0F).noOcclusion()),
            BlockModel.CHAIN,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "steel_chain");

    public static final RegistryObject<Block> CRATE = registerBlock("storage/crate",
            () -> new BlockCrateSimple(BlockCrateSimple.createPropertiesWood(), BlockCrateSimple.CrateType.SUPPLY),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> CRATE_WEAPON = registerBlock("storage/crate_weapon",
            () -> new BlockCrateSimple(BlockCrateSimple.createPropertiesWood(), BlockCrateSimple.CrateType.WEAPON),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> CRATE_CAN = registerBlock("storage/crate_can",
            BlockCanCrate::new,
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/crate_can_side", "storage/crate_can_top", "storage/crate_can_bottom");

    public static final RegistryObject<Block> CRATE_AMMO = registerBlock("storage/crate_ammo",
            () -> new BlockAmmoCrate(BlockAmmoCrate.createProperties()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "storage/crate_ammo_side", "storage/crate_ammo_top", "storage/crate_ammo_bottom");

    public static final RegistryObject<Block> CRATE_LEAD = registerBlock("storage/crate_lead",
            () -> new BlockCrateSimple(BlockCrateSimple.createPropertiesMetal(), BlockCrateSimple.CrateType.LEAD),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> CRATE_METAL = registerBlock("storage/crate_metal",
            () -> new BlockCrateSimple(BlockCrateSimple.createPropertiesMetal(), BlockCrateSimple.CrateType.METAL),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> CRATE_RED = registerBlock("storage/crate_red",
            () -> new BlockCrateSimple(BlockCrateSimple.createPropertiesMetal(), BlockCrateSimple.CrateType.RED),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> CRATE_JUNGLE = registerBlock("storage/crate_jungle",
            () -> new BlockCrateSimple(BlockCrateSimple.createPropertiesWood(), BlockCrateSimple.CrateType.JUNGLE),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    // Ящики-хранилища (с TE)
    public static final RegistryObject<Block> CRATE_IRON = registerBlock("storage/crate_iron",
            () -> new BlockStorageCrate(BlockStorageCrate.createPropertiesMetal()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/crate_iron_side", "storage/crate_iron_top", "storage/crate_iron_top");

    public static final RegistryObject<Block> MASS_STORAGE_0 = registerBlock("mass_storage_0",
            () -> new MassStorage(10_000), BlockModel.CUBE_FRONT_SIDE_HORIZONTAL, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "mass_storage_front_iron", "mass_storage_side_iron", "mass_storage_top_iron", "mass_storage_top_iron");

    public static final RegistryObject<Block> MASS_STORAGE_1 = registerBlock("mass_storage_1",
            () -> new MassStorage(100_000), BlockModel.CUBE_FRONT_SIDE_HORIZONTAL, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "mass_storage_front_desh", "mass_storage_side_desh", "mass_storage_top_desh", "mass_storage_top_desh");

    public static final RegistryObject<Block> MASS_STORAGE_2 = registerBlock("mass_storage_2",
            () -> new MassStorage(1_000_000), BlockModel.CUBE_FRONT_SIDE_HORIZONTAL, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "mass_storage_front", "mass_storage_side", "mass_storage_top", "mass_storage_top");

    public static final RegistryObject<Block> MASS_STORAGE_3 = registerBlock("mass_storage_3",
            () -> new MassStorage(100), BlockModel.CUBE_FRONT_SIDE_HORIZONTAL, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "mass_storage_front_wood", "mass_storage_side_wood", "mass_storage_top_wood", "mass_storage_top_wood");

    public static final RegistryObject<Block> CRATE_STEEL = registerBlock("storage/crate_steel",
            () -> new BlockStorageCrate(BlockStorageCrate.createPropertiesMetal()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/crate_steel_side", "storage/crate_steel_top", "storage/crate_steel_top");

    public static final RegistryObject<Block> CRATE_DESH = registerBlock("storage/crate_desh",
            () -> new BlockStorageCrate(BlockStorageCrate.createPropertiesMetal()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/crate_desh_side", "storage/crate_desh_top", "storage/crate_desh_top");

    public static final RegistryObject<Block> CRATE_TUNGSTEN = registerBlock("storage/crate_tungsten",
            () -> new BlockStorageCrateTungsten(BlockStorageCrate.createPropertiesTungsten()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/crate_tungsten_side", "storage/crate_tungsten_top", "storage/crate_tungsten_top");

    public static final RegistryObject<Block> CRATE_TEMPLATE = registerBlock("storage/crate_template",
            () -> new BlockStorageCrate(BlockStorageCrate.createPropertiesMetal()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> SAFE = registerBlock("storage/safe",
            () -> new BlockStorageCrate(BlockStorageCrate.createPropertiesSafe()),
            BlockModel.CUBE_FRONT_SIDE_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "storage/safe_front", "storage/safe_side", "storage/safe_side", "storage/safe_side");

    public static final RegistryObject<Block> MUSH_BLOCK = registerBlock("mush_block",
            () -> new BlockStorageCrate(BlockStorageCrate.createPropertiesMetal()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> MUSH_BLOCK_STEM = registerBlock("mush_block_stem",
            () -> new BlockStorageCrate(BlockStorageCrate.createPropertiesMetal()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> BLOCK_FALLOUT = registerBlock("block_fallout",
            () -> new BlockHazardFalling(BlockHazardFalling.createProperties(MapColor.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.STONE),
            "ash");

    public static final RegistryObject<Block> GLASS_BORON = registerBlock("glass_boron",
            () -> new BlockNTMGlass(BlockNTMGlass.createProperties(MapColor.COLOR_CYAN, 0.3F), false),
            BlockModel.CT_TRANSLUCENT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "glass_boron");

    public static final RegistryObject<Block> GLASS_LEAD = registerBlock("glass_lead",
            () -> new BlockNTMGlass(BlockNTMGlass.createProperties(MapColor.COLOR_GRAY, 0.3F), false),
            BlockModel.CT_TRANSLUCENT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "glass_lead");

    public static final RegistryObject<Block> GLASS_URANIUM = registerBlock("glass_uranium",
            () -> new BlockNTMGlass(BlockNTMGlass.createProperties(MapColor.COLOR_GREEN, 0.3F), false, 5),
            BlockModel.CT_TRANSLUCENT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "glass_uranium");

    public static final RegistryObject<Block> GLASS_TRINITITE = registerBlock("glass_trinitite",
            () -> new BlockNTMGlass(BlockNTMGlass.createProperties(MapColor.COLOR_LIGHT_GREEN, 0.3F), false, 5),
            BlockModel.CT_TRANSLUCENT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "glass_trinitite");

    public static final RegistryObject<Block> GLASS_POLONIUM = registerBlock("glass_polonium",
            () -> new BlockNTMGlass(BlockNTMGlass.createProperties(MapColor.COLOR_PURPLE, 0.3F), false, 5),
            BlockModel.CT_TRANSLUCENT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "glass_polonium");

    public static final RegistryObject<Block> GLASS_ASH = registerBlock("glass_ash",
            () -> new BlockNTMGlass(BlockNTMGlass.createProperties(MapColor.COLOR_GRAY, 3.0F), false),
            BlockModel.CT_TRANSLUCENT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "glass_ash");

    public static final RegistryObject<Block> GLASS_QUARTZ = registerBlock("glass_quartz",
            () -> new BlockNTMGlass(BlockNTMGlass.createProperties(MapColor.QUARTZ, 1.0F, 40.0F, SoundType.GLASS), false),
            BlockModel.CT_TRANSLUCENT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "glass_quartz");

    public static final RegistryObject<Block> GLASS_POLARIZED = registerBlock("glass_polarized",
            () -> new BlockNTMGlass(BlockNTMGlass.createProperties(MapColor.COLOR_BLACK, 0.3F), false),
            BlockModel.CT_TRANSLUCENT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "glass_polarized");

    public static final RegistryObject<Block> BLOCK_METEOR_TREASURE = registerBlock("block_meteor_treasure",
            () -> new BlockMeteoriteTreasure(BlockBehaviour.Properties.of().noLootTable()),
            BlockModel.CUBE_ALL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_meteor_treasure");

    // Новая поленница, независимо от старых графитовых блоков.
    public static final RegistryObject<Block> PILE_BRICK = registerBlock("pile_brick",
            () -> new BlockPileBrick(BlockPileBrick.createProperties()),
            BlockModel.CUBE_AXIS_TEXTURES, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pile_brick_side", "pile_brick_top", "pile_brick");

    public static final RegistryObject<Block> PILE = registerBlock("pile",
            BlockPile::new, BlockModel.PILE_CT,
            LootInfo.item(() -> ModItems.PILE_BRICK.get(), 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> PILE_MK2_LOADER = registerBlock("pile_device_loader",
            () -> new BlockPileDevice(PileDeviceKind.LOADER), BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "block_graphite");

    public static final RegistryObject<Block> PILE_MK2_VENT = registerBlock("pile_device_vent",
            () -> new BlockPileDevice(PileDeviceKind.VENT), BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "block_graphite");

    public static final RegistryObject<Block> PILE_MK2_CONTROL = registerBlock("pile_device_control",
            () -> new BlockPileDevice(PileDeviceKind.CONTROL), BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "block_graphite");

    public static final RegistryObject<Block> BLOCK_GRAPHITE = registerBlock("block_graphite",
            () -> new BlockGraphite(BlockGraphite.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "block_graphite");









    public static final RegistryObject<Block> DECO_CRT = registerBlock("deco_crt",
            BlockDecoCRT::new,
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco_crt");

    public static final RegistryObject<Block> SAT_MAPPER = registerBlock("sat/sat_mapper",
            () -> new DecoBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "sat/sat_mapper");

    public static final RegistryObject<Block> SAT_RADAR = registerBlock("sat/sat_radar",
            () -> new DecoBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "sat/sat_radar");

    public static final RegistryObject<Block> SAT_SCANNER = registerBlock("sat/sat_scanner",
            () -> new DecoBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "sat/sat_scanner");

    public static final RegistryObject<Block> SAT_LASER = registerBlock("sat/sat_laser",
            () -> new DecoBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "sat/sat_laser");

    public static final RegistryObject<Block> SAT_FOEQ = registerBlock("sat/sat_foeq",
            () -> new DecoBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "sat/sat_foeq");

    public static final RegistryObject<Block> SAT_RESONATOR = registerBlock("sat/sat_resonator",
            () -> new DecoBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "sat/sat_resonator");

    public static final RegistryObject<Block> SAT_DOCK = registerBlock("sat/sat_dock",
            () -> new MachineSatDock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .noLootTable()
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "sat/sat_dock");

    public static final RegistryObject<Block> TEKTITE = registerBlock("tektite",
            () -> new BlockGeneric(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.WOOD),
            "tektite");

    public static final RegistryObject<Block> ORE_TEKTITE_OSMIRIDIUM = registerBlock("ore_tektite_osmiridium",
            () -> new BlockGeneric(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.RAW_OSMIRIDIUM, 1, 1),
            ToolInfo.shovel(ToolInfo.ToolLevel.WOOD),
            "ore_tektite_osmiridium");

    public static final RegistryObject<Block> NTM_DIRT = registerBlock("ntm_dirt",
            BlockNTMDirt::new,
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.WOOD),
            "ntm_dirt");

    public static final RegistryObject<Block> PRIBRIS = registerBlock("rbmk/rbmk_debris",
            RBMKDebris::new,
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "rbmk/rbmk_debris");

    public static final RegistryObject<Block> PRIBRIS_BURNING = registerBlock("rbmk/rbmk_debris_burning",
            () -> new RBMKDebris(RBMKDebris.Kind.BURNING), BlockModel.CUBE_ALL, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "rbmk/rbmk_debris_burning");
    public static final RegistryObject<Block> PRIBRIS_RADIATING = registerBlock("rbmk/rbmk_debris_radiating",
            () -> new RBMKDebris(RBMKDebris.Kind.RADIATING), BlockModel.CUBE_ALL, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "rbmk/rbmk_debris_radiating");

    public static final RegistryObject<Block> PRIBRIS_DIGAMMA = registerBlock("rbmk/rbmk_debris_digamma",
            () -> new RBMKDebris(RBMKDebris.Kind.DIGAMMA), BlockModel.CUBE_ALL, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "rbmk/rbmk_debris_digamma");

    public static final RegistryObject<Block> REACTOR_ZIRNOX = registerBlock("reactor_zirnox",
            () -> new ReactorZirnox(ReactorZirnox.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "reactor_zirnox");

    public static final RegistryObject<Block> ZIRNOX_DESTROYED = registerBlock("zirnox_destroyed",
            () -> new ZirnoxDestroyed(ZirnoxDestroyed.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "zirnox_destroyed");

    public static final RegistryObject<Block> MACHINE_BATTERY_SOCKET = registerBlock("machine_battery_socket",
            () -> new com.hbm.blocks.network.MachineBatterySocket(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(5F, 10F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/battery_socket", "machines/battery_socket");

    public static final RegistryObject<Block> MACHINE_BATTERY_REDD = registerBlock("machine_battery_redd",
            () -> new com.hbm.blocks.network.MachineBatteryREDD(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(5F, 10F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/fensu2", "machines/fensu2");

    public static final RegistryObject<Block> RADIO_AUTOCAL = registerBlock("radio_autocal",
            () -> new RadioAutocal(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(3F, 10F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/autocal", "network/autocal");

    public static final RegistryObject<Block> FLOW_CONTROL_PUMP = registerBlock("flow_control_pump",
            () -> new FlowControlPump(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(5F, 10F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/flow_control_pump", "network/flow_control_pump");

    public static final RegistryObject<Block> NETWORK_SEPARATOR = registerBlock("network_separator",
            () -> new com.hbm.blocks.network.BlockNetworkSeparator(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(5F, 10F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/network_separator", "network/network_separator");

    public static final RegistryObject<Block> RED_PYLON = registerBlock("red_pylon",
            () -> new PowerPylon(PowerPylon.Kind.SMALL, false),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/pylon", "network/pylon");

    public static final RegistryObject<Block> RED_PYLON_STEEL = registerBlock("red_pylon_steel",
            () -> new PowerPylon(PowerPylon.Kind.SMALL, true),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/pylon", "network/pylon_steel");

    public static final RegistryObject<Block> RED_PYLON_MEDIUM_WOOD = registerBlock("red_pylon_medium_wood",
            () -> new PowerPylon(PowerPylon.Kind.MEDIUM, false),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/pylon_medium", "network/pylon_medium");

    public static final RegistryObject<Block> RED_PYLON_MEDIUM_WOOD_TRANSFORMER = registerBlock("red_pylon_medium_wood_transformer",
            () -> new PowerPylon(PowerPylon.Kind.MEDIUM_TRANSFORMER, false),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/pylon_medium", "network/pylon_medium");

    public static final RegistryObject<Block> RED_PYLON_MEDIUM_STEEL = registerBlock("red_pylon_medium_steel",
            () -> new PowerPylon(PowerPylon.Kind.MEDIUM, true),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/pylon_medium", "network/pylon_medium_steel");

    public static final RegistryObject<Block> RED_PYLON_MEDIUM_STEEL_TRANSFORMER = registerBlock("red_pylon_medium_steel_transformer",
            () -> new PowerPylon(PowerPylon.Kind.MEDIUM_TRANSFORMER, true),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/pylon_medium", "network/pylon_medium_steel");

    public static final RegistryObject<Block> RED_PYLON_LARGE = registerBlock("machines/pylon_large",
            () -> new com.hbm.blocks.network.LargePylon(Block.Properties.of().strength(5.0F, 6.0F).noOcclusion()),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/pylon_large");

    public static final RegistryObject<Block> SUBSTATION = registerBlock("substation",
            () -> new com.hbm.blocks.network.BlockSubstation(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(5F, 10F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops().noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "network/substation", "network/substation");

    public static final RegistryObject<Block> MACHINE_CONVERTER_RF_HE = registerBlock("machine_converter_rf_he",
            () -> new MachineEnergyConverter(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(5F, 10F).sound(SoundType.METAL).requiresCorrectToolForDrops(), false),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machine_converter_rf_he");

    public static final RegistryObject<Block> MACHINE_CONVERTER_HE_RF = registerBlock("machine_converter_he_rf",
            () -> new MachineEnergyConverter(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(5F, 10F).sound(SoundType.METAL).requiresCorrectToolForDrops(), true),
            BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machine_converter_he_rf");

    public static final RegistryObject<Block> CAPACITOR_COPPER = registerBlock("capacitor_copper",
            () -> new MachineCapacitor(Block.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL), 1_000_000L),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "capacitor", "capacitor_copper_side");

    public static final RegistryObject<Block> TESLA = registerBlock("tesla",
            () -> new MachineTesla(MachineTesla.createProperties()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "tesla");

    public static final RegistryObject<Block> METEOR_SPAWNER = registerBlock("meteor_spawner",
            BlockMeteorSpawner::new, BlockModel.CUBE_TOP_BOTTOM,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "meteor_spawner_side", "meteor_spawner_top", "meteor_polished");

    public static final RegistryObject<Block> METEOR_BATTERY = registerBlock("meteor_battery",
            () -> new BlockPillar(Block.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 360.0F)
                    .sound(SoundType.STONE)),
            BlockModel.PILLAR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "meteor_spawner_side", "meteor_power");

    public static final RegistryObject<Block> PINK_LOG = registerBlock("pink_log",
            () -> new BlockPinkLog(BlockPinkLog.createProperties()),
            BlockModel.PILLAR,
            LootInfo.self(),
            ToolInfo.axe(ToolInfo.ToolLevel.WOOD),
            "oak_log", "pink_log");

    public static final RegistryObject<Block> DECO_LOOT = registerBlock("deco_loot",
            () -> new BlockLoot(BlockLoot.createProperties()),
            BlockModel.AIR,
            ToolInfo.none());

    public static final RegistryObject<Block> LAUNCH_PAD = registerBlock("launch_pad",
            () -> new LaunchPad(Block.Properties.of().noLootTable()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "launch_pad");

    public static final RegistryObject<Block> LAUNCH_PAD_LAMBDA = registerBlock("machines/launch_pad_lambda",
            () -> new com.hbm.blocks.machine.LaunchPadLambda(BlockGeneric.createMetalProperties(MapColor.METAL, 5.0F, 10.0F).noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/launch_pad_lambda");

    public static final RegistryObject<Block> LAUNCH_PAD_SOYUZ = registerBlock("machines/launch_pad_soyuz",
            () -> new com.hbm.blocks.machine.LaunchPadSoyuz(BlockGeneric.createMetalProperties(MapColor.METAL, 5.0F, 10.0F).noLootTable()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/launch_pad_soyuz");

    public static final RegistryObject<Block> LAUNCH_PAD_LARGE = registerBlock("machines/launch_pad_large",
            () -> new LaunchPadLarge(BlockGeneric.createMetalProperties(MapColor.METAL, 5.0F, 10.0F).noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/launch_pad_large");

    public static final RegistryObject<Block> MACHINE_RADAR = registerBlock("machines/machine_radar",
            () -> new MachineRadar(MachineRadar.createProperties()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_radar");

    public static final RegistryObject<Block> RADAR_SCREEN = registerBlock("machines/radar_screen",
            () -> new MachineRadarScreen(MachineRadarScreen.createProperties().noLootTable()),
            BlockModel.STATIC_OBJ,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/radar_screen");

    public static final RegistryObject<Block> MACHINE_TELEPORTER = registerBlock("machines/machine_teleporter",
            () -> new MachineTeleporter(MachineTeleporter.createProperties()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_teleporter_side", "machines/machine_teleporter_top", "machines/machine_teleporter_bottom");

    public static final RegistryObject<Block> GEIGER = registerBlock("geiger",
            () -> new GeigerCounter(GeigerCounter.createProperties()),
            BlockModel.MODEL_ITEM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "geiger");

    public static final RegistryObject<Block> SOLAR_MIRROR = registerBlock("machines/solar_mirror",
            () -> new SolarMirror(SolarMirror.createProperties()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/solar_mirror");

    public static final RegistryObject<Block> MACHINE_SOLAR_BOILER = registerBlock("machines/machine_solar_boiler",
            () -> new MachineSolarBoiler(MachineSolarBoiler.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_solar_boiler");

    public static final RegistryObject<Block> REBAR = registerBlock("rebar",
            () -> new BlockRebar(BlockRebar.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "rebar");

    public static final RegistryObject<Block> PLANT_FLOWER_FOXGLOVE = registerBlock("plant_flower_foxglove",
            () -> new BlockNTMFlower(BlockNTMFlower.createProperties(), BlockNTMFlower.FlowerVariant.FOXGLOVE),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_flower_foxglove");

    public static final RegistryObject<Block> PLANT_FLOWER_TOBACCO = registerBlock("plant_flower_tobacco",
            () -> new BlockNTMFlower(BlockNTMFlower.createProperties(), BlockNTMFlower.FlowerVariant.TOBACCO),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_flower_tobacco");

    public static final RegistryObject<Block> PLANT_FLOWER_NIGHTSHADE = registerBlock("plant_flower_nightshade",
            () -> new BlockNTMFlower(BlockNTMFlower.createProperties(), BlockNTMFlower.FlowerVariant.NIGHTSHADE),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_flower_nightshade");

    public static final RegistryObject<Block> PLANT_FLOWER_WEED = registerBlock("plant_flower_weed",
            () -> new BlockNTMFlower(BlockNTMFlower.createProperties(), BlockNTMFlower.FlowerVariant.WEED),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_flower_weed");

    public static final RegistryObject<Block> PLANT_FLOWER_CD0 = registerBlock("plant_flower_cd0",
            () -> new BlockNTMFlower(BlockNTMFlower.createProperties(), BlockNTMFlower.FlowerVariant.CD0),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_flower_cd0");

    public static final RegistryObject<Block> PLANT_FLOWER_CD1 = registerBlock("plant_flower_cd1",
            () -> new BlockNTMFlower(BlockNTMFlower.createProperties(), BlockNTMFlower.FlowerVariant.CD1),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_flower_cd1");

    public static final RegistryObject<Block> PLANT_DEAD_GENERIC = registerBlock("plant_dead_generic",
            () -> new BlockDeadPlant(BlockDeadPlant.createProperties()),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_dead_generic");

    public static final RegistryObject<Block> PLANT_DEAD_GRASS = registerBlock("plant_dead_grass",
            () -> new BlockDeadPlant(BlockDeadPlant.createProperties()),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_dead_grass");

    public static final RegistryObject<Block> PLANT_DEAD_FLOWER = registerBlock("plant_dead_flower",
            () -> new BlockDeadPlant(BlockDeadPlant.createProperties()),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_dead_flower");

    public static final RegistryObject<Block> PLANT_DEAD_BIGFLOWER = registerBlock("plant_dead_bigflower",
            () -> new BlockDeadPlant(BlockDeadPlant.createProperties()),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_dead_bigflower");

    public static final RegistryObject<Block> PLANT_DEAD_FERN = registerBlock("plant_dead_fern",
            () -> new BlockDeadPlant(BlockDeadPlant.createProperties()),
            BlockModel.PLANT,
            LootInfo.self(),
            ToolInfo.none(),
            "plant_dead_fern");

    public static final RegistryObject<Block> PLUSHIE = registerBlock("plushie",
            () -> new BlockPlushie(BlockPlushie.createProperties()),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.none(),
            "plushie");

    public static final RegistryObject<Block> SNOWGLOBE = registerBlock("snowglobe",
            () -> new BlockSnowglobe(BlockSnowglobe.createProperties()),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.none(),
            "snowglobe");

    public static final RegistryObject<Block> STRUCT_LAUNCHER = registerBlock("struct_launcher",
            () -> new BlockGeneric(BlockGeneric.createMetalProperties(MapColor.METAL, 5.0F, 10.0F)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "struct_launcher");

    public static final RegistryObject<Block> STRUCT_SCAFFOLD = registerBlock("struct_scaffold",
            () -> new BlockGeneric(BlockGeneric.createMetalProperties(MapColor.METAL, 5.0F, 10.0F)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "struct_scaffold");

    public static final RegistryObject<Block> STRUCT_LAUNCHER_CORE = registerBlock("struct_launcher_core",
            () -> new BlockStruct(BlockStruct.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "struct_launcher_core");

    public static final RegistryObject<Block> STRUCT_LAUNCHER_CORE_LARGE = registerBlock("struct_launcher_core_large",
            () -> new BlockStruct(BlockStruct.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "struct_launcher_core_large");

    public static final RegistryObject<Block> COMPACT_LAUNCHER = registerBlock("machines/compact_launcher",
            () -> new CompactLauncher(BlockGeneric.createMetalProperties(MapColor.METAL, 5.0F, 10.0F).noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/compact_launcher");

    public static final RegistryObject<Block> LAUNCH_TABLE = registerBlock("machines/launch_table",
            () -> new LaunchTable(BlockGeneric.createMetalProperties(MapColor.METAL, 5.0F, 10.0F).noLootTable()),
            BlockModel.MULTIBLOCK_NO_ITEM,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/launch_table");

    public static final RegistryObject<Block> LAUNCH_PAD_RUSTED = registerBlock("machines/launch_pad_rusted",
            () -> new LaunchPadRusted(BlockGeneric.createMetalProperties(MapColor.METAL, 5.0F, 10.0F).noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/launch_pad_silo", "machines/launch_pad_rusted");

    public static final RegistryObject<Block> GEYSIR_WATER = registerBlock("geysir_water",
            () -> new BlockGeysir(BlockGeysir.createProperties(BlockGeysir.GeyserType.WATER), BlockGeysir.GeyserType.WATER),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "geysir_stone");

    public static final RegistryObject<Block> GEYSIR_CHLORINE = registerBlock("geysir_chlorine",
            () -> new BlockGeysir(BlockGeysir.createProperties(BlockGeysir.GeyserType.CHLORINE), BlockGeysir.GeyserType.CHLORINE),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "geysir_stone");

    public static final RegistryObject<Block> GEYSIR_VAPOR = registerBlock("geysir_vapor",
            () -> new BlockGeysir(BlockGeysir.createProperties(BlockGeysir.GeyserType.VAPOR), BlockGeysir.GeyserType.VAPOR),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "geysir_stone");

    public static final RegistryObject<Block> GEYSIR_NETHER = registerBlock("geysir_nether",
            () -> new BlockGeysir(BlockGeysir.createProperties(BlockGeysir.GeyserType.NETHER), BlockGeysir.GeyserType.NETHER),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "geysir_nether");

    public static final RegistryObject<Block> MACHINE_AMMO_PRESS = registerBlock("machines/machine_ammo_press",
            () -> new MachineAmmoPress(MachineAmmoPress.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_ammo_press");

    public static final RegistryObject<Block> SAND_BORON = registerBlock("sand_boron",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "sand_boron");

    public static final RegistryObject<Block> SAND_LEAD = registerBlock("sand_lead",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "sand_lead");

    public static final RegistryObject<Block> SAND_URANIUM = registerBlock("sand_uranium",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "sand_uranium");

    public static final RegistryObject<Block> SAND_POLONIUM = registerBlock("sand_polonium",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "sand_polonium");

    public static final RegistryObject<Block> SAND_QUARTZ = registerBlock("sand_quartz",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "sand_quartz");

    public static final RegistryObject<Block> DIGAMMA_MATTER = registerBlock("digamma_matter",
            com.hbm.blocks.bomb.DigammaMatter::new, BlockModel.CUBE_ALL);
    public static final RegistryObject<Block> FIRE_DIGAMMA = registerBlock("fire_digamma",
            com.hbm.blocks.bomb.DigammaFlame::new, BlockModel.CROSS);
    public static final RegistryObject<Block> ASH_DIGAMMA = registerBlock("ash_digamma",
            () -> new BlockAshes(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F, 150.0F)
                    .sound(SoundType.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.IRON),
            "ash_digamma");

    public static final RegistryObject<Block> BASALT_SMOOTH = registerBlock("basalt_smooth",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "basalt_smooth");

    public static final RegistryObject<Block> ASPHALT = registerBlock("asphalt",
            () -> new BlockSpeedy(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 120.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE), 1.5D),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "asphalt");

    public static final RegistryObject<Block> ASPHALT_LIGHT = registerBlock("asphalt_light",
            () -> new BlockSpeedy(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 120.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 15), 1.5D),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "asphalt_light");

    // === DUCRETE ===
    public static final RegistryObject<Block> DUCRETE_SMOOTH = registerBlock("ducrete_smooth",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(20.0F, 500.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ducrete");

    public static final RegistryObject<Block> DUCRETE = registerBlock("ducrete",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(20.0F, 500.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ducrete_tile");

    // === BRICK CONCRETE MOSSY ===
    public static final RegistryObject<Block> BRICK_CONCRETE_MOSSY = registerBlock("brick_concrete_mossy",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_mossy");

    // === BRICK DUCRETE ===
    public static final RegistryObject<Block> BRICK_DUCRETE = registerBlock("brick_ducrete",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 750.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_ducrete");

    // === REINFORCED BRICK ===
    public static final RegistryObject<Block> REINFORCED_BRICK = registerBlock("reinforced_brick",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 300.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_brick");

    // === BRICK COMPOUND ===
    public static final RegistryObject<Block> BRICK_COMPOUND = registerBlock("brick_compound",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 400.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_compound");

    // === BRICK FIRE ===
    public static final RegistryObject<Block> BRICK_FIRE = registerBlock("brick_fire",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(5.0F, 35.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_fire");

    public static final RegistryObject<Block> LIGHTSTONE_UNREFINED = registerBlock("lightstone_unrefined",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 15.0F)
                    .lightLevel(state -> 15)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "lightstone_unrefined");

    public static final RegistryObject<Block> LIGHTSTONE_TILE = registerBlock("lightstone_tile",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 15.0F)
                    .lightLevel(state -> 15)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "lightstone_tile");

    public static final RegistryObject<Block> LIGHTSTONE_BRICKS = registerBlock("lightstone_bricks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 15.0F)
                    .lightLevel(state -> 15)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "lightstone_bricks");

    public static final RegistryObject<Block> LIGHTSTONE_BRICKS_CHISELED = registerBlock("lightstone_bricks_chiseled",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 15.0F)
                    .lightLevel(state -> 15)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "lightstone_bricks_chiseled");

    public static final RegistryObject<Block> LIGHTSTONE_CHISELED = registerBlock("lightstone_chiseled",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 15.0F)
                    .lightLevel(state -> 15)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "lightstone_chiseled");


    public static final RegistryObject<Block> CONCRETE_SMOOTH_STAIRS = registerBlock("concrete_smooth_stairs",
            () -> new StairBlockNTM(() -> CONCRETE_SMOOTH.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 140.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_smooth");

    public static final RegistryObject<Block> CONCRETE_STAIRS = registerBlock("concrete_stairs",
            () -> new StairBlockNTM(() -> CONCRETE.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 140.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete");

    public static final RegistryObject<Block> CONCRETE_ASBESTOS_STAIRS = registerBlock("concrete_asbestos_stairs",
            () -> new StairBlockNTM(() -> CONCRETE_ASBESTOS.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 150.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_asbestos");

    public static final RegistryObject<Block> DUCRETE_SMOOTH_STAIRS = registerBlock("ducrete_smooth_stairs",
            () -> new StairBlockNTM(() -> DUCRETE_SMOOTH.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 140.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ducrete_smooth");

    public static final RegistryObject<Block> DUCRETE_STAIRS = registerBlock("ducrete_stairs",
            () -> new StairBlockNTM(() -> DUCRETE.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 140.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ducrete");

    public static final RegistryObject<Block> BRICK_CONCRETE_STAIRS = registerBlock("brick_concrete_stairs",
            () -> new StairBlockNTM(() -> BRICK_CONCRETE.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 160.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete");

    public static final RegistryObject<Block> BRICK_CONCRETE_MOSSY_STAIRS = registerBlock("brick_concrete_mossy_stairs",
            () -> new StairBlockNTM(() -> BRICK_CONCRETE_MOSSY.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 160.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_mossy");

    public static final RegistryObject<Block> BRICK_CONCRETE_CRACKED_STAIRS = registerBlock("brick_concrete_cracked_stairs",
            () -> new StairBlockNTM(() -> BRICK_CONCRETE_CRACKED.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 160.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_cracked");

    public static final RegistryObject<Block> BRICK_CONCRETE_BROKEN_STAIRS = registerBlock("brick_concrete_broken_stairs",
            () -> new StairBlockNTM(() -> BRICK_CONCRETE_BROKEN.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 45.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_broken");

    public static final RegistryObject<Block> BRICK_DUCRETE_STAIRS = registerBlock("brick_ducrete_stairs",
            () -> new StairBlockNTM(() -> BRICK_DUCRETE.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 160.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_ducrete");

    public static final RegistryObject<Block> REINFORCED_STONE_STAIRS = registerBlock("reinforced_stone_stairs",
            () -> new StairBlockNTM(() -> REINFORCED_STONE.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 100.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_stone");

    public static final RegistryObject<Block> REINFORCED_BRICK_STAIRS = registerBlock("reinforced_brick_stairs",
            () -> new StairBlockNTM(() -> REINFORCED_BRICK.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 160.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_brick");

    public static final RegistryObject<Block> BRICK_OBSIDIAN_STAIRS = registerBlock("brick_obsidian_stairs",
            () -> new StairBlockNTM(() -> BRICK_OBSIDIAN.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 120.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "brick_obsidian");

    public static final RegistryObject<Block> BRICK_LIGHT_STAIRS = registerBlock("brick_light_stairs",
            () -> new StairBlockNTM(() -> BRICK_LIGHT.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(5.0F, 20.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_light");

    public static final RegistryObject<Block> BRICK_COMPOUND_STAIRS = registerBlock("brick_compound_stairs",
            () -> new StairBlockNTM(() -> BRICK_COMPOUND.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 160.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_compound");

    public static final RegistryObject<Block> BRICK_ASBESTOS_STAIRS = registerBlock("brick_asbestos_stairs",
            () -> new StairBlockNTM(() -> BRICK_ASBESTOS.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.SNOW)
                            .strength(5.0F, 1000.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_asbestos");

    public static final RegistryObject<Block> BRICK_FIRE_STAIRS = registerBlock("brick_fire_stairs",
            () -> new StairBlockNTM(() -> BRICK_FIRE.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 160.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_fire");

    public static final RegistryObject<Block> ASPHALT_STAIRS = registerBlock("asphalt_stairs",
            () -> new StairBlockNTM(() -> ASPHALT.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(15.0F, 140.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "asphalt");

    public static final RegistryObject<Block> LIGHTSTONE_TILE_STAIRS = registerBlock("lightstone_tile_stairs",
            () -> new StairBlockNTM(() -> LIGHTSTONE_TILE.get().defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(2.0F, 15.0F)
                            .lightLevel(state -> 15)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "lightstone_tile");

    public static final RegistryObject<Block> LIGHTSTONE_BRICKS_STAIRS = registerBlock("lightstone_bricks_stairs",
            () -> new StairBlockNTM(() -> LIGHTSTONE_BRICKS.get().defaultBlockState(), StairBlockNTM.createProperties()),
            BlockModel.STAIRS,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "lightstone_bricks");

    public static final RegistryObject<Block> DUNGEON_SPAWNER = registerBlock("dungeon_spawner",
            () -> new DungeonSpawner(BlockBehaviour.Properties.of().noLootTable()
                    .mapColor(MapColor.STONE)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.NONE),
            "dungeon_spawner");

    public static final RegistryObject<Block> SKELETON_HOLDER = registerBlock("skeleton_holder",
            () -> new BlockSkeletonHolder(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 15.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BONE_BLOCK)),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "skeleton_holder");

    public static final RegistryObject<Block> BARBED_WIRE = registerBlock("barbed_wire",
            () -> new BarbedWire(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "barbed_wire");

    public static final RegistryObject<Block> BARBED_WIRE_FIRE = registerBlock("barbed_wire_fire",
            () -> new BarbedWire(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "barbed_wire");

    public static final RegistryObject<Block> BARBED_WIRE_POISON = registerBlock("barbed_wire_poison",
            () -> new BarbedWire(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "barbed_wire");

    public static final RegistryObject<Block> BARBED_WIRE_ACID = registerBlock("barbed_wire_acid",
            () -> new BarbedWire(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "barbed_wire");

    public static final RegistryObject<Block> BARBED_WIRE_WITHER = registerBlock("barbed_wire_wither",
            () -> new BarbedWire(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "barbed_wire");

    public static final RegistryObject<Block> BARBED_WIRE_ULTRA_DEATH = registerBlock("barbed_wire_ultradeath",
            () -> new BarbedWire(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "barbed_wire");

    public static final RegistryObject<Block> CONCRETE_BRICK_SLAB_BRICK_CONCRETE = registerBlock("concrete_brick_slab_brick_concrete",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete");

    public static final RegistryObject<Block> CONCRETE_BRICK_SLAB_BRICK_CONCRETE_MOSSY = registerBlock("concrete_brick_slab_brick_concrete_mossy",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_mossy");

    public static final RegistryObject<Block> CONCRETE_BRICK_SLAB_BRICK_CONCRETE_CRACKED = registerBlock("concrete_brick_slab_brick_concrete_cracked",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_cracked");

    public static final RegistryObject<Block> CONCRETE_BRICK_SLAB_BRICK_CONCRETE_BROKEN = registerBlock("concrete_brick_slab_brick_concrete_broken",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 45.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_broken");

    public static final RegistryObject<Block> CONCRETE_BRICK_SLAB_BRICK_DUCRETE = registerBlock("concrete_brick_slab_brick_ducrete",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_ducrete");

    public static final RegistryObject<Block> CONCRETE_SLAB_CONCRETE_SMOOTH = registerBlock("concrete_slab_concrete_smooth",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_smooth");

    public static final RegistryObject<Block> CONCRETE_SLAB_CONCRETE = registerBlock("concrete_slab_concrete",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete");

    public static final RegistryObject<Block> CONCRETE_SLAB_CONCRETE_ASBESTOS = registerBlock("concrete_slab_concrete_asbestos",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 150.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_asbestos");

    public static final RegistryObject<Block> CONCRETE_SLAB_DUCRETE_SMOOTH = registerBlock("concrete_slab_ducrete_smooth",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ducrete_smooth");

    public static final RegistryObject<Block> CONCRETE_SLAB_DUCRETE = registerBlock("concrete_slab_ducrete",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ducrete");

    public static final RegistryObject<Block> CONCRETE_SLAB_ASPHALT = registerBlock("concrete_slab_asphalt",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "asphalt");

    public static final RegistryObject<Block> CONCRETE_DOUBLE_SLAB_CONCRETE_SMOOTH = registerBlock("concrete_double_slab_concrete_smooth",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_smooth");

    public static final RegistryObject<Block> CONCRETE_DOUBLE_SLAB_CONCRETE = registerBlock("concrete_double_slab_concrete",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete");

    public static final RegistryObject<Block> CONCRETE_DOUBLE_SLAB_CONCRETE_ASBESTOS = registerBlock("concrete_double_slab_concrete_asbestos",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 150.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "concrete_asbestos");

    public static final RegistryObject<Block> CONCRETE_DOUBLE_SLAB_DUCRETE_SMOOTH = registerBlock("concrete_double_slab_ducrete_smooth",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ducrete_smooth");

    public static final RegistryObject<Block> CONCRETE_DOUBLE_SLAB_DUCRETE = registerBlock("concrete_double_slab_ducrete",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ducrete");

    public static final RegistryObject<Block> CONCRETE_DOUBLE_SLAB_ASPHALT = registerBlock("concrete_double_slab_asphalt",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 140.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "asphalt");

    public static final RegistryObject<Block> CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE = registerBlock("concrete_brick_double_slab_brick_concrete",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete");

    public static final RegistryObject<Block> CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE_MOSSY = registerBlock("concrete_brick_double_slab_brick_concrete_mossy",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_mossy");

    public static final RegistryObject<Block> CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE_CRACKED = registerBlock("concrete_brick_double_slab_brick_concrete_cracked",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_cracked");

    public static final RegistryObject<Block> CONCRETE_BRICK_DOUBLE_SLAB_BRICK_CONCRETE_BROKEN = registerBlock("concrete_brick_double_slab_brick_concrete_broken",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 45.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_broken");

    public static final RegistryObject<Block> CONCRETE_BRICK_DOUBLE_SLAB_BRICK_DUCRETE = registerBlock("concrete_brick_double_slab_brick_ducrete",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_ducrete");

    public static final RegistryObject<Block> WAND_LOOT = registerBlock("wand_loot",
            () -> new BlockWandLoot(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "wand_loot_side", "wand_loot_top", "wand_loot_top");

    public static final RegistryObject<Block> DECO_PIPE = registerBlock("deco_pipe",
            () -> new BlockPipe(PipeType.NORMAL, PipeColor.DEFAULT, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe", "pipe_side");

    public static final RegistryObject<Block> DECO_PIPE_RUSTED = registerBlock("deco_pipe_rusted",
            () -> new BlockPipe(PipeType.NORMAL, PipeColor.DEFAULT, true),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe", "pipe_side_rusty");

    public static final RegistryObject<Block> DECO_PIPE_GREEN = registerBlock("deco_pipe_green",
            () -> new BlockPipe(PipeType.NORMAL, PipeColor.GREEN, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe", "pipe_side_green");

    public static final RegistryObject<Block> DECO_PIPE_GREEN_RUSTED = registerBlock("deco_pipe_green_rusted",
            () -> new BlockPipe(PipeType.NORMAL, PipeColor.GREEN, true),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe", "pipe_side_green_rusty");

    public static final RegistryObject<Block> DECO_PIPE_RED = registerBlock("deco_pipe_red",
            () -> new BlockPipe(PipeType.NORMAL, PipeColor.RED, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe", "pipe_side_red");

    public static final RegistryObject<Block> DECO_PIPE_MARKED = registerBlock("deco_pipe_marked",
            () -> new BlockPipe(PipeType.NORMAL, PipeColor.MARKED, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe", "pipe_side_marked");

    public static final RegistryObject<Block> DECO_PIPE_RIM = registerBlock("deco_pipe_rim",
            () -> new BlockPipe(PipeType.RIM, PipeColor.DEFAULT, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_rim", "pipe_side");

    public static final RegistryObject<Block> DECO_PIPE_RIM_RUSTED = registerBlock("deco_pipe_rim_rusted",
            () -> new BlockPipe(PipeType.RIM, PipeColor.DEFAULT, true),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_rim", "pipe_side_rusty");

    public static final RegistryObject<Block> DECO_PIPE_RIM_GREEN = registerBlock("deco_pipe_rim_green",
            () -> new BlockPipe(PipeType.RIM, PipeColor.GREEN, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_rim", "pipe_side_green");

    public static final RegistryObject<Block> DECO_PIPE_RIM_GREEN_RUSTED = registerBlock("deco_pipe_rim_green_rusted",
            () -> new BlockPipe(PipeType.RIM, PipeColor.GREEN, true),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_rim", "pipe_side_green_rusty");

    public static final RegistryObject<Block> DECO_PIPE_RIM_RED = registerBlock("deco_pipe_rim_red",
            () -> new BlockPipe(PipeType.RIM, PipeColor.RED, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_rim", "pipe_side_red");

    public static final RegistryObject<Block> DECO_PIPE_RIM_MARKED = registerBlock("deco_pipe_rim_marked",
            () -> new BlockPipe(PipeType.RIM, PipeColor.MARKED, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_rim", "pipe_side_marked");

    public static final RegistryObject<Block> DECO_PIPE_QUAD = registerBlock("deco_pipe_quad",
            () -> new BlockPipe(PipeType.QUAD, PipeColor.DEFAULT, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_quad", "pipe_side");

    public static final RegistryObject<Block> DECO_PIPE_QUAD_RUSTED = registerBlock("deco_pipe_quad_rusted",
            () -> new BlockPipe(PipeType.QUAD, PipeColor.DEFAULT, true),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_quad", "pipe_side_rusty");

    public static final RegistryObject<Block> DECO_PIPE_QUAD_GREEN = registerBlock("deco_pipe_quad_green",
            () -> new BlockPipe(PipeType.QUAD, PipeColor.GREEN, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_quad", "pipe_side_green");

    public static final RegistryObject<Block> DECO_PIPE_QUAD_GREEN_RUSTED = registerBlock("deco_pipe_quad_green_rusted",
            () -> new BlockPipe(PipeType.QUAD, PipeColor.GREEN, true),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_quad", "pipe_side_green_rusty");

    public static final RegistryObject<Block> DECO_PIPE_QUAD_RED = registerBlock("deco_pipe_quad_red",
            () -> new BlockPipe(PipeType.QUAD, PipeColor.RED, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_quad", "pipe_side_red");

    public static final RegistryObject<Block> DECO_PIPE_QUAD_MARKED = registerBlock("deco_pipe_quad_marked",
            () -> new BlockPipe(PipeType.QUAD, PipeColor.MARKED, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_quad", "pipe_side_marked");

    public static final RegistryObject<Block> DECO_PIPE_FRAMED = registerBlock("deco_pipe_framed",
            () -> new BlockPipe(PipeType.FRAMED, PipeColor.DEFAULT, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_framed", "pipe_side");

    public static final RegistryObject<Block> DECO_PIPE_FRAMED_RUSTED = registerBlock("deco_pipe_framed_rusted",
            () -> new BlockPipe(PipeType.FRAMED, PipeColor.DEFAULT, true),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_framed", "pipe_side_rusty");

    public static final RegistryObject<Block> DECO_PIPE_FRAMED_GREEN = registerBlock("deco_pipe_framed_green",
            () -> new BlockPipe(PipeType.FRAMED, PipeColor.GREEN, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_framed", "pipe_side_green");

    public static final RegistryObject<Block> DECO_PIPE_FRAMED_GREEN_RUSTED = registerBlock("deco_pipe_framed_green_rusted",
            () -> new BlockPipe(PipeType.FRAMED, PipeColor.GREEN, true),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_framed", "pipe_side_green_rusty");

    public static final RegistryObject<Block> DECO_PIPE_FRAMED_RED = registerBlock("deco_pipe_framed_red",
            () -> new BlockPipe(PipeType.FRAMED, PipeColor.RED, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_framed", "pipe_side_red");

    public static final RegistryObject<Block> DECO_PIPE_FRAMED_MARKED = registerBlock("deco_pipe_framed_marked",
            () -> new BlockPipe(PipeType.FRAMED, PipeColor.MARKED, false),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pipe_framed", "pipe_side_marked");

    public static final RegistryObject<Block> BRICK_SLAB_REINFORCED_STONE = registerBlock("brick_slab_reinforced_stone",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_stone");

    public static final RegistryObject<Block> BRICK_SLAB_REINFORCED_BRICK = registerBlock("brick_slab_reinforced_brick",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_brick");

    public static final RegistryObject<Block> BRICK_SLAB_BRICK_OBSIDIAN = registerBlock("brick_slab_brick_obsidian",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_obsidian");

    public static final RegistryObject<Block> BRICK_SLAB_BRICK_LIGHT = registerBlock("brick_slab_brick_light",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_light");

    public static final RegistryObject<Block> BRICK_SLAB_BRICK_COMPOUND = registerBlock("brick_slab_brick_compound",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_compound");

    public static final RegistryObject<Block> BRICK_SLAB_BRICK_ASBESTOS = registerBlock("brick_slab_brick_asbestos",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 150.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_asbestos");

    public static final RegistryObject<Block> BRICK_SLAB_BRICK_FIRE = registerBlock("brick_slab_brick_fire",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_fire");

    // === BRICK DOUBLE SLAB ===
    public static final RegistryObject<Block> BRICK_DOUBLE_SLAB_REINFORCED_STONE = registerBlock("brick_double_slab_reinforced_stone",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_stone");

    public static final RegistryObject<Block> BRICK_DOUBLE_SLAB_REINFORCED_BRICK = registerBlock("brick_double_slab_reinforced_brick",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_brick");

    public static final RegistryObject<Block> BRICK_DOUBLE_SLAB_BRICK_OBSIDIAN = registerBlock("brick_double_slab_brick_obsidian",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_obsidian");

    public static final RegistryObject<Block> BRICK_DOUBLE_SLAB_BRICK_LIGHT = registerBlock("brick_double_slab_brick_light",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_light");

    public static final RegistryObject<Block> BRICK_DOUBLE_SLAB_BRICK_COMPOUND = registerBlock("brick_double_slab_brick_compound",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_compound");

    public static final RegistryObject<Block> BRICK_DOUBLE_SLAB_BRICK_ASBESTOS = registerBlock("brick_double_slab_brick_asbestos",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 150.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_asbestos");

    public static final RegistryObject<Block> BRICK_DOUBLE_SLAB_BRICK_FIRE = registerBlock("brick_double_slab_brick_fire",
            () -> new ConcreteSlab(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 160.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)),
            BlockModel.SLAB,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_fire");

    public static final RegistryObject<Block> REINFORCED_GLASS = registerBlock("reinforced_glass",
            () -> new BlockNTMGlass(BlockNTMGlass.createProperties(MapColor.COLOR_GRAY, 2.0F, 25.0F, SoundType.GLASS), false),
            BlockModel.CT_TRANSLUCENT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_glass");

    public static final RegistryObject<Block> RED_WIRE_COATED = registerBlock("red_wire_coated",
            WireCoated::new,
            BlockModel.CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "red_wire_coated");

    public static final RegistryObject<Block> DECO_COMPUTER = registerBlock("deco/deco_computer",
            DecoComputer::new,
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_computer");

    public static final RegistryObject<Block> FENCE_METAL = registerBlock("fence_metal",
            () -> new BlockMetalFence(BlockMetalFence.FenceType.NORMAL),
            BlockModel.MODEL_ITEM_STATIC,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "fence_metal");

    public static final RegistryObject<Block> FENCE_METAL_POST = registerBlock("fence_metal_post",
            () -> new BlockMetalFence(BlockMetalFence.FenceType.POST),
            BlockModel.MODEL_ITEM_STATIC,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "fence_metal_post");

    public static final RegistryObject<Block> MACHINE_FUNNEL = registerBlock("machines/machine_funnel",
            BlockMachineFunnel::new,
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_funnel");

    public static final RegistryObject<Block> REINFORCED_SAND = registerBlock("reinforced_sand",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(15.0F, 40.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_sand");

    public static final RegistryObject<Block> REINFORCED_LIGHT = registerBlock("reinforced_light",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(15.0F, 80.0F)
                    .lightLevel(state -> 15)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_light");

    public static final RegistryObject<Block> SPIKES = registerBlock("spikes",
            () -> new BlockSpikes(BlockSpikes.createProperties()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "spikes");

    public static final RegistryObject<Block> MACHINE_ELECTRIC_FURNACE = registerBlock("machines/machine_electric_furnace",
            () -> new MachineElectricFurnace(MachineElectricFurnace.createProperties()),
            BlockModel.ELECTRIC_FURNACE,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> TURRET_CHEKHOV = registerBlock("turrets/turret_chekhov",
            () -> new com.hbm.blocks.turret.StandardTurretBlock(com.hbm.blocks.turret.StandardTurret.CHEKHOV),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "turrets/turret_chekhov");

    public static final RegistryObject<Block> TURRET_FRIENDLY = registerBlock("turrets/turret_friendly",
            () -> new com.hbm.blocks.turret.StandardTurretBlock(com.hbm.blocks.turret.StandardTurret.FRIENDLY),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "turrets/turret_base_friendly");

    public static final RegistryObject<Block> TURRET_JEREMY = registerBlock("turrets/turret_jeremy",
            () -> new com.hbm.blocks.turret.StandardTurretBlock(com.hbm.blocks.turret.StandardTurret.JEREMY),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "turrets/turret_jeremy");

    public static final RegistryObject<Block> TURRET_TAUON = registerBlock("turrets/turret_tauon",
            () -> new com.hbm.blocks.turret.StandardTurretBlock(com.hbm.blocks.turret.StandardTurret.TAUON),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "turrets/turret_tauon");

    public static final RegistryObject<Block> TURRET_RICHARD = registerBlock("turrets/turret_richard",
            () -> new com.hbm.blocks.turret.StandardTurretBlock(com.hbm.blocks.turret.StandardTurret.RICHARD),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "turrets/turret_richard");

    public static final RegistryObject<Block> TURRET_MAXWELL = registerBlock("turrets/turret_maxwell",
            () -> new com.hbm.blocks.turret.StandardTurretBlock(com.hbm.blocks.turret.StandardTurret.MAXWELL),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "turrets/turret_maxwell");

    public static final RegistryObject<Block> TURRET_FRITZ = registerBlock("turrets/turret_fritz",
            () -> new com.hbm.blocks.turret.StandardTurretBlock(com.hbm.blocks.turret.StandardTurret.FRITZ),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "turrets/turret_fritz");

    public static final RegistryObject<Block> TURRET_ARTY = registerBlock("turrets/turret_arty",
            () -> new com.hbm.blocks.turret.ArtilleryTurretBlock(com.hbm.blocks.turret.StandardTurret.ARTY),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "turrets/turret_arty");

    public static final RegistryObject<Block> TURRET_HIMARS = registerBlock("turrets/turret_himars",
            () -> new com.hbm.blocks.turret.ArtilleryTurretBlock(com.hbm.blocks.turret.StandardTurret.HIMARS),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "turrets/turret_himars");

    public static final RegistryObject<Block> TURRET_HOWARD = registerBlock("turrets/turret_howard",
            () -> new TurretHoward(TurretHoward.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "turrets/turret_howard");

    public static final RegistryObject<Block> TURRET_HOWARD_DAMAGED = registerBlock("turrets/turret_howard_damaged",
            () -> new TurretHowardDamaged(TurretHowardDamaged.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "turrets/turret_howard_damaged", "turrets/turret_howard_rusted");

    public static final RegistryObject<Block> LADDER_STURDY = registerBlock("ladder_sturdy",
            () -> new LadderBlock(BlockBehaviour.Properties.of().strength(0.25F, 2.0F).noOcclusion().sound(SoundType.LADDER)),
            BlockModel.LADDER,
            LootInfo.self(),
            ToolInfo.none(),
            "ladder_sturdy"
    );

    public static final RegistryObject<Block> LADDER_IRON = registerBlock("ladder_iron",
            () -> new LadderBlock(BlockBehaviour.Properties.of().strength(0.25F, 2.0F).noOcclusion().sound(SoundType.LADDER)),
            BlockModel.LADDER,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ladder_iron"
    );

    public static final RegistryObject<Block> LADDER_GOLD = registerBlock("ladder_gold",
            () -> new LadderBlock(BlockBehaviour.Properties.of().strength(0.25F, 2.0F).noOcclusion().sound(SoundType.LADDER)),
            BlockModel.LADDER,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ladder_gold"
    );

    public static final RegistryObject<Block> LADDER_ALUMINIUM = registerBlock("ladder_aluminium",
            () -> new LadderBlock(BlockBehaviour.Properties.of().strength(0.25F, 2.0F).noOcclusion().sound(SoundType.LADDER)),
            BlockModel.LADDER,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ladder_aluminium"
    );

    public static final RegistryObject<Block> LADDER_COPPER = registerBlock("ladder_copper",
            () -> new LadderBlock(BlockBehaviour.Properties.of().strength(0.25F, 2.0F).noOcclusion().sound(SoundType.LADDER)),
            BlockModel.LADDER,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ladder_copper"
    );

    public static final RegistryObject<Block> LADDER_TITANIUM = registerBlock("ladder_titanium",
            () -> new LadderBlock(BlockBehaviour.Properties.of().strength(0.25F, 2.0F).noOcclusion().sound(SoundType.LADDER)),
            BlockModel.LADDER,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ladder_titanium"
    );

    public static final RegistryObject<Block> LADDER_LEAD = registerBlock("ladder_lead",
            () -> new LadderBlock(BlockBehaviour.Properties.of().strength(0.25F, 2.0F).noOcclusion().sound(SoundType.LADDER)),
            BlockModel.LADDER,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "ladder_lead"
    );

    public static final RegistryObject<Block> LADDER_COBALT = registerBlock("ladder_cobalt",
            () -> new LadderBlock(BlockBehaviour.Properties.of().strength(0.25F, 2.0F).noOcclusion().sound(SoundType.LADDER)),
            BlockModel.LADDER,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ladder_cobalt"
    );

    public static final RegistryObject<Block> LADDER_STEEL = registerBlock("ladder_steel",
            () -> new LadderBlock(BlockBehaviour.Properties.of().strength(0.25F, 2.0F).noOcclusion().sound(SoundType.LADDER)),
            BlockModel.LADDER,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "ladder_steel"
    );

    public static final RegistryObject<Block> LADDER_TUNGSTEN = registerBlock("ladder_tungsten",
            () -> new LadderBlock(BlockBehaviour.Properties.of().strength(0.25F, 2.0F).noOcclusion().sound(SoundType.LADDER)),
            BlockModel.LADDER,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.DIAMOND),
            "ladder_tungsten"
    );

    public static final RegistryObject<Block> REINFORCED_LAMP = registerBlock("reinforced_lamp",
            () -> new ReinforcedLamp(ReinforcedLamp.createProperties()),
            BlockModel.CUBE_ALL_SWITCH,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.STONE),
            "reinforced_lamp_off", "reinforced_lamp_on"
    );

    public static final RegistryObject<Block> REINFORCED_GLASS_PANE = registerBlock("reinforced_glass_pane",
            () -> new BlockNTMGlassPane(Block.Properties.of()
                    .strength(2.0F, 25.0F)
                    .noOcclusion()
                    .isValidSpawn((s, l, p, e) -> false)
                    .isRedstoneConductor((s, l, p) -> false)
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false)
                    .sound(SoundType.GLASS),
                    false),
            BlockModel.PANE,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_glass_pane", "reinforced_glass_pane_edge", "translucent"
    );

    public static final RegistryObject<Block> REINFORCED_LAMINATE_PANE = registerBlock("reinforced_laminate_pane",
            () -> new BlockNTMGlassPane(Block.Properties.of()
                    .strength(15.0F, 300.0F)
                    .noOcclusion()
                    .isValidSpawn((s, l, p, e) -> false)
                    .isRedstoneConductor((s, l, p) -> false)
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false)
                    .sound(SoundType.GLASS),
                    true),
            BlockModel.PANE,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "reinforced_laminate_pane", "reinforced_laminate_pane_edge", "translucent"
    );

    public static final RegistryObject<Block> FRACTION_SPACER = registerBlock("machines/fraction_spacer",
            () -> new FractionSpacer(FractionSpacer.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/fraction_spacer");

    public static final RegistryObject<Block> MACHINE_PUREX = registerBlock("machines/machine_purex",
            () -> new MachinePUREX(MachinePUREX.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_purex");

    public static final RegistryObject<Block> MACHINE_SUPERCOMPUTER = registerBlock("machines/machine_supercomputer",
            () -> new MachineSuperComputer(MachineSuperComputer.createProperties()),
            BlockModel.MULTIBLOCK,
            LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_supercomputer");

    public static final RegistryObject<Block> MACHINE_FRACTION_TOWER = registerBlock("machines/machine_fraction_tower",
            () -> new MachineFractionTower(MachineFractionTower.createProperties()),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_fraction_tower");

    public static final RegistryObject<Block> CHARGER = registerBlock("machines/charger",
            () -> new Charger(Charger.createProperties()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/charger");

    public static final RegistryObject<Block> MACHINE_MICROWAVE = registerBlock("machines/machine_microwave",
            () -> new MachineMicrowave(MachineMicrowave.createProperties()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));

    public static final RegistryObject<Block> DECO_TOASTER_IRON = registerBlock("deco/deco_toaster_iron",
            () -> new BlockDecoToaster(BlockDecoToaster.createProperties()),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_toaster", "deco/toaster_iron");

    public static final RegistryObject<Block> DECO_TOASTER_STEEL = registerBlock("deco/deco_toaster_steel",
            () -> new BlockDecoToaster(BlockDecoToaster.createProperties()),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_toaster", "deco/toaster_steel");

    public static final RegistryObject<Block> DECO_TOASTER_WOOD = registerBlock("deco/deco_toaster_wood",
            () -> new BlockDecoToaster(BlockDecoToaster.createProperties()),
            BlockModel.OBJ_MODEL_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "deco/deco_toaster", "deco/toaster_wood");

    public static final RegistryObject<Block> RAIL_WOOD = registerBlock("rail_wood",
            () -> new RailGeneric(BlockBehaviour.Properties.of()
                    .strength(5.0F, 10.0F)
                    .noOcclusion()
                    .sound(SoundType.METAL)),
            BlockModel.RAIL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "rail_wood");

    public static final RegistryObject<Block> RAIL_NARROW = registerBlock("rail_narrow",
            () -> new RailGeneric(BlockBehaviour.Properties.of()
                    .strength(5.0F, 10.0F)
                    .noOcclusion()
                    .sound(SoundType.METAL)),
            BlockModel.RAIL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "rail_narrow");

    public static final RegistryObject<Block> RAIL_HIGHSPEED = registerBlock("rail_highspeed",
            () -> new RailGeneric(BlockBehaviour.Properties.of()
                    .strength(5.0F, 10.0F)
                    .noOcclusion()
                    .sound(SoundType.METAL)),
            BlockModel.RAIL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "rail_highspeed");

    public static final RegistryObject<Block> ORE_OIL_SAND = registerBlock("ore_oil_sand",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F, 1.0F)
                    .sound(SoundType.SAND)),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.WOOD));

    public static final RegistryObject<Block> MACHINE_RTG_GREY = registerBlock("machines/machine_rtg_grey",
            () -> new MachineRTG(MachineRTG.createProperties()),
            BlockModel.STATIC_OBJ,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_rtg", "machines/machine_rtg");

    public static final RegistryObject<Block> STALACTITE_SULFUR = registerBlock("stalactite_sulfur",
            () -> new BlockStalagmite(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(0.5F, 2.0F)
                    .noOcclusion()
                    .noCollission(),
                    true),
            BlockModel.CROSS,
            LootInfo.item(ModItems.SULFUR, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "stalactite_sulfur");

    public static final RegistryObject<Block> STALACTITE_ASBESTOS = registerBlock("stalactite_asbestos",
            () -> new BlockStalagmite(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(0.5F, 2.0F)
                    .noOcclusion()
                    .noCollission(),
                    true),
            BlockModel.CROSS,
            LootInfo.item(ModItems.POWDER_ASBESTOS, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "stalactite_asbestos");

    public static final RegistryObject<Block> STALAGMITE_SULFUR = registerBlock("stalagmite_sulfur",
            () -> new BlockStalagmite(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(0.5F, 2.0F)
                    .noOcclusion()
                    .noCollission(),
                    false),
            BlockModel.CROSS,
            LootInfo.item(ModItems.SULFUR, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "stalagmite_sulfur");

    public static final RegistryObject<Block> STALAGMITE_ASBESTOS = registerBlock("stalagmite_asbestos",
            () -> new BlockStalagmite(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(0.5F, 2.0F)
                    .noOcclusion()
                    .noCollission(),
                    false),
            BlockModel.CROSS,
            LootInfo.item(ModItems.POWDER_ASBESTOS, 1, 1),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "stalagmite_asbestos");

    public static final RegistryObject<Block> PLATEMETAL_BASE = registerBlock("platemetal_base",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_base");

    public static final RegistryObject<Block> PLATEMETAL_BLACK = registerBlock("platemetal_black",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_black");

    public static final RegistryObject<Block> PLATEMETAL_WHITE = registerBlock("platemetal_white",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_white");

    public static final RegistryObject<Block> PLATEMETAL_RED = registerBlock("platemetal_red",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_red");

    public static final RegistryObject<Block> PLATEMETAL_GREEN = registerBlock("platemetal_green",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_green");

    public static final RegistryObject<Block> PLATEMETAL_LIGHT_GRAY = registerBlock("platemetal_light_gray",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_light_gray");

    public static final RegistryObject<Block> PLATEMETAL_BLUE = registerBlock("platemetal_blue",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_blue");

    public static final RegistryObject<Block> PLATEMETAL_PURPLE = registerBlock("platemetal_purple",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_purple");

    public static final RegistryObject<Block> PLATEMETAL_CYAN = registerBlock("platemetal_cyan",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_cyan");

    public static final RegistryObject<Block> PLATEMETAL_PINK = registerBlock("platemetal_pink",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PINK)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_pink");

    public static final RegistryObject<Block> PLATEMETAL_LIME = registerBlock("platemetal_lime",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_lime");

    public static final RegistryObject<Block> PLATEMETAL_YELLOW = registerBlock("platemetal_yellow",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_yellow");

    public static final RegistryObject<Block> PLATEMETAL_LIGHT_BLUE = registerBlock("platemetal_light_blue",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_light_blue");

    public static final RegistryObject<Block> PLATEMETAL_MAGENTA = registerBlock("platemetal_magenta",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_magenta");

    public static final RegistryObject<Block> PLATEMETAL_ORANGE = registerBlock("platemetal_orange",
            () -> new BlockCTBase(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 10.0F)),
            BlockModel.CT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "platemetal_orange");

    public static final RegistryObject<Block> RED_CABLE_GAUGE = registerBlock("red_cable_gauge",
            () -> new BlockCableGauge(BlockCableGauge.createProperties()),
            BlockModel.CUBE_FRONT_SIDE,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "red_cable_gauge_front",
            "red_cable_gauge_side",
            "red_cable_gauge_side");

    public static final RegistryObject<Block> WOOD_BARRIER = registerBlock("wood_barrier",
            () -> new BlockBarrier(BlockBarrier.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.axe(ToolInfo.ToolLevel.WOOD),
            "wood_barrier");

    public static final RegistryObject<Block> WOOD_STRUCTURE_ROOF = registerBlock("wood_structure_roof",
            () -> new BlockWoodStructure(BlockWoodStructure.createProperties(), BlockWoodStructure.EnumWoodStructure.ROOF),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.axe(ToolInfo.ToolLevel.WOOD),
            "wood_barrier");

    public static final RegistryObject<Block> WOOD_STRUCTURE_SCAFFOLD = registerBlock("wood_structure_scaffold",
            () -> new BlockWoodStructure(BlockWoodStructure.createProperties(), BlockWoodStructure.EnumWoodStructure.SCAFFOLD),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.axe(ToolInfo.ToolLevel.WOOD),
            "wood_barrier");

    public static final RegistryObject<Block> WOOD_STRUCTURE_CEILING = registerBlock("wood_structure_ceiling",
            () -> new BlockWoodStructure(BlockWoodStructure.createProperties(), BlockWoodStructure.EnumWoodStructure.CEILING),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.axe(ToolInfo.ToolLevel.WOOD),
            "wood_barrier");

    public static final RegistryObject<Block> VENDING_MACHINE_SODA = registerBlock("vending_machine_soda",
            () -> new BlockVendingMachine(BlockVendingMachine.createProperties().noLootTable(), BlockVendingMachine.VendingVariant.SODA),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/vending_machine", "machines/vending_machine");

    public static final RegistryObject<Block> VENDING_MACHINE_OBAMNA = registerBlock("vending_machine_obamna",
            () -> new BlockVendingMachine(BlockVendingMachine.createProperties().noLootTable(), BlockVendingMachine.VendingVariant.OBAMNA),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/vending_machine", "machines/vending_machine");

    public static final RegistryObject<Block> SANDBAGS = registerBlock("sandbags",
            () -> new BlockSandbags(BlockSandbags.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.shovel(ToolInfo.ToolLevel.WOOD),
            "sandbags");

    public static final RegistryObject<Block> RADIO_TELEX = registerBlock("machines/radio_telex",
            () -> new RadioTelex(RadioTelex.createProperties().noLootTable()),
            BlockModel.MULTIBLOCK,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/radio_telex");

    public static final RegistryObject<Block> HEV_BATTERY = registerBlock("hev_battery",
            () -> new HEVBattery(HEVBattery.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "hev_battery");

    public static final RegistryObject<Block> WAND_LOGIC = registerBlock("wand_logic",
            () -> new BlockWandLogic(BlockWandLogic.createProperties()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "wand_logic_side", "wand_logic_top", "wand_logic_top");

    public static final RegistryObject<Block> LOGIC_BLOCK = registerBlock("logic_block",
            () -> new LogicBlock(LogicBlock.createProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "logic_block");

    public static final RegistryObject<Block> LOGIC_BLOCK_INVIS = registerBlock("logic_block_invis",
            () -> new LogicBlockInvis(LogicBlockInvis.createProperties()),
            BlockModel.CUBE_ALL,
            ToolInfo.none(),
            "logic_block");

    public static final RegistryObject<Block> PEDESTAL = registerBlock("pedestal",
            () -> new BlockPedestal(BlockPedestal.createProperties()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "pedestal_side", "pedestal_top", "pedestal_top");

    public static final RegistryObject<Block> CHARGE_DYNAMITE = registerBlock("charge_dynamite",
            () -> new BlockChargeDynamite(BlockChargeBase.createProperties()),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.none(),
            "bomb/charge_dynamite", "bomb/charge_dynamite");

    public static final RegistryObject<Block> CHARGE_MINER = registerBlock("charge_miner",
            () -> new BlockChargeMiner(BlockChargeBase.createProperties()),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.none(),
            "bomb/charge_dynamite", "bomb/charge_miner");

    public static final RegistryObject<Block> CHARGE_C4 = registerBlock("charge_c4",
            () -> new BlockChargeC4(BlockChargeBase.createProperties()),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.none(),
            "bomb/charge_c4", "bomb/charge_c4");

    public static final RegistryObject<Block> CHARGE_SEMTEX = registerBlock("charge_semtex",
            () -> new BlockChargeSemtex(BlockChargeBase.createProperties()),
            BlockModel.OBJ_MODEL_FULL,
            LootInfo.self(),
            ToolInfo.none(),
            "bomb/charge_c4", "bomb/charge_semtex");

    public static final RegistryObject<Block> TRANSITION_SEAL = registerBlock("transition_seal",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 1_000.0F).dynamicShape(), DoorDecl.TRANSITION_SEAL),
            BlockModel.MULTIBLOCK, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "doors/transition_seal");

    public static final RegistryObject<Block> VERTICAL_BLAST_DOOR = registerBlock("blast_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 1_000.0F).dynamicShape(), DoorDecl.VERTICAL_BLAST_DOOR),
            BlockModel.MULTIBLOCK, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "doors/vertical_blast_base");

    public static final RegistryObject<Block> SLIDING_BLAST_DOOR = registerBlock("sliding_blast_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 750.0F), DoorDecl.SLIDE_DOOR),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/blast_door");

    public static final RegistryObject<Block> FIRE_DOOR = registerBlock("fire_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 1_000.0F), DoorDecl.FIRE_DOOR),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/fire_door");

    public static final RegistryObject<Block> SILO_HATCH = registerBlock("silo_hatch",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 100.0F), DoorDecl.SILO_HATCH),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/silo_hatch");

    public static final RegistryObject<Block> SILO_HATCH_LARGE = registerBlock("silo_hatch_large",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 100.0F), DoorDecl.SILO_HATCH_LARGE),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/silo_hatch_large");

    public static final RegistryObject<Block> SECURE_ACCESS_DOOR = registerBlock("secure_access_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(20.0F, 2_000.0F), DoorDecl.SECURE_ACCESS_DOOR),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/secure_door");

    public static final RegistryObject<Block> LARGE_VEHICLE_DOOR = registerBlock("large_vehicle_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 1_000.0F), DoorDecl.LARGE_VEHICLE_DOOR),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/vehicle_door");

    public static final RegistryObject<Block> QE_CONTAINMENT = registerBlock("qe_containment",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 1_000.0F), DoorDecl.QE_CONTAINMENT),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/containment_door");

    public static final RegistryObject<Block> QE_SLIDING_DOOR = registerBlock("qe_sliding_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 1_000.0F), DoorDecl.QE_SLIDING),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/sliding_door");

    public static final RegistryObject<Block> ROUND_AIRLOCK_DOOR = registerBlock("round_airlock_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 1_000.0F), DoorDecl.ROUND_AIRLOCK_DOOR),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/airlock_door");

    public static final RegistryObject<Block> SLIDING_SEAL_DOOR = registerBlock("sliding_seal_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 1_000.0F), DoorDecl.SLIDING_SEAL_DOOR),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/seal_door");

    public static final RegistryObject<Block> WATER_DOOR = registerBlock("water_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(5.0F, 50.0F), DoorDecl.WATER_DOOR),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/water_door");

    public static final RegistryObject<Block> CARGO_DOOR = registerBlock("cargo_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(5.0F, 50.0F), DoorDecl.CARGO_DOOR),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/cargo_door");

    public static final RegistryObject<Block> VAULT_DOOR = registerBlock("vault_door",
            () -> new BlockDoorGeneric(BlockDoorGeneric.createProperties(10.0F, 1_000.0F), DoorDecl.VAULT_DOOR),
            BlockModel.MULTIBLOCK,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "doors/vault_door", "doors/vault/vault_door_3");

    public static final RegistryObject<Block> ORE_DEPTH_CINNEBAR = registerBlock("ore_depth_cinnebar",
            () -> new BlockDepth(BlockDepth.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.CINNABAR, 2, 4),
            ToolInfo.none(),
            "ore_depth_cinnebar");

    public static final RegistryObject<Block> ORE_DEPTH_ZIRCONIUM = registerBlock("ore_depth_zirconium",
            () -> new BlockDepth(BlockDepth.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.NUGGET_ZIRCONIUM, 2, 3),
            ToolInfo.none(),
            "ore_depth_zirconium");

    public static final RegistryObject<Block> ORE_DEPTH_BORAX = registerBlock("ore_depth_borax",
            () -> new BlockDepth(BlockDepth.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.POWDER_BORAX, 1, 1),
            ToolInfo.none(),
            "ore_depth_borax");

    public static final RegistryObject<Block> ORE_DEPTH_NETHER_NEODYMIUM = registerBlock("ore_depth_nether_neodymium",
            () -> new BlockDepth(BlockDepth.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.FRAGMENT_NEODYMIUM, 2, 3),
            ToolInfo.none(),
            "ore_depth_nether_neodymium");

    public static final RegistryObject<Block> CLUSTER_DEPTH_IRON = registerBlock("cluster_depth_iron",
            () -> new BlockDepth(BlockDepth.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.CRYSTAL_IRON, 1, 1),
            ToolInfo.none(),
            "cluster_depth_iron");

    public static final RegistryObject<Block> CLUSTER_DEPTH_TITANIUM = registerBlock("cluster_depth_titanium",
            () -> new BlockDepth(BlockDepth.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.CRYSTAL_TITANIUM, 1, 1),
            ToolInfo.none(),
            "cluster_depth_titanium");

    public static final RegistryObject<Block> CLUSTER_DEPTH_TUNGSTEN = registerBlock("cluster_depth_tungsten",
            () -> new BlockDepth(BlockDepth.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.itemSilk(ModItems.CRYSTAL_TUNGSTEN, 1, 1),
            ToolInfo.none(),
            "cluster_depth_tungsten");

    public static final RegistryObject<Block> STONE_BIOME_DESERT = registerBlock("stone_biome_desert",
            () -> new BlockBiomeStone(BlockBiomeStone.createProperties()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "stone_biome_desert", "stone_biome_top_desert", "stone_biome_desert");

    public static final RegistryObject<Block> STONE_BIOME_WOODLAND = registerBlock("stone_biome_woodland",
            () -> new BlockBiomeStone(BlockBiomeStone.createProperties()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "stone_biome_woodland", "stone_biome_top_woodland", "stone_biome_woodland");

    public static final RegistryObject<Block> SOYUZ_CAPSULE = registerBlock("soyuz_capsule",
            () -> new BlockSoyuzCapsule(BlockSoyuzCapsule.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.none(),
            "soyuz_lander");

    public static final RegistryObject<Block> LANTERN = registerBlock("lantern",
            () -> new BlockLantern(BlockLantern.createProperties().noLootTable()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "block_steel");

    public static final RegistryObject<Block> LANTERN_BEHEMOTH = registerBlock("lantern_behemoth",
            () -> new BlockLanternBehemoth(BlockLanternBehemoth.createProperties().noLootTable()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "lantern_rusty");

    public static final RegistryObject<Block> MACHINE_KEYFORGE = registerBlock("machine_keyforge",
            () -> new BlockMachineKeyForge(BlockMachineKeyForge.createProperties()),
            BlockModel.CUBE_TOP_BOTTOM,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machine_keyforge_side", "machine_keyforge_top", "machine_keyforge_bottom");

    public static final RegistryObject<Block> STONE_KEYHOLE = registerBlock("stone_keyhole",
            () -> new BlockKeyhole(BlockKeyhole.createProperties().noLootTable()),
            BlockModel.CUBE_TOP_BOTTOM,

            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "stone_keyhole", "stone", "stone");

    public static final RegistryObject<Block> STONE_KEYHOLE_META = registerBlock("stone_keyhole_meta",
            () -> new BlockRedBrickKeyhole(BlockRedBrickKeyhole.createProperties().noLootTable()),
            BlockModel.CUBE_TOP_BOTTOM,
            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "brick_red", "stone_keyhole_meta", "brick_red_top");

    public static final RegistryObject<Block> BRICK_RED = registerBlock("brick_red",
            () -> new BlockRedBrick(BlockRedBrick.createProperties().noLootTable()),
            BlockModel.CUBE_TOP_BOTTOM,

            ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "brick_red", "brick_red", "brick_red_top");

    public static final RegistryObject<Block> BRICK_CONCRETE_MARKED = registerBlock("brick_concrete_marked",
            () -> new BlockWriting(BlockWriting.createProperties()),
            BlockModel.PILLAR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "brick_concrete_marked", "brick_concrete");

    public static final RegistryObject<Block> PWR_FUEL = registerBlock("pwr_fuel",
            () -> new BlockPillarPWR(BlockPillarPWR.createProperties()),
            BlockModel.PILLAR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pwr_fuel_side", "pwr_fuel_top");

    public static final RegistryObject<Block> PWR_CONTROL = registerBlock("pwr_control",
            () -> new BlockPillarPWR(BlockPillarPWR.createProperties()),
            BlockModel.PILLAR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pwr_control_side", "pwr_control_top");

    public static final RegistryObject<Block> PWR_CHANNEL = registerBlock("pwr_channel",
            () -> new BlockPillarPWR(BlockPillarPWR.createProperties()),
            BlockModel.PILLAR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "pwr_channel_side", "pwr_channel_top");

    public static final RegistryObject<Block> FUSION_HATCH = registerBlock("fusion_hatch",
            () -> new FusionHatch(FusionHatch.createProperties()),
            BlockModel.CUBE_FRONT_SIDE_HORIZONTAL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "fusion_hatch",        // front
            "fusion_heater_side",  // side
            "block_tungsten",      // top
            "block_tungsten");     // bottom










    public static final RegistryObject<Block> HADRON_COIL_ALLOY = registerBlock("hadron_coil_alloy",
            () -> new com.hbm.blocks.generic.BlockCTBase(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).sound(net.minecraft.world.level.block.SoundType.METAL).requiresCorrectToolForDrops()),
            BlockModel.CT,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "hadron_coil_alloy");

    public static final RegistryObject<Block> NUKE_MAN = registerBlock("nuke_man",
            () -> new BlockNukeMan(BlockNukeMan.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/bomb_man", "bomb/bomb_man");

    public static final RegistryObject<Block> NUKE_FLEIJA = registerBlock("nuke_fleija",
            () -> new BlockNukeFleija(BlockNukeFleija.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/fleija", "bomb/fleija");

    public static final RegistryObject<Block> NUKE_FSTBMB = registerBlock("nuke_fstbmb",
            () -> new BlockNukeFstbmb(BlockNukeFstbmb.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/fstbmb", "bomb/fstbmb");

    public static final RegistryObject<Block> NUKE_PROTOTYPE = registerBlock("nuke_prototype",
            () -> new BlockNukePrototype(BlockNukePrototype.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/prototype", "bomb/prototype");

    public static final RegistryObject<Block> THERM_ENDO = registerBlock("therm_endo",
            () -> new BombThermo(true),
            BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "therm_endo", "therm_top", "therm_top");

    public static final RegistryObject<Block> THERM_EXO = registerBlock("therm_exo",
            () -> new BombThermo(false),
            BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "therm_exo", "therm_top", "therm_top");

    public static final RegistryObject<Block> NUKE_SOLINIUM = registerBlock("nuke_solinium",
            () -> new BlockNukeSolinium(BlockNukeSolinium.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/solinium", "bomb/solinium");

    public static final RegistryObject<Block> NUKE_BOY = registerBlock("nuke_boy",
            () -> new BlockNukeBoy(BlockNukeBoy.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/boy", "bomb/boy");

    public static final RegistryObject<Block> NUKE_MIKE = registerBlock("nuke_mike",
            () -> new BlockNukeMike(BlockNukeMike.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/mike", "bomb/mike");

    public static final RegistryObject<Block> NUKE_TSAR = registerBlock("nuke_tsar",
            () -> new BlockNukeTsar(BlockNukeTsar.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/tsar", "bomb/tsar");

    public static final RegistryObject<Block> NUKE_GADGET = registerBlock("nuke_gadget",
            () -> new BlockNukeGadget(BlockNukeGadget.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "bomb/gadget", "bomb/gadget");

    public static final RegistryObject<Block> MACHINE_UF6_TANK = registerBlock("machine_uf6_tank",
            () -> new BlockUF6Tank(BlockUF6Tank.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "uf6");

    public static final RegistryObject<Block> MACHINE_PUF6_TANK = registerBlock("machine_puf6_tank",
            () -> new BlockUF6Tank(BlockUF6Tank.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "puf6");

    public static final RegistryObject<Block> VINYL_TILE_LARGE = registerBlock("vinyl_tile_large",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(10.0F, 60.0F)
                    .sound(SoundType.GLASS)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "vinyl_tile_large");

    public static final RegistryObject<Block> VINYL_TILE_SMALL = registerBlock("vinyl_tile_small",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(10.0F, 60.0F)
                    .sound(SoundType.GLASS)
                    .requiresCorrectToolForDrops()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "vinyl_tile_small");

    public static final RegistryObject<Block> FAN = registerBlock("fan",
            () -> new BlockMachineFan(BlockMachineFan.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "fan");

    public static final RegistryObject<Block> TRAPDOOR_STEEL = registerBlock("trapdoor_steel",
            () -> new BlockNTMTrapdoor(BlockNTMTrapdoor.createProperties()),
            BlockModel.TRAPDOOR,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "trapdoor_steel");

    public static final RegistryObject<Block> HEATER_ELECTRIC = registerBlock("machines/electric_heater",
            () -> new com.hbm.blocks.machine.ElectricHeater(Block.Properties.of().strength(5.0F, 6.0F).noOcclusion()),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/electric_heater");

    public static final RegistryObject<Block> CHIMNEY_BRICK = registerBlock("machines/chimney_brick",
            () -> new com.hbm.blocks.machine.MachineChimney(
                    Block.Properties.of().strength(5.0F, 60.0F).noOcclusion(), false),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/chimney_brick");

    public static final RegistryObject<Block> CHIMNEY_INDUSTRIAL = registerBlock("machines/chimney_industrial",
            () -> new com.hbm.blocks.machine.MachineChimney(
                    Block.Properties.of().strength(5.0F, 60.0F).noOcclusion(), true),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/chimney_industrial");

    public static final RegistryObject<Block> MACHINE_TOWER_SMALL = registerBlock("machines/machine_tower_small",
            () -> new com.hbm.blocks.machine.MachineTowerSmall(
                    Block.Properties.of().strength(5.0F, 10.0F).noOcclusion()),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/machine_tower_small");

    public static final RegistryObject<Block> MACHINE_TOWER_LARGE = registerBlock("machines/machine_tower_large",
            () -> new com.hbm.blocks.machine.MachineTowerLarge(
                    Block.Properties.of().strength(5.0F, 10.0F).noOcclusion()),
            BlockModel.ENTITYBLOCK_ANIMATED, LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/machine_tower_large");

    public static final RegistryObject<Block> MACHINE_CONDENSER_POWERED = registerBlock("machines/machine_condenser_powered",
            () -> new com.hbm.blocks.machine.MachineCondenserPowered(MachineCondenser.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machines/machine_condenser_powered");

    public static final RegistryObject<Block> MACHINE_CONDENSER = registerBlock("machine_condenser",
            () -> new MachineCondenser(MachineCondenser.createProperties()),
            BlockModel.CUBE_ALL,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "machine_condenser");

    public static final RegistryObject<Block> CABLE_DETECTOR = registerBlock("cable_detector",
            () -> new CableDetector(CableDetector.createProperties()),
            BlockModel.CUBE_ALL_SWITCH,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cable_detector_off",
            "cable_detector_on");

    public static final RegistryObject<Block> CABLE_DIODE = registerBlock("cable_diode",
            () -> new CableDiode(CableDiode.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
            "cable_diode");

    public static final RegistryObject<Block> REEDS_BOTTOM = registerBlock("reeds_bottom",
            () -> new BlockReeds(BlockReeds.createProperties(), 0),
            BlockModel.CROSS,
            LootInfo.item(() -> Items.STICK, 1, 1),
            ToolInfo.none(),
            "reeds_bottom");

    public static final RegistryObject<Block> REEDS_MID = registerBlock("reeds_mid",
            () -> new BlockReeds(BlockReeds.createProperties(), 1),
            BlockModel.CROSS,
            LootInfo.item(() -> Items.STICK, 1, 1),
            ToolInfo.none(),
            "reeds_mid");

    public static final RegistryObject<Block> REEDS_TOP = registerBlock("reeds_top",
            () -> new BlockReeds(BlockReeds.createProperties(), 2),
            BlockModel.CROSS,
            LootInfo.item(() -> Items.STICK, 1, 1),
            ToolInfo.none(),
            "reeds_top");

    public static final RegistryObject<Block> RADIO_TORCH_SENDER = registerBlock("radio_torch_sender",
            () -> new RadioTorchSender(RadioTorchSender.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.none(),
            "rtty_sender_off");

    public static final RegistryObject<Block> RADIO_TORCH_RECEIVER = registerBlock("radio_torch_receiver",
            () -> new RadioTorchReceiver(RadioTorchReceiver.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.none(),
            "rtty_rec_off");

    public static final RegistryObject<Block> RADIO_TORCH_LOGIC = registerBlock("radio_torch_logic",
            () -> new RadioTorchLogic(RadioTorchLogic.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.none(),
            "rtty_logic_off");

    public static final RegistryObject<Block> RADIO_TORCH_COUNTER = registerBlock("radio_torch_counter",
            () -> new RadioTorchCounter(RadioTorchCounter.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.none(),
            "rtty_counter");

    public static final RegistryObject<Block> RADIO_TORCH_READER = registerBlock("radio_torch_reader",
            () -> new RadioTorchReader(RadioTorchReader.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.none(),
            "rtty_reader");

    public static final RegistryObject<Block> MACHINE_CATALYTIC_CRACKER = registerBlock("machines/machine_catalytic_cracker",
            () -> new com.hbm.blocks.machine.MachineCatalyticCracker(com.hbm.blocks.machine.MachineCatalyticCracker.createProperties()),
            BlockModel.MULTIBLOCK, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/catalytic_cracker");

    public static final RegistryObject<Block> MACHINE_VACUUM_DISTILL = registerBlock("machines/machine_vacuum_distill",
            () -> new com.hbm.blocks.machine.MachineVacuumDistill(com.hbm.blocks.machine.MachineVacuumDistill.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/vacuum_distill");

    public static final RegistryObject<Block> MACHINE_HYDROTREATER = registerBlock("machines/machine_hydrotreater",
            () -> new com.hbm.blocks.machine.MachineHydrotreater(com.hbm.blocks.machine.MachineHydrotreater.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/hydrotreater");

    public static final RegistryObject<Block> MACHINE_CATALYTIC_REFORMER = registerBlock("machines/machine_catalytic_reformer",
            () -> new com.hbm.blocks.machine.MachineCatalyticReformer(com.hbm.blocks.machine.MachineCatalyticReformer.createProperties()),
            BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "machines/catalytic_reformer");

    public static final RegistryObject<Block> RADIO_TORCH_CONTROLLER = registerBlock("radio_torch_controller",
            () -> new RadioTorchController(RadioTorchController.createProperties()),
            BlockModel.ENTITYBLOCK_ANIMATED,
            LootInfo.self(),
            ToolInfo.none(),
            "rtty_controller");


    // #319: самостоятельные декоративные блоки, без контроллеров реакторов и CM.
    public static final RegistryObject<Block> GNEISS_TILE = registerBlock("gneiss_tile", () -> new Block(BlockBehaviour.Properties.of().strength(1.5F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "gneiss_tile");
    public static final RegistryObject<Block> GNEISS_BRICK = registerBlock("gneiss_brick", () -> new Block(BlockBehaviour.Properties.of().strength(1.5F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "gneiss_brick");
    public static final RegistryObject<Block> BASALT_POLISHED = registerBlock("basalt_polished", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "basalt_polished");
    public static final RegistryObject<Block> BASALT_BRICK = registerBlock("basalt_brick", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "basalt_brick");
    public static final RegistryObject<Block> BASALT_TILES = registerBlock("basalt_tiles", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "basalt_tiles");
    public static final RegistryObject<Block> DEPTH_BRICK = registerBlock("depth_brick", () -> new BlockDepth(BlockDepth.createProperties()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.NONE), "depth_brick");
    public static final RegistryObject<Block> DEPTH_DNT = registerBlock("depth_dnt", () -> new BlockDepth(BlockDepth.createProperties().explosionResistance(36000.0F)), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.NONE), "depth_dnt");
    public static final RegistryObject<Block> DEPTH_TILES = registerBlock("depth_tiles", () -> new BlockDepth(BlockDepth.createProperties()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.NONE), "depth_tiles");
    public static final RegistryObject<Block> DEPTH_NETHER_BRICK = registerBlock("depth_nether_brick", () -> new BlockDepth(BlockDepth.createProperties()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.NONE), "depth_nether_brick");
    public static final RegistryObject<Block> DEPTH_NETHER_TILES = registerBlock("depth_nether_tiles", () -> new BlockDepth(BlockDepth.createProperties()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.NONE), "depth_nether_tiles");
    public static final RegistryObject<Block> METEOR_PILLAR = registerBlock("meteor_pillar", () -> new BlockRotatablePillar(BlockBehaviour.Properties.of().strength(15.0F, 360.0F).requiresCorrectToolForDrops()), BlockModel.PILLAR, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "meteor_pillar", "meteor_pillar_top");
    public static final RegistryObject<Block> GNEISS_CHISELED = registerBlock("gneiss_chiseled", () -> new BlockPillar(BlockBehaviour.Properties.of().strength(1.5F, 10.0F).requiresCorrectToolForDrops()), BlockModel.PILLAR, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "gneiss_chiseled", "gneiss_tile");
    public static final RegistryObject<Block> STRUCT_WATZ_CORE = registerBlock("struct_watz_core", () -> new WatzCoreBlock(BlockBehaviour.Properties.of().strength(5F, 10F).lightLevel(state -> 15).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "struct_watz_core");
    public static final RegistryObject<Block> WATZ = registerBlock("watz", () -> new Watz(BlockBehaviour.Properties.of().strength(5F, 10F).requiresCorrectToolForDrops().noLootTable().noOcclusion()), BlockModel.MULTIBLOCK_NO_ITEM, ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "block_steel");
    public static final RegistryObject<Block> WATZ_ELEMENT = registerBlock("watz_element", () -> new BlockPillar(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.PILLAR, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "watz_element_side", "watz_element_top");
    public static final RegistryObject<Block> WATZ_END = registerBlock("watz_end", () -> new WatzCasingBlock(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "watz_casing");
    public static final RegistryObject<Block> WATZ_END_BOLTED = registerBlock("watz_end_bolted", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "watz_casing_bolted");
    public static final RegistryObject<Block> WATZ_COOLER = registerBlock("watz_cooler", () -> new BlockPillar(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.PILLAR, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "watz_cooler_side", "watz_cooler_top");
    public static final RegistryObject<Block> TELEANCHOR = registerBlock("teleanchor", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_TOP_BOTTOM, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "tele_anchor_side", "tele_anchor_top", "tele_anchor_side");
    public static final RegistryObject<Block> REINFORCED_DUCRETE = registerBlock("reinforced_ducrete", () -> new Block(BlockBehaviour.Properties.of().strength(20.0F, 1000.0F).requiresCorrectToolForDrops().isValidSpawn((state, level, pos, type) -> false)), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "reinforced_ducrete");
    public static final RegistryObject<Block> REINFORCED_LAMINATE = registerBlock("reinforced_laminate", () -> new BlockNTMGlass(BlockNTMGlass.createProperties(MapColor.COLOR_GRAY, 15, 300, SoundType.GLASS), true), BlockModel.CT_TRANSLUCENT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "reinforced_laminate");
    public static final RegistryObject<Block> RBMK_BLANK = registerRbmkColumn("blank");
    public static final RegistryObject<Block> RBMK_ABSORBER = registerRbmkColumn("absorber");
    public static final RegistryObject<Block> RBMK_MODERATOR = registerRbmkColumn("moderator");
    public static final RegistryObject<Block> RBMK_REFLECTOR = registerRbmkColumn("reflector");

    public static final RegistryObject<Block> RBMK_ROD = registerRbmkColumn("rod", "rbmk_element", RBMKColumn.Kind.FUEL);
    public static final RegistryObject<Block> RBMK_ROD_MOD = registerRbmkColumn("rod_mod", "rbmk_element_mod", RBMKColumn.Kind.MODERATED_FUEL);
    public static final RegistryObject<Block> RBMK_CONTROL = registerRbmkColumn("control", "rbmk_control", RBMKColumn.Kind.CONTROL);
    public static final RegistryObject<Block> RBMK_CONTROL_MOD = registerRbmkColumn("control_mod", "rbmk_control_mod", RBMKColumn.Kind.MODERATED_CONTROL);

    public static final RegistryObject<Block> RBMK_BOILER = registerRbmkColumn("boiler", "rbmk_boiler", RBMKColumn.Kind.BOILER);
    public static final RegistryObject<Block> RBMK_COOLER = registerRbmkColumn("cooler", "rbmk_cooler", RBMKColumn.Kind.COOLER);
    public static final RegistryObject<Block> RBMK_STEAM_INLET = registerRbmkStandalone("steam_inlet", RBMKColumn.Kind.REASIM_INLET);
    public static final RegistryObject<Block> RBMK_STEAM_OUTLET = registerRbmkStandalone("steam_outlet", RBMKColumn.Kind.REASIM_OUTLET);

    public static final RegistryObject<Block> RBMK_STORAGE = registerRbmkColumn("storage", "rbmk_storage", RBMKColumn.Kind.STORAGE);
    public static final RegistryObject<Block> RBMK_AUTOLOADER = registerRbmkStandalone("autoloader", RBMKColumn.Kind.AUTOLOADER);
    public static final RegistryObject<Block> RBMK_LOADER = registerRbmkStandalone("loader", RBMKColumn.Kind.CONNECTOR);

    public static final RegistryObject<Block> RBMK_CONTROL_AUTO = registerRbmkColumn(
            "control_auto", "rbmk_control_auto", RBMKColumn.Kind.CONTROL_AUTO);
    public static final RegistryObject<Block> RBMK_DISPLAY_BLANK = registerBlock("rbmk/rbmk_display_blank",
            () -> new RBMKMiniPanel(RBMKMiniPanel.Kind.BLANK),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));
    public static final RegistryObject<Block> RBMK_DISPLAY = registerBlock("rbmk/rbmk_display",
            () -> new RBMKMiniPanel(RBMKMiniPanel.Kind.DISPLAY),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));
    public static final RegistryObject<Block> RBMK_KEY_PAD = registerBlock("rbmk/rbmk_key_pad",
            () -> new RBMKMiniPanel(RBMKMiniPanel.Kind.KEYPAD),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));
    public static final RegistryObject<Block> RBMK_LEVER = registerBlock("rbmk/rbmk_lever",
            () -> new RBMKMiniPanel(RBMKMiniPanel.Kind.LEVER),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));
    public static final RegistryObject<Block> RBMK_INDICATOR = registerBlock("rbmk/rbmk_indicator",
            () -> new RBMKMiniPanel(RBMKMiniPanel.Kind.INDICATOR),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));
    public static final RegistryObject<Block> RBMK_GAUGE = registerBlock("rbmk/rbmk_gauge",
            () -> new RBMKMiniPanel(RBMKMiniPanel.Kind.GAUGE),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));
    public static final RegistryObject<Block> RBMK_NUMITRON = registerBlock("rbmk/rbmk_numitron",
            () -> new RBMKMiniPanel(RBMKMiniPanel.Kind.NUMITRON),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));
    public static final RegistryObject<Block> RBMK_GRAPH = registerBlock("rbmk/rbmk_graph",
            () -> new RBMKMiniPanel(RBMKMiniPanel.Kind.GRAPH),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));
    public static final RegistryObject<Block> RBMK_TERMINAL = registerBlock("rbmk/rbmk_terminal",
            () -> new RBMKMiniPanel(RBMKMiniPanel.Kind.TERMINAL),
            BlockModel.NONE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON));
    public static final RegistryObject<Block> RBMK_CRANE = registerBlock("rbmk/rbmk_crane_console",
            () -> new RBMKCraneConsole(BlockBehaviour.Properties.of().strength(3F, 30F).requiresCorrectToolForDrops().noLootTable()),
            BlockModel.CUBE_ALL, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "rbmk/rbmk_crane_console");

    public static final RegistryObject<Block> RBMK_CONSOLE = registerBlock("rbmk/rbmk_console",
            () -> new RBMKConsole(BlockBehaviour.Properties.of().strength(3.0F, 30.0F)
                    .requiresCorrectToolForDrops().noOcclusion().noLootTable()),
            BlockModel.CUBE_ALL, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), "rbmk/rbmk_console");

    public static final RegistryObject<Block> RBMK_HEATER = registerRbmkColumn("heater", "rbmk_heater", RBMKColumn.Kind.HEATER);
    public static final RegistryObject<Block> RBMK_OUTGASSER = registerRbmkColumn("outgasser", "rbmk_outgasser", RBMKColumn.Kind.OUTGASSER);
    public static final RegistryObject<Block> RBMK_ROD_REASIM = registerRbmkColumn("rod_reasim", "rbmk_element_reasim", RBMKColumn.Kind.REASIM_FUEL);
    public static final RegistryObject<Block> RBMK_ROD_REASIM_MOD = registerRbmkColumn("rod_reasim_mod", "rbmk_element_reasim_mod", RBMKColumn.Kind.MODERATED_REASIM_FUEL);
    public static final RegistryObject<Block> RBMK_CONTROL_REASIM = registerRbmkColumn("control_reasim", "rbmk_control_reasim", RBMKColumn.Kind.REASIM_CONTROL);
    public static final RegistryObject<Block> RBMK_CONTROL_REASIM_AUTO = registerRbmkColumn("control_reasim_auto", "rbmk_control_reasim_auto", RBMKColumn.Kind.REASIM_CONTROL_AUTO);

    private static RegistryObject<Block> registerRbmkStandalone(String name, RBMKColumn.Kind kind) {
        String path = "rbmk/rbmk_" + name;
        return registerBlock(path, () -> {
            BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().strength(50.0F, 60.0F)
                    .requiresCorrectToolForDrops().noLootTable();
            if (kind == RBMKColumn.Kind.AUTOLOADER) {
                properties.dynamicShape().noOcclusion();
            }
            return new RBMKColumn(properties, kind);
        }, BlockModel.CUBE_ALL, ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON), path);
    }

    private static RegistryObject<Block> registerRbmkColumn(String name) {
        return registerRbmkColumn(name, "rbmk_" + name, RBMKColumn.Kind.PASSIVE);
    }

    private static RegistryObject<Block> registerRbmkColumn(String name, String texture, RBMKColumn.Kind kind) {
        String path = "rbmk/rbmk_" + name;
        String texturePath = "rbmk/" + texture;
        return registerBlock(path,
                () -> new RBMKColumn(BlockBehaviour.Properties.of().strength(3.0F, 30.0F)
                        .requiresCorrectToolForDrops().noLootTable(), kind),
                BlockModel.CUBE_TOP_BOTTOM,
                ToolInfo.pickaxe(ToolInfo.ToolLevel.IRON),
                texturePath + "_side", texturePath + "_top", texturePath + "_top");
    }

    public static final RegistryObject<Block> DECO_RBMK = registerBlock("deco_rbmk", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 100.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "rbmk/rbmk_top");
    public static final RegistryObject<Block> DECO_RBMK_SMOOTH = registerBlock("deco_rbmk_smooth", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 100.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "rbmk/rbmk_blank_top");
    public static final RegistryObject<Block> PINK_PLANKS = registerBlock("pink_planks", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.0F, 0.0F).sound(SoundType.WOOD).ignitedByLava()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.axe(ToolInfo.ToolLevel.WOOD), "pink_planks");
    public static final RegistryObject<Block> PINK_SLAB = registerBlock("pink_slab", () -> new net.minecraft.world.level.block.SlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.0F, 0.0F).sound(SoundType.WOOD).ignitedByLava()), BlockModel.SLAB, LootInfo.self(), ToolInfo.axe(ToolInfo.ToolLevel.WOOD), "pink_planks");
    public static final RegistryObject<Block> PINK_STAIRS = registerBlock("pink_stairs", () -> new net.minecraft.world.level.block.StairBlock(() -> PINK_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.0F, 0.0F).sound(SoundType.WOOD).ignitedByLava()), BlockModel.STAIRS, LootInfo.self(), ToolInfo.axe(ToolInfo.ToolLevel.WOOD), "pink_planks");
    public static final RegistryObject<Block> CM_BLOCK_STEEL = registerBlock("cm_block_steel", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_block_steel");
    public static final RegistryObject<Block> CM_BLOCK_BISMOID = registerBlock("cm_block_bismoid", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_block_alloy");
    public static final RegistryObject<Block> CM_BLOCK_DESH = registerBlock("cm_block_desh", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_block_desh");
    public static final RegistryObject<Block> CM_BLOCK_RESISTANT = registerBlock("cm_block_resistant", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_block_tcalloy");
    public static final RegistryObject<Block> CM_SHEET_STEEL = registerBlock("cm_sheet_steel", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_sheet_steel");
    public static final RegistryObject<Block> CM_SHEET_BISMOID = registerBlock("cm_sheet_bismoid", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_sheet_alloy");
    public static final RegistryObject<Block> CM_SHEET_DESH = registerBlock("cm_sheet_desh", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_sheet_desh");
    public static final RegistryObject<Block> CM_SHEET_RESISTANT = registerBlock("cm_sheet_resistant", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_sheet_tcalloy");
    public static final RegistryObject<Block> CM_TANK_STEEL = registerBlock("cm_tank_steel", () -> new net.minecraft.world.level.block.GlassBlock(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops().noOcclusion()), BlockModel.CUBE_ALL_TRANSLUCENT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_tank_steel");
    public static final RegistryObject<Block> CM_TANK_BISMOID = registerBlock("cm_tank_bismoid", () -> new net.minecraft.world.level.block.GlassBlock(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops().noOcclusion()), BlockModel.CUBE_ALL_TRANSLUCENT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_tank_alloy");
    public static final RegistryObject<Block> CM_TANK_DESH = registerBlock("cm_tank_desh", () -> new net.minecraft.world.level.block.GlassBlock(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops().noOcclusion()), BlockModel.CUBE_ALL_TRANSLUCENT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_tank_desh");
    public static final RegistryObject<Block> CM_TANK_RESISTANT = registerBlock("cm_tank_resistant", () -> new net.minecraft.world.level.block.GlassBlock(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops().noOcclusion()), BlockModel.CUBE_ALL_TRANSLUCENT, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_tank_tcalloy");
    public static final RegistryObject<Block> CM_ENGINE_BASIC = registerBlock("cm_engine_basic", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_engine_standard");
    public static final RegistryObject<Block> CM_ENGINE_DESH = registerBlock("cm_engine_desh", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_engine_desh");
    public static final RegistryObject<Block> CM_ENGINE_BISMUTH = registerBlock("cm_engine_bismuth", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_engine_bismuth");
    public static final RegistryObject<Block> CM_CIRCUIT_VACUUM = registerBlock("cm_circuit_vacuum", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_circuit_aluminium");
    public static final RegistryObject<Block> CM_CIRCUIT_ANALOG = registerBlock("cm_circuit_analog", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_circuit_copper");
    public static final RegistryObject<Block> CM_CIRCUIT_BASIC = registerBlock("cm_circuit_basic", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_circuit_red_copper");
    public static final RegistryObject<Block> CM_CIRCUIT_ADVANCED = registerBlock("cm_circuit_advanced", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_circuit_gold");
    public static final RegistryObject<Block> CM_CIRCUIT_BISMOID = registerBlock("cm_circuit_bismoid", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_circuit_schrabidium");
    public static final RegistryObject<Block> CM_FLUX = registerBlock("cm_flux", () -> new BlockPillar(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.PILLAR, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_flux_side", "cm_flux_top");
    public static final RegistryObject<Block> CM_HEAT = registerBlock("cm_heat", () -> new BlockPillar(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.PILLAR, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "cm_heat_side", "cm_heat_top");

    public static final RegistryObject<Block> RAD_ABSORBER_BASE = registerBlock("rad_absorber_base", () -> new BlockAbsorber(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops().randomTicks(), 2.5F), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "absorber");
    public static final RegistryObject<Block> RAD_ABSORBER_RED = registerBlock("rad_absorber_red", () -> new BlockAbsorber(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops().randomTicks(), 10F), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "absorber_red");
    public static final RegistryObject<Block> RAD_ABSORBER_GREEN = registerBlock("rad_absorber_green", () -> new BlockAbsorber(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops().randomTicks(), 100F), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "absorber_green");
    public static final RegistryObject<Block> RAD_ABSORBER_PINK = registerBlock("rad_absorber_pink", () -> new BlockAbsorber(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops().randomTicks(), 10000F), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "absorber_pink");
    public static final RegistryObject<Block> FIELD_DISTURBER = registerBlock("field_disturber", () -> new MachineFieldDisturber(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "field_disturber");
    public static final RegistryObject<Block> PRESS_PREHEATER = registerBlock("press_preheater", () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "press_preheater");
    public static final RegistryObject<Block> RAIL_BOOSTER = registerBlock("rail_booster", () -> new RailBooster(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops().noCollission()), BlockModel.RAIL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "rail_booster");
    public static final RegistryObject<Block> SAND_MIX_BORON = registerBlock("sand_mix_boron", () -> new FallingBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.SAND)), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.shovel(ToolInfo.ToolLevel.WOOD), "sand_boron");
    public static final RegistryObject<Block> SAND_MIX_LEAD = registerBlock("sand_mix_lead", () -> new FallingBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.SAND)), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.shovel(ToolInfo.ToolLevel.WOOD), "sand_lead");
    public static final RegistryObject<Block> SAND_MIX_URANIUM = registerBlock("sand_mix_uranium", () -> new FallingBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.SAND)), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.shovel(ToolInfo.ToolLevel.WOOD), "sand_uranium");
    public static final RegistryObject<Block> SAND_MIX_POLONIUM = registerBlock("sand_mix_polonium", () -> new FallingBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.SAND)), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.shovel(ToolInfo.ToolLevel.WOOD), "sand_polonium");
    public static final RegistryObject<Block> SAND_MIX_QUARTZ = registerBlock("sand_mix_quartz", () -> new FallingBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.SAND)), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.shovel(ToolInfo.ToolLevel.WOOD), "sand_quartz");

    public static final RegistryObject<Block> TRITIUM_LAMP_BEAM = registerBlock("tritium_lamp_beam", () -> new TritiumLampBeam(BlockBehaviour.Properties.of().noCollission().replaceable().noLootTable().lightLevel(state -> 15)), BlockModel.ENTITYBLOCK_ANIMATED, ToolInfo.none(), "lamp_tritium_green_on");
    public static final RegistryObject<Block> LAMP_TRITIUM_GREEN_OFF = registerBlock("lamp_tritium_green_off", () -> new TritiumLamp(BlockBehaviour.Properties.of().strength(3F).sound(SoundType.GLASS).lightLevel(state -> state.getValue(TritiumLamp.POWERED) ? 15 : 0)), BlockModel.CUBE_ALL_SWITCH, LootInfo.self(), ToolInfo.none(), "lamp_tritium_green_off", "lamp_tritium_green_on");
    public static final RegistryObject<Block> LAMP_TRITIUM_BLUE_OFF = registerBlock("lamp_tritium_blue_off", () -> new TritiumLamp(BlockBehaviour.Properties.of().strength(3F).sound(SoundType.GLASS).lightLevel(state -> state.getValue(TritiumLamp.POWERED) ? 15 : 0)), BlockModel.CUBE_ALL_SWITCH, LootInfo.self(), ToolInfo.none(), "lamp_tritium_blue_off", "lamp_tritium_blue_on");
    public static final RegistryObject<Block> WATZ_PUMP = registerBlock("watz_pump", () -> new WatzPump(BlockBehaviour.Properties.of().strength(5F, 10F).requiresCorrectToolForDrops().noLootTable()), BlockModel.MULTIBLOCK, ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "watz_pump", "watz_pump");

    // ==== Группа 1 #247: обычные блоки ====

    public static final RegistryObject<Block> CMB_BRICK = registerBlock("cmb_brick",
            () -> new Block(BlockBehaviour.Properties.of().strength(25F, 5000F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "cmb_brick");

    public static final RegistryObject<Block> CMB_BRICK_REINFORCED = registerBlock("cmb_brick_reinforced",
            () -> new Block(BlockBehaviour.Properties.of().strength(25F, 50000F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "cmb_brick_reinforced");

    public static final RegistryObject<Block> SEAL_CONTROLLER = registerBlock("seal_controller",
            () -> new com.hbm.blocks.machine.BlockSealController(BlockBehaviour.Properties.of().strength(10F, 100F).requiresCorrectToolForDrops()),
            BlockModel.CUBE_FRONT_SIDE_HORIZONTAL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "seal_controller", "seal_frame", "seal_frame", "seal_frame");

    public static final RegistryObject<Block> SEAL_HATCH = registerBlock("seal_hatch",
            () -> new com.hbm.blocks.machine.BlockSealHatch(BlockBehaviour.Properties.of().strength(-1F, Float.MAX_VALUE).noLootTable()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)),
            BlockModel.CUBE_ALL, ToolInfo.none(), "seal_hatch");

    public static final RegistryObject<Block> SEAL_FRAME = registerBlock("seal_frame",
            () -> new Block(BlockBehaviour.Properties.of().strength(10F, 100F).requiresCorrectToolForDrops()), BlockModel.CUBE_ALL, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "seal_frame");

    public static final RegistryObject<Block> BLOCK_CAP_NUKA = registerBlock("block_cap_nuka",
            () -> new Block(BlockBehaviour.Properties.of().strength(5F, 10F).requiresCorrectToolForDrops()), BlockModel.CUBE_TOP_BOTTOM, LootInfo.item(ModItems.CAP_NUKA, 128, 128), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "block_cap_nuka", "block_cap_nuka_top", "block_cap_nuka_top");

    public static final RegistryObject<Block> BLOCK_CAP_QUANTUM = registerBlock("block_cap_quantum",
            () -> new Block(BlockBehaviour.Properties.of().strength(5F, 10F).requiresCorrectToolForDrops()), BlockModel.CUBE_TOP_BOTTOM, LootInfo.item(ModItems.CAP_QUANTUM, 128, 128), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "block_cap_quantum", "block_cap_quantum_top", "block_cap_quantum_top");

    public static final RegistryObject<Block> BLOCK_CAP_SPARKLE = registerBlock("block_cap_sparkle",
            () -> new Block(BlockBehaviour.Properties.of().strength(5F, 10F).requiresCorrectToolForDrops()), BlockModel.CUBE_TOP_BOTTOM, LootInfo.item(ModItems.CAP_SPARKLE, 128, 128), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "block_cap_sparkle", "block_cap_sparkle_top", "block_cap_sparkle_top");

    public static final RegistryObject<Block> BLOCK_CAP_RAD = registerBlock("block_cap_rad",
            () -> new Block(BlockBehaviour.Properties.of().strength(5F, 10F).requiresCorrectToolForDrops()), BlockModel.CUBE_TOP_BOTTOM, LootInfo.item(ModItems.CAP_RAD, 128, 128), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "block_cap_rad", "block_cap_rad_top", "block_cap_rad_top");

    public static final RegistryObject<Block> BLOCK_CAP_KORL = registerBlock("block_cap_korl",
            () -> new Block(BlockBehaviour.Properties.of().strength(5F, 10F).requiresCorrectToolForDrops()), BlockModel.CUBE_TOP_BOTTOM, LootInfo.item(ModItems.CAP_KORL, 128, 128), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "block_cap_korl", "block_cap_korl_top", "block_cap_korl_top");

    public static final RegistryObject<Block> BLOCK_CAP_FRITZ = registerBlock("block_cap_fritz",
            () -> new Block(BlockBehaviour.Properties.of().strength(5F, 10F).requiresCorrectToolForDrops()), BlockModel.CUBE_TOP_BOTTOM, LootInfo.item(ModItems.CAP_FRITZ, 128, 128), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD),
            "block_cap_fritz", "block_cap_fritz_top", "block_cap_fritz_top");

    public static final RegistryObject<Block> RED_CABLE_BOX = registerBlock("red_cable_box",
            () -> new com.hbm.blocks.network.PowerCableBox(BlockBehaviour.Properties.of().strength(5F, 10F)
                    .noOcclusion().requiresCorrectToolForDrops(), 0),
            BlockModel.CLASSIC_CABLE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "boxduct_cable_junction");

    public static final RegistryObject<Block> RED_CABLE_BOX_1 = registerBlock("red_cable_box_1",
            () -> new com.hbm.blocks.network.PowerCableBox(BlockBehaviour.Properties.of().strength(5F, 10F)
                    .noOcclusion().requiresCorrectToolForDrops(), 1),
            BlockModel.CLASSIC_CABLE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "boxduct_cable_junction");

    public static final RegistryObject<Block> RED_CABLE_BOX_2 = registerBlock("red_cable_box_2",
            () -> new com.hbm.blocks.network.PowerCableBox(BlockBehaviour.Properties.of().strength(5F, 10F)
                    .noOcclusion().requiresCorrectToolForDrops(), 2),
            BlockModel.CLASSIC_CABLE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "boxduct_cable_junction");

    public static final RegistryObject<Block> RED_CABLE_BOX_3 = registerBlock("red_cable_box_3",
            () -> new com.hbm.blocks.network.PowerCableBox(BlockBehaviour.Properties.of().strength(5F, 10F)
                    .noOcclusion().requiresCorrectToolForDrops(), 3),
            BlockModel.CLASSIC_CABLE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "boxduct_cable_junction");

    public static final RegistryObject<Block> RED_CABLE_BOX_4 = registerBlock("red_cable_box_4",
            () -> new com.hbm.blocks.network.PowerCableBox(BlockBehaviour.Properties.of().strength(5F, 10F)
                    .noOcclusion().requiresCorrectToolForDrops(), 4),
            BlockModel.CLASSIC_CABLE, LootInfo.self(), ToolInfo.pickaxe(ToolInfo.ToolLevel.WOOD), "boxduct_cable_junction");

}
