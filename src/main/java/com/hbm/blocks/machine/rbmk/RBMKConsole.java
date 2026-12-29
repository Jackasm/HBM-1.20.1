package com.hbm.blocks.machine.rbmk;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RBMKConsole extends BlockDummyable {
    public RBMKConsole(Properties properties) {
        super(properties);
    }

    @Override public int getZOffset() { return -1; }
    @Override public int[] getDimensions() { return new int[] {3, 0, 0, 0, 2, 2}; }

    @Override
    public int[][] getAllDimensions() {
        return new int[][] {getDimensions(), {0, 0, 0, 1, 2, 2}};
    }

    @Override
    public boolean checkRequirement(Level level, BlockPos original, BlockPos core, Direction direction) {
        return !level.isOutsideBuildHeight(core.above(3)) && super.checkRequirement(level, original, core, direction);
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !level.isClientSide && isCore(state)
                ? createTickerHelper(type, ModTileEntity.RBMK_CONSOLE.get(), TileEntityRBMKConsole::serverTick) : null;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return isCore(state) ? new TileEntityRBMKConsole(pos, state) : null;
    }
}
