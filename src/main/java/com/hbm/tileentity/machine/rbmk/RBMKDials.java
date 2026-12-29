package com.hbm.tileentity.machine.rbmk;

import net.minecraft.util.Mth;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

public final class RBMKDials {
    public static final GameRules.Key<GameRules.IntegerValue> PASSIVE_COOLING = integer("dialPassiveCoolingMilli", 2500);
    public static final GameRules.Key<GameRules.IntegerValue> INNER_COOLING = integer("dialPassiveCoolingInnerMilli", 100);
    public static final GameRules.Key<GameRules.IntegerValue> COLUMN_FLOW = integer("dialColumnHeatFlowMilli", 200);
    public static final GameRules.Key<GameRules.IntegerValue> DIFFUSION = integer("dialDiffusionModMilli", 1000);
    public static final GameRules.Key<GameRules.IntegerValue> HEAT_PROVISION = integer("dialHeatProvisionMilli", 200);
    public static final GameRules.Key<GameRules.IntegerValue> BOILER_COST = integer("dialBoilerHeatConsumptionMilli", 100);
    public static final GameRules.Key<GameRules.IntegerValue> CONTROL_SPEED = integer("dialControlSpeedMilli", 1000);
    public static final GameRules.Key<GameRules.IntegerValue> REACTIVITY = integer("dialReactivityModMilli", 1000);
    public static final GameRules.Key<GameRules.IntegerValue> OUTGASSER_SPEED = integer("dialOutgasserSpeedModMilli", 1000);
    public static final GameRules.Key<GameRules.IntegerValue> COLUMN_HEIGHT =
            integer("dialColumnHeight", com.hbm.blocks.machine.rbmk.RBMKColumn.COLUMN_HEIGHT);
    public static final GameRules.Key<GameRules.IntegerValue> FLUX_RANGE = integer("dialFluxRange", 5);
    public static final GameRules.Key<GameRules.IntegerValue> REASIM_RANGE = integer("dialReasimRange", 10);
    public static final GameRules.Key<GameRules.IntegerValue> REASIM_COUNT = integer("dialReasimCount", 6);
    public static final GameRules.Key<GameRules.IntegerValue> REASIM_OUTPUT = integer("dialReasimOutputModMilli", 1000);
    public static final GameRules.Key<GameRules.IntegerValue> REASIM_BOILING_SPEED = integer("dialReasimBoilerSpeedMilli", 50);
    public static final GameRules.Key<GameRules.IntegerValue> MODERATOR_EFFICIENCY = integer("dialModeratorEfficiencyMilli", 1000);
    public static final GameRules.Key<GameRules.IntegerValue> ABSORBER_EFFICIENCY = integer("dialAbsorberEfficiencyMilli", 1000);
    public static final GameRules.Key<GameRules.IntegerValue> REFLECTOR_EFFICIENCY = integer("dialReflectorEfficiencyMilli", 1000);
    public static final GameRules.Key<GameRules.IntegerValue> CONTROL_SURGE = integer("dialControlSurgeModMilli", 1000);
    public static final GameRules.Key<GameRules.IntegerValue> ABSORBER_HEAT = integer("dialAbsorberHeatConversionMilli", 50);
    public static final GameRules.Key<GameRules.BooleanValue> DISABLE_DEPLETION = flag("dialDisableDepletion");
    public static final GameRules.Key<GameRules.BooleanValue> DISABLE_XENON = flag("dialDisableXenon");

    private RBMKDials() {}

    public static void register() {
        // Инициализирует правила до загрузки мира.
    }

    private static GameRules.Key<GameRules.IntegerValue> integer(String name, int defaultValue) {
        return GameRules.register(name, GameRules.Category.MISC, GameRules.IntegerValue.create(defaultValue));
    }

    private static GameRules.Key<GameRules.BooleanValue> flag(String name) {
        return GameRules.register(name, GameRules.Category.MISC, GameRules.BooleanValue.create(false));
    }

    public static double milli(Level level, GameRules.Key<GameRules.IntegerValue> key, int max) {
        return Mth.clamp(level.getGameRules().getInt(key), 0, max) / 1000.0;
    }

    static int range(Level level, GameRules.Key<GameRules.IntegerValue> key) {
        return Mth.clamp(level.getGameRules().getInt(key), 0, 64);
    }
}