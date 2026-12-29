package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemDrillbit;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.machine.TileEntityMachineExcavator;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/** Слоты оригинала: питание, жидкость, улучшения, бур, девять ячеек выдачи. */
public class ContainerMachineExcavator extends AbstractContainerMenu {
    public final TileEntityMachineExcavator excavator;

    public ContainerMachineExcavator(int windowId, Inventory playerInventory, TileEntityMachineExcavator tile) {
        super(ModContainers.MACHINE_EXCAVATOR.get(), windowId);
        this.excavator = tile;
        IItemHandler handler = tile.getItemHandler();

        // Батарея, идентификатор жидкости, два улучшения, бур и сетка выхода 3×3.
        addSlot(new SlotItemHandler(handler, 0, 220, 72));
        addSlot(new SlotItemHandler(handler, 1, 202, 72));
        addSlot(new UpgradeTooltipSlot(handler, 2, 136, 75, tile, Map.of(UpgradeType.EFFECT, "hbm.upgrade_slot.effect.range")));
        addSlot(new UpgradeTooltipSlot(handler, 3, 154, 75, tile, Map.of(UpgradeType.EFFECT, "hbm.upgrade_slot.effect.range")));
        addSlot(new SlotItemHandler(handler, 4, 172, 75) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof ItemDrillbit;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new SlotItemHandler(handler, 5 + col + row * 3, 136 + col * 18, 5 + row * 18) {
                    @Override
                    public boolean mayPlace(@NotNull ItemStack stack) {
                        return false;
                    }
                });
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, 9 + row * 9 + col, 41 + col * 18, 122 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 41 + col * 18, 180));
        }
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack current = slot.getItem();
        ItemStack original = current.copy();
        if (index < 14) {
            if (!moveItemStackTo(current, 14, slots.size(), true)) return ItemStack.EMPTY;
        } else if (original.getItem() instanceof ItemDrillbit) {
            if (!moveItemStackTo(current, 4, 5, false)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(current, 0, 4, false)) return ItemStack.EMPTY;
        }
        if (current.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return excavator.isUsableByPlayer(player);
    }
}
