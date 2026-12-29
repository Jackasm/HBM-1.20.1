package com.hbm_addons.config;

/** Стабильная маска сетевого протокола. Номера битов не переупорядочивать. */
public final class AddonFeatureFlags {
    public static final int MASTER = 1 << 0;
    public static final int CAP_TRADING = 1 << 1;
    public static final int COMBINED_CONDUITS = 1 << 2;
    public static final int MACHINE_STORAGE = 1 << 3;
    public static final int COLORED_LIGHTING = 1 << 4;
    public static final int SPOTLIGHT_EXTENSIONS = 1 << 5;
    public static final int HELD_TORCH_LIGHT = 1 << 6;
    public static final int CONVEYOR_EXTENSIONS = 1 << 7;
    public static final int CRATE_KEEP_CONTENTS = 1 << 8;
    public static final int CARGO_CONTAINERS = 1 << 9;
    public static final int ENCOUNTERS = 1 << 10;
    public static final int CARRY_CONTAINERS = 1 << 11;
    public static final int QUESTS = 1 << 12;
    public static final int QUEST_OVERLAY = 1 << 13;
    public static final int ALL = (1 << 14) - 1;

    private AddonFeatureFlags() {}

    public static int bit(boolean enabled, int flag) { return enabled ? flag : 0; }

    public static boolean has(int mask, int flag) { return (mask & flag) != 0; }

    public static int resolve(int mask) {
        mask &= ALL;
        if (!has(mask, MASTER)) return 0;
        if (!has(mask, QUESTS)) mask &= ~QUEST_OVERLAY;
        return mask;
    }
}
