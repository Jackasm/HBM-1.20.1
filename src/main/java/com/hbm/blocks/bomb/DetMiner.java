package com.hbm.blocks.bomb;

import com.hbm.entity.item.EntityTNTPrimedBase;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.interfaces.IBomb;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public final class DetMiner extends RotatedPillarBlock implements IBomb, IFuckingExplode {
    public DetMiner() {
        super(Properties.of().strength(0.1F, 0).sound(SoundType.METAL).noLootTable());
    }

    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (!level.isClientSide && level.hasNeighborSignal(pos)) explode(level, pos);
    }

    @Override public BombReturnCode explode(Level level, BlockPos pos) {
        if (level.isClientSide) return BombReturnCode.UNDEFINED;
        if (!level.getBlockState(pos).is(this) || !level.removeBlock(pos, false)) return BombReturnCode.ERROR_NO_BOMB;
        explodeEntity(level, pos, null);
        return BombReturnCode.DETONATED;
    }

    @Override public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (level.isClientSide) return;
        // Defer chain reactions to the entity tick, after the triggering blast finishes.
        var center = pos.getCenter();
        var primed = new EntityTNTPrimedBase(level, center.x, center.y, center.z, explosion.getIndirectSourceEntity(), this);
        primed.fuse = 0;
        level.addFreshEntity(primed);
    }

    @Override public void explodeEntity(Level level, BlockPos pos, LivingEntity owner) {
        if (level.isClientSide) return;
        var center = pos.getCenter();
        new ExplosionVNT(level, center.x, center.y, center.z, 4F)
                .makeStandard()
                .addAllAttrib(ExplosionVNT.ExAttrib.ALLDROP, ExplosionVNT.ExAttrib.NOHURT, ExplosionVNT.ExAttrib.NOPARTICLE)
                .explodeWithProcessors();
        ExplosionLarge.spawnParticles(level, center.x, center.y, center.z, 30);
    }
}
