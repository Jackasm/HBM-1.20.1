package com.hbm.tileentity.machine;

import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class TileEntityWatzStruct extends BlockEntity {
    public TileEntityWatzStruct(BlockPos pos, BlockState state) {
        super(ModTileEntity.WATZ_STRUCT.get(), pos, state);
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-3, 0, -3), worldPosition.offset(4, 3, 4));
    }
}
