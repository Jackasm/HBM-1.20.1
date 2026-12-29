package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntitySatLinker;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerSatLinker extends AbstractContainerMenu {
    public final TileEntitySatLinker machine;

    public ContainerSatLinker(int id, Inventory inv, TileEntitySatLinker machine) {
        super(ModContainers.SATLINKER.get(), id);
        this.machine = machine;
        for (int i = 0; i < 3; i++)
            addSlot(new SlotItemHandler(machine.inventory, i, 44 + 36 * i, 36));
        for (int row = 0; row < 3; row++)
            for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x + row * 9 + 9, 8 + x * 18, 104 + row * 18));
        for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x, 8 + x * 18, 162));
    }

    @Override public boolean stillValid(Player player) {
        return machine.getLevel() == player.level() && !machine.isRemoved()
                && player.distanceToSqr(machine.getBlockPos().getCenter()) <= 64;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < 3) {
            if (!moveItemStackTo(stack, 3, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 3, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
