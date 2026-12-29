package com.hbm.inventory.container;

import com.hbm.tileentity.storage.TileEntityMassStorage;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ContainerMassStorage extends AbstractContainerMenu {
    public final TileEntityMassStorage storage;

    public ContainerMassStorage(int id, Inventory inv, TileEntityMassStorage storage) {
        super(ModContainers.MASS_STORAGE.get(), id);
        this.storage = storage;
        storage.openInventory(inv.player);
        addSlot(new Slot(storage, TileEntityMassStorage.INPUT, 61, 17) {
            @Override public boolean mayPlace(ItemStack stack) { return storage.canPlaceItem(getContainerSlot(), stack); }
        });
        addSlot(new Slot(storage, TileEntityMassStorage.OUTPUT, 61, 89) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++)
            for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x + row * 9 + 9, 8 + x * 18, 139 + row * 18));
        for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x, 8 + x * 18, 197));
    }

    @Override public boolean stillValid(Player player) { return storage.stillValid(player); }

    @Override public void removed(Player player) {
        super.removed(player);
        storage.closeInventory(player);
    }

    @Override public boolean clickMenuButton(Player player, int action) {
        if (!stillValid(player) || player.containerMenu != this) return false;
        switch (action) {
            case 0 -> storage.setFilter(getCarried());
            case 1 -> storage.provide(false);
            case 2 -> storage.provide(true);
            case 3 -> storage.toggle();
            default -> { return false; }
        }
        return true;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (index == TileEntityMassStorage.OUTPUT && !slot.hasItem() && storage.automatic()
                && storage.count() >= storage.filter().getMaxStackSize()) storage.provide(true);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < 2 ? !moveItemStackTo(stack, 2, slots.size(), true)
                : !storage.quickInsert(stack) && !moveItemStackTo(stack, 0, 1, false))
            return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
