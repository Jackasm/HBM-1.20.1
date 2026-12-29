package com.hbm.inventory.container;

import com.hbm.inventory.SlotPattern;
import com.hbm.tileentity.network.pneumatic.*;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerPneumoStorage extends AbstractContainerMenu {
    private final TileEntityPneumaticStorageBase storage;
    private final SimpleContainer samples = new SimpleContainer(3);
    private final boolean mono;
    private final int storageSlots;

    public ContainerPneumoStorage(int id, Inventory inv, TileEntityPneumaticStorageBase storage) {
        super(ModContainers.PNEUMATIC_STORAGE.get(), id);
        this.storage = storage;
        mono = storage instanceof TileEntityPneumoStorageMono;
        storageSlots = mono ? 3 : 54;
        if (mono) {
            for (int i = 0; i < 3; i++) {
                samples.setItem(i, storage.getSlotAt(i));
                addSlot(new SlotPattern(samples, i, 8, 17 + 18 * i) {
                    @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
                });
            }
        } else if (storage instanceof TileEntityPneumoStorageClutter clutter) {
            for (int i = 0; i < 54; i++) addSlot(new Slot(clutter, i, 8 + 18 * (i % 9), 17 + 18 * (i / 9)));
        }
        int y = mono ? 99 : 153;
        for (int i = 0; i < 27; i++) addSlot(new Slot(inv, i + 9, 8 + 18 * (i % 9), y + 18 * (i / 9)));
        for (int i = 0; i < 9; i++) addSlot(new Slot(inv, i, 8 + 18 * i, y + 58));
    }

    public TileEntityPneumaticStorageBase getStorage() { return storage; }
    public boolean isMono() { return mono; }

    @Override public boolean stillValid(@NotNull Player player) { return storage.isUsableByPlayer(player); }

    @Override public void broadcastChanges() {
        if (mono && storage.getLevel() != null && !storage.getLevel().isClientSide)
            for (int i = 0; i < 3; i++) samples.setItem(i, storage.getSlotAt(i));
        super.broadcastChanges();
    }

    @Override public void clicked(int slot, int button, @NotNull ClickType type, @NotNull Player player) {
        if (mono && slot >= 0 && slot < 3) {
            if (type == ClickType.PICKUP && (button == 0 || button == 1) && !player.level().isClientSide && stillValid(player)) {
                ((TileEntityPneumoStorageMono) storage).setType(slot, getCarried());
                broadcastChanges();
            }
            return;
        }
        super.clicked(slot, button, type, player);
    }

    @Override public boolean canTakeItemForPickAll(@NotNull ItemStack stack, @NotNull Slot slot) {
        return slot.container != samples && super.canTakeItemForPickAll(stack, slot);
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (mono || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (!moveItemStackTo(stack, index < storageSlots ? storageSlots : 0,
                index < storageSlots ? slots.size() : storageSlots, index < storageSlots)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    @Override public boolean clickMenuButton(@NotNull Player player, int id) {
        if (id != 0 || player.level().isClientSide || !stillValid(player)) return false;
        storage.nextPressure();
        return true;
    }
}
