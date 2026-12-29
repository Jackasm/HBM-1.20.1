package com.hbm.inventory.container;

import com.hbm.tileentity.bomb.TileEntityNukeSolinium;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerNukeSolinium extends AbstractContainerMenu {

    private final TileEntityNukeSolinium nukeSolinium;

    public ContainerNukeSolinium(int id, Inventory inv, TileEntityNukeSolinium te) {
        super(ModContainers.NUKE_SOLINIUM.get(), id);
        this.nukeSolinium = te;

        addComponentSlot(0, 26, 18);
        addComponentSlot(1, 53, 18);
        addComponentSlot(2, 107, 18);
        addComponentSlot(3, 134, 18);
        addComponentSlot(4, 80, 36);
        addComponentSlot(5, 26, 54);
        addComponentSlot(6, 53, 54);
        addComponentSlot(7, 107, 54);
        addComponentSlot(8, 134, 54);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 140 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(inv, i, 8 + i * 18, 198));
        }
    }

    private void addComponentSlot(int index, int x, int y) {
        addSlot(new Slot(nukeSolinium, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(nukeSolinium.componentForSlot(index));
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

            int componentSlots = nukeSolinium.getContainerSize();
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
        return nukeSolinium.stillValid(player);
    }

    public TileEntityNukeSolinium getNukeSolinium() { return nukeSolinium; }
}