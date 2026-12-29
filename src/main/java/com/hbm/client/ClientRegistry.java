package com.hbm.client;

import com.hbm.entity.ModEntities;
import com.hbm.entity.mob.*;
import com.hbm.items.ModItems;
import com.hbm.items.ModToolItems;
import com.hbm.particle.*;
import com.hbm.render.block.*;
import com.hbm.render.entity.effect.*;
import com.hbm.render.entity.item.*;
import com.hbm.render.entity.mob.*;
import com.hbm.render.entity.rocket.*;
import com.hbm.render.item.weapon.sedna.RegistryGunRender;
import com.hbm.render.projectile.*;
import com.hbm.render.tileentity.*;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.util.RefStrings;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;

import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientRegistry {

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpecial(ModParticles.BLACK_POWDER_SMOKE.get(),
                new ParticleBlackPowderSmoke.Factory());

        event.registerSpecial(ModParticles.BLACK_POWDER_SPARK.get(),
                new ParticleBlackPowderSpark.Factory());

        event.registerSpecial(ModParticles.EXPLOSION_SMALL.get(),
                new ParticleExplosionSmall.Factory());

        event.registerSpecial(ModParticles.PLASMA_BLAST.get(),
                new ParticlePlasmaBlast.Factory());

        event.registerSpecial(ModParticles.GIBLET.get(),
                new ParticleGiblet.Factory());

        event.registerSpecial(ModParticles.ASHES.get(),
                new ParticleAshes.Factory());

        event.registerSpecial(ModParticles.COOLING_TOWER.get(),
                new ParticleCoolingTower.Factory());

        event.registerSpriteSet(ModParticles.EX_SMOKE.get(),
                spriteSet -> new ParticleExSmoke.Factory());

        event.registerSpriteSet(ModParticles.DIGAMMA_SMOKE.get(),
                spriteSet -> new ParticleDigammaSmoke.Factory());

        event.registerSpriteSet(ModParticles.PARTICLE_CLOUD.get(),
                spriteSet -> new ParticleCloud.Factory());

        event.registerSpriteSet(ModParticles.FOAM.get(),
                spriteSet -> new ParticleFoam.Factory());

        event.registerSpriteSet(ModParticles.RADIATION_FOG.get(),
                spriteSet -> new ParticleRadiationFog.Factory());

        event.registerSpecial(ModParticles.SMOKE_PLUME.get(), new ParticleSmokePlume.Factory());

    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_EPRESS.get(), EPressRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_PRESS.get(), PressRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.CRANE_SPLITTER.get(), RenderCraneSplitter::new);
        event.registerBlockEntityRenderer(ModTileEntity.CRANE_EXTRACTOR.get(), RenderCraneExtractor::new);
        event.registerBlockEntityRenderer(ModTileEntity.CRANE_INSERTER.get(), RenderCraneInserter::new);
        event.registerBlockEntityRenderer(ModTileEntity.CRANE_GRABBER.get(), RenderCraneGrabber::new);
        event.registerBlockEntityRenderer(ModTileEntity.CRANE_ROUTER.get(), RenderCraneRouter::new);
        event.registerBlockEntityRenderer(ModTileEntity.CRANE_BOXER.get(), RenderCraneBoxer::new);
        event.registerBlockEntityRenderer(ModTileEntity.CRANE_UNBOXER.get(), RenderCraneUnboxer::new);
        event.registerBlockEntityRenderer(ModTileEntity.CRANE_PARTITIONER.get(), RenderCranePartitioner::new);
        event.registerBlockEntityRenderer(ModTileEntity.BARREL.get(), BarrelRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_TURBINEGAS.get(), RenderTurbineGas::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_CHUNGUS.get(), RenderChungus::new);
        event.registerBlockEntityRenderer(ModTileEntity.TOWER_SMALL.get(), RenderSmallTower::new);
        event.registerBlockEntityRenderer(ModTileEntity.CHIMNEY.get(), com.hbm.render.tileentity.RenderChimney::new);
        event.registerBlockEntityRenderer(ModTileEntity.TOWER_LARGE.get(), RenderLargeTower::new);
        event.registerBlockEntityRenderer(ModTileEntity.CONDENSER_POWERED.get(), RenderCondenserPowered::new);
        event.registerBlockEntityRenderer(ModTileEntity.PILE_MK2_LOADER.get(),
                context -> new RenderPileDevice<>(com.hbm.blocks.machine.pile.PileDeviceKind.LOADER));
        event.registerBlockEntityRenderer(ModTileEntity.PILE_MK2_VENT.get(),
                context -> new RenderPileDevice<>(com.hbm.blocks.machine.pile.PileDeviceKind.VENT));
        event.registerBlockEntityRenderer(ModTileEntity.PILE_MK2_CONTROL.get(),
                context -> new RenderPileDevice<>(com.hbm.blocks.machine.pile.PileDeviceKind.CONTROL));
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_TURBOFAN.get(), com.hbm.render.tileentity.RenderTurbofan::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_STRAND_CASTER.get(), com.hbm.render.tileentity.RenderStrandCaster::new);

        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_RADGEN.get(), com.hbm.render.tileentity.RenderRadGen::new);

        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_FORCEFIELD.get(), com.hbm.render.tileentity.RenderMachineForceField::new);

        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_RADAR_LARGE.get(), com.hbm.render.tileentity.RenderRadarLarge::new);

        event.registerBlockEntityRenderer(ModTileEntity.LAUNCH_PAD_LAMBDA.get(), com.hbm.render.tileentity.RenderLaunchPadLambda::new);
        event.registerBlockEntityRenderer(ModTileEntity.LAUNCH_PAD_SOYUZ.get(), com.hbm.render.tileentity.RenderLaunchPadSoyuz::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_TAPE_DRIVE.get(), com.hbm.render.tileentity.RenderTapeDrive::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_SATLINK.get(), com.hbm.render.tileentity.RenderSatLink::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_LARGE_TURBINE.get(), RenderLargeTurbine::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_INDUSTRIAL_TURBINE.get(), RenderIndustrialTurbine::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_FLUID_TANK.get(), FluidTankRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.FILING_CABINET.get(), FileCabinetRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.LAMP_DEMON.get(), RenderLampDemon::new);
        event.registerBlockEntityRenderer(ModTileEntity.SIMPLE_OBJ_BLOCK.get(), SimpleOBJBlockRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.SUPPLY_CRATE.get(), SupplyCrateRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.LANDMINE.get(), LandmineRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.PNEUMATIC_TUBE.get(), RenderPneumoTube::new);
        event.registerBlockEntityRenderer(ModTileEntity.DECO_EMITTER.get(), context -> new RenderDecoEmitter());
        event.registerBlockEntityRenderer(ModTileEntity.PIPE_ANCHOR_PNEUMATIC.get(), context -> new RenderPipeAnchor<>(context));
        event.registerBlockEntityRenderer(ModTileEntity.PIPE_ANCHOR.get(), context -> new RenderPipeAnchor<>(context));
        event.registerBlockEntityRenderer(ModTileEntity.FLUID_DUCT.get(), RenderFluidDuct::new);
        event.registerBlockEntityRenderer(ModTileEntity.FLUID_DUCT_BOX.get(), RenderFluidDuctBox::new);
        event.registerBlockEntityRenderer(ModTileEntity.FLUID_DUCT_EXHAUST.get(), RenderFluidDuctBox::new);
        event.registerBlockEntityRenderer(ModTileEntity.ASHPIT.get(), AshpitRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.HEATER_FIREBOX.get(), HeaterFireboxRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.HEATER_OVEN.get(), HeaterOvenRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.ROCK_MILL.get(), com.hbm.render.tileentity.RenderRockMill::new);
        event.registerBlockEntityRenderer(ModTileEntity.ELECTRIC_HEATER.get(), com.hbm.render.tileentity.RenderElectricHeater::new);
        event.registerBlockEntityRenderer(ModTileEntity.HEATER_OILBURNER.get(), OilburnerRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.HEATER_HEATEX.get(), HeatexRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.FURNACE_STEEL.get(), FurnaceSteelRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.FURNACE_IRON.get(), FurnaceIronRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.FURNACE_COMBINATION.get(), FurnaceCombinationRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.SAWMILL.get(), SawmillRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.HEAT_BOILER.get(), BoilerRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.INDUSTRIAL_BOILER.get(), IndustrialBoilerRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.AUTOSAW.get(), AutosawRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.THRESHER.get(), ThresherRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.BROADCASTER.get(), DecoBlockRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADIOREC.get(), DecoBlockRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADIOBOX.get(), DecoBlockRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.DECO.get(), DecoBlockRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.SAT_DOCK.get(), DecoBlockRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.GEIGER.get(), DecoBlockRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.DET_CORD.get(), DetCordRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.TURRET_SENTRY.get(), RenderTurretSentry::new);
        event.registerBlockEntityRenderer(ModTileEntity.TURRET_SENTRY_DAMAGED.get(), RenderTurretSentryDamaged::new);
        event.registerBlockEntityRenderer(ModTileEntity.TURRET_ARTILLERY.get(), com.hbm.render.tileentity.RenderArtilleryTurret::new);
        event.registerBlockEntityRenderer(ModTileEntity.TURRET_STANDARD.get(), com.hbm.render.tileentity.RenderStandardTurret::new);
        event.registerBlockEntityRenderer(ModTileEntity.TURRET_HOWARD.get(), RenderTurretHoward::new);
        event.registerBlockEntityRenderer(ModTileEntity.TURRET_HOWARD_DAMAGED.get(), RenderTurretHowardDamaged::new);
        event.registerBlockEntityRenderer(ModTileEntity.CARGO_CONTAINER.get(), CargoContainerRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_DIESEL.get(), DieselGenRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_CENTRIFUGE.get(), CentrifugeRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.GAS_CENTRIFUGE.get(), CentrifugeRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_COMPRESSOR.get(), CompressorRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_OIL_WELL.get(), DerrickRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_PUMPJACK.get(), PumpjackRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_FRACKING_TOWER.get(), com.hbm.render.tileentity.RenderFrackingTower::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_COKER.get(), com.hbm.render.tileentity.RenderCoker::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_LIQUEFACTOR.get(), com.hbm.render.tileentity.RenderLiquefactor::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_MIXER.get(), com.hbm.render.tileentity.RenderMixer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_SOLIDIFIER.get(), com.hbm.render.tileentity.RenderSolidifier::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_INTAKE.get(), com.hbm.render.tileentity.IntakeRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_FLARE.get(), com.hbm.render.tileentity.RenderGasFlare::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_REFINERY.get(), RefineryRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_HEPHAESTUS.get(), HephaestusRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_CATALYTIC_CRACKER.get(), CrackerRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_VACUUM_DISTILL.get(), VacuumDistillRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_HYDROTREATER.get(), HydrotreaterRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_CATALYTIC_REFORMER.get(), CatalyticReformerRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.PAINTABLE_CABLE.get(), context ->
                (cable, ticks, pose, buffers, light, overlay) -> {
                    if (!cable.getCover().isAir()) {
                        context.getBlockRenderDispatcher().renderSingleBlock(cable.getCover(), pose, buffers, light, overlay);
                    }
                });
        event.registerBlockEntityRenderer(ModTileEntity.RED_CABLE.get(), RedCableRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_PUMP_STEAM.get(), PumpRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_PUMP_ELECTRIC.get(), PumpRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_STIRLING.get(), RenderStirling::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_STEAM_ENGINE.get(), RenderSteamEngine::new);
        event.registerBlockEntityRenderer(ModTileEntity.RBMK_COLUMN.get(), com.hbm.render.tileentity.RenderRBMKAutoloader::new);
        event.registerBlockEntityRenderer(ModTileEntity.RBMK_TERMINAL.get(), com.hbm.render.tileentity.RenderRBMKTerminal::new);
        event.registerBlockEntityRenderer(ModTileEntity.RBMK_RADIO_PANEL.get(), com.hbm.render.tileentity.RenderRBMKRadioPanel::new);
        event.registerBlockEntityRenderer(ModTileEntity.RBMK_DISPLAY.get(), com.hbm.render.tileentity.RenderRBMKDisplay::new);
        event.registerBlockEntityRenderer(ModTileEntity.RBMK_CRANE.get(), com.hbm.render.tileentity.RenderRBMKCrane::new);
        event.registerBlockEntityRenderer(ModTileEntity.RBMK_CONSOLE.get(), com.hbm.render.tileentity.RenderRBMKConsole::new);
        event.registerBlockEntityRenderer(ModTileEntity.CONDUIT.get(), ConduitRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.REDD_BATTERY.get(), RenderBatteryREDD::new);
        event.registerBlockEntityRenderer(ModTileEntity.BATTERY_SOCKET.get(), com.hbm.render.tileentity.RenderBatterySocket::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_DRAIN.get(), com.hbm.render.tileentity.RenderDrain::new);
        event.registerBlockEntityRenderer(ModTileEntity.REFUELER.get(), com.hbm.render.tileentity.RenderRefueler::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_STORAGE_DRUM.get(), com.hbm.render.tileentity.RenderStorageDrum::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_MISSILE_ASSEMBLY.get(), com.hbm.render.tileentity.RenderMissileAssembly::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_CONVEYOR_PRESS.get(), com.hbm.render.tileentity.RenderConveyorPress::new);
        event.registerBlockEntityRenderer(ModTileEntity.CARGO_ELEVATOR.get(), com.hbm.render.tileentity.RenderCargoElevator::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADIO_AUTOCAL.get(), com.hbm.render.tileentity.RenderRadioAutocal::new);
        event.registerBlockEntityRenderer(ModTileEntity.FLOW_CONTROL_PUMP.get(), RenderFlowControlPump::new);
        event.registerBlockEntityRenderer(ModTileEntity.NETWORK_SEPARATOR.get(), RenderNetworkSeparator::new);
        event.registerBlockEntityRenderer(ModTileEntity.SUBSTATION.get(), RenderSubstation::new);
        event.registerBlockEntityRenderer(ModTileEntity.MASS_STORAGE.get(), com.hbm.render.tileentity.RenderMassStorage::new);
        event.registerBlockEntityRenderer(ModTileEntity.POWER_PYLON.get(), com.hbm.render.tileentity.RenderPowerPylon::new);
        event.registerBlockEntityRenderer(ModTileEntity.LARGE_PYLON.get(), com.hbm.render.tileentity.RenderLargePylon::new);
        event.registerBlockEntityRenderer(ModTileEntity.RED_CONNECTOR.get(), RenderConnector::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_ROTARY_FURNACE.get(), RenderRotaryFurnace::new);
        event.registerBlockEntityRenderer(ModTileEntity.CRUCIBLE.get(), RenderCrucible::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_CRYSTALLIZER.get(), RenderCrystallizer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_ORE_SLOPPER.get(), com.hbm.render.tileentity.RenderOreSlopper::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_ASSEMBLY_MACHINE.get(), com.hbm.render.tileentity.RenderAssemblyMachine::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_ASSEMBLY_FACTORY.get(), com.hbm.render.tileentity.RenderAssemblyFactory::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_CHEMICAL_FACTORY.get(), com.hbm.render.tileentity.RenderChemicalFactory::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_PRECASS.get(), com.hbm.render.tileentity.RenderPrecAss::new);
        event.registerBlockEntityRenderer(ModTileEntity.FUSION_TORUS.get(), ctx -> new RenderFusionMachine<>("torus", "torus"));
        event.registerBlockEntityRenderer(ModTileEntity.FUSION_KLYSTRON.get(), ctx -> new RenderFusionMachine<>("klystron", "klystron"));
        event.registerBlockEntityRenderer(ModTileEntity.FUSION_KLYSTRON_CREATIVE.get(), ctx -> new RenderFusionMachine<>("klystron", "klystron_creative"));
        event.registerBlockEntityRenderer(ModTileEntity.FUSION_COUPLER.get(), ctx -> new RenderFusionMachine<>("coupler", "coupler"));
        event.registerBlockEntityRenderer(ModTileEntity.FUSION_COLLECTOR.get(), ctx -> new RenderFusionMachine<>("collector", "collector"));
        event.registerBlockEntityRenderer(ModTileEntity.FUSION_BOILER.get(), ctx -> new RenderFusionMachine<>("boiler", "boiler"));
        event.registerBlockEntityRenderer(ModTileEntity.FUSION_MHDT.get(), ctx -> new RenderFusionMachine<>("mhdt", "mhdt"));
        event.registerBlockEntityRenderer(ModTileEntity.FUSION_BREEDER.get(), ctx -> new RenderFusionMachine<>("breeder", "breeder"));
        event.registerBlockEntityRenderer(ModTileEntity.FUSION_PLASMA_FORGE.get(), ctx -> new RenderFusionMachine<>("plasma_forge", "plasma_forge"));
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_CYCLOTRON.get(), com.hbm.render.tileentity.RenderCyclotron::new);
        event.registerBlockEntityRenderer(ModTileEntity.PA_BEAMLINE.get(), com.hbm.render.tileentity.RenderParticleAccelerator::new);
        event.registerBlockEntityRenderer(ModTileEntity.PA_SOURCE.get(), com.hbm.render.tileentity.RenderParticleAccelerator::new);
        event.registerBlockEntityRenderer(ModTileEntity.PA_RFC.get(), com.hbm.render.tileentity.RenderParticleAccelerator::new);
        event.registerBlockEntityRenderer(ModTileEntity.PA_QUADRUPOLE.get(), com.hbm.render.tileentity.RenderParticleAccelerator::new);
        event.registerBlockEntityRenderer(ModTileEntity.PA_DIPOLE.get(), com.hbm.render.tileentity.RenderParticleAccelerator::new);
        event.registerBlockEntityRenderer(ModTileEntity.PA_DETECTOR.get(), com.hbm.render.tileentity.RenderParticleAccelerator::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_CHEMICAL_PLANT.get(), com.hbm.render.tileentity.RenderChemicalPlant::new);
        event.registerBlockEntityRenderer(ModTileEntity.FOUNDRY_MOLD.get(), RenderFoundryMold::new);
        event.registerBlockEntityRenderer(ModTileEntity.FOUNDRY_BASIN.get(), RenderFoundryBasin::new);
        event.registerBlockEntityRenderer(ModTileEntity.FOUNDRY_CHANNEL.get(), RenderFoundryChannel::new);
        event.registerBlockEntityRenderer(ModTileEntity.FOUNDRY_TANK.get(), RenderFoundryTank::new);
        event.registerBlockEntityRenderer(ModTileEntity.FOUNDRY_OUTLET.get(), RenderFoundryOutlet::new);
        event.registerBlockEntityRenderer(ModTileEntity.FOUNDRY_SLAGTAP.get(), RenderFoundryOutlet::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_SOLDERING_STATION.get(), RenderSolderingStation::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_ARC_WELDER.get(), RenderArcWelder::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_EXCAVATOR.get(), RenderExcavator::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_ARC_FURNACE_LARGE.get(), RenderArcFurnace::new);
        event.registerBlockEntityRenderer(ModTileEntity.ELECTROLYSER.get(), RenderElectrolyser::new);
        event.registerBlockEntityRenderer(ModTileEntity.DECO_BLOCK_ALT_F.get(), RenderDecoBlockAlt::new);
        event.registerBlockEntityRenderer(ModTileEntity.CRASHED_BOMB.get(), RenderCrashedBomb::new);
        event.registerBlockEntityRenderer(ModTileEntity.FLOODLIGHT.get(), RenderFloodlight::new);
        event.registerBlockEntityRenderer(ModTileEntity.REACTOR_ZIRNOX.get(), RenderZirnox::new);
        event.registerBlockEntityRenderer(ModTileEntity.ZIRNOX_DESTROYED.get(), RenderZirnoxDestroyed::new);
        event.registerBlockEntityRenderer(ModTileEntity.CAPACITOR.get(), RenderCapacitor::new);
        event.registerBlockEntityRenderer(ModTileEntity.TESLA.get(), RenderTesla::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_CUSTOM.get(), RenderNukeCustom::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_N2.get(), RenderNukeN2::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_PYRO_OVEN.get(), RenderPyroOven::new);
        event.registerBlockEntityRenderer(ModTileEntity.SNOWGLOBE.get(), RenderSnowglobe::new);
        event.registerBlockEntityRenderer(ModTileEntity.BOBBLE.get(), RenderBobble::new);
        event.registerBlockEntityRenderer(ModTileEntity.PLUSHIE.get(), RenderPlushie::new);
        event.registerBlockEntityRenderer(ModTileEntity.LAUNCH_PAD.get(), RenderLaunchPad::new);
        event.registerBlockEntityRenderer(ModTileEntity.LAUNCH_PAD_LARGE.get(), RenderLaunchPadLarge::new);
        event.registerBlockEntityRenderer(ModTileEntity.SOLAR_BOILER.get(), RenderSolarBoiler::new);
        event.registerBlockEntityRenderer(ModTileEntity.SOLAR_MIRROR.get(), RenderMirror::new);
        event.registerBlockEntityRenderer(ModTileEntity.MULTIBLOCK.get(), RenderMultiblock::new);
        event.registerBlockEntityRenderer(ModTileEntity.COMPACT_LAUNCHER.get(), RenderCompactLauncher::new);
        event.registerBlockEntityRenderer(ModTileEntity.LAUNCH_TABLE.get(), RenderLaunchTable::new);
        event.registerBlockEntityRenderer(ModTileEntity.LAUNCH_PAD_RUSTED.get(), RenderLaunchPadRusted::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADAR_NT.get(), RenderRadar::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADAR_SCREEN.get(), RenderRadarScreen::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_BLAST_FURNACE.get(), RenderBlastFurnace::new);
        event.registerBlockEntityRenderer(ModTileEntity.WATZ.get(), RenderWatz::new);
        event.registerBlockEntityRenderer(ModTileEntity.WATZ_STRUCT.get(), RenderWatzMultiblock::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_AMMO_PRESS.get(), RenderAmmoPress::new);
        event.registerBlockEntityRenderer(ModTileEntity.SKELETON_HOLDER.get(), RenderSkeletonHolder::new);
        event.registerBlockEntityRenderer(ModTileEntity.PIPE_TE.get(), PipeBlockRenderer::new);
        event.registerBlockEntityRenderer(ModTileEntity.METAL_FENCE.get(), RenderMetalFence::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_FUNNEL.get(), RenderFunnel::new);
        event.registerBlockEntityRenderer(ModTileEntity.LOOT.get(), RenderLoot::new);
        event.registerBlockEntityRenderer(ModTileEntity.SPIKES.get(), RenderSpikeBlock::new);
        event.registerBlockEntityRenderer(ModTileEntity.CHAIN.get(), RenderChain::new);
        event.registerBlockEntityRenderer(ModTileEntity.SPACER.get(), RenderSpacer::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_FRACTION_TOWER.get(), RenderFractionTower::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_PUREX.get(), RenderPUREX::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_RADIOLYSIS.get(), com.hbm.render.tileentity.RenderRadiolysis::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_COMPRESSOR_COMPACT.get(), com.hbm.render.tileentity.RenderCompressorCompact::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_SUPERCOMPUTER.get(), RenderSuperComputer::new);
        event.registerBlockEntityRenderer(ModTileEntity.CHARGER.get(), RenderCharger::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_MICROWAVE.get(), RenderMicrowave::new);
        event.registerBlockEntityRenderer(ModTileEntity.DECO_TOASTER.get(), RenderToaster::new);
        event.registerBlockEntityRenderer(ModTileEntity.DFC_EMITTER.get(), RenderCoreEmitter::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_RTG.get(), RenderRTG::new);
        event.registerBlockEntityRenderer(ModTileEntity.BARRIER.get(), RenderBarrier::new);
        event.registerBlockEntityRenderer(ModTileEntity.WOOD_STRUCTURE.get(), RenderWoodStructure::new);
        event.registerBlockEntityRenderer(ModTileEntity.VENDING_MACHINE.get(), RenderVendingMachine::new);
        event.registerBlockEntityRenderer(ModTileEntity.SANDBAGS.get(), RenderSandbags::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADIO_TELEX.get(), RenderTelex::new);
        event.registerBlockEntityRenderer(ModTileEntity.PEDESTAL.get(), RenderPedestalTile::new);
        event.registerBlockEntityRenderer(ModTileEntity.DOOR_GENERIC.get(), RenderDoorGeneric::new);
        event.registerBlockEntityRenderer(ModTileEntity.CHARGE.get(), RenderExplosiveCharge::new);
        event.registerBlockEntityRenderer(ModTileEntity.GLYPHID.get(), RenderGlyphid::new);
        event.registerBlockEntityRenderer(ModTileEntity.GLYPHID_SPAWNER.get(), RenderGlyphidSpawner::new);
        event.registerBlockEntityRenderer(ModTileEntity.SOYUZ_CAPSULE.get(), RenderSoyuzCapsule::new);
        event.registerBlockEntityRenderer(ModTileEntity.LANTERN.get(), RenderLantern::new);
        event.registerBlockEntityRenderer(ModTileEntity.LANTERN_BEHEMOTH.get(), RenderLanternBehemoth::new);
        event.registerBlockEntityRenderer(ModTileEntity.SELLAFIELD.get(), RenderSellafield::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_MAN.get(), RenderNukeMan::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_FLEIJA.get(), RenderNukeFleija::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_FSTBMB.get(), RenderNukeFstbmb::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_PROTOTYPE.get(), RenderNukePrototype::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_SOLINIUM.get(), RenderNukeSolinium::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_BOY.get(), RenderNukeBoy::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_MIKE.get(), RenderNukeMike::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_TSAR.get(), RenderNukeTsar::new);
        event.registerBlockEntityRenderer(ModTileEntity.NUKE_GADGET.get(), RenderNukeGadget::new);
        event.registerBlockEntityRenderer(ModTileEntity.UF6_TANK.get(), RenderUF6Tank::new);
        event.registerBlockEntityRenderer(ModTileEntity.FAN.get(), RenderFan::new);
        event.registerBlockEntityRenderer(ModTileEntity.CABLE_DIODE.get(), RenderDiode::new);
        event.registerBlockEntityRenderer(ModTileEntity.DRONE_STATION.get(), RenderRTTY::new);
        event.registerBlockEntityRenderer(ModTileEntity.DRONE_WAYPOINT.get(), RenderRTTY::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADIO_TORCH_SENDER.get(), RenderRTTY::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADIO_TORCH_RECEIVER.get(), RenderRTTY::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADIO_TORCH_LOGIC.get(), RenderRTTY::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADIO_TORCH_COUNTER.get(), RenderRTTY::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADIO_TORCH_READER.get(), RenderRTTY::new);
        event.registerBlockEntityRenderer(ModTileEntity.RADIO_TORCH_CONTROLLER.get(), RenderRTTY::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_WOOD_BURNER.get(), com.hbm.render.tileentity.RenderWoodBurner::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_COMBUSTION_ENGINE.get(), com.hbm.render.tileentity.RenderCombustionEngine::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_ORBUS.get(), RenderOrbus::new);
        event.registerBlockEntityRenderer(ModTileEntity.BAT9000.get(), com.hbm.render.tileentity.RenderBat9000::new);
        event.registerBlockEntityRenderer(ModTileEntity.ANNIHILATOR.get(), com.hbm.render.tileentity.RenderAnnihilator::new);
        event.registerBlockEntityRenderer(ModTileEntity.DEUTERIUM_TOWER.get(), com.hbm.render.tileentity.RenderDeuteriumTower::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_BIGASSTANK.get(), com.hbm.render.tileentity.RenderBigAssTank::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_EXPOSURE_CHAMBER.get(), RenderExposureChamber::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_FEL.get(), RenderFEL::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_SILEX.get(), RenderSILEX::new);
        event.registerBlockEntityRenderer(ModTileEntity.MACHINE_MINING_LASER.get(), RenderLaserMiner::new);

