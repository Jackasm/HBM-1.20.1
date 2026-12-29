package com.hbm_addons.test;

import com.hbm.util.RefStrings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

@Mod.EventBusSubscriber(
    modid = RefStrings.MODID,
    bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class TestBootstrap {

    private static final int STARTUP_DELAY_TICKS = 200;

    private static final Map<String, BiFunction<ServerLevel, String, TestRunner>> SCENARIOS = new HashMap<>();

    static {
        SCENARIOS.put("hello", HelloTestRunner::new);
        SCENARIOS.put("world_currency", WorldCurrencyTestRunner::new);
        SCENARIOS.put("carry_containers", com.hbm_addons.carry.CarryContainersTestRunner::new);
        SCENARIOS.put("crucible_recipes", CrucibleRecipesTestRunner::new);
        SCENARIOS.put("foundry_molds", FoundryMoldTestRunner::new);
        SCENARIOS.put("foundry_overlap", FoundryOverlapTestRunner::new);
        SCENARIOS.put("field_harvest", FieldHarvestTestRunner::new);
        SCENARIOS.put("silex_recipes", SilexRecipesTestRunner::new);
        SCENARIOS.put("sedna_transform", SednaTransformTestRunner::new);
        SCENARIOS.put("b92", B92TestRunner::new);
        SCENARIOS.put("conveyor", ConveyorTestRunner::new);
        SCENARIOS.put("crane_splitter_reject", CraneSplitterRejectTestRunner::new);
        SCENARIOS.put("coke_oven_crane", CokeOvenCraneTestRunner::new);
        SCENARIOS.put("workbench_wave1", WorkbenchWaveOneTestRunner::new);
        SCENARIOS.put("energy_converters", EnergyConvertersTestRunner::new);
        SCENARIOS.put("anvil_special_operations", AnvilSpecialOperationsTestRunner::new);
        SCENARIOS.put("anvil_rename", AnvilRenameTestRunner::new);
        SCENARIOS.put("anvil_siren_recipes", AnvilSirenRecipesTestRunner::new);
        SCENARIOS.put("rock_mill_recipes", RockMillRecipesTestRunner::new);
        SCENARIOS.put("anvil_dependency_recipes", AnvilDependencyRecipesTestRunner::new);
        SCENARIOS.put("terminal_ui", TerminalTestRunner::new);
        SCENARIOS.put("terminal_ui_restart", TerminalTestRunner::new);
        SCENARIOS.put("terminal_ui_disabled", TerminalTestRunner::new);
        // #248: химический завод — производство, чертежи, сохранение, IO и демонтаж.
        SCENARIOS.put("assembly_machine", AssemblyMachineTestRunner::new);
        SCENARIOS.put("oredict", OreDictTestRunner::new);
        SCENARIOS.put("chemical_plant", ChemicalPlantTestRunner::new);
        SCENARIOS.put("mixer", MixerTestRunner::new);

        SCENARIOS.put("encounter_full", EncounterFullTestRunner::new);
        SCENARIOS.put("encounter_behavior", EncounterBehaviorTestRunner::new);

        // Radiation
        SCENARIOS.put("radiation_spread", RadiationSpreadTestRunner::new);
        // P3: active chunks may be served only once per server tick.
        SCENARIOS.put("radiation_scheduler_once", RadiationSchedulerOnceRunner::new);
        SCENARIOS.put("radiation_mass", RadiationMassTestRunner::new);
        SCENARIOS.put("radiation_decay", RadiationDecayTestRunner::new);
        SCENARIOS.put("ore_emission_parity", OreEmissionParityTestRunner::new);
        SCENARIOS.put("ore_reload", OreReloadTestRunner::new);
        SCENARIOS.put("radiation_nbt", RadiationNbtTestRunner::new);
        SCENARIOS.put("radiation_cost", RadiationCostTestRunner::new);

        // Fluids and networks
        SCENARIOS.put("fluids_registry", FluidsRegistryTestRunner::new);
        SCENARIOS.put("networks_blocks", NetworksBlocksTestRunner::new);
        SCENARIOS.put("network_transfer", NetworkTransferTestRunner::new);
        SCENARIOS.put("network_topology_bench", NetworkTopologyBenchRunner::new);
        SCENARIOS.put("fluid_network_lifecycle", FluidNetworkLifecycleTestRunner::new);

        // Armor
        SCENARIOS.put("armor_damage", ArmorDamageTestRunner::new);
        SCENARIOS.put("armor_classes", ArmorClassesTestRunner::new);

        // Версии: сравнение для уведомления об обновлении
        SCENARIOS.put("version_check", VersionCheckTestRunner::new);

        // Worldgen
        SCENARIOS.put("structures_scan", StructuresScanTestRunner::new);
        SCENARIOS.put("cleanup_overhang", CleanupOverhangTestRunner::new);
        // #341: шесть технических портов дуговой печи, доступ извне и поворот
        SCENARIOS.put("arc_furnace_ports", ArcFurnacePortsTestRunner::new);
        // #341: форма и порты электролизёра
        SCENARIOS.put("electrolyser_shape", ElectrolyserShapeTestRunner::new);
        // #341: логика электролизёра — жидкостный и металлический режимы
        SCENARIOS.put("electrolyser_logic", ElectrolyserLogicTestRunner::new);
        // #341: меню и переключение режимов электролизёра
        SCENARIOS.put("electrolyser_gui", ElectrolyserGuiTestRunner::new);
        // #341: рабочая логика дуговой печи — нагрев, прогресс, выход, расплав, NBT
        SCENARIOS.put("arc_furnace_logic", ArcFurnaceLogicTestRunner::new);
        // #341: наборы рецептов дуговой печи — явный список и залежи
        SCENARIOS.put("arc_furnace_recipes", ArcFurnaceRecipesTestRunner::new);
        // #300: второй такой же мультиблок рядом не должен ломать уже стоящий
        SCENARIOS.put("multiblock_neighbor", MultiblockNeighborTestRunner::new);
        // Диагностика: радиация в свежих чанках (туман)
        SCENARIOS.put("radiation_probe", RadiationProbeTestRunner::new);
        SCENARIOS.put("radiation_decay_probe", RadiationDecayProbeTestRunner::new);
        SCENARIOS.put("radiation_idle_decay", RadiationIdleDecayTestRunner::new);
        SCENARIOS.put("radiation_idle_reload", RadiationIdleReloadTestRunner::new);
        // #135: обзор мира — биомы по шуму, патчи генерации, отчёт world_survey.json
        SCENARIOS.put("world_survey", WorldSurveyTestRunner::new);
        // #156: обёртка ChunkBoundLevel гасит запись за пределы текущего чанка
        SCENARIOS.put("far_chunk_clip", FarChunkClipTestRunner::new);
        // #135: руды, гнейс и пузыри после перевода структур в Feature
        SCENARIOS.put("ore_bubbles", OreBubblesTestRunner::new);
        SCENARIOS.put("iron_bars", IronBarsTestRunner::new);
        SCENARIOS.put("structure_doors", StructureDoorsTestRunner::new);
        SCENARIOS.put("silo_scan", SiloScanTestRunner::new);
        SCENARIOS.put("atom_scan", AtomScanTestRunner::new);
        SCENARIOS.put("atom_fit", AtomFitTestRunner::new);
        SCENARIOS.put("worldgen_bench", WorldgenBenchTestRunner::new);
        // #144: bounded meteor craters by material and canopy penetration
        SCENARIOS.put("meteor_crater", MeteorCraterTestRunner::new);
        SCENARIOS.put("meteor_crabs", MeteorCrabTestRunner::new);
        SCENARIOS.put("meteor_dungeon", MeteorDungeonTestRunner::new);
        SCENARIOS.put("chunk_load_bench", ChunkLoadBenchTestRunner::new);
        SCENARIOS.put("structure_probe", StructureProbeTestRunner::new);
        SCENARIOS.put("atom_radiation", AtomRadiationTestRunner::new);
        SCENARIOS.put("locate_bench", LocateBenchTestRunner::new);
        SCENARIOS.put("reeds_scan", ReedsScanTestRunner::new);
        // #246: нефтяные залежи — генерация, объём, отсутствие истощённых блоков в свежем мире
        SCENARIOS.put("oil_scan", OilScanTestRunner::new);
        // #246 P1: бурильная основа — труба, залежь, истощение
        SCENARIOS.put("oil_drill", OilDrillTestRunner::new);
        // #246 P2: вышка — мультиблок 2x10x2, качает из залежи
        SCENARIOS.put("oil_well", OilWellTestRunner::new);
        SCENARIOS.put("oil_well_deposit", OilWellDepositTestRunner::new);
        // Oil well drilling toxic-gas parity: block ore tags and exhaust at coreY+10.
        SCENARIOS.put("oil_well_gas", OilWellGasTestRunner::new);
        // #246 P3: качалка — числа эталона и общая основа
        SCENARIOS.put("pumpjack", PumpjackTestRunner::new);
        // #246 P3: мультиблок качалки — регионы и цепочка до ядра
        SCENARIOS.put("pumpjack_block", PumpjackBlockTestRunner::new);
        SCENARIOS.put("pumpjack_map", PumpjackMapTestRunner::new);
        // #246 P4: нефтепереработка Oil 1 — фракции и сера
        SCENARIOS.put("refinery", RefineryTestRunner::new);
        // #246 P4: нагрев OIL -> HOTOIL теплом лавы
        SCENARIOS.put("hephaestus", HephaestusTestRunner::new);
        // #246 P4: нефтепереработка в мире — мультиблок и фракции
        SCENARIOS.put("refinery_world", RefineryWorldTestRunner::new);
        // #246 P5: крекинг — выходы и отработанный пар
        SCENARIOS.put("cracker", CrackerTestRunner::new);
        SCENARIOS.put("cracker_world", CrackerWorldTestRunner::new);
        SCENARIOS.put("place_probe", PlaceProbeTestRunner::new);
        SCENARIOS.put("vacuum_distill", VacuumDistillTestRunner::new);
        SCENARIOS.put("vacuum_world", VacuumWorldTestRunner::new);
        SCENARIOS.put("hydrotreater", HydrotreaterTestRunner::new);
        SCENARIOS.put("hydrotreater_world", HydrotreaterWorldTestRunner::new);
        SCENARIOS.put("reformer", ReformerTestRunner::new);
        SCENARIOS.put("reformer_world", ReformerWorldTestRunner::new);
        SCENARIOS.put("fraction_tower", FractionTowerTestRunner::new);
        SCENARIOS.put("oil_cycle", OilCycleTestRunner::new);
        SCENARIOS.put("ore_outgas", OreOutgasTestRunner::new);
        SCENARIOS.put("multiblock_safety", MultiblockSafetyTestRunner::new);
        // #347: вложенные safeRem и восстановление флага при исключении.
        SCENARIOS.put("safe_rem_nesting", SafeRemNestingTestRunner::new);
        // #293: внешние рёбра объединённой формы без швов между регионами.
        SCENARIOS.put("multiblock_outline", MultiblockOutlineTestRunner::new);
        SCENARIOS.put("placement_path", PlacementPathTestRunner::new);
        // #292: пилот старой прямоугольной формы — filled/highlight/extra/клик на 4 FACING
        SCENARIOS.put("dummy_shape_pilot", DummyShapePilotTestRunner::new);
        // #292: контракт добычи — ItemEntity, инвентарь, CREATIVE, doTileDrops, котёл
        SCENARIOS.put("dummy_drops", DummyDropsTestRunner::new);
        SCENARIOS.put("rbmk_core", RBMKCoreTestRunner::new);
        SCENARIOS.put("rbmk_fluids", RBMKFluidsTestRunner::new);
        SCENARIOS.put("rbmk_loading", RBMKLoadingTestRunner::new);
        SCENARIOS.put("rbmk_controls", RBMKControlsTestRunner::new);
        SCENARIOS.put("rbmk_channels", RBMKChannelsTestRunner::new);
        SCENARIOS.put("rbmk_lids", RBMKLidsTestRunner::new);
        SCENARIOS.put("rbmk_meltdown", RBMKMeltdownTestRunner::new);
        // Большая пусковая площадка: тикер, заряд, топливо под ракету, отсечение
        SCENARIOS.put("launch_pad_large", LaunchPadLargeTestRunner::new);
        SCENARIOS.put("blast_furnace", BlastFurnaceTestRunner::new);
        SCENARIOS.put("watz", WatzTestRunner::new);
        SCENARIOS.put("zirnox", ZirnoxTestRunner::new);
        SCENARIOS.put("volatile_creeper", VolatileCreeperTestRunner::new);
        SCENARIOS.put("zero_shift", ZeroShiftTestRunner::new);
        SCENARIOS.put("sedna_ammo", SednaAmmoTestRunner::new);
        SCENARIOS.put("pneumatic", PneumaticTestRunner::new);
        SCENARIOS.put("pneumatic_storage", PneumaticStorageTestRunner::new);
        SCENARIOS.put("pneumatic_devices", PneumaticDevicesTestRunner::new);
        SCENARIOS.put("pneumatic_unload", PneumaticUnloadTestRunner::new);
        SCENARIOS.put("sedna_repair", SednaRepairTestRunner::new);
        SCENARIOS.put("sedna_drill", SednaDrillTestRunner::new);
        SCENARIOS.put("sedna_pa", SednaPATestRunner::new);
        SCENARIOS.put("sedna_mods", SednaModsTestRunner::new);
        SCENARIOS.put("sedna_special", SednaSpecialTestRunner::new);
        SCENARIOS.put("gas_flare", GasFlareTestRunner::new);
        SCENARIOS.put("machine_intake", IntakeTestRunner::new);
        SCENARIOS.put("ammo_bags", AmmoBagsTestRunner::new);
        SCENARIOS.put("new_machine_recipes", NewMachineRecipesTestRunner::new);
        SCENARIOS.put("grenade_parity", GrenadeParityTestRunner::new);
        // Рецепты стержней и топлива: паритет с 1.7.10 RodRecipes — крафт из эталонных ингредиентов
        SCENARIOS.put("rod_recipes", RodRecipesTestRunner::new);
        SCENARIOS.put("pwr_structure", PWRStructureTestRunner::new);
        SCENARIOS.put("pwr_corium", PWRStructureTestRunner::new);
        // #111: давление в танках — таблица сжатия, сеттер и NBT
        SCENARIOS.put("compressor_pressure", CompressorPressureTestRunner::new);
        // #111: сам компрессор в мире — мультиблок, цикл, давление
        SCENARIOS.put("compressor_machine", CompressorMachineTestRunner::new);
        SCENARIOS.put("compressor_compact", CompressorCompactTestRunner::new);
        // #204: счётчик заглушек и осиротевших тегов при генерации
        SCENARIOS.put("dummy_blockentity", DummyBlockEntityTestRunner::new);
        // вспомогательный зонд палитры блоков (-Phbm.probe.x/y/z)
        SCENARIOS.put("block_probe", BlockProbeTestRunner::new);
        // 0.1.2: keep reed color variation aligned with crater grass biomes.
        SCENARIOS.put("reeds_biome_tint", ReedsBiomeTintTestRunner::new);
        // Растения, кроме камыша: грунт, вода, воздух, целостность половин
        SCENARIOS.put("plants_scan", PlantsScanTestRunner::new);
        SCENARIOS.put("tile_probe", TileProbeTestRunner::new);

        // Сеть
        SCENARIOS.put("rtty_place", RttyPlaceTestRunner::new);
        SCENARIOS.put("temporary_light", TemporaryLightTestRunner::new);
        SCENARIOS.put("rtty_torch", RttyTorchTestRunner::new);

        // Декоративные CT-блоки (#208)
        SCENARIOS.put("deco_ct", DecoCTTestRunner::new);
        // Остальные семейства CT: platemetal, катушки (#211)
        SCENARIOS.put("ct_families", CTFamiliesTestRunner::new);

        // Raw-руды: предмет, лут, плавка (#213)
        SCENARIOS.put("fluid_identifier", FluidIdentifierTestRunner::new);
        SCENARIOS.put("wood_burner", WoodBurnerTestRunner::new);
        SCENARIOS.put("raw_ores", RawOresTestRunner::new);
        // Глифиды: точка спавна из улья — опора и два свободных блока
        SCENARIOS.put("glyphid_spawn", GlyphidSpawnTestRunner::new);
        // Bobblehead: ровно один дроп и он с типом (хотфикс 0.1.1)
        SCENARIOS.put("bobble_loot", BobbleLootTestRunner::new);
        // release-0.1.2: bullets detonate landmines without changing TNT inheritance
        SCENARIOS.put("mine_shot", MineShotTestRunner::new);
        // #460: светильники — крепление, лучи, препятствия, сигнал, демонтаж, окраска
        SCENARIOS.put("spotlight", SpotlightTestRunner::new);
        // #460: цена массового переключения ламп по датчику освещённости
        SCENARIOS.put("spotlight_toggle", SpotlightToggleTestRunner::new);
        // #460: то же для галогенных ламп с лучом 32 клетки
        SCENARIOS.put("spotlight_toggle_beam", SpotlightToggleTestRunner::new);
        // #460: датчик освещённости — день, ночь, крыша, ручной режим
        SCENARIOS.put("spotlight_dark", SpotlightDarkTestRunner::new);
        // 0.1.2: TorEx colour/rotation parity with the original 1.7.10 effect.
        SCENARIOS.put("torex_visual", TorexVisualTestRunner::new);
        // 0.1.2: persistent crater biome, signed fallout chunks, surface RADs.
        SCENARIOS.put("crater_fallout", CraterFalloutTestRunner::new);
        // 0.1.2: three streamed OGG variants of the crater biome music.
        SCENARIOS.put("crater_music", CraterMusicTestRunner::new);
        // Crater RAD/s also affects mobs (original 1.7.10 behavior).
        SCENARIOS.put("crater_mob_radiation", CraterBiomeMobRadiationTestRunner::new);
        // 0.1.2 launch pad: distant observers receive visual slot state on chunk tracking.
        SCENARIOS.put("launchpad_visual_sync", LaunchPadVisualSyncTestRunner::new);
        // Руины: wand_loot заменяется на целевой блок, а не остаётся заглушкой
        SCENARIOS.put("ruin_loot", RuinLootTestRunner::new);
        SCENARIOS.put("ruin_shape", RuinShapeTestRunner::new);
        // SCENARIOS.put("radiation_basic", RadiationBasicTestRunner::new);
        // SCENARIOS.put("radiation_nbt", RadiationNbtTestRunner::new);
        // SCENARIOS.put("radiation_player", RadiationPlayerTestRunner::new);
    }

    private static TestRunner activeRunner = null;
    private static boolean initialized = false;
    private static int startupTicks = 0;
    private static boolean debugLogged = false;
    private static boolean chunksForced = false;

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        String scenario = System.getProperty("hbm.test");

        if (!debugLogged) {
            debugLogged = true;
            System.out.println("HBM_TEST_INFO: hbm.test=" + scenario);
        }

        if (scenario == null || scenario.isEmpty()) return;

        if (!initialized) {
            startupTicks++;
            if (startupTicks < STARTUP_DELAY_TICKS) return;

            initialized = true;
            MinecraftServer server = event.getServer();

            BiFunction<ServerLevel, String, TestRunner> factory = SCENARIOS.get(scenario);
            if (factory == null) {
                System.out.println("HBM_TEST_RESULT: FAIL " + scenario + " unknown_scenario");
                TestJsonWriter.writeFailure(scenario, "unknown_scenario",
                        "Available: " + SCENARIOS.keySet());
                flushAndHalt(1);
                return;
            }

            ServerLevel overworld = server.overworld();

            // Р В¤Р С•РЎР‚РЎРѓР С‘РЎР‚РЎС“Р ВµР С РЎвЂЎР В°Р Р…Р С”Р С‘: РЎРѓР С—Р В°Р Р†Р Р… (0,0) Р’В± 2 Р С‘ РЎС“Р Т‘Р В°Р В»РЎвЂР Р…Р Р…РЎвЂ№Р Вµ РЎвЂљР С•РЎвЂЎР С”Р С‘ (1000,1000), (5000,5000)
            if (!chunksForced) {
                chunksForced = true;
                for (int cx = -2; cx <= 2; cx++) {
                    for (int cz = -2; cz <= 2; cz++) {
                        overworld.setChunkForced(cx, cz, true);
                    }
                }
                overworld.setChunkForced(62, 62, true);
                overworld.setChunkForced(312, 312, true);
                System.out.println("HBM_TEST_INFO: chunks_forced=true");
            }

            activeRunner = factory.apply(overworld, scenario);
            System.out.println("HBM_TEST_INFO: starting_scenario=" + scenario);
            return;
        }

        if (activeRunner != null) {
            try {
                boolean finished = activeRunner.tick(event.getServer());
                if (finished) {
                    int exitCode = activeRunner.isPassed() ? 0 : 1;
                    flushAndHalt(exitCode);
                }
            } catch (Throwable t) {
                System.out.println("HBM_TEST_RESULT: FAIL " +
                        activeRunner.getScenarioName() + " exception_" + t.getClass().getSimpleName());
                TestJsonWriter.writeFailure(activeRunner.getScenarioName(),
                        "exception_" + t.getClass().getSimpleName(),
                        t.toString());
                t.printStackTrace(System.out);
                flushAndHalt(1);
            }
        }
    }

    private static void flushAndHalt(int exitCode) {
        System.out.flush();
        System.err.flush();
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
        System.out.println("HBM_TEST_INFO: halting_with_code=" + exitCode);
        System.out.flush();
        Runtime.getRuntime().halt(exitCode);
    }
}
