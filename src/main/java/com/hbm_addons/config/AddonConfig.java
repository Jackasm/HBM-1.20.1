package com.hbm_addons.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Конфиг аддонов порта (hbm-addons.toml).
 *
 * <p>Сверху — общий рубильник, ниже — по секции на каждое дополнение.
 * Чтобы добавить новое дополнение: завести секцию, флаг {@code enabled}
 * и поле в {@link #load()}, которое скрещивает его с рубильником.</p>
 */
public class AddonConfig {

    // --- рубильник ---
    public static ForgeConfigSpec.BooleanValue ENABLE_ADDONS;
    public static ForgeConfigSpec.BooleanValue ENABLE_CAP_TRADING;

    public static ForgeConfigSpec.BooleanValue ENABLE_COMBINED_CONDUITS;
    public static volatile boolean enableCombinedConduits = true;
    public static ForgeConfigSpec.BooleanValue ENABLE_MACHINE_STORAGE_UPGRADE;
    public static volatile boolean enableMachineStorageUpgrade = true;
    public static ForgeConfigSpec.BooleanValue ENABLE_COLORED_LIGHTING;
    public static volatile boolean enableColoredLighting = true;
    public static ForgeConfigSpec.BooleanValue ENABLE_SPOTLIGHT_EXTENSIONS;
    public static volatile boolean enableSpotlightExtensions = true;
    public static ForgeConfigSpec.BooleanValue ENABLE_HELD_TORCH_LIGHT;
    public static volatile boolean enableHeldTorchLight = true;
    public static ForgeConfigSpec.BooleanValue ENABLE_CONVEYOR_EXTENSIONS;
    public static volatile boolean enableConveyorExtensions = true;
    public static ForgeConfigSpec.BooleanValue ENABLE_CRATE_KEEP_CONTENTS;
    public static volatile boolean enableCrateKeepContents = true;
    public static ForgeConfigSpec.BooleanValue ENABLE_CARGO_CONTAINERS;
    public static volatile boolean enableCargoContainers = false;

    // --- encounters ---
    public static ForgeConfigSpec.BooleanValue ENABLE_ENCOUNTERS;
    public static ForgeConfigSpec.IntValue ENCOUNTER_DELAY;
    public static ForgeConfigSpec.IntValue ENCOUNTER_CHANCE;
    public static ForgeConfigSpec.IntValue ENCOUNTER_MIN_DIST;
    public static ForgeConfigSpec.IntValue ENCOUNTER_MAX_DIST;
    public static ForgeConfigSpec.IntValue ENCOUNTER_GROUP_MIN;
    public static ForgeConfigSpec.IntValue ENCOUNTER_GROUP_MAX;
    public static ForgeConfigSpec.DoubleValue ENCOUNTER_FRIENDLY_BASE_CHANCE;
    public static ForgeConfigSpec.DoubleValue ENCOUNTER_HOSTILE_PER_KILL;
    public static ForgeConfigSpec.IntValue ENCOUNTER_HOSTILE_DECAY_TICKS;
    public static ForgeConfigSpec.BooleanValue ENCOUNTER_DAY_ONLY;
    public static ForgeConfigSpec.BooleanValue ENCOUNTER_SURFACE_ONLY;
    public static ForgeConfigSpec.DoubleValue ENCOUNTER_HOSTILE_MAX;
    public static ForgeConfigSpec.IntValue ENCOUNTER_VIEW_RADIUS;
    public static ForgeConfigSpec.IntValue ENCOUNTER_MAX_GROUPS;
    public static ForgeConfigSpec.IntValue ENCOUNTER_DESPAWN_TICKS;

    public static ForgeConfigSpec.BooleanValue ENABLE_CARRY_CONTAINERS;
    public static volatile boolean enableCarryContainers = true;
    public static ForgeConfigSpec.DoubleValue CARRY_DISTANCE;
    public static double carryDistance = 6D;
    public static ForgeConfigSpec.DoubleValue CARRY_EMPTY_SLOWDOWN;
    public static ForgeConfigSpec.DoubleValue CARRY_FULL_SLOWDOWN;
    public static ForgeConfigSpec.BooleanValue CARRY_SLOW_IN_CREATIVE;
    public static double carryEmptySlowdown = .15D;
    public static double carryFullSlowdown = .55D;
    public static boolean carrySlowInCreative = false;

    // --- quests ---
    public static ForgeConfigSpec.BooleanValue ENABLE_QUESTS;
    public static ForgeConfigSpec.BooleanValue ENABLE_QUEST_OVERLAY;
    public static ForgeConfigSpec.IntValue MAX_ACTIVE_QUESTS;

    // --- публичные значения (заполняются в load()) ---
    /** Общий рубильник. false — аддон не делает вообще ничего. */
    public static volatile boolean enableAddons = true;
    public static volatile boolean enableCapTrading = true;

    /** Уже с учётом рубильника: false, если выключен мастер или сама секция. */
    public static volatile boolean enableEncounters = false;
    public static volatile boolean enableQuests = false;
    public static volatile boolean enableQuestOverlay = false;

    public static int maxActiveQuests = 10;

    public static int encounterDelay = 60 * 20 * 5;
    public static int encounterChance = 4;
    public static int encounterMinDist = 12;
    public static int encounterMaxDist = 28;
    public static int encounterGroupMin = 1;
    public static int encounterGroupMax = 3;
    public static double encounterFriendlyBaseChance = 0.7D;
    public static double encounterHostilePerKill = 0.08D;
    public static int encounterHostileDecayTicks = 20 * 60 * 10;
    public static boolean encounterDayOnly = false;
    public static boolean encounterSurfaceOnly = true;
    public static double encounterHostileMax = 0.95D;
    public static int encounterViewRadius = 96;
    public static int encounterMaxGroups = 3;
    public static int encounterDespawnTicks = 100;

    public static ForgeConfigSpec register() {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("HBM Port addons").push("addons");

        ENABLE_ADDONS = b.comment("Общий выключатель авторских механик")
                .define("enableAddons", true);

        b.push("capTrading");
        ENABLE_CAP_TRADING = b.comment("Альтернативные сделки за крышки у ванильных жителей и странствующего торговца")
                .define("enabled", true);
        b.pop();

        b.push("combinedConduits");
        ENABLE_COMBINED_CONDUITS = b.comment("Комбинированные кондуиты").define("enabled", true);
        b.pop();

        b.push("machineStorageUpgrade");
        ENABLE_MACHINE_STORAGE_UPGRADE = b.comment("Дополнительное хранилище машин").define("enabled", true);
        b.pop();

        b.push("coloredLighting");
        ENABLE_COLORED_LIGHTING = b.comment("Цветное освещение").define("enabled", true);
        b.pop();

        b.push("spotlightExtensions");
        ENABLE_SPOTLIGHT_EXTENSIONS = b.comment("Расширенные режимы прожекторов").define("enabled", true);
        b.pop();

        b.push("heldTorchLight");
        ENABLE_HELD_TORCH_LIGHT = b.comment("Динамическое освещение факелом в руке").define("enabled", true);
        b.pop();

        b.push("conveyorExtensions");
        ENABLE_CONVEYOR_EXTENSIONS = b.comment("Авторские расширения конвейеров").define("enabled", true);
        b.pop();

        b.push("crateKeepContents");
        ENABLE_CRATE_KEEP_CONTENTS = b.comment("Сохранение содержимого ящиков").define("enabled", true);
        b.pop();

        b.push("cargoContainers");
        ENABLE_CARGO_CONTAINERS = b.comment("Грузовые контейнеры повышенной вместимости (экспериментальная механика)").define("enabled", false);
        b.pop();

        b.comment("Random encounters: wandering traders with their own goals and reputation")
                .push("encounters");

        ENABLE_ENCOUNTERS = b.comment("Enable this addon")
                .define("enabled", false);

        ENCOUNTER_DELAY = b.comment("World ticks between encounter checks")
                .defineInRange("encounterDelay", 60 * 20 * 5, 1, Integer.MAX_VALUE);

        ENCOUNTER_CHANCE = b.comment("1:x chance per check to spawn an encounter")
                .defineInRange("encounterChance", 4, 1, Integer.MAX_VALUE);

        ENCOUNTER_MIN_DIST = b.comment("Minimum spawn distance from player")
                .defineInRange("encounterMinDist", 12, 4, 128);

        ENCOUNTER_MAX_DIST = b.comment("Maximum spawn distance from player")
                .defineInRange("encounterMaxDist", 28, 4, 256);

        ENCOUNTER_GROUP_MIN = b.comment("Minimum group size")
                .defineInRange("encounterGroupMin", 1, 1, 16);

        ENCOUNTER_GROUP_MAX = b.comment("Maximum group size")
                .defineInRange("encounterGroupMax", 3, 1, 16);

        ENCOUNTER_FRIENDLY_BASE_CHANCE = b.comment("Base chance for friendly (0.0-1.0)")
                .defineInRange("encounterFriendlyBaseChance", 0.7D, 0.0D, 1.0D);

        ENCOUNTER_HOSTILE_PER_KILL = b.comment("Hostile chance added per friendly kill")
                .defineInRange("encounterHostilePerKill", 0.08D, 0.0D, 1.0D);

        ENCOUNTER_HOSTILE_DECAY_TICKS = b.comment("Ticks before one kill is forgiven")
                .defineInRange("encounterHostileDecayTicks", 20 * 60 * 10, 1, Integer.MAX_VALUE);

        ENCOUNTER_DAY_ONLY = b.comment("Only spawn during day")
                .define("encounterDayOnly", false);

        ENCOUNTER_SURFACE_ONLY = b.comment("Only spawn on surface")
                .define("encounterSurfaceOnly", true);

        ENCOUNTER_HOSTILE_MAX = b.comment("Upper cap for hostile chance")
                .defineInRange("encounterHostileMax", 0.95D, 0.0D, 1.0D);

        ENCOUNTER_VIEW_RADIUS = b.comment("View radius used for spawn/despawn (blocks)")
                .defineInRange("encounterViewRadius", 96, 32, 256);

        ENCOUNTER_MAX_GROUPS = b.comment("Max concurrent encounter groups per level")
                .defineInRange("encounterMaxGroups", 3, 1, 16);

        ENCOUNTER_DESPAWN_TICKS = b.comment("Ticks out of all players' view before despawn")
                .defineInRange("encounterDespawnTicks", 100, 20, 1200);

        b.pop();

        b.push("carryContainers");
        ENABLE_CARRY_CONTAINERS = b.comment("Разрешить перенос контейнеров").define("enabled", true);
        CARRY_DISTANCE = b.comment("Maximum carry interaction distance").defineInRange("maxDistance", 6D, 1D, 16D);
        CARRY_EMPTY_SLOWDOWN = b.comment("Movement speed fraction lost when carrying an empty container")
                .defineInRange("emptySlowdown", .15D, 0D, .95D);
        CARRY_FULL_SLOWDOWN = b.comment("Movement speed fraction lost when carrying a full container (at least emptySlowdown)")
                .defineInRange("fullSlowdown", .55D, 0D, .95D);
        CARRY_SLOW_IN_CREATIVE = b.comment("Apply carrying slowdown in creative mode").define("slowInCreative", false);
        b.pop();

        b.comment("Quests: the quest book, HUD and the guide-book integration")
                .push("quests");

        ENABLE_QUESTS = b.comment("Enable this addon")
                .define("enabled", false);

        ENABLE_QUEST_OVERLAY = b.comment("Show the quest HUD")
                .define("enableOverlay", true);

        MAX_ACTIVE_QUESTS = b.comment("Maximum number of active quests a player can have")
                .defineInRange("maxActiveQuests", 10, 1, 50);

        b.pop();

        b.pop();

        return b.build();
    }

    /** Эффективные флаги, отправляемые сервером клиенту. TOML не изменяется. */
    public static int featureMask() {
        return AddonFeatureFlags.resolve(
                AddonFeatureFlags.bit(enableAddons, AddonFeatureFlags.MASTER)
                | AddonFeatureFlags.bit(enableCapTrading, AddonFeatureFlags.CAP_TRADING)
                | AddonFeatureFlags.bit(enableCombinedConduits, AddonFeatureFlags.COMBINED_CONDUITS)
                | AddonFeatureFlags.bit(enableMachineStorageUpgrade, AddonFeatureFlags.MACHINE_STORAGE)
                | AddonFeatureFlags.bit(enableColoredLighting, AddonFeatureFlags.COLORED_LIGHTING)
                | AddonFeatureFlags.bit(enableSpotlightExtensions, AddonFeatureFlags.SPOTLIGHT_EXTENSIONS)
                | AddonFeatureFlags.bit(enableHeldTorchLight, AddonFeatureFlags.HELD_TORCH_LIGHT)
                | AddonFeatureFlags.bit(enableConveyorExtensions, AddonFeatureFlags.CONVEYOR_EXTENSIONS)
                | AddonFeatureFlags.bit(enableCrateKeepContents, AddonFeatureFlags.CRATE_KEEP_CONTENTS)
                | AddonFeatureFlags.bit(enableCargoContainers, AddonFeatureFlags.CARGO_CONTAINERS)
                | AddonFeatureFlags.bit(enableEncounters, AddonFeatureFlags.ENCOUNTERS)
                | AddonFeatureFlags.bit(enableCarryContainers, AddonFeatureFlags.CARRY_CONTAINERS)
                | AddonFeatureFlags.bit(enableQuests, AddonFeatureFlags.QUESTS)
                | AddonFeatureFlags.bit(enableQuestOverlay, AddonFeatureFlags.QUEST_OVERLAY));
    }

    /** Применяет только значения времени исполнения, не меняет ForgeConfigSpec. */
    public static void applyFeatureMask(int mask) {
        mask = AddonFeatureFlags.resolve(mask);
        enableAddons = AddonFeatureFlags.has(mask, AddonFeatureFlags.MASTER);
        enableCapTrading = AddonFeatureFlags.has(mask, AddonFeatureFlags.CAP_TRADING);
        enableCombinedConduits = AddonFeatureFlags.has(mask, AddonFeatureFlags.COMBINED_CONDUITS);
        enableMachineStorageUpgrade = AddonFeatureFlags.has(mask, AddonFeatureFlags.MACHINE_STORAGE);
        enableColoredLighting = AddonFeatureFlags.has(mask, AddonFeatureFlags.COLORED_LIGHTING);
        enableSpotlightExtensions = AddonFeatureFlags.has(mask, AddonFeatureFlags.SPOTLIGHT_EXTENSIONS);
        enableHeldTorchLight = AddonFeatureFlags.has(mask, AddonFeatureFlags.HELD_TORCH_LIGHT);
        enableConveyorExtensions = AddonFeatureFlags.has(mask, AddonFeatureFlags.CONVEYOR_EXTENSIONS);
        enableCrateKeepContents = AddonFeatureFlags.has(mask, AddonFeatureFlags.CRATE_KEEP_CONTENTS);
        enableCargoContainers = AddonFeatureFlags.has(mask, AddonFeatureFlags.CARGO_CONTAINERS);
        enableEncounters = AddonFeatureFlags.has(mask, AddonFeatureFlags.ENCOUNTERS);
        enableCarryContainers = AddonFeatureFlags.has(mask, AddonFeatureFlags.CARRY_CONTAINERS);
        enableQuests = AddonFeatureFlags.has(mask, AddonFeatureFlags.QUESTS);
        enableQuestOverlay = AddonFeatureFlags.has(mask, AddonFeatureFlags.QUEST_OVERLAY);
    }

    public static void load() {
        applyFeatureMask(
                AddonFeatureFlags.bit(ENABLE_ADDONS.get(), AddonFeatureFlags.MASTER)
                | AddonFeatureFlags.bit(ENABLE_CAP_TRADING.get(), AddonFeatureFlags.CAP_TRADING)
                | AddonFeatureFlags.bit(ENABLE_COMBINED_CONDUITS.get(), AddonFeatureFlags.COMBINED_CONDUITS)
                | AddonFeatureFlags.bit(ENABLE_MACHINE_STORAGE_UPGRADE.get(), AddonFeatureFlags.MACHINE_STORAGE)
                | AddonFeatureFlags.bit(ENABLE_COLORED_LIGHTING.get(), AddonFeatureFlags.COLORED_LIGHTING)
                | AddonFeatureFlags.bit(ENABLE_SPOTLIGHT_EXTENSIONS.get(), AddonFeatureFlags.SPOTLIGHT_EXTENSIONS)
                | AddonFeatureFlags.bit(ENABLE_HELD_TORCH_LIGHT.get(), AddonFeatureFlags.HELD_TORCH_LIGHT)
                | AddonFeatureFlags.bit(ENABLE_CONVEYOR_EXTENSIONS.get(), AddonFeatureFlags.CONVEYOR_EXTENSIONS)
                | AddonFeatureFlags.bit(ENABLE_CRATE_KEEP_CONTENTS.get(), AddonFeatureFlags.CRATE_KEEP_CONTENTS)
                | AddonFeatureFlags.bit(ENABLE_CARGO_CONTAINERS.get(), AddonFeatureFlags.CARGO_CONTAINERS)
                | AddonFeatureFlags.bit(ENABLE_ENCOUNTERS.get(), AddonFeatureFlags.ENCOUNTERS)
                | AddonFeatureFlags.bit(ENABLE_CARRY_CONTAINERS.get(), AddonFeatureFlags.CARRY_CONTAINERS)
                | AddonFeatureFlags.bit(ENABLE_QUESTS.get(), AddonFeatureFlags.QUESTS)
                | AddonFeatureFlags.bit(ENABLE_QUEST_OVERLAY.get(), AddonFeatureFlags.QUEST_OVERLAY));
        carryDistance = CARRY_DISTANCE.get();
        carryEmptySlowdown = CARRY_EMPTY_SLOWDOWN.get();
        carryFullSlowdown = CARRY_FULL_SLOWDOWN.get();
        carrySlowInCreative = CARRY_SLOW_IN_CREATIVE.get();

        maxActiveQuests = MAX_ACTIVE_QUESTS.get();

        encounterDelay = ENCOUNTER_DELAY.get();
        encounterChance = ENCOUNTER_CHANCE.get();
        encounterMinDist = ENCOUNTER_MIN_DIST.get();
        encounterMaxDist = ENCOUNTER_MAX_DIST.get();
        encounterGroupMin = ENCOUNTER_GROUP_MIN.get();
        encounterGroupMax = ENCOUNTER_GROUP_MAX.get();
        encounterFriendlyBaseChance = ENCOUNTER_FRIENDLY_BASE_CHANCE.get();
        encounterHostilePerKill = ENCOUNTER_HOSTILE_PER_KILL.get();
        encounterHostileDecayTicks = ENCOUNTER_HOSTILE_DECAY_TICKS.get();
        encounterDayOnly = ENCOUNTER_DAY_ONLY.get();
        encounterSurfaceOnly = ENCOUNTER_SURFACE_ONLY.get();
        encounterHostileMax = ENCOUNTER_HOSTILE_MAX.get();
        encounterViewRadius = ENCOUNTER_VIEW_RADIUS.get();
        encounterMaxGroups = ENCOUNTER_MAX_GROUPS.get();
        encounterDespawnTicks = ENCOUNTER_DESPAWN_TICKS.get();
    }
}
