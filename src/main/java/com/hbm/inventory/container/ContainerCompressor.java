package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.TileEntityMachineCompressorBase;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Контейнер компрессора: четыре слота как в эталоне (идентификатор жидкости,
 * батарея, два улучшения), инвентарь игрока и кнопки входного давления.
 *
 * <p>Давление ставится кнопками 0..5 — это те же «click menu button», что и
 * слайдер в эталоне: клиент шлёт id, сервер меняет танк.</p>
 */
public class ContainerCompressor extends AbstractContainerMenu {

    /** Потолок давления в эталоне: 0..4. */
    public static final int MAX_PRESSURE = 4;

    private final TileEntityMachineCompressorBase tile;

    public ContainerCompressor(int windowId, Inventory playerInv, TileEntityMachineCompressorBase tile) {
        super(ModContainers.COMPRESSOR.get(), windowId);
        this.tile = tile;

        IItemHandler handler = tile.getItemHandler();
        this.addSlot(new SlotItemHandler(handler, 0, 17, 72) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof IItemFluidIdentifier;
            }
        });
        this.addSlot(new SlotItemHandler(handler, 1, 152, 72) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof IBatteryItem;
            }
        });
        this.addSlot(new UpgradeTooltipSlot(handler, 2, 52, 72, tile) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof ItemMachineUpgrade;
            }
        });
        this.addSlot(new UpgradeTooltipSlot(handler, 3, 70, 72, tile) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof ItemMachineUpgrade;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 122 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 180));
        }
    }

    public TileEntityMachineCompressorBase getTile() {
        return tile;
    }

    /** id кнопки = желаемое входное давление. */
    @Override
    public boolean clickMenuButton(@NotNull Player player, int id) {
        if (id < 0 || id > MAX_PRESSURE) return false;
        tile.tanks[0].withPressure(id);
        tile.setupTanks();
        tile.setChanged();
        return true;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < 4) {
            if (!this.moveItemStackTo(stack, 4, this.slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (stack.getItem() instanceof IBatteryItem) {
                if (!this.moveItemStackTo(stack, 1, 2, false)) return ItemStack.EMPTY;
            } else if (stack.getItem() instanceof IItemFluidIdentifier) {
                if (!this.moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
            } else if (stack.getItem() instanceof ItemMachineUpgrade) {
                if (!this.moveItemStackTo(stack, 2, 4, false)) return ItemStack.EMPTY;
            } else {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return tile.isUsableByPlayer(player);
    }
}
