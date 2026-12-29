package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.tileentity.storage.TileEntityBatteryREDD;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerBatteryREDD extends AbstractContainerMenu {
    private final TileEntityBatteryREDD battery;

    public ContainerBatteryREDD(int id, Inventory player, TileEntityBatteryREDD battery) {
        super(ModContainers.REDD_BATTERY.get(), id);
        this.battery = battery;
        for (int i = 0; i < 2; i++) {
            addSlot(new SlotItemHandler(battery.getItemHandler(), i, 26 + i * 54, 53) {
                @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof IBatteryItem; }
            });
        }
        for (int i = 0; i < 27; i++) addSlot(new Slot(player, i + 9, 8 + i % 9 * 18, 99 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, 157));
    }

    public TileEntityBatteryREDD getBattery() { return battery; }
    @Override public boolean stillValid(Player player) { return battery.isUsableByPlayer(player); }
    @Override public boolean clickMenuButton(Player player, int button) { return battery.configure(player, button); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack remaining = slot.getItem();
        ItemStack original = remaining.copy();
        if (!(index < 2 ? moveItemStackTo(remaining, 2, slots.size(), true) : moveItemStackTo(remaining, 0, 2, false))) {
            return ItemStack.EMPTY;
        }
        if (remaining.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        return original;
    }
}
