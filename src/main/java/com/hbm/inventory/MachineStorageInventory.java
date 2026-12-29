package com.hbm.inventory;

import com.hbm_addons.config.AddonConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

import java.util.function.Predicate;

/**
 * GUI-only auxiliary storage. Slot zero holds the storage upgrade.
 * Remaining slots are independent of the machine's processing inventory.
 */
public final class MachineStorageInventory extends ItemStackHandler {

    private final Predicate<ItemStack> upgradeFilter;
    private final Runnable changed;

    public MachineStorageInventory(int capacity, Predicate<ItemStack> upgradeFilter, Runnable changed) {
        super(capacity + 1);
        this.upgradeFilter = upgradeFilter;
        this.changed = changed;
    }

    public boolean isInstalled() {
        return upgradeFilter.test(getStackInSlot(0));
    }

    public boolean isStorageEmpty() {
        for (int i = 1; i < getSlots(); i++) {
            if (!getStackInSlot(i).isEmpty()) return false;
        }
        return true;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        // Запрещаем новые вложения, но оставляем извлечение и загрузку старого NBT.
        return AddonConfig.enableMachineStorageUpgrade
                && (slot == 0 ? upgradeFilter.test(stack) : isInstalled());
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot == 0 ? 1 : super.getSlotLimit(slot);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot == 0 && !isStorageEmpty()) return ItemStack.EMPTY;
        if (slot != 0 && !isInstalled()) return ItemStack.EMPTY;
        return super.extractItem(slot, amount, simulate);
    }

    @Override
    protected void onContentsChanged(int slot) {
        changed.run();
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        int capacity = getSlots();
        CompoundTag copy = tag.copy();
        copy.putInt("Size", capacity);
        super.deserializeNBT(copy);
    }
}