//======================================== Entity ========================================================================

        event.registerEntityRenderer(ModEntities.LAMBDA_ROCKET.get(), com.hbm.render.projectile.RenderRocketLambda::new);
        event.registerEntityRenderer(ModEntities.SOYUZ_ROCKET.get(), com.hbm.render.projectile.RenderRocketSoyuz::new);
        event.registerEntityRenderer(ModEntities.CONVEYOR_ITEM.get(), com.hbm.render.entity.item.RenderConveyorItem::new);
        event.registerEntityRenderer(ModEntities.REQUEST_DRONE.get(), com.hbm.render.entity.item.RenderDeliveryDrone::new);
        event.registerEntityRenderer(ModEntities.DELIVERY_DRONE.get(), com.hbm.render.entity.item.RenderDeliveryDrone::new);
        event.registerEntityRenderer(ModEntities.FIREWORKS.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.WATER_SPLASH.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.MIST.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.NUKE_EXPLOSION_MK3.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.EMP.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.WAYPOINT.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.NUKE_EXPLOSION_MK5.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.BALEFIRE.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.FALLING_NUKE.get(), NoopRenderer::new);

        event.registerEntityRenderer(ModEntities.BULLET.get(), RenderBulletMK4::new);
        event.registerEntityRenderer(ModEntities.BULLET_BEAM.get(), RenderBeamEntity::new);
        event.registerEntityRenderer(ModEntities.FIRE_LINGERING.get(), RenderFireLingering::new);
        event.registerEntityRenderer(ModEntities.CLOUD_FLEIJA.get(), RenderCloudFleija::new);
        event.registerEntityRenderer(ModEntities.CLOUD_SOLINIUM.get(), RenderCloudSolinium::new);
        event.registerEntityRenderer(ModEntities.CLOUD_FLEIJA_RAINBOW.get(), RenderCloudFleijaRainbow::new);

        event.registerEntityRenderer(ModEntities.SHRAPNEL.get(), RenderShrapnel::new);
        event.registerEntityRenderer(ModEntities.DIGAMMA_SPEAR.get(), com.hbm.render.projectile.RenderDigammaSpear::new);
        event.registerEntityRenderer(ModEntities.RBMK_DEBRIS.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.ROCKET.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.MAN_CORE.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.BULLET_LEGACY.get(), RenderRocket::new);
        event.registerEntityRenderer(ModEntities.SCHRAB.get(), RenderFlare::new);
        event.registerEntityRenderer(ModEntities.RAINBOW.get(), RenderRainbow::new);
        event.registerEntityRenderer(ModEntities.BLACK_HOLE.get(), RenderBlackHole::new);
        event.registerEntityRenderer(ModEntities.VORTEX.get(), RenderBlackHole::new);
        event.registerEntityRenderer(ModEntities.RAGING_VORTEX.get(), RenderBlackHole::new);
        event.registerEntityRenderer(ModEntities.QUASAR.get(), RenderQuasar::new);
        event.registerEntityRenderer(ModEntities.RUBBLE.get(), RenderRubble::new);
        event.registerEntityRenderer(ModEntities.BOMBER.get(), RenderBomber::new);
        event.registerEntityRenderer(ModEntities.BOMBLET_ZETA.get(), RenderBombletZeta::new);
        event.registerEntityRenderer(ModEntities.BOXCAR.get(), RenderBoxcar::new);
        event.registerEntityRenderer(ModEntities.BUILDING.get(), RenderBoxcar::new);
        event.registerEntityRenderer(ModEntities.TORPEDO.get(), RenderBoxcar::new);
        event.registerEntityRenderer(ModEntities.PINK_CLOUD_FX.get(),
                context -> new MultiCloudRenderer(context, "pc"));
        event.registerEntityRenderer(ModEntities.CHLORINE_FX.get(),
                context -> new MultiCloudRenderer(context, "chlorine"));
        event.registerEntityRenderer(ModEntities.CLOUD_FX.get(),
                context -> new MultiCloudRenderer(context, "cloud"));
        event.registerEntityRenderer(ModEntities.ORANGE_FX.get(),
                context -> new MultiCloudRenderer(context, "orange"));

        event.registerEntityRenderer(ModEntities.EMP_BLAST.get(), RenderEMPBlast::new);

        event.registerEntityRenderer(ModEntities.FBI.get(), RenderFBI::new);
        event.registerEntityRenderer(ModEntities.FBI_DRONE.get(), RenderFBIDrone::new);
        event.registerEntityRenderer(ModEntities.UFO.get(), RenderUFO::new);
        event.registerEntityRenderer(ModEntities.MASKMAN.get(), RenderMaskMan::new);
        event.registerEntityRenderer(ModEntities.METEOR.get(), RenderMeteor::new);
        event.registerEntityRenderer(ModEntities.CYBER_CRAB.get(), RenderCyberCrab::new);
        event.registerEntityRenderer(ModEntities.TESLA_CRAB.get(), RenderTeslaCrab::new);
        event.registerEntityRenderer(ModEntities.TAINT_CRAB.get(), RenderTeslaCrab::new);
        event.registerEntityRenderer(ModEntities.GHOST.get(), RenderGhost::new);
        event.registerEntityRenderer(ModEntities.RADBEAST.get(), RenderRADBeast::new);

        event.registerEntityRenderer(ModEntities.CREEPER_NUCLEAR.get(),
                (context) -> new RenderCreeperUniversal<EntityCreeperNuclear>(
                        context,
                        "textures/entity/creeper.png",
                        "textures/entity/creeper_armor.png"
                ).setSwellMod(5.0F)
        );

        event.registerEntityRenderer(ModEntities.CREEPER_TAINTED.get(),
                (context) -> new RenderCreeperUniversal<>(
                        context,
                        "textures/entity/creeper_tainted.png",
                        "textures/entity/creeper_armor_taint.png"
                )
        );

        event.registerEntityRenderer(ModEntities.CREEPER_PHOSGENE.get(),
                (context) -> new RenderCreeperUniversal<>(
                        context,
                        "textures/entity/creeper_phosgene.png",
                        "textures/entity/creeper/creeper_armor.png"
                )
        );

        event.registerEntityRenderer(ModEntities.CREEPER_VOLATILE.get(),
                (context) -> new RenderCreeperUniversal<>(
                        context,
                        "textures/entity/creeper_volatile.png",
                        "textures/entity/creeper/creeper_armor.png"
                )
        );

        event.registerEntityRenderer(ModEntities.CREEPER_GOLD.get(),
                (context) -> new RenderCreeperUniversal<>(
                        context,
                        "textures/entity/creeper_gold.png",
                        "textures/entity/creeper/creeper_armor.png"
                )
        );



        event.registerEntityRenderer(ModEntities.GLYPHID.get(),
                context -> new RenderGlyphidUniversal(context, 1.0F));
        event.registerEntityRenderer(ModEntities.GLYPHID_DIGGER.get(),
                context -> new RenderGlyphidUniversal(context, 1.3F));
        event.registerEntityRenderer(ModEntities.GLYPHID_NUCLEAR.get(),
                context -> new RenderGlyphidUniversal(context, 2.0F));
        event.registerEntityRenderer(ModEntities.GLYPHID_SCOUT.get(),
                context -> new RenderGlyphidUniversal(context, 0.75F));
        event.registerEntityRenderer(ModEntities.GLYPHID_BRAWLER.get(),
                context -> new RenderGlyphidUniversal(context, 1.25F));
        event.registerEntityRenderer(ModEntities.GLYPHID_BOMBARDIER.get(),
                context -> new RenderGlyphidUniversal(context, 1.0F));
        event.registerEntityRenderer(ModEntities.GLYPHID_BLASTER.get(),
                context -> new RenderGlyphidUniversal(context, 1.25F));
        event.registerEntityRenderer(ModEntities.GLYPHID_BEHEMOTH.get(),
                context -> new RenderGlyphidUniversal(context, 1.5F));
        event.registerEntityRenderer(ModEntities.GLYPHID_BRENDA.get(),
                context -> new RenderGlyphidUniversal(context, 1.5F));

        event.registerEntityRenderer(ModEntities.ACID_BOMB.get(), RenderAcidBomb::new);
        event.registerEntityRenderer(ModEntities.CHEMICAL.get(), RenderChemical::new);
        event.registerEntityRenderer(ModEntities.DUCK.get(), RenderDuck::new);
        event.registerEntityRenderer(ModEntities.QUACKOS.get(), RenderQuackos::new);
        event.registerEntityRenderer(ModEntities.PIGEON.get(), RenderPigeon::new);
        event.registerEntityRenderer(ModEntities.PLASTIC_BAG.get(), RenderPlasticBag::new);

        event.registerEntityRenderer(ModEntities.TNT_PRIMED_BASE.get(), RenderTNTPrimedBase::new);

        event.registerEntityRenderer(ModEntities.NUKE_TOREX.get(), RenderNukeTorex::new);


        event.registerEntityRenderer(ModEntities.FALLOUT_RAIN.get(), RenderFallout::new);
        event.registerEntityRenderer(ModEntities.COG.get(), RenderCog::new);
        event.registerEntityRenderer(ModEntities.CUSTOM_SKELETON.get(), CustomSkeletonRenderer::new);
        event.registerEntityRenderer(ModEntities.TURRET_ORDNANCE.get(), com.hbm.render.entity.projectile.RenderTurretOrdnance::new);
        event.registerEntityRenderer(ModEntities.COIN.get(), RenderCoin::new);

        event.registerEntityRenderer(ModEntities.C130.get(), RenderC130::new);
        event.registerEntityRenderer(ModEntities.PARACHUTE_CRATE.get(), RenderParachuteCrate::new);

        event.registerEntityRenderer(ModEntities.FALLING_BLOCK_NT.get(), RenderFallingBlockNT::new);

        event.registerEntityRenderer(ModEntities.GRENADE_UNIVERSAL.get(),
                net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.GRENADE_GENERIC.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_GENERIC.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_STRONG.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_STRONG.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_FRAG.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_FRAG.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_FIRE.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_FIRE.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_CLUSTER.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_CLUSTER.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_ELECTRIC.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_ELECTRIC.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_POISON.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_POISON.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_GAS.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_GAS.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_SCHRABIDIUM.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_SCHRABIDIUM.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_NUKE.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_NUKE.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_NUCLEAR.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_NUCLEAR.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_PULSE.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_PULSE.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_PLASMA.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_PLASMA.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_TAU.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_TAU.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_LEMON.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_LEMON.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_ZOMG.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_ZOMG.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_SHRAPNEL.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_SHRAPNEL.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_BLACK_HOLE.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_BLACK_HOLE.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_GASCAN.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_GASCAN.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_CLOUD.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_CLOUD.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_PC.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_PINK_CLOUD.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_SMART.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_SMART.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_MIRV.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_MIRV.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_BREACH.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_BREACH.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_BURST.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_BURST.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_GENERIC.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_GENERIC.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_HE.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_HE.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_BOUNCY.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_BOUNCY.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_STICKY.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_STICKY.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_IMPACT.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_IMPACT.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_INCENDIARY.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_INCENDIARY.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_TOXIC.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_TOXIC.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_CONCUSSION.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_CONCUSSION.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_BRIMSTONE.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_BRIMSTONE.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_MYSTERY.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_MYSTERY.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_SPARK.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_SPARK.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_HOPWIRE.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_HOPWIRE.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_IF_NULL.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_IF_NULL.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.WASTE_PEARL.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.NUCLEAR_WASTE_PEARL.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_DYNAMITE.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.STICK_DYNAMITE.get()), 1.0F));
        event.registerEntityRenderer(ModEntities.GRENADE_KYIV.get(),
                (context) -> new RenderGrenadeItem<>(context, new ItemStack(ModItems.GRENADE_KYIV.get()), 1.0F));

        event.registerEntityRenderer(ModEntities.GRENADE_FLARE.get(), RenderFlare::new);
        event.registerEntityRenderer(ModEntities.GRENADE_MK2.get(), RenderGrenade::new);
        event.registerEntityRenderer(ModEntities.GRENADE_ASCHRAB.get(), RenderGrenade::new);
        event.registerEntityRenderer(ModEntities.BURNING_FOEQ.get(), RenderFOEQ::new);
        event.registerEntityRenderer(ModEntities.TOM.get(), RenderTom::new);
        event.registerEntityRenderer(ModEntities.CLOUD_TOM.get(), RenderCloudTom::new);
        event.registerEntityRenderer(ModEntities.MINER_ROCKET.get(), RenderMinerRocket::new);
        event.registerEntityRenderer(ModEntities.BOBMAZON.get(), RenderMinerRocket::new);
        event.registerEntityRenderer(ModEntities.BOAT_RUBBER.get(), RenderBoatRubber::new);

        event.registerEntityRenderer(ModEntities.MISSILE_TAINT.get(), RenderMissileTaint::new);
        event.registerEntityRenderer(ModEntities.MISSILE_MICRO.get(), RenderMissileTaint::new);
        event.registerEntityRenderer(ModEntities.MISSILE_BHOLE.get(), RenderMissileTaint::new);
        event.registerEntityRenderer(ModEntities.MISSILE_SCHRABIDIUM.get(), RenderMissileTaint::new);
        event.registerEntityRenderer(ModEntities.MISSILE_EMP.get(), RenderMissileTaint::new);
        event.registerEntityRenderer(ModEntities.MISSILE_TEST.get(), RenderMissileTaint::new);

        event.registerEntityRenderer(ModEntities.MISSILE_GENERIC.get(), RenderMissileGeneric::new);
        event.registerEntityRenderer(ModEntities.MISSILE_INCENDIARY.get(), RenderMissileGeneric::new);
        event.registerEntityRenderer(ModEntities.MISSILE_CLUSTER.get(), RenderMissileGeneric::new);
        event.registerEntityRenderer(ModEntities.MISSILE_BUSTER.get(), RenderMissileGeneric::new);
        event.registerEntityRenderer(ModEntities.MISSILE_DECOY.get(), RenderMissileGeneric::new);
        event.registerEntityRenderer(ModEntities.MISSILE_ANTI_BALLISTIC.get(), RenderMissileGeneric::new);
        event.registerEntityRenderer(ModEntities.MISSILE_STEALTH.get(), RenderMissileGeneric::new);

        event.registerEntityRenderer(ModEntities.MISSILE_BURST.get(), RenderMissileHuge::new);
        event.registerEntityRenderer(ModEntities.MISSILE_INFERNO.get(), RenderMissileHuge::new);
        event.registerEntityRenderer(ModEntities.MISSILE_RAIN.get(), RenderMissileHuge::new);
        event.registerEntityRenderer(ModEntities.MISSILE_DRILL.get(), RenderMissileHuge::new);

        event.registerEntityRenderer(ModEntities.MISSILE_STRONG.get(), RenderMissileStrong::new);
        event.registerEntityRenderer(ModEntities.MISSILE_INCENDIARY_STRONG.get(), RenderMissileStrong::new);
        event.registerEntityRenderer(ModEntities.MISSILE_CLUSTER_STRONG.get(), RenderMissileStrong::new);
        event.registerEntityRenderer(ModEntities.MISSILE_BUSTER_STRONG.get(), RenderMissileStrong::new);
        event.registerEntityRenderer(ModEntities.MISSILE_EMP_STRONG.get(), RenderMissileStrong::new);

        event.registerEntityRenderer(ModEntities.MISSILE_NUCLEAR.get(), RenderMissileNuclear::new);
        event.registerEntityRenderer(ModEntities.MISSILE_NUCLEAR_CLUSTER.get(), RenderMissileNuclear::new);
        event.registerEntityRenderer(ModEntities.MISSILE_VOLCANO.get(), RenderMissileNuclear::new);
        event.registerEntityRenderer(ModEntities.MISSILE_DOOMSDAY.get(), RenderMissileNuclear::new);
        event.registerEntityRenderer(ModEntities.MISSILE_DOOMSDAY_RUSTED.get(), RenderMissileNuclear::new);
        event.registerEntityRenderer(ModEntities.FLAME_PONY_PAINTING.get(), FlamePonyPaintingRenderer::new);
        event.registerEntityRenderer(ModEntities.UNDEAD_SOLDIER.get(), RenderUndeadSoldier::new);
    }

    @SubscribeEvent
    public static void registerItemRenderers(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)
                resources -> {
                    PileDeviceVisuals.clearCache();
                    com.hbm.render.block.ColoredLampTextures.clearCache();
                });

        RegistryGunRender.init();
        ModToolItems.register();
    }
}
