package com.hbm.blocks.machine;

import com.hbm.tileentity.machine.TileEntitySealHatch;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockSealHatch extends BaseEntityBlock {
    private static final int CHECK_INTERVAL = 20;

    public BlockSealHatch(Properties properties) { super(properties); }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntitySealHatch(pos, state);
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (level instanceof ServerLevel server) server.scheduleTick(pos, this, CHECK_INTERVAL);
    }

    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof TileEntitySealHatch hatch) || hatch.shouldRemove(level)) {
            level.removeBlock(pos, false);
        } else {
            level.scheduleTick(pos, this, CHECK_INTERVAL);
        }
    }
}
