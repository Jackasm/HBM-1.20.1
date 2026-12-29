package com.hbm_addons.config;

import static com.hbm_addons.config.AddonFeatureFlags.*;

/** Проверяется без Forge/Minecraft: вся матрица мастер-флага и зависимостей. */
public final class AddonFeatureFlagsTest {
    public static void main(String[] args) {
        int checked = 0;
        for (int mask = 0; mask <= ALL; mask++) {
            int resolved = resolve(mask);
            int expected = (mask & MASTER) == 0 ? 0
                    : (mask & QUESTS) == 0 ? mask & ~QUEST_OVERLAY : mask;
            if (resolved != expected || resolve(resolved) != resolved
                    || resolve(mask | (1 << 30)) != resolved)
                throw new AssertionError("mask=" + mask + ", expected=" + expected + ", actual=" + resolved);
            checked++;
        }
        // OFF не изменяет индивидуальную конфигурацию при повторном ON.
        int raw = ALL & ~CARGO_CONTAINERS & ~QUESTS & ~ENCOUNTERS;
        if (resolve(raw & ~MASTER) != 0 || resolve(raw | MASTER) != (raw & ~QUEST_OVERLAY))
            throw new AssertionError("master round trip");
        System.out.println("HBM_ADDON_FLAGS: PASS " + checked + " masks");
    }
}
