package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.fusion.TileEntityFusionBoiler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineFusionBoiler extends BlockDummyable {
    public MachineFusionBoiler(Properties properties){super(properties);}
    @Override public int[] getDimensions(){return new int[]{3,0,4,4,1,1};}
    @Override protected Direction getDirModified(Direction direction) {
        return direction.getClockWise();
    }
    @Override protected int getPlacementLateralOffset() {
        return -1;
    }
    @Override public int getZOffset(){return 0;}
    
    @Override public int[][] getAllPorts(Direction dir){return new int[][]{{1,0,-1,Direction.EAST.ordinal()},{-1,0,-1,Direction.WEST.ordinal()},{1,0,2,Direction.EAST.ordinal()},{-1,0,2,Direction.WEST.ordinal()}};}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){
        if(isCore(state))return new TileEntityFusionBoiler(ModTileEntity.FUSION_BOILER.get(),pos,state);
        if(isExtra(state))return new TileEntityProxyCombo(pos,state).setFluid();
        return null;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return !isCore(state)?null:(l,p,s,t)->{if(t instanceof TileEntityFusionBoiler tile)tile.tick();};
    }
}
