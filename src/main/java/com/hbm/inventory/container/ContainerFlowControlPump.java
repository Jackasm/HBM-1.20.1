package com.hbm.inventory.container;

import com.hbm.tileentity.network.TileEntityFlowControlPump;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class ContainerFlowControlPump extends AbstractContainerMenu {
    private final TileEntityFlowControlPump pump;

    public ContainerFlowControlPump(int id, TileEntityFlowControlPump pump) {
        super(ModContainers.FLOW_CONTROL_PUMP.get(), id);
        this.pump = pump;
    }

    public TileEntityFlowControlPump pump() { return pump; }
    @Override public boolean stillValid(Player player) { return pump.isUsableByPlayer(player); }
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
