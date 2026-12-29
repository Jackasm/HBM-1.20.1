package com.hbm.inventory.container;

import com.hbm.items.machine.ItemMold;
import com.hbm.tileentity.machine.TileEntityMachineStrandCaster;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerMachineStrandCaster extends AbstractContainerMenu {
    public final TileEntityMachineStrandCaster tile;
    private final BlockPos pos;
    public ContainerMachineStrandCaster(int id, Inventory inv, BlockPos pos) {
        super(ModContainers.MACHINE_STRAND_CASTER.get(),id);
        this.pos=pos;
        tile=(TileEntityMachineStrandCaster)inv.player.level().getBlockEntity(pos);
        addSlot(new SlotItemHandler(tile.inventory,0,57,62) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return stack.getItem() instanceof ItemMold; }
            @Override public int getMaxStackSize() { return 1; }
        });
        for(int row=0;row<3;row++) for(int col=0;col<2;col++)
            addSlot(new SlotItemHandler(tile.inventory,1+row*2+col,125+col*18,26+row*18) {
                @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
            });
        for(int row=0;row<3;row++) for(int col=0;col<9;col++)
            addSlot(new Slot(inv,9+row*9+col,8+col*18,132+row*18));
        for(int col=0;col<9;col++) addSlot(new Slot(inv,col,8+col*18,190));
    }
    @Override public boolean stillValid(@NotNull Player player) {
        return player.level().getBlockEntity(pos)==tile && !tile.isRemoved()
                && player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=128;
    }
    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player,int index) {
        if(index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), original=stack.copy();
        if(index<7) {
            if(!moveItemStackTo(stack,7,slots.size(),true)) return ItemStack.EMPTY;
        } else if(!(stack.getItem() instanceof ItemMold) || !moveItemStackTo(stack,0,1,false)) return ItemStack.EMPTY;
        if(stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        if(stack.getCount()==original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player,stack);
        return original;
    }
}
