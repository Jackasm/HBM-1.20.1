package com.hbm.items.weapon.sedna.impl;

import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.GunItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Persistent score display for the Counter; scoring is invoked by confirmed projectile kills. */
public final class ItemGunCounter extends GunItem {
    private static final String SCORE = "stattrack";

    public ItemGunCounter(WeaponQuality quality, GunConfig... configs) {
        super(quality, configs);
    }

    private static final String ID = "counter_weapon_id";

    public static java.util.UUID identity(ItemStack stack) {
        var tag = stack.getOrCreateTag();
        if (!tag.hasUUID(ID)) tag.putUUID(ID, java.util.UUID.randomUUID());
        return tag.getUUID(ID);
    }

    public static boolean matches(ItemStack stack, java.util.UUID id) {
        return stack.getItem() instanceof ItemGunCounter && stack.hasTag()
                && stack.getTag().hasUUID(ID) && id.equals(stack.getTag().getUUID(ID));
    }

    public static int getScore(ItemStack stack) {
        return Math.max(0, getInt(stack, SCORE));
    }

    public static void recordKill(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemGunCounter)) return;
        int score = getScore(stack);
        if (score < Integer.MAX_VALUE) setInt(stack, SCORE, score + 1);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return Component.literal(Integer.toString(getScore(stack)));
    }
}
