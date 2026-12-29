package com.hbm.inventory.container;

import com.hbm.tileentity.network.TileEntityNetworkSeparator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class ContainerNetworkSeparator extends AbstractContainerMenu {
    private final TileEntityNetworkSeparator separator;

    public ContainerNetworkSeparator(int id, TileEntityNetworkSeparator separator) {
        super(ModContainers.NETWORK_SEPARATOR.get(), id);
        this.separator = separator;
    }

    public TileEntityNetworkSeparator separator() { return separator; }
    @Override public boolean stillValid(Player player) { return separator.isUsableByPlayer(player); }
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
