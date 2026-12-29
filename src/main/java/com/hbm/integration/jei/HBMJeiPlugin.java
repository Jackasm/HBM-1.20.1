package com.hbm.integration.jei;

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.jei.rbmk.OutgasserRecipeCategory;
import com.hbm.inventory.gui.GUIRBMKOutgasser;
import com.hbm.inventory.recipes.OutgasserRecipes;
import net.minecraft.client.Minecraft;
import com.hbm.integration.jei.refinery.RefineryRecipeCategory;
import com.hbm.integration.jei.refinery.OilProcessingRecipeCategory;
import com.hbm.inventory.recipes.ParticleAcceleratorRecipes;
import com.hbm.integration.jei.particleaccelerator.ParticleAcceleratorRecipeCategory;
import com.hbm.blocks.fluid.FluidHBM;
import com.hbm.integration.jei.BlastFurnace.BlastFurnaceRecipeCategory;
import com.hbm.integration.jei.BlastFurnace.BlastFurnaceRecipeHandler;
import com.hbm.integration.jei.ammopress.AmmoPressRecipeCategory;
import com.hbm.integration.jei.compressor.CompressorRecipeCategory;
import com.hbm.integration.jei.shredder.ShredderRecipeCategory;
import com.hbm.integration.jei.rockmill.RockMillRecipeCategory;
import com.hbm.integration.jei.intake.IntakeRecipeCategory;
import com.hbm.integration.jei.boiler.BoilerRecipeCategory;
import com.hbm.integration.jei.compressor.CompressorRecipeHandler;
import com.hbm.integration.jei.ammopress.AmmoPressRecipeHandler;
import com.hbm.integration.jei.anvil.AnvilConstructionRecipeCategory;
import com.hbm.integration.jei.anvil.AnvilConstructionRecipeHandler;
import com.hbm.integration.jei.anvil.AnvilRecipeCategory;
import com.hbm.integration.jei.anvil.AnvilRecipeHandler;
import com.hbm.integration.jei.arcfurnace.ArcFurnaceRecipeCategory;
import com.hbm.integration.jei.arcwelder.ArcWelderRecipeCategory;
import com.hbm.integration.jei.arcwelder.ArcWelderRecipeHandler;
import com.hbm.integration.jei.assembly.AssemblyRecipeCard;
import com.hbm.integration.jei.assembly.AssemblyRecipeCategory;
import com.hbm.integration.jei.casting.CastingRecipeCategory;
import com.hbm.integration.jei.casting.CastingRecipeHandler;
import com.hbm.integration.jei.centrifuge.CentrifugeRecipeCategory;
import com.hbm.integration.jei.centrifuge.CentrifugeRecipeHandler;
import com.hbm.integration.jei.combinationfurnace.CombinationFurnaceRecipeCategory;
import com.hbm.integration.jei.combinationfurnace.CombinationFurnaceRecipeHandler;
import com.hbm.integration.jei.crucible.CrucibleRecipeCategory;
import com.hbm.integration.jei.crucible.CrucibleRecipeHandler;
import com.hbm.integration.jei.crystallizer.CrystallizerRecipeCategory;
import com.hbm.integration.jei.crystallizer.CrystallizerRecipeHandler;
import com.hbm.integration.jei.gascentrifuge.GasCentrifugeRecipeCategory;
import com.hbm.integration.jei.gascentrifuge.GasCentrifugeRecipeHandler;
import com.hbm.integration.jei.press.PressRecipeCategory;
import com.hbm.integration.jei.press.PressRecipeHandler;
import com.hbm.integration.jei.rotaryfurnace.RotaryFurnaceRecipeCategory;
import com.hbm.integration.jei.rotaryfurnace.RotaryFurnaceRecipeHandler;
import com.hbm.integration.jei.solderingstation.SolderingStationRecipeCategory;
import com.hbm.integration.jei.solderingstation.SolderingStationRecipeHandler;
import com.hbm.integration.jei.liquefactor.LiquefactorRecipeCategory;
import com.hbm.integration.jei.mixer.MixerRecipeCategory;
import com.hbm.integration.jei.solidifier.SolidifierRecipeCategory;
import com.hbm.integration.jei.liquefactor.LiquefactorRecipeHandler;
import com.hbm.integration.jei.mixer.MixerRecipeHandler;
import com.hbm.integration.jei.solidifier.SolidifierRecipeHandler;
import com.hbm.inventory.gui.*;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockResourceStone;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.registration.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import static com.hbm.util.RefStrings.MODID;
import static com.hbm.util.ResLocation.ResLocation;

@JeiPlugin
public class HBMJeiPlugin implements IModPlugin {
    private static mezz.jei.api.runtime.IJeiRuntime runtime;
    private static java.util.List<com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeWrapper> chemicalRecipes = java.util.List.of();

    private static List<AssemblyRecipeCard> assemblyRecipes = List.of();
    private static String lastAssemblyCatalog;

    public static void refreshAssemblyRecipes(String catalog) {
        if (runtime == null || Objects.equals(lastAssemblyCatalog, catalog)) return;
        replaceAssemblyCards();
        lastAssemblyCatalog = catalog;
    }

