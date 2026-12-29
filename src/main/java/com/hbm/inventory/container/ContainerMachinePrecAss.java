package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.tileentity.machine.TileEntityMachinePrecAss;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerMachinePrecAss extends AbstractContainerMenu {
    public final TileEntityMachinePrecAss machine;
    private final ContainerData syncedData;

    public ContainerMachinePrecAss(int id, Inventory playerInventory, TileEntityMachinePrecAss machine) {
        super(ModContainers.MACHINE_PRECASS.get(), id);
        this.machine = machine;
        this.syncedData = playerInventory.player.level().isClientSide
                ? new SimpleContainerData(10)
                : new ContainerData() {
                    @Override public int get(int index) {
                        return switch (index) {
                            case 0 -> (int) (machine.power & 0xffff);
                            case 1 -> (int) ((machine.power >>> 16) & 0xffff);
                            case 2 -> (int) ((machine.power >>> 32) & 0xffff);
                            case 3 -> (int) ((machine.power >>> 48) & 0xffff);
                            case 4 -> machine.didProcess ? 1 : 0;
                            case 5 -> (int) (machine.maxPower & 0xffff);
                            case 6 -> (int) ((machine.maxPower >>> 16) & 0xffff);
                            case 7 -> (int) ((machine.maxPower >>> 32) & 0xffff);
                            case 8 -> (int) ((machine.maxPower >>> 48) & 0xffff);
                            case 9 -> (int) Math.min(1000, Math.max(0, machine.progress * 1000
                                    / Math.max(1, machine.getRecipe() == null ? 1 : machine.getRecipe().duration)));
                            default -> 0;
                        };
                    }
                    @Override public void set(int index, int value) { }
                    @Override public int getCount() { return 10; }
                };
        addDataSlots(syncedData);
        int[][] slots = new int[22][2];
        slots[0] = new int[]{152,81};
        slots[1] = new int[]{35,126};
        slots[2] = new int[]{152,108};
        slots[3] = new int[]{170,108};
        for (int i = 0; i < 9; i++) {
            slots[4 + i] = new int[]{8 + (i % 3) * 18, 27 + (i / 3) * 18};
            slots[13 + i] = new int[]{80 + (i % 3) * 18, 27 + (i / 3) * 18};
        }
        for (int i = 0; i < slots.length; i++) {
            final int slot = i;
            if (slot == 2 || slot == 3) {
                addSlot(new UpgradeTooltipSlot(machine.inventory, slot, slots[slot][0], slots[slot][1], machine));
            } else {
                addSlot(new SlotItemHandler(machine.inventory, slot, slots[slot][0], slots[slot][1]) {
                    @Override public boolean mayPlace(@NotNull ItemStack stack) {
                        return slot < 13 && super.mayPlace(stack);
                    }
                });
            }
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 174 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 232));
    }

    public long getSyncedPower() {
        return ((long) syncedData.get(0) & 0xffffL)
                | (((long) syncedData.get(1) & 0xffffL) << 16)
                | (((long) syncedData.get(2) & 0xffffL) << 32)
                | (((long) syncedData.get(3) & 0xffffL) << 48);
    }

    public long getSyncedMaxPower() {
        return ((long) syncedData.get(5) & 0xffffL)
                | (((long) syncedData.get(6) & 0xffffL) << 16)
                | (((long) syncedData.get(7) & 0xffffL) << 32)
                | (((long) syncedData.get(8) & 0xffffL) << 48);
    }
    public int getProgressPermille() { return syncedData.get(9); }

    public boolean isProcessing() { return syncedData.get(4) != 0; }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack original = slot.getItem();
        ItemStack copy = original.copy();
        if (index < 22) {
            if (!moveItemStackTo(original, 22, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            boolean moved;
            if (machine.inventory.isItemValid(0, original)) moved = moveItemStackTo(original, 0, 1, false);
            else if (machine.inventory.isItemValid(1, original)) moved = moveItemStackTo(original, 1, 2, false);
            else if (machine.inventory.isItemValid(2, original)) moved = moveItemStackTo(original, 2, 4, false);
            else moved = moveItemStackTo(original, 4, 13, false);
            if (!moved) return ItemStack.EMPTY;
        }
        if (original.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override public boolean stillValid(@NotNull Player player) {
        return !machine.isRemoved() && player.level().getBlockEntity(machine.getBlockPos()) == machine
                && player.distanceToSqr(machine.getBlockPos().getX() + 0.5,
                        machine.getBlockPos().getY() + 0.5, machine.getBlockPos().getZ() + 0.5) <= 64.0;
    }
}
