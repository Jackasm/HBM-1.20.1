package com.hbm.inventory.container;

import com.hbm.tileentity.network.TileEntityCraneInserter;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerCraneInserter extends AbstractContainerMenu {
    private final TileEntityCraneInserter inserter;

    public ContainerCraneInserter(int id, Inventory playerInventory, TileEntityCraneInserter inserter) {
        super(ModContainers.CRANE_INSERTER.get(), id);
        this.inserter = inserter;
        addDataSlot(new net.minecraft.world.inventory.DataSlot() {
            @Override public int get() { return inserter.destroyer() ? 1 : 0; }
            @Override public void set(int value) { inserter.setClientDestroyer(value != 0); }
        });
        for (int i = 0; i < 21; i++)
            addSlot(new SlotItemHandler(inserter.inventory(), i, 8 + (i % 7) * 18, 17 + (i / 7) * 18));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 103 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 161));
    }

    public TileEntityCraneInserter getInserter() { return inserter; }

    @Override public boolean stillValid(@NotNull Player player) {
        return inserter.getLevel() != null && inserter.getLevel().getBlockEntity(inserter.getBlockPos()) == inserter
                && player.distanceToSqr(inserter.getBlockPos().getX() + 0.5,
                inserter.getBlockPos().getY() + 0.5, inserter.getBlockPos().getZ() + 0.5) <= 64;
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (!moveItemStackTo(stack, index < 21 ? 21 : 0, index < 21 ? slots.size() : 21, index < 21))
            return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }
}
