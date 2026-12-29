package com.hbm.blocks.machine.rbmk;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKCrane;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RBMKCraneConsole extends BlockDummyable implements IToolable {
    public RBMKCraneConsole(Properties properties) { super(properties); }

    @Override public int getZOffset() { return -1; }
    @Override public int[] getDimensions() { return new int[]{1, 0, 0, 0, 1, 1}; }
    @Override public int[][] getAllDimensions() { return new int[][]{getDimensions(), {0, 0, 1, 0, 1, 1}}; }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return !isCore(state) && getDummyFacing(state) == Direction.UP
                ? box(0, 0, 0, 16, 8, 16) : Shapes.block();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCore(state) ? new TileEntityRBMKCrane(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !level.isClientSide && isCore(state)
                ? createTickerHelper(type, ModTileEntity.RBMK_CRANE.get(), TileEntityRBMKCrane::serverTick) : null;
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                           float hitX, float hitY, float hitZ, ToolType tool) {
        if (tool != ToolType.SCREWDRIVER) return false;
        BlockPos core = findCore(level, pos);
        if (!level.isClientSide && core != null && level.getBlockEntity(core) instanceof TileEntityRBMKCrane crane) {
            crane.rotateGirder();
        }
        return true;
    }

    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        super.handleDrops(level, pos, state);
        if (!level.isClientSide && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)
                && level.getBlockEntity(pos) instanceof TileEntityRBMKCrane crane) {
            popResource(level, pos, crane.releaseCargo());
        }
    }
}