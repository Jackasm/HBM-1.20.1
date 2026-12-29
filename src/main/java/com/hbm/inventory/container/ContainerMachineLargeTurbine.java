package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityMachineLargeTurbine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Контейнер большой паровой турбины: слотов предметов нет, только инвентарь игрока. */
public class ContainerMachineLargeTurbine extends AbstractContainerMenu {

    private final BlockPos pos;

    public ContainerMachineLargeTurbine(int windowId, Inventory inv, BlockPos pos) {
        super(ModContainers.MACHINE_LARGE_TURBINE.get(), windowId);
        this.pos = pos;
        if (inv.player.level().getBlockEntity(pos) instanceof TileEntityMachineLargeTurbine turbine) {
            var handler = turbine.getInventory();
            int[][] coords = {{8,17},{8,53},{44,17},{44,53},{98,53},{152,17},{152,53}};
            for (int i = 0; i < coords.length; i++) {
                final int slot = i;
                addSlot(new net.minecraftforge.items.SlotItemHandler(handler, i, coords[i][0], coords[i][1]) {
                    @Override public boolean mayPlace(ItemStack stack) {
                        return slot != 1 && slot != 3 && slot != 6 && super.mayPlace(stack);
                    }
                });
            }
        }
        // Инвентарь игрока был пропущен при портировании контейнера.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new net.minecraft.world.inventory.Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new net.minecraft.world.inventory.Slot(inv, col, 8 + col * 18, 142));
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
        } else if (machineSlots == 7) {
            int[] targets = stack.getItem() instanceof com.hbm.api.energy.IBatteryItem
                    ? new int[]{4} : new int[]{0, 2, 5};
            boolean moved = false;
            for (int target : targets) {
                if (slots.get(target).mayPlace(stack) && moveItemStackTo(stack, target, target + 1, false)) {
                    moved = true;
                    break;
                }
            }
            if (!moved) return ItemStack.EMPTY;
        } else return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return player.level().getBlockEntity(pos) instanceof TileEntityMachineLargeTurbine
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 256;
    }
}
