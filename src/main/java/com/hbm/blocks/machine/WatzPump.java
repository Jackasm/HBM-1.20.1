package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.deco.TileEntitySimpleOBJ;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/** В эталоне это визуальный двухблочный узел, без жидкостного тика. */
public final class WatzPump extends BlockDummyable {
    public WatzPump(Properties properties) { super(properties); }
    @Override public int[] getDimensions() { return new int[]{1, 0, 0, 0, 0, 0}; }
    @Override public int getZOffset() { return 0; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return isCore(state) ? new TileEntitySimpleOBJ(pos, state) : null; }
    @Override public @NotNull RenderShape getRenderShape(@NotNull BlockState state) { return isCore(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE; }
}
