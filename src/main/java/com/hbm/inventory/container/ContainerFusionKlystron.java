package com.hbm.inventory.container;

import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerFusionKlystron extends AbstractContainerMenu {
    private final TileEntityFusionKlystron machine;
    public ContainerFusionKlystron(int id, Inventory inv, TileEntityFusionKlystron machine) {
        super(ModContainers.FUSION_KLYSTRON.get(),id);
        this.machine = machine;
        addSlot(new SlotItemHandler(machine.getInventory(),0,8,72));
        for(int y=0;y<3;y++) for(int x=0;x<9;x++) addSlot(new Slot(inv,x+y*9+9,17+x*18,118+y*18));
        for(int x=0;x<9;x++) addSlot(new Slot(inv,x,17+x*18,176));
    }
    public TileEntityFusionKlystron getMachine() { return machine; }
    @Override public boolean stillValid(Player player) { return machine.isUsableByPlayer(player); }
    @Override public ItemStack quickMoveStack(Player player,int i) {
        if(i<0||i>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(i);
        if(!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), copy=stack.copy();
        if(i==0 ? !moveItemStackTo(stack,1,slots.size(),true) : !moveItemStackTo(stack,0,1,false)) return ItemStack.EMPTY;
        if(stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player,stack);
        return copy;
    }
}
