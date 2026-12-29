package com.hbm.inventory.container;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKHeater;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerRBMKHeater extends AbstractContainerMenu {
    private final TileEntityRBMKHeater heater;
    private final DataSlot feedType = DataSlot.standalone();
    private final DataSlot feedFill = DataSlot.standalone();
    private final DataSlot productType = DataSlot.standalone();
    private final DataSlot productFill = DataSlot.standalone();
    private final FluidTankHBM feedView = new FluidTankHBM(Fluids.COOLANT.get(), TileEntityRBMKHeater.CAPACITY);
    private final FluidTankHBM productView = new FluidTankHBM(Fluids.COOLANT_HOT.get(), TileEntityRBMKHeater.CAPACITY);

    public ContainerRBMKHeater(int window, Inventory player, TileEntityRBMKHeater heater) {
        super(ModContainers.RBMK_HEATER.get(), window);
        this.heater = heater;
        addSlot(new SlotItemHandler(heater.identifier(), 0, 41, 45));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(player, 9 + row * 9 + col, 8 + col * 18, 104 + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(player, col, 8 + col * 18, 162));
        addDataSlot(feedType);
        addDataSlot(feedFill);
        addDataSlot(productType);
        addDataSlot(productFill);
        if (!player.player.level().isClientSide) refresh();
    }

    private void refresh() {
        feedType.set(Fluids.getID(heater.feed().getTankType()));
        feedFill.set(heater.feed().getFill());
        productType.set(Fluids.getID(heater.product().getTankType()));
        productFill.set(heater.product().getFill());
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    public FluidTankHBM feed() {
        feedView.setType(Fluids.fromID(feedType.get() & 0xFFFF));
        feedView.setFill(feedFill.get());
        return feedView;
    }

    public FluidTankHBM product() {
        productView.setType(Fluids.fromID(productType.get() & 0xFFFF));
        productView.setFill(productFill.get());
        return productView;
    }

    @Override
    public boolean stillValid(Player player) {
        var pos = heater.getBlockPos();
        return player.level() == heater.getLevel() && player.level().getBlockEntity(pos) == heater
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        boolean moved = index == 0 ? moveItemStackTo(stack, 1, slots.size(), true) : moveItemStackTo(stack, 0, 1, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }
}