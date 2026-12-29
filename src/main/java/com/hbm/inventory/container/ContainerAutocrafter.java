package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityAutocrafter;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerAutocrafter extends AbstractContainerMenu {
    public final TileEntityAutocrafter machine;
    private final DataSlot energy;

    public ContainerAutocrafter(int id, Inventory inv, TileEntityAutocrafter machine) {
        super(ModContainers.AUTOCRAFTER.get(), id);
        this.machine = machine;
        energy = addDataSlot(new DataSlot() {
            private int synced;
            @Override public int get() { return inv.player.level().isClientSide ? synced : (int) machine.getPower(); }
            @Override public void set(int value) { synced = value; }
        });
        for (int i = 0; i < 9; i++)
            addSlot(new SlotItemHandler(machine.inventory, i, 44 + i % 3 * 18, 86 + i / 3 * 18));
        addSlot(new SlotItemHandler(machine.inventory, TileEntityAutocrafter.OUTPUT, 116, 104));
        addSlot(new SlotItemHandler(machine.inventory, TileEntityAutocrafter.BATTERY, 17, 99));
        for (int row = 0; row < 3; row++)
            for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x + row * 9 + 9, 8 + x * 18, 158 + row * 18));
        for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x, 8 + x * 18, 216));
    }

    public int energy() { return energy.get(); }
    @Override public boolean stillValid(Player player) { return machine.isUsableByPlayer(player); }

    @Override public boolean clickMenuButton(Player player, int action) {
        if (action < 0 || action >= 20 || player.containerMenu != this || !stillValid(player)) return false;
        machine.edit(action % 10, getCarried(), action >= 10);
        return true;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index <= TileEntityAutocrafter.BATTERY) {
            if (!moveItemStackTo(stack, 11, slots.size(), true)) return ItemStack.EMPTY;
        } else if (getSlot(TileEntityAutocrafter.BATTERY).mayPlace(stack)) {
            if (!moveItemStackTo(stack, 10, 11, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 9, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
