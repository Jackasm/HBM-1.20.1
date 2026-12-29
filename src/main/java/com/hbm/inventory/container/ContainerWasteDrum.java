package com.hbm.inventory.container;

import com.hbm.inventory.recipes.FuelPoolRecipes;
import com.hbm.tileentity.machine.TileEntityWasteDrum;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerWasteDrum extends AbstractContainerMenu {
    private final BlockPos pos;
    private static final int[][] POSITIONS = {
            {71,21},{89,21},{53,39},{71,39},{89,39},{107,39},
            {53,57},{71,57},{89,57},{107,57},{71,75},{89,75}
    };

    public ContainerWasteDrum(int id, Inventory inv, BlockPos pos) {
        super(ModContainers.MACHINE_WASTE_DRUM.get(), id);
        this.pos = pos;
        ItemStackHandler handler = inv.player.level().getBlockEntity(pos) instanceof TileEntityWasteDrum drum
                ? drum.getInventory() : new ItemStackHandler(12);
        for (int i = 0; i < POSITIONS.length; i++) {
            addSlot(new SlotItemHandler(handler, i, POSITIONS[i][0], POSITIONS[i][1]) {
                @Override public boolean mayPlace(ItemStack stack) { return FuelPoolRecipes.accepts(stack); }
                @Override public int getMaxStackSize() { return 1; }
            });
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 107 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col, 8 + col * 18, 165));
    }

    @Override public boolean stillValid(Player player) {
        return player.level().getBlockEntity(pos) instanceof TileEntityWasteDrum drum
                && drum.isUsableByPlayer(player);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (!stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 12) {
            if (!moveItemStackTo(stack, 12, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!FuelPoolRecipes.accepts(stack) || !moveItemStackTo(stack, 0, 12, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }
}
