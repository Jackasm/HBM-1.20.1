package com.hbm_addons.trade;

import com.hbm.items.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.ArrayList;

/** Единая политика альтернативных сделок за крышки. */
public final class CustomTradesHandler {
    public static final int CAPS_PER_EMERALD = 20;

    private CustomTradesHandler() {}

    public static void addCapOffers(MerchantOffers offers) {
        var originals = new ArrayList<>(offers);
        var desired = new ArrayList<MerchantOffer>();
        var legacy = new ArrayList<MerchantOffer>();
        for (MerchantOffer original : originals) {
            MerchantOffer alternative = createCapOffer(original);
            if (alternative != null && desired.stream().noneMatch(o -> samePrice(o, alternative)))
                desired.add(alternative);
            MerchantOffer old = convert(original, 1);
            if (old != null) legacy.add(old);
            MerchantOffer oldFixed = convert(original, 2);
            if (oldFixed != null) legacy.add(oldFixed);
        }

        // Старые альтернативы распознаём по исходным сделкам, не удаляя независимые предложения.
        var retained = new ArrayList<MerchantOffer>();
        offers.removeIf(offer -> {
            boolean canonical = desired.stream().anyMatch(o -> samePrice(o, offer));
            if (canonical) {
                if (retained.stream().anyMatch(o -> samePrice(o, offer))) return true;
                retained.add(offer);
                return false;
            }
            return legacy.stream().anyMatch(o -> sameOffer(o, offer));
        });
        for (MerchantOffer alternative : desired)
            if (retained.stream().noneMatch(o -> samePrice(o, alternative))) offers.add(alternative);
    }

    /** Убирает сохранённые аналоги HBM, не трогая исходные и самостоятельные сделки. */
    public static void removeCapOffers(MerchantOffers offers) {
        var generated = new ArrayList<MerchantOffer>();
        for (MerchantOffer original : offers) {
            for (int version = 0; version <= 2; version++) {
                MerchantOffer alternative = convert(original, version);
                if (alternative != null) generated.add(alternative);
            }
        }
        offers.removeIf(offer -> generated.stream().anyMatch(alternative -> sameOffer(alternative, offer)));
    }

    public static MerchantOffer createCapOffer(MerchantOffer original) {
        return convert(original, 0);
    }

    private static MerchantOffer convert(MerchantOffer original, int legacyVersion) {
        ItemStack first = original.getBaseCostA();
        ItemStack second = original.getCostB();
        ItemStack result = original.getResult();

        if (first.isEmpty() || result.isEmpty()
                || first.is(ModItems.BOTTLE_CAP.get()) || second.is(ModItems.BOTTLE_CAP.get())
                || result.is(ModItems.BOTTLE_CAP.get())) return null;

        boolean legacy = legacyVersion != 0;
        ItemStack capResult = result.copy();
        ItemStack capFirst = first.copy();
        ItemStack capSecond = second.copy();
        if (result.is(Items.EMERALD)) {
            if (legacy) {
                capFirst = caps(legacyVersion == 1 ? first.getCount() : result.getCount() * CAPS_PER_EMERALD, 1);
                if (second.is(Items.EMERALD)) capSecond = caps(second.getCount(), legacyVersion == 1 ? 1 : CAPS_PER_EMERALD);
            } else {
                // При продаже ресурса сохраняем оба входа; меняется только валюта результата.
                if (first.is(Items.EMERALD) || second.is(Items.EMERALD)) return null;
                capResult = caps(result.getCount(), CAPS_PER_EMERALD);
            }
        } else if (first.is(Items.EMERALD) || second.is(Items.EMERALD)) {
            int rate = legacyVersion == 1 ? 1 : CAPS_PER_EMERALD;
            if (first.is(Items.EMERALD)) {
                int amount = first.getCount() * rate;
                if (legacyVersion != 1 && second.isEmpty() && amount > 64 && amount <= 128) {
                    capFirst = caps(64, 1);
                    capSecond = caps(amount - 64, 1);
                } else capFirst = caps(amount, 1);
            }
            if (second.is(Items.EMERALD)) capSecond = caps(second.getCount(), rate);
        } else return null;
        if (capResult.isEmpty() || capFirst.isEmpty() || (!second.isEmpty() && capSecond.isEmpty())) return null;

        CompoundTag data = original.createTag();
        data.put("buy", capFirst.save(new CompoundTag()));
        data.put("buyB", capSecond.save(new CompoundTag()));
        data.put("sell", capResult.save(new CompoundTag()));
        return new MerchantOffer(data);
    }

    private static boolean samePrice(MerchantOffer a, MerchantOffer b) {
        return ItemStack.matches(a.getBaseCostA(), b.getBaseCostA())
                && ItemStack.matches(a.getCostB(), b.getCostB())
                && ItemStack.matches(a.getResult(), b.getResult());
    }

    private static ItemStack caps(int count, int rate) {
        long amount = (long) count * rate;
        ItemStack stack = new ItemStack(ModItems.BOTTLE_CAP.get());
        if (amount <= 0 || amount > stack.getMaxStackSize()) return ItemStack.EMPTY;
        stack.setCount((int) amount);
        return stack;
    }

    private static boolean sameOffer(MerchantOffer a, MerchantOffer b) {
        return ItemStack.matches(a.getBaseCostA(), b.getBaseCostA())
                && ItemStack.matches(a.getCostB(), b.getCostB())
                && ItemStack.matches(a.getResult(), b.getResult())
                && a.getMaxUses() == b.getMaxUses()
                && a.getXp() == b.getXp()
                && a.shouldRewardExp() == b.shouldRewardExp()
                && Float.compare(a.getPriceMultiplier(), b.getPriceMultiplier()) == 0;
    }
}
