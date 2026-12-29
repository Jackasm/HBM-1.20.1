package com.hbm.inventory.container;

import com.hbm.inventory.SlotPattern;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
import com.hbm.api.pneumatic.PneumaticInventoryTransfer.SendOrder;
import com.hbm.api.pneumatic.PneumaticNetwork.ReceiveOrder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerPneumoTube extends AbstractContainerMenu {
    private final TileEntityPneumoTube tube;
    private final SimpleContainer samples = new SimpleContainer(15);
    private final boolean endpointOnly;

    public ContainerPneumoTube(int id, Inventory inv, TileEntityPneumoTube tube) {
        super(ModContainers.PNEUMATIC_TUBE.get(), id);
        this.tube = tube;
        this.endpointOnly = !tube.isCompressor();
        for (int i = 0; i < 15; i++) {
            samples.setItem(i, tube.getFilter(i));
            addSlot(new SlotPattern(samples, i, 35 + (i % 5) * 18, 17 + (i / 5) * 18) {
                @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
            });
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, 9 + row * 9 + col, 8 + col * 18, 103 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col, 8 + col * 18, 161));
    }

    public TileEntityPneumoTube getTube() { return tube; }
    public boolean isEndpointOnly() { return endpointOnly; }

    @Override public boolean stillValid(@NotNull Player player) {
        return tube.isUsableByPlayer(player) && (tube.isCompressor() || tube.isEndpoint())
                && endpointOnly == !tube.isCompressor();
    }

    @Override public void broadcastChanges() {
        if (tube.getLevel() != null && !tube.getLevel().isClientSide)
            for (int i = 0; i < 15; i++) samples.setItem(i, tube.getFilter(i));
        super.broadcastChanges();
    }

    @Override public void clicked(int slot, int button, @NotNull ClickType type, @NotNull Player player) {
        if (slot < 0 || slot >= 15) {
            // Двойной клик по инвентарю игрока не должен собирать виртуальные образцы.
            if (type != ClickType.PICKUP_ALL) super.clicked(slot, button, type, player);
            return;
        }
        if (type != ClickType.PICKUP || player.level().isClientSide || !stillValid(player)) return;
        if (button == 1 && !tube.getFilter(slot).isEmpty()) tube.nextFilterMode(slot);
        else if (button == 0 || button == 1) tube.setFilter(slot, getCarried());
        broadcastChanges();
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) { return ItemStack.EMPTY; }
    @Override public boolean canTakeItemForPickAll(@NotNull ItemStack stack, @NotNull Slot slot) {
        return slot.container != samples && super.canTakeItemForPickAll(stack, slot);
    }

    @Override public boolean clickMenuButton(@NotNull Player player, int id) {
        if (player.level().isClientSide || !stillValid(player)) return false;
        boolean whitelist = tube.isWhitelist(), redstone = tube.isRedstone();
        int pressure = tube.compair.getPressure();
        SendOrder send = tube.getSendOrder();
        ReceiveOrder receive = tube.getReceiveOrder();
        if (id == 0) whitelist = !whitelist;
        else if (endpointOnly) return false;
        else switch (id) {
            case 1 -> redstone = !redstone;
            case 2 -> pressure = pressure % 5 + 1;
            case 3 -> receive = ReceiveOrder.values()[(receive.ordinal() + 1) % ReceiveOrder.values().length];
            case 4 -> send = SendOrder.values()[(send.ordinal() + 1) % SendOrder.values().length];
            default -> { return false; }
        }
        tube.configure(whitelist, redstone, pressure, send, receive);
        return true;
    }
}
