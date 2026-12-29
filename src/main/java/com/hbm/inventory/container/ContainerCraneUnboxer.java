package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.tileentity.network.TileEntityCraneUnboxer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerCraneUnboxer extends AbstractContainerMenu {
    private final TileEntityCraneUnboxer unboxer;

    public ContainerCraneUnboxer(int id, Inventory inv, TileEntityCraneUnboxer unboxer) {
        super(ModContainers.CRANE_UNBOXER.get(), id);
        this.unboxer = unboxer;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 7; col++)
                addSlot(new SlotItemHandler(unboxer.inventory(), col + row * 7,
                        8 + col * 18, 17 + row * 18));
        addSlot(new UpgradeTooltipSlot(unboxer.upgrades(), 0, 152, 23, Component.translatable("hbm.upgrade_slot.special.crane_stack")));
        addSlot(new UpgradeTooltipSlot(unboxer.upgrades(), 1, 152, 47, Component.translatable("hbm.upgrade_slot.special.crane_ejector")));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, 9 + row * 9 + col, 8 + col * 18, 103 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 161));
    }

    public TileEntityCraneUnboxer getUnboxer() { return unboxer; }

    @Override public boolean stillValid(@NotNull Player player) {
        return unboxer.getLevel() != null
                && unboxer.getLevel().getBlockEntity(unboxer.getBlockPos()) == unboxer
                && player.distanceToSqr(unboxer.getBlockPos().getX() + 0.5,
                unboxer.getBlockPos().getY() + 0.5, unboxer.getBlockPos().getZ() + 0.5) <= 64;
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < 23) {
            if (!moveItemStackTo(stack, 23, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int upgrade = unboxer.upgrades().isItemValid(0, stack) ? 21
                    : unboxer.upgrades().isItemValid(1, stack) ? 22 : -1;
            if (upgrade >= 0 && moveItemStackTo(stack, upgrade, upgrade + 1, false)) {
                // upgrade moved
            } else if (!moveItemStackTo(stack, 0, 21, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }
}
