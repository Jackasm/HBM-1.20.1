package com.hbm.inventory.container;

import com.hbm.inventory.MachineStorageInventory;
import com.hbm.inventory.SlotCraftingOutputItemHandler;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemStamp;
import com.hbm.tileentity.machine.TileEntityMachinePress;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerMachinePress extends AbstractContainerMenu {
    private static final int PLAYER_START = 4;
    private static final int PLAYER_END = 40;
    private static final int UPGRADE_SLOT = 40;
    private final TileEntityMachinePress press;
    private final ContainerData data;


    public ContainerMachinePress(int windowId, Inventory invPlayer, TileEntityMachinePress press) {
        super(ModContainers.MACHINE_PRESS.get(), windowId);
        this.press = press;
        this.data = press.getContainerData();
        addDataSlots(data);
        initSlots(invPlayer);
    }

    private void initSlots(Inventory invPlayer) {
        IItemHandler handler = press.getInventory(); // Убрали проверку на null

        this.addSlot(new SlotItemHandler(handler, 0, 26, 53));
        this.addSlot(new SlotStamp(handler, 1, 80, 17));
        this.addSlot(new SlotItemHandler(handler, 2, 80, 53));
        this.addSlot(new SlotCraftingOutputItemHandler(invPlayer.player, handler, 3, 140, 35));

        for(int i = 0; i < 3; i++) {
            for(int j = 0; j < 9; j++) {
                this.addSlot(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for(int i = 0; i < 9; i++) {
            this.addSlot(new Slot(invPlayer, i, 8 + i * 18, 142));
        }
        MachineStorageInventory storage = press.getStorage();
        this.addSlot(new UpgradeTooltipSlot(storage, 0, 183, 35,
                Component.translatable("hbm.upgrade_slot.press.storage"),
                Component.translatable("hbm.upgrade_slot.press.storage_slots", storage.getSlots() - 1)) {
            @Override
            public boolean mayPickup(Player player) {
                return storage.isStorageEmpty() && super.mayPickup(player);
            }
        });
        for (int i = 0; i < 4; i++) {
            this.addSlot(new SlotItemHandler(storage, i + 1, 181, 56 + i * 18) {
                @Override
                public boolean isActive() {
                    return storage.isInstalled();
                }

                @Override
                public boolean mayPickup(Player player) {
                    return isActive() && super.mayPickup(player);
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return isActive() && super.mayPlace(stack);
                }
            });
        }
    }

    public boolean hasStorageUpgrade() {
        return press.getStorage().isInstalled();
    }

    public int getMachineSpeed() {
        return data.get(0);
    }

    public int getMachineBurnTime() {
        return data.get(1);
    }

    public int getMachinePress() {
        return data.get(2);
    }


    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if(slot.hasItem() && slot.isActive() && slot.mayPickup(player)) {
            ItemStack stackInSlot = slot.getItem();
            stack = stackInSlot.copy();

            if(slotIndex < PLAYER_START || slotIndex >= PLAYER_END) {
                if(!this.moveItemStackTo(stackInSlot, PLAYER_START, PLAYER_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                boolean moved;

                if(stackInSlot.is(ModItems.UPGRADE_STORAGE.get())) {
                    moved = this.moveItemStackTo(stackInSlot, UPGRADE_SLOT, UPGRADE_SLOT + 1, false);
                } else if(ForgeHooks.getBurnTime(stackInSlot, RecipeType.SMELTING) > 0) {
                    moved = this.moveItemStackTo(stackInSlot, 0, 1, false);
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
        return press.canPlayerAccessInventory(player); // Убрали проверку на null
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