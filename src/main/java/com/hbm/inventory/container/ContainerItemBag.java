package com.hbm.inventory.container;

import com.hbm.inventory.ItemBagInventory;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

abstract class ContainerItemBag extends AbstractContainerMenu {
    private static final int OFFHAND_SLOT = 40;

    private final ItemStack openedBag;
    private final int inventorySlot;
    private final int bagSize;

    static int heldSlot(Inventory inventory, InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? inventory.selected : OFFHAND_SLOT;
    }

    protected ContainerItemBag(MenuType<?> type, int id, Inventory playerInventory, ItemStack openedBag,
                               int inventorySlot, ItemBagInventory bag, int columns, int bagX, int playerY) {
        super(type, id);
        this.openedBag = openedBag;
        this.inventorySlot = inventorySlot;
        this.bagSize = bag.getContainerSize();

        for (int i = 0; i < bagSize; i++) {
            addSlot(new Slot(bag, i, bagX + i % columns * 18, 18 + i / columns * 18) {
                @Override public boolean mayPlace(@NotNull ItemStack stack) {
                    return bag.canPlaceItem(getSlotIndex(), stack);
                }
            });
        }
        for (int i = 0; i < 27; i++) {
            addPlayerSlot(playerInventory, i + 9, 8 + i % 9 * 18, playerY + i / 9 * 18);
        }
        for (int i = 0; i < 9; i++) {
            addPlayerSlot(playerInventory, i, 8 + i * 18, playerY + 58);
        }
    }

    private void addPlayerSlot(Inventory inventory, int inventoryIndex, int x, int y) {
        addSlot(new Slot(inventory, inventoryIndex, x, y) {
            @Override public boolean mayPickup(Player player) { return inventoryIndex != inventorySlot; }
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return inventoryIndex != inventorySlot; }
        });
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return player.level().isClientSide || player.getInventory().getItem(inventorySlot) == openedBag;
    }

    @Override
    public void clicked(int index, int button, @NotNull ClickType type, @NotNull Player player) {
        if (!stillValid(player) || (type == ClickType.SWAP && button == inventorySlot)) return;
        if (index >= bagSize && index < slots.size() && getSlot(index).getSlotIndex() == inventorySlot) return;
        super.clicked(index, button, type, player);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (!stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = getSlot(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < bagSize) {
            if (!moveItemStackTo(stack, bagSize, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            // Vanilla merges into occupied slots before checking mayPlace for empty slots.
            if (!getSlot(0).mayPlace(stack) || !moveItemStackTo(stack, 0, bagSize, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
