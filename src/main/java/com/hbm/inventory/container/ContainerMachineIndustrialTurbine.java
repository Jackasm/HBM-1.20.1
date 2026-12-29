package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityMachineIndustrialTurbine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Контейнер индустриальной турбины: слотов нет, только инвентарь игрока. */
public class ContainerMachineIndustrialTurbine extends AbstractContainerMenu {

    private final BlockPos pos;

    public ContainerMachineIndustrialTurbine(int windowId, Inventory inv, BlockPos pos) {
        super(ModContainers.MACHINE_INDUSTRIAL_TURBINE.get(), windowId);
        this.pos = pos;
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

    public BlockPos getPos() {
        return pos;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return player.level().getBlockEntity(pos) instanceof TileEntityMachineIndustrialTurbine
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 256;
    }
}
