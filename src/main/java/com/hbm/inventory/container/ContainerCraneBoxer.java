package com.hbm.inventory.container;

import com.hbm.tileentity.network.TileEntityCraneBoxer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/** 21 boxer slots followed by the player's 36 inventory slots. */
public class ContainerCraneBoxer extends AbstractContainerMenu {
    private final TileEntityCraneBoxer boxer;

    public ContainerCraneBoxer(int id, Inventory inventory, TileEntityCraneBoxer boxer) {
        super(ModContainers.CRANE_BOXER.get(), id);
        this.boxer = boxer;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 7; col++)
                addSlot(new SlotItemHandler(boxer.inventory(), row * 7 + col, 26 + col * 18, 17 + row * 18));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 103 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, 8 + col * 18, 161));
    }

    public TileEntityCraneBoxer getBoxer() { return boxer; }

    @Override public boolean stillValid(@NotNull Player player) {
        return boxer.getLevel() != null && boxer.getLevel().getBlockEntity(boxer.getBlockPos()) == boxer
                && player.distanceToSqr(boxer.getBlockPos().getX() + 0.5,
                boxer.getBlockPos().getY() + 0.5, boxer.getBlockPos().getZ() + 0.5) <= 64;
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < 21) {
            if (!moveItemStackTo(stack, 21, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 21, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }
}
