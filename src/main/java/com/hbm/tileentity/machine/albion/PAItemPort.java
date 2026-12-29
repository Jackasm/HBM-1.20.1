package com.hbm.tileentity.machine.albion;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

/** Exposes only the input and output slots allowed by an accelerator port. */
public final class PAItemPort implements IItemHandler {
    private final IItemHandler inventory;
    private final int[] slots;

    public PAItemPort(IItemHandler inventory, int... slots) {
        this.inventory = inventory;
        this.slots = slots.clone();
    }

    private boolean valid(int slot) { return slot >= 0 && slot < slots.length; }
    @Override public int getSlots() { return slots.length; }
    @Override public @NotNull ItemStack getStackInSlot(int slot) {
        return valid(slot) ? inventory.getStackInSlot(slots[slot]) : ItemStack.EMPTY;
    }
    @Override public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        return isItemValid(slot, stack) ? inventory.insertItem(slots[slot], stack, simulate) : stack;
    }
    @Override public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        return valid(slot) && slots[slot] >= 3 && amount > 0
                ? inventory.extractItem(slots[slot], amount, simulate) : ItemStack.EMPTY;
    }
    @Override public int getSlotLimit(int slot) {
        return valid(slot) ? inventory.getSlotLimit(slots[slot]) : 0;
    }
    @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return valid(slot) && slots[slot] >= 1 && slots[slot] <= 2
                && inventory.isItemValid(slots[slot], stack);
    }
}
