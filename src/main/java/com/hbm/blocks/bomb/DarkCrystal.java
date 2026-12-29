package com.hbm.blocks.bomb;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class DarkCrystal extends Block {
    public DarkCrystal(Properties properties) {
        super(properties.randomTicks());
    }

    private static boolean canReplace(BlockState state) {
        return !state.isAir() && !state.is(ModBlocks.CRYSTAL_VIRUS.get())
                && !state.is(ModBlocks.CRYSTAL_HARDENED.get()) && !state.is(ModBlocks.CRYSTAL_PULSAR.get());
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!GeneralConfig.enableVirusValue) return;
        for (Direction side : Direction.values()) {
            BlockPos next = pos.relative(side);
            if (level.hasChunkAt(next) && canReplace(level.getBlockState(next))) {
                level.setBlockAndUpdate(next, state);
            }
        }
        level.setBlockAndUpdate(pos, ModBlocks.CRYSTAL_HARDENED.get().defaultBlockState());
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        if (level.isClientSide) return;
        for (Direction side : Direction.values()) {
            BlockPos next = pos.relative(side);
            if (!level.hasChunkAt(next) || canReplace(level.getBlockState(next))) return;
        }
        level.setBlockAndUpdate(pos, ModBlocks.CRYSTAL_HARDENED.get().defaultBlockState());
    }

    public static class Pulsar extends Block {
        public Pulsar(Properties properties) {
            super(properties);
        }

        @Override
        public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
            if (level.isClientSide) return;
            // Legacy hardenVirus(strength=10) uses squared distance < strength² / 2.
            for (BlockPos target : BlockPos.betweenClosed(pos.offset(-7, -7, -7), pos.offset(7, 7, 7))) {
                if (pos.distSqr(target) < 50 && level.hasChunkAt(target)
                        && level.getBlockState(target).is(ModBlocks.CRYSTAL_VIRUS.get())) {
                    level.setBlockAndUpdate(target.immutable(), ModBlocks.CRYSTAL_HARDENED.get().defaultBlockState());
                }
            }
        }
    }
}
