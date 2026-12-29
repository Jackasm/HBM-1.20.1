package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.items.ModItems;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.machine.oil.TileEntityMachineHydrotreater;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/** Контейнер гидроочистки: батарея, идентификатор и катализатор. */
public class ContainerMachineHydrotreater extends AbstractContainerMenu {

    private final TileEntityMachineHydrotreater hydro;

    public ContainerMachineHydrotreater(int windowId, Inventory playerInv, TileEntityMachineHydrotreater hydro) {
        super(ModContainers.HYDROTREATER.get(), windowId);
        this.hydro = hydro;

        IItemHandler handler = hydro.getItemHandler();
        this.addSlot(new SlotItemHandler(handler, 0, 17, 90) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof IBatteryItem;
            }
        });

        this.addSlot(new SlotItemHandler(handler, 1, 35, 90));
        this.addSlot(new SlotItemHandler(handler, 2, 35, 108));

        this.addSlot(new SlotItemHandler(handler, 5, 125, 90));
        this.addSlot(new SlotItemHandler(handler, 6, 125, 108));
        this.addSlot(new SlotItemHandler(handler, 7, 143, 90));
        this.addSlot(new SlotItemHandler(handler, 8, 143, 108));

        this.addSlot(new SlotItemHandler(handler, 9, 17, 108) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof IItemFluidIdentifier;
            }
        });
        this.addSlot(new SlotItemHandler(handler, 10, 89, 36) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(ModItems.CATALYTIC_CONVERTER.get());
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

    public TileEntityMachineHydrotreater getHydro() {
        return hydro;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return hydro.isUsableByPlayer(player);
    }
}