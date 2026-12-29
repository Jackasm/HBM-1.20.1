package com.hbm.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn;
import com.hbm.blocks.generic.*;
import com.hbm.blocks.machine.BlockUF6Tank;
import com.hbm.blocks.machine.BlockVendingMachine;
import com.hbm.blocks.machine.MachineStirling;
import com.hbm.blocks.network.CableDiode;
import com.hbm.entity.CTBlockEntity;
import com.hbm.tileentity.block.*;
import com.hbm.tileentity.bomb.*;
import com.hbm.tileentity.conduit.ConduitTileEntity;
import com.hbm.tileentity.deco.*;
import com.hbm.tileentity.machine.*;
import com.hbm.tileentity.machine.oil.*;
import com.hbm.tileentity.machine.pwr.TileEntityPWRPart;
import com.hbm.tileentity.machine.pwr.TileEntityPWRController;
import com.hbm.tileentity.machine.pile.TileEntityPileBaseMK2;
import com.hbm.tileentity.machine.pile.TileEntityPileLoader;
import com.hbm.tileentity.machine.pile.TileEntityPileVent;
import com.hbm.tileentity.machine.pile.TileEntityPileControl;
import com.hbm.tileentity.machine.pile.TileEntityPileCore;
import com.hbm.tileentity.deco.TileEntityDecoEmitter;
import com.hbm.tileentity.network.*;
import com.hbm.tileentity.storage.*;
import com.hbm.tileentity.turret.TileEntityTurretHoward;
import com.hbm.tileentity.turret.TileEntityTurretHowardDamaged;
import com.hbm.tileentity.turret.TileEntityTurretSentry;
import com.hbm.tileentity.turret.TileEntityTurretSentryDamaged;
import com.hbm.util.RefStrings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@SuppressWarnings("ConstantConditions")
public class ModTileEntity {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, RefStrings.MODID);

    public static final RegistryObject<BlockEntityType<TileEntityMeteorSpawner>> METEOR_SPAWNER =
            BLOCK_ENTITIES.register("meteor_spawner",
                    () -> BlockEntityType.Builder.of(TileEntityMeteorSpawner::new,
                            ModBlocks.METEOR_SPAWNER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPABeamline>> PA_BEAMLINE =
            BLOCK_ENTITIES.register("pa_beamline", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.albion.TileEntityPABeamline(paBeamlineType(), pos, state),
                    ModBlocks.PA_BEAMLINE.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPABeamline> paBeamlineType() { return PA_BEAMLINE.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPASource>> PA_SOURCE =
            BLOCK_ENTITIES.register("pa_source", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.albion.TileEntityPASource(paSourceType(), pos, state),
                    ModBlocks.PA_SOURCE.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPASource> paSourceType() { return PA_SOURCE.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionKlystronCreative>> FUSION_KLYSTRON_CREATIVE =
            BLOCK_ENTITIES.register("fusion_klystron_creative", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.fusion.TileEntityFusionKlystronCreative(fusionKlystronCreativeType(), pos, state),
                    ModBlocks.FUSION_KLYSTRON_CREATIVE.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionKlystronCreative> fusionKlystronCreativeType() { return FUSION_KLYSTRON_CREATIVE.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionCoupler>> FUSION_COUPLER =
            BLOCK_ENTITIES.register("fusion_coupler", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.fusion.TileEntityFusionCoupler(fusionCouplerType(), pos, state),
                    ModBlocks.FUSION_COUPLER.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionCoupler> fusionCouplerType() { return FUSION_COUPLER.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionCollector>> FUSION_COLLECTOR =
            BLOCK_ENTITIES.register("fusion_collector", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.fusion.TileEntityFusionCollector(fusionCollectorType(), pos, state),
                    ModBlocks.FUSION_COLLECTOR.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionCollector> fusionCollectorType() { return FUSION_COLLECTOR.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionBoiler>> FUSION_BOILER =
            BLOCK_ENTITIES.register("fusion_boiler", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.fusion.TileEntityFusionBoiler(fusionBoilerType(), pos, state),
                    ModBlocks.FUSION_BOILER.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionBoiler> fusionBoilerType() { return FUSION_BOILER.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge>> FUSION_PLASMA_FORGE =
            BLOCK_ENTITIES.register("fusion_plasma_forge", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge(fusionPlasmaForgeType(), pos, state),
                    ModBlocks.FUSION_PLASMA_FORGE.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge> fusionPlasmaForgeType() { return FUSION_PLASMA_FORGE.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionBreeder>> FUSION_BREEDER =
            BLOCK_ENTITIES.register("fusion_breeder", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.fusion.TileEntityFusionBreeder(fusionBreederType(), pos, state),
                    ModBlocks.FUSION_BREEDER.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionBreeder> fusionBreederType() { return FUSION_BREEDER.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionMHDT>> FUSION_MHDT =
            BLOCK_ENTITIES.register("fusion_mhdt", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.fusion.TileEntityFusionMHDT(fusionMHDTType(), pos, state),
                    ModBlocks.FUSION_MHDT.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionMHDT> fusionMHDTType() { return FUSION_MHDT.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron>> FUSION_KLYSTRON =
            BLOCK_ENTITIES.register("fusion_klystron", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron(fusionKlystronType(), pos, state),
                    ModBlocks.FUSION_KLYSTRON.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron> fusionKlystronType() { return FUSION_KLYSTRON.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionTorus>> FUSION_TORUS =
            BLOCK_ENTITIES.register("fusion_torus", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.fusion.TileEntityFusionTorus(fusionTorusType(), pos, state),
                    ModBlocks.FUSION_TORUS.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.fusion.TileEntityFusionTorus> fusionTorusType() { return FUSION_TORUS.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPARFC>> PA_RFC =
            BLOCK_ENTITIES.register("pa_rfc", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.albion.TileEntityPARFC(paRFCType(), pos, state),
                    ModBlocks.PA_RFC.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPARFC> paRFCType() { return PA_RFC.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPAQuadrupole>> PA_QUADRUPOLE =
            BLOCK_ENTITIES.register("pa_quadrupole", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.albion.TileEntityPAQuadrupole(paQuadrupoleType(), pos, state),
                    ModBlocks.PA_QUADRUPOLE.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPAQuadrupole> paQuadrupoleType() { return PA_QUADRUPOLE.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPADipole>> PA_DIPOLE =
            BLOCK_ENTITIES.register("pa_dipole", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.albion.TileEntityPADipole(paDipoleType(), pos, state),
                    ModBlocks.PA_DIPOLE.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPADipole> paDipoleType() { return PA_DIPOLE.get(); }

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPADetector>> PA_DETECTOR =
            BLOCK_ENTITIES.register("pa_detector", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.machine.albion.TileEntityPADetector(paDetectorType(), pos, state),
                    ModBlocks.PA_DETECTOR.get()).build(null));
    private static BlockEntityType<com.hbm.tileentity.machine.albion.TileEntityPADetector> paDetectorType() { return PA_DETECTOR.get(); }

    public static final RegistryObject<BlockEntityType<TileEntityMachineCyclotron>> MACHINE_CYCLOTRON =
            BLOCK_ENTITIES.register("machine_cyclotron",
                    () -> BlockEntityType.Builder.of(TileEntityMachineCyclotron::new,
                            ModBlocks.MACHINE_CYCLOTRON.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineEPress>> MACHINE_EPRESS =
            BLOCK_ENTITIES.register("machine_epress",
                    () -> BlockEntityType.Builder.of(TileEntityMachineEPress::new,
                            ModBlocks.MACHINE_EPRESS.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachinePress>> MACHINE_PRESS =
            BLOCK_ENTITIES.register("machine_press",
                    () -> BlockEntityType.Builder.of(TileEntityMachinePress::new,
                            ModBlocks.MACHINE_PRESS.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityBarrel>> BARREL =
            BLOCK_ENTITIES.register("barrel", () ->
                    BlockEntityType.Builder.of(
                            (pos, state) -> new TileEntityBarrel(pos, state, 16000),
                            ModBlocks.BARREL_STEEL.get(),
                            ModBlocks.BARREL_ANTIMATTER.get(),
                            ModBlocks.BARREL_CORRODED.get(),
                            ModBlocks.BARREL_PLASTIC.get(),
                            ModBlocks.BARREL_TCALLOY.get()
                    ).build(null)
            );
    public static final RegistryObject<BlockEntityType<TileEntityWatzStruct>> WATZ_STRUCT =
            BLOCK_ENTITIES.register("watz_struct", () -> BlockEntityType.Builder.of(TileEntityWatzStruct::new, ModBlocks.STRUCT_WATZ_CORE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityWatz>> WATZ =
            BLOCK_ENTITIES.register("watz", () -> BlockEntityType.Builder.of(TileEntityWatz::new, ModBlocks.WATZ.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityBlastFurnace>> MACHINE_BLAST_FURNACE =
            BLOCK_ENTITIES.register("machine_blast_furnace",
                    () -> BlockEntityType.Builder.of(TileEntityBlastFurnace::new, ModBlocks.MACHINE_BLAST_FURNACE.get()).build(null));



    public static final RegistryObject<BlockEntityType<TileEntityFileCabinet>> FILING_CABINET =
            BLOCK_ENTITIES.register("filing_cabinet",
                    () -> BlockEntityType.Builder.of(TileEntityFileCabinet::new,
                            ModBlocks.FILING_CABINET.get(),
                            ModBlocks.FILING_CABINET_STEEL.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySupplyCrate>> SUPPLY_CRATE =
            BLOCK_ENTITIES.register("supply_crate",
                    () -> BlockEntityType.Builder.of(TileEntitySupplyCrate::new,
                            ModBlocks.CRATE_SUPPLIES.get(),
                            ModBlocks.CRATE_WEAPONS.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySimpleOBJ>> SIMPLE_OBJ_BLOCK =
            BLOCK_ENTITIES.register("simple_obj_block",
                    () -> BlockEntityType.Builder.of(TileEntitySimpleOBJ::new,
                            ModBlocks.WATZ_PUMP.get(),
                            ModBlocks.WATZ.get(),
                            ModBlocks.STEEL_SCAFFOLD_STEEL.get(),
                            ModBlocks.STEEL_SCAFFOLD_RED.get(),
                            ModBlocks.STEEL_SCAFFOLD_WHITE.get(),
                            ModBlocks.STEEL_SCAFFOLD_YELLOW.get(),
                            ModBlocks.STEEL_GRATE.get(),
                            ModBlocks.STEEL_GRATE_WIDE.get(),
                            ModBlocks.STEEL_BEAM.get(),
                            ModBlocks.STEEL_POLES.get(),
                            ModBlocks.TAPE_RECORDER.get(),
                            ModBlocks.ANVIL_IRON.get(),
                            ModBlocks.ANVIL_LEAD.get(),
                            ModBlocks.ANVIL_STEEL.get(),
                            ModBlocks.ANVIL_ARSENIC_BRONZE.get(),
                            ModBlocks.ANVIL_BISMUTH_BRONZE.get(),
                            ModBlocks.ANVIL_DNT.get(),
                            ModBlocks.ANVIL_DESH.get(),
                            ModBlocks.ANVIL_FERROURANIUM.get(),
                            ModBlocks.ANVIL_OSMIRIDIUM.get(),
                            ModBlocks.ANVIL_SATURNITE.get(),
                            ModBlocks.ANVIL_SCHRABIDATE.get(),
                            ModBlocks.ANVIL_MURKY.get(),
                            ModBlocks.TAINT_BARREL.get(),
                            ModBlocks.LOX_BARREL.get(),
                            ModBlocks.RED_BARREL.get(),
                            ModBlocks.YELLOW_BARREL.get(),
                            ModBlocks.VITRIFIED_BARREL.get(),
                            ModBlocks.PINK_BARREL.get(),
                            ModBlocks.SPOTLIGHT_INCANDESCENT.get(),
                            ModBlocks.SPOTLIGHT_INCANDESCENT_OFF.get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.WHITE).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.ORANGE).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.MAGENTA).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.LIGHT_BLUE).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.YELLOW).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.LIME).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.PINK).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.GRAY).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.LIGHT_GRAY).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.CYAN).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.PURPLE).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.BLUE).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.BROWN).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.GREEN).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.RED).get(),
                            ModBlocks.COLORED_LAMPS.get(net.minecraft.world.item.DyeColor.BLACK).get(),
                            ModBlocks.SPOTLIGHT_FLUORO.get(),
                            ModBlocks.SPOTLIGHT_FLUORO_OFF.get(),
                            ModBlocks.SPOTLIGHT_HALOGEN.get(),
                            ModBlocks.SPOTLIGHT_HALOGEN_OFF.get(),
                            ModBlocks.DECO_CRT.get(),
                            ModBlocks.BARBED_WIRE.get(),
                            ModBlocks.BARBED_WIRE_FIRE.get(),
                            ModBlocks.BARBED_WIRE_POISON.get(),
                            ModBlocks.BARBED_WIRE_ACID.get(),
                            ModBlocks.BARBED_WIRE_WITHER.get(),
                            ModBlocks.BARBED_WIRE_ULTRA_DEATH.get()
                            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFloodlight>> FLOODLIGHT =
            BLOCK_ENTITIES.register("floodlight", () -> BlockEntityType.Builder.of(
                    TileEntityFloodlight::new, ModBlocks.FLOODLIGHT.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFloodlightBeam>> FLOODLIGHT_BEAM =
            BLOCK_ENTITIES.register("floodlight_beam", () -> BlockEntityType.Builder.of(
                    TileEntityFloodlightBeam::new, ModBlocks.FLOODLIGHT_BEAM.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityDeco>> DECO =
            BLOCK_ENTITIES.register("deco", () -> BlockEntityType.Builder.of(
                    TileEntityDeco::new,
                    ModBlocks.BOAT.get(),
                    ModBlocks.POLE_TOP.get(),
                    ModBlocks.POLE_SATELLITE_RECEIVER.get(),
                    ModBlocks.BOXCAR.get(),
                    ModBlocks.STEEL_ROOF.get(),
                    ModBlocks.STEEL_WALL.get(),
                    ModBlocks.STEEL_CORNER.get(),
                    ModBlocks.SAT_RADAR.get(),
                    ModBlocks.SAT_RESONATOR.get(),
                    ModBlocks.SAT_SCANNER.get(),
                    ModBlocks.SAT_MAPPER.get(),
                    ModBlocks.SAT_LASER.get(),
                    ModBlocks.SAT_FOEQ.get(),
                    ModBlocks.DECO_COMPUTER.get()
            ).build(null));


    public static final RegistryObject<BlockEntityType<TileEntityVolcanoCore>> VOLCANO_CORE =
            BLOCK_ENTITIES.register("volcano_core",
                    () -> BlockEntityType.Builder.of(
                            TileEntityVolcanoCore::new,
                            ModBlocks.VOLCANO_CORE.get(),
                            ModBlocks.VOLCANO_RAD_CORE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityDecoBlockAltF>> DECO_BLOCK_ALT_F =
            BLOCK_ENTITIES.register("deco_block_alt_f",
                    () -> BlockEntityType.Builder.of(
                            TileEntityDecoBlockAltF::new,
                            ModBlocks.STATUE_ELB_F.get()
                    ).build(null));


    public static final RegistryObject<BlockEntityType<TileEntityRadioRec>> RADIOREC =
            BLOCK_ENTITIES.register("radiorec",
                    () -> BlockEntityType.Builder.of(
                            TileEntityRadioRec::new,
                            ModBlocks.RADIOREC.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityBroadcaster>> BROADCASTER =
            BLOCK_ENTITIES.register("broadcaster",
                    () -> BlockEntityType.Builder.of(
                            TileEntityBroadcaster::new,
                            ModBlocks.BROADCASTER_PC.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineFluidTank>> MACHINE_FLUID_TANK =
            BLOCK_ENTITIES.register("machine_fluid_tank",
                    () -> BlockEntityType.Builder.of(
                            TileEntityMachineFluidTank::new,
                            ModBlocks.MACHINE_FLUIDTANK.get()
                    ).build(null));

    /**
     * Прокси-заглушки мультиблоков. Тип обязан быть зарегистрирован на всех
     * блоках, которые создают {@link TileEntityProxyCombo} в
     * {@code newBlockEntity}: блок в списке типа — часть контракта BE, и без
     * него прокси-сущность не принадлежит своему блоку при сохранении и
     * загрузке чанка.
     */
    public static final RegistryObject<BlockEntityType<TileEntityProxyCombo>> PROXY_COMBO =
            BLOCK_ENTITIES.register("proxy_combo", () ->
                    BlockEntityType.Builder.of(
                            TileEntityProxyCombo::new, ModBlocks.RBMK_BOILER.get(), ModBlocks.RBMK_COOLER.get(), ModBlocks.RBMK_LOADER.get(),
                            ModBlocks.RBMK_AUTOLOADER.get(), ModBlocks.RBMK_HEATER.get(), ModBlocks.RBMK_OUTGASSER.get(),
                            ModBlocks.FUSION_PLASMA_FORGE.get(), ModBlocks.FUSION_BREEDER.get(), ModBlocks.FUSION_BOILER.get(), ModBlocks.FUSION_MHDT.get(), ModBlocks.FUSION_KLYSTRON.get(), ModBlocks.FUSION_TORUS.get(), ModBlocks.PA_SOURCE.get(), ModBlocks.PA_RFC.get(), ModBlocks.PA_QUADRUPOLE.get(), ModBlocks.PA_DIPOLE.get(), ModBlocks.PA_DETECTOR.get(), ModBlocks.MACHINE_ASSEMBLY_MACHINE.get(), ModBlocks.MACHINE_ASSEMBLY_FACTORY.get(), ModBlocks.MACHINE_CHEMICAL_FACTORY.get(),
                            ModBlocks.MACHINE_PRECASS.get(),
                            ModBlocks.MACHINE_SUPERCOMPUTER.get(),
                            ModBlocks.DUMMY_BLOCK.get(),
                            ModBlocks.COMPACT_LAUNCHER.get(),
                            ModBlocks.LAUNCH_PAD.get(),
                            ModBlocks.LAUNCH_PAD_LARGE.get(),
                            ModBlocks.LAUNCH_PAD_RUSTED.get(),
                            ModBlocks.LAUNCH_TABLE.get(),
                            ModBlocks.FURNACE_COMBINATION.get(),
                            ModBlocks.FURNACE_IRON.get(),
                            ModBlocks.FURNACE_STEEL.get(),
                            ModBlocks.HEATER_FIREBOX.get(),
                            ModBlocks.HEATER_OILBURNER.get(),
                            ModBlocks.HEATER_HEATEX.get(),
                            ModBlocks.HEATER_OVEN.get(),
                            ModBlocks.HEATER_ELECTRIC.get(),
                            ModBlocks.MACHINE_ROCKMILL.get(),
                            ModBlocks.MACHINE_AMMO_PRESS.get(),
                            ModBlocks.MACHINE_ARC_WELDER.get(),
                            ModBlocks.MACHINE_ASHPIT.get(),
                            ModBlocks.CHIMNEY_BRICK.get(), ModBlocks.CHIMNEY_INDUSTRIAL.get(),
                            ModBlocks.MACHINE_BLAST_FURNACE.get(),
                            ModBlocks.MACHINE_CENTRIFUGE.get(),
                            ModBlocks.MACHINE_COMPRESSOR.get(),
                            ModBlocks.MACHINE_CRUCIBLE.get(),
                            ModBlocks.MACHINE_CRYSTALLIZER.get(),
                            ModBlocks.MACHINE_FLUIDTANK.get(),
                            ModBlocks.MACHINE_FRACTION_TOWER.get(),
                            ModBlocks.MACHINE_GAS_CENT.get(),
                            ModBlocks.MACHINE_HEAT_BOILER.get(),
                            ModBlocks.MACHINE_INDUSTRIAL_BOILER.get(),
                            ModBlocks.MACHINE_PRESS.get(),
                            ModBlocks.PUMP_STEAM.get(),
                            ModBlocks.PUMP_ELECTRIC.get(),
                            ModBlocks.MACHINE_PUMPJACK.get(),
                            ModBlocks.MACHINE_FRACKING_TOWER.get(),
                            ModBlocks.MACHINE_COKER.get(),
                            ModBlocks.MACHINE_LIQUEFACTOR.get(),
                            ModBlocks.MACHINE_MIXER.get(),
                            ModBlocks.MACHINE_COMPRESSOR_COMPACT.get(),
                            ModBlocks.MACHINE_SOLIDIFIER.get(),
                            ModBlocks.MACHINE_FEL.get(),
                            ModBlocks.MACHINE_SILEX.get(),
                            ModBlocks.MACHINE_WOOD_BURNER.get(),
                            ModBlocks.MACHINE_COMBUSTION_ENGINE.get(),
                            ModBlocks.MACHINE_ORBUS.get(),
                            ModBlocks.MACHINE_ANNIHILATOR.get(),
                            ModBlocks.MACHINE_DEUTERIUM_TOWER.get(),
                            ModBlocks.MACHINE_BAT9000.get(),
                            ModBlocks.MACHINE_BIGASSTANK.get(),
                            ModBlocks.MACHINE_EXPOSURE_CHAMBER.get(),
                            ModBlocks.MACHINE_MINING_LASER.get(),
                            ModBlocks.MACHINE_RADIOLYSIS.get(),
                            ModBlocks.MACHINE_INTAKE.get(),
                            ModBlocks.MACHINE_FLARE.get(),
                            ModBlocks.MACHINE_REFINERY.get(),
                            ModBlocks.MACHINE_HEPHAESTUS.get(),
                            ModBlocks.MACHINE_CATALYTIC_CRACKER.get(),
                            // Oil P6-P8 port dummies also instantiate TileEntityProxyCombo.
                            ModBlocks.MACHINE_VACUUM_DISTILL.get(),
                            ModBlocks.MACHINE_HYDROTREATER.get(),
                            ModBlocks.MACHINE_CATALYTIC_REFORMER.get(),
                            ModBlocks.MACHINE_ROTARY_FURNACE.get(),
                            ModBlocks.SAT_DOCK.get(),
                            ModBlocks.MACHINE_SAWMILL.get(),
                            ModBlocks.MACHINE_SOLAR_BOILER.get(),
                            ModBlocks.MACHINE_SOLDERING_STATION.get(),
                            ModBlocks.MACHINE_STEAM_ENGINE.get(),
                            ModBlocks.MACHINE_STIRLING.get(),
                            ModBlocks.MACHINE_STIRLING_STEEL.get(),
                            ModBlocks.MACHINE_STIRLING_CREATIVE.get(),
                            ModBlocks.REACTOR_ZIRNOX.get(),
                            ModBlocks.ZIRNOX_DESTROYED.get(),
                            ModBlocks.TURRET_CHEKHOV.get(),
                            ModBlocks.TURRET_FRIENDLY.get(),
                            ModBlocks.TURRET_JEREMY.get(),
                            ModBlocks.TURRET_TAUON.get(),
                            ModBlocks.TURRET_RICHARD.get(),
                            ModBlocks.TURRET_MAXWELL.get(),
                            ModBlocks.TURRET_FRITZ.get(),
                            ModBlocks.TURRET_ARTY.get(),
                            ModBlocks.TURRET_HIMARS.get(),
                            ModBlocks.TURRET_HOWARD.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileEntityCoreEmitter>> DFC_EMITTER =
            BLOCK_ENTITIES.register("dfc_emitter", () -> BlockEntityType.Builder.of(TileEntityCoreEmitter::new,
                    ModBlocks.DFC_EMITTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityDecoEmitter>> DECO_EMITTER =
            BLOCK_ENTITIES.register("deco_emitter", () -> BlockEntityType.Builder.of(TileEntityDecoEmitter::new,
                    ModBlocks.DECO_EMITTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFluidPipeAnchor>> PIPE_ANCHOR =
            BLOCK_ENTITIES.register("pipe_anchor", () -> BlockEntityType.Builder.of(TileEntityFluidPipeAnchor::new,
                    ModBlocks.PIPE_ANCHOR.get(), ModBlocks.PIPE_ANCHOR_EXHAUST.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.pneumatic.TileEntityPneumaticPipeAnchor>> PIPE_ANCHOR_PNEUMATIC =
            BLOCK_ENTITIES.register("pipe_anchor_pneumatic", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.network.pneumatic.TileEntityPneumaticPipeAnchor::new,
                    ModBlocks.PIPE_ANCHOR_PNEUMATIC.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageAccess>> PNEUMATIC_STORAGE_ACCESS =
            BLOCK_ENTITIES.register("pneumatic_storage_access", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageAccess(ModTileEntity.PNEUMATIC_STORAGE_ACCESS.get(), pos, state),
                    ModBlocks.PNEUMATIC_STORAGE_ACCESS.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageImporter>> PNEUMATIC_STORAGE_IMPORTER =
            BLOCK_ENTITIES.register("pneumatic_storage_importer", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageImporter(ModTileEntity.PNEUMATIC_STORAGE_IMPORTER.get(), pos, state),
                    ModBlocks.PNEUMATIC_STORAGE_IMPORTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageExporter>> PNEUMATIC_STORAGE_EXPORTER =
            BLOCK_ENTITIES.register("pneumatic_storage_exporter", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageExporter(ModTileEntity.PNEUMATIC_STORAGE_EXPORTER.get(), pos, state),
                    ModBlocks.PNEUMATIC_STORAGE_EXPORTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageMono>> PNEUMATIC_STORAGE_MONO =
            BLOCK_ENTITIES.register("pneumatic_storage_mono", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageMono(ModTileEntity.PNEUMATIC_STORAGE_MONO.get(), pos, state),
                    ModBlocks.PNEUMATIC_STORAGE_MONO.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageClutter>> PNEUMATIC_STORAGE_CLUTTER =
            BLOCK_ENTITIES.register("pneumatic_storage_clutter", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageClutter(ModTileEntity.PNEUMATIC_STORAGE_CLUTTER.get(), pos, state),
                    ModBlocks.PNEUMATIC_STORAGE_CLUTTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube>> PNEUMATIC_TUBE =
            BLOCK_ENTITIES.register("pneumatic_tube", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube(
                            ModTileEntity.PNEUMATIC_TUBE.get(), pos, state),
                    ModBlocks.PNEUMATIC_TUBE.get(), ModBlocks.PNEUMATIC_TUBE_PAINTABLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPipeBaseNT>> FLUID_DUCT =
            BLOCK_ENTITIES.register("fluid_duct", () ->
                    BlockEntityType.Builder.of(
                            TileEntityPipeBaseNT::new,
                            ModBlocks.FLUID_DUCT.get(),
                            ModBlocks.FLUID_DUCT_SILVER.get(),
                            ModBlocks.FLUID_DUCT_COLORED.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileEntityPipeBoxNT>> FLUID_DUCT_BOX =
            BLOCK_ENTITIES.register("fluid_duct_box", () ->
                    BlockEntityType.Builder.of(
                            TileEntityPipeBoxNT::new,
                            ModBlocks.FLUID_DUCT_BOX_SILVER.get(),
                            ModBlocks.FLUID_DUCT_BOX_COPPER.get(),
                            ModBlocks.FLUID_DUCT_BOX_WHITE.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileEntityPipeExhaust>> FLUID_DUCT_EXHAUST =
            BLOCK_ENTITIES.register("fluid_duct_exhaust",
            () -> BlockEntityType.Builder.of(TileEntityPipeExhaust::new, ModBlocks.FLUID_DUCT_EXHAUST.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityHeaterFirebox>> HEATER_FIREBOX =
            BLOCK_ENTITIES.register("heater_firebox",
                    () -> BlockEntityType.Builder.of(
                            TileEntityHeaterFirebox::new,
                            ModBlocks.HEATER_FIREBOX.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityAshpit>> ASHPIT =
            BLOCK_ENTITIES.register("ashpit",
                    () -> BlockEntityType.Builder.of(
                            TileEntityAshpit::new,
                            ModBlocks.MACHINE_ASHPIT.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityHeaterOven>> HEATER_OVEN =
            BLOCK_ENTITIES.register("heater_oven",
                    () -> BlockEntityType.Builder.of(TileEntityHeaterOven::new,
                            ModBlocks.HEATER_OVEN.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityHeaterOilburner>> HEATER_OILBURNER =
            BLOCK_ENTITIES.register("heater_oilburner",
                    () -> BlockEntityType.Builder.of(TileEntityHeaterOilburner::new,
                            ModBlocks.HEATER_OILBURNER.get()
                    ).build(null));
    public static final RegistryObject<BlockEntityType<TileEntityHeaterHeatex>> HEATER_HEATEX =
            BLOCK_ENTITIES.register("heater_heatex",
                    () -> BlockEntityType.Builder.of(TileEntityHeaterHeatex::new,
                            ModBlocks.HEATER_HEATEX.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFurnaceSteel>> FURNACE_STEEL =
            BLOCK_ENTITIES.register("furnace_steel",
                    () -> BlockEntityType.Builder.of(TileEntityFurnaceSteel::new,
                            ModBlocks.FURNACE_STEEL.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFurnaceIron>> FURNACE_IRON =
            BLOCK_ENTITIES.register("furnace_iron",
                    () -> BlockEntityType.Builder.of(TileEntityFurnaceIron::new,
                            ModBlocks.FURNACE_IRON.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFurnaceCombination>> FURNACE_COMBINATION =
            BLOCK_ENTITIES.register("furnace_combination",
                    () -> BlockEntityType.Builder.of(TileEntityFurnaceCombination::new,
                            ModBlocks.FURNACE_COMBINATION.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySawmill>> SAWMILL =
            BLOCK_ENTITIES.register("sawmill",
                    () -> BlockEntityType.Builder.of(TileEntitySawmill::new,
                            ModBlocks.MACHINE_SAWMILL.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityHeatBoiler>> HEAT_BOILER =
            BLOCK_ENTITIES.register("heat_boiler",
                    () -> BlockEntityType.Builder.of(TileEntityHeatBoiler::new,
                            ModBlocks.MACHINE_HEAT_BOILER.get()
                    ).build(null));
    public static final RegistryObject<BlockEntityType<TileEntityHeatBoilerIndustrial>> INDUSTRIAL_BOILER =
            BLOCK_ENTITIES.register("industrial_boiler",
                    () -> BlockEntityType.Builder.of(TileEntityHeatBoilerIndustrial::new,
                            ModBlocks.MACHINE_INDUSTRIAL_BOILER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineThresher>> THRESHER =
            BLOCK_ENTITIES.register("thresher", () -> BlockEntityType.Builder.of(
                    TileEntityMachineThresher::new, ModBlocks.MACHINE_THRESHER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineAutosaw>> AUTOSAW =
            BLOCK_ENTITIES.register("autosaw",
                    () -> BlockEntityType.Builder.of(TileEntityMachineAutosaw::new,
                            ModBlocks.MACHINE_AUTOSAW.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukeCustom>> NUKE_CUSTOM =
            BLOCK_ENTITIES.register("nuke_custom",
                    () -> BlockEntityType.Builder.of(TileEntityNukeCustom::new,
                            ModBlocks.NUKE_CUSTOM.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityLandmine>> LANDMINE =
            BLOCK_ENTITIES.register("landmine", () -> BlockEntityType.Builder.of(
                    TileEntityLandmine::new,
                    ModBlocks.MINE_AP.get(),
                    ModBlocks.MINE_HE.get(),
                    ModBlocks.MINE_SHRAP.get(),
                    ModBlocks.MINE_FAT.get(),
                    ModBlocks.MINE_NAVAL.get()
            ).build(null));


    public static final RegistryObject<BlockEntityType<TileEntityBobble>> BOBBLE =
            BLOCK_ENTITIES.register("bobble", () -> BlockEntityType.Builder.of(
                    TileEntityBobble::new, ModBlocks.BOBBLEHEAD.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityDetCord>> DET_CORD =
            BLOCK_ENTITIES.register("det_cord",
                    () -> BlockEntityType.Builder.of(TileEntityDetCord::new,
                            ModBlocks.DET_CORD.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCargoContainer>> CARGO_CONTAINER =
            BLOCK_ENTITIES.register("cargo_container",
                    () -> BlockEntityType.Builder.of(TileEntityCargoContainer::new,
                                    ModBlocks.CARGO_CONTAINER.get())
                    .build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineGasCent>> GAS_CENTRIFUGE =
            BLOCK_ENTITIES.register("machine_gas_cent",
                    () -> BlockEntityType.Builder.of(TileEntityMachineGasCent::new,
                            ModBlocks.MACHINE_GAS_CENT.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineDiesel>> MACHINE_DIESEL =
            BLOCK_ENTITIES.register("machine_diesel",
            () -> BlockEntityType.Builder.of(TileEntityMachineDiesel::new,
                    ModBlocks.MACHINE_DIESEL.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineArcFurnaceLarge>> MACHINE_ARC_FURNACE_LARGE =
            BLOCK_ENTITIES.register("machine_arc_furnace_large",
                    () -> BlockEntityType.Builder.of(TileEntityMachineArcFurnaceLarge::new,
                            ModBlocks.MACHINE_ARC_FURNACE_LARGE.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityElectrolyser>> ELECTROLYSER =
            BLOCK_ENTITIES.register("machine_electrolyser",
                    () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityElectrolyser::new,
                            ModBlocks.MACHINE_ELECTROLYSER.get()).build(null));
    public static final RegistryObject<BlockEntityType<TileEntityMachinePyroOven>> MACHINE_PYRO_OVEN =
            BLOCK_ENTITIES.register("machine_pyro_oven",
                    () -> BlockEntityType.Builder.of(TileEntityMachinePyroOven::new,
                            ModBlocks.MACHINE_PYRO_OVEN.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineExcavator>> MACHINE_EXCAVATOR =
            BLOCK_ENTITIES.register("machine_excavator",
                    () -> BlockEntityType.Builder.of(TileEntityMachineExcavator::new,
                            ModBlocks.MACHINE_EXCAVATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineCentrifuge>> MACHINE_CENTRIFUGE =
            BLOCK_ENTITIES.register("machine_centrifuge",
            () -> BlockEntityType.Builder.of(TileEntityMachineCentrifuge::new,
                    ModBlocks.MACHINE_CENTRIFUGE.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineHephaestus>> MACHINE_HEPHAESTUS =
            BLOCK_ENTITIES.register("machine_hephaestus",
            () -> BlockEntityType.Builder.of(TileEntityMachineHephaestus::new,
                    ModBlocks.MACHINE_HEPHAESTUS.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineRefinery>> MACHINE_REFINERY =
            BLOCK_ENTITIES.register("machine_refinery",
            () -> BlockEntityType.Builder.of(TileEntityMachineRefinery::new,
                    ModBlocks.MACHINE_REFINERY.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachinePumpjack>> MACHINE_PUMPJACK =
            BLOCK_ENTITIES.register("machine_pumpjack",
            () -> BlockEntityType.Builder.of(TileEntityMachinePumpjack::new,
                    ModBlocks.MACHINE_PUMPJACK.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.oil.TileEntityMachineFrackingTower>> MACHINE_FRACKING_TOWER =
            BLOCK_ENTITIES.register("machine_fracking_tower",
            () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.oil.TileEntityMachineFrackingTower::new,
                    ModBlocks.MACHINE_FRACKING_TOWER.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.oil.TileEntityMachineCoker>> MACHINE_COKER =
            BLOCK_ENTITIES.register("machine_coker",
                    () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.oil.TileEntityMachineCoker::new,
                            ModBlocks.MACHINE_COKER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineCompressorCompact>> MACHINE_COMPRESSOR_COMPACT =
            BLOCK_ENTITIES.register("machine_compressor_compact",
                    () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityMachineCompressorCompact::new,
                            ModBlocks.MACHINE_COMPRESSOR_COMPACT.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.oil.TileEntityMachineLiquefactor>> MACHINE_LIQUEFACTOR =
            BLOCK_ENTITIES.register("machine_liquefactor",
                    () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.oil.TileEntityMachineLiquefactor::new,
                            ModBlocks.MACHINE_LIQUEFACTOR.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineMixer>> MACHINE_MIXER =
            BLOCK_ENTITIES.register("machine_mixer",
                    () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityMachineMixer::new,
                            ModBlocks.MACHINE_MIXER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.oil.TileEntityMachineSolidifier>> MACHINE_SOLIDIFIER =
            BLOCK_ENTITIES.register("machine_solidifier",
                    () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.oil.TileEntityMachineSolidifier::new,
                            ModBlocks.MACHINE_SOLIDIFIER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineRadiolysis>> MACHINE_RADIOLYSIS =
            BLOCK_ENTITIES.register("machine_radiolysis",
            () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityMachineRadiolysis::new,
                    ModBlocks.MACHINE_RADIOLYSIS.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineIntake>> MACHINE_INTAKE =
            BLOCK_ENTITIES.register("machine_intake", () -> BlockEntityType.Builder.of(
                    TileEntityMachineIntake::new, ModBlocks.MACHINE_INTAKE.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.oil.TileEntityMachineGasFlare>> MACHINE_FLARE =
            BLOCK_ENTITIES.register("machine_flare",
            () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.oil.TileEntityMachineGasFlare::new,
                    ModBlocks.MACHINE_FLARE.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineOilWell>> MACHINE_OIL_WELL =
            BLOCK_ENTITIES.register("machine_oil_well",
            () -> BlockEntityType.Builder.of(TileEntityMachineOilWell::new,
                    ModBlocks.MACHINE_OIL_WELL.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineCompressor>> MACHINE_COMPRESSOR =
            BLOCK_ENTITIES.register("machine_compressor",
            () -> BlockEntityType.Builder.of(TileEntityMachineCompressor::new,
                    ModBlocks.MACHINE_COMPRESSOR.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<PaintableCableEntity>> PAINTABLE_CABLE =
            BLOCK_ENTITIES.register("red_cable_paintable", () -> BlockEntityType.Builder.of(
                    PaintableCableEntity::new, ModBlocks.RED_CABLE_PAINTABLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCableBaseNT>> RED_CABLE =
            BLOCK_ENTITIES.register("red_cable",
            () -> BlockEntityType.Builder.of(TileEntityCableBaseNT::new,
                    ModBlocks.RED_CABLE.get(),
                    ModBlocks.MACHINE_BATTERY_REDD.get(),
                    ModBlocks.MACHINE_BATTERY_SOCKET.get(),
                    ModBlocks.SUBSTATION.get(),
                    ModBlocks.RED_CABLE_BOX.get(),
                    ModBlocks.RED_CABLE_BOX_1.get(),
                    ModBlocks.RED_CABLE_BOX_2.get(),
                    ModBlocks.RED_CABLE_BOX_3.get(),
                    ModBlocks.RED_CABLE_BOX_4.get(),
                    ModBlocks.RED_WIRE_COATED.get(),
                    ModBlocks.CABLE_DIODE.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCableSwitch>> CABLE_SWITCH =
            BLOCK_ENTITIES.register("cable_switch",
            () -> BlockEntityType.Builder.of(TileEntityCableSwitch::new,
                    ModBlocks.CABLE_SWITCH.get(),
                    // Детектор — тот же рубильник по эталону 1.7.10. Без этой строки его
                    // сущность считается невалидной для блока: тикер не регистрируется,
                    // ощущение «invalid for ticking» в логе и узла нет (#180).
                    ModBlocks.CABLE_DETECTOR.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachinePumpSteam>> MACHINE_PUMP_STEAM =
            BLOCK_ENTITIES.register("machine_pump_steam",
            () -> BlockEntityType.Builder.of(TileEntityMachinePumpSteam::new,
                    ModBlocks.PUMP_STEAM.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachinePumpElectric>> MACHINE_PUMP_ELECTRIC =
            BLOCK_ENTITIES.register("machine_pump_electric",
            () -> BlockEntityType.Builder.of(TileEntityMachinePumpElectric::new,
                    ModBlocks.PUMP_ELECTRIC.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityStirling>> MACHINE_STIRLING =
            BLOCK_ENTITIES.register("machine_stirling",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> {
                        Block block = state.getBlock();
                        if (block instanceof MachineStirling stirling) {
                            return new TileEntityStirling(pos, state, stirling.type);
                        }
                        return new TileEntityStirling(pos, state, MachineStirling.StirlingType.NORMAL);
                    },
                    ModBlocks.MACHINE_STIRLING.get(),
                    ModBlocks.MACHINE_STIRLING_STEEL.get(),
                    ModBlocks.MACHINE_STIRLING_CREATIVE.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySteamEngine>> MACHINE_STEAM_ENGINE =
            BLOCK_ENTITIES.register("machine_steam_engine",
            () -> BlockEntityType.Builder.of(TileEntitySteamEngine::new,
                    ModBlocks.MACHINE_STEAM_ENGINE.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityChungus>> MACHINE_CHUNGUS =
            BLOCK_ENTITIES.register("machine_chungus",
                    () -> BlockEntityType.Builder.of(TileEntityChungus::new,
                            ModBlocks.MACHINE_CHUNGUS.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineTurbineGas>> MACHINE_TURBINEGAS =
            BLOCK_ENTITIES.register("machine_turbinegas",
                    () -> BlockEntityType.Builder.of(TileEntityMachineTurbineGas::new,
                            ModBlocks.MACHINE_TURBINEGAS.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineTurbofan>> MACHINE_TURBOFAN =
            BLOCK_ENTITIES.register("machine_turbofan", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityMachineTurbofan::new, ModBlocks.MACHINE_TURBOFAN.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineStrandCaster>> MACHINE_STRAND_CASTER =
            BLOCK_ENTITIES.register("machine_strand_caster", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityMachineStrandCaster::new, ModBlocks.MACHINE_STRAND_CASTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineRadGen>> MACHINE_RADGEN =
            BLOCK_ENTITIES.register("machine_radgen", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityMachineRadGen::new, ModBlocks.MACHINE_RADGEN.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityForceField>> MACHINE_FORCEFIELD =
            BLOCK_ENTITIES.register("machine_forcefield", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityForceField::new, ModBlocks.MACHINE_FORCEFIELD.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineRadarLarge>> MACHINE_RADAR_LARGE =
            BLOCK_ENTITIES.register("machine_radar_large", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityMachineRadarLarge::new, ModBlocks.MACHINE_RADAR_LARGE.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityLaunchPadLambda>> LAUNCH_PAD_LAMBDA =
            BLOCK_ENTITIES.register("launch_pad_lambda", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityLaunchPadLambda::new, ModBlocks.LAUNCH_PAD_LAMBDA.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityLaunchPadSoyuz>> LAUNCH_PAD_SOYUZ =
            BLOCK_ENTITIES.register("launch_pad_soyuz", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityLaunchPadSoyuz::new, ModBlocks.LAUNCH_PAD_SOYUZ.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineSatLink>> MACHINE_SATLINK =
            BLOCK_ENTITIES.register("machine_satlink", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityMachineSatLink::new, ModBlocks.MACHINE_SATLINK.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineLargeTurbine>> MACHINE_LARGE_TURBINE =
            BLOCK_ENTITIES.register("machine_large_turbine",
                    () -> BlockEntityType.Builder.of(TileEntityMachineLargeTurbine::new,
                            ModBlocks.MACHINE_LARGE_TURBINE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineIndustrialTurbine>> MACHINE_INDUSTRIAL_TURBINE =
            BLOCK_ENTITIES.register("machine_industrial_turbine",
                    () -> BlockEntityType.Builder.of(TileEntityMachineIndustrialTurbine::new,
                            ModBlocks.MACHINE_INDUSTRIAL_TURBINE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<ConduitTileEntity>> CONDUIT =
            BLOCK_ENTITIES.register("conduit",
            () -> BlockEntityType.Builder.of(ConduitTileEntity::new,
                    ModBlocks.CONDUIT.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFurnaceBrick>> MACHINE_FURNACE_BRICK =
            BLOCK_ENTITIES.register("machine_furnace_brick",
                    () -> BlockEntityType.Builder.of(TileEntityFurnaceBrick::new, ModBlocks.MACHINE_FURNACE_BRICK.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityBombMulti>> BOMB_MULTI =
            BLOCK_ENTITIES.register("bomb_multi",
                    () -> BlockEntityType.Builder.of(TileEntityBombMulti::new, ModBlocks.BOMB_MULTI.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMissileAssembly>> MACHINE_MISSILE_ASSEMBLY =
            BLOCK_ENTITIES.register("machine_missile_assembly",
                    () -> BlockEntityType.Builder.of(TileEntityMissileAssembly::new, ModBlocks.MACHINE_MISSILE_ASSEMBLY.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityDroneStation>> DRONE_STATION =
            BLOCK_ENTITIES.register("drone_station", () -> BlockEntityType.Builder.of(TileEntityDroneStation::new,
                    ModBlocks.DRONE_WAYPOINT_REQUEST.get(), ModBlocks.DRONE_DOCK.get(),
                    ModBlocks.DRONE_CRATE_PROVIDER.get(), ModBlocks.DRONE_CRATE_REQUESTER.get()).build(null));
    public static final RegistryObject<BlockEntityType<TileEntityDroneWaypoint>> DRONE_WAYPOINT =
            BLOCK_ENTITIES.register("drone_waypoint", () -> BlockEntityType.Builder.of(TileEntityDroneWaypoint::new, ModBlocks.DRONE_WAYPOINT.get()).build(null));
    public static final RegistryObject<BlockEntityType<TileEntityDroneCrate>> DRONE_CRATE =
            BLOCK_ENTITIES.register("drone_crate", () -> BlockEntityType.Builder.of(TileEntityDroneCrate::new, ModBlocks.DRONE_CRATE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityConveyorPress>> MACHINE_CONVEYOR_PRESS =
            BLOCK_ENTITIES.register("machine_conveyor_press",
                    () -> BlockEntityType.Builder.of(TileEntityConveyorPress::new, ModBlocks.MACHINE_CONVEYOR_PRESS.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCargoElevator>> CARGO_ELEVATOR =
            BLOCK_ENTITIES.register("cargo_elevator",
                    () -> BlockEntityType.Builder.of(TileEntityCargoElevator::new, ModBlocks.CARGO_ELEVATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFireworks>> FIREWORKS =
            BLOCK_ENTITIES.register("fireworks",
                    () -> BlockEntityType.Builder.of(TileEntityFireworks::new, ModBlocks.FIREWORKS.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityDecon>> DECON =
            BLOCK_ENTITIES.register("decon",
                    () -> BlockEntityType.Builder.of(TileEntityDecon::new, ModBlocks.DECON.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityTapeDrive>> MACHINE_TAPE_DRIVE =
            BLOCK_ENTITIES.register("machine_tape_drive",
                    () -> BlockEntityType.Builder.of(TileEntityTapeDrive::new, ModBlocks.MACHINE_TAPE_DRIVE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySatLinker>> MACHINE_SATLINKER =
            BLOCK_ENTITIES.register("machine_satlinker",
                    () -> BlockEntityType.Builder.of(TileEntitySatLinker::new, ModBlocks.MACHINE_SATLINKER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySiren>> MACHINE_SIREN =
            BLOCK_ENTITIES.register("machine_siren",
                    () -> BlockEntityType.Builder.of(TileEntitySiren::new, ModBlocks.MACHINE_SIREN.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityAutocrafter>> MACHINE_AUTOCRAFTER =
            BLOCK_ENTITIES.register("machine_autocrafter",
                    () -> BlockEntityType.Builder.of(TileEntityAutocrafter::new, ModBlocks.MACHINE_AUTOCRAFTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPowerDetector>> MACHINE_DETECTOR =
            BLOCK_ENTITIES.register("machine_detector",
                    () -> BlockEntityType.Builder.of(TileEntityPowerDetector::new, ModBlocks.MACHINE_DETECTOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityConnector>> RED_CONNECTOR =
            BLOCK_ENTITIES.register("red_connector",
                    () -> BlockEntityType.Builder.of(TileEntityConnector::new,
                            ModBlocks.RED_CONNECTOR.get(), ModBlocks.RED_CONNECTOR_SUPER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineRotaryFurnace>> MACHINE_ROTARY_FURNACE =
            BLOCK_ENTITIES.register("machine_rotary_furnace",
                    () -> BlockEntityType.Builder.of(TileEntityMachineRotaryFurnace::new,
                            ModBlocks.MACHINE_ROTARY_FURNACE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCrucible>> CRUCIBLE =
            BLOCK_ENTITIES.register("crucible",
                    () -> BlockEntityType.Builder.of(TileEntityCrucible::new,
                            ModBlocks.MACHINE_CRUCIBLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFoundryMold>> FOUNDRY_MOLD =
            BLOCK_ENTITIES.register("foundry_mold",
                    () -> BlockEntityType.Builder.of(TileEntityFoundryMold::new,
                            ModBlocks.FOUNDRY_MOLD.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFoundryBasin>> FOUNDRY_BASIN =
            BLOCK_ENTITIES.register("foundry_basin",
                    () -> BlockEntityType.Builder.of(TileEntityFoundryBasin::new,
                            ModBlocks.FOUNDRY_BASIN.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFoundryChannel>> FOUNDRY_CHANNEL =
            BLOCK_ENTITIES.register("foundry_channel",
                    () -> BlockEntityType.Builder.of(TileEntityFoundryChannel::new,
                            ModBlocks.FOUNDRY_CHANNEL.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFoundryTank>> FOUNDRY_TANK =
            BLOCK_ENTITIES.register("foundry_tank",
                    () -> BlockEntityType.Builder.of(TileEntityFoundryTank::new,
                            ModBlocks.FOUNDRY_TANK.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFoundryOutlet>> FOUNDRY_OUTLET =
            BLOCK_ENTITIES.register("foundry_outlet",
                    () -> BlockEntityType.Builder.of(TileEntityFoundryOutlet::new,
                            ModBlocks.FOUNDRY_OUTLET.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFoundrySlagtap>> FOUNDRY_SLAGTAP =
            BLOCK_ENTITIES.register("foundry_slagtap",
                    () -> BlockEntityType.Builder.of(TileEntityFoundrySlagtap::new,
                            ModBlocks.FOUNDRY_SLAGTAP.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySlag>> SLAG =
            BLOCK_ENTITIES.register("slag",
                    () -> BlockEntityType.Builder.of(TileEntitySlag::new, ModBlocks.SLAG.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineSolderingStation>> MACHINE_SOLDERING_STATION =
            BLOCK_ENTITIES.register("machine_soldering_station",
                    () -> BlockEntityType.Builder.of(TileEntityMachineSolderingStation::new,
                    ModBlocks.MACHINE_SOLDERING_STATION.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineArcWelder>> MACHINE_ARC_WELDER =
            BLOCK_ENTITIES.register("machine_arc_welder",
                    () -> BlockEntityType.Builder.of(TileEntityMachineArcWelder::new,
                    ModBlocks.MACHINE_ARC_WELDER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukeN2>> NUKE_N2 =
            BLOCK_ENTITIES.register("nuke_n2",
                    () -> BlockEntityType.Builder.of(TileEntityNukeN2::new,
                    ModBlocks.NUKE_N2.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityDemonLamp>> LAMP_DEMON =
            BLOCK_ENTITIES.register("lamp_demon",
                    () -> BlockEntityType.Builder.of(TileEntityDemonLamp::new, ModBlocks.LAMP_DEMON.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityTurretSentry>> TURRET_SENTRY =
            BLOCK_ENTITIES.register("turret_sentry", () -> BlockEntityType.Builder.of(
                    TileEntityTurretSentry::new,
                    ModBlocks.TURRET_SENTRY.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityTurretSentryDamaged>> TURRET_SENTRY_DAMAGED =
            BLOCK_ENTITIES.register("turret_sentry_damaged", () -> BlockEntityType.Builder.of(
                    TileEntityTurretSentryDamaged::new,
                    ModBlocks.TURRET_SENTRY_DAMAGED.get()
            ).build(null));

    /**
     * Общий носитель данных модели для всех CT-блоков: deco, platemetal, катушки, стекло.
     * Зарегистрирован под историческим именем {@code deco_ct} — так старые миры не теряют
     * блок-энтити. Список допустимых блоков пуст намеренно: BE создаёт сам блок.
     */
    public static final RegistryObject<BlockEntityType<CTBlockEntity>> CT_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("deco_ct",
                    () -> BlockEntityType.Builder.of(CTBlockEntity::new).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityBedrockOre>> BEDROCK_ORE =
            BLOCK_ENTITIES.register("bedrock_ore", () -> BlockEntityType.Builder.of(
                    TileEntityBedrockOre::new,
                    ModBlocks.ORE_BEDROCK.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCrashedBomb>> CRASHED_BOMB =
            BLOCK_ENTITIES.register("crashed_bomb",
                    () -> BlockEntityType.Builder.of(TileEntityCrashedBomb::new,
                            ModBlocks.CRASHED_BALEFIRE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineShredder>> MACHINE_SHREDDER =
            BLOCK_ENTITIES.register("machine_shredder",
                    () -> BlockEntityType.Builder.of(TileEntityMachineShredder::new,
                            ModBlocks.MACHINE_SHREDDER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCrateIron>> CRATE_IRON = BLOCK_ENTITIES.register("crate_iron",
            () -> BlockEntityType.Builder.of(TileEntityCrateIron::new, ModBlocks.CRATE_IRON.get()).build(null));
    public static final RegistryObject<BlockEntityType<TileEntityMassStorage>> MASS_STORAGE = BLOCK_ENTITIES.register("mass_storage",
            () -> BlockEntityType.Builder.of(TileEntityMassStorage::new, ModBlocks.MASS_STORAGE_0.get(),
                    ModBlocks.MASS_STORAGE_1.get(), ModBlocks.MASS_STORAGE_2.get(), ModBlocks.MASS_STORAGE_3.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCrateSteel>> CRATE_STEEL = BLOCK_ENTITIES.register("crate_steel",
            () -> BlockEntityType.Builder.of(TileEntityCrateSteel::new, ModBlocks.CRATE_STEEL.get()).build(null));
    public static final RegistryObject<BlockEntityType<TileEntityCrateDesh>> CRATE_DESH = BLOCK_ENTITIES.register("crate_desh",
            () -> BlockEntityType.Builder.of(TileEntityCrateDesh::new, ModBlocks.CRATE_DESH.get()).build(null));
    public static final RegistryObject<BlockEntityType<TileEntityCrateTemplate>> CRATE_TEMPLATE = BLOCK_ENTITIES.register("crate_template",
            () -> BlockEntityType.Builder.of(TileEntityCrateTemplate::new, ModBlocks.CRATE_TEMPLATE.get()).build(null));
    public static final RegistryObject<BlockEntityType<TileEntityCrateTungsten>> CRATE_TUNGSTEN = BLOCK_ENTITIES.register("crate_tungsten",
            () -> BlockEntityType.Builder.of(TileEntityCrateTungsten::new, ModBlocks.CRATE_TUNGSTEN.get()).build(null));
    public static final RegistryObject<BlockEntityType<TileEntitySafe>> SAFE = BLOCK_ENTITIES.register("safe",
            () -> BlockEntityType.Builder.of(TileEntitySafe::new, ModBlocks.SAFE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRadiobox>> RADIOBOX = BLOCK_ENTITIES.register("radiobox",
            () -> BlockEntityType.Builder.of(TileEntityRadiobox::new, ModBlocks.RADIOBOX.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineAssemblyMachine>> MACHINE_ASSEMBLY_MACHINE =
            BLOCK_ENTITIES.register("machine_assembly_machine", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityMachineAssemblyMachine::new,
                    ModBlocks.MACHINE_ASSEMBLY_MACHINE.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory>> MACHINE_ASSEMBLY_FACTORY =
            BLOCK_ENTITIES.register("machine_assembly_factory", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory::new,
                    ModBlocks.MACHINE_ASSEMBLY_FACTORY.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineChemicalFactory>> MACHINE_CHEMICAL_FACTORY =
            BLOCK_ENTITIES.register("machine_chemical_factory", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityMachineChemicalFactory::new,
                    ModBlocks.MACHINE_CHEMICAL_FACTORY.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineChemicalPlant>> MACHINE_CHEMICAL_PLANT =
            BLOCK_ENTITIES.register("machine_chemical_plant", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityMachineChemicalPlant::new,
                    ModBlocks.MACHINE_CHEMICAL_PLANT.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineOreSlopper>> MACHINE_ORE_SLOPPER =
            BLOCK_ENTITIES.register("machine_ore_slopper", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityMachineOreSlopper::new,
                    ModBlocks.MACHINE_ORE_SLOPPER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineCrystallizer>> MACHINE_CRYSTALLIZER =
            BLOCK_ENTITIES.register("machine_crystallizer", () -> BlockEntityType.Builder.of(TileEntityMachineCrystallizer::new,
                    ModBlocks.MACHINE_CRYSTALLIZER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntitySealHatch>> SEAL_HATCH =
            BLOCK_ENTITIES.register("seal_hatch", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntitySealHatch::new, ModBlocks.SEAL_HATCH.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineDrain>> MACHINE_DRAIN =
            BLOCK_ENTITIES.register("machine_drain",
                    () -> BlockEntityType.Builder.of(TileEntityMachineDrain::new, ModBlocks.MACHINE_DRAIN.get()).build(null));
    public static final RegistryObject<BlockEntityType<TileEntityRefueler>> REFUELER =
            BLOCK_ENTITIES.register("refueler",
                    () -> BlockEntityType.Builder.of(TileEntityRefueler::new, ModBlocks.REFUELER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityStorageDrum>> MACHINE_STORAGE_DRUM =
            BLOCK_ENTITIES.register("machine_storage_drum",
                    () -> BlockEntityType.Builder.of(TileEntityStorageDrum::new, ModBlocks.MACHINE_STORAGE_DRUM.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityWasteDrum>> MACHINE_WASTE_DRUM =
            BLOCK_ENTITIES.register("machine_waste_drum",
                    () -> BlockEntityType.Builder.of(TileEntityWasteDrum::new, ModBlocks.MACHINE_WASTE_DRUM.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPWRPart>> PWR_PART =
            BLOCK_ENTITIES.register("pwr_part",
                    () -> BlockEntityType.Builder.of(TileEntityPWRPart::new, ModBlocks.PWR_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPWRController>> PWR_CONTROLLER =
            BLOCK_ENTITIES.register("pwr_controller",
                    () -> BlockEntityType.Builder.of(TileEntityPWRController::new, ModBlocks.PWR_CONTROLLER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPileBaseMK2>> PILE_MK2_PART =
            BLOCK_ENTITIES.register("pile_mk2_part",
                    () -> BlockEntityType.Builder.of(TileEntityPileBaseMK2::new, ModBlocks.PILE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPileCore>> PILE_MK2_CORE =
            BLOCK_ENTITIES.register("pile_mk2_core",
                    () -> BlockEntityType.Builder.of(TileEntityPileCore::new, ModBlocks.PILE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPileLoader>> PILE_MK2_LOADER =
            BLOCK_ENTITIES.register("pile_mk2_loader",
                    () -> BlockEntityType.Builder.of(TileEntityPileLoader::new, ModBlocks.PILE_MK2_LOADER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPileVent>> PILE_MK2_VENT =
            BLOCK_ENTITIES.register("pile_mk2_vent",
                    () -> BlockEntityType.Builder.of(TileEntityPileVent::new, ModBlocks.PILE_MK2_VENT.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPileControl>> PILE_MK2_CONTROL =
            BLOCK_ENTITIES.register("pile_mk2_control",
                    () -> BlockEntityType.Builder.of(TileEntityPileControl::new, ModBlocks.PILE_MK2_CONTROL.get()).build(null));





    public static final RegistryObject<BlockEntityType<TileEntityMachineSatDock>> SAT_DOCK =
            BLOCK_ENTITIES.register("sat_dock",
            () -> BlockEntityType.Builder.of(TileEntityMachineSatDock::new,
                    ModBlocks.SAT_DOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityZirnox>> REACTOR_ZIRNOX =
            BLOCK_ENTITIES.register("reactor_zirnox",
                    () -> BlockEntityType.Builder.of(TileEntityZirnox::new,
                            ModBlocks.REACTOR_ZIRNOX.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityZirnoxDestroyed>> ZIRNOX_DESTROYED =
            BLOCK_ENTITIES.register("zirnox_destroyed",
            () -> BlockEntityType.Builder.of(TileEntityZirnoxDestroyed::new,
                    ModBlocks.ZIRNOX_DESTROYED.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.storage.TileEntityBatterySocket>> BATTERY_SOCKET =
            BLOCK_ENTITIES.register("machine_battery_socket",
                    () -> BlockEntityType.Builder.of((pos, state) -> new com.hbm.tileentity.storage.TileEntityBatterySocket(getBatterySocketType(), pos, state), ModBlocks.MACHINE_BATTERY_SOCKET.get()).build(null));

    private static BlockEntityType<com.hbm.tileentity.storage.TileEntityBatterySocket> getBatterySocketType() {
        return BATTERY_SOCKET.get();
    }

    public static final RegistryObject<BlockEntityType<TileEntityBatteryREDD>> REDD_BATTERY =
            BLOCK_ENTITIES.register("machine_battery_redd",
            () -> BlockEntityType.Builder.of(TileEntityBatteryREDD::new, ModBlocks.MACHINE_BATTERY_REDD.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRadioAutocal>> RADIO_AUTOCAL =
            BLOCK_ENTITIES.register("radio_autocal",
                    () -> BlockEntityType.Builder.of(TileEntityRadioAutocal::new, ModBlocks.RADIO_AUTOCAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFlowControlPump>> FLOW_CONTROL_PUMP =
            BLOCK_ENTITIES.register("flow_control_pump",
            () -> BlockEntityType.Builder.of(TileEntityFlowControlPump::new, ModBlocks.FLOW_CONTROL_PUMP.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNetworkSeparator>> NETWORK_SEPARATOR =
            BLOCK_ENTITIES.register("network_separator",
            () -> BlockEntityType.Builder.of(TileEntityNetworkSeparator::new, ModBlocks.NETWORK_SEPARATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFlowControlPump.Port>> FLOW_CONTROL_PUMP_PORT =
            BLOCK_ENTITIES.register("flow_control_pump_port",
            () -> BlockEntityType.Builder.of(TileEntityFlowControlPump.Port::new, ModBlocks.FLOW_CONTROL_PUMP.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNetworkSeparator.Port>> NETWORK_SEPARATOR_PORT =
            BLOCK_ENTITIES.register("network_separator_port",
            () -> BlockEntityType.Builder.of(TileEntityNetworkSeparator.Port::new, ModBlocks.NETWORK_SEPARATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPowerPylon>> POWER_PYLON =
            BLOCK_ENTITIES.register("power_pylon", () -> BlockEntityType.Builder.of(TileEntityPowerPylon::new,
                    ModBlocks.RED_PYLON.get(), ModBlocks.RED_PYLON_STEEL.get(),
                    ModBlocks.RED_PYLON_MEDIUM_WOOD.get(), ModBlocks.RED_PYLON_MEDIUM_WOOD_TRANSFORMER.get(),
                    ModBlocks.RED_PYLON_MEDIUM_STEEL.get(), ModBlocks.RED_PYLON_MEDIUM_STEEL_TRANSFORMER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.TileEntityLargePylon>> LARGE_PYLON =
            BLOCK_ENTITIES.register("pylon_large", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.network.TileEntityLargePylon::new, ModBlocks.RED_PYLON_LARGE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySubstation>> SUBSTATION =
            BLOCK_ENTITIES.register("substation",
            () -> BlockEntityType.Builder.of(TileEntitySubstation::new, ModBlocks.SUBSTATION.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityEnergyConverter.FeToHe>> CONVERTER_RF_HE =
            BLOCK_ENTITIES.register("machine_converter_rf_he",
            () -> BlockEntityType.Builder.of(TileEntityEnergyConverter.FeToHe::new,
                    ModBlocks.MACHINE_CONVERTER_RF_HE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityEnergyConverter.HeToFe>> CONVERTER_HE_RF =
            BLOCK_ENTITIES.register("machine_converter_he_rf",
            () -> BlockEntityType.Builder.of(TileEntityEnergyConverter.HeToFe::new,
                    ModBlocks.MACHINE_CONVERTER_HE_RF.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCapacitor>> CAPACITOR =
            BLOCK_ENTITIES.register("capacitor",
            () -> BlockEntityType.Builder.of(TileEntityCapacitor::new,
                    ModBlocks.CAPACITOR_COPPER.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityTesla>> TESLA =
            BLOCK_ENTITIES.register("tesla",
            () -> BlockEntityType.Builder.of(TileEntityTesla::new,
                    ModBlocks.TESLA.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityLoot>> LOOT =
            BLOCK_ENTITIES.register("loot",
            () -> BlockEntityType.Builder.of(TileEntityLoot::new,
                    ModBlocks.DECO_LOOT.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityLaunchPad>> LAUNCH_PAD =
            BLOCK_ENTITIES.register("launch_pad",
            () -> BlockEntityType.Builder.of(TileEntityLaunchPad::new,
                    ModBlocks.LAUNCH_PAD.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityLaunchPadLarge>> LAUNCH_PAD_LARGE =
            BLOCK_ENTITIES.register("launch_pad_large",
                    () -> BlockEntityType.Builder.of(TileEntityLaunchPadLarge::new,
                            ModBlocks.LAUNCH_PAD_LARGE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineRadarNT>> RADAR_NT =
            BLOCK_ENTITIES.register("radar_nt",
                    () -> BlockEntityType.Builder.of(TileEntityMachineRadarNT::new,
                            ModBlocks.MACHINE_RADAR.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineRadarScreen>> RADAR_SCREEN =
            BLOCK_ENTITIES.register("radar_screen",
                    () -> BlockEntityType.Builder.of(TileEntityMachineRadarScreen::new,
                            ModBlocks.RADAR_SCREEN.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineTeleporter>> TELEPORTER =
            BLOCK_ENTITIES.register("teleporter",
                    () -> BlockEntityType.Builder.of(TileEntityMachineTeleporter::new,
                            ModBlocks.MACHINE_TELEPORTER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityGeiger>> GEIGER =
            BLOCK_ENTITIES.register("geiger",
                    () -> BlockEntityType.Builder.of(TileEntityGeiger::new,
                            ModBlocks.GEIGER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySolarMirror>> SOLAR_MIRROR =
            BLOCK_ENTITIES.register("solar_mirror",
                    () -> BlockEntityType.Builder.of(TileEntitySolarMirror::new,
                            ModBlocks.SOLAR_MIRROR.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySolarBoiler>> SOLAR_BOILER =
            BLOCK_ENTITIES.register("solar_boiler",
                    () -> BlockEntityType.Builder.of(TileEntitySolarBoiler::new,
                            ModBlocks.MACHINE_SOLAR_BOILER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRebar>> REBAR =
            BLOCK_ENTITIES.register("rebar",
                    () -> BlockEntityType.Builder.of(TileEntityRebar::new,
                            ModBlocks.REBAR.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPlushie>> PLUSHIE =
            BLOCK_ENTITIES.register("plushie",
                    () -> BlockEntityType.Builder.of(TileEntityPlushie::new,
                            ModBlocks.PLUSHIE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySnowglobe>> SNOWGLOBE =
            BLOCK_ENTITIES.register("snowglobe",
                    () -> BlockEntityType.Builder.of(TileEntitySnowglobe::new,
                            ModBlocks.SNOWGLOBE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMultiblock>> MULTIBLOCK =
            BLOCK_ENTITIES.register("multiblock",
                    () -> BlockEntityType.Builder.of(TileEntityMultiblock::new,
                            ModBlocks.STRUCT_LAUNCHER_CORE.get(),
                            ModBlocks.STRUCT_LAUNCHER_CORE_LARGE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCompactLauncher>> COMPACT_LAUNCHER =
            BLOCK_ENTITIES.register("compact_launcher",
                    () -> BlockEntityType.Builder.of(TileEntityCompactLauncher::new,
                            ModBlocks.COMPACT_LAUNCHER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityLaunchTable>> LAUNCH_TABLE =
            BLOCK_ENTITIES.register("launch_table",
                    () -> BlockEntityType.Builder.of(TileEntityLaunchTable::new,
                            ModBlocks.LAUNCH_TABLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityLaunchPadRusted>> LAUNCH_PAD_RUSTED =
            BLOCK_ENTITIES.register("launch_pad_rusted",
                    () -> BlockEntityType.Builder.of(TileEntityLaunchPadRusted::new,
                            ModBlocks.LAUNCH_PAD_RUSTED.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityGeysir>> GEYSIR =
            BLOCK_ENTITIES.register("geysir",
                    () -> BlockEntityType.Builder.of(TileEntityGeysir::new,
                            ModBlocks.GEYSIR_WATER.get(),
                            ModBlocks.GEYSIR_CHLORINE.get(),
                            ModBlocks.GEYSIR_VAPOR.get(),
                            ModBlocks.GEYSIR_NETHER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineAmmoPress>> MACHINE_AMMO_PRESS =
            BLOCK_ENTITIES.register("machine_ammo_press", () -> BlockEntityType.Builder.of(
                    TileEntityMachineAmmoPress::new,
                    ModBlocks.MACHINE_AMMO_PRESS.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySkeletonHolder>> SKELETON_HOLDER =
            BLOCK_ENTITIES.register("skeleton_holder",
                    () -> BlockEntityType.Builder.of(
                            TileEntitySkeletonHolder::new,
                            ModBlocks.SKELETON_HOLDER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityDungeonSpawner>> DUNGEON_SPAWNER =
            BLOCK_ENTITIES.register("dungeon_spawner",
                    () -> BlockEntityType.Builder.of(
                            TileEntityDungeonSpawner::new,
                            ModBlocks.DUNGEON_SPAWNER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityWandLoot>> WAND_LOOT =
            BLOCK_ENTITIES.register("wand_loot",
                    () -> BlockEntityType.Builder.of(TileEntityWandLoot::new,
                            ModBlocks.WAND_LOOT.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPipe>> PIPE_TE =
            BLOCK_ENTITIES.register("pipe_te",
                    () -> BlockEntityType.Builder.of(TileEntityPipe::new,
                            ModBlocks.DECO_PIPE.get(),
                            ModBlocks.DECO_PIPE_RUSTED.get(),
                            ModBlocks.DECO_PIPE_GREEN.get(),
                            ModBlocks.DECO_PIPE_GREEN_RUSTED.get(),
                            ModBlocks.DECO_PIPE_RED.get(),
                            ModBlocks.DECO_PIPE_MARKED.get(),
                            ModBlocks.DECO_PIPE_RIM.get(),
                            ModBlocks.DECO_PIPE_RIM_RUSTED.get(),
                            ModBlocks.DECO_PIPE_RIM_GREEN.get(),
                            ModBlocks.DECO_PIPE_RIM_GREEN_RUSTED.get(),
                            ModBlocks.DECO_PIPE_RIM_RED.get(),
                            ModBlocks.DECO_PIPE_RIM_MARKED.get(),
                            ModBlocks.DECO_PIPE_QUAD.get(),
                            ModBlocks.DECO_PIPE_QUAD_RUSTED.get(),
                            ModBlocks.DECO_PIPE_QUAD_GREEN.get(),
                            ModBlocks.DECO_PIPE_QUAD_GREEN_RUSTED.get(),
                            ModBlocks.DECO_PIPE_QUAD_RED.get(),
                            ModBlocks.DECO_PIPE_QUAD_MARKED.get(),
                            ModBlocks.DECO_PIPE_FRAMED.get(),
                            ModBlocks.DECO_PIPE_FRAMED_RUSTED.get(),
                            ModBlocks.DECO_PIPE_FRAMED_GREEN.get(),
                            ModBlocks.DECO_PIPE_FRAMED_GREEN_RUSTED.get(),
                            ModBlocks.DECO_PIPE_FRAMED_RED.get(),
                            ModBlocks.DECO_PIPE_FRAMED_MARKED.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<BlockMetalFence.TileEntityMetalFence>> METAL_FENCE =
            BLOCK_ENTITIES.register("metal_fence",
                    () -> BlockEntityType.Builder.of(BlockMetalFence.TileEntityMetalFence::new,
                            ModBlocks.FENCE_METAL.get(),
                            ModBlocks.FENCE_METAL_POST.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineFunnel>> MACHINE_FUNNEL =
            BLOCK_ENTITIES.register("machine_funnel",
                    () -> BlockEntityType.Builder.of(TileEntityMachineFunnel::new,
                            ModBlocks.MACHINE_FUNNEL.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<BlockSpikes.TileEntitySpikes>> SPIKES =
            BLOCK_ENTITIES.register("spikes",
                    () -> BlockEntityType.Builder.of(BlockSpikes.TileEntitySpikes::new,
                            ModBlocks.SPIKES.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineElectricFurnace>> MACHINE_ELECTRIC_FURNACE =
            BLOCK_ENTITIES.register("machine_electric_furnace",
                    () -> BlockEntityType.Builder.of(TileEntityMachineElectricFurnace::new,
                            ModBlocks.MACHINE_ELECTRIC_FURNACE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.turret.TileEntityStandardTurret>> TURRET_STANDARD =
            BLOCK_ENTITIES.register("turret_standard", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.turret.TileEntityStandardTurret::create,
                    ModBlocks.TURRET_CHEKHOV.get(), ModBlocks.TURRET_FRIENDLY.get(), ModBlocks.TURRET_JEREMY.get(),
                    ModBlocks.TURRET_TAUON.get(), ModBlocks.TURRET_RICHARD.get(), ModBlocks.TURRET_MAXWELL.get(),
                    ModBlocks.TURRET_FRITZ.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.turret.TileEntityArtilleryTurret>> TURRET_ARTILLERY =
            BLOCK_ENTITIES.register("turret_artillery", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.turret.TileEntityArtilleryTurret::new, ModBlocks.TURRET_ARTY.get(),
                    ModBlocks.TURRET_HIMARS.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityTurretHoward>> TURRET_HOWARD =
            BLOCK_ENTITIES.register("turret_howard", () -> BlockEntityType.Builder.of(
                    TileEntityTurretHoward::new,
                    ModBlocks.TURRET_HOWARD.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityTurretHowardDamaged>> TURRET_HOWARD_DAMAGED =
            BLOCK_ENTITIES.register("turret_howard_damaged", () -> BlockEntityType.Builder.of(
                    TileEntityTurretHowardDamaged::new,
                    ModBlocks.TURRET_HOWARD_DAMAGED.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<BlockChain.TileEntityChain>> CHAIN =
            BLOCK_ENTITIES.register("chain", () -> BlockEntityType.Builder.of(
                    BlockChain.TileEntityChain::new,
                    ModBlocks.STEEL_CHAIN.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.rbmk.TileEntityRBMKRadioPanel>> RBMK_RADIO_PANEL =
            BLOCK_ENTITIES.register("rbmk_radio_panel", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.rbmk.TileEntityRBMKRadioPanel::new,
                    ModBlocks.RBMK_KEY_PAD.get(), ModBlocks.RBMK_LEVER.get(), ModBlocks.RBMK_INDICATOR.get(),
                    ModBlocks.RBMK_GAUGE.get(), ModBlocks.RBMK_NUMITRON.get(), ModBlocks.RBMK_GRAPH.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.rbmk.TileEntityRBMKTerminal>> RBMK_TERMINAL =
            BLOCK_ENTITIES.register("rbmk_terminal", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.rbmk.TileEntityRBMKTerminal::new, ModBlocks.RBMK_TERMINAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.rbmk.TileEntityRBMKDisplay>> RBMK_DISPLAY =
            BLOCK_ENTITIES.register("rbmk_display", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.rbmk.TileEntityRBMKDisplay::new, ModBlocks.RBMK_DISPLAY.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.rbmk.TileEntityRBMKCrane>> RBMK_CRANE =
            BLOCK_ENTITIES.register("rbmk_crane", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.rbmk.TileEntityRBMKCrane::new, ModBlocks.RBMK_CRANE.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole>> RBMK_CONSOLE =
            BLOCK_ENTITIES.register("rbmk_console", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole::new, ModBlocks.RBMK_CONSOLE.get()).build(null));


    public static final RegistryObject<BlockEntityType<TileEntityRBMKColumn>> RBMK_COLUMN =
            BLOCK_ENTITIES.register("rbmk_column", () -> BlockEntityType.Builder.of(
                    TileEntityRBMKColumn::create,
                    ModBlocks.RBMK_BLANK.get(), ModBlocks.RBMK_ABSORBER.get(),
                    ModBlocks.RBMK_MODERATOR.get(), ModBlocks.RBMK_REFLECTOR.get(),
                    ModBlocks.RBMK_ROD.get(), ModBlocks.RBMK_ROD_MOD.get(),
                    ModBlocks.RBMK_CONTROL.get(), ModBlocks.RBMK_CONTROL_MOD.get(), ModBlocks.RBMK_CONTROL_AUTO.get(),
                    ModBlocks.RBMK_BOILER.get(), ModBlocks.RBMK_COOLER.get(),
                    ModBlocks.RBMK_STEAM_INLET.get(), ModBlocks.RBMK_STEAM_OUTLET.get(),
                    ModBlocks.RBMK_STORAGE.get(), ModBlocks.RBMK_AUTOLOADER.get(),
                    ModBlocks.RBMK_HEATER.get(), ModBlocks.RBMK_OUTGASSER.get(),
                    ModBlocks.RBMK_ROD_REASIM.get(), ModBlocks.RBMK_ROD_REASIM_MOD.get(),
                    ModBlocks.RBMK_CONTROL_REASIM.get(), ModBlocks.RBMK_CONTROL_REASIM_AUTO.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySpacer>> SPACER =
            BLOCK_ENTITIES.register("spacer",
                    () -> BlockEntityType.Builder.of(TileEntitySpacer::new,
                            ModBlocks.FRACTION_SPACER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineFractionTower>> MACHINE_FRACTION_TOWER =
            BLOCK_ENTITIES.register("machine_fraction_tower",
                    () -> BlockEntityType.Builder.of(TileEntityMachineFractionTower::new,
                            ModBlocks.MACHINE_FRACTION_TOWER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFluidValve>> FLUID_VALVE =
            BLOCK_ENTITIES.register("fluid_valve", () -> BlockEntityType.Builder.of(TileEntityFluidValve::new,
                    ModBlocks.FLUID_VALVE.get(), ModBlocks.FLUID_SWITCH.get(), ModBlocks.FLUID_COUNTER_VALVE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPipeGauge>> FLUID_DUCT_GAUGE =
            BLOCK_ENTITIES.register("fluid_duct_gauge",
                    () -> BlockEntityType.Builder.of(TileEntityPipeGauge::new,
                            ModBlocks.FLUID_DUCT_GAUGE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCharger>> CHARGER =
            BLOCK_ENTITIES.register("charger",
                    () -> BlockEntityType.Builder.of(TileEntityCharger::new,
                            ModBlocks.CHARGER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMicrowave>> MACHINE_MICROWAVE =
            BLOCK_ENTITIES.register("machine_microwave",
                    () -> BlockEntityType.Builder.of(TileEntityMicrowave::new,
                            ModBlocks.MACHINE_MICROWAVE.get()).build(null));

    public static final RegistryObject<BlockEntityType<BlockDecoToaster.TileEntityToaster>> DECO_TOASTER =
            BLOCK_ENTITIES.register("deco_toaster",
                    () -> BlockEntityType.Builder.of(BlockDecoToaster.TileEntityToaster::new,
                            ModBlocks.DECO_TOASTER_IRON.get(),
                            ModBlocks.DECO_TOASTER_STEEL.get(),
                            ModBlocks.DECO_TOASTER_WOOD.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineRTG>> MACHINE_RTG =
            BLOCK_ENTITIES.register("machine_rtg",
                    () -> BlockEntityType.Builder.of(TileEntityMachineRTG::new,
                            ModBlocks.MACHINE_RTG_GREY.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCableGauge>> CABLE_GAUGE =
            BLOCK_ENTITIES.register("cable_gauge",
                    () -> BlockEntityType.Builder.of(TileEntityCableGauge::new,
                            ModBlocks.RED_CABLE_GAUGE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityBarrier>> BARRIER =
            BLOCK_ENTITIES.register("barrier",
                    () -> BlockEntityType.Builder.of(TileEntityBarrier::new,
                            ModBlocks.WOOD_BARRIER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityWoodStructure>> WOOD_STRUCTURE =
            BLOCK_ENTITIES.register("wood_structure",
                    () -> BlockEntityType.Builder.of(TileEntityWoodStructure::new,
                            ModBlocks.WOOD_STRUCTURE_ROOF.get(),
                            ModBlocks.WOOD_STRUCTURE_SCAFFOLD.get(),
                            ModBlocks.WOOD_STRUCTURE_CEILING.get()).build(null));

    public static final RegistryObject<BlockEntityType<BlockVendingMachine.TileEntityVendingMachine>> VENDING_MACHINE =
            BLOCK_ENTITIES.register("vending_machine",
                    () -> BlockEntityType.Builder.of(BlockVendingMachine.TileEntityVendingMachine::new,
                            ModBlocks.VENDING_MACHINE_SODA.get(),
                            ModBlocks.VENDING_MACHINE_OBAMNA.get()).build(null));

    public static final RegistryObject<BlockEntityType<BlockSandbags.TileEntitySandbags>> SANDBAGS =
            BLOCK_ENTITIES.register("sandbags",
                    () -> BlockEntityType.Builder.of(BlockSandbags.TileEntitySandbags::new,
                            ModBlocks.SANDBAGS.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRadioTelex>> RADIO_TELEX =
            BLOCK_ENTITIES.register("radio_telex",
                    () -> BlockEntityType.Builder.of(TileEntityRadioTelex::new,
                            ModBlocks.RADIO_TELEX.get()).build(null));

    public static final RegistryObject<BlockEntityType<HEVBattery.TileEntityHEVBattery>> HEV_BATTERY =
            BLOCK_ENTITIES.register("hev_battery",
                    () -> BlockEntityType.Builder.of(HEVBattery.TileEntityHEVBattery::new,
                            ModBlocks.HEV_BATTERY.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityWandLogic>> WAND_LOGIC =
            BLOCK_ENTITIES.register("wand_logic",
                    () -> BlockEntityType.Builder.of(TileEntityWandLogic::new,
                            ModBlocks.WAND_LOGIC.get()).build(null));

    public static final RegistryObject<BlockEntityType<LogicBlock.TileEntityLogicBlock>> LOGIC_BLOCK =
            BLOCK_ENTITIES.register("logic_block",
                    () -> BlockEntityType.Builder.of(LogicBlock.TileEntityLogicBlock::new,
                            ModBlocks.LOGIC_BLOCK.get(),
                            ModBlocks.LOGIC_BLOCK_INVIS.get()).build(null));

    public static final RegistryObject<BlockEntityType<BlockPedestal.TileEntityPedestal>> PEDESTAL =
            BLOCK_ENTITIES.register("pedestal",
                    () -> BlockEntityType.Builder.of(BlockPedestal.TileEntityPedestal::new,
                            ModBlocks.PEDESTAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCharge>> CHARGE =
            BLOCK_ENTITIES.register("charge",
                    () -> BlockEntityType.Builder.of(TileEntityCharge::new,
                            ModBlocks.CHARGE_DYNAMITE.get(),
                            ModBlocks.CHARGE_MINER.get(),
                            ModBlocks.CHARGE_C4.get(),
                            ModBlocks.CHARGE_SEMTEX.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityDoorGeneric>> DOOR_GENERIC =
            BLOCK_ENTITIES.register("door_generic",
                    () -> BlockEntityType.Builder.of(TileEntityDoorGeneric::new,
                            ModBlocks.TRANSITION_SEAL.get(),
                            ModBlocks.VERTICAL_BLAST_DOOR.get(),
                            ModBlocks.SLIDING_BLAST_DOOR.get(),
                            ModBlocks.FIRE_DOOR.get(),
                            ModBlocks.SILO_HATCH.get(),
                            ModBlocks.SILO_HATCH_LARGE.get(),
                            ModBlocks.SECURE_ACCESS_DOOR.get(),
                            ModBlocks.LARGE_VEHICLE_DOOR.get(),
                            ModBlocks.QE_CONTAINMENT.get(),
                            ModBlocks.QE_SLIDING_DOOR.get(),
                            ModBlocks.ROUND_AIRLOCK_DOOR.get(),
                            ModBlocks.SLIDING_SEAL_DOOR.get(),
                            ModBlocks.WATER_DOOR.get(),
                            ModBlocks.CARGO_DOOR.get(),
                            ModBlocks.VAULT_DOOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<BlockGlyphid.TileEntityGlyphid>> GLYPHID =
            BLOCK_ENTITIES.register("glyphid",
                    () -> BlockEntityType.Builder.of(
                            BlockGlyphid.TileEntityGlyphid::new,
                            ModBlocks.GLYPHID_BASE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityGlyphidSpawner>> GLYPHID_SPAWNER =
            BLOCK_ENTITIES.register("glyphid_spawner",
                    () -> BlockEntityType.Builder.of(
                            TileEntityGlyphidSpawner::new,
                            ModBlocks.GLYPHID_SPAWNER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntitySoyuzCapsule>> SOYUZ_CAPSULE =
            BLOCK_ENTITIES.register("soyuz_capsule",
                    () -> BlockEntityType.Builder.of(
                            TileEntitySoyuzCapsule::new,
                            ModBlocks.SOYUZ_CAPSULE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityLantern>> LANTERN =
            BLOCK_ENTITIES.register("lantern",
                    () -> BlockEntityType.Builder.of(
                            TileEntityLantern::new,
                            ModBlocks.LANTERN.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityLanternBehemoth>> LANTERN_BEHEMOTH =
            BLOCK_ENTITIES.register("lantern_behemoth",
                    () -> BlockEntityType.Builder.of(
                            TileEntityLanternBehemoth::new,
                            ModBlocks.LANTERN_BEHEMOTH.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMachineKeyForge>> MACHINE_KEY_FORGE =
            BLOCK_ENTITIES.register("machine_key_forge",
                    () -> BlockEntityType.Builder.of(
                            TileEntityMachineKeyForge::new,
                            ModBlocks.MACHINE_KEYFORGE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<BlockSellafield.TileEntitySellafield>> SELLAFIELD =
            BLOCK_ENTITIES.register("sellafield",
                    () -> BlockEntityType.Builder.of(
                            BlockSellafield.TileEntitySellafield::new,
                            ModBlocks.SELLAFIELD.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukeMan>> NUKE_MAN =
            BLOCK_ENTITIES.register("nuke_man",
                    () -> BlockEntityType.Builder.of(
                            TileEntityNukeMan::new,
                            ModBlocks.NUKE_MAN.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukeFleija>> NUKE_FLEIJA =
            BLOCK_ENTITIES.register("nuke_fleija",
                    () -> BlockEntityType.Builder.of(
                            TileEntityNukeFleija::new,
                            ModBlocks.NUKE_FLEIJA.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukeFstbmb>> NUKE_FSTBMB =
            BLOCK_ENTITIES.register("nuke_fstbmb",
                    () -> BlockEntityType.Builder.of(
                            TileEntityNukeFstbmb::new,
                            ModBlocks.NUKE_FSTBMB.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukePrototype>> NUKE_PROTOTYPE =
            BLOCK_ENTITIES.register("nuke_prototype",
                    () -> BlockEntityType.Builder.of(
                            TileEntityNukePrototype::new,
                            ModBlocks.NUKE_PROTOTYPE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukeSolinium>> NUKE_SOLINIUM =
            BLOCK_ENTITIES.register("nuke_solinium",
                    () -> BlockEntityType.Builder.of(
                            TileEntityNukeSolinium::new,
                            ModBlocks.NUKE_SOLINIUM.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukeBoy>> NUKE_BOY =
            BLOCK_ENTITIES.register("nuke_boy",
                    () -> BlockEntityType.Builder.of(
                            TileEntityNukeBoy::new,
                            ModBlocks.NUKE_BOY.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukeMike>> NUKE_MIKE =
            BLOCK_ENTITIES.register("nuke_mike",
                    () -> BlockEntityType.Builder.of(
                            TileEntityNukeMike::new,
                            ModBlocks.NUKE_MIKE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukeTsar>> NUKE_TSAR =
            BLOCK_ENTITIES.register("nuke_tsar",
                    () -> BlockEntityType.Builder.of(
                            TileEntityNukeTsar::new,
                            ModBlocks.NUKE_TSAR.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityNukeGadget>> NUKE_GADGET =
            BLOCK_ENTITIES.register("nuke_gadget",
                    () -> BlockEntityType.Builder.of(
                            TileEntityNukeGadget::new,
                            ModBlocks.NUKE_GADGET.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<BlockUF6Tank.TileEntityUF6Tank>> UF6_TANK =
            BLOCK_ENTITIES.register("uf6_tank",
                    () -> BlockEntityType.Builder.of(
                            BlockUF6Tank.TileEntityUF6Tank::new,
                            ModBlocks.MACHINE_UF6_TANK.get(),
                            ModBlocks.MACHINE_PUF6_TANK.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityFan>> FAN =
            BLOCK_ENTITIES.register("fan",
                    () -> BlockEntityType.Builder.of(
                            TileEntityFan::new,
                            ModBlocks.FAN.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityRockMill>> ROCK_MILL =
            BLOCK_ENTITIES.register("rockmill", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityRockMill::new, ModBlocks.MACHINE_ROCKMILL.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityElectricHeater>> ELECTRIC_HEATER =
            BLOCK_ENTITIES.register("electric_heater", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityElectricHeater::new, ModBlocks.HEATER_ELECTRIC.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityChimney>> CHIMNEY =
            BLOCK_ENTITIES.register("chimney", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityChimney::new,
                    ModBlocks.CHIMNEY_BRICK.get(), ModBlocks.CHIMNEY_INDUSTRIAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityTowerSmall>> TOWER_SMALL =
            BLOCK_ENTITIES.register("tower_small", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityTowerSmall::new,
                    ModBlocks.MACHINE_TOWER_SMALL.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityTowerLarge>> TOWER_LARGE =
            BLOCK_ENTITIES.register("tower_large", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityTowerLarge::new,
                    ModBlocks.MACHINE_TOWER_LARGE.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityCondenserPowered>> CONDENSER_POWERED =
            BLOCK_ENTITIES.register("condenser_powered",
                    () -> BlockEntityType.Builder.of(
                            com.hbm.tileentity.machine.TileEntityCondenserPowered::new,
                            ModBlocks.MACHINE_CONDENSER_POWERED.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityCondenser>> CONDENSER =
            BLOCK_ENTITIES.register("condenser",
                    () -> BlockEntityType.Builder.of(
                            TileEntityCondenser::new,
                            ModBlocks.MACHINE_CONDENSER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<CableDiode.TileEntityDiode>> CABLE_DIODE =
            BLOCK_ENTITIES.register("cable_diode",
                    () -> BlockEntityType.Builder.of(
                            CableDiode.TileEntityDiode::new,
                            ModBlocks.CABLE_DIODE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRadioTorchSender>> RADIO_TORCH_SENDER =
            BLOCK_ENTITIES.register("radio_torch_sender",
                    () -> BlockEntityType.Builder.of(
                            TileEntityRadioTorchSender::new,
                            ModBlocks.RADIO_TORCH_SENDER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRadioTorchReceiver>> RADIO_TORCH_RECEIVER =
            BLOCK_ENTITIES.register("radio_torch_receiver",
                    () -> BlockEntityType.Builder.of(
                            TileEntityRadioTorchReceiver::new,
                            ModBlocks.RADIO_TORCH_RECEIVER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRadioTorchBase>> RADIO_TORCH_BASE =
            BLOCK_ENTITIES.register("radio_torch_base",
                    () -> BlockEntityType.Builder.of(
                            TileEntityRadioTorchBase::new
                            // без блока — базовый TE не используется напрямую
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRadioTorchLogic>> RADIO_TORCH_LOGIC =
            BLOCK_ENTITIES.register("radio_torch_logic",
                    () -> BlockEntityType.Builder.of(
                            TileEntityRadioTorchLogic::new,
                            ModBlocks.RADIO_TORCH_LOGIC.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRadioTorchCounter>> RADIO_TORCH_COUNTER =
            BLOCK_ENTITIES.register("radio_torch_counter",
                    () -> BlockEntityType.Builder.of(
                            TileEntityRadioTorchCounter::new,
                            ModBlocks.RADIO_TORCH_COUNTER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRadioTorchReader>> RADIO_TORCH_READER =
            BLOCK_ENTITIES.register("radio_torch_reader",
                    () -> BlockEntityType.Builder.of(
                            TileEntityRadioTorchReader::new,
                            ModBlocks.RADIO_TORCH_READER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityRadioTorchController>> RADIO_TORCH_CONTROLLER =
            BLOCK_ENTITIES.register("radio_torch_controller",
                    () -> BlockEntityType.Builder.of(
                            TileEntityRadioTorchController::new,
                            ModBlocks.RADIO_TORCH_CONTROLLER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticCracker>> MACHINE_CATALYTIC_CRACKER =
            BLOCK_ENTITIES.register("machine_catalytic_cracker",
            () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticCracker::new, ModBlocks.MACHINE_CATALYTIC_CRACKER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill>> MACHINE_VACUUM_DISTILL =
            BLOCK_ENTITIES.register("machine_vacuum_distill",
            () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill::new, ModBlocks.MACHINE_VACUUM_DISTILL.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.oil.TileEntityMachineHydrotreater>> MACHINE_HYDROTREATER =
            BLOCK_ENTITIES.register("machine_hydrotreater",
            () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.oil.TileEntityMachineHydrotreater::new, ModBlocks.MACHINE_HYDROTREATER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticReformer>> MACHINE_CATALYTIC_REFORMER =
            BLOCK_ENTITIES.register("machine_catalytic_reformer",
            () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticReformer::new, ModBlocks.MACHINE_CATALYTIC_REFORMER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.TileEntityCranePartitioner>> CRANE_PARTITIONER =
            BLOCK_ENTITIES.register("crane_partitioner", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.network.TileEntityCranePartitioner::new,
                            ModBlocks.CRANE_PARTITIONER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.TileEntityCraneSplitter>> CRANE_SPLITTER =
            BLOCK_ENTITIES.register("crane_splitter", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.network.TileEntityCraneSplitter::new,
                            ModBlocks.CRANE_SPLITTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.TileEntityCraneUnboxer>> CRANE_UNBOXER =
            BLOCK_ENTITIES.register("crane_unboxer", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.network.TileEntityCraneUnboxer::new,
                            ModBlocks.CRANE_UNBOXER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.TileEntityCraneBoxer>> CRANE_BOXER =
            BLOCK_ENTITIES.register("crane_boxer", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.network.TileEntityCraneBoxer::new,
                            ModBlocks.CRANE_BOXER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.TileEntityCraneRouter>> CRANE_ROUTER =
            BLOCK_ENTITIES.register("crane_router", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.network.TileEntityCraneRouter::new,
                            ModBlocks.CRANE_ROUTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.TileEntityCraneGrabber>> CRANE_GRABBER =
            BLOCK_ENTITIES.register("crane_grabber", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.network.TileEntityCraneGrabber::new,
                            ModBlocks.CRANE_GRABBER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.TileEntityCraneInserter>> CRANE_INSERTER =
            BLOCK_ENTITIES.register("crane_inserter", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.network.TileEntityCraneInserter::new,
                            ModBlocks.CRANE_INSERTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.network.TileEntityCraneExtractor>> CRANE_EXTRACTOR =
            BLOCK_ENTITIES.register("crane_extractor", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.network.TileEntityCraneExtractor::new,
                            ModBlocks.CRANE_EXTRACTOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachinePrecAss>> MACHINE_PRECASS =
            BLOCK_ENTITIES.register("machine_precass", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityMachinePrecAss::new,
                            ModBlocks.MACHINE_PRECASS.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachinePUREX>> MACHINE_PUREX =
            BLOCK_ENTITIES.register("machine_purex", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityMachinePUREX::new,
                            ModBlocks.MACHINE_PUREX.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineSuperComputer>> MACHINE_SUPERCOMPUTER =
            BLOCK_ENTITIES.register("machine_supercomputer", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityMachineSuperComputer::new,
                            ModBlocks.MACHINE_SUPERCOMPUTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityFEL>> MACHINE_FEL =
            BLOCK_ENTITIES.register("machine_fel", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityFEL::new,
                            ModBlocks.MACHINE_FEL.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntitySILEX>> MACHINE_SILEX =
            BLOCK_ENTITIES.register("machine_silex", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntitySILEX::new,
                            ModBlocks.MACHINE_SILEX.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineWoodBurner>> MACHINE_WOOD_BURNER =
            BLOCK_ENTITIES.register("machine_wood_burner", () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityMachineWoodBurner::new, ModBlocks.MACHINE_WOOD_BURNER.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineCombustionEngine>> MACHINE_COMBUSTION_ENGINE =
            BLOCK_ENTITIES.register("machine_combustion_engine", () -> BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityMachineCombustionEngine::new, ModBlocks.MACHINE_COMBUSTION_ENGINE.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.storage.TileEntityMachineOrbus>> MACHINE_ORBUS =
            BLOCK_ENTITIES.register("machine_orbus", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.storage.TileEntityMachineOrbus::new,
                            ModBlocks.MACHINE_ORBUS.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityAnnihilator>> ANNIHILATOR =
            BLOCK_ENTITIES.register("annihilator", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityAnnihilator::new, ModBlocks.MACHINE_ANNIHILATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityDeuteriumExtractor>> DEUTERIUM_TOWER =
            BLOCK_ENTITIES.register("deuterium_tower", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityDeuteriumExtractor::createTower,
                    ModBlocks.MACHINE_DEUTERIUM_TOWER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityDeuteriumExtractor>> DEUTERIUM_EXTRACTOR =
            BLOCK_ENTITIES.register("deuterium_extractor", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.machine.TileEntityDeuteriumExtractor::new, ModBlocks.MACHINE_DEUTERIUM_EXTRACTOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.storage.TileEntityBat9000>> BAT9000 =
            BLOCK_ENTITIES.register("bat9000", () -> BlockEntityType.Builder.of(
                    com.hbm.tileentity.storage.TileEntityBat9000::new, ModBlocks.MACHINE_BAT9000.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.storage.TileEntityMachineBigAssTank>> MACHINE_BIGASSTANK =
            BLOCK_ENTITIES.register("machine_bigasstank", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.storage.TileEntityMachineBigAssTank::new,
                            ModBlocks.MACHINE_BIGASSTANK.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineExposureChamber>> MACHINE_EXPOSURE_CHAMBER =
            BLOCK_ENTITIES.register("machine_exposure_chamber", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityMachineExposureChamber::new,
                            ModBlocks.MACHINE_EXPOSURE_CHAMBER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hbm.tileentity.machine.TileEntityMachineMiningLaser>> MACHINE_MINING_LASER =
            BLOCK_ENTITIES.register("machine_mining_laser", () ->
                    BlockEntityType.Builder.of(com.hbm.tileentity.machine.TileEntityMachineMiningLaser::new,
                            ModBlocks.MACHINE_MINING_LASER.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
