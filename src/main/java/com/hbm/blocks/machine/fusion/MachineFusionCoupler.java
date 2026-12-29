package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.fusion.TileEntityFusionCoupler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineFusionCoupler extends BlockDummyable {
    public MachineFusionCoupler(Properties properties) { super(properties); }
    @Override public int[] getDimensions() { return new int[]{3,0,1,1,1,1}; }
    @Override protected Direction getDirModified(Direction direction) {
        return direction.getClockWise();
    }
    @Override protected int getPlacementLateralOffset() {
        return -1;
    }
    @Override public int getZOffset() { return 0; }
    
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCore(state) ? new TileEntityFusionCoupler(ModTileEntity.FUSION_COUPLER.get(), pos, state) : null;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !isCore(state) ? null : (l,p,s,t) -> { if(t instanceof TileEntityFusionCoupler tile) tile.tick(); };
    }
}
