package com.hbm.inventory.container;

import com.hbm.tileentity.bomb.TileEntityNukeGadget;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerNukeGadget extends AbstractContainerMenu {

    private final TileEntityNukeGadget nukeGadget;

    public ContainerNukeGadget(int id, Inventory inv, TileEntityNukeGadget te) {
        super(ModContainers.NUKE_GADGET.get(), id);
        this.nukeGadget = te;

        addComponentSlot(0, 26, 35);
        addComponentSlot(1, 8, 17);
        addComponentSlot(2, 44, 17);
        addComponentSlot(3, 8, 53);
        addComponentSlot(4, 44, 53);
        addComponentSlot(5, 98, 35);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(inv, i, 8 + i * 18, 142));
        }
    }

    private void addComponentSlot(int index, int x, int y) {
        addSlot(new Slot(nukeGadget, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(nukeGadget.componentForSlot(index));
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

            int componentSlots = nukeGadget.getContainerSize();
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
        return nukeGadget.stillValid(player);
    }

    public TileEntityNukeGadget getNukeGadget() { return nukeGadget; }
}