package com.hbm.inventory.container;

import net.minecraft.world.inventory.DataSlot;
import com.hbm.tileentity.machine.TileEntityStorageDrum;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerStorageDrum extends AbstractContainerMenu {
    private final BlockPos pos;
    private final DataSlot[] levels = {DataSlot.standalone(), DataSlot.standalone()};
    private final TileEntityStorageDrum drum;

    public int fill(int tank) { return levels[tank].get(); }

    @Override public void broadcastChanges() {
        if (drum != null && !drum.getLevel().isClientSide) {
            for (int i = 0; i < 2; i++) levels[i].set(drum.getAllTanks()[i].getFill());
        }
        super.broadcastChanges();
    }

    public ContainerStorageDrum(int id, Inventory inv, BlockPos pos) {
        super(ModContainers.MACHINE_STORAGE_DRUM.get(), id);
        this.pos = pos;
        drum = inv.player.level().getBlockEntity(pos) instanceof TileEntityStorageDrum tile ? tile : null;
        ItemStackHandler handler = drum != null ? drum.getInventory() : new ItemStackHandler(24);
        for (var level : levels) addDataSlot(level);
        int index = 0;
        for (int y = 0; y < 6; y++) {
            for (int x = 0; x < 6; x++) {
                if (x + y < 2 || x + y > 8 || Math.abs(x - y) > 3) continue;
                addSlot(new SlotItemHandler(handler, index++, 35 + x * 18, 24 + y * 18) {
                    @Override public int getMaxStackSize() { return 1; }
                });
            }
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 152 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col, 8 + col * 18, 210));
    }

    @Override public boolean stillValid(Player player) {
        return drum != null && player.level().getBlockEntity(pos) == drum
                && drum.isUsableByPlayer(player);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (!stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 24) {
            if (!moveItemStackTo(stack, 24, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!drum.getInventory().isItemValid(0, stack) || !moveItemStackTo(stack, 0, 24, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }
}
