package com.hbm.items.weapon.sedna.impl;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import net.minecraft.world.item.ItemStack;

/** Independent reservoirs: changing the motor never reinterprets fuel as electricity. */
public final class DrillPower {
    private static final String FUEL = "drill_fuel";
    private static final String FUEL_TYPE = "drill_fuel_type";
    private static final String ENERGY = "drill_energy";

    private DrillPower() {}

    public static int fuel(ItemStack stack) {
        return stack.hasTag() ? Math.max(0, stack.getTag().getInt(FUEL)) : 0;
    }

    public static FluidTypeHBM fuelType(ItemStack stack) {
        return fuel(stack) == 0 ? null : Fluids.fromID(stack.getTag().getInt(FUEL_TYPE));
    }

    public static int fill(ItemStack stack, FluidTypeHBM type, FluidTypeHBM required,
                           int amount, int capacity) {
        if (amount <= 0 || type == null || type != required) return amount;
        int stored = fuel(stack);
        if (stored > 0 && fuelType(stack) != type) return amount;
        int accepted = Math.min(amount, Math.max(0, capacity - stored));
        if (accepted > 0) {
            var tag = stack.getOrCreateTag();
            tag.putInt(FUEL_TYPE, Fluids.getID(type));
            tag.putInt(FUEL, stored + accepted);
        }
        return amount - accepted;
    }

    public static int drain(ItemStack stack, FluidTypeHBM type, int amount) {
        if (amount <= 0 || type == null || fuelType(stack) != type) return 0;
        int taken = Math.min(amount, fuel(stack));
        if (taken > 0) {
            var tag = stack.getOrCreateTag();
            int remaining = fuel(stack) - taken;
            tag.putInt(FUEL, remaining);
            if (remaining == 0) tag.remove(FUEL_TYPE);
        }
        return taken;
    }

    public static long energy(ItemStack stack) {
        return stack.hasTag() ? Math.max(0L, stack.getTag().getLong(ENERGY)) : 0L;
    }

    public static void setEnergy(ItemStack stack, long amount, long capacity) {
        stack.getOrCreateTag().putLong(ENERGY, Math.min(Math.max(0L, capacity), Math.max(0L, amount)));
    }

    public static void charge(ItemStack stack, long amount, long capacity) {
        long current = energy(stack);
        if (current >= capacity || amount <= 0) return;
        long accepted = Math.min(Math.max(0L, amount), Math.max(0L, capacity - current));
        setEnergy(stack, current + accepted, capacity);
    }

    public static boolean canConsume(ItemStack stack, FluidTypeHBM required, long amount, boolean electric) {
        if (amount <= 0) return false;
        return electric ? energy(stack) >= amount
                : required != null && fuelType(stack) == required && fuel(stack) >= amount;
    }

    /** Called only after the server successfully performs an operation. */
    public static boolean consume(ItemStack stack, FluidTypeHBM required, long amount, boolean electric) {
        if (!canConsume(stack, required, amount, electric)) return false;
        var tag = stack.getOrCreateTag();
        if (electric) tag.putLong(ENERGY, energy(stack) - amount);
        else {
            int remaining = fuel(stack) - (int) amount;
            tag.putInt(FUEL, remaining);
            if (remaining == 0) tag.remove(FUEL_TYPE);
        }
        return true;
    }
}
