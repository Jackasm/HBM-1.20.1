package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityWatz;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerWatz extends AbstractContainerMenu {
    private final TileEntityWatz watz;
    public ContainerWatz(int id, Inventory playerInventory, TileEntityWatz watz) {
        super(ModContainers.WATZ.get(), id);
        this.watz = watz;
        int index = 0;
        for (int y = 0; y < 6; y++) {
            for (int x = 0; x < 6; x++) {
                if (x + y > 1 && x + y < 9 && 5 - x + y > 1 && x + 5 - y > 1)
                    addSlot(new SlotItemHandler(watz.getInventory(), index++, 17 + x * 18, 8 + y * 18));
            }
        }
        for (int y = 0; y < 3; y++) for (int x = 0; x < 9; x++)
            addSlot(new Slot(playerInventory, x + y * 9 + 9, 8 + x * 18, 147 + y * 18));
        for (int x = 0; x < 9; x++) addSlot(new Slot(playerInventory, x, 8 + x * 18, 205));
    }

    public TileEntityWatz getWatz() { return watz; }
    @Override public boolean stillValid(Player player) { return watz.isUsableByPlayer(player); }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (id != 0 || !stillValid(player)) return false;
        watz.toggleLock();
        return true;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        int count = TileEntityWatz.SLOT_COUNT;
        if (!moveItemStackTo(stack, index < count ? count : 0, index < count ? slots.size() : count, index < count))
            return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }
}
