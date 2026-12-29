package com.hbm.tileentity.deco;

import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntitySimpleOBJ extends BlockEntity {
    public TileEntitySimpleOBJ(BlockPos pos, BlockState state) {
        super(ModTileEntity.SIMPLE_OBJ_BLOCK.get(), pos, state);
    }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        if (getBlockState().getBlock() instanceof com.hbm.blocks.machine.WatzPump)
            return new net.minecraft.world.phys.AABB(worldPosition.offset(-1, 0, -1), worldPosition.offset(2, 2, 2));
        return super.getRenderBoundingBox();
    }
}