    private static void replaceAssemblyCards() {
        var manager = runtime.getRecipeManager();
        manager.hideRecipes(HBMJeiRecipeTypes.ASSEMBLY_MACHINE, assemblyRecipes);
        assemblyRecipes = AssemblyRecipeCard.getRecipes();
        manager.addRecipes(HBMJeiRecipeTypes.ASSEMBLY_MACHINE, assemblyRecipes);
    }

    /** Каталог сервера может отличаться режимами 528/LBSM; старые карточки скрываются целиком. */
    public static void refreshChemicalPlantRecipes() {
        if (runtime == null) return;
        var manager = runtime.getRecipeManager();
        manager.hideRecipes(HBMJeiRecipeTypes.CHEMICAL_PLANT, chemicalRecipes);
        chemicalRecipes = com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeHandler.getRecipes();
        manager.addRecipes(HBMJeiRecipeTypes.CHEMICAL_PLANT, chemicalRecipes);
    }

    private static final MachineProcessCategory.Machine CONDENSER_PROCESS =
            new MachineProcessCategory.Machine("condenser",
                    () -> ModItems.MACHINE_CONDENSER_ITEM.get().getDefaultInstance(), MachineProcessDisplays::condenser);

    private static final MachineProcessCategory.Machine DEUTERIUM_PROCESS =
            new MachineProcessCategory.Machine("deuterium_extractor",
                    () -> ModItems.MACHINE_DEUTERIUM_EXTRACTOR.get().getDefaultInstance(), MachineProcessDisplays::deuterium);

    private static final MachineProcessCategory.Machine HARVEST_PROCESS =
            new MachineProcessCategory.Machine("harvesting",
                    () -> ModItems.MACHINE_THRESHER.get().getDefaultInstance(), MachineProcessDisplays::harvesting);

    private static final MachineProcessCategory.Machine REASIM_PROCESS =
            new MachineProcessCategory.Machine("rbmk_reasim_steam",
                    () -> ModItems.RBMK_STEAM_OUTLET.get().getDefaultInstance(), MachineProcessDisplays::reasimSteam);

    private static final MachineProcessCategory.Machine ACCELERATOR_COOLING =
            new MachineProcessCategory.Machine("accelerator_cooling",
                    () -> ModItems.PA_SOURCE.get().getDefaultInstance(), MachineProcessDisplays::acceleratorCooling);

    private static final MachineProcessCategory.Machine INDUSTRIAL_TURBINE_PROCESS =
            new MachineProcessCategory.Machine("industrial_turbine",
                    () -> ModItems.MACHINE_INDUSTRIAL_TURBINE_ITEM.get().getDefaultInstance(), MachineProcessDisplays::industrialTurbine);

