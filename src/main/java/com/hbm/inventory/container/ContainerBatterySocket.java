package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.tileentity.storage.TileEntityBatterySocket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerBatterySocket extends AbstractContainerMenu {
    private final TileEntityBatterySocket battery;

    public ContainerBatterySocket(int id, Inventory player, TileEntityBatterySocket battery) {
        super(ModContainers.BATTERY_SOCKET.get(), id);
        this.battery = battery;
        for (int i = 0; i < 1; i++) {
            addSlot(new SlotItemHandler(battery.getStorage(), i, 35, 35) {
                @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof IBatteryItem; }
            });
        }
        for (int i = 0; i < 27; i++) addSlot(new Slot(player, i + 9, 8 + i % 9 * 18, 99 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, 157));
    }

    public TileEntityBatterySocket getBattery() { return battery; }
    @Override public boolean stillValid(Player player) { return battery.isUsableByPlayer(player); }
    @Override public boolean clickMenuButton(Player player, int button) { return battery.configure(player, button); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack remaining = slot.getItem();
        ItemStack original = remaining.copy();
        if (!(index < 1 ? moveItemStackTo(remaining, 1, slots.size(), true) : moveItemStackTo(remaining, 0, 1, false))) {
            return ItemStack.EMPTY;
        }
        if (remaining.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        return original;
    }
}
