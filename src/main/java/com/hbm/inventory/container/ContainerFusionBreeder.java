package com.hbm.inventory.container;

import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.machine.fusion.TileEntityFusionBreeder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerFusionBreeder extends AbstractContainerMenu {
    private final TileEntityFusionBreeder machine;
    public ContainerFusionBreeder(int id, Inventory inv, TileEntityFusionBreeder machine) {
        super(ModContainers.FUSION_BREEDER.get(), id);
        this.machine = machine;
        addSlot(new SlotItemHandler(machine.getInventory(),0,26,72));
        addSlot(new SlotItemHandler(machine.getInventory(),1,48,45));
        addSlot(new SlotItemHandler(machine.getInventory(),2,112,45) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        for(int y=0;y<3;y++) for(int x=0;x<9;x++) addSlot(new Slot(inv,x+y*9+9,8+x*18,118+y*18));
        for(int x=0;x<9;x++) addSlot(new Slot(inv,x,8+x*18,176));
    }
    public TileEntityFusionBreeder getMachine() { return machine; }
    @Override public boolean stillValid(Player player) { return machine.isUsableByPlayer(player); }
    @Override public ItemStack quickMoveStack(Player player, int i) {
        if(i<0 || i>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(i);
        if(!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), copy=stack.copy();
        int target=stack.getItem() instanceof IItemFluidIdentifier ? 0 : 1;
        if(i<3 ? !moveItemStackTo(stack,3,slots.size(),true) : !moveItemStackTo(stack,target,target+1,false)) return ItemStack.EMPTY;
        if(stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        if(stack.getCount()==copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player,stack);
        return copy;
    }
}
