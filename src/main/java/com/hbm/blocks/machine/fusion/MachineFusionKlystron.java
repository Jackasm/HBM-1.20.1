package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineFusionKlystron extends BlockDummyable {
    public MachineFusionKlystron(Properties properties) { super(properties); }
    @Override public int[] getDimensions() { return new int[]{4,0,4,3,2,2}; }
    @Override protected Direction getDirModified(Direction direction) {
        return direction.getClockWise();
    }
    @Override protected int getPlacementLateralOffset() {
        return -2;
    }
    @Override public int getZOffset() { return 0; }
    @Override public int[][] getAllDimensions() {
        return new int[][]{{3,0,4,3,2,2},{4,-3,4,3,1,1}};
    }
    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][]{{0,2,3,Direction.SOUTH.ordinal()},{2,0,0,Direction.EAST.ordinal()},{-2,0,0,Direction.WEST.ordinal()}};
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityFusionKlystron(ModTileEntity.FUSION_KLYSTRON.get(), pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos,state).setPower().setFluid();
        return null;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !isCore(state) ? null : (l,p,s,t) -> { if(t instanceof TileEntityFusionKlystron tile) tile.tick(); };
    }
    @Override protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) return;
        if (level.getBlockEntity(pos) instanceof TileEntityFusionKlystron tile) {
            var stack = tile.getInventory().getStackInSlot(0).copy();
            tile.getInventory().setStackInSlot(0, net.minecraft.world.item.ItemStack.EMPTY);
            if (!stack.isEmpty()) net.minecraft.world.Containers.dropItemStack(level,pos.getX(),pos.getY(),pos.getZ(),stack);
        }
    }
}
