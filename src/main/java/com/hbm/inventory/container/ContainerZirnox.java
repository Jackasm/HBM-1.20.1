package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityZirnox;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerZirnox extends AbstractContainerMenu {
    private final TileEntityZirnox reactor;
    private int clientHeat;
    private int clientPressure;

    public int getHeat() {
        return reactor.getLevel() != null && reactor.getLevel().isClientSide
                ? clientHeat : reactor.getHeat();
    }

    public int getPressure() {
        return reactor.getLevel() != null && reactor.getLevel().isClientSide
                ? clientPressure : reactor.getPressure();
    }

    // DataSlot передаёт 16 бит: синхронизируем обе половины числа.
    private void registerGauge(java.util.function.IntSupplier getter,
                               java.util.function.IntConsumer setter) {
        for (int part = 0; part < 2; part++) {
            final int shift = part * 16;
            addDataSlot(new net.minecraft.world.inventory.DataSlot() {
                @Override public int get() {
                    return (getter.getAsInt() >>> shift) & 0xFFFF;
                }
                @Override public void set(int value) {
                    int mask = 0xFFFF << shift;
                    setter.accept((getter.getAsInt() & ~mask) | ((value & 0xFFFF) << shift));
                }
            });
        }
    }

    private final net.minecraft.world.inventory.DataSlot enabled = new net.minecraft.world.inventory.DataSlot() {
        private int clientValue;
        @Override public int get() {
            return reactor.getLevel() != null && reactor.getLevel().isClientSide
                    ? clientValue : reactor.isEnabled() ? 1 : 0;
        }
        @Override public void set(int value) { clientValue = value; }
    };

    private final net.minecraft.world.inventory.DataSlot redstone = new net.minecraft.world.inventory.DataSlot() {
        private int clientValue;
        @Override public int get() {
            return reactor.getLevel() != null && reactor.getLevel().isClientSide
                    ? clientValue : reactor.isRedstonePowered() ? 1 : 0;
        }
        @Override public void set(int value) { clientValue = value; }
    };

    public boolean isRedstonePowered() { return redstone.get() != 0; }

    private final net.minecraft.world.inventory.DataSlot status = new net.minecraft.world.inventory.DataSlot() {
        private int clientValue;
        @Override public int get() {
            return reactor.getLevel() != null && reactor.getLevel().isClientSide
                    ? clientValue : reactor.getGameStatus().ordinal();
        }
        @Override public void set(int value) { clientValue = value; }
    };

    public TileEntityZirnox.GameStatus getGameStatus() {
        var values = TileEntityZirnox.GameStatus.values();
        int value = status.get();
        return value >= 0 && value < values.length ? values[value] : TileEntityZirnox.GameStatus.OFF;
    }

    private final net.minecraft.world.inventory.DataSlot[] tankFill = new net.minecraft.world.inventory.DataSlot[3];

    public int getTankFill(int index) { return tankFill[index].get(); }

    public boolean isEnabled() { return enabled.get() != 0; }

    public ContainerZirnox(int id, Inventory inventory, TileEntityZirnox reactor) {
        super(ModContainers.ZIRNOX.get(), id);
        this.reactor = reactor;
        addDataSlot(enabled);
        addDataSlot(status);
        addDataSlot(redstone);
        registerGauge(this::getHeat, v -> clientHeat = v);
        registerGauge(this::getPressure, v -> clientPressure = v);
        for (int i = 0; i < tankFill.length; i++) {
            final int tank = i;
            tankFill[i] = new net.minecraft.world.inventory.DataSlot() {
                private int clientValue;
                @Override public int get() {
                    return reactor.getLevel() != null && reactor.getLevel().isClientSide
                            ? clientValue : reactor.getTank(tank).getFill();
                }
                @Override public void set(int value) { clientValue = value; }
            };
            addDataSlot(tankFill[i]);
        }
        int slot = 0;
        for (int row = 0; row < 7; row++) {
            int columns = row % 2 == 0 ? 3 : 4;
            int left = row % 2 == 0 ? 28 : 10;
            for (int col = 0; col < columns; col++)
                addSlot(new SlotItemHandler(reactor.getRods(), slot++, left + col * 36, 10 + row * 18));
        }
        addSlot(new SlotItemHandler(reactor.getRods(), TileEntityZirnox.CONTAINER_INPUT, 154, 122));
        addSlot(new SlotItemHandler(reactor.getRods(), TileEntityZirnox.CONTAINER_OUTPUT, 172, 122) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int y = 0; y < 3; y++) for (int x = 0; x < 9; x++)
            addSlot(new Slot(inventory, x + y * 9 + 9, 35 + x * 18, 169 + y * 18));
        for (int x = 0; x < 9; x++) addSlot(new Slot(inventory, x, 35 + x * 18, 227));
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (!stillValid(player) || player.level().isClientSide) return false;
        if (id == 1) {
            reactor.ventGas();
            return true;
        }
        if (id != 0 || reactor.isRedstonePowered()) return false;
        reactor.setEnabled(!reactor.isEnabled());
        return true;
    }

    @Override public boolean stillValid(Player player) {
        var pos = reactor.getBlockPos();
        return reactor.getLevel() != null && reactor.getLevel().getBlockEntity(pos) == reactor
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (!stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        int count = TileEntityZirnox.INVENTORY_SIZE;
        boolean moved;
        if (index < count) {
            moved = moveItemStackTo(stack, count, slots.size(), true);
        } else if (TileEntityZirnox.isGasContainer(stack)) {
            moved = moveItemStackTo(stack, TileEntityZirnox.CONTAINER_INPUT,
                    TileEntityZirnox.CONTAINER_INPUT + 1, false);
        } else if (stack.getItem() instanceof com.hbm.items.machine.ItemZirnoxRod) {
            moved = moveItemStackTo(stack, 0, TileEntityZirnox.ROD_SLOTS, true);
        } else {
            return ItemStack.EMPTY;
        }
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }
}
