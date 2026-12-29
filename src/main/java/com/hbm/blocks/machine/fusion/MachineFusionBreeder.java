package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.fusion.TileEntityFusionBreeder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineFusionBreeder extends BlockDummyable {
    public MachineFusionBreeder(Properties properties) { super(properties); }
    @Override public int[] getDimensions() { return new int[]{3,0,2,2,1,1}; }
    @Override protected Direction getDirModified(Direction direction) {
        return direction.getClockWise();
    }
    @Override protected int getPlacementLateralOffset() {
        return -1;
    }
    @Override public int getZOffset() { return 0; }
    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][]{{1,0,0,Direction.EAST.ordinal()},{-1,0,0,Direction.WEST.ordinal()},
                {1,0,1,Direction.EAST.ordinal()},{-1,0,1,Direction.WEST.ordinal()},{0,2,2,Direction.SOUTH.ordinal()}};
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityFusionBreeder(ModTileEntity.FUSION_BREEDER.get(), pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos,state).setInventory().setFluid();
        return null;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !isCore(state) ? null : (l,p,s,t) -> { if(t instanceof TileEntityFusionBreeder tile) tile.tick(); };
    }
    @Override protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) return;
        if (level.getBlockEntity(pos) instanceof TileEntityFusionBreeder tile) {
            var inv = tile.getInventory();
            for (int i=0;i<inv.getSlots();i++) {
                ItemStack stack = inv.getStackInSlot(i).copy();
                inv.setStackInSlot(i, ItemStack.EMPTY);
                if (!stack.isEmpty()) Containers.dropItemStack(level,pos.getX(),pos.getY(),pos.getZ(),stack);
            }
        }
    }
}
