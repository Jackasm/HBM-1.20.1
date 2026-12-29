package com.hbm.inventory.gui;

import com.hbm.inventory.container.ModContainers;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import static com.hbm.util.RefStrings.MODID;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModScreens {

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModContainers.DFC_EMITTER.get(), GUICoreEmitter::new);
            MenuScreens.register(ModContainers.ANNIHILATOR.get(), GUIAnnihilator::new);
            MenuScreens.register(ModContainers.AMMO_BAG.get(), GUIAmmoBag::new);
            MenuScreens.register(ModContainers.CONTAINMENT_BOX.get(), GUIContainmentBox::new);
            MenuScreens.register(ModContainers.CASING_BAG.get(), GUICasingBag::new);
            MenuScreens.register(ModContainers.FIELD_HARVESTER.get(), GUIFieldHarvester::new);
            MenuScreens.register(ModContainers.CRANE_UNBOXER.get(), GUICraneUnboxer::new);
            MenuScreens.register(ModContainers.RADAR_NT.get(), GUIMachineRadarNTSlots::new);
        MenuScreens.register(ModContainers.MACHINE_TURBOFAN.get(), GUIMachineTurbofan::new);
        MenuScreens.register(ModContainers.MACHINE_STRAND_CASTER.get(), GUIMachineStrandCaster::new);

        MenuScreens.register(ModContainers.MACHINE_RADGEN.get(), GUIMachineRadGen::new);

        MenuScreens.register(ModContainers.MACHINE_FORCEFIELD.get(), GUIForceField::new);
        MenuScreens.register(ModContainers.MACHINE_LARGE_TURBINE.get(), com.hbm.inventory.gui.GUIMachineLargeTurbine::new);
        MenuScreens.register(ModContainers.DRONE_CRATE.get(), GUIDroneCrate::new);
        MenuScreens.register(ModContainers.MACHINE_STORAGE_DRUM.get(), GUIStorageDrum::new);
        MenuScreens.register(ModContainers.MACHINE_WASTE_DRUM.get(), GUIWasteDrum::new);
        MenuScreens.register(ModContainers.PWR_PRINTER.get(), com.hbm.inventory.gui.GUIPWRPrinter::new);
        MenuScreens.register(ModContainers.PWR.get(), com.hbm.inventory.gui.GUIPWR::new);
        MenuScreens.register(ModContainers.MACHINE_TURBINEGAS.get(), com.hbm.inventory.gui.GUIMachineTurbineGas::new);
        MenuScreens.register(ModContainers.MACHINE_INDUSTRIAL_TURBINE.get(), com.hbm.inventory.gui.GUIMachineIndustrialTurbine::new);
            MenuScreens.register(ModContainers.CRANE_BOXER.get(), GUICraneBoxer::new);
            MenuScreens.register(ModContainers.CRANE_ROUTER.get(), GUICraneRouter::new);
            MenuScreens.register(ModContainers.CRANE_GRABBER.get(), GUICraneGrabber::new);
            MenuScreens.register(ModContainers.CRANE_EXTRACTOR.get(), GUICraneExtractor::new);
            MenuScreens.register(ModContainers.CRANE_INSERTER.get(), GUICraneInserter::new);
            MenuScreens.register(ModContainers.ASSEMBLY_MACHINE.get(), GUIMachineAssemblyMachine::new);

            MenuScreens.register(ModContainers.ASSEMBLY_FACTORY.get(), GUIMachineAssemblyFactory::new);

            MenuScreens.register(ModContainers.CHEMICAL_FACTORY.get(), GUIMachineChemicalFactory::new);
            MenuScreens.register(ModContainers.CHEMICAL_PLANT.get(), GUIMachineChemicalPlant::new);
            MenuScreens.register(ModContainers.ANVIL.get(), GUIAnvil::new);
            MenuScreens.register(ModContainers.MACHINE_CYCLOTRON.get(), GUIMachineCyclotron::new);
            MenuScreens.register(ModContainers.FUSION_PLASMA_FORGE.get(), GUIFusionPlasmaForge::new);
            MenuScreens.register(ModContainers.FUSION_BREEDER.get(), GUIFusionBreeder::new);
            MenuScreens.register(ModContainers.FUSION_KLYSTRON.get(), GUIFusionKlystron::new);
            MenuScreens.register(ModContainers.FUSION_TORUS.get(), GUIFusionTorus::new);
            MenuScreens.register(ModContainers.PARTICLE_ACCELERATOR.get(), GUIParticleAccelerator::new);
            MenuScreens.register(ModContainers.MACHINE_EPRESS.get(), GUIMachineEPress::new);
            MenuScreens.register(ModContainers.MACHINE_PRESS.get(), GUIMachinePress::new);
            MenuScreens.register(ModContainers.BLAST_FURNACE.get(), GUIBlastFurnace::new);
            MenuScreens.register(ModContainers.WATZ.get(), GUIWatz::new);
            MenuScreens.register(ModContainers.ZIRNOX.get(), GUIZirnox::new);
            MenuScreens.register(ModContainers.BARREL.get(), GUIBarrel::new);
            MenuScreens.register(ModContainers.FILING_CABINET.get(), GUIFileCabinet::new);
            MenuScreens.register(ModContainers.RADIOREC.get(), GUIRadioRec::new);
            MenuScreens.register(ModContainers.MACHINE_FLUID_TANK.get(), GUIMachineFluidTank::new);
            MenuScreens.register(ModContainers.ASH_PIT.get(), GUIAshpit::new);
            MenuScreens.register(ModContainers.FIREBOX.get(), GUIFirebox::new);
            MenuScreens.register(ModContainers.OILBURNER.get(), GUIOilburner::new);
            MenuScreens.register(ModContainers.HEATER_HEATEX.get(), GUIHeaterHeatex::new);
            MenuScreens.register(ModContainers.ROCK_MILL.get(), GUIRockMill::new);
            MenuScreens.register(ModContainers.FURNACE_STEEL.get(), GUIFurnaceSteel::new);
            MenuScreens.register(ModContainers.FURNACE_IRON.get(), GUIFurnaceIron::new);
            MenuScreens.register(ModContainers.FURNACE_COMBINATION.get(), GUIFurnaceCombination::new);
            MenuScreens.register(ModContainers.NUKE_CUSTOM.get(), GUINukeCustom::new);
            MenuScreens.register(ModContainers.ARMOR_TABLE.get(), GUIArmorTable::new);
            MenuScreens.register(ModContainers.CARGO_CONTAINER.get(), CargoContainerGUI::new);
            MenuScreens.register(ModContainers.GAS_CENTRIFUGE.get(), GUIMachineGasCent::new);
            MenuScreens.register(ModContainers.MACHINE_DIESEL.get(), GUIMachineDiesel::new);
            MenuScreens.register(ModContainers.MACHINE_FLARE.get(), GUIMachineGasFlare::new);
            MenuScreens.register(ModContainers.MACHINE_WOOD_BURNER.get(), GUIWoodBurner::new);
            MenuScreens.register(ModContainers.MACHINE_COMBUSTION_ENGINE.get(), GUICombustionEngine::new);
            MenuScreens.register(ModContainers.MACHINE_COKER.get(), GUIMachineCoker::new);
            MenuScreens.register(ModContainers.MACHINE_LIQUEFACTOR.get(), GUILiquefactor::new);
            MenuScreens.register(ModContainers.MACHINE_MIXER.get(), GUIMixer::new);
            MenuScreens.register(ModContainers.MACHINE_SOLIDIFIER.get(), GUISolidifier::new);
            MenuScreens.register(ModContainers.CENTRIFUGE.get(), GUIMachineCentrifuge::new);
            MenuScreens.register(ModContainers.MACHINE_PUREX.get(), GUIMachinePUREX::new);
            MenuScreens.register(ModContainers.MACHINE_RADIOLYSIS.get(), GUIRadiolysis::new);
            MenuScreens.register(ModContainers.MACHINE_SUPERCOMPUTER.get(), GUIMachineSuperComputer::new);
            MenuScreens.register(ModContainers.MACHINE_PRECASS.get(), GUIMachinePrecAss::new);
            MenuScreens.register(ModContainers.MACHINE_EXCAVATOR.get(), GUIMachineExcavator::new);
            MenuScreens.register(ModContainers.MACHINE_ARC_FURNACE.get(), GUIMachineArcFurnaceLarge::new);
            MenuScreens.register(ModContainers.ELECTROLYSER_FLUID.get(), GUIElectrolyserFluid::new);
            MenuScreens.register(ModContainers.ELECTROLYSER_METAL.get(), GUIElectrolyserMetal::new);
            MenuScreens.register(ModContainers.PYRO_OVEN.get(), GUIPyroOven::new);
            MenuScreens.register(ModContainers.COMPRESSOR.get(), GUIMachineCompressor::new);
            MenuScreens.register(ModContainers.OIL_WELL.get(), GUIMachineOilWell::new);
            MenuScreens.register(ModContainers.REFINERY.get(), GUIMachineRefinery::new);
            MenuScreens.register(ModContainers.VACUUM_DISTILL.get(), GUIMachineVacuumDistill::new);
            MenuScreens.register(ModContainers.HYDROTREATER.get(), GUIMachineHydrotreater::new);
            MenuScreens.register(ModContainers.CATALYTIC_REFORMER.get(), GUIMachineCatalyticReformer::new);
            MenuScreens.register(ModContainers.ROTARY_FURNACE.get(), GUIMachineRotaryFurnace::new);
            MenuScreens.register(ModContainers.CRUCIBLE.get(), GUICrucible::new);
            MenuScreens.register(ModContainers.MACHINE_SOLDERING_STATION.get(), GUIMachineSolderingStation::new);
            MenuScreens.register(ModContainers.MACHINE_ARC_WELDER.get(), GUIMachineArcWelder::new);
            MenuScreens.register(ModContainers.WEAPON_TABLE.get(), GUIWeaponTable::new);
            MenuScreens.register(ModContainers.NUKE_N2.get(), GUINukeN2::new);
            MenuScreens.register(ModContainers.MACHINE_SHREDDER.get(), GUIMachineShredder::new);
            MenuScreens.register(ModContainers.CRATE_IRON.get(), GUICrateIron::new);
            MenuScreens.register(ModContainers.CRATE_STEEL.get(), GUICrateSteel::new);
            MenuScreens.register(ModContainers.RBMK_FUEL_INVENTORY.get(), GUIRBMKFuelInventory::new);
            MenuScreens.register(ModContainers.RBMK_CONTROL.get(), GUIRBMKControl::new);
            MenuScreens.register(ModContainers.RBMK_HEATER.get(), GUIRBMKHeater::new);
            MenuScreens.register(ModContainers.RBMK_OUTGASSER.get(), GUIRBMKOutgasser::new);
            MenuScreens.register(ModContainers.CRATE_DESH.get(), GUICrateDesh::new);
            MenuScreens.register(ModContainers.CRATE_TEMPLATE.get(), GUICrateTemplate::new);
            MenuScreens.register(ModContainers.CRATE_TUNGSTEN.get(), GUICrateTungsten::new);
            MenuScreens.register(ModContainers.SAFE.get(), GUISafe::new);
            MenuScreens.register(ModContainers.TURRET_SENTRY.get(), GUITurretSentry::new);
            MenuScreens.register(ModContainers.TURRET_HOWARD.get(), GUITurretHoward::new);
            MenuScreens.register(ModContainers.CRYSTALLIZER.get(), GUICrystallizer::new);
            MenuScreens.register(ModContainers.ORE_SLOPPER.get(), GUIOreSlopper::new);
            MenuScreens.register(ModContainers.SAT_DOCK.get(), GUISatDock::new);
            MenuScreens.register(ModContainers.LAUNCH_PAD_LARGE.get(), GUILaunchPadLarge::new);
            MenuScreens.register(ModContainers.TOOLBOX.get(), GUIToolBox::new);
            MenuScreens.register(ModContainers.REBAR_PLACER.get(), GUIRebarPlacer::new);
            MenuScreens.register(ModContainers.BOOK.get(), GUIBook::new);
            MenuScreens.register(ModContainers.BOOK_LORE.get(), GUIBookLore::new);
            MenuScreens.register(ModContainers.COMPACT_LAUNCHER.get(), GUIMachineCompactLauncher::new);
            MenuScreens.register(ModContainers.LAUNCH_TABLE.get(), GUIMachineLaunchTable::new);
            MenuScreens.register(ModContainers.LAUNCH_PAD_RUSTED.get(), GUILaunchPadRusted::new);
            MenuScreens.register(ModContainers.MISSILE_ASSEMBLY.get(), GUIMissileAssembly::new);
            MenuScreens.register(ModContainers.FURNACE_BRICK.get(), GUIFurnaceBrick::new);

            MenuScreens.register(ModContainers.BOMB_MULTI.get(), GUIBombMulti::new);

            MenuScreens.register(ModContainers.TAPE_DRIVE.get(), GUITapeDrive::new);

            MenuScreens.register(ModContainers.SATLINKER.get(), GUISatLinker::new);

            MenuScreens.register(ModContainers.SIREN.get(), GUISiren::new);

            MenuScreens.register(ModContainers.AUTOCRAFTER.get(), GUIAutocrafter::new);
            MenuScreens.register(ModContainers.MASS_STORAGE.get(), GUIMassStorage::new);
            MenuScreens.register(ModContainers.FLOW_CONTROL_PUMP.get(), GUIFlowControlPump::new);
            MenuScreens.register(ModContainers.NETWORK_SEPARATOR.get(), GUINetworkSeparator::new);
            MenuScreens.register(ModContainers.REDD_BATTERY.get(), GUIBatteryREDD::new);
            MenuScreens.register(ModContainers.BATTERY_SOCKET.get(), GUIBatterySocket::new);
            MenuScreens.register(ModContainers.MACHINE_AMMO_PRESS.get(), GUIMachineAmmoPress::new);
            MenuScreens.register(ModContainers.FUNNEL.get(), GUIFunnel::new);
            MenuScreens.register(ModContainers.ELECTRIC_FURNACE.get(), GUIMachineElectricFurnace::new);
            MenuScreens.register(ModContainers.GUIDE_BOOK.get(), GUIScreenGuide::new);
            MenuScreens.register(ModContainers.DESIGNATOR.get(), GUIScreenDesignator::new);
            MenuScreens.register(ModContainers.FLUID_IDENTIFIER.get(), GUIFluidIdentifier::new);
            MenuScreens.register(ModContainers.CATALOG.get(), GUIScreenBobmazon::new);
            MenuScreens.register(ModContainers.CLAY_TABLET.get(), GUIScreenClayTablet::new);
            MenuScreens.register(ModContainers.BOBBLEHEAD.get(), GUIScreenBobble::new);
            MenuScreens.register(ModContainers.MICROWAVE.get(), GUIMicrowave::new);
            MenuScreens.register(ModContainers.MACHINE_RTG.get(), GUIMachineRTG::new);
            MenuScreens.register(ModContainers.RADIO_TELEX.get(), GUIScreenRadioTelex::new);
            MenuScreens.register(ModContainers.SOYUZ_CAPSULE.get(), GUISoyuzCapsule::new);
            MenuScreens.register(ModContainers.MACHINE_KEY_FORGE.get(), GUIMachineKeyForge::new);
            MenuScreens.register(ModContainers.NUKE_MAN.get(), GUINukeMan::new);
            MenuScreens.register(ModContainers.NUKE_FLEIJA.get(), GUINukeFleija::new);
            MenuScreens.register(ModContainers.NUKE_FSTBMB.get(), GUINukeFstbmb::new);
            MenuScreens.register(ModContainers.NUKE_PROTOTYPE.get(), GUINukePrototype::new);
            MenuScreens.register(ModContainers.NUKE_SOLINIUM.get(), GUINukeSolinium::new);
            MenuScreens.register(ModContainers.NUKE_BOY.get(), GUINukeBoy::new);
            MenuScreens.register(ModContainers.NUKE_MIKE.get(), GUINukeMike::new);
            MenuScreens.register(ModContainers.NUKE_TSAR.get(), GUINukeTsar::new);
            MenuScreens.register(ModContainers.NUKE_GADGET.get(), GUINukeGadget::new);

            MenuScreens.register(ModContainers.RADIO_TORCH.get(), RadioTorchScreenBase::createRadioTorchScreen);
            MenuScreens.register(ModContainers.RADIO_TORCH_COUNTER.get(), RadioTorchCounterScreen::new);
            MenuScreens.register(ModContainers.PNEUMATIC_TUBE.get(), GUIPneumoTube::new);
            MenuScreens.register(ModContainers.PNEUMATIC_STORAGE.get(), GUIPneumoStorage::new);
            MenuScreens.register(ModContainers.PNEUMATIC_DEVICE.get(), GUIPneumoDevice::new);
            MenuScreens.register(ModContainers.PNEUMATIC_ACCESS.get(), GUIPneumoStorageAccess::new);



        });
    }
}
