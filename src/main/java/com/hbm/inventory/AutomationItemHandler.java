package com.hbm.inventory;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiPredicate;

/** Представление инвентаря для автоматизации с правилами извлечения машины. */
public final class AutomationItemHandler extends RangedWrapper {
    private final BiPredicate<Integer, ItemStack> canExtract;
    private final BiPredicate<Integer, ItemStack> canInsert;

    public AutomationItemHandler(IItemHandlerModifiable inventory, BiPredicate<Integer, ItemStack> canExtract) {
        this(inventory, canExtract, (slot, stack) -> true);
    }

    public AutomationItemHandler(IItemHandlerModifiable inventory, BiPredicate<Integer, ItemStack> canExtract,
                                 BiPredicate<Integer, ItemStack> canInsert) {
        super(inventory, 0, inventory.getSlots());
        this.canInsert = canInsert;
        this.canExtract = canExtract;
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return canInsert.test(slot, stack) && super.isItemValid(slot, stack);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        return isItemValid(slot, stack) ? super.insertItem(slot, stack, simulate) : stack;
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack stack = getStackInSlot(slot);
        return !stack.isEmpty() && canExtract.test(slot, stack)
                ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
    }
}
