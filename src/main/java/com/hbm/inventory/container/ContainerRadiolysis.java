package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityMachineRadiolysis;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerRadiolysis extends AbstractContainerMenu {
    private final TileEntityMachineRadiolysis radiolysis;

    public ContainerRadiolysis(int id, Inventory player, TileEntityMachineRadiolysis tile) {
        super(ModContainers.MACHINE_RADIOLYSIS.get(), id);
        radiolysis = tile;
        var handler = tile.getItemHandler();
        for (int i = 0; i < 2; i++)
            for (int j = 0; j < 5; j++)
                addSlot(new SlotItemHandler(handler, j + i * 5, 188 + i * 18, 8 + j * 18));
        addSlot(new SlotItemHandler(handler, 10, 34, 17));
        addSlot(new SlotItemHandler(handler, 11, 34, 53) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(handler, 12, 148, 17));
        addSlot(new SlotItemHandler(handler, 13, 148, 53) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(handler, 14, 8, 53));
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlot(new Slot(player, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, 142));
    }

    public TileEntityMachineRadiolysis getRadiolysis() { return radiolysis; }
    @Override public boolean stillValid(@NotNull Player player) { return radiolysis.isUsableByPlayer(player); }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < 15) {
            if (!moveItemStackTo(stack, 15, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 15, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