    private static final java.util.List<MachineProcessCategory.Machine> MACHINE_PROCESSES = java.util.List.of(
            new MachineProcessCategory.Machine("fusion_torus", () -> ModItems.FUSION_TORUS.get().getDefaultInstance(),
                    com.hbm.inventory.recipes.FusionRecipes.INSTANCE),
            new MachineProcessCategory.Machine("fusion_plasma_forge", () -> ModItems.FUSION_PLASMA_FORGE.get().getDefaultInstance(),
                    com.hbm.inventory.recipes.PlasmaForgeRecipes.INSTANCE),
            new MachineProcessCategory.Machine("precass", () -> ModItems.MACHINE_PRECASS.get().getDefaultInstance(),
                    com.hbm.inventory.recipes.PrecAssRecipes.INSTANCE),
            new MachineProcessCategory.Machine("supercomputer", () -> ModItems.MACHINE_SUPERCOMPUTER_ITEM.get().getDefaultInstance(),
                    com.hbm.inventory.recipes.SuperComputerRecipes.INSTANCE),
            new MachineProcessCategory.Machine("exposure_chamber",
                    () -> ModItems.MACHINE_EXPOSURE_CHAMBER_ITEM.get().getDefaultInstance(), MachineProcessDisplays::exposure),
            new MachineProcessCategory.Machine("electrolyser",
                    () -> ModItems.MACHINE_ELECTROLYSER.get().getDefaultInstance(), MachineProcessDisplays::electrolysis),
            new MachineProcessCategory.Machine("silex",
                    () -> ModItems.MACHINE_SILEX_ITEM.get().getDefaultInstance(), MachineProcessDisplays::silex),
            new MachineProcessCategory.Machine("pyro_oven",
                    () -> ModItems.MACHINE_PYRO_OVEN.get().getDefaultInstance(), MachineProcessDisplays::pyroOven),
            new MachineProcessCategory.Machine("fusion_breeder",
                    () -> ModItems.FUSION_BREEDER.get().getDefaultInstance(), MachineProcessDisplays::fusionBreeder),
            CONDENSER_PROCESS,
            new MachineProcessCategory.Machine("fusion_boiler",
                    () -> ModItems.FUSION_BOILER.get().getDefaultInstance(), MachineProcessDisplays::fusionBoiler),
            new MachineProcessCategory.Machine("fusion_mhdt",
                    () -> ModItems.FUSION_MHDT.get().getDefaultInstance(), MachineProcessDisplays::fusionMhdt),
            new MachineProcessCategory.Machine("ore_slopper",
                    () -> ModItems.MACHINE_ORE_SLOPPER.get().getDefaultInstance(), MachineProcessDisplays::oreSlopper),
            new MachineProcessCategory.Machine("rbmk_boiler",
                    () -> ModItems.RBMK_BOILER.get().getDefaultInstance(), MachineProcessDisplays::rbmkBoiler),
            new MachineProcessCategory.Machine("rbmk_heater",
                    () -> ModItems.RBMK_HEATER.get().getDefaultInstance(), MachineProcessDisplays::rbmkHeater),
            new MachineProcessCategory.Machine("rbmk_cooler",
                    () -> ModItems.RBMK_COOLER.get().getDefaultInstance(), MachineProcessDisplays::rbmkCooler),
            new MachineProcessCategory.Machine("fuel_pool",
                    () -> ModItems.MACHINE_WASTE_DRUM.get().getDefaultInstance(), MachineProcessDisplays::fuelPool),
            new MachineProcessCategory.Machine("excavator",
                    () -> ModItems.MACHINE_EXCAVATOR.get().getDefaultInstance(), MachineProcessDisplays::excavator),
            new MachineProcessCategory.Machine("oil_well",
                    () -> ModItems.MACHINE_OIL_WELL.get().getDefaultInstance(), MachineProcessDisplays::oilWell),
            new MachineProcessCategory.Machine("pumpjack",
                    () -> ModItems.MACHINE_PUMPJACK.get().getDefaultInstance(), MachineProcessDisplays::pumpjack),
            new MachineProcessCategory.Machine("fracking_tower",
                    () -> ModItems.MACHINE_FRACKING_TOWER.get().getDefaultInstance(), MachineProcessDisplays::fracking),
            DEUTERIUM_PROCESS,
            HARVEST_PROCESS,
            REASIM_PROCESS,
            new MachineProcessCategory.Machine("brick_furnace_ash",
                    () -> new ItemStack(ModBlocks.MACHINE_FURNACE_BRICK.get()), MachineProcessDisplays::brickFurnaceAsh),
            new MachineProcessCategory.Machine("ashpit",
                    () -> ModItems.MACHINE_ASHPIT.get().getDefaultInstance(), MachineProcessDisplays::ashpit),
            ACCELERATOR_COOLING,
            new MachineProcessCategory.Machine("pedestal",
                    () -> ModItems.PEDESTAL.get().getDefaultInstance(), MachineProcessDisplays::pedestal),
            new MachineProcessCategory.Machine("pwr_cooling",
                    () -> ModItems.PWR_CONTROLLER_ITEM.get().getDefaultInstance(), MachineProcessDisplays::pwrCooling),
            new MachineProcessCategory.Machine("microwave",
                    () -> ModItems.MACHINE_MICROWAVE.get().getDefaultInstance(), MachineProcessDisplays::microwave),
            new MachineProcessCategory.Machine("turbofan",
                    () -> ModItems.MACHINE_TURBOFAN_ITEM.get().getDefaultInstance(), MachineProcessDisplays::turbofan),
            new MachineProcessCategory.Machine("satellite_mining",
                    () -> ModItems.SAT_DOCK.get().getDefaultInstance(), MachineProcessDisplays::satelliteMining),
            new MachineProcessCategory.Machine("annihilator",
                    () -> ModItems.MACHINE_ANNIHILATOR.get().getDefaultInstance(), MachineProcessDisplays::annihilator),
            new MachineProcessCategory.Machine("hephaestus",
                    () -> ModItems.MACHINE_HEPHAESTUS.get().getDefaultInstance(), MachineProcessDisplays::rbmkHeater),
            new MachineProcessCategory.Machine("heat_exchanger",
                    () -> ModItems.HEATER_HEATEX.get().getDefaultInstance(), MachineProcessDisplays::heatExchanger),
            INDUSTRIAL_TURBINE_PROCESS,
            new MachineProcessCategory.Machine("large_turbine",
                    () -> ModItems.MACHINE_LARGE_TURBINE_ITEM.get().getDefaultInstance(), MachineProcessDisplays::steamTurbines),
            new MachineProcessCategory.Machine("pwr_fuel_cycle",
                    () -> ModItems.PWR_FUEL_ITEM.get().getDefaultInstance(), MachineProcessDisplays::pwrFuel),
            new MachineProcessCategory.Machine("steam_engine",
                    () -> ModItems.MACHINE_STEAM_ENGINE_ITEM.get().getDefaultInstance(), MachineProcessDisplays::steamEngine),
            new MachineProcessCategory.Machine("gas_turbine",
                    () -> ModItems.MACHINE_TURBINEGAS_ITEM.get().getDefaultInstance(), MachineProcessDisplays::gasTurbine),
            new MachineProcessCategory.Machine("autosaw_wood",
                    () -> ModItems.MACHINE_AUTOSAW.get().getDefaultInstance(), MachineProcessDisplays::autosawWood),
            new MachineProcessCategory.Machine("watz",
                    () -> ModItems.STRUCT_WATZ_CORE.get().getDefaultInstance(), MachineProcessDisplays::watz),
            new MachineProcessCategory.Machine("zirnox",
                    () -> ModItems.REACTOR_ZIRNOX.get().getDefaultInstance(), MachineProcessDisplays::zirnox),
            new MachineProcessCategory.Machine("radgen",
                    () -> ModItems.MACHINE_RADGEN_ITEM.get().getDefaultInstance(), MachineProcessDisplays::radGen),
            new MachineProcessCategory.Machine("wood_burner",
                    () -> ModItems.MACHINE_WOOD_BURNER_ITEM.get().getDefaultInstance(), MachineProcessDisplays::woodBurner),
            new MachineProcessCategory.Machine("mining_laser",
                    () -> ModItems.MACHINE_MINING_LASER_ITEM.get().getDefaultInstance(), MachineProcessDisplays::miningLaser),
            new MachineProcessCategory.Machine("pump_steam",
                    () -> ModItems.PUMP_STEAM.get().getDefaultInstance(), () -> MachineProcessDisplays.waterPump(true)),
            new MachineProcessCategory.Machine("pump_electric",
                    () -> ModItems.PUMP_ELECTRIC.get().getDefaultInstance(), () -> MachineProcessDisplays.waterPump(false)));

