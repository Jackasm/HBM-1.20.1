package com.hbm.inventory.container;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKFuelInventory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public final class ContainerRBMKFuelInventory extends AbstractContainerMenu {
    private final TileEntityRBMKFuelInventory machine;
    private final DataSlot threshold = DataSlot.standalone();
    private final int machineSlots;

    public ContainerRBMKFuelInventory(int id, Inventory player, TileEntityRBMKFuelInventory machine) {
        super(ModContainers.RBMK_FUEL_INVENTORY.get(), id);
        this.machine = machine;
        IItemHandler rods = machine.inventory();
        machineSlots = rods.getSlots();
        if (machine.isAutoloader()) {
            for (int i = 0; i < machineSlots; i++) {
                int bank = i / TileEntityRBMKFuelInventory.BANK_SIZE;
                int index = i % TileEntityRBMKFuelInventory.BANK_SIZE;
                addSlot(new SlotItemHandler(rods, i, 17 + 90 * bank + 18 * (index % 3), 18 + 18 * (index / 3)));
            }
        } else {
            for (int i = 0; i < machineSlots; i++) {
                addSlot(new SlotItemHandler(rods, i, 32 + 32 * (i / 3), 29 + 16 * (i % 3)));
            }
        }

        int playerTop = machine.isAutoloader() ? 100 : 104;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(player, 9 + row * 9 + col, 8 + col * 18, playerTop + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(player, col, 8 + col * 18, playerTop + 58));
        }
        addDataSlot(threshold);
        threshold.set(machine.threshold());
    }

    public boolean isAutoloader() {
        return machine.isAutoloader();
    }

    public int threshold() {
        return threshold.get();
    }

    @Override
    public void broadcastChanges() {
        threshold.set(machine.threshold());
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int action) {
        if (!stillValid(player) || (action != 0 && action != 1)) {
            return false;
        }
        return machine.changeThreshold(action == 0 ? -5 : 5);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return machine.isUsableBy(player);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = index < machineSlots
                ? moveItemStackTo(stack, machineSlots, slots.size(), true)
                : moveItemStackTo(stack, 0, isAutoloader() ? TileEntityRBMKFuelInventory.BANK_SIZE : machineSlots, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return original;
    }
}
