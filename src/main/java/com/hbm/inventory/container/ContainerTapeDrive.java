package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityTapeDrive;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerTapeDrive extends AbstractContainerMenu {
    public final TileEntityTapeDrive machine;

    public ContainerTapeDrive(int id, Inventory inv, TileEntityTapeDrive machine) {
        super(ModContainers.TAPE_DRIVE.get(), id);
        this.machine = machine;
        for (int i = 0; i < TileEntityTapeDrive.SLOTS; i++)
            addSlot(new SlotItemHandler(machine.inventory, i, 35 + 18 * (i % 6), 27 + 18 * (i / 6)));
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
        if (index < TileEntityTapeDrive.SLOTS) {
            if (!moveItemStackTo(stack, TileEntityTapeDrive.SLOTS, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            for (int i = 0; i < TileEntityTapeDrive.SLOTS && !stack.isEmpty(); i++) {
                Slot bay = getSlot(i);
                if (!bay.hasItem() && bay.mayPlace(stack)) bay.set(stack.split(1));
            }
            if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
