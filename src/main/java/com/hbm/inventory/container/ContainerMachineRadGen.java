package com.hbm.inventory.container;
import com.hbm.tileentity.machine.TileEntityMachineRadGen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerMachineRadGen extends AbstractContainerMenu {
    public final TileEntityMachineRadGen tile;
    public ContainerMachineRadGen(int id,Inventory inv,BlockPos pos){
        super(ModContainers.MACHINE_RADGEN.get(),id);
        tile=(TileEntityMachineRadGen)inv.player.level().getBlockEntity(pos);
        for(int i=0;i<12;i++)addSlot(new SlotItemHandler(tile.getItemHandler(),i,8+i%3*18,17+i/3*18));
        for(int i=0;i<12;i++)addSlot(new SlotItemHandler(tile.getItemHandler(),i+12,116+i%3*18,17+i/3*18){
            @Override public boolean mayPlace(@NotNull ItemStack stack){return false;}
        });
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inv,9+row*9+col,8+col*18,102+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inv,col,8+col*18,160));
    }
    @Override public boolean stillValid(@NotNull Player player){return tile.isUsableByPlayer(player);}
    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem())return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),original=stack.copy();
        if(index<24){if(!moveItemStackTo(stack,24,slots.size(),true))return ItemStack.EMPTY;}
        else if(TileEntityMachineRadGen.fuel(stack)==null||!moveItemStackTo(stack,0,12,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        slot.onTake(player,stack);return original;
    }
}
