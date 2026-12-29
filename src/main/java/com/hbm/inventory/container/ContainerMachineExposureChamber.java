package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.TileEntityMachineExposureChamber;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerMachineExposureChamber extends AbstractContainerMenu {
    public final TileEntityMachineExposureChamber tile;
    public ContainerMachineExposureChamber(int id, Inventory player, TileEntityMachineExposureChamber tile) {
        super(ModContainers.MACHINE_EXPOSURE_CHAMBER.get(), id);
        this.tile = tile;
        addSlot(new SlotItemHandler(tile.inventory,0,8,18));
        addSlot(new SlotItemHandler(tile.inventory,2,8,54) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(tile.inventory,3,80,36));
        addSlot(new SlotItemHandler(tile.inventory,4,116,36) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(tile.inventory,5,152,54) {
            @Override public boolean mayPlace(ItemStack stack) { return isBattery(stack); }
        });
        addSlot(new UpgradeTooltipSlot(tile.inventory,6,44,54, tile));
        addSlot(new UpgradeTooltipSlot(tile.inventory,7,62,54, tile));
        for(int i=0;i<3;i++) for(int j=0;j<9;j++)
            addSlot(new Slot(player,j+i*9+9,8+j*18,104+i*18));
        for(int j=0;j<9;j++) addSlot(new Slot(player,j,8+j*18,162));
    }
    private static boolean isBattery(ItemStack stack) {
        return stack.getItem() instanceof IBatteryItem || stack.is(ModItems.BATTERY_CREATIVE.get());
    }
    @Override public boolean stillValid(Player player) { return tile.isUsableByPlayer(player); }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        if(index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), original=stack.copy();
        boolean moved;
        if(index<7) moved=moveItemStackTo(stack,7,slots.size(),true);
        else if(stack.getItem() instanceof ItemMachineUpgrade) moved=moveItemStackTo(stack,5,7,false);
        else if(isBattery(stack)) moved=moveItemStackTo(stack,4,5,false);
        else moved=moveItemStackTo(stack,0,1,false) || moveItemStackTo(stack,2,3,false);
        if(!moved) return ItemStack.EMPTY;
        if(stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player,stack);
        return original;
    }
}
