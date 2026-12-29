package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.inventory.recipes.PlasmaForgeRecipes;
import com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerFusionPlasmaForge extends AbstractContainerMenu {
    private final TileEntityFusionPlasmaForge machine;
    public ContainerFusionPlasmaForge(int id, Inventory inv, TileEntityFusionPlasmaForge machine) {
        super(ModContainers.FUSION_PLASMA_FORGE.get(),id);
        this.machine=machine;
        addSlot(new SlotItemHandler(machine.getInventory(),0,152,82));
        addSlot(new SlotItemHandler(machine.getInventory(),1,35,81));
        addSlot(new SlotItemHandler(machine.getInventory(),2,98,116));
        for(int i=0;i<12;i++) addSlot(new SlotItemHandler(machine.getInventory(),3+i,8+(i%4)*18,18+(i/4)*18));
        addSlot(new SlotItemHandler(machine.getInventory(),15,116,36) {
            @Override public boolean mayPlace(ItemStack stack){return false;}
        });
        for(int y=0;y<3;y++)for(int x=0;x<9;x++)addSlot(new Slot(inv,x+y*9+9,8+x*18,162+y*18));
        for(int x=0;x<9;x++)addSlot(new Slot(inv,x,8+x*18,220));
    }
    public TileEntityFusionPlasmaForge getMachine(){return machine;}
    @Override public boolean stillValid(Player p){return machine.isUsableByPlayer(p);}
    @Override public boolean clickMenuButton(Player p,int id){
        if(p.level().isClientSide||!stillValid(p))return false;
        var recipes=PlasmaForgeRecipes.INSTANCE.recipeOrderedList;
        if(id==0)return machine.selectRecipe("");
        if(id<1||id>recipes.size())return false;
        return machine.selectRecipe(recipes.get(id-1).getInternalName());
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        var slot=slots.get(index);
        if(!slot.hasItem())return ItemStack.EMPTY;
        var stack=slot.getItem(); var copy=stack.copy();
        boolean moved;
        if(index<16)moved=moveItemStackTo(stack,16,slots.size(),true);
        else if(stack.getItem() instanceof IBatteryItem)moved=moveItemStackTo(stack,0,1,false);
        else if(stack.getItem() instanceof ItemBlueprints)moved=moveItemStackTo(stack,1,2,false);
        else if(machine.getInventory().isItemValid(2,stack))moved=moveItemStackTo(stack,2,3,false);
        else moved=moveItemStackTo(stack,3,15,false);
        if(!moved||stack.getCount()==copy.getCount())return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(p,stack);return copy;
    }
}
