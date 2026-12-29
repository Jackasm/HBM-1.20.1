package com.hbm.main;

import com.hbm.advancements.ModCriteriaTriggers;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.fluid.ModFluids;
import com.hbm.config.*;
import com.hbm.creativetabs.HbmCreativeTabs;
import com.hbm.datagen.worldgen.MobSpawnBiomeModifier;
import com.hbm.datagen.worldgen.ModFeatures;
import com.hbm.datagen.worldgen.structure.ModStructurePieceTypes;
import com.hbm.datagen.worldgen.structure.ModStructureTypes;
import com.hbm.entity.ModEntities;
import com.hbm_addons.main.AddonRegistry;
import com.hbm.handler.ArmorResistanceHandler;
import com.hbm.handler.HazmatRegistry;
import com.hbm.handler.neutron.NeutronHandler;
import com.hbm.handler.pollution.PollutionCapability;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.radiation.RadiationCapability;
import com.hbm.handler.radiation.RadiationEvents;
import com.hbm.hazard.HazardRegistration;
import com.hbm.hazard.HazardRegistry;
import com.hbm.inventory.FluidContainerRegistry;
import com.hbm.inventory.container.ModContainers;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.*;
import com.hbm.itempool.ItemPool;
import com.hbm.items.*;
import com.hbm.items.tool.ItemTooling;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;

import com.hbm.network.PacketHandler;
import com.hbm.particle.ModParticles;
import com.hbm.potion.HbmPotion;
import com.hbm.sound.ModSounds;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.bomb.TileEntityNukeCustom;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.BuildInfo;
import com.hbm.util.RefStrings;
import net.minecraft.util.RandomSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.launch.MixinBootstrap;

import net.minecraft.world.level.GameRules;

import java.io.File;

import static com.hbm.util.RefStrings.MODID;

@Mod(MODID)
public class MainRegistry {

    public static final Logger logger = LogManager.getLogger(MODID);
    static {
        com.hbm.tileentity.machine.rbmk.RBMKDials.register();
    }

    public static final GameRules.Key<GameRules.BooleanValue> RBMK_REASIM_BOILERS =
            GameRules.register("dialReasimBoilers", GameRules.Category.MISC, GameRules.BooleanValue.create(false));

    public static final GameRules.Key<GameRules.BooleanValue> RBMK_PERMANENT_SCRAP =
            GameRules.register("dialEnablePermaScrap", GameRules.Category.MISC, GameRules.BooleanValue.create(true));

    public static final GameRules.Key<GameRules.BooleanValue> RBMK_MELTDOWN_OVERPRESSURE =
            GameRules.register("dialEnableMeltdownOverpressure", GameRules.Category.MISC, GameRules.BooleanValue.create(false));

    public static final GameRules.Key<GameRules.BooleanValue> RBMK_DISABLE_MELTDOWNS =
            GameRules.register("dialDisableMeltdowns", GameRules.Category.MISC, GameRules.BooleanValue.create(false));

    public static CommonProxy proxy;
    public static int generalOverride = 0;
    public static int polaroidID = 1;

    public static File configHbmDir;
    public static File configDir;


    public MainRegistry(FMLJavaModLoadingContext context) {

        logger.info("HBM Nuclear Tech Mod loading...");

        logger.info(BuildInfo.summary());

        proxy = ProxyFactory.create();

        // === РЕГИСТРАЦИЯ CALLBACK ДЛЯ ЧАНКОВ ===
        ForgeChunkManager.setForcedChunkLoadingCallback(MODID, com.hbm.entity.logic.ChunkTicketRecovery::validate);

        if(generalOverride > 0 && generalOverride < 19) {
            polaroidID = generalOverride;
        } else {
            RandomSource rand = RandomSource.create();
            do polaroidID = rand.nextInt(18) + 1;
            while (polaroidID == 4 || polaroidID == 9);
        }

        configDir = FMLPaths.CONFIGDIR.get().toFile();

        configHbmDir = new File(FMLPaths.CONFIGDIR.get().toFile(), RefStrings.MODID);
        if (!configHbmDir.exists() && !configHbmDir.mkdirs()) {
            logger.error("Failed to create config directory: {}", configHbmDir.getAbsolutePath());
        }

        IEventBus modEventBus = context.getModEventBus();

        MixinBootstrap.init();

        context.registerConfig(ModConfig.Type.COMMON, GeneralConfig.register(), "hbm-general.toml");
        context.registerConfig(ModConfig.Type.COMMON, WorldConfig.register(), "hbm-world.toml");
        context.registerConfig(ModConfig.Type.COMMON, RadiationConfig.register(), "hbm-radiation.toml");
        context.registerConfig(ModConfig.Type.COMMON, ToolConfig.register(), "hbm-tool.toml");
        context.registerConfig(ModConfig.Type.COMMON, VersatileConfig.register(), "hbm-versatile.toml");
        context.registerConfig(ModConfig.Type.COMMON, BombConfig.register(), "hbm-bomb.toml");
        context.registerConfig(ModConfig.Type.COMMON, PotionConfig.register(), "hbm-potion.toml");
        context.registerConfig(ModConfig.Type.COMMON, MobConfig.register(), "hbm-mob.toml");
        context.registerConfig(ModConfig.Type.SERVER, ServerConfig.register(), "hbm-server.toml");
        context.registerConfig(ModConfig.Type.CLIENT, ClientConfig.register(), "hbm-client.toml");
        context.registerConfig(ModConfig.Type.COMMON, StructureConfig.register(), "hbm-structures.toml");
        context.registerConfig(ModConfig.Type.COMMON, WeaponConfig.register(), "hbm-weapon.toml");

        modEventBus.addListener(this::registerBiomeModifierSerializers);

        ModFeatures.register(modEventBus);

        Fluids.HBM_FLUIDS.register(modEventBus);
        Fluids.HBM_FLUID_INSTANCES.register(modEventBus);

        ModItems.register(modEventBus);
        com.hbm.inventory.recipes.ContainerCraftingRecipes.SERIALIZERS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);

