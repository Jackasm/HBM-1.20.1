package com.hbm.tileentity.machine;

import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

public class TileEntityMachineCompressorCompact extends TileEntityMachineCompressorBase {
    public TileEntityMachineCompressorCompact(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_COMPRESSOR_COMPACT.get(), pos, state);
    }

    @Override public @NotNull AABB getRenderBoundingBox() {
        return new AABB(-3, 0, -3, 4, 3, 4).move(worldPosition);
    }
}
