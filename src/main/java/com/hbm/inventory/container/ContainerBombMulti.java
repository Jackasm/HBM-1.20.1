package com.hbm.inventory.container;

import com.hbm.tileentity.bomb.TileEntityBombMulti;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerBombMulti extends AbstractContainerMenu {
    public final TileEntityBombMulti machine;

    public ContainerBombMulti(int id, Inventory inv, TileEntityBombMulti machine) {
        super(ModContainers.BOMB_MULTI.get(), id);
        this.machine = machine;
        for (int i = 0; i < 6; i++)
            addSlot(new SlotItemHandler(machine.inventory, i, 44 + i % 3 * 18, 26 + i / 3 * 18));
        for (int row = 0; row < 3; row++)
            for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x + row * 9 + 9, 8 + x * 18, 84 + row * 18));
        for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x, 8 + x * 18, 142));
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
        if (index < 6) {
            if (!moveItemStackTo(stack, 6, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 6, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
