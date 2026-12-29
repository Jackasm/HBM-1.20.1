package com.hbm.items.machine;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class ItemRBMKFuel extends Item {
    private static final double AMBIENT = 20;
    private static final double HEAT_LIMIT = 1_000_000;
    private double capacity;
    private double reactivity;
    private double selfFlux;
    private double heatPerFlux = 1;
    private double diffusion = 0.02;
    private double meltingPoint = 1000;
    private double xenonGeneration = 0.5;
    private double xenonBurnup = 50;
    private double heatCoefficientStart;
    private double heatCoefficientLength;
    private BurnCurve burnCurve = BurnCurve.LOG_TEN;
    private DepletionCurve depletionCurve = DepletionCurve.GENTLE_SLOPE;
    private NeutronSpeed inputSpeed = NeutronSpeed.SLOW;
    private NeutronSpeed outputSpeed = NeutronSpeed.FAST;

    public ItemRBMKFuel(Properties properties) {
        super(properties.stacksTo(1));
    }

    public ItemRBMKFuel setYield(double value) {
        capacity = value;
        return this;
    }

    public ItemRBMKFuel setStats(double value) {
        return setStats(value, 0);
    }

    public ItemRBMKFuel setStats(double value, double spontaneousFlux) {
        reactivity = value;
        selfFlux = spontaneousFlux;
        return this;
    }

    public ItemRBMKFuel setFunction(BurnCurve value) {
        burnCurve = value;
        return this;
    }

    public ItemRBMKFuel setDepletionFunction(DepletionCurve value) {
        depletionCurve = value;
        return this;
    }

    public ItemRBMKFuel setHeat(double value) {
        heatPerFlux = value;
        return this;
    }

    public ItemRBMKFuel setDiffusion(double value) {
        diffusion = value;
        return this;
    }

    public ItemRBMKFuel setMeltingPoint(double value) {
        meltingPoint = value;
        return this;
    }

    public ItemRBMKFuel setHeatCoeff(double start, double length) {
        heatCoefficientStart = start;
        heatCoefficientLength = length;
        return this;
    }

    public ItemRBMKFuel setXenon(double generation, double burnup) {
        xenonGeneration = generation;
        xenonBurnup = burnup;
        return this;
    }

    public ItemRBMKFuel setNeutronTypes(NeutronSpeed input, NeutronSpeed output) {
        inputSpeed = input;
        outputSpeed = output;
        return this;
    }

    public double burn(Level level, ItemStack stack, double fastFlux, double slowFlux) {
        double incoming = selfFlux + switch (inputSpeed) {
            case SLOW -> slowFlux + fastFlux * 0.5;
            case FAST -> fastFlux + slowFlux * 0.3;
            case ANY -> fastFlux + slowFlux;
        };
        CompoundTag tag = stack.getOrCreateTag();
        double effectiveFlux = incoming;
        if (!level.getGameRules().getBoolean(RBMKDials.DISABLE_XENON)) {
            double poison = read(tag, "xenon", 0, 0, 100);
            effectiveFlux *= 1 - poison / 100;
            double updatedPoison = poison - incoming * incoming / xenonBurnup + effectiveFlux * xenonGeneration;
            tag.putDouble("xenon", Mth.clamp(updatedPoison, 0, 100));
        }

        double remaining = read(tag, "yield", capacity, 0, capacity);
        double coreHeat = read(tag, "core", AMBIENT, AMBIENT, HEAT_LIMIT);
        double enrichment = remaining / capacity;
        if (heatCoefficientStart > 0 && coreHeat >= heatCoefficientStart) {
            double progress = Mth.clamp((coreHeat - heatCoefficientStart) / heatCoefficientLength, 0, 1);
            enrichment *= Math.cos(progress * Math.PI / 2);
        }

        double output = burnCurve.apply(effectiveFlux * depletionCurve.apply(enrichment), enrichment, reactivity, selfFlux);
        output *= RBMKDials.milli(level, RBMKDials.REACTIVITY, 100_000);
        output = Double.isFinite(output) ? Math.min(output, HEAT_LIMIT) : 0;
        if (!level.getGameRules().getBoolean(RBMKDials.DISABLE_DEPLETION)) {
            tag.putDouble("yield", Math.max(0, remaining - effectiveFlux));
        }
        tag.putDouble("core", Mth.clamp(coreHeat + output * heatPerFlux, AMBIENT, HEAT_LIMIT));
        return output;
    }

    public double transferHeat(Level level, ItemStack stack, double columnHeat) {
        CompoundTag tag = stack.getOrCreateTag();
        double core = read(tag, "core", AMBIENT, AMBIENT, HEAT_LIMIT);
        double hull = read(tag, "hull", AMBIENT, AMBIENT, HEAT_LIMIT);
        double diffusionHeat = Math.max(0, core - hull) * Math.min(1, diffusion * RBMKDials.milli(level, RBMKDials.DIFFUSION, 100_000)) / 2;
        core -= diffusionHeat;
        hull += diffusionHeat;
        if (hull > meltingPoint) {
            double average = (core + hull + columnHeat) / 3;
            tag.putDouble("core", average);
            tag.putDouble("hull", average);
            return average - columnHeat;
        }

        double transferred = Math.max(0, hull - columnHeat) * RBMKDials.milli(level, RBMKDials.HEAT_PROVISION, 2000) / 2;
        tag.putDouble("core", core);
        tag.putDouble("hull", hull - transferred);
        return transferred;
    }

    public double enrichment(ItemStack stack) {
        return read(stack.getTag(), "yield", capacity, 0, capacity) / capacity;
    }

    public boolean emitsSlowNeutrons() {
        return outputSpeed == NeutronSpeed.SLOW;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getTag();
        double remaining = read(tag, "yield", capacity, 0, capacity);
        double core = read(tag, "core", AMBIENT, AMBIENT, HEAT_LIMIT);
        double hull = hullHeat(stack);
        tooltip.add(Component.translatable("tooltip.hbm.rbmk.enrichment", Math.round(remaining / capacity * 100)));
        tooltip.add(Component.translatable("tooltip.hbm.rbmk.fuel_temperature", Math.round(core), Math.round(hull)));
    }

    public static double hullHeat(ItemStack stack) {
        return read(stack.getTag(), "hull", AMBIENT, AMBIENT, HEAT_LIMIT);
    }

    private static double read(CompoundTag tag, String key, double fallback, double min, double max) {
        if (tag == null || !tag.contains(key, CompoundTag.TAG_ANY_NUMERIC)) {
            return fallback;
        }
        double value = tag.getDouble(key);
        return Double.isFinite(value) ? Mth.clamp(value, min, max) : fallback;
    }

    public enum NeutronSpeed { SLOW, FAST, ANY }

    public enum BurnCurve {
        PASSIVE, LOG_TEN, PLATEAU, ARCH, SIGMOID, SQUARE_ROOT, LINEAR, QUADRATIC, EXPERIMENTAL;

        double apply(double flux, double enrichment, double reactivity, double selfFlux) {
            return switch (this) {
                case PASSIVE -> selfFlux * enrichment;
                case LOG_TEN -> Math.log10(flux + 1) * 0.5 * reactivity;
                case PLATEAU -> -Math.expm1(-flux / 25) * reactivity;
                case ARCH -> Math.max((flux - flux * flux / 10_000) / 100 * reactivity, 0);
                case SIGMOID -> reactivity / (1 + Math.exp(-(flux - 50) / 10));
                case SQUARE_ROOT -> Math.sqrt(flux) * reactivity / 10;
                case LINEAR -> flux / 100 * reactivity;
                case QUADRATIC -> flux * flux / 10_000 * reactivity;
                case EXPERIMENTAL -> flux * (Math.sin(flux) + 1) * reactivity;
            };
        }
    }

    public enum DepletionCurve {
        LINEAR, RAISING_SLOPE, BOOSTED_SLOPE, GENTLE_SLOPE, STATIC;

        double apply(double enrichment) {
            double depleted = enrichment - 1;
            return switch (this) {
                case LINEAR -> enrichment;
                case RAISING_SLOPE -> enrichment + Math.sin(enrichment * Math.PI) / 2;
                case BOOSTED_SLOPE -> enrichment + Math.sin(depleted * depleted * Math.PI);
                case GENTLE_SLOPE -> enrichment + Math.sin(enrichment * Math.PI) / 3;
                case STATIC -> 1;
            };
        }
    }
}
