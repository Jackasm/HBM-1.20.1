package com.hbm.inventory.container;

import com.hbm.tileentity.bomb.TileEntityNukeBoy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerNukeBoy extends AbstractContainerMenu {

    private final TileEntityNukeBoy nukeBoy;

    public ContainerNukeBoy(int id, Inventory inv, TileEntityNukeBoy te) {
        super(ModContainers.NUKE_BOY.get(), id);
        this.nukeBoy = te;

        for (int slot = 0; slot < te.getContainerSize(); slot++) {
            addComponentSlot(slot, 26 + 18 * slot, 36);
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
        addSlot(new Slot(nukeBoy, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(nukeBoy.componentForSlot(index));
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

            int componentSlots = nukeBoy.getContainerSize();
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
        return nukeBoy.stillValid(player);
    }

    public TileEntityNukeBoy getNukeBoy() { return nukeBoy; }
}