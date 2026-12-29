package com.hbm.inventory.container;

import com.hbm.tileentity.bomb.TileEntityNukePrototype;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerNukePrototype extends AbstractContainerMenu {

    private final TileEntityNukePrototype nukePrototype;

    public ContainerNukePrototype(int id, Inventory inv, TileEntityNukePrototype te) {
        super(ModContainers.NUKE_PROTOTYPE.get(), id);
        this.nukePrototype = te;

        addComponentSlot(0, 8, 35);
        addComponentSlot(1, 26, 35);
        addComponentSlot(2, 44, 26);
        addComponentSlot(3, 44, 44);
        addComponentSlot(4, 62, 26);
        addComponentSlot(5, 62, 44);
        addComponentSlot(6, 80, 26);
        addComponentSlot(7, 80, 44);
        addComponentSlot(8, 98, 26);
        addComponentSlot(9, 98, 44);
        addComponentSlot(10, 116, 26);
        addComponentSlot(11, 116, 44);
        addComponentSlot(12, 134, 35);
        addComponentSlot(13, 152, 35);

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
        addSlot(new Slot(nukePrototype, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(nukePrototype.componentForSlot(index));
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

            int componentSlots = nukePrototype.getContainerSize();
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
        return nukePrototype.stillValid(player);
    }

    public TileEntityNukePrototype getNukePrototype() { return nukePrototype; }
}