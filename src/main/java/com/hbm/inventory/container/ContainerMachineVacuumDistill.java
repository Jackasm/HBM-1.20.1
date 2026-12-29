package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/** Контейнер вакуумной переработки: батарея и идентификатор жидкости. */
public class ContainerMachineVacuumDistill extends AbstractContainerMenu {

    private final TileEntityMachineVacuumDistill vacuum;

    public ContainerMachineVacuumDistill(int windowId, Inventory playerInv, TileEntityMachineVacuumDistill vacuum) {
        super(ModContainers.VACUUM_DISTILL.get(), windowId);
        this.vacuum = vacuum;

        IItemHandler handler = vacuum.getItemHandler();
        this.addSlot(new SlotItemHandler(handler, 0, 26, 90) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof IBatteryItem;
            }
        });
        this.addSlot(new SlotItemHandler(handler, 3, 80, 90));
        this.addSlot(new SlotItemHandler(handler, 4, 80, 108));
        this.addSlot(new SlotItemHandler(handler, 5, 98, 90));
        this.addSlot(new SlotItemHandler(handler, 6, 98, 108));
        this.addSlot(new SlotItemHandler(handler, 7, 116, 90));
        this.addSlot(new SlotItemHandler(handler, 8, 116, 108));
        this.addSlot(new SlotItemHandler(handler, 9, 134, 90));
        this.addSlot(new SlotItemHandler(handler, 10, 134, 108));
        this.addSlot(new SlotItemHandler(handler, 11, 26, 108) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 156 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 214));
        }
    }

    public TileEntityMachineVacuumDistill getVacuum() {
        return vacuum;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return vacuum.isUsableByPlayer(player);
    }
}