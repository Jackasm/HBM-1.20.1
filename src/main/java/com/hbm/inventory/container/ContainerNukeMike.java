package com.hbm.inventory.container;

import com.hbm.tileentity.bomb.TileEntityNukeMike;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerNukeMike extends AbstractContainerMenu {

    private final TileEntityNukeMike nukeMike;

    public ContainerNukeMike(int id, Inventory inv, TileEntityNukeMike te) {
        super(ModContainers.NUKE_MIKE.get(), id);
        this.nukeMike = te;

        addComponentSlot(0, 26, 83);
        addComponentSlot(1, 26, 101);
        addComponentSlot(2, 44, 83);
        addComponentSlot(3, 44, 101);
        addComponentSlot(4, 39, 35);
        addComponentSlot(5, 98, 91);
        addComponentSlot(6, 116, 91);
        addComponentSlot(7, 134, 91);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 135 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(inv, i, 8 + i * 18, 193));
        }
    }

    private void addComponentSlot(int index, int x, int y) {
        addSlot(new Slot(nukeMike, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(nukeMike.componentForSlot(index));
            }
        });
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();

            int componentSlots = nukeMike.getContainerSize();
            boolean moved = index < componentSlots
                    ? moveItemStackTo(stack, componentSlots, this.slots.size(), true)
                    : moveItemStackTo(stack, 0, componentSlots, false);
            if (!moved) return ItemStack.EMPTY;

            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return nukeMike.stillValid(player);
    }

    public TileEntityNukeMike getNukeMike() { return nukeMike; }
}