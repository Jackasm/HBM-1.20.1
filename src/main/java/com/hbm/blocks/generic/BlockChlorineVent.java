package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.ModEntities;
import com.hbm.entity.particle.EntityChlorineFX;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockChlorineVent extends Block {
    private final boolean seal;

    public BlockChlorineVent(boolean seal) {
        super(properties(seal));
        this.seal = seal;
    }

    private static Properties properties(boolean seal) {
        Properties properties = Properties.of().strength(5, 10).sound(SoundType.METAL).requiresCorrectToolForDrops();
        return seal ? properties : properties.noLootTable();
    }

    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) {
        if (!level.isClientSide && level.hasNeighborSignal(pos)) level.scheduleTick(pos, this, 1);
    }

    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (!level.isClientSide && level.hasNeighborSignal(pos)) level.scheduleTick(pos, this, 1);
    }

    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.hasNeighborSignal(pos)) return;
        if (seal) spread(level, pos, random);
        else emit(level, pos, random);
        level.scheduleTick(pos, this, 1);
    }

    private static void emit(ServerLevel level, BlockPos pos, RandomSource random) {
        double x = random.nextGaussian() * 1.5;
        double y = random.nextGaussian() * 1.5;
        double z = random.nextGaussian() * 1.5;
        BlockPos target = pos.offset((int) x, (int) y, (int) z);
        if (!level.isInWorldBounds(target) || !level.hasChunkAt(target)
                || level.getBlockState(target).isSolidRender(level, target)) return;
        var cloud = new EntityChlorineFX(ModEntities.CHLORINE_FX.get(), level);
        cloud.setPos(target.getX(), target.getY(), target.getZ());
        cloud.setDeltaMovement(x / 2, y / 2, z / 2);
        level.addFreshEntity(cloud);
    }

    private void spread(ServerLevel level, BlockPos pos, RandomSource random) {
        var gas = ModBlocks.CHLORINE_GAS.get();
        for (int step = 0; step < 50; step++) {
            pos = pos.relative(Direction.getRandom(random));
            if (!level.isInWorldBounds(pos) || !level.hasChunkAt(pos)) return;
            var state = level.getBlockState(pos);
            if (state.is(gas) || state.is(this)) continue;
            if (!state.canBeReplaced() || !level.setBlockAndUpdate(pos, gas.defaultBlockState())) return;
        }
    }
}
