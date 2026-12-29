package com.hbm.blocks.machine;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityLaunchPadLambda;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class LaunchPadLambda extends LaunchPadSoyuz {
    private static final int[][] SHAPE = {
            {1, 0, 7, 7, 7, 7},
            {2, -2, 7, -6, 7, 7}, {2, -2, -6, 7, 7, 7},
            {2, -2, 7, 7, 7, -6}, {2, -2, 7, 7, -6, 7}
    };

    public LaunchPadLambda(Properties properties) { super(properties); }

    @Override public int getZOffset() { return -7; }
    @Override public int[] getDimensions() { return SHAPE[0]; }
    @Override public int[][] getAllDimensions() { return SHAPE; }

    @Override public int[][] getAllPorts(Direction facing) {
        int south = Direction.SOUTH.ordinal();
        return new int[][] {{-2, 1, 7, south}, {-3, 1, 7, south}, {-4, 1, 7, south}, {-5, 1, 7, south}, {-6, 1, 7, south}};
    }

    @Override protected TileEntityLaunchPadLambda createPad(BlockPos pos, BlockState state) {
        return new TileEntityLaunchPadLambda(pos, state);
    }

    @Override protected BlockEntityType<?> padType() {
        return ModTileEntity.LAUNCH_PAD_LAMBDA.get();
    }
}
