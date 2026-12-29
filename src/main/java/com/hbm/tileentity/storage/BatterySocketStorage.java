package com.hbm.tileentity.storage;

import com.hbm.api.energy.IBatteryItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

/**
 * The socket has no internal energy buffer: all energy belongs to the
 * installed battery. Used by the socket tile and its automation capability.
 */
public final class BatterySocketStorage extends ItemStackHandler {
    public static final int INPUT = 0;
    public static final int BUFFER = 1;
    public static final int OUTPUT = 2;
    public static final int NONE = 3;

    private final Runnable onChanged;

    public BatterySocketStorage(Runnable onChanged) {
        super(1);
        this.onChanged = onChanged;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.getItem() instanceof IBatteryItem;
    }

    @Override
    protected void onContentsChanged(int slot) {
        onChanged.run();
    }

    public long getPower() {
        ItemStack stack = getStackInSlot(0);
        return stack.getItem() instanceof IBatteryItem battery
                ? Math.max(0, Math.min(battery.getCharge(stack), battery.getMaxCharge(stack))) : 0;
    }

    public long getMaxPower() {
        ItemStack stack = getStackInSlot(0);
        return stack.getItem() instanceof IBatteryItem battery
                ? Math.max(0, battery.getMaxCharge(stack)) : 0;
    }

    public void setPower(long power) {
        ItemStack stack = getStackInSlot(0);
        if (stack.getItem() instanceof IBatteryItem battery) {
            long clamped = Math.max(0, Math.min(power, getMaxPower()));
            if (battery.getCharge(stack) != clamped) {
                battery.setCharge(stack, clamped);
                onContentsChanged(0);
            }
        }
    }

    public long getProviderSpeed(int mode) {
        ItemStack stack = getStackInSlot(0);
        return (mode == BUFFER || mode == OUTPUT) && stack.getItem() instanceof IBatteryItem battery
                ? Math.max(0, battery.getDischargeRate()) : 0;
    }

    public long getReceiverSpeed(int mode) {
        ItemStack stack = getStackInSlot(0);
        return (mode == BUFFER || mode == INPUT) && stack.getItem() instanceof IBatteryItem battery
                ? Math.max(0, battery.getChargeRate()) : 0;
    }

    public boolean canExtractAutomatically(int mode) {
        ItemStack stack = getStackInSlot(0);
        if (!(stack.getItem() instanceof IBatteryItem)) return false;
        return (mode == OUTPUT && getPower() == 0)
                || (mode == INPUT && getPower() == getMaxPower());
    }

    public int getComparatorPower() {
        long max = getMaxPower();
        return max <= 0 ? 0 : (int) Math.round(15D * ((double) getPower() / max));
    }
}
