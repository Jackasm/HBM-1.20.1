package com.hbm.inventory.container;

import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.machine.TileEntityAnnihilator;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerAnnihilator extends AbstractContainerMenu {

    private final TileEntityAnnihilator machine;

    public ContainerAnnihilator(int id, Inventory player, TileEntityAnnihilator machine) {
        super(ModContainers.ANNIHILATOR.get(), id);
        this.machine = machine;
        var items = machine.getInventory();
        addSlot(new SlotItemHandler(items, 0, 17, 45));
        addSlot(new SlotItemHandler(items, 1, 35, 45));
        for (int i = 0; i < 6; i++) {
            addSlot(new SlotItemHandler(items, 2 + i, 80 + i % 2 * 18, 36 + i / 2 * 18));
        }
        addSlot(new SlotItemHandler(items, 8, 152, 18));
        addSlot(new SlotItemHandler(items, 9, 152, 62));
        addSlot(new SlotItemHandler(items, 10, 152, 80));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(player, 9 + row * 9 + col, 8 + col * 18, 126 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(player, col, 8 + col * 18, 184));
        }
    }

    public TileEntityAnnihilator getMachine() { return machine; }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(player.level(), machine.getBlockPos()),
                player, machine.getBlockState().getBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack original = slot.getItem();
        ItemStack copy = original.copy();
        boolean moved = index < 11 ? moveItemStackTo(original, 11, slots.size(), true)
                : original.getItem() instanceof IItemFluidIdentifier ? moveItemStackTo(original, 1, 2, false)
                : moveItemStackTo(original, 0, 1, false);
        if (!moved) return ItemStack.EMPTY;
        if (original.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, original);
        return copy;
    }
}
