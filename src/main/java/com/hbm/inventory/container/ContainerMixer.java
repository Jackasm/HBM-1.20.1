package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.tileentity.machine.TileEntityMachineMixer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerMixer extends AbstractContainerMenu {
    private final TileEntityMachineMixer mixer;

    public ContainerMixer(int id, Inventory player, TileEntityMachineMixer tile) {
        super(ModContainers.MACHINE_MIXER.get(), id);
        mixer = tile;
        var handler = tile.getItemHandler();
        addSlot(new SlotItemHandler(handler, 0, 12, 72));
        addSlot(new SlotItemHandler(handler, 1, 52, 72));
        addSlot(new SlotItemHandler(handler, 2, 126, 72));
        addSlot(new UpgradeTooltipSlot(handler, 3, 148, 18, tile));
        addSlot(new UpgradeTooltipSlot(handler, 4, 148, 36, tile));
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlot(new Slot(player, j + i * 9 + 9, 8 + j * 18, 122 + i * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, 180));
    }

    public TileEntityMachineMixer getMixer() { return mixer; }
    @Override public boolean stillValid(@NotNull Player player) { return mixer.isUsableByPlayer(player); }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < 5) {
            if (!moveItemStackTo(stack, 5, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 5, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
