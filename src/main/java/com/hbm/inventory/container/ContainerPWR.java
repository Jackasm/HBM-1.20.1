package com.hbm.inventory.container;

import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.PWRFuel;
import com.hbm.tileentity.machine.pwr.TileEntityPWRController;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerPWR extends AbstractContainerMenu {
    private final BlockPos pos;

    public ContainerPWR(int id, Inventory inv, BlockPos pos) {
        super(ModContainers.PWR.get(), id);
        this.pos = pos;
        ItemStackHandler handler = inv.player.level().getBlockEntity(pos) instanceof TileEntityPWRController core
                ? core.getInventory() : new ItemStackHandler(3);
        addSlot(new SlotItemHandler(handler, 0, 53, 5));
        addSlot(new SlotItemHandler(handler, 1, 89, 32) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(handler, 2, 8, 59));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 106 + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col, 8 + col * 18, 164));
    }

    public BlockPos getPos() { return pos; }

    @Override public boolean stillValid(Player player) {
        return player.level().getBlockEntity(pos) instanceof TileEntityPWRController core
                && core.isUsableByPlayer(player)
                && (player.level().isClientSide || core.isAssembled());
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (id < 0 || id > 100 || player.containerMenu != this || !stillValid(player)
                || !(player.level().getBlockEntity(pos) instanceof TileEntityPWRController core)) return false;
        core.setRodTarget(id);
        return true;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size() || !stillValid(player)) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 3) {
            if (!moveItemStackTo(stack, 3, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int target = stack.getItem() instanceof IItemFluidIdentifier ? 2 : PWRFuel.fromStack(stack) != null ? 0 : -1;
            if (target < 0 || !moveItemStackTo(stack, target, target + 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }
}
