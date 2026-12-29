package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntitySILEX;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerSILEX extends AbstractContainerMenu {
    public final TileEntitySILEX tile;
    public ContainerSILEX(int id, Inventory player, TileEntitySILEX tile) {
        super(ModContainers.MACHINE_SILEX.get(), id);
        this.tile = tile;
        int[][] coords = {{80,12},{8,24},{26,24},{44,24},{116,90},{134,72},{152,72},{134,90},{152,90},{134,108},{152,108}};
        for (int i = 0; i < coords.length; i++) {
            final int slot = i;
            addSlot(new SlotItemHandler(tile.inventory, i, coords[i][0], coords[i][1]) {
                @Override public boolean mayPlace(ItemStack stack) { return slot < 3; }
            });
        }
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlot(new Slot(player, j + i * 9 + 9, 8 + j * 18, 140 + i * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, 198));
    }
    @Override public boolean clickMenuButton(Player player, int id) {
        if (id != 0 || !stillValid(player) || player.level().isClientSide) return false;
        tile.clearMaterial();
        tile.setChanged();
        tile.networkPackNT(50);
        return true;
    }
    @Override public boolean stillValid(Player player) { return tile.isUsableByPlayer(player); }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < 11) {
            if (!moveItemStackTo(stack, 11, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int target = stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier ? 1
                    : com.hbm.inventory.FluidContainerRegistry.getFluidContent(stack, tile.tank.getTankType()) > 0 ? 2 : 0;
            if (!moveItemStackTo(stack, target, target + 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
