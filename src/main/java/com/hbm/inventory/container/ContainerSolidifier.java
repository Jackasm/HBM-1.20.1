package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.tileentity.machine.oil.TileEntityMachineSolidifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerSolidifier extends AbstractContainerMenu {
    private final TileEntityMachineSolidifier solidifier;

    public ContainerSolidifier(int id, Inventory player, TileEntityMachineSolidifier tile) {
        super(ModContainers.MACHINE_SOLIDIFIER.get(), id);
        solidifier = tile;
        var handler = tile.getItemHandler();
        addSlot(new SlotItemHandler(handler, 0, 71, 45));
        addSlot(new SlotItemHandler(handler, 1, 134, 72));
        addSlot(new UpgradeTooltipSlot(handler, 2, 98, 36, tile));
        addSlot(new UpgradeTooltipSlot(handler, 3, 98, 54, tile));
        addSlot(new SlotItemHandler(handler, 4, 71, 72));
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlot(new Slot(player, j + i * 9 + 9, 8 + j * 18, 122 + i * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, 180));
    }

    public TileEntityMachineSolidifier getSolidifier() { return solidifier; }
    @Override public boolean stillValid(@NotNull Player player) { return solidifier.isUsableByPlayer(player); }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < 5) {
            if (!moveItemStackTo(stack, 5, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 1, 5, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
