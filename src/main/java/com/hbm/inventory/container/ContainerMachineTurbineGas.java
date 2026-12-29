package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityMachineTurbineGas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Контейнер газовой турбины: слотов предметов нет, только инвентарь игрока. */
public class ContainerMachineTurbineGas extends AbstractContainerMenu {

    private final BlockPos pos;

    public ContainerMachineTurbineGas(int windowId, Inventory inv, BlockPos pos) {
        super(ModContainers.MACHINE_TURBINEGAS.get(), windowId);
        this.pos = pos;
        if (inv.player.level().getBlockEntity(pos) instanceof TileEntityMachineTurbineGas turbine) {
            var handler = turbine.getInventory();
            addSlot(new net.minecraftforge.items.SlotItemHandler(handler, 0, 8, 109));
            addSlot(new net.minecraftforge.items.SlotItemHandler(handler, 1, 36, 17));
        }
        // Инвентарь игрока был пропущен при портировании контейнера.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new net.minecraft.world.inventory.Slot(inv, col + row * 9 + 9, 8 + col * 18, 141 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new net.minecraft.world.inventory.Slot(inv, col, 8 + col * 18, 199));
        }
    }

    /** Позиция ядра — нужна экрану, чтобы читать состояние машины. */
    public BlockPos getPos() {
        return pos;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        var slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int machineSlots = slots.size() - 36;
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, machineSlots, slots.size(), true)) return ItemStack.EMPTY;
        } else if (machineSlots == 2) {
            int target = stack.getItem() instanceof com.hbm.api.energy.IBatteryItem ? 0 : 1;
            if (!slots.get(target).mayPlace(stack) || !moveItemStackTo(stack, target, target + 1, false))
                return ItemStack.EMPTY;
        } else return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    /** Vanilla menu button packet: 0 = start/stop, 1 = auto, 2..62 = slider 0..60. */
    @Override
    public boolean clickMenuButton(@NotNull Player player, int id) {
        if (!stillValid(player) || player.containerMenu != this
                || !(player.level().getBlockEntity(pos) instanceof TileEntityMachineTurbineGas turbine))
            return false;
        if (id == 0) {
            // Match the original: only accept start when fully stopped,
            // and stop when online. A running startup cannot be interrupted.
            if (turbine.state == 0 && turbine.counter == 0) {
                turbine.enabled = true;
            } else if (turbine.state == 1) {
                turbine.enabled = false;
            } else {
                return false;
            }
        } else if (id == 1) {
            turbine.autoMode = !turbine.autoMode;
        } else if (id >= 2 && id <= 62) {
            turbine.autoMode = false;
            turbine.powerSliderPos = id - 2;
            turbine.throttle = turbine.powerSliderPos * 100 / 60;
        } else {
            return false;
        }
        turbine.setChanged();
        return true;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return player.level().getBlockEntity(pos) instanceof TileEntityMachineTurbineGas
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 256;
    }
}
