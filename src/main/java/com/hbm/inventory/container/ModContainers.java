package com.hbm.inventory.container;

import com.hbm.items.tool.ItemRebarPlacer;
import com.hbm.tileentity.bomb.*;
import com.hbm.tileentity.deco.TileEntityBobble;
import com.hbm.tileentity.machine.*;
import com.hbm.tileentity.machine.oil.TileEntityMachinePyroOven;
import com.hbm.tileentity.network.TileEntityRadioTelex;
import com.hbm.tileentity.network.TileEntityRadioTorchBase;
import com.hbm.tileentity.storage.*;
import com.hbm.tileentity.turret.TileEntityTurretHoward;
import com.hbm.tileentity.turret.TileEntityTurretSentry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.hbm.util.RefStrings.MODID;

public class ModContainers {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MODID);

    public static final RegistryObject<MenuType<ContainerAnnihilator>> ANNIHILATOR =
            MENUS.register("annihilator", () -> IForgeMenuType.create((id, inventory, data) -> {
                var entity = inventory.player.level().getBlockEntity(data.readBlockPos());
                return entity instanceof com.hbm.tileentity.machine.TileEntityAnnihilator machine
                        ? new ContainerAnnihilator(id, inventory, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerAmmoBag>> AMMO_BAG = MENUS.register("ammo_bag",
            () -> IForgeMenuType.create((id, inv, data) -> new ContainerAmmoBag(id, inv, ItemStack.EMPTY, data.readVarInt())));

    public static final RegistryObject<MenuType<ContainerContainmentBox>> CONTAINMENT_BOX = MENUS.register("containment_box",
            () -> IForgeMenuType.create((id, inv, data) -> new ContainerContainmentBox(id, inv, ItemStack.EMPTY, data.readVarInt())));

    public static final RegistryObject<MenuType<ContainerCasingBag>> CASING_BAG = MENUS.register("casing_bag",
            () -> IForgeMenuType.create((id, inv, data) -> new ContainerCasingBag(id, inv, ItemStack.EMPTY, data.readVarInt())));

    public static final RegistryObject<MenuType<ContainerFieldHarvester>> FIELD_HARVESTER = MENUS.register("field_harvester",
            () -> IForgeMenuType.create((id, inv, data) -> new ContainerFieldHarvester(id, inv,
                    (TileEntityFieldHarvester) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final RegistryObject<MenuType<ContainerMachinePrecAss>> MACHINE_PRECASS = MENUS.register("machine_precass",
            () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.TileEntityMachinePrecAss precass
                        ? new ContainerMachinePrecAss(id, inv, precass) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMachinePUREX>> MACHINE_PUREX = MENUS.register("machine_purex",
            () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof TileEntityMachinePUREX purex ? new ContainerMachinePUREX(id, inv, purex) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineSuperComputer>> MACHINE_SUPERCOMPUTER = MENUS.register("machine_supercomputer",
            () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof TileEntityMachineSuperComputer computer ? new ContainerMachineSuperComputer(id, inv, computer) : null;
            }));



    public static final RegistryObject<MenuType<ContainerCraneUnboxer>> CRANE_UNBOXER = MENUS.register("crane_unboxer",
            () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.network.TileEntityCraneUnboxer unboxer
                        ? new ContainerCraneUnboxer(id, inv, unboxer) : null;
            }));

    public static final RegistryObject<MenuType<ContainerCraneBoxer>> CRANE_BOXER = MENUS.register("crane_boxer",
            () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.network.TileEntityCraneBoxer boxer
                        ? new ContainerCraneBoxer(id, inv, boxer) : null;
            }));

    public static final RegistryObject<MenuType<ContainerCraneRouter>> CRANE_ROUTER = MENUS.register("crane_router",
            () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.network.TileEntityCraneRouter router
                        ? new ContainerCraneRouter(id, inv, router) : null;
            }));

    public static final RegistryObject<MenuType<ContainerCraneInserter>> CRANE_INSERTER = MENUS.register("crane_inserter",
            () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.network.TileEntityCraneInserter inserter
                        ? new ContainerCraneInserter(id, inv, inserter) : null;
            }));

    public static final RegistryObject<MenuType<ContainerCraneExtractor>> CRANE_EXTRACTOR = MENUS.register("crane_extractor",
            () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.network.TileEntityCraneExtractor extractor
                        ? new ContainerCraneExtractor(id, inv, extractor) : null;
            }));

    public static final RegistryObject<MenuType<ContainerCraneGrabber>> CRANE_GRABBER = MENUS.register("crane_grabber",
            () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.network.TileEntityCraneGrabber grabber
                        ? new ContainerCraneGrabber(id, inv, grabber) : null;
            }));

    public static final RegistryObject<MenuType<ContainerPyroOven>> PYRO_OVEN = MENUS.register("pyro_oven",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof TileEntityMachinePyroOven pyro
                        ? new ContainerPyroOven(windowId, inv, pyro) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineAssemblyMachine>> ASSEMBLY_MACHINE = MENUS.register("assembly_machine",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof TileEntityMachineAssemblyMachine machine
                        ? new ContainerMachineAssemblyMachine(windowId, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineAssemblyFactory>> ASSEMBLY_FACTORY = MENUS.register("assembly_factory",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());

                return be instanceof TileEntityMachineAssemblyFactory machine
                        ? new ContainerMachineAssemblyFactory(windowId, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineChemicalFactory>> CHEMICAL_FACTORY = MENUS.register("chemical_factory",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());

                return be instanceof com.hbm.tileentity.machine.TileEntityMachineChemicalFactory machine
                        ? new ContainerMachineChemicalFactory(windowId, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineChemicalPlant>> CHEMICAL_PLANT = MENUS.register("chemical_plant",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                BlockEntity be = inv.player.level().getBlockEntity(pos);
                return be instanceof TileEntityMachineChemicalPlant machine
                        ? new ContainerMachineChemicalPlant(windowId, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerRadiobox>> RADIOBOX = MENUS.register("radiobox",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityRadiobox radiobox) {
                    return new ContainerRadiobox(windowId, inv, radiobox);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerAnvil>> ANVIL = MENUS.register("anvil",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                    int tier = data.readInt();
                return new ContainerAnvil(windowId, inv, tier);
            })
    );

    public static final RegistryObject<MenuType<ContainerFusionPlasmaForge>> FUSION_PLASMA_FORGE =
            MENUS.register("fusion_plasma_forge", () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge machine
                        ? new ContainerFusionPlasmaForge(id, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerFusionBreeder>> FUSION_BREEDER =
            MENUS.register("fusion_breeder", () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.fusion.TileEntityFusionBreeder machine
                        ? new ContainerFusionBreeder(id, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerFusionKlystron>> FUSION_KLYSTRON =
            MENUS.register("fusion_klystron", () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron machine
                        ? new ContainerFusionKlystron(id, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerFusionTorus>> FUSION_TORUS =
            MENUS.register("fusion_torus", () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.fusion.TileEntityFusionTorus torus
                        ? new ContainerFusionTorus(id, inv, torus) : null;
            }));

    public static final RegistryObject<MenuType<ContainerParticleAccelerator>> PARTICLE_ACCELERATOR =
            MENUS.register("particle_accelerator", () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.albion.TileEntityCooledBase machine
                        ? new ContainerParticleAccelerator(id, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineCyclotron>> MACHINE_CYCLOTRON = MENUS.register("machine_cyclotron",
            () -> IForgeMenuType.create((id, inv, data) -> {
                BlockEntity be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof TileEntityMachineCyclotron cyclotron
                        ? new ContainerMachineCyclotron(id, inv, cyclotron) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineEPress>> MACHINE_EPRESS = MENUS.register("machine_epress",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var blockEntity = inv.player.level().getBlockEntity(pos);
                return blockEntity instanceof TileEntityMachineEPress press
                        ? new ContainerMachineEPress(windowId, inv, press) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineTurbofan>> MACHINE_TURBOFAN = MENUS.register("machine_turbofan",
            () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerMachineTurbofan(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerMachineStrandCaster>> MACHINE_STRAND_CASTER = MENUS.register("machine_strand_caster",
            () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerMachineStrandCaster(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerMachineRadGen>> MACHINE_RADGEN = MENUS.register("machine_radgen",
            () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerMachineRadGen(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerForceField>> MACHINE_FORCEFIELD = MENUS.register("machine_forcefield",
            () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerForceField(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerMachineLargeTurbine>> MACHINE_LARGE_TURBINE = MENUS.register("machine_large_turbine",
            () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerMachineLargeTurbine(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerDroneCrate>> DRONE_CRATE = MENUS.register("drone_crate",
            () -> IForgeMenuType.create((id, inv, data) -> new ContainerDroneCrate(id, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerStorageDrum>> MACHINE_STORAGE_DRUM = MENUS.register("machine_storage_drum",
            () -> IForgeMenuType.create((id, inv, data) -> new ContainerStorageDrum(id, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerWasteDrum>> MACHINE_WASTE_DRUM = MENUS.register("machine_waste_drum",
            () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerWasteDrum(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerPWRPrinter>> PWR_PRINTER = MENUS.register("pwr_printer",
            () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerPWRPrinter(windowId, inv, PWRPrintData.read(data))));

    public static final RegistryObject<MenuType<ContainerPWR>> PWR = MENUS.register("pwr",
            () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerPWR(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerMachineTurbineGas>> MACHINE_TURBINEGAS = MENUS.register("machine_turbinegas",
            () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerMachineTurbineGas(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerMachineIndustrialTurbine>> MACHINE_INDUSTRIAL_TURBINE = MENUS.register("machine_industrial_turbine",
            () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerMachineIndustrialTurbine(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<ContainerMachinePress>> MACHINE_PRESS = MENUS.register("machine_press",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityMachinePress press) {
                    return new ContainerMachinePress(windowId, inv, press);
                }
                return null;
            })
    );

    public static final RegistryObject<MenuType<ContainerBarrel>> BARREL = MENUS.register("barrel",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityBarrel barrel) {
                    return new ContainerBarrel(windowId, inv, barrel);
                }
                return null;
            })
    );

    public static final RegistryObject<MenuType<ContainerZirnox>> ZIRNOX = MENUS.register("zirnox",
            () -> IForgeMenuType.create((id, inv, data) -> {
                var tile = inv.player.level().getBlockEntity(data.readBlockPos());
                return tile instanceof TileEntityZirnox reactor ? new ContainerZirnox(id, inv, reactor) : null;
            }));

    public static final RegistryObject<MenuType<ContainerWatz>> WATZ = MENUS.register("watz",
            () -> IForgeMenuType.create((id, inv, data) -> {
                var tile = inv.player.level().getBlockEntity(data.readBlockPos());
                return tile instanceof TileEntityWatz watz ? new ContainerWatz(id, inv, watz) : null;
            }));

    public static final RegistryObject<MenuType<ContainerBlastFurnace>> BLAST_FURNACE = MENUS.register("blast_furnace",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityBlastFurnace blastFurnace) {
                    return new ContainerBlastFurnace(windowId, inv, blastFurnace);
                }
                return null;
            })
    );

    public static final RegistryObject<MenuType<ContainerFileCabinet>> FILING_CABINET =
            MENUS.register("filing_cabinet", () ->
                    IForgeMenuType.create((windowId, inv, data) -> {
                        if (data == null) {
                            return null;
                        }
                        BlockPos pos = data.readBlockPos();
                        return new ContainerFileCabinet(windowId, inv, pos);
                    }));

    public static final RegistryObject<MenuType<ContainerRadioRec>> RADIOREC =
            MENUS.register("radio_rec",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        var pos = data.readBlockPos();
                        var level = inv.player.level();
                        var te = level.getBlockEntity(pos);
                        if (te instanceof TileEntityRadioRec radio) {
                            return new ContainerRadioRec(windowId, inv, radio);
                        }
                        return null;
                    }));

    public static final RegistryObject<MenuType<ContainerMachineFluidTank>> MACHINE_FLUID_TANK =
            MENUS.register("machine_fluid_tank",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        var level = inv.player.level();
                        var blockEntity = level.getBlockEntity(pos);
                        if (blockEntity instanceof TileEntityMachineFluidTank tank) {
                            return new ContainerMachineFluidTank(windowId, inv, tank);
                        }
                        return null;
                    }));

    public static final RegistryObject<MenuType<ContainerAshpit>> ASH_PIT =
            MENUS.register("ash_pit", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityAshpit ashpit) {
                    return new ContainerAshpit(windowId, inv, ashpit);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerFirebox>> FIREBOX =
            MENUS.register("firebox", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityFireboxBase firebox) {
                    return new ContainerFirebox(windowId, inv, firebox);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerHeaterHeatex>> HEATER_HEATEX =
            MENUS.register("heater_heatex", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityHeaterHeatex heater) {
                    return new ContainerHeaterHeatex(windowId, inv, heater);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerRockMill>> ROCK_MILL =
            MENUS.register("rockmill", () -> IForgeMenuType.create((id, inventory, data) -> {
                var blockEntity = inventory.player.level().getBlockEntity(data.readBlockPos());
                if (blockEntity instanceof com.hbm.tileentity.machine.TileEntityRockMill mill) {
                    return new ContainerRockMill(id, inventory, mill);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerOilburner>> OILBURNER =
            MENUS.register("oilburner", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityHeaterOilburner heater) {
                    return new ContainerOilburner(windowId, inv, heater);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerFurnaceSteel>> FURNACE_STEEL =
            MENUS.register("furnace_steel", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityFurnaceSteel furnace) {
                    return new ContainerFurnaceSteel(windowId, inv, inv.player, furnace);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerFurnaceIron>> FURNACE_IRON =
            MENUS.register("furnace_iron", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityFurnaceIron furnace) {
                    return new ContainerFurnaceIron(windowId, inv, inv.player, furnace);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerFurnaceCombination>> FURNACE_COMBINATION =
            MENUS.register("furnace_combination", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityFurnaceCombination furnace) {
                    return new ContainerFurnaceCombination(windowId, inv, inv.player, furnace);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerArmorTable>> ARMOR_TABLE =
            MENUS.register("armor_table", () -> IForgeMenuType.create((windowId, inv, data) -> new ContainerArmorTable(windowId, inv)));

    public static final RegistryObject<MenuType<ContainerNukeCustom>> NUKE_CUSTOM = MENUS.register("nuke_custom",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityNukeCustom nuke) {
                    return new ContainerNukeCustom(windowId, inv, nuke);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerCargoContainer>> CARGO_CONTAINER = MENUS.register("cargo_container",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                BlockEntity tile = inv.player.level().getBlockEntity(pos);
                if (tile instanceof TileEntityCargoContainer cargoTile) {
                    return new ContainerCargoContainer(windowId, inv, cargoTile);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineGasCent>> GAS_CENTRIFUGE = MENUS.register("machine_gas_cent",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityMachineGasCent centrifuge) {
                    return new ContainerMachineGasCent(windowId, inv, centrifuge);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineDiesel>> MACHINE_DIESEL = MENUS.register("machine_diesel",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityMachineDiesel diesel) {
                    return new ContainerMachineDiesel(windowId, inv, diesel);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerCoreEmitter>> DFC_EMITTER = MENUS.register("dfc_emitter",
            () -> IForgeMenuType.create((id, inv, data) -> {
                var be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.TileEntityCoreEmitter tile ? new ContainerCoreEmitter(id, inv, tile) : null;
            }));

    public static final RegistryObject<MenuType<ContainerFEL>> MACHINE_FEL = MENUS.register("machine_fel",
            () -> IForgeMenuType.create((id, inv, data) -> {
                var be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.TileEntityFEL tile ? new ContainerFEL(id, inv, tile) : null;
            }));

    public static final RegistryObject<MenuType<ContainerSILEX>> MACHINE_SILEX = MENUS.register("machine_silex",
            () -> IForgeMenuType.create((id, inv, data) -> {
                var be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.TileEntitySILEX tile ? new ContainerSILEX(id, inv, tile) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMiningLaser>> MACHINE_MINING_LASER = MENUS.register("machine_mining_laser",
            () -> IForgeMenuType.create((id, inv, data) -> {
                var be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.TileEntityMachineMiningLaser tile ? new ContainerMiningLaser(id, inv, tile) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineExposureChamber>> MACHINE_EXPOSURE_CHAMBER = MENUS.register("machine_exposure_chamber",
            () -> IForgeMenuType.create((id, inv, data) -> {
                var be = inv.player.level().getBlockEntity(data.readBlockPos());
                return be instanceof com.hbm.tileentity.machine.TileEntityMachineExposureChamber tile ? new ContainerMachineExposureChamber(id, inv, tile) : null;
            }));

    public static final RegistryObject<MenuType<ContainerRadiolysis>> MACHINE_RADIOLYSIS = MENUS.register("machine_radiolysis",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.TileEntityMachineRadiolysis machine) {
                    return new ContainerRadiolysis(windowId, inv, machine);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineCoker>> MACHINE_COKER =
            MENUS.register("machine_coker", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.oil.TileEntityMachineCoker coker)
                    return new ContainerMachineCoker(windowId, inv, coker);
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerLiquefactor>> MACHINE_LIQUEFACTOR =
            MENUS.register("machine_liquefactor", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.oil.TileEntityMachineLiquefactor liquefactor)
                    return new ContainerLiquefactor(windowId, inv, liquefactor);
                return null;
            }));
    public static final RegistryObject<MenuType<ContainerMixer>> MACHINE_MIXER =
            MENUS.register("machine_mixer", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.TileEntityMachineMixer mixer)
                    return new ContainerMixer(windowId, inv, mixer);
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerSolidifier>> MACHINE_SOLIDIFIER =
            MENUS.register("machine_solidifier", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.oil.TileEntityMachineSolidifier solidifier)
                    return new ContainerSolidifier(windowId, inv, solidifier);
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerWoodBurner>> MACHINE_WOOD_BURNER = MENUS.register("machine_wood_burner", () -> IForgeMenuType.create((id, inv, data) -> {
        var be = inv.player.level().getBlockEntity(data.readBlockPos());
        return be instanceof com.hbm.tileentity.machine.TileEntityMachineWoodBurner burner ? new ContainerWoodBurner(id, inv, burner) : null;
    }));
    public static final RegistryObject<MenuType<ContainerCombustionEngine>> MACHINE_COMBUSTION_ENGINE = MENUS.register("machine_combustion_engine", () -> IForgeMenuType.create((id, inv, data) -> {
        var be = inv.player.level().getBlockEntity(data.readBlockPos());
        return be instanceof com.hbm.tileentity.machine.TileEntityMachineCombustionEngine engine ? new ContainerCombustionEngine(id, inv, engine) : null;
    }));
    public static final RegistryObject<MenuType<ContainerMachineGasFlare>> MACHINE_FLARE = MENUS.register("machine_flare",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.oil.TileEntityMachineGasFlare flare) {
                    return new ContainerMachineGasFlare(windowId, inv, flare);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineArcFurnaceLarge>> MACHINE_ARC_FURNACE =
            MENUS.register("machine_arc_furnace", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge furnace) {
                    return new ContainerMachineArcFurnaceLarge(windowId, inv, furnace);
                }
                return null;
            }));
    public static final RegistryObject<MenuType<com.hbm.inventory.container.ContainerElectrolyserFluid>> ELECTROLYSER_FLUID =
            MENUS.register("electrolyser_fluid", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.TileEntityElectrolyser electrolyser) {
                    return new com.hbm.inventory.container.ContainerElectrolyserFluid(windowId, inv, electrolyser);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<com.hbm.inventory.container.ContainerElectrolyserMetal>> ELECTROLYSER_METAL =
            MENUS.register("electrolyser_metal", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.TileEntityElectrolyser electrolyser) {
                    return new com.hbm.inventory.container.ContainerElectrolyserMetal(windowId, inv, electrolyser);
                }
                return null;
            }));
    public static final RegistryObject<MenuType<ContainerMachineExcavator>> MACHINE_EXCAVATOR =
            MENUS.register("machine_excavator", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof TileEntityMachineExcavator excavator) {
                    return new ContainerMachineExcavator(windowId, inv, excavator);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerCentrifuge>> CENTRIFUGE = MENUS.register("centrifuge",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityMachineCentrifuge centrifuge) {
                    return new ContainerCentrifuge(windowId, inv, centrifuge);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineRotaryFurnace>> ROTARY_FURNACE = MENUS.register("rotary_furnace",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityMachineRotaryFurnace furnace) {
                    return new ContainerMachineRotaryFurnace(windowId, inv, furnace);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerCrucible>> CRUCIBLE = MENUS.register("crucible",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityCrucible crucible) {
                    return new ContainerCrucible(windowId, inv, crucible);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineSolderingStation>> MACHINE_SOLDERING_STATION = MENUS.register("machine_soldering_station",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityMachineSolderingStation station) {
                    return new ContainerMachineSolderingStation(windowId, inv, station);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineArcWelder>> MACHINE_ARC_WELDER =
            MENUS.register("machine_arc_welder", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityMachineArcWelder welder) {
                    return new ContainerMachineArcWelder(windowId, inv, welder);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerWeaponTable>> WEAPON_TABLE =
            MENUS.register("weapon_table", () -> IForgeMenuType.create((windowId, inv, data) ->
                    new ContainerWeaponTable(windowId, inv)));

    public static final RegistryObject<MenuType<ContainerNukeN2>> NUKE_N2 =
            MENUS.register("nuke_n2", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityNukeN2 tile) {
                    return new ContainerNukeN2(windowId, inv, tile);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineShredder>> MACHINE_SHREDDER =
            MENUS.register("machine_shredder",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityMachineShredder shredder) {
                    return new ContainerMachineShredder(windowId, inv, shredder);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineVacuumDistill>> VACUUM_DISTILL =
            MENUS.register("machine_vacuum_distill",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill vacuum) {
                    return new ContainerMachineVacuumDistill(windowId, inv, vacuum);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineHydrotreater>> HYDROTREATER =
            MENUS.register("machine_hydrotreater",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.oil.TileEntityMachineHydrotreater hydro) {
                    return new ContainerMachineHydrotreater(windowId, inv, hydro);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineCatalyticReformer>> CATALYTIC_REFORMER =
            MENUS.register("machine_catalytic_reformer",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticReformer reformer) {
                    return new ContainerMachineCatalyticReformer(windowId, inv, reformer);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineRefinery>> REFINERY =
            MENUS.register("machine_refinery",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.oil.TileEntityMachineRefinery refinery) {
                    return new ContainerMachineRefinery(windowId, inv, refinery);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineOilWell>> OIL_WELL =
            MENUS.register("machine_oil_well",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof com.hbm.tileentity.machine.oil.TileEntityOilDrillBase well) {
                    return new ContainerMachineOilWell(windowId, inv, well);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerCompressor>> COMPRESSOR =
            MENUS.register("machine_compressor",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityMachineCompressorBase compressor) {
                    return new ContainerCompressor(windowId, inv, compressor);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerCrateIron>> CRATE_IRON = MENUS.register("crate_iron",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityCrateIron crate) {
                    return new ContainerCrateIron(windowId, inv, crate);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerRBMKHeater>> RBMK_HEATER =
            MENUS.register("rbmk_heater", () -> IForgeMenuType.create((id, inv, data) -> {
                var blockEntity = inv.player.level().getBlockEntity(data.readBlockPos());
                if (blockEntity instanceof com.hbm.tileentity.machine.rbmk.TileEntityRBMKHeater heater) {
                    return new ContainerRBMKHeater(id, inv, heater);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerRBMKOutgasser>> RBMK_OUTGASSER =
            MENUS.register("rbmk_outgasser", () -> IForgeMenuType.create((id, inv, data) -> {
                var blockEntity = inv.player.level().getBlockEntity(data.readBlockPos());
                if (blockEntity instanceof com.hbm.tileentity.machine.rbmk.TileEntityRBMKOutgasser outgasser) {
                    return new ContainerRBMKOutgasser(id, inv, outgasser);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerRBMKControl>> RBMK_CONTROL =
            MENUS.register("rbmk_control", () -> IForgeMenuType.create((id, inv, data) -> {
                var blockEntity = inv.player.level().getBlockEntity(data.readBlockPos());
                if (blockEntity instanceof com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole
                        || blockEntity instanceof com.hbm.tileentity.machine.rbmk.TileEntityRBMKAutomaticControl) {
                    return new ContainerRBMKControl(id, inv, blockEntity);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerRBMKFuelInventory>> RBMK_FUEL_INVENTORY =
            MENUS.register("rbmk_fuel_inventory", () -> IForgeMenuType.create((id, inv, data) -> {
                var blockEntity = inv.player.level().getBlockEntity(data.readBlockPos());
                if (blockEntity instanceof com.hbm.tileentity.machine.rbmk.TileEntityRBMKFuelInventory inventory) {
                    return new ContainerRBMKFuelInventory(id, inv, inventory);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerCrateSteel>> CRATE_STEEL = MENUS.register("crate_steel",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityCrateSteel crate) {
                    return new ContainerCrateSteel(windowId, inv, crate);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerCrateDesh>> CRATE_DESH = MENUS.register("crate_desh",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityCrateDesh crate) {
                    return new ContainerCrateDesh(windowId, inv, crate);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerCrateTemplate>> CRATE_TEMPLATE = MENUS.register("crate_template",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityCrateTemplate crate) {
                    return new ContainerCrateTemplate(windowId, inv, crate);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerCrateTungsten>> CRATE_TUNGSTEN = MENUS.register("crate_tungsten",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityCrateTungsten crate) {
                    return new ContainerCrateTungsten(windowId, inv, crate);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerSafe>> SAFE = MENUS.register("safe",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntitySafe crate) {
                    return new ContainerSafe(windowId, inv, crate);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerTurretSentry>> TURRET_SENTRY = MENUS.register("turret_sentry",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                var blockState = level.getBlockState(pos);
                if (level.isClientSide && blockState.getBlock() instanceof com.hbm.blocks.turret.StandardTurretBlock block
                        && block.isCore(blockState)
                        && !(be instanceof com.hbm.tileentity.turret.TileEntityStandardTurret)
                        && !(be instanceof com.hbm.tileentity.turret.TileEntityArtilleryTurret)) {
                    // При открытии меню состояние ядра уже прислано отдельным пакетом.
                    // Клиент мог сохранить прокси от промежуточного состояния.
                    be = block.newBlockEntity(pos, blockState);
                    level.setBlockEntity(be);
                }
                if (be instanceof TileEntityTurretSentry turret) {
                    return new ContainerTurretSentry(windowId, inv, turret);
                }
                if (be instanceof com.hbm.tileentity.turret.TileEntityArtilleryTurret turret) {
                    return new ContainerTurretSentry(windowId, inv, turret);
                }
                if (be instanceof com.hbm.tileentity.turret.TileEntityStandardTurret turret) {
                    return new ContainerTurretSentry(windowId, inv, turret);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerOreSlopper>> ORE_SLOPPER =
            MENUS.register("ore_slopper",
                    () -> IForgeMenuType.create((windowId, inv, data) ->
                            new ContainerOreSlopper(windowId, inv,
                                    (TileEntityMachineOreSlopper) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final RegistryObject<MenuType<ContainerCrystallizer>> CRYSTALLIZER =
            MENUS.register("crystallizer",
            () -> IForgeMenuType.create((windowId, inv, data) ->
                    new ContainerCrystallizer(windowId, inv, (TileEntityMachineCrystallizer) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final RegistryObject<MenuType<ContainerSatDock>> SAT_DOCK =
            MENUS.register("sat_dock",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var te = inv.player.level().getBlockEntity(pos);
                if (te instanceof TileEntityMachineSatDock dock) {
                    return new ContainerSatDock(windowId, inv, dock);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerLaunchPadLarge>> LAUNCH_PAD_LARGE =
            MENUS.register("launch_pad_large",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        var te = inv.player.level().getBlockEntity(pos);
                        if (te instanceof TileEntityLaunchPadBase launchPad) {
                            return new ContainerLaunchPadLarge(windowId, inv, launchPad);
                        }
                        return null;
                    }));

    public static final RegistryObject<MenuType<ContainerMachineRadarNT>> RADAR_NT =
            MENUS.register("radar_nt",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        var te = inv.player.level().getBlockEntity(pos);
                        if (te instanceof TileEntityMachineRadarNT radar) {
                            return new ContainerMachineRadarNT(windowId, inv, radar);
                        }
                        return null;
                    }));

    public static final RegistryObject<MenuType<ContainerToolBox>> TOOLBOX =
            MENUS.register("toolbox",
                    () -> IForgeMenuType.create((windowId, inv, data) ->
                            new ContainerToolBox(windowId, inv, null)));

    public static final RegistryObject<MenuType<ContainerRebarPlacer>> REBAR_PLACER =
            MENUS.register("rebar_placer",
                    () -> IForgeMenuType.create((windowId, inv, data) ->
                            new ContainerRebarPlacer(windowId, inv, new ItemRebarPlacer.InventoryRebarPlacer(
                                    inv.player, inv.player.getMainHandItem()
                            ))
                    ));

    public static final RegistryObject<MenuType<ContainerBook>> BOOK =
            MENUS.register("book",
                    () -> IForgeMenuType.create((windowId, inv, data) ->
                            new ContainerBook(windowId, inv)
                    ));

    public static final RegistryObject<MenuType<ContainerCompactLauncher>> COMPACT_LAUNCHER =
            MENUS.register("compact_launcher",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        var te = inv.player.level().getBlockEntity(pos);
                        if (te instanceof TileEntityCompactLauncher launcher) {
                            return new ContainerCompactLauncher(windowId, inv, launcher);
                        }
                        return null;
                    }));

    public static final RegistryObject<MenuType<ContainerLaunchTable>> LAUNCH_TABLE =
            MENUS.register("launch_table",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        var te = inv.player.level().getBlockEntity(pos);
                        if (te instanceof TileEntityLaunchTable launcher) {
                            return new ContainerLaunchTable(windowId, inv, launcher);
                        }
                        return null;
                    }));

    public static final RegistryObject<MenuType<ContainerLaunchPadRusted>> LAUNCH_PAD_RUSTED =
            MENUS.register("launch_pad_rusted",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        var te = inv.player.level().getBlockEntity(pos);
                        if (te instanceof TileEntityLaunchPadRusted launchpad) {
                            return new ContainerLaunchPadRusted(windowId, inv, launchpad);
                        }
                        return null;
                    }));

    public static final RegistryObject<MenuType<ContainerMissileAssembly>> MISSILE_ASSEMBLY =
            MENUS.register("missile_assembly", () -> IForgeMenuType.create((id, inv, data) -> new ContainerMissileAssembly(id, inv, new net.minecraft.world.SimpleContainer(6))));

    public static final RegistryObject<MenuType<ContainerFurnaceBrick>> FURNACE_BRICK =
            MENUS.register("furnace_brick", () -> IForgeMenuType.create((id, inv, data) -> new ContainerFurnaceBrick(id, inv)));

    public static final RegistryObject<MenuType<ContainerBombMulti>> BOMB_MULTI =
            MENUS.register("bomb_multi", () -> IForgeMenuType.create((id, inv, data) -> {
                var tile = inv.player.level().getBlockEntity(data.readBlockPos());
                return tile instanceof com.hbm.tileentity.bomb.TileEntityBombMulti machine
                        ? new ContainerBombMulti(id, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerTapeDrive>> TAPE_DRIVE =
            MENUS.register("tape_drive", () -> IForgeMenuType.create((id, inv, data) -> {
                var tile = inv.player.level().getBlockEntity(data.readBlockPos());
                return tile instanceof com.hbm.tileentity.machine.TileEntityTapeDrive machine
                        ? new ContainerTapeDrive(id, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerSatLinker>> SATLINKER =
            MENUS.register("satlinker", () -> IForgeMenuType.create((id, inv, data) -> {
                var tile = inv.player.level().getBlockEntity(data.readBlockPos());
                return tile instanceof com.hbm.tileentity.machine.TileEntitySatLinker machine
                        ? new ContainerSatLinker(id, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerSiren>> SIREN =
            MENUS.register("siren", () -> IForgeMenuType.create((id, inv, data) -> {
                var tile = inv.player.level().getBlockEntity(data.readBlockPos());
                return tile instanceof com.hbm.tileentity.machine.TileEntitySiren machine
                        ? new ContainerSiren(id, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerAutocrafter>> AUTOCRAFTER =
            MENUS.register("autocrafter", () -> IForgeMenuType.create((id, inv, data) -> {
                var tile = inv.player.level().getBlockEntity(data.readBlockPos());
                return tile instanceof com.hbm.tileentity.machine.TileEntityAutocrafter machine
                        ? new ContainerAutocrafter(id, inv, machine) : null;
            }));

    public static final RegistryObject<MenuType<ContainerMassStorage>> MASS_STORAGE =
            MENUS.register("mass_storage", () -> IForgeMenuType.create((id, inv, data) -> {
                var tile = inv.player.level().getBlockEntity(data.readBlockPos());
                return tile instanceof com.hbm.tileentity.storage.TileEntityMassStorage storage
                        ? new ContainerMassStorage(id, inv, storage) : null;
            }));

    public static final RegistryObject<MenuType<ContainerFlowControlPump>> FLOW_CONTROL_PUMP =
            MENUS.register("flow_control_pump", () -> IForgeMenuType.create((id, inv, data) -> {
                var tile = inv.player.level().getBlockEntity(data.readBlockPos());
                return tile instanceof com.hbm.tileentity.network.TileEntityFlowControlPump pump
                        ? new ContainerFlowControlPump(id, pump) : null;
            }));

    public static final RegistryObject<MenuType<ContainerNetworkSeparator>> NETWORK_SEPARATOR =
            MENUS.register("network_separator", () -> IForgeMenuType.create((id, inv, data) -> {
                var tile = inv.player.level().getBlockEntity(data.readBlockPos());
                return tile instanceof com.hbm.tileentity.network.TileEntityNetworkSeparator separator
                        ? new ContainerNetworkSeparator(id, separator) : null;
            }));

    public static final RegistryObject<MenuType<ContainerBatterySocket>> BATTERY_SOCKET =
            MENUS.register("machine_battery_socket", () -> IForgeMenuType.create((id, inv, data) ->
                    new ContainerBatterySocket(id, inv,
                            (com.hbm.tileentity.storage.TileEntityBatterySocket) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final RegistryObject<MenuType<ContainerBatteryREDD>> REDD_BATTERY =
            MENUS.register("machine_battery_redd", () -> IForgeMenuType.create((id, inv, data) ->
                    new ContainerBatteryREDD(id, inv,
                            (com.hbm.tileentity.storage.TileEntityBatteryREDD) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final RegistryObject<MenuType<ContainerMachineAmmoPress>> MACHINE_AMMO_PRESS =
            MENUS.register("machine_ammo_press", () -> IForgeMenuType.create(
                    (windowId, inv, data) -> new ContainerMachineAmmoPress(windowId, inv, (TileEntityMachineAmmoPress) inv.player.level().getBlockEntity(data.readBlockPos()))
            ));

    public static final RegistryObject<MenuType<ContainerFunnel>> FUNNEL =
            MENUS.register("funnel", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                BlockEntity te = inv.player.level().getBlockEntity(pos);
                if (te instanceof TileEntityMachineFunnel funnel) {
                    return new ContainerFunnel(windowId, inv, funnel);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerElectricFurnace>> ELECTRIC_FURNACE =
            MENUS.register("electric_furnace", () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                BlockEntity te = inv.player.level().getBlockEntity(pos);
                if (te instanceof TileEntityMachineElectricFurnace furnace) {
                    return new ContainerElectricFurnace(windowId, inv, furnace);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerTurretHoward>> TURRET_HOWARD = MENUS.register("turret_howard",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var level = inv.player.level();
                var be = level.getBlockEntity(pos);
                if (be instanceof TileEntityTurretHoward turret) {
                    return new ContainerTurretHoward(windowId, inv, turret);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerGuideBook>> GUIDE_BOOK =
            MENUS.register("guide_book", () -> IForgeMenuType.create(
                    (windowId, inv, data) -> new ContainerGuideBook(windowId, inv, readBookType(data))
            ));

    /** Тип книги приходит от предмета; при открытии без данных — стартовая. */
    private static com.hbm.items.tool.ItemGuideBook.BookType readBookType(net.minecraft.network.FriendlyByteBuf data) {
        var values = com.hbm.items.tool.ItemGuideBook.BookType.values();
        if (data == null || !data.isReadable()) return com.hbm.items.tool.ItemGuideBook.BookType.STARTER;
        int ordinal = data.readByte();
        return ordinal >= 0 && ordinal < values.length
                ? values[ordinal]
                : com.hbm.items.tool.ItemGuideBook.BookType.STARTER;
    }

    public static final RegistryObject<MenuType<ContainerDesignator>> DESIGNATOR =
            MENUS.register("designator", () -> IForgeMenuType.create(
                    (windowId, inv, data) -> new ContainerDesignator(windowId, inv)
            ));

    public static final RegistryObject<MenuType<ContainerCatalog>> CATALOG =
            MENUS.register("catalog", () -> IForgeMenuType.create(
                    (windowId, inv, data) -> new ContainerCatalog(windowId, inv)
            ));

    public static final RegistryObject<MenuType<ContainerClayTablet>> CLAY_TABLET =
            MENUS.register("clay_tablet", () -> IForgeMenuType.create(
                    (windowId, inv, data) -> new ContainerClayTablet(windowId, inv)
            ));

    public static final RegistryObject<MenuType<ContainerBobble>> BOBBLEHEAD =
            MENUS.register("bobble",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        var te = inv.player.level().getBlockEntity(pos);
                        if (te instanceof TileEntityBobble bobble) {
                            return new ContainerBobble(windowId, inv, bobble);
                        }
                        return null;
                    }));

    public static final RegistryObject<MenuType<ContainerMicrowave>> MICROWAVE = MENUS.register("microwave",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof TileEntityMicrowave microwave) {
                    return new ContainerMicrowave(windowId, inv, microwave);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineRTG>> MACHINE_RTG = MENUS.register("machine_rtg",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof TileEntityMachineRTG rtg) {
                    return new ContainerMachineRTG(windowId, inv, rtg);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerRadioTelex>> RADIO_TELEX = MENUS.register("radio_telex",
            () -> IForgeMenuType.create((windowId, inv, data) -> {
                BlockPos pos = data.readBlockPos();
                var be = inv.player.level().getBlockEntity(pos);
                if (be instanceof TileEntityRadioTelex telex) {
                    return new ContainerRadioTelex(windowId, inv, telex);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerSoyuzCapsule>> SOYUZ_CAPSULE =
            MENUS.register("soyuz_capsule", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntitySoyuzCapsule te) {
                    return new ContainerSoyuzCapsule(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerMachineKeyForge>> MACHINE_KEY_FORGE =
            MENUS.register("machine_key_forge", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntityMachineKeyForge te) {
                    return new ContainerMachineKeyForge(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerNukeMan>> NUKE_MAN =
            MENUS.register("nuke_man", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntityNukeMan te) {
                    return new ContainerNukeMan(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerNukeFleija>> NUKE_FLEIJA =
            MENUS.register("nuke_fleija", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntityNukeFleija te) {
                    return new ContainerNukeFleija(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerNukeFstbmb>> NUKE_FSTBMB =
            MENUS.register("nuke_fstbmb", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntityNukeFstbmb te) {
                    return new ContainerNukeFstbmb(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerNukePrototype>> NUKE_PROTOTYPE =
            MENUS.register("nuke_prototype", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntityNukePrototype te) {
                    return new ContainerNukePrototype(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerNukeSolinium>> NUKE_SOLINIUM =
            MENUS.register("nuke_solinium", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntityNukeSolinium te) {
                    return new ContainerNukeSolinium(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerNukeBoy>> NUKE_BOY =
            MENUS.register("nuke_boy", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntityNukeBoy te) {
                    return new ContainerNukeBoy(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerNukeMike>> NUKE_MIKE =
            MENUS.register("nuke_mike", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntityNukeMike te) {
                    return new ContainerNukeMike(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerNukeTsar>> NUKE_TSAR =
            MENUS.register("nuke_tsar", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntityNukeTsar te) {
                    return new ContainerNukeTsar(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerNukeGadget>> NUKE_GADGET =
            MENUS.register("nuke_gadget", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof TileEntityNukeGadget te) {
                    return new ContainerNukeGadget(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerRadioTorch>> RADIO_TORCH =
            MENUS.register("radio_torch", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                // Слотов нет, поэтому подходит любой RTTY-факел: reader и
                // controller живут на своих TE, но в базовом меню.
                net.minecraft.world.level.block.entity.BlockEntity be =
                        inv.player.level().getBlockEntity(pos);
                if (be instanceof net.minecraft.world.MenuProvider) {
                    return new ContainerRadioTorch(id, inv, be);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerPneumoStorageAccess>> PNEUMATIC_ACCESS =
            MENUS.register("pneumatic_access", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageAccess access)
                    return new ContainerPneumoStorageAccess(id, inv, access);
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerPneumoDevice>> PNEUMATIC_DEVICE =
            MENUS.register("pneumatic_device", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof com.hbm.tileentity.network.pneumatic.TileEntityPneumaticMachineBase device
                        && device instanceof net.minecraft.world.Container)
                    return new ContainerPneumoDevice(id, inv, device);
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerPneumoStorage>> PNEUMATIC_STORAGE =
            MENUS.register("pneumatic_storage", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof com.hbm.tileentity.network.pneumatic.TileEntityPneumaticStorageBase storage)
                    return new ContainerPneumoStorage(id, inv, storage);
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerPneumoTube>> PNEUMATIC_TUBE =
            MENUS.register("pneumatic_tube", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube tube)
                    return new ContainerPneumoTube(id, inv, tube);
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerRadioTorchCounter>> RADIO_TORCH_COUNTER =
            MENUS.register("radio_torch_counter", () -> IForgeMenuType.create((id, inv, buf) -> {
                BlockPos pos = buf.readBlockPos();
                if (inv.player.level().getBlockEntity(pos) instanceof com.hbm.tileentity.network.TileEntityRadioTorchCounter te) {
                    return new ContainerRadioTorchCounter(id, inv, te);
                }
                return null;
            }));

    public static final RegistryObject<MenuType<ContainerFluidIdentifier>> FLUID_IDENTIFIER =
            MENUS.register("fluid_identifier", () -> IForgeMenuType.create((id, inventory, buffer) ->
                    new ContainerFluidIdentifier(id, inventory.player, buffer.readEnum(net.minecraft.world.InteractionHand.class))));

    public static final RegistryObject<MenuType<ContainerBookLore>> BOOK_LORE =
            MENUS.register("book_lore",
                    () -> IForgeMenuType.create((windowId, inv, data) ->
                            new ContainerBookLore(windowId, inv, data)));
}
