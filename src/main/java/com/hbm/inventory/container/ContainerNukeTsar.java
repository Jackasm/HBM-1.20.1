package com.hbm.inventory.container;

import com.hbm.tileentity.bomb.TileEntityNukeTsar;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerNukeTsar extends AbstractContainerMenu {

    private final TileEntityNukeTsar nukeTsar;

    public ContainerNukeTsar(int id, Inventory inv, TileEntityNukeTsar te) {
        super(ModContainers.NUKE_TSAR.get(), id);
        this.nukeTsar = te;

        addComponentSlot(0, 48, 101);
        addComponentSlot(1, 66, 101);
        addComponentSlot(2, 84, 101);
        addComponentSlot(3, 102, 101);
        addComponentSlot(4, 55, 51);
        addComponentSlot(5, 138, 101);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(inv, j + i * 9 + 9, 48 + j * 18, 151 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(inv, i, 48 + i * 18, 209));
        }
    }

    private void addComponentSlot(int index, int x, int y) {
        addSlot(new Slot(nukeTsar, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(nukeTsar.componentForSlot(index));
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

            int componentSlots = nukeTsar.getContainerSize();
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
        return nukeTsar.stillValid(player);
    }

    public TileEntityNukeTsar getNukeTsar() { return nukeTsar; }
}