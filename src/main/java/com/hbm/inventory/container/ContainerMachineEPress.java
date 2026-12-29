package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.SlotCraftingOutputItemHandler;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemStamp;
import com.hbm.tileentity.machine.TileEntityMachineEPress;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerMachineEPress extends AbstractContainerMenu {
    private final TileEntityMachineEPress press;
    private final ContainerData data;


    public ContainerMachineEPress(int windowId, Inventory invPlayer, TileEntityMachineEPress press) {
        super(ModContainers.MACHINE_EPRESS.get(), windowId);
        this.press = press;
        this.data = press.getContainerData();
        addDataSlots(data);
        initSlots(invPlayer);
    }

    private void initSlots(Inventory invPlayer) {
        IItemHandler handler = press.getInventory();

        this.addSlot(new SlotItemHandler(handler, 0, 152, 54));
        this.addSlot(new SlotStamp(handler, 1, 19, 15));
        this.addSlot(new SlotItemHandler(handler, 2, 19, 51));
        this.addSlot(new SlotCraftingOutputItemHandler(invPlayer.player, handler, 3, 79, 33));
        this.addSlot(new SlotUpgrade(handler, 4, 111, 32, press));

        for(int i = 0; i < 3; i++) {
            for(int j = 0; j < 9; j++) {
                this.addSlot(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 104 + i * 18));
            }
        }

        for(int i = 0; i < 9; i++) {
            this.addSlot(new Slot(invPlayer, i, 8 + i * 18, 162));
        }
    }


    public int getMachineSpeed() {
        return data.get(0);
    }

    public int getMachinePowerPercent() {
        return data.get(1);
    }

    public int getMachinePress() {
        return data.get(2);
    }


    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if(slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            stack = stackInSlot.copy();

            if(slotIndex < 5) {
                if(!this.moveItemStackTo(stackInSlot, 5, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                boolean moved;

                if(stackInSlot.getItem() instanceof IBatteryItem) {
                    moved = this.moveItemStackTo(stackInSlot, 0, 1, false);
                } else if(stackInSlot.getItem() instanceof ItemMachineUpgrade upgrade
                        && upgrade.type == ItemMachineUpgrade.UpgradeType.SPEED) {
                    moved = this.moveItemStackTo(stackInSlot, 4, 5, false);
                } else if(stackInSlot.getItem() instanceof ItemStamp) {
                    moved = this.moveItemStackTo(stackInSlot, 1, 2, false);
                } else {
                    moved = this.moveItemStackTo(stackInSlot, 2, 3, false);
                }

                if(!moved) {
                    return ItemStack.EMPTY;
                }
            }

            if(stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return stack;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return press.canPlayerAccessInventory(player);
    }

    private static class SlotUpgrade extends UpgradeTooltipSlot {
        public SlotUpgrade(IItemHandler handler, int index, int x, int y, TileEntityMachineEPress press) {
            super(handler, index, x, y, press);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof ItemMachineUpgrade upgrade
                    && upgrade.type == ItemMachineUpgrade.UpgradeType.SPEED;
        }
    }

    private static class SlotStamp extends SlotItemHandler {
        public SlotStamp(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof ItemStamp;
        }
    }
}