        ModAmmoItems.register(modEventBus);

        ModGunItems.register(modEventBus);
        ModArmorItems.register(modEventBus);
        ModToolItems.register(modEventBus);
        com.hbm.handler.ability.ToolLootModifier.SERIALIZERS.register(modEventBus);
        ModFluids.FLUID_TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);

        ModTileEntity.register(modEventBus);
        ModParticles.register(modEventBus);

        HbmPotion.EFFECTS.register(modEventBus);

        ModEntities.ENTITIES.register(modEventBus);

        ModContainers.MENUS.register(modEventBus);

        HbmCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);

        // Единственная нитка к аддонам: дальше они подписываются сами.
        // Слушатель ставится после этого же addListener, поэтому аддонские
        // пакеты регистрируются следом за основными.
        AddonRegistry.init(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent event) ->
                com.hbm.inventory.recipes.ArcFurnaceRecipes.registerFurnaceSmeltables(
                        event.getServer().getRecipeManager(), event.getServer().registryAccess()));

        MinecraftForge.EVENT_BUS.register(new NeutronHandler());

        HazardRegistry.register();

        MinecraftForge.EVENT_BUS.register(RadiationCapability.class);
        MinecraftForge.EVENT_BUS.register(new RadiationEvents());

        MinecraftForge.EVENT_BUS.register(PollutionCapability.class);
        MinecraftForge.EVENT_BUS.register(new PollutionHandler());

        ModSounds.SOUNDS.register(modEventBus);

        AnvilRecipes.updateSmithingTiersFromConfig();

        ModCriteriaTriggers.register();

        ModStructureTypes.STRUCTURE_TYPES.register(modEventBus);
        ModStructurePieceTypes.STRUCTURE_PIECE_TYPES.register(modEventBus);

        ModPaintings.register(modEventBus);

        logger.info("HBM Nuclear Tech Mod loaded!");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {

            GeneralConfig.load();
            ToolConfig.load();
            WorldConfig.load();
            RadiationConfig.load();
            StructureConfig.load();
            WeaponConfig.load();
            MobConfig.load();

            // hbmRadResist.json: файл, если он есть, заменяет встроенную таблицу брони
            HazmatRegistry.loadConfig();

            BulletConfigRegistry.initLate();
            BulletConfigRegistry.linkAllItems();
            FalloutConfigJSON.initialize();
            FluidContainerRegistry.register();
            ItemTooling.register();
            ArmorResistanceHandler.init();
            PacketHandler.register();

            AnvilRecipes.register();
            CentrifugeRecipes.register();
            GasCentrifugeRecipes.register();
            CombinationRecipes.register();
            CrucibleRecipes.register();
            Mats.registerMaterialEntries();
            RotaryFurnaceRecipes.register();
            SolderingRecipes.register();
            ArcWelderRecipes.register();
            ShredderRecipes.register();
            CrystallizerRecipes.register();
            AmmoPressRecipes.register();
            PedestalRecipes.register();
            FractionRecipes.register();
            CompressorRecipes.register();
            RefineryRecipes.register();
            CrackingRecipes.register();
            com.hbm.inventory.recipes.CokerRecipes.register();
            com.hbm.inventory.recipes.LiquefactionRecipes.register();
            com.hbm.inventory.recipes.MixerRecipes.registerDefaults();
            com.hbm.inventory.recipes.SolidificationRecipes.register();
            VacuumRefineryRecipes.register();
            HydrotreatingRecipes.register();
            ReformingRecipes.register();
            ArcFurnaceRecipes.init();
            ElectrolyserFluidRecipes.registerDefaults();
            ElectrolyserMetalRecipes.registerDefaults();
            ChemicalPlantRecipes.INSTANCE.initializeBuiltins();
            RockMillRecipes.INSTANCE.registerDefaults();
            PUREXRecipes.INSTANCE.initializeBuiltins();
            SuperComputerRecipes.INSTANCE.registerDefaults();
            PrecAssRecipes.INSTANCE.initializeBuiltins();
            AssemblyMachineRecipes.INSTANCE.initializeBuiltins();
            com.hbm.inventory.recipes.FusionRecipes.INSTANCE.registerDefaults();
            com.hbm.inventory.recipes.FluidBreederRecipes.INSTANCE.registerDefaults();
            com.hbm.inventory.recipes.OutgasserRecipes.INSTANCE.registerDefaults();
            com.hbm.inventory.recipes.PlasmaForgeRecipes.INSTANCE.registerDefaults();

            Fluids.init();

            HazardRegistration.registerAll();
            ArmorRegistry.registerAll();
            TileEntityNukeCustom.registerBombItems();

            ItemPool.initAll();
            com.hbm.saveddata.satellites.Satellite.register();


        });
    }

    private void registerBiomeModifierSerializers(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, helper -> helper.register("mob_spawn_biome_modifier", MobSpawnBiomeModifier.CODEC));
    }
}
