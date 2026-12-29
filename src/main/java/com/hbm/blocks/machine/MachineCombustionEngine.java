package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineCombustionEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

public class MachineCombustionEngine extends BlockDummyable {
    public MachineCombustionEngine(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{1, 0, 1, 0, 3, 2}; }
    @Override public int getZOffset() { return 0; }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][] {
            {1,0,0,Direction.SOUTH.ordinal()}, {-1,0,0,Direction.SOUTH.ordinal()},
            {1,0,-1,Direction.NORTH.ordinal()}, {-1,0,-1,Direction.NORTH.ordinal()}
        };
    }

    @Override public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineCombustionEngine(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setPower().setFluid();
        return null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (!isCore(state)) return null;
        return (lvl, pos, st, tile) -> {
            if (tile instanceof TileEntityMachineCombustionEngine engine) engine.tick();
        };
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).noOcclusion().noLootTable();
    }
}
