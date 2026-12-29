package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.tileentity.machine.oil.TileEntityMachineRefinery;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/** Контейнер нефтепереработки: батарея и выход твёрдого остатка. */
public class ContainerMachineRefinery extends AbstractContainerMenu {

    private final TileEntityMachineRefinery refinery;

    public ContainerMachineRefinery(int windowId, Inventory playerInv, TileEntityMachineRefinery refinery) {
        super(ModContainers.REFINERY.get(), windowId);
        this.refinery = refinery;

        IItemHandler handler = refinery.getItemHandler();
        this.addSlot(new SlotItemHandler(handler, 0, 158, 108));
        this.addSlot(new SlotItemHandler(handler, 1, 12, 90));
        this.addSlot(new SlotItemHandler(handler, 2, 12, 108));
        this.addSlot(new SlotItemHandler(handler, 3, 64, 90));
        this.addSlot(new SlotItemHandler(handler, 4, 64, 108));
        this.addSlot(new SlotItemHandler(handler, 5, 82, 90));
        this.addSlot(new SlotItemHandler(handler, 6, 82, 108));
        this.addSlot(new SlotItemHandler(handler, 7, 100, 90));
        this.addSlot(new SlotItemHandler(handler, 8, 100, 108));
        this.addSlot(new SlotItemHandler(handler, 9, 118, 90));
        this.addSlot(new SlotItemHandler(handler, 10, 118, 108));
        this.addSlot(new SlotItemHandler(handler, 11, 38, 90) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }
        });
        this.addSlot(new SlotItemHandler(handler, 12, 38, 108));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 11 + col * 18, 158 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 11 + col * 18, 216));
        }
    }

    public TileEntityMachineRefinery getRefinery() {
        return refinery;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return refinery.isUsableByPlayer(player);
    }
}
