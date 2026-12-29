package com.hbm_addons.supply;

import com.hbm_addons.main.AddonMenus;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.quests.QuestManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.concurrent.atomic.AtomicInteger;

/** Владелец извлекает поставки слева и готовит отправку справа. */
public final class CorporateSoyuzMenu extends AbstractContainerMenu {
    static final int WIDTH = 212;
    static final int HEIGHT = 178;
    static final int ITEM_X = 29;
    static final int OUT_X = 129;
    static final int ITEM_Y = 35;
    static final int STEP = 18;
    public static final int FIRST_PLAYER_SLOT = SupplyCargo.CHAMBER_SIZE * 2;

    private static final AtomicInteger SEQUENCES = new AtomicInteger(1);
    private final TileEntityCorporateSoyuzCapsule tile;
    private final SupplyCargo cargo;
    private final SimpleContainerData data = new SimpleContainerData(6);

    public CorporateSoyuzMenu(int id, Inventory inv) {
        this(id, inv, null);
    }

    public CorporateSoyuzMenu(int id, Inventory inv, TileEntityCorporateSoyuzCapsule tile) {
        super(AddonMenus.CORPORATE_SOYUZ.get(), id);
        this.tile = tile;
        this.cargo = tile == null ? null : tile.cargo();
        var receiving = cargo == null ? new SimpleContainer(SupplyCargo.CHAMBER_SIZE) : cargo.receiving();
        var sending = cargo == null ? new SimpleContainer(SupplyCargo.CHAMBER_SIZE) : cargo.sending();
        for (int i = 0; i < SupplyCargo.CHAMBER_SIZE; i++) {
            addSlot(new Slot(receiving, i, ITEM_X + i % 3 * STEP, ITEM_Y + i / 3 * STEP) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
                @Override public boolean mayPickup(Player player) { return valid(player); }
            });
        }
        for (int i = 0; i < SupplyCargo.CHAMBER_SIZE; i++) {
            addSlot(new Slot(sending, i, OUT_X + i % 3 * STEP, ITEM_Y + i / 3 * STEP) {
                // При OFF разрешаем забрать ранее собранный груз, но не пополнять его.
                @Override public boolean mayPlace(ItemStack stack) { return AddonConfig.enableQuests; }
                @Override public boolean mayPickup(Player player) { return valid(player); }
            });
        }
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col + row * 9 + 9, 25 + col * STEP, 99 + row * STEP));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col, 25 + col * STEP, 156));
        addDataSlots(data);
        if (cargo != null) {
            nextToken();
            publishArrivals();
        }
    }

    private void nextToken() {
        int token = SEQUENCES.getAndUpdate(value -> value == Integer.MAX_VALUE ? 1 : value + 1);
        data.set(0, token & 0xFFFF);
        data.set(1, token >>> 16);
    }

    public int sendToken() { return (data.get(0) & 0xFFFF) | ((data.get(1) & 0xFFFF) << 16); }
    int arrivalMask() { return data.get(2); }
    int arrivalRevision() { return data.get(3); }
    int dispatchMask() { return data.get(4); }
    int dispatchRevision() { return data.get(5); }

    private void publishArrivals() {
        boolean refilled = cargo.refillReceiving();
        int arrivals = cargo.takeArrivals();
        if (refilled || arrivals != 0) tile.cargoChanged();
        if (arrivals != 0) {
            data.set(2, arrivals);
            data.set(3, (short) (data.get(3) + 1));
            tile.teleportEffect(false);
        }
    }

    @Override public void broadcastChanges() {
        if (cargo != null) publishArrivals();
        super.broadcastChanges();
    }

    public boolean submit(ServerPlayer player, int token) {
        if (!AddonConfig.enableQuests || cargo == null || !valid(player) || player.containerMenu != this
                || token == 0 || token != sendToken()) return false;
        int[] before = new int[SupplyCargo.CHAMBER_SIZE];
        for (int i = 0; i < before.length; i++) before[i] = cargo.sending().getItem(i).getCount();
        nextToken();
        int accepted = QuestManager.submitDelivery(player, cargo);
        int dispatched = 0;
        for (int i = 0; i < before.length; i++) {
            if (cargo.sending().getItem(i).getCount() < before[i]) dispatched |= 1 << i;
        }
        data.set(4, dispatched);
        data.set(5, (short) (data.get(5) + 1));
        if (accepted > 0) {
            tile.cargoChanged();
            tile.teleportEffect(true);
        }
        broadcastChanges();
        return accepted > 0;
    }

    private boolean valid(Player player) {
        if (tile == null) return true;
        var level = tile.getLevel();
        var pos = tile.getBlockPos();
        return level != null && !tile.isRemoved() && player.level() == level && tile.owns(player)
                && tile.cargo() == cargo && level.hasChunkAt(pos) && level.getBlockEntity(pos) == tile
                && player.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= 64;
    }

    @Override public boolean stillValid(Player player) { return valid(player); }

    @Override public void clicked(int slot, int button, ClickType type, Player player) {
        if (type == ClickType.CLONE || !valid(player)) return;
        super.clicked(slot, button, type, player);
        if (cargo != null) tile.cargoChanged();
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (!valid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        if (!AddonConfig.enableQuests && index >= FIRST_PLAYER_SLOT) return ItemStack.EMPTY;
        var slot = getSlot(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        var source = slot.getItem();
        var original = source.copy();
        boolean moved = index < FIRST_PLAYER_SLOT
                ? moveItemStackTo(source, FIRST_PLAYER_SLOT, slots.size(), true)
                : moveItemStackTo(source, SupplyCargo.CHAMBER_SIZE, FIRST_PLAYER_SLOT, false);
        if (!moved) return ItemStack.EMPTY;
        if (source.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, source);
        if (cargo != null) tile.cargoChanged();
        return original;
    }
}
