package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityHeaterHeatex;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerHeaterHeatex extends AbstractContainerMenu {
    private final TileEntityHeaterHeatex heater;
    public ContainerHeaterHeatex(int id, Inventory inv, TileEntityHeaterHeatex heater) {
        super(ModContainers.HEATER_HEATEX.get(), id);
        this.heater = heater;
        addSlot(new SlotItemHandler(heater.getItemHandler(),0,80,72));
        for (int i=0;i<3;i++) for(int j=0;j<9;j++)
            addSlot(new Slot(inv,j+i*9+9,8+j*18,122+i*18));
        for(int i=0;i<9;i++) addSlot(new Slot(inv,i,8+i*18,180));
    }
    public TileEntityHeaterHeatex getHeater() { return heater; }
    @Override public boolean stillValid(Player player) {
        var p=heater.getBlockPos();
        return !heater.isRemoved() && player.distanceToSqr(p.getX()+0.5,p.getY()+0.5,p.getZ()+0.5)<=64;
    }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        Slot slot=slots.get(index);
        if(!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), copy=stack.copy();
        if(!moveItemStackTo(stack,index==0?1:0,index==0?slots.size():1,index==0)) return ItemStack.EMPTY;
        if(stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player,stack);
        return copy;
    }
}
