package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.machine.TileEntityMachineMiningLaser;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

import java.util.Map;

public class ContainerMiningLaser extends AbstractContainerMenu {
    public final TileEntityMachineMiningLaser tile;
    public ContainerMiningLaser(int id, Inventory player, TileEntityMachineMiningLaser tile) {
        super(ModContainers.MACHINE_MINING_LASER.get(), id);
        this.tile = tile;
        addSlot(new SlotItemHandler(tile.inventory, 0, 8, 108) {
            @Override public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof com.hbm.api.energy.IBatteryItem
                        || stack.is(com.hbm.items.ModItems.BATTERY_CREATIVE.get());
            }
        });
        for (int i=0;i<2;i++) for(int j=0;j<4;j++)
            addSlot(new UpgradeTooltipSlot(tile.inventory, 1+i*4+j, 98+j*18, 18+i*18, tile,
                    Map.of(UpgradeType.EFFECT, "hbm.upgrade_slot.effect.range"),
                    Component.translatable("hbm.upgrade_slot.special.laser_processing"),
                    Component.translatable("hbm.upgrade_slot.special.laser_processing_order"),
                    Component.translatable("hbm.upgrade_slot.special.laser_scrap_destroyer"),
                    Component.translatable("hbm.upgrade_slot.special.laser_screaming_scientist")) {
                @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof com.hbm.items.machine.ItemMachineUpgrade; }
            });
        for (int i=0;i<3;i++) for(int j=0;j<7;j++)
            addSlot(new SlotItemHandler(tile.inventory, 9+i*7+j, 44+j*18, 72+i*18) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
            });
        for(int i=0;i<3;i++) for(int j=0;j<9;j++)
            addSlot(new Slot(player, j+i*9+9, 8+j*18, 140+i*18));
        for(int j=0;j<9;j++) addSlot(new Slot(player,j,8+j*18,198));
    }
    @Override public boolean stillValid(Player player) { return tile.isUsableByPlayer(player); }
    @Override public boolean clickMenuButton(Player player, int id) {
        if(id!=0 || !stillValid(player) || player.level().isClientSide) return false;
        tile.isOn = !tile.isOn;
        tile.setChanged();
        tile.networkPackNT(250);
        return true;
    }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if(index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), original=stack.copy();
        if(index<30) {
            if(!moveItemStackTo(stack,30,slots.size(),true)) return ItemStack.EMPTY;
        } else if(stack.getItem() instanceof com.hbm.items.machine.ItemMachineUpgrade) {
            if(!moveItemStackTo(stack,1,9,false)) return ItemStack.EMPTY;
        } else if(!moveItemStackTo(stack,0,1,false)) return ItemStack.EMPTY;
        if(stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player,stack);
        return original;
    }
}
