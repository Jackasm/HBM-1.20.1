package com.hbm.items.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/** Состояние игровой топливной пеллеты WATZ; вариант определяется зарегистрированным предметом. */
public final class ItemWatzPellet extends Item {
    public static final double MAX_YIELD = 500_000_000D;
    private static final String YIELD = "yield";
    private final SpentFuelVariants.Watz variant;

    public ItemWatzPellet(SpentFuelVariants.Watz variant, Properties properties) {
        super(properties.stacksTo(16));
        this.variant = variant;
    }

    /** Игровой профиль пеллеты для обработки в WATZ. */
    public double getBaseFlux() {
        return switch (variant) {
            case SCHRABIDIUM -> 2000;
            case HES -> 1750;
            case MES -> 1500;
            case LES -> 1250;
            default -> 0;
        };
    }

    public double getHeatPerFlux() {
        return switch (variant) {
            case SCHRABIDIUM, HES -> 20;
            case MES, LES, MEP -> 15;
            case HEN, MEU -> 10;
            default -> 0;
        };
    }

    public double getMudFactor() {
        return switch (variant) {
            case SCHRABIDIUM -> 0.005;
            case HES -> 0.0025;
            case MES, LEAD, BORON, DU -> 0.00125;
            case LES -> 0.000625;
            case HEN, MEU, MEP -> 0.00025;
        };
    }

    public double getGameReaction(double flux, int heat) {
        double value = switch (variant) {
            case SCHRABIDIUM -> 1.5 * flux / falling(heat, 10);
            case HES -> 1.25 * flux / falling(heat, 15);
            case MES -> 1.15 * flux / falling(heat, 15);
            case LES -> flux / falling(heat, 20);
            case HEN -> 100 * Math.sqrt(flux) / falling(heat, 10);
            case MEU -> 75 * Math.sqrt(flux) / falling(heat, 10);
            case MEP -> 150 * Math.sqrt(flux) / falling(heat, 10);
            default -> 0;
        };
        return Double.isFinite(value) ? Math.max(0, value) : 0;
    }

    private static double falling(int heat, double factor) {
        return Math.sqrt(heat + factor * factor) / factor;
    }

    public double getGameCapture(double flux) {
        double value = switch (variant) {
            case LEAD -> 10 * Math.sqrt(flux);
            case BORON -> 10 * flux;
            case DU -> 1 + Math.pow(flux / 100, 2);
            default -> 0;
        };
        return Double.isFinite(value) ? Math.max(0, value) : 0;
    }

    public SpentFuelVariants.Watz getVariant() {
        return variant;
    }

    public static double getYield(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemWatzPellet)) return 0;
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(YIELD, Tag.TAG_ANY_NUMERIC)) return MAX_YIELD;
        double value = tag.getDouble(YIELD);
        return Double.isFinite(value) ? Math.max(0, Math.min(MAX_YIELD, value)) : 0;
    }

    public static void setYield(ItemStack stack, double value) {
        if (!(stack.getItem() instanceof ItemWatzPellet)) return;
        stack.getOrCreateTag().putDouble(YIELD,
                Double.isFinite(value) ? Math.max(0, Math.min(MAX_YIELD, value)) : 0);
    }

    public static double getEnrichment(ItemStack stack) {
        return getYield(stack) / MAX_YIELD;
    }

    public ItemStack getSpentStack() {
        return SpentFuelVariants.stack(variant);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getYield(stack) < MAX_YIELD;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (int) Math.round(13 * getEnrichment(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x55FF55;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("hbm.pile.depletion",
                String.format(Locale.ROOT, "%.1f", 100 * (1 - getEnrichment(stack))))
                .withStyle(ChatFormatting.GREEN));
    }
}
