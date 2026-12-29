package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineFusionPlasmaForge extends BlockDummyable {
    public MachineFusionPlasmaForge(Properties properties) { super(properties); }
    @Override public int[] getDimensions() { return new int[]{2,0,2,2,5,5}; }
    @Override public int getZOffset() { return -5; }
    @Override public int[][] getAllDimensions() {
        return new int[][]{{2,0,2,2,5,5},{4,-3,0,0,4,4},{2,0,3,-2,4,4},
                {2,0,-2,3,4,4},{2,0,4,-3,3,3},{2,0,-3,4,3,3},
                {2,0,5,-4,2,2},{2,0,-4,5,2,2},{3,-2,1,1,5,5}};
    }
    @Override public int[][] getAllPorts(Direction dir) {
        int[][] ports=new int[10][4];
        for(int i=0;i<5;i++){
            ports[i]=new int[]{i-2,0,5,Direction.SOUTH.ordinal()};
            ports[i+5]=new int[]{i-2,0,-5,Direction.NORTH.ordinal()};
        }
        return ports;
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){
        if(isCore(state))return new TileEntityFusionPlasmaForge(ModTileEntity.FUSION_PLASMA_FORGE.get(),pos,state);
        if(isExtra(state))return new TileEntityProxyCombo(pos,state).setInventory().setPower().setFluid();
        return null;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return !isCore(state)?null:(l,p,s,t)->{if(t instanceof TileEntityFusionPlasmaForge tile)tile.tick();};
    }
    @Override protected void handleDrops(Level level,BlockPos pos,BlockState state){
        if(level.isClientSide||!level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS))return;
        if(level.getBlockEntity(pos) instanceof TileEntityFusionPlasmaForge tile){
            var inv=tile.getInventory();
            for(int i=0;i<inv.getSlots();i++){
                ItemStack stack=inv.getStackInSlot(i).copy();
                inv.setStackInSlot(i,ItemStack.EMPTY);
                if(!stack.isEmpty())Containers.dropItemStack(level,pos.getX(),pos.getY(),pos.getZ(),stack);
            }
        }
    }
}
