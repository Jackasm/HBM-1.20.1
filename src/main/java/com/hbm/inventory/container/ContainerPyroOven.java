package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.oil.TileEntityMachinePyroOven;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/** Original Pyro Oven GUI slot coordinates, including the two upgrade slots. */
public class ContainerPyroOven extends AbstractContainerMenu {
    public final TileEntityMachinePyroOven pyro;

    public ContainerPyroOven(int windowId, Inventory playerInventory, TileEntityMachinePyroOven tile) {
        super(ModContainers.PYRO_OVEN.get(), windowId);
        pyro = tile;
        var handler = tile.getItemHandler();
        addSlot(new SlotItemHandler(handler, 0, 152, 72));
        addSlot(new SlotItemHandler(handler, 1, 35, 45));
        addSlot(new SlotItemHandler(handler, 2, 89, 45) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(handler, 3, 8, 72));
        addSlot(new UpgradeTooltipSlot(handler, 4, 71, 72, tile));
        addSlot(new UpgradeTooltipSlot(handler, 5, 89, 72, tile));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 122 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 180));
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 6) {
            if (!moveItemStackTo(stack, 6, slots.size(), true)) return ItemStack.EMPTY;
        } else if (stack.getItem() instanceof ItemMachineUpgrade) {
            if (!moveItemStackTo(stack, 4, 6, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 1, 2, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override public boolean stillValid(@NotNull Player player) {
        return pyro.isUsableByPlayer(player);
    }
}
