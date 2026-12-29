package com.hbm.inventory.container;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.items.weapon.sedna.mods.WeaponModManager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerWeaponTable extends AbstractContainerMenu {
    private static final int MOD_COUNT = 7;
    private static final int GUN_SLOT = MOD_COUNT;
    private static final int PLAYER_START = GUN_SLOT + 1;
    public int index;
    private final boolean server;
    private final ContainerLevelAccess access;
    private boolean loading;

    public final ItemStackHandler mods = new ItemStackHandler(MOD_COUNT) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override protected void onContentsChanged(int slot) {
            if (server && !loading) saveMods();
        }
    };
    public final ItemStackHandler gun = new ItemStackHandler(1) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override protected void onContentsChanged(int slot) {
            if (server && !loading) {
                index = 0;
                loadMods();
            }
        }
    };

    public ContainerWeaponTable(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public ContainerWeaponTable(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModContainers.WEAPON_TABLE.get(), id);
        this.server = !inventory.player.level().isClientSide;
        this.access = access;
        addDataSlot(new DataSlot() {
            @Override public int get() { return index; }
            @Override public void set(int value) { index = value; }
        });
        for (int i = 0; i < MOD_COUNT; i++) {
            addSlot(new SlotItemHandler(mods, i, 44 + 18 * i, 108) {
                // Forge's default stack-size probe temporarily changes the handler contents.
                // These slots mirror weapon NBT, so probing must never mutate them.
                @Override public int getMaxStackSize() { return 1; }
                @Override public int getMaxStackSize(@NotNull ItemStack stack) { return 1; }
                @Override public boolean mayPlace(@NotNull ItemStack stack) {
                    return WeaponModManager.isApplicable(getGun(), stack, index, true);
                }
            });
        }
        addSlot(new SlotItemHandler(gun, 0, 8, 108) {
            @Override public int getMaxStackSize() { return 1; }
            @Override public int getMaxStackSize(@NotNull ItemStack stack) { return 1; }
            @Override public boolean mayPlace(@NotNull ItemStack stack) {
                return getGun().isEmpty() && stack.getItem() instanceof GunItem;
            }
        });
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlot(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 158 + i * 18));
        for (int i = 0; i < 9; i++)
            addSlot(new Slot(inventory, i, 8 + i * 18, 216));
    }

    private void saveMods() {
        ItemStack weapon = getGun();
        if (weapon.isEmpty()) return;
        ItemStack[] stacks = new ItemStack[MOD_COUNT];
        for (int i = 0; i < MOD_COUNT; i++) stacks[i] = mods.getStackInSlot(i);
        WeaponModManager.install(weapon, index, stacks);
    }

    private void loadMods() {
        loading = true;
        try {
            ItemStack[] installed = getGun().isEmpty() ? new ItemStack[0]
                    : WeaponModManager.getUpgradeItems(getGun(), index);
            for (int i = 0; i < MOD_COUNT; i++)
                mods.setStackInSlot(i, i < installed.length ? installed[i].copy() : ItemStack.EMPTY);
        } finally {
            loading = false;
        }
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (id != 0 || !stillValid(player) || getConfigCount() <= 1) return false;
        if (server) {
            saveMods();
            index = (index + 1) % getConfigCount();
            loadMods();
            broadcastChanges();
        }
        return true;
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (slotIndex < PLAYER_START) {
            moved = moveItemStackTo(stack, PLAYER_START, slots.size(), true);
        } else if (stack.getItem() instanceof GunItem) {
            moved = moveItemStackTo(stack, GUN_SLOT, PLAYER_START, false);
        } else {
            moved = moveItemStackTo(stack, 0, MOD_COUNT, false);
        }
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return before;
    }

    @Override public void removed(@NotNull Player player) {
        super.removed(player);
        if (server) {
            // Mod slots mirror the installed items. Return only the weapon, not its attachments twice.
            ItemStack weapon = getGun();
            gun.setStackInSlot(0, ItemStack.EMPTY);
            if (!weapon.isEmpty()) player.getInventory().placeItemBackInInventory(weapon);
        }
    }

    @Override public boolean stillValid(@NotNull Player player) {
        return stillValid(access, player, ModBlocks.MACHINE_WEAPON_TABLE.get());
    }

    public ItemStack getGun() { return gun.getStackInSlot(0); }
    public int getConfigCount() {
        return getGun().getItem() instanceof GunItem item ? item.getConfigCount() : 0;
    }
}
