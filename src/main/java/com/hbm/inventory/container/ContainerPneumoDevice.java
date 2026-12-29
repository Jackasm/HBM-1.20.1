package com.hbm.inventory.container;

import com.hbm.inventory.SlotPattern;
import com.hbm.tileentity.network.pneumatic.*;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerPneumoDevice extends AbstractContainerMenu {
    private final TileEntityPneumaticMachineBase device;
    private final TileEntityPneumoStorageExporter exporter;
    private final SimpleContainer samples = new SimpleContainer(9);
    private final int end;

    public ContainerPneumoDevice(int id, Inventory inv, TileEntityPneumaticMachineBase device) {
        super(ModContainers.PNEUMATIC_DEVICE.get(), id);
        this.device = device;
        exporter = device instanceof TileEntityPneumoStorageExporter e ? e : null;
        if (exporter != null) {
            for (int i = 0; i < 9; i++) {
                samples.setItem(i, exporter.getFilter(i));
                addSlot(new SlotPattern(samples, i, 17 + i % 3 * 18, 17 + i / 3 * 18, true) {
                    @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
                });
            }
        }
        int x = exporter == null ? 62 : 80;
        Container inventory = (Container)device;
        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(inventory, i, x + i % 3 * 18, 17 + i / 3 * 18) {
                @Override public boolean mayPlace(@NotNull ItemStack stack) { return exporter == null; }
            });
        }
        end = slots.size();
        for (int i = 0; i < 27; i++) addSlot(new Slot(inv, i + 9, 8 + i % 9 * 18, 103 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(inv, i, 8 + i * 18, 161));
    }

    public TileEntityPneumoStorageExporter getExporter() { return exporter; }
    @Override public boolean stillValid(@NotNull Player player) { return device.isUsableByPlayer(player); }
    @Override public void broadcastChanges() {
        if (exporter != null && device.getLevel() != null && !device.getLevel().isClientSide)
            for (int i = 0; i < 9; i++) samples.setItem(i, exporter.getFilter(i));
        super.broadcastChanges();
    }

    @Override public void clicked(int slot, int button, @NotNull ClickType type, @NotNull Player player) {
        if (exporter != null && slot >= 0 && slot < 9) {
            if (type == ClickType.PICKUP && (button == 0 || button == 1) && !player.level().isClientSide && stillValid(player) && !exporter.isRadioMode()) {
                exporter.setFilter(slot, getCarried());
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
        if (index < 0 || index >= slots.size() || exporter != null && (index < 9 || index >= end)) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (!moveItemStackTo(stack, index < end ? end : 0, index < end ? slots.size() : end, index < end)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    @Override public boolean clickMenuButton(@NotNull Player player, int id) {
        if (exporter == null || player.level().isClientSide || !stillValid(player)) return false;
        boolean continuous = exporter.isContinuous(), radio = exporter.isRadioMode();
        var mode = exporter.getRequestMode();
        switch (id) {
            case 0 -> continuous = !continuous;
            case 1 -> mode = TileEntityPneumoStorageExporter.RequestMode.values()[(mode.ordinal() + 1) % 3];
            case 2 -> radio = !radio;
            default -> { return false; }
        }
        exporter.configure(continuous, radio, mode);
        return true;
    }
}
