package com.hbm.api.pneumatic;

import net.minecraft.world.item.ItemStack;
import java.util.Objects;

/** Снимок одного реального слота. Не владеет предметами и не выдаёт их самостоятельно. */
public final class SlotMonitor {
    private final ISlotMonitorProvider parent;
    private final int index;
    private ItemStack type = ItemStack.EMPTY;
    private long amount;

    public SlotMonitor(int index, ISlotMonitorProvider parent) {
        if (index < 0) throw new IllegalArgumentException("Negative slot index");
        this.index = index;
        this.parent = Objects.requireNonNull(parent);
    }

    public ISlotMonitorProvider parent() { return parent; }
    public int index() { return index; }
    public ItemStack type() { return type.copy(); }
    public long amount() { return amount; }

    public void checkUpdate() {
        ItemStack current = parent.getSlotAt(index);
        if (!ItemStack.isSameItemSameTags(type, current)) {
            type = current.copy();
            if (!type.isEmpty()) type.setCount(1);
        }
        amount = type.isEmpty() ? 0 : Math.max(0, parent.getAmountAt(index));
    }
}
