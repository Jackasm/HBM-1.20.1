package com.hbm.inventory;

import com.hbm.util.ItemStackUtil;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public abstract class ItemBagInventory extends SimpleContainer {
    private final ItemStack bag;

    protected ItemBagInventory(ItemStack bag, int size) {
        super(size);
        var saved = ItemStackUtil.readStacksFromNBT(bag, size);
        if (saved != null) {
            for (int i = 0; i < size; i++) {
                if (saved[i] != null) setItem(i, saved[i]);
            }
        }
        // Assign after loading so setItem does not write a partially populated inventory.
        this.bag = bag;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (bag == null || bag.isEmpty()) return;
        var contents = new ItemStack[getContainerSize()];
        for (int i = 0; i < contents.length; i++) contents[i] = getItem(i);
        ItemStackUtil.addStacksToNBT(bag, contents);
    }
}
