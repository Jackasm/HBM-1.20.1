package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.tileentity.network.TileEntityCraneGrabber;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/**
 * The first nine slots are ghost filter positions, represented on the screen
 * rather than server-owned inventory slots. Two upgrade slots are real.
 */
public class ContainerCraneGrabber extends AbstractContainerMenu {
    private final TileEntityCraneGrabber grabber;

    public ContainerCraneGrabber(int id, Inventory inv, TileEntityCraneGrabber grabber) {
        super(ModContainers.CRANE_GRABBER.get(), id);
        this.grabber = grabber;

        // Upgrade slots: ejector and stack, reversed from the original
        // inventory slot numbering but aligned with the original GUI.
        addSlot(new UpgradeTooltipSlot(grabber.upgrades(), 1, 121, 23, Component.translatable("hbm.upgrade_slot.special.crane_stack")));
        addSlot(new UpgradeTooltipSlot(grabber.upgrades(), 0, 121, 47, Component.translatable("hbm.upgrade_slot.special.crane_ejector")));

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 103 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 161));
    }

    public TileEntityCraneGrabber getGrabber() { return grabber; }

    @Override public boolean stillValid(@NotNull Player player) {
        return grabber.getLevel() != null && grabber.getLevel().getBlockEntity(grabber.getBlockPos()) == grabber
                && player.distanceToSqr(grabber.getBlockPos().getX() + 0.5,
                grabber.getBlockPos().getY() + 0.5, grabber.getBlockPos().getZ() + 0.5) <= 64;
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int dest = grabber.upgrades().isItemValid(0, stack) ? 1 :
                    grabber.upgrades().isItemValid(1, stack) ? 0 : -1;
            if (dest == -1 || !moveItemStackTo(stack, dest, dest + 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }
}
