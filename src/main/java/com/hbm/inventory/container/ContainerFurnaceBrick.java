package com.hbm.inventory.container;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public final class ContainerFurnaceBrick extends AbstractContainerMenu {
    private final Container furnace;
    private final ContainerData data;

    public ContainerFurnaceBrick(int id, Inventory inv) {
        this(id, inv, new SimpleContainer(4), new SimpleContainerData(4));
    }

    public ContainerFurnaceBrick(int id, Inventory inv, Container furnace, ContainerData data) {
        super(ModContainers.FURNACE_BRICK.get(), id);
        this.furnace = furnace;
        this.data = data;
        addDataSlots(data);
        addSlot(new Slot(furnace, 0, 62, 35));
        addSlot(new Slot(furnace, 1, 35, 17) {
            @Override public boolean mayPlace(ItemStack stack) { return AbstractFurnaceBlockEntity.isFuel(stack); }
        });
        addSlot(new FurnaceResultSlot(inv.player, furnace, 2, 116, 35));
        addSlot(new Slot(furnace, 3, 35, 53) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++)
            for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x + row * 9 + 9, 8 + x * 18, 84 + row * 18));
        for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x, 8 + x * 18, 142));
    }

    public int flame() { return data.get(0) * 13 / Math.max(1, data.get(1)); }
    public int arrow() { return data.get(2) * 24 / Math.max(1, data.get(3)); }

    @Override public boolean stillValid(Player player) { return furnace.stillValid(player); }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = getSlot(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < 4) {
            if (!moveItemStackTo(stack, 4, slots.size(), true)) return ItemStack.EMPTY;
            if (index == 2) slot.onQuickCraft(stack, original);
        } else {
            int target = getSlot(1).mayPlace(stack) ? 1 : 0;
            if (!moveItemStackTo(stack, target, target + 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
