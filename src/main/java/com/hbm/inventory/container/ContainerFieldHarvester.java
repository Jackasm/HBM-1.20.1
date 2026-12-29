package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityFieldHarvester;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerFieldHarvester extends AbstractContainerMenu {
    public static final int MACHINE_LEFT = 28;
    public static final int INVENTORY_TOP = 120;
    private static final int MACHINE_SLOTS = 12;
    public final TileEntityFieldHarvester machine;

    public ContainerFieldHarvester(int id, Inventory player, TileEntityFieldHarvester machine) {
        super(ModContainers.FIELD_HARVESTER.get(), id);
        this.machine = machine;
        for (int i = 0; i < 9; i++) {
            addSlot(new SlotItemHandler(machine.storage, i, MACHINE_LEFT + 56 + i % 3 * 18, 43 + i / 3 * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
            });
        }
        addSlot(new SlotItemHandler(machine.storage, TileEntityFieldHarvester.FUEL_INPUT, MACHINE_LEFT + 32, 25) {
            @Override public boolean mayPlace(ItemStack stack) {
                return TileEntityFieldHarvester.acceptsFuelContainer(stack);
            }
        });
        addSlot(new SlotItemHandler(machine.storage, TileEntityFieldHarvester.EMPTY_OUTPUT, MACHINE_LEFT + 32, 43) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(machine.storage, TileEntityFieldHarvester.IDENTIFIER, MACHINE_LEFT + 32, 79) {
            @Override public boolean mayPlace(ItemStack stack) { return machine.acceptsIdentifier(stack); }
        });
        for (int i = 0; i < 27; i++) addSlot(new Slot(player, i + 9, 8 + i % 9 * 18, INVENTORY_TOP + 17 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, INVENTORY_TOP + 75));
    }

    @Override public boolean stillValid(Player player) {
        return machine.getLevel() == player.level() && !machine.isRemoved()
                && player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(machine.getBlockPos())) <= 64;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (!(index < MACHINE_SLOTS ? moveItemStackTo(stack, MACHINE_SLOTS, slots.size(), true)
                : moveItemStackTo(stack, TileEntityFieldHarvester.FUEL_INPUT, TileEntityFieldHarvester.FUEL_INPUT + 1, false)
                || moveItemStackTo(stack, TileEntityFieldHarvester.IDENTIFIER, MACHINE_SLOTS, false))) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }
}
