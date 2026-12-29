package com.hbm.inventory.container;

import com.hbm.tileentity.bomb.TileEntityNukeFleija;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerNukeFleija extends AbstractContainerMenu {

    private final TileEntityNukeFleija nukeFleija;

    public ContainerNukeFleija(int id, Inventory inv, TileEntityNukeFleija te) {
        super(ModContainers.NUKE_FLEIJA.get(), id);
        this.nukeFleija = te;

        addComponentSlot(0, 8, 36);
        addComponentSlot(1, 152, 36);
        for (int row = 0; row < 3; row++) {
            int y = 18 + row * 18;
            addComponentSlot(2 + row, 44, y);
        }
        for (int row = 0; row < 3; row++) {
            int y = 18 + row * 18;
            addComponentSlot(5 + row * 2, 80, y);
            addComponentSlot(6 + row * 2, 98, y);
        }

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
        addSlot(new Slot(nukeFleija, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(nukeFleija.componentForSlot(index));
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

            int componentSlots = nukeFleija.getContainerSize();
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
        return nukeFleija.stillValid(player);
    }

    public TileEntityNukeFleija getNukeFleija() { return nukeFleija; }
}