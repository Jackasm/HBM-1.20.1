package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerCoreEmitter extends AbstractContainerMenu {
    public final TileEntityCoreEmitter tile;

    public ContainerCoreEmitter(int id, Inventory player, TileEntityCoreEmitter tile) {
        super(ModContainers.DFC_EMITTER.get(), id);
        this.tile = tile;
        for (int i = 0; i < 27; i++) addSlot(new Slot(player, i + 9, 8 + i % 9 * 18, 84 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, 142));
    }

    @Override public boolean stillValid(Player player) {
        return tile.getLevel() == player.level() && player.level().getBlockEntity(tile.getBlockPos()) == tile
                && player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(tile.getBlockPos())) <= 64;
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (!stillValid(player) || player.level().isClientSide) return false;
        if (id == 0) tile.isOn = !tile.isOn;
        else if (id >= 1 && id <= 100) tile.watts = id;
        else return false;
        tile.setChanged();
        return true;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (stack.isEmpty() || !(index < 27 ? moveItemStackTo(stack, 27, 36, false)
                : moveItemStackTo(stack, 0, 27, false))) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }
}
