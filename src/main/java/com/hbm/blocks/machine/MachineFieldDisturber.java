package com.hbm.blocks.machine;

import com.hbm.entity.logic.EntityNukeExplosionMK3;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Поддерживает существующее поле AT, не создавая новую систему взрывов. */
public final class MachineFieldDisturber extends Block {
    public MachineFieldDisturber(Properties properties) { super(properties); }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (!level.isClientSide) level.scheduleTick(pos, this, 10);
    }
    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        EntityNukeExplosionMK3.at.put(new EntityNukeExplosionMK3.ATEntry(level.dimension(), pos.getX(), pos.getY(), pos.getZ()), level.getGameTime() + 100);
        level.scheduleTick(pos, this, 10);
    }
}
