package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Сравнение установки ядер разных машин при добавленном новом блоке. */
public class PlaceProbeTestRunner extends TestRunner {

    private static final BlockPos[] POSITIONS = {
            new BlockPos(8, 240, 8),
            new BlockPos(40, 240, 8),
            new BlockPos(72, 240, 8),
            new BlockPos(104, 240, 8),
    };

    public PlaceProbeTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        Block[] blocks = {
                ModBlocks.MACHINE_PUMPJACK.get(),
                ModBlocks.MACHINE_REFINERY.get(),
                ModBlocks.MACHINE_CATALYTIC_CRACKER.get(),
                ModBlocks.MACHINE_VACUUM_DISTILL.get(),
        };
        String[] names = {"pumpjack", "refinery", "cracker", "vacuum"};

        for (int i = 0; i < blocks.length; i++) {
            for (int flags = 1; flags <= 3; flags++) {
                BlockPos pos = POSITIONS[i];
                BlockState state = blocks[i].defaultBlockState()
                        .setValue(BlockDummyable.DUMMY_STATE, 2)
                        .setValue(BlockDummyable.FACING, Direction.NORTH);
                level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                boolean ok = level.setBlock(pos, state, flags);
                info(names[i] + "_f" + flags, ok + " -> " + level.getBlockState(pos));
                level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
        }
        finish(true);
        return true;
    }
}