package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.fusion.TileEntityFusionMHDT;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineFusionMHDT extends BlockDummyable {
    public MachineFusionMHDT(Properties properties){super(properties);}
    @Override public int[] getDimensions(){return new int[]{4,0,6,7,3,3};}
    @Override protected Direction getDirModified(Direction direction) {
        return direction.getClockWise();
    }
    @Override protected int getPlacementLateralOffset() {
        return -2;
    }
    @Override public int getZOffset(){return 0;}
    @Override public int[][] getAllDimensions(){return new int[][]{{2,0,6,7,2,2},{3,-2,6,2,1,1},{3,-2,-6,7,1,1},{3,-2,-3,5,2,2},{4,-3,-3,5,1,1},{1,0,0,1,3,3,3,0,0}};}
    @Override public int[][] getAllPorts(Direction dir){return new int[][]{{3,0,4,Direction.EAST.ordinal()},{-3,0,4,Direction.WEST.ordinal()},{0,1,7,Direction.SOUTH.ordinal()}};}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){
        if(isCore(state))return new TileEntityFusionMHDT(ModTileEntity.FUSION_MHDT.get(),pos,state);
        if(isExtra(state))return new TileEntityProxyCombo(pos,state).setFluid().setPower();
        return null;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return !isCore(state)?null:(l,p,s,t)->{if(t instanceof TileEntityFusionMHDT tile)tile.tick();};
    }
}
