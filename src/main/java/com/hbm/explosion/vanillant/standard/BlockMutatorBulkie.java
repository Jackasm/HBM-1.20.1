package com.hbm.explosion.vanillant.standard;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.IBlockMutator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BlockMutatorBulkie implements IBlockMutator {

    protected BlockState targetState;
    private final boolean craterRimOnly;

    public BlockMutatorBulkie(BlockState state) {
        this(state, false);
    }

    private BlockMutatorBulkie(BlockState state, boolean craterRimOnly) {
        this.targetState = state;
        this.craterRimOnly = craterRimOnly;
    }

    public static BlockMutatorBulkie atCraterRim(BlockState state) {
        return new BlockMutatorBulkie(state, true);
    }

    public BlockMutatorBulkie(Block block) {
        this(block.defaultBlockState());
    }

    public BlockMutatorBulkie(Block block, int meta) {
        this(block.defaultBlockState());
    }

    @Override
    public void mutatePre(ExplosionVNT explosion, Block block, int meta, BlockPos pos) {
        // Не используем pre
    }

    @Override
    public void mutatePre(ExplosionVNT explosion, BlockState state, BlockPos pos) {
        if (!craterRimOnly || !state.isSolidRender(explosion.world, pos)) return;
        double rim = Math.max(0, explosion.size - 0.5);
        if (Vec3.atCenterOf(pos).distanceToSqr(explosion.posX, explosion.posY, explosion.posZ) >= rim * rim) {
            explosion.world.setBlock(pos, targetState, Block.UPDATE_ALL);
        }
    }

    @Override
    public void mutatePost(ExplosionVNT explosion, BlockPos pos) {
        // Проверяем, что блок был разрушен (теперь воздух)
        if (!craterRimOnly && explosion.world.getBlockState(pos).isAir()) {
            explosion.world.setBlock(pos, targetState, 3);
        }
    }
}