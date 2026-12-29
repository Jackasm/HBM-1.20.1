package com.hbm.inventory.container;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKOutgasser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public final class ContainerRBMKOutgasser extends AbstractContainerMenu {
    private final TileEntityRBMKOutgasser machine;
    private final DataSlot progress = DataSlot.standalone();
    private final DataSlot gas = DataSlot.standalone();
    private final DataSlot gasType = DataSlot.standalone();

    public ContainerRBMKOutgasser(int window, Inventory player, TileEntityRBMKOutgasser machine) {
        super(ModContainers.RBMK_OUTGASSER.get(), window);
        this.machine = machine;
        addSlot(new SlotItemHandler(machine.items(), 0, 48, 45));
        addSlot(new SlotItemHandler(machine.items(), 1, 112, 69));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(player, 9 + row * 9 + col, 8 + col * 18, 104 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(player, col, 8 + col * 18, 162));
        }
        addDataSlot(progress);
        addDataSlot(gas);
        addDataSlot(gasType);
        refresh();
    }

    private void refresh() {
        progress.set(machine.displayedProgress());
        gas.set(machine.gasAmount());
        gasType.set(Fluids.getID(machine.gasType()));
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    public int progress() { return progress.get(); }
    public int gasAmount() { return gas.get() & 0xFFFF; }
    public FluidTypeHBM gasType() { return Fluids.fromID(gasType.get()); }

    @Override
    public boolean stillValid(@NotNull Player player) {
        var pos = machine.getBlockPos();
        return player.level() == machine.getLevel() && player.level().getBlockEntity(pos) == machine
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        boolean moved = index < 2 ? moveItemStackTo(stack, 2, slots.size(), true) : moveItemStackTo(stack, 0, 1, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }
}
