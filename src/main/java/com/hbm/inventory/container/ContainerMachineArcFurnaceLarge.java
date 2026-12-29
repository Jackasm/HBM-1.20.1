package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Раскладка оригинала: 0–2 электроды, 3 батарея, 4 улучшение, 5–24 сетка
 * входов 5×4, 25–29 очередь загрузки, ниже — инвентарь игрока.
 */
public class ContainerMachineArcFurnaceLarge extends AbstractContainerMenu {

    public final TileEntityMachineArcFurnaceLarge furnace;

    public ContainerMachineArcFurnaceLarge(int windowId, Inventory playerInventory, TileEntityMachineArcFurnaceLarge tile) {
        super(ModContainers.MACHINE_ARC_FURNACE.get(), windowId);
        this.furnace = tile;
        IItemHandler handler = tile.getInventory();

        for (int i = 0; i < 3; i++) {
            addSlot(validated(handler, i, 62 + i * 18, 22));
        }
        addSlot(validated(handler, 3, 8, 108));
        addSlot(new UpgradeTooltipSlot(handler, 4, 152, 108,
                UpgradeTooltipSlot.levelledUpgrade(UpgradeType.SPEED, 3, "hbm.upgrade_slot.effect.arc_furnace_speed")) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return furnace.isItemValid(4, stack);
            }
        });
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                addSlot(validated(handler, 5 + col + row * 5, 44 + col * 18, 54 + row * 18));
            }
        }
        for (int i = 0; i < 5; i++) {
            addSlot(validated(handler, 25 + i, 44 + i * 18, 129));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, 9 + row * 9 + col, 8 + col * 18, 174 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 232));
        }
    }

    private Slot validated(IItemHandler handler, int index, int x, int y) {
        return new SlotItemHandler(handler, index, x, y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return furnace.isItemValid(index, stack);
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

        if (index < 30) {
            if (!moveItemStackTo(current, 30, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            // Батарея → слот 3, улучшение → 4, электрод → 0–2, остальное → очередь 25–29.
            boolean moved;
            if (current.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY).isPresent()) {
                moved = moveItemStackTo(current, 3, 4, false);
            } else if (current.getItem() instanceof com.hbm.items.machine.ItemMachineUpgrade) {
                moved = moveItemStackTo(current, 4, 5, false);
            } else if (current.getItem() instanceof com.hbm.items.machine.ItemArcElectrode) {
                moved = moveItemStackTo(current, 0, 3, false);
            } else {
                moved = moveItemStackTo(current, 25, 30, false);
            }
            if (!moved && !moveItemStackTo(current, 5, 25, false)) return ItemStack.EMPTY;
        }

        if (current.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return furnace.getLevel() != null
                && furnace.getLevel().getBlockEntity(furnace.getBlockPos()) == furnace
                && player.distanceToSqr(furnace.getBlockPos().getCenter()) < 64.0D;
    }
}
