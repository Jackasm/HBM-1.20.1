package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystronCreative;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineFusionKlystronCreative extends BlockDummyable {
    public MachineFusionKlystronCreative(Properties properties) { super(properties); }
    @Override public int[] getDimensions() { return new int[]{4,0,4,3,2,2}; }
    @Override protected Direction getDirModified(Direction direction) {
        return direction.getClockWise();
    }
    @Override protected int getPlacementLateralOffset() {
        return -2;
    }
    @Override public int getZOffset() { return 0; }
    @Override public int[][] getAllDimensions() { return new int[][]{{3,0,4,3,2,2},{4,-3,4,3,1,1}}; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCore(state) ? new TileEntityFusionKlystronCreative(ModTileEntity.FUSION_KLYSTRON_CREATIVE.get(), pos, state) : null;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !isCore(state) ? null : (l,p,s,t) -> { if(t instanceof TileEntityFusionKlystronCreative tile) tile.tick(); };
    }
}
