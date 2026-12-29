package com.hbm.inventory.container;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.network.TileEntityDroneCrate;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerDroneCrate extends AbstractContainerMenu {
    private final TileEntityDroneCrate tile;
    private final ContainerData data;

    public ContainerDroneCrate(int id, Inventory inv, BlockPos pos) {
        super(ModContainers.DRONE_CRATE.get(), id);
        tile = (TileEntityDroneCrate) inv.player.level().getBlockEntity(pos);
        data =
                inv.player.level().isClientSide
                        ? new SimpleContainerData(3)
                        : new ContainerData() {
                            public int getCount() {
                                return 3;
                            }

                            public int get(int index) {
                                return switch (index) {
                                    case 0 -> (tile.items ? 1 : 0) | (tile.sending ? 2 : 0);
                                    case 1 -> tile.tank.getFill();
                                    default -> Fluids.getID(tile.tank.getTankType());
                                };
                            }

                            public void set(int index, int value) {}
                        };
        addDataSlots(data);
        for (int i = 0; i < 18; i++)
            addSlot(new SlotItemHandler(tile.inventory, i, 8 + i % 6 * 18, 17 + i / 6 * 18));
        addSlot(new SlotItemHandler(tile.inventory, 18, 125, 53));
        for (int i = 0; i < 27; i++)
            addSlot(new Slot(inv, i + 9, 8 + i % 9 * 18, 103 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(inv, i, 8 + i * 18, 161));
    }

    public boolean items() {
        return (data.get(0) & 1) != 0;
    }

    public boolean sending() {
        return (data.get(0) & 2) != 0;
    }

    public int amount() {
        return data.get(1) & 65535;
    }

    public int color() {
        return Fluids.fromID(data.get(2) & 65535).getColor();
    }

    @Override
    public boolean stillValid(Player player) {
        return !tile.isRemoved() && player.distanceToSqr(tile.getBlockPos().getCenter()) <= 64;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!stillValid(player)) return false;
        if (button == 0) tile.items = !tile.items;
        else if (button == 1) tile.sending = !tile.sending;
        else return false;
        tile.setChanged();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        var stack = slot.getItem();
        var copy = stack.copy();
        if (index < 19
                ? !moveItemStackTo(stack, 19, 55, true)
                : !moveItemStackTo(stack, 0, 19, true)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }
}
