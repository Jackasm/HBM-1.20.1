package com.hbm.inventory.container;

import com.hbm.tileentity.network.TileEntityCraneRouter;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** The 30 pattern slots are client-rendered ghost slots, not real inventory. */
public class ContainerCraneRouter extends AbstractContainerMenu {
    private final TileEntityCraneRouter router;

    public ContainerCraneRouter(int id, Inventory inv, TileEntityCraneRouter router) {
        super(ModContainers.CRANE_ROUTER.get(), id);
        this.router = router;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 47 + col * 18, 119 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 47 + col * 18, 177));
    }

    public TileEntityCraneRouter getRouter() { return router; }

    @Override public boolean stillValid(@NotNull Player player) {
        return router.getLevel() != null && router.getLevel().getBlockEntity(router.getBlockPos()) == router
                && player.distanceToSqr(router.getBlockPos().getX() + 0.5,
                router.getBlockPos().getY() + 0.5, router.getBlockPos().getZ() + 0.5) <= 64;
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (!moveItemStackTo(stack, index < 27 ? 27 : 0, index < 27 ? 36 : 27, false))
            return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