    @Override public void onRuntimeAvailable(mezz.jei.api.runtime.@NotNull IJeiRuntime available) {
        runtime = available;
        // HBM recipes use FluidColorIngredient. Forge proxies only carry fluid capability data.
        var ingredients = available.getIngredientManager();
        var forgeProxies = ingredients.getAllIngredients(ForgeTypes.FLUID_STACK).stream()
                .filter(stack -> stack.getFluid() instanceof FluidHBM)
                .toList();
        if (!forgeProxies.isEmpty()) ingredients.removeIngredientsAtRuntime(ForgeTypes.FLUID_STACK, forgeProxies);
        refreshChemicalPlantRecipes();
        replaceAssemblyCards();
    }

    @Override public void onRuntimeUnavailable() {
        runtime = null;
        chemicalRecipes = java.util.List.of();
        assemblyRecipes = List.of();
        lastAssemblyCatalog = null;
    }

    private static final ResourceLocation ID = ResLocation(MODID, "jei_plugin");

    @Override
    public void registerItemSubtypes(@NotNull ISubtypeRegistration registration) {
        for (var family : java.util.List.of(ModItems.GRENADE_SHELL, ModItems.GRENADE_FILLING,
                ModItems.GRENADE_FUZE, ModItems.GRENADE_EXTRA)) {
            registration.registerSubtypeInterpreter(family.get(), (stack, context) ->
                    Integer.toString(com.hbm.datagen.recipes.ingredient.VariantIngredient.variant(stack)));
        }
        registration.registerSubtypeInterpreter(ModItems.GRENADE_UNIVERSAL.get(), (stack, context) ->
                com.hbm.items.weapon.ItemGrenadeUniversal.parts(stack).toString());
        registration.registerSubtypeInterpreter(ModItems.BLUEPRINTS.get(),
                (stack, context) -> Objects.toString(ItemBlueprints.grabPool(stack), ""));
        registration.registerSubtypeInterpreter(ModItems.STONE_RESOURCE.get(),
                (stack, context) -> Integer.toString(ItemBlockResourceStone.getType(stack)));
        registration.registerSubtypeInterpreter(ModItems.POWDER_ASH.get(),
                (stack, context) -> Integer.toString(ItemBlockResourceStone.getType(stack)));
        for (var family : java.util.List.of(ModItems.PWR_FUEL_HOT, ModItems.PWR_FUEL_DEPLETED)) {
            registration.registerSubtypeInterpreter(family.get(), (stack, context) ->
                    stack.getTag() != null && stack.getTag().contains("CustomModelData", net.minecraft.nbt.Tag.TAG_INT)
                            ? Integer.toString(stack.getTag().getInt("CustomModelData")) : "");
        }
        for (var family : java.util.List.of(ModItems.NUCLEAR_WASTE_SHORT, ModItems.NUCLEAR_WASTE_SHORT_TINY,
                ModItems.NUCLEAR_WASTE_LONG, ModItems.NUCLEAR_WASTE_LONG_TINY, ModItems.NUCLEAR_WASTE_SHORT_DEPLETED,
                ModItems.NUCLEAR_WASTE_SHORT_DEPLETED_TINY, ModItems.NUCLEAR_WASTE_LONG_DEPLETED,
                ModItems.NUCLEAR_WASTE_LONG_DEPLETED_TINY)) {
            registration.registerSubtypeInterpreter(family.get(), (stack, context) ->
                    Integer.toString(com.hbm.items.machine.ItemSilexMaterial.variant(stack)));
        }
        // Spent WATZ pellets use one registered item with a model variant in NBT.
        registration.registerSubtypeInterpreter(ModItems.WATZ_PELLET_DEPLETED.get(),
                (stack, context) -> Integer.toString(stack.hasTag() ? Objects.requireNonNull(stack.getTag()).getInt("CustomModelData") : 0));
        registration.registerSubtypeInterpreter(ModItems.BEDROCK_ORE_FRAGMENT.get(),
                (stack, context) -> stack.hasTag() ? Integer.toString(Objects.requireNonNull(stack.getTag()).getInt("material")) : "");
    }

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        for (var machine : MACHINE_PROCESSES) {
            registration.addRecipeCategories(new MachineProcessCategory(registration.getJeiHelpers().getGuiHelper(), machine));
        }
        registration.addRecipeCategories(new CyclotronRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new OutgasserRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ParticleAcceleratorRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new com.hbm.integration.jei.chemicalplant.PurexRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AssemblyRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AnvilRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AnvilConstructionRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new PressRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new BlastFurnaceRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new CombinationFurnaceRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new RotaryFurnaceRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new CrucibleRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new SodiumBasinCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new CastingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new CastingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), true));
        registration.addRecipeCategories(new SolderingStationRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ArcFurnaceRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ArcWelderRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new GasCentrifugeRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new LiquefactorRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new MixerRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new SolidifierRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new CrystallizerRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new CentrifugeRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AmmoPressRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new RefineryRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new OilProcessingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), false),
                new OilProcessingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), true),
                new OilProcessingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), false, true),
                new OilProcessingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), false, false, true, false),
                new OilProcessingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), false, false, false, true),
                new OilProcessingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), false, false, false, false, true, false),
                new OilProcessingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), false, false, false, false, false, true));
        registration.addRecipeCategories(new IntakeRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new BoilerRecipeCategory(registration.getJeiHelpers().getGuiHelper(), false),
                new BoilerRecipeCategory(registration.getJeiHelpers().getGuiHelper(), true));
        registration.addRecipeCategories(new ShredderRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new RockMillRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new CompressorRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (var machine : MACHINE_PROCESSES) registration.addRecipes(machine.type(), machine.recipes().get());
        registration.addIngredientInfo(ModItems.MACHINE_AUTOSAW.get().getDefaultInstance(),
                mezz.jei.api.constants.VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.translatable("jei.hbm.autosaw.loot"));
        registration.addIngredientInfo(ModItems.MACHINE_MINING_LASER_ITEM.get().getDefaultInstance(),
                mezz.jei.api.constants.VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.translatable("jei.hbm.mining_laser.loot"));
        registration.addRecipes(mezz.jei.api.constants.RecipeTypes.CRAFTING, GrenadeRecipeDisplay.recipes());
        registration.addRecipes(HBMJeiRecipeTypes.CYCLOTRON, com.hbm.inventory.recipes.CyclotronRecipes.getAllRecipes());
        registration.addRecipes(OutgasserRecipeCategory.TYPE, OutgasserRecipes.displayRecipes(Minecraft.getInstance().level));
        registration.addRecipes(HBMJeiRecipeTypes.PARTICLE_ACCELERATOR, ParticleAcceleratorRecipes.getAllRecipes());
        chemicalRecipes = com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeHandler.getRecipes();
        registration.addRecipes(HBMJeiRecipeTypes.PUREX, com.hbm.inventory.recipes.PUREXRecipes.INSTANCE.recipeOrderedList.stream()
                .map(com.hbm.inventory.recipes.ChemicalPlantRecipeView::of)
                .map(com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeWrapper::new).toList());
        registration.addRecipes(HBMJeiRecipeTypes.CHEMICAL_PLANT, chemicalRecipes);
        assemblyRecipes = AssemblyRecipeCard.getRecipes();
        registration.addRecipes(HBMJeiRecipeTypes.ASSEMBLY_MACHINE, assemblyRecipes);
        registration.addRecipes(HBMJeiRecipeTypes.ANVIL, AnvilRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.ANVIL_CONSTRUCTION, AnvilConstructionRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.PRESS, PressRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.BLAST_FURNACE, BlastFurnaceRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.COMBINATION_FURNACE, CombinationFurnaceRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.ROTARY_FURNACE, RotaryFurnaceRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.CRUCIBLE, CrucibleRecipeHandler.getRecipes());
        registration.addRecipes(SodiumBasinCategory.TYPE, java.util.List.of(SodiumBasinCategory.Exchange.values()));
        registration.addRecipes(HBMJeiRecipeTypes.CASTING, CastingRecipeHandler.getRecipes());
        registration.addRecipes(CastingRecipeCategory.STRAND, CastingRecipeHandler.getRecipes(true));
        registration.addRecipes(HBMJeiRecipeTypes.SOLDERING_STATION, SolderingStationRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.ARC_FURNACE, ArcFurnaceRecipeCategory.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.ARC_WELDER, ArcWelderRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.GAS_CENTRIFUGE, GasCentrifugeRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.LIQUEFACTOR, LiquefactorRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.MIXER, MixerRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.SOLIDIFIER, SolidifierRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.CRYSTALLIZER, CrystallizerRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.CENTRIFUGE, CentrifugeRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.AMMO_PRESS, AmmoPressRecipeHandler.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.REFINERY, RefineryRecipeCategory.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.FRACTION_TOWER, OilProcessingRecipeCategory.getFractionRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.CATALYTIC_CRACKER, OilProcessingRecipeCategory.getCrackingRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.HYDROTREATER, OilProcessingRecipeCategory.getHydroRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.RADIOLYSIS, OilProcessingRecipeCategory.getRadiolysisRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.VACUUM_DISTILL, OilProcessingRecipeCategory.getVacuumRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.COKER, OilProcessingRecipeCategory.getCokerRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.CATALYTIC_REFORMER, OilProcessingRecipeCategory.getReformingRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.INTAKE, IntakeRecipeCategory.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.BOILER, BoilerRecipeCategory.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.SOLAR_BOILER, BoilerRecipeCategory.getSolarRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.SHREDDER, ShredderRecipeCategory.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.ROCK_MILL, RockMillRecipeCategory.getRecipes());
        registration.addRecipes(HBMJeiRecipeTypes.COMPRESSOR, CompressorRecipeHandler.getRecipes());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (var machine : MACHINE_PROCESSES) registration.addRecipeCatalyst(machine.stack().get(), machine.type());
        for (var part : java.util.List.of(ModItems.PA_RFC, ModItems.PA_QUADRUPOLE, ModItems.PA_DIPOLE, ModItems.PA_DETECTOR)) {
            registration.addRecipeCatalyst(part.get().getDefaultInstance(), ACCELERATOR_COOLING.type());
        }
        registration.addRecipeCatalyst(ModItems.RBMK_STEAM_INLET.get().getDefaultInstance(), REASIM_PROCESS.type());
        registration.addRecipeCatalyst(ModItems.MACHINE_CHUNGUS_ITEM.get().getDefaultInstance(),
                INDUSTRIAL_TURBINE_PROCESS.type());
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_CONVEYOR_PRESS.get()), HBMJeiRecipeTypes.PRESS);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_FURNACE_BRICK.get()), mezz.jei.api.constants.RecipeTypes.SMELTING);
        registration.addRecipeCatalyst(ModItems.MACHINE_EPRESS_ITEM.get().getDefaultInstance(), HBMJeiRecipeTypes.PRESS);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_AUTOCRAFTER.get()),
                mezz.jei.api.constants.RecipeTypes.CRAFTING);
        registration.addRecipeCatalyst(ModItems.FURNACE_IRON.get().getDefaultInstance(), mezz.jei.api.constants.RecipeTypes.SMELTING);
        registration.addRecipeCatalyst(ModItems.FURNACE_STEEL.get().getDefaultInstance(), mezz.jei.api.constants.RecipeTypes.SMELTING);
        registration.addRecipeCatalyst(ModItems.MACHINE_ELECTRIC_FURNACE.get().getDefaultInstance(),
                mezz.jei.api.constants.RecipeTypes.SMELTING);
        registration.addRecipeCatalyst(ModItems.MACHINE_ASSEMBLY_FACTORY.get().getDefaultInstance(), HBMJeiRecipeTypes.ASSEMBLY_MACHINE);
        registration.addRecipeCatalyst(ModItems.MACHINE_CHEMICAL_FACTORY.get().getDefaultInstance(), HBMJeiRecipeTypes.CHEMICAL_PLANT);
        registration.addRecipeCatalyst(ModItems.MACHINE_DEUTERIUM_TOWER.get().getDefaultInstance(), DEUTERIUM_PROCESS.type());
        registration.addRecipeCatalyst(ModItems.MACHINE_CONDENSER_POWERED_ITEM.get().getDefaultInstance(),
                CONDENSER_PROCESS.type());
        registration.addRecipeCatalyst(ModItems.FUSION_BREEDER.get().getDefaultInstance(), OutgasserRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_CYCLOTRON.get()), HBMJeiRecipeTypes.CYCLOTRON);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.RBMK_OUTGASSER.get()), OutgasserRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.PA_DETECTOR.get()), HBMJeiRecipeTypes.PARTICLE_ACCELERATOR);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_PUREX.get()), HBMJeiRecipeTypes.PUREX);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_CHEMICAL_PLANT.get()), HBMJeiRecipeTypes.CHEMICAL_PLANT);
        registration.addRecipeCatalyst(ModItems.MACHINE_ASSEMBLY_MACHINE.get().getDefaultInstance(),
                HBMJeiRecipeTypes.ASSEMBLY_MACHINE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.ANVIL_IRON.get()), HBMJeiRecipeTypes.ANVIL);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.ANVIL_LEAD.get()), HBMJeiRecipeTypes.ANVIL);
        // Катализаторы сборки и разборки, включая стальную наковальню второго уровня.
        for (var anvil : com.hbm.integration.jei.anvil.AnvilJeiTiers.anvils()) {
            registration.addRecipeCatalyst(new ItemStack(anvil.get()), HBMJeiRecipeTypes.ANVIL_CONSTRUCTION);
        }
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_PRESS.get()), HBMJeiRecipeTypes.PRESS);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_BLAST_FURNACE.get()), HBMJeiRecipeTypes.BLAST_FURNACE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.FURNACE_COMBINATION.get()), HBMJeiRecipeTypes.COMBINATION_FURNACE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_ROTARY_FURNACE.get()), HBMJeiRecipeTypes.ROTARY_FURNACE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_CRUCIBLE.get()), HBMJeiRecipeTypes.CRUCIBLE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_CRUCIBLE.get()), HBMJeiRecipeTypes.CASTING);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.FOUNDRY_TANK.get()), SodiumBasinCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.FOUNDRY_MOLD.get()), HBMJeiRecipeTypes.CASTING);
        registration.addRecipeCatalyst(ModItems.MACHINE_STRAND_CASTER_ITEM.get().getDefaultInstance(), CastingRecipeCategory.STRAND);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_SOLDERING_STATION.get()), HBMJeiRecipeTypes.SOLDERING_STATION);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_REFINERY.get()), HBMJeiRecipeTypes.REFINERY);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_FRACTION_TOWER.get()), HBMJeiRecipeTypes.FRACTION_TOWER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_CATALYTIC_CRACKER.get()), HBMJeiRecipeTypes.CATALYTIC_CRACKER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_HYDROTREATER.get()), HBMJeiRecipeTypes.HYDROTREATER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_RADIOLYSIS.get()), HBMJeiRecipeTypes.RADIOLYSIS);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_VACUUM_DISTILL.get()), HBMJeiRecipeTypes.VACUUM_DISTILL);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_COKER.get()), HBMJeiRecipeTypes.COKER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_CATALYTIC_REFORMER.get()), HBMJeiRecipeTypes.CATALYTIC_REFORMER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_INTAKE.get()), HBMJeiRecipeTypes.INTAKE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_HEAT_BOILER.get()), HBMJeiRecipeTypes.BOILER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_INDUSTRIAL_BOILER.get()), HBMJeiRecipeTypes.BOILER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_SOLAR_BOILER.get()), HBMJeiRecipeTypes.SOLAR_BOILER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_SHREDDER.get()), HBMJeiRecipeTypes.SHREDDER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_ROCKMILL.get()), HBMJeiRecipeTypes.ROCK_MILL);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_COMPRESSOR.get()), HBMJeiRecipeTypes.COMPRESSOR);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_COMPRESSOR_COMPACT.get()), HBMJeiRecipeTypes.COMPRESSOR);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_ARC_FURNACE_LARGE.get()), HBMJeiRecipeTypes.ARC_FURNACE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_ARC_WELDER.get()), HBMJeiRecipeTypes.ARC_WELDER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_GAS_CENT.get()), HBMJeiRecipeTypes.GAS_CENTRIFUGE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_LIQUEFACTOR.get()), HBMJeiRecipeTypes.LIQUEFACTOR);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_MIXER.get()), HBMJeiRecipeTypes.MIXER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_SOLIDIFIER.get()), HBMJeiRecipeTypes.SOLIDIFIER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_CRYSTALLIZER.get()), HBMJeiRecipeTypes.CRYSTALLIZER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_CENTRIFUGE.get()), HBMJeiRecipeTypes.CENTRIFUGE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MACHINE_AMMO_PRESS.get()), HBMJeiRecipeTypes.AMMO_PRESS);
    }

    private static <S extends net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>>
    mezz.jei.api.gui.handlers.IGuiContainerHandler<S> ghostIngredientHandler(
            GhostLookup<S> lookup) {
        return new mezz.jei.api.gui.handlers.IGuiContainerHandler<>() {
            @Override
            public java.util.Optional<mezz.jei.api.runtime.IClickableIngredient<?>> getClickableIngredientUnderMouse(
                    S screen, double mouseX, double mouseY) {
                var hint = lookup.get(screen, mouseX, mouseY);
                if (hint == null || runtime == null) return java.util.Optional.empty();
                return runtime.getIngredientManager().createClickableIngredient(
                        mezz.jei.api.constants.VanillaTypes.ITEM_STACK, hint.stack(),
                        new net.minecraft.client.renderer.Rect2i(hint.x(), hint.y(), 16, 16), true)
                        .map(ingredient -> ingredient);
            }
        };
    }

    @FunctionalInterface
    private interface GhostLookup<S> {
        GhostIngredientHints.Hint get(S screen, double mouseX, double mouseY);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(GUIRBMKOutgasser.class, 82, 47, 13, 12, OutgasserRecipeCategory.TYPE);
        registration.addGuiContainerHandler(GUIMachineAssemblyMachine.class,
                ghostIngredientHandler(GUIMachineAssemblyMachine::getGhostIngredientAt));
        registration.addGuiContainerHandler(GUIMachineAssemblyFactory.class,
                ghostIngredientHandler(GUIMachineAssemblyFactory::getGhostIngredientAt));
        registration.addGuiContainerHandler(GUIMachineChemicalPlant.class,
                ghostIngredientHandler(GUIMachineChemicalPlant::getGhostIngredientAt));
        registration.addGuiContainerHandler(GUIMachineChemicalFactory.class,
                ghostIngredientHandler(GUIMachineChemicalFactory::getGhostIngredientAt));
        registration.addGuiContainerHandler(GUIParticleAccelerator.class,
                new mezz.jei.api.gui.handlers.IGuiContainerHandler<>() {
                    @Override
                    public @NotNull Collection<mezz.jei.api.gui.handlers.IGuiClickableArea> getGuiClickableAreas(
                            @NotNull GUIParticleAccelerator screen, double guiMouseX, double guiMouseY) {
                        int arrowY = switch (screen.getMenu().getModule()) {
                            case SOURCE -> 32;
                            case DETECTOR -> 34;
                            default -> -1;
                        };
                        if (arrowY < 0) return List.of();
                        return List.of(mezz.jei.api.gui.handlers.IGuiClickableArea.createBasic(
                                76, arrowY, 8, 11, HBMJeiRecipeTypes.PARTICLE_ACCELERATOR));
                    }
                });
        registration.addRecipeClickArea(GUIMachineChemicalPlant.class, 62, 126, 70, 16, HBMJeiRecipeTypes.CHEMICAL_PLANT);
        registration.addRecipeClickArea(GUIMachineAssemblyMachine.class, 62, 46, 16, 16, HBMJeiRecipeTypes.ASSEMBLY_MACHINE);
        registration.addRecipeClickArea(GUIAnvil.class, 35, 26, 18, 18, HBMJeiRecipeTypes.ANVIL);
        registration.addRecipeClickArea(GUIAnvil.class, 71, 26, 18, 18, HBMJeiRecipeTypes.ANVIL);
        registration.addRecipeClickArea(GUIMachineShredder.class, 63, 89, 34, 18, HBMJeiRecipeTypes.SHREDDER);
        registration.addRecipeClickArea(GUIRockMill.class, 62, 90, 70, 16, HBMJeiRecipeTypes.ROCK_MILL);
        registration.addRecipeClickArea(GUIMachinePress.class, 107, 35, 18, 18, HBMJeiRecipeTypes.PRESS);
        registration.addRecipeClickArea(GUIBlastFurnace.class, 111, 82, 20, 13, HBMJeiRecipeTypes.BLAST_FURNACE);
        registration.addRecipeClickArea(GUIFurnaceCombination.class, 54, 55, 18, 18, HBMJeiRecipeTypes.COMBINATION_FURNACE);
        registration.addRecipeClickArea(GUIMachineRotaryFurnace.class, 63, 26, 54, 18, HBMJeiRecipeTypes.ROTARY_FURNACE);
        registration.addRecipeClickArea(GUICrucible.class, 63, 0, 54, 16, HBMJeiRecipeTypes.CRUCIBLE);
        registration.addRecipeClickArea(GUIMachineSolderingStation.class, 72, 28, 33, 14, HBMJeiRecipeTypes.SOLDERING_STATION);
        registration.addRecipeClickArea(GUIMachineArcFurnaceLarge.class, 17, 36, 7, 70, HBMJeiRecipeTypes.ARC_FURNACE);
        registration.addRecipeClickArea(GUIMachineArcWelder.class, 72, 37, 33, 14, HBMJeiRecipeTypes.ARC_WELDER);
        registration.addRecipeClickArea(GUIMachineGasCent.class, 72, 37, 33, 14, HBMJeiRecipeTypes.GAS_CENTRIFUGE);
        registration.addRecipeClickArea(GUILiquefactor.class, 42, 17, 42, 35, HBMJeiRecipeTypes.LIQUEFACTOR);
        registration.addRecipeClickArea(GUIMachineRefinery.class, 30, 35, 32, 52, HBMJeiRecipeTypes.REFINERY);
        registration.addRecipeClickArea(GUIMixer.class, 71, 31, 52, 44, HBMJeiRecipeTypes.MIXER);
        registration.addRecipeClickArea(GUISolidifier.class, 42, 17, 42, 35, HBMJeiRecipeTypes.SOLIDIFIER);
        registration.addRecipeClickArea(GUICrystallizer.class, 80, 46, 26, 14, HBMJeiRecipeTypes.CRYSTALLIZER);
        registration.addRecipeClickArea(GUIMachineCentrifuge.class, 28, 20, 36, 26, HBMJeiRecipeTypes.CENTRIFUGE);
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        Collection<FluidColorIngredient> fluidIngredients = HBMFluidIngredients.getAllFluids();

        registration.register(
                FluidColorIngredient.TYPE,
                fluidIngredients,
                new FluidColorIngredient.Helper(),
                new FluidColorIngredient.Renderer()
        );

        Collection<MaterialIngredient> materialIngredients = new ArrayList<>();
        for (NTMMaterial material : Mats.orderedList) {
            materialIngredients.add(new MaterialIngredient(material, 144));
        }
        registration.register(
                MaterialIngredient.TYPE,
                materialIngredients,
                new MaterialIngredient.Helper(),
                new MaterialIngredient.Renderer()
        );
    }
}
