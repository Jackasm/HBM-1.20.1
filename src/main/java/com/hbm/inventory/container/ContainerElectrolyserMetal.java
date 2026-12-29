package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.tileentity.machine.TileEntityElectrolyser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Металлический режим: батарея и улучшения, кристалл и шесть выходов.
 * Раскладка оригинала {@code ContainerElectrolyserMetal}.
 */
public class ContainerElectrolyserMetal extends AbstractContainerMenu {

    public final TileEntityElectrolyser electrolyser;

    public ContainerElectrolyserMetal(int windowId, Inventory playerInventory, TileEntityElectrolyser tile) {
        super(ModContainers.ELECTROLYSER_METAL.get(), windowId);
        this.electrolyser = tile;
        IItemHandler handler = tile.getItemHandler();

        addSlot(input(handler, 0, 186, 109));
        addSlot(upgrade(handler, 1, 186, 140));
        addSlot(upgrade(handler, 2, 186, 158));

        addSlot(input(handler, 14, 10, 22));
        addSlot(takeOnly(handler, 15, 136, 18));
        addSlot(takeOnly(handler, 16, 154, 18));
        addSlot(takeOnly(handler, 17, 136, 36));
        addSlot(takeOnly(handler, 18, 154, 36));
        addSlot(takeOnly(handler, 19, 136, 54));
        addSlot(takeOnly(handler, 20, 154, 54));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, 9 + row * 9 + col, 8 + col * 18, 122 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 180));
        }
    }

    private Slot upgrade(IItemHandler handler, int index, int x, int y) {
        return new UpgradeTooltipSlot(handler, index, x, y, electrolyser) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return electrolyser.isItemValid(index, stack);
            }
        };
    }

    private Slot input(IItemHandler handler, int index, int x, int y) {
        return new SlotItemHandler(handler, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return electrolyser.isItemValid(index, stack);
            }
        };
    }

    private Slot takeOnly(IItemHandler handler, int index, int x, int y) {
        return new SlotItemHandler(handler, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }
        };
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack current = slot.getItem();
        ItemStack original = current.copy();

        if (index < 9) {
            if (!moveItemStackTo(current, 9, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(current, 3, 4, false) && !moveItemStackTo(current, 0, 3, false)) {
            return ItemStack.EMPTY;
        }

        if (current.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return electrolyser.getLevel() != null
                && electrolyser.getLevel().getBlockEntity(electrolyser.getBlockPos()) == electrolyser
                && player.distanceToSqr(electrolyser.getBlockPos().getCenter()) < 64.0D;
    }
}
