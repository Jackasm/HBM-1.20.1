package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityMachineWoodBurner;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerWoodBurner extends AbstractContainerMenu {
    private final TileEntityMachineWoodBurner burner;
    public ContainerWoodBurner(int id,Inventory inv,TileEntityMachineWoodBurner burner) {
        super(ModContainers.MACHINE_WOOD_BURNER.get(),id); this.burner=burner;
        int[][] positions={{26,18},{26,54},{98,54},{98,18},{98,36},{143,54}};
        for(int i=0;i<6;i++) {
            final int slotIndex=i;
            addSlot(new SlotItemHandler(burner.getItemHandler(),i,positions[i][0],positions[i][1]) {
                @Override public boolean isActive() { return burner.isSlotActive(slotIndex); }
                @Override public boolean mayPlace(@NotNull ItemStack stack) { return isActive() && super.mayPlace(stack); }
                @Override public boolean mayPickup(Player player) { return isActive() && super.mayPickup(player); }
            });
        }
        for(int row=0;row<3;row++) for(int col=0;col<9;col++) addSlot(new Slot(inv,9+row*9+col,8+col*18,104+row*18));
        for(int col=0;col<9;col++) addSlot(new Slot(inv,col,8+col*18,162));
    }
    public TileEntityMachineWoodBurner getBurner() { return burner; }
    @Override public boolean stillValid(@NotNull Player player) { return !burner.isRemoved() && burner.isUsableByPlayer(player); }
    @Override public boolean clickMenuButton(Player player,int button) {
        if(player.level().isClientSide || !stillValid(player)) return false;
        if(button==0) burner.isOn=!burner.isOn;
        else if(button==1) burner.liquidBurn=!burner.liquidBurn;
        else return false;
        burner.setChanged(); burner.networkPackNT(25); return true;
    }
    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player,int index) {
        if(index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index); if(!slot.isActive() || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), copy=stack.copy();
        int target=stack.getItem() instanceof com.hbm.api.energy.IBatteryItem?5:
                burner.liquidBurn?(stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier?2:3):0;
        if(index>=6 && !slots.get(target).mayPlace(stack)) return ItemStack.EMPTY;
        if(!(index<6?moveItemStackTo(stack,6,slots.size(),true):moveItemStackTo(stack,target,target+1,false))) return ItemStack.EMPTY;
        if(stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player,stack); return copy;
    }
}
