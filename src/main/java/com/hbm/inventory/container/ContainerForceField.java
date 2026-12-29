package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityForceField;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerForceField extends AbstractContainerMenu {
    public final TileEntityForceField tile;
    public ContainerForceField(int id,Inventory inv,BlockPos pos){
        super(ModContainers.MACHINE_FORCEFIELD.get(),id);
        tile=(TileEntityForceField)inv.player.level().getBlockEntity(pos);
        addSlot(new SlotItemHandler(tile.getItemHandler(),0,26,53){
            @Override public boolean mayPlace(ItemStack s){return s.getItem() instanceof IBatteryItem;}
        });
        addSlot(new UpgradeTooltipSlot(tile.getItemHandler(),1,89,35,
                Component.translatable("hbm.upgrade_slot.special.force_field_range", ModItems.UPGRADE_RADIUS.get().getDefaultInstance().getMaxStackSize())){
            @Override public boolean mayPlace(ItemStack s){return s.is(ModItems.UPGRADE_RADIUS.get());}
        });
        addSlot(new UpgradeTooltipSlot(tile.getItemHandler(),2,107,35,
                Component.translatable("hbm.upgrade_slot.special.force_field_health", ModItems.UPGRADE_HEALTH.get().getDefaultInstance().getMaxStackSize())){
            @Override public boolean mayPlace(ItemStack s){return s.is(ModItems.UPGRADE_HEALTH.get());}
        });
        for(int i=0;i<3;i++)for(int j=0;j<9;j++)addSlot(new Slot(inv,9+i*9+j,8+j*18,84+i*18));
        for(int j=0;j<9;j++)addSlot(new Slot(inv,j,8+j*18,142));
    }
    @Override public boolean stillValid(Player player){return tile.isUsableByPlayer(player);}
    @Override public boolean clickMenuButton(Player player,int id){
        if(id!=0 || !stillValid(player))return false;
        tile.isOn=!tile.isOn;tile.setChanged();return true;
    }
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem())return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),copy=stack.copy();
        if(index<3){if(!moveItemStackTo(stack,3,slots.size(),true))return ItemStack.EMPTY;}
        else if(!moveItemStackTo(stack,1,3,false)&&!moveItemStackTo(stack,0,1,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==copy.getCount())return ItemStack.EMPTY;
        slot.onTake(player,stack);return copy;
    }
}
