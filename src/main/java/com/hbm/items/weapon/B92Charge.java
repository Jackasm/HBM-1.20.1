package com.hbm.items.weapon;

import net.minecraft.world.item.ItemStack;

/** Bounded, persisted charge storage shared by the blaster and its external cell. */
public final class B92Charge {
    public static final int BLASTER_CAPACITY = 10;
    public static final int CELL_CAPACITY = 25;
    private static final String KEY = "energy";

    private B92Charge() {}

    public static int get(ItemStack stack, int capacity) {
        return stack.hasTag() ? Math.max(0, Math.min(capacity, stack.getTag().getInt(KEY))) : 0;
    }

    public static void set(ItemStack stack, int value, int capacity) {
        stack.getOrCreateTag().putInt(KEY, Math.max(0, Math.min(capacity, value)));
    }

    /** Transfer one unit, retaining one charge in the source for normal operation. */
    public static boolean transferToCell(ItemStack blaster, ItemStack cell) {
        if (blaster == cell || blaster.isEmpty() || cell.isEmpty()
                || blaster.getCount() != 1 || cell.getCount() != 1) return false;
        int available = get(blaster, BLASTER_CAPACITY);
        int stored = get(cell, CELL_CAPACITY);
        if (available <= 1 || stored >= CELL_CAPACITY) return false;
        set(blaster, available - 1, BLASTER_CAPACITY);
        set(cell, stored + 1, CELL_CAPACITY);
        return true;
    }

    public static boolean consume(ItemStack stack, int amount) {
        int stored = get(stack, BLASTER_CAPACITY);
        if (amount <= 0 || stored < amount) return false;
        set(stack, stored - amount, BLASTER_CAPACITY);
        return true;
    }
}
