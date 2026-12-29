package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.fusion.TileEntityFusionCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineFusionCollector extends BlockDummyable {
    public MachineFusionCollector(Properties properties){super(properties);}
    @Override public int[] getDimensions(){return new int[]{3,0,2,1,2,2};}

    @Override protected int getPlacementLateralOffset() {
        return 0;
    }
    @Override public int getZOffset(){return -2;}
    
    
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){
        if(isCore(state))return new TileEntityFusionCollector(ModTileEntity.FUSION_COLLECTOR.get(),pos,state);
        
        return null;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return !isCore(state)?null:(l,p,s,t)->{if(t instanceof TileEntityFusionCollector tile)tile.tick();};
    }
}
