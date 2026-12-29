package com.hbm.inventory.container;

import com.hbm.tileentity.bomb.TileEntityNukeFstbmb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerNukeFstbmb extends AbstractContainerMenu {

    private final ContainerData countdown;
    private final TileEntityNukeFstbmb nukeFstbmb;

    public ContainerNukeFstbmb(int id, Inventory inv, TileEntityNukeFstbmb te) {
        super(ModContainers.NUKE_FSTBMB.get(), id);
        this.nukeFstbmb = te;

        countdown = inv.player.level().isClientSide ? new SimpleContainerData(2) : new ContainerData() {
            @Override
            public int get(int index) {
                return index == 0 ? te.remainingTicks() : te.isStarted() ? 1 : 0;
            }

            @Override
            public void set(int index, int value) { }

            @Override
            public int getCount() {
                return 2;
            }
        };
        addDataSlots(countdown);
        addComponentSlot(0, 17, 36);
        addComponentSlot(1, 53, 36);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 140 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(inv, i, 8 + i * 18, 198));
        }
    }

    private void addComponentSlot(int index, int x, int y) {
        addSlot(new Slot(nukeFstbmb, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return nukeFstbmb.acceptsComponent(index, stack);
            }
        });
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();

            int componentSlots = nukeFstbmb.getContainerSize();
            boolean moved = index < componentSlots
                    ? moveItemStackTo(stack, componentSlots, this.slots.size(), true)
                    : moveItemStackTo(stack, 0, componentSlots, false);
            if (!moved) return ItemStack.EMPTY;

            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return nukeFstbmb.stillValid(player);
    }

    @Override
    public boolean clickMenuButton(Player player, int seconds) {
        return stillValid(player) && nukeFstbmb.startCountdown(seconds);
    }

    public boolean isStarted() {
        return countdown.get(1) != 0;
    }

    public int remainingTicks() {
        return countdown.get(0);
    }

    public boolean isReady() {
        return nukeFstbmb.isReady();
    }
}