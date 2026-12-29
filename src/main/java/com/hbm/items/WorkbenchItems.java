package com.hbm.items;

import com.hbm.blocks.ModBlocks;
import com.hbm.datagen.models.ItemModelType;
import com.hbm.items.block.EnergyNetworkItem;
import com.hbm.items.machine.ImageHolotapeItem;
import com.hbm.items.machine.ItemCatalyst;
import com.hbm.items.machine.RuneItem;
import com.hbm.items.tool.PortableRadioItem;
import com.hbm.items.tool.RemoteDetonatorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

import static com.hbm.items.ModItems.register;
import static com.hbm.util.HBMEnums.CreativeTabRegistry.*;

public final class WorkbenchItems {
    private WorkbenchItems() {}

    // Load these registrations before the item registry event, outside ModItems' large initializer.
    static void bootstrap() {}

    public static final RegistryObject<Item> RUNE_BLANK = register(PARTS_TAB, "rune_blank",
            () -> new RuneItem(), ItemModelType.GENERATED);
    public static final RegistryObject<Item> RUNE_ISA = register(PARTS_TAB, "rune_isa",
            () -> new RuneItem(), ItemModelType.GENERATED);
    public static final RegistryObject<Item> RUNE_DAGAZ = register(PARTS_TAB, "rune_dagaz",
            () -> new RuneItem(), ItemModelType.GENERATED);
    public static final RegistryObject<Item> RUNE_HAGALAZ = register(PARTS_TAB, "rune_hagalaz",
            () -> new RuneItem(), ItemModelType.GENERATED);
    public static final RegistryObject<Item> RUNE_JERA = register(PARTS_TAB, "rune_jera",
            () -> new RuneItem(), ItemModelType.GENERATED);
    public static final RegistryObject<Item> RUNE_THURISAZ = register(PARTS_TAB, "rune_thurisaz",
            () -> new RuneItem(), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_LENS = register(CONTROL_TAB, "ams_lens",
            () -> new Item(new Item.Properties().durability(432_000_000)), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_BLANK = register(CONTROL_TAB, "ams_catalyst_blank",
            () -> new Item(new Item.Properties().stacksTo(1)), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_LITHIUM = register(CONTROL_TAB, "ams_catalyst_lithium",
            () -> new ItemCatalyst(0xFF2727, 0, 1.25F, 0.85F, 1.15F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_BERYLLIUM = register(CONTROL_TAB, "ams_catalyst_beryllium",
            () -> new ItemCatalyst(0x97978B, 0, 1.25F, 0.95F, 1.05F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_COPPER = register(CONTROL_TAB, "ams_catalyst_copper",
            () -> new ItemCatalyst(0xAADE29, 0, 1.25F, 1.00F, 1.00F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_COBALT = register(CONTROL_TAB, "ams_catalyst_cobalt",
            () -> new ItemCatalyst(0x789BBE, 0, 1.25F, 1.05F, 0.95F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_TUNGSTEN = register(CONTROL_TAB, "ams_catalyst_tungsten",
            () -> new ItemCatalyst(0xF5FF48, 0, 1.25F, 1.15F, 0.85F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_ALUMINIUM = register(CONTROL_TAB, "ams_catalyst_aluminium",
            () -> new ItemCatalyst(0xCCCCCC, 1000000, 1.15F, 0.85F, 1.15F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_IRON = register(CONTROL_TAB, "ams_catalyst_iron",
            () -> new ItemCatalyst(0xFF7E22, 1000000, 1.15F, 0.95F, 1.05F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_STRONTIUM = register(CONTROL_TAB, "ams_catalyst_strontium",
            () -> new ItemCatalyst(0xDD0D35, 1000000, 1.15F, 1.00F, 1.00F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_NIOBIUM = register(CONTROL_TAB, "ams_catalyst_niobium",
            () -> new ItemCatalyst(0x3BF1B6, 1000000, 1.15F, 1.05F, 0.95F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_CERIUM = register(CONTROL_TAB, "ams_catalyst_cerium",
            () -> new ItemCatalyst(0x1D3FFF, 1000000, 1.15F, 1.15F, 0.85F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_CAESIUM = register(CONTROL_TAB, "ams_catalyst_caesium",
            () -> new ItemCatalyst(0x6400FF, 2500000, 1.00F, 0.85F, 1.15F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_THORIUM = register(CONTROL_TAB, "ams_catalyst_thorium",
            () -> new ItemCatalyst(0x653B22, 2500000, 1.00F, 0.95F, 1.05F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_EUPHEMIUM = register(CONTROL_TAB, "ams_catalyst_euphemium",
            () -> new ItemCatalyst(0xFF9CD2, 2500000, 1.00F, 1.00F, 1.00F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_SCHRABIDIUM = register(CONTROL_TAB, "ams_catalyst_schrabidium",
            () -> new ItemCatalyst(0x32FFFF, 2500000, 1.00F, 1.05F, 0.95F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMS_CATALYST_DINEUTRONIUM = register(CONTROL_TAB, "ams_catalyst_dineutronium",
            () -> new ItemCatalyst(0x334077, 2500000, 1.00F, 1.15F, 0.85F), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DECO_EMITTER = register(BLOCK_TAB, "deco_emitter",
            () -> new BlockItem(ModBlocks.DECO_EMITTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL_VIRUS = register("crystal_virus",
            () -> new BlockItem(ModBlocks.CRYSTAL_VIRUS.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL_PULSAR = register("crystal_pulsar",
            () -> new BlockItem(ModBlocks.CRYSTAL_PULSAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL_HARDENED = register("crystal_hardened",
            () -> new BlockItem(ModBlocks.CRYSTAL_HARDENED.get(), new Item.Properties()));
    public static final RegistryObject<Item> PIPE_ANCHOR = register(MACHINE_TAB, "pipe_anchor",
            () -> new com.hbm.items.machine.ItemPipeAnchor(ModBlocks.PIPE_ANCHOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> PIPE_ANCHOR_EXHAUST = register(MACHINE_TAB, "pipe_anchor_exhaust",
            () -> new com.hbm.items.machine.ItemPipeAnchor(ModBlocks.PIPE_ANCHOR_EXHAUST.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_FURNACE_BRICK = register(MACHINE_TAB, "machine_furnace_brick",
            () -> new BlockItem(ModBlocks.MACHINE_FURNACE_BRICK.get(), new Item.Properties()));

    public static final RegistryObject<Item> FLAME_WAR = register(NUKE_TAB, "flame_war",
            () -> new BlockItem(ModBlocks.FLAME_WAR.get(), new Item.Properties()));

    public static final RegistryObject<Item> DET_MINER = register(NUKE_TAB, "det_miner",
            () -> new BlockItem(ModBlocks.DET_MINER.get(), new Item.Properties()));

    public static final RegistryObject<Item> BOMB_MULTI = register(NUKE_TAB, "bomb_multi",
            () -> new BlockItem(ModBlocks.BOMB_MULTI.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_DRAIN = register(MACHINE_TAB, "machine_drain",
            () -> new EnergyNetworkItem(ModBlocks.MACHINE_DRAIN.get(), new Item.Properties(), EnergyNetworkItem.Shape.DRAIN));
    public static final RegistryObject<Item> REACTOR_SENSOR = register(CONSUMABLE_TAB, "reactor_sensor",
            com.hbm.items.machine.ItemReactorSensor::new, ItemModelType.GENERATED);
    public static final RegistryObject<Item> REFUELER = register(BLOCK_TAB, "refueler",
            () -> new EnergyNetworkItem(ModBlocks.REFUELER.get(), new Item.Properties(), EnergyNetworkItem.Shape.REFUELER));

    public static final RegistryObject<Item> MACHINE_STORAGE_DRUM = register(MACHINE_TAB, "machine_storage_drum",
            () -> new EnergyNetworkItem(ModBlocks.MACHINE_STORAGE_DRUM.get(), new Item.Properties(), EnergyNetworkItem.Shape.STORAGE_DRUM));

    public static final RegistryObject<Item> MACHINE_MISSILE_ASSEMBLY = register(MISSILE_TAB, "machine_missile_assembly",
            () -> new EnergyNetworkItem(ModBlocks.MACHINE_MISSILE_ASSEMBLY.get(), new Item.Properties(), EnergyNetworkItem.Shape.MISSILE_ASSEMBLY));

    public static final RegistryObject<Item> DRONE_REQUEST = register(MACHINE_TAB, "drone_request",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRONE_PATROL = register(MACHINE_TAB, "drone_patrol",
            () -> new com.hbm.items.tool.ItemDrone(false, false), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRONE_PATROL_CHUNKLOADING = register(MACHINE_TAB, "drone_patrol_chunkloading",
            () -> new com.hbm.items.tool.ItemDrone(false, true), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRONE_PATROL_EXPRESS = register(MACHINE_TAB, "drone_patrol_express",
            () -> new com.hbm.items.tool.ItemDrone(true, false), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRONE_PATROL_EXPRESS_CHUNKLOADING = register(MACHINE_TAB, "drone_patrol_express_chunkloading",
            () -> new com.hbm.items.tool.ItemDrone(true, true), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRONE_LINKER = register(MACHINE_TAB, "drone_linker",
            () -> new com.hbm.items.tool.ItemDroneLinker(), ItemModelType.GENERATED);
    public static final RegistryObject<Item> DRONE_WAYPOINT_REQUEST = register(MACHINE_TAB, "drone_waypoint_request",
            () -> new com.hbm.items.block.ItemBlockRadioTorch(ModBlocks.DRONE_WAYPOINT_REQUEST.get(), new Item.Properties(),
                    com.hbm.util.ResLocation.ResLocation("textures/block/drone_waypoint_request.png")), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> DRONE_WAYPOINT = register(MACHINE_TAB, "drone_waypoint",
            () -> new com.hbm.items.block.ItemBlockRadioTorch(ModBlocks.DRONE_WAYPOINT.get(), new Item.Properties(),
                    com.hbm.util.ResLocation.ResLocation("textures/block/drone_waypoint.png")), ItemModelType.BUILTIN_ENTITY);
    public static final RegistryObject<Item> DRONE_CRATE_REQUESTER = register(MACHINE_TAB, "drone_crate_requester",
            () -> new BlockItem(ModBlocks.DRONE_CRATE_REQUESTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> DRONE_CRATE_PROVIDER = register(MACHINE_TAB, "drone_crate_provider",
            () -> new BlockItem(ModBlocks.DRONE_CRATE_PROVIDER.get(), new Item.Properties()));
    public static final RegistryObject<Item> DRONE_DOCK = register(MACHINE_TAB, "drone_dock",
            () -> new BlockItem(ModBlocks.DRONE_DOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> DRONE_CRATE = register(MACHINE_TAB, "drone_crate",
            () -> new BlockItem(ModBlocks.DRONE_CRATE.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_CONVEYOR_PRESS = register(MACHINE_TAB, "machine_conveyor_press",
            () -> new EnergyNetworkItem(ModBlocks.MACHINE_CONVEYOR_PRESS.get(), new Item.Properties(), EnergyNetworkItem.Shape.CONVEYOR_PRESS));

    public static final RegistryObject<Item> CARGO_ELEVATOR = register(MACHINE_TAB, "cargo_elevator",
            () -> new EnergyNetworkItem(ModBlocks.CARGO_ELEVATOR.get(), new Item.Properties(), EnergyNetworkItem.Shape.ELEVATOR));

    public static final RegistryObject<Item> FIREWORKS = register(NUKE_TAB, "fireworks",
            () -> new BlockItem(ModBlocks.FIREWORKS.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECON = register(MACHINE_TAB, "decon",
            () -> new BlockItem(ModBlocks.DECON.get(), new Item.Properties()));

    public static final RegistryObject<Item> VENT_CHLORINE = register(MACHINE_TAB, "vent_chlorine",
            () -> new BlockItem(ModBlocks.VENT_CHLORINE.get(), new Item.Properties()));

    public static final RegistryObject<Item> VENT_CHLORINE_SEAL = register(MACHINE_TAB, "vent_chlorine_seal",
            () -> new BlockItem(ModBlocks.VENT_CHLORINE_SEAL.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_TAPE_DRIVE = register(MISSILE_TAB, "machine_tape_drive",
            () -> new BlockItem(ModBlocks.MACHINE_TAPE_DRIVE.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_SATLINKER = register(MISSILE_TAB, "machine_satlinker",
            () -> new BlockItem(ModBlocks.MACHINE_SATLINKER.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_SIREN = register(MACHINE_TAB, "machine_siren",
            () -> new BlockItem(ModBlocks.MACHINE_SIREN.get(), new Item.Properties()));

    public static final RegistryObject<Item> MACHINE_AUTOCRAFTER = register(MACHINE_TAB, "machine_autocrafter",
            () -> new BlockItem(ModBlocks.MACHINE_AUTOCRAFTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> MACHINE_DETECTOR = register(MACHINE_TAB, "machine_detector",
            () -> new BlockItem(ModBlocks.MACHINE_DETECTOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> RED_CONNECTOR_SUPER = register(MACHINE_TAB, "red_connector_super",
            () -> new com.hbm.items.block.ItemConnectorRedWire(ModBlocks.RED_CONNECTOR_SUPER.get(), new Item.Properties()));
    public static final RegistryObject<Item> RED_PYLON = register(MACHINE_TAB, "red_pylon",
            () -> new EnergyNetworkItem(ModBlocks.RED_PYLON.get(), new Item.Properties(), EnergyNetworkItem.Shape.PYLON));
    public static final RegistryObject<Item> RED_PYLON_STEEL = register(MACHINE_TAB, "red_pylon_steel",
            () -> new EnergyNetworkItem(ModBlocks.RED_PYLON_STEEL.get(), new Item.Properties(), EnergyNetworkItem.Shape.PYLON));
    public static final RegistryObject<Item> RED_PYLON_MEDIUM_WOOD = register(MACHINE_TAB, "red_pylon_medium_wood",
            () -> new EnergyNetworkItem(ModBlocks.RED_PYLON_MEDIUM_WOOD.get(), new Item.Properties(), EnergyNetworkItem.Shape.MEDIUM_PYLON));
    public static final RegistryObject<Item> RED_PYLON_MEDIUM_WOOD_TRANSFORMER = register(MACHINE_TAB, "red_pylon_medium_wood_transformer",
            () -> new EnergyNetworkItem(ModBlocks.RED_PYLON_MEDIUM_WOOD_TRANSFORMER.get(), new Item.Properties(), EnergyNetworkItem.Shape.MEDIUM_PYLON));
    public static final RegistryObject<Item> RED_PYLON_MEDIUM_STEEL = register(MACHINE_TAB, "red_pylon_medium_steel",
            () -> new EnergyNetworkItem(ModBlocks.RED_PYLON_MEDIUM_STEEL.get(), new Item.Properties(), EnergyNetworkItem.Shape.MEDIUM_PYLON));
    public static final RegistryObject<Item> RED_PYLON_MEDIUM_STEEL_TRANSFORMER = register(MACHINE_TAB, "red_pylon_medium_steel_transformer",
            () -> new EnergyNetworkItem(ModBlocks.RED_PYLON_MEDIUM_STEEL_TRANSFORMER.get(), new Item.Properties(), EnergyNetworkItem.Shape.MEDIUM_PYLON));
    public static final RegistryObject<Item> MASS_STORAGE_0 = register(MACHINE_TAB, "mass_storage_0",
            () -> new BlockItem(ModBlocks.MASS_STORAGE_0.get(), new Item.Properties()));
    public static final RegistryObject<Item> MASS_STORAGE_1 = register(MACHINE_TAB, "mass_storage_1",
            () -> new BlockItem(ModBlocks.MASS_STORAGE_1.get(), new Item.Properties()));
    public static final RegistryObject<Item> MASS_STORAGE_2 = register(MACHINE_TAB, "mass_storage_2",
            () -> new BlockItem(ModBlocks.MASS_STORAGE_2.get(), new Item.Properties()));
    public static final RegistryObject<Item> MASS_STORAGE_3 = register(MACHINE_TAB, "mass_storage_3",
            () -> new BlockItem(ModBlocks.MASS_STORAGE_3.get(), new Item.Properties()));
    public static final RegistryObject<Item> RADIO_AUTOCAL = register(MACHINE_TAB, "radio_autocal",
            () -> new EnergyNetworkItem(ModBlocks.RADIO_AUTOCAL.get(), new Item.Properties(), EnergyNetworkItem.Shape.AUTOCAL));
    public static final RegistryObject<Item> FLOW_CONTROL_PUMP = register(MACHINE_TAB, "flow_control_pump",
            () -> new EnergyNetworkItem(ModBlocks.FLOW_CONTROL_PUMP.get(), new Item.Properties(), EnergyNetworkItem.Shape.FLOW_PUMP));
    public static final RegistryObject<Item> FLUID_VALVE = register(MACHINE_TAB, "fluid_valve",
            () -> new BlockItem(ModBlocks.FLUID_VALVE.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLUID_SWITCH = register(MACHINE_TAB, "fluid_switch",
            () -> new BlockItem(ModBlocks.FLUID_SWITCH.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLUID_COUNTER_VALVE = register(MACHINE_TAB, "fluid_counter_valve",
            () -> new BlockItem(ModBlocks.FLUID_COUNTER_VALVE.get(), new Item.Properties()));
    public static final RegistryObject<Item> RED_CABLE_PAINTABLE = register(MACHINE_TAB, "red_cable_paintable",
            () -> new BlockItem(ModBlocks.RED_CABLE_PAINTABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> DETONATOR_MULTI = register(MISSILE_TAB, "detonator_multi",
            () -> new RemoteDetonatorItem(RemoteDetonatorItem.Mode.MULTI), ItemModelType.HANDHELD);
    public static final RegistryObject<Item> DETONATOR_LASER = register(MISSILE_TAB, "detonator_laser",
            () -> new RemoteDetonatorItem(RemoteDetonatorItem.Mode.LASER), ItemModelType.HANDHELD);
    public static final RegistryObject<Item> FUSE = register(CONTROL_TAB, "fuse",
            () -> new Item(new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> HOLOTAPE_IMAGE_DIGAMMA = register(PARTS_TAB, "holotape_image_digamma",
            () -> new ImageHolotapeItem(), ItemModelType.GENERATED);
    public static final RegistryObject<Item> HOLOTAPE_IMAGE_RESTORED = register(PARTS_TAB, "holotape_image_restored",
            () -> new ImageHolotapeItem(), ItemModelType.GENERATED);
    public static final RegistryObject<Item> RTTY_PAGER = register(CONSUMABLE_TAB, "rtty_pager",
            () -> new PortableRadioItem(PortableRadioItem.Mode.PAGER), ItemModelType.GENERATED);
    public static final RegistryObject<Item> RTTY_DESIGNATOR = register(CONSUMABLE_TAB, "rtty_designator",
            () -> new PortableRadioItem(PortableRadioItem.Mode.DESIGNATOR), ItemModelType.GENERATED);
}
