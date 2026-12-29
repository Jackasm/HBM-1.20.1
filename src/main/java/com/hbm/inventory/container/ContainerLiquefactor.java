package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.tileentity.machine.oil.TileEntityMachineLiquefactor;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerLiquefactor extends AbstractContainerMenu {
    private final TileEntityMachineLiquefactor liquefactor;

    public ContainerLiquefactor(int id, Inventory player, TileEntityMachineLiquefactor tile) {
        super(ModContainers.MACHINE_LIQUEFACTOR.get(), id);
        liquefactor = tile;
        var handler = tile.getItemHandler();
        addSlot(new SlotItemHandler(handler, 0, 35, 54));
        addSlot(new SlotItemHandler(handler, 1, 134, 72));
        addSlot(new UpgradeTooltipSlot(handler, 2, 98, 36, tile));
        addSlot(new UpgradeTooltipSlot(handler, 3, 98, 54, tile));
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlot(new Slot(player, j + i * 9 + 9, 8 + j * 18, 122 + i * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, 180));
    }

    public TileEntityMachineLiquefactor getLiquefactor() { return liquefactor; }
    @Override public boolean stillValid(@NotNull Player player) { return liquefactor.isUsableByPlayer(player); }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < 4) {
            if (!moveItemStackTo(stack, 4, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 4, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
