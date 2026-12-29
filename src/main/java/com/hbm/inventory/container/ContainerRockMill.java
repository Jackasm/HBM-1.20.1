package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.tileentity.machine.TileEntityRockMill;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerRockMill extends AbstractContainerMenu {
    private final TileEntityRockMill mill;

    public ContainerRockMill(int id, Inventory player, TileEntityRockMill mill) {
        super(ModContainers.ROCK_MILL.get(), id);
        this.mill = mill;
        addSlot(new SlotItemHandler(mill.inventory(), 0, 152, 91));
        addSlot(new SlotItemHandler(mill.inventory(), 1, 35, 90));
        for (int i = 0; i < 3; i++) addSlot(new SlotItemHandler(mill.inventory(), 2 + i, 8 + i * 18, 27));
        for (int i = 0; i < 3; i++) addSlot(new SlotItemHandler(mill.inventory(), 5 + i, 80 + i * 18, 27));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(player, 9 + row * 9 + column, 8 + column * 18, 138 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) addSlot(new Slot(player, column, 8 + column * 18, 196));
    }

    public TileEntityRockMill mill() { return mill; }

    @Override public boolean stillValid(Player player) { return mill.isUsableByPlayer(player); }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack current = slot.getItem();
        ItemStack result = current.copy();
        boolean moved;
        if (index < 8) moved = moveItemStackTo(current, 8, slots.size(), true);
        else if (current.getItem() instanceof IBatteryItem) moved = moveItemStackTo(current, 0, 1, false);
        else if (current.getItem() instanceof ItemBlueprints) moved = moveItemStackTo(current, 1, 2, false);
        else moved = moveItemStackTo(current, 2, 5, false);
        if (!moved) return ItemStack.EMPTY;
        if (current.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, current);
        return result;
    }
}
