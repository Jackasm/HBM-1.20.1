package com.hbm.blocks.bomb;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectTiny;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.interfaces.IBomb;
import com.hbm.particle.helper.ExplosionCreator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public final class BombFlameWar extends Block implements IBomb {
    public BombFlameWar() {
        super(Properties.of().strength(5, 200).sound(SoundType.METAL).requiresCorrectToolForDrops());
    }

    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (!level.isClientSide && level.hasNeighborSignal(pos)) explode(level, pos);
    }

    @Override public BombReturnCode explode(Level level, BlockPos pos) {
        if (level.isClientSide) return BombReturnCode.UNDEFINED;
        if (!level.getBlockState(pos).is(this) || !level.removeBlock(pos, false)) return BombReturnCode.ERROR_NO_BOMB;

        // Only the central blast processes terrain.
        var random = level.getRandom();
        for (int i = 0; i < 150; i++) {
            var point = pos.offset(random.nextInt(51) - 25, random.nextInt(11) - 5, random.nextInt(51) - 25);
            new ExplosionVNT(level, point.getX(), point.getY(), point.getZ(), 4F)
                    .setEntityProcessor(new EntityProcessorCrossSmooth(1, 25))
                    .setPlayerProcessor(new PlayerProcessorStandard())
                    .setSFX(new ExplosionEffectTiny())
                    .explodeWithProcessors();
        }
        var center = pos.getCenter();
        new ExplosionVNT(level, center.x, center.y, center.z, 15F)
                .setBlockAllocator(new BlockAllocatorStandard(32))
                .setBlockProcessor(new BlockProcessorStandard().setNoDrop())
                .setEntityProcessor(new EntityProcessorCrossSmooth(2, 200))
                .setPlayerProcessor(new PlayerProcessorStandard())
                .explodeWithProcessors();
        ExplosionCreator.composeEffectSmall(level, center.x, center.y, center.z);
        return BombReturnCode.DETONATED;
    }
}
