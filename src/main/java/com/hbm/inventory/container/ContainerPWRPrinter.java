package com.hbm.inventory.container;

import com.hbm.tileentity.machine.pwr.TileEntityPWRController;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class ContainerPWRPrinter extends AbstractContainerMenu {
    private final PWRPrintData data;

    public ContainerPWRPrinter(int id, Inventory inv, PWRPrintData data) {
        super(ModContainers.PWR_PRINTER.get(), id);
        this.data = data;
    }

    public PWRPrintData getData() { return data; }

    @Override public boolean stillValid(Player player) {
        return player.level().isClientSide || player.level().getBlockEntity(data.controller()) instanceof TileEntityPWRController core
                && core.isAssembled() && core.isUsableByPlayer(player);
    }

    @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
}
