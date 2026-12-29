package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityFEL;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerFEL extends AbstractContainerMenu {
    public final TileEntityFEL tile;
    public ContainerFEL(int id, Inventory player, TileEntityFEL tile) {
        super(ModContainers.MACHINE_FEL.get(), id);
        this.tile = tile;
        addSlot(new SlotItemHandler(tile.inventory, 0, 182, 144));
        addSlot(new SlotItemHandler(tile.inventory, 1, 141, 23) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof com.hbm.items.machine.ItemFELCrystal; }
        });
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlot(new Slot(player, j + i * 9 + 9, 8 + j * 18, 83 + i * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, 141));
    }
    @Override public boolean clickMenuButton(Player player, int id) {
        if (id != 2 || !stillValid(player) || player.level().isClientSide) return false;
        tile.isOn = !tile.isOn;
        tile.setChanged();
        tile.networkPackNT(250);
        return true;
    }
    @Override public boolean stillValid(Player player) { return tile.isUsableByPlayer(player); }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, slots.size(), false)) return ItemStack.EMPTY;
        } else {
            int target = stack.getItem() instanceof com.hbm.api.energy.IBatteryItem ? 0 : 1;
            if (!moveItemStackTo(stack, target, target + 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
