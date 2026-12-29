package com.hbm.inventory.container;

import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.machine.oil.TileEntityMachineCoker;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerMachineCoker extends AbstractContainerMenu {
    private final TileEntityMachineCoker coker;

    public ContainerMachineCoker(int id, Inventory playerInventory, TileEntityMachineCoker coker) {
        super(ModContainers.MACHINE_COKER.get(), id);
        this.coker = coker;
        var handler = coker.getItemHandler();
        addSlot(new SlotItemHandler(handler, 0, 35, 72));
        addSlot(new SlotItemHandler(handler, 1, 97, 27) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 122 + i * 18));
        for (int i = 0; i < 9; i++)
            addSlot(new Slot(playerInventory, i, 8 + i * 18, 180));
    }

    public TileEntityMachineCoker getCoker() { return coker; }
    @Override public boolean stillValid(@NotNull Player player) { return coker.isUsableByPlayer(player); }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        boolean moved;
        if (index < 2) moved = moveItemStackTo(stack, 2, slots.size(), true);
        else if (stack.getItem() instanceof IItemFluidIdentifier) moved = moveItemStackTo(stack, 0, 1, false);
        else return ItemStack.EMPTY;
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }
}
