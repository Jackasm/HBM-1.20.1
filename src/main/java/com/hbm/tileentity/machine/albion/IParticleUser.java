package com.hbm.tileentity.machine.albion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

public interface IParticleUser {
    boolean canParticleEnter(PAParticle particle, Direction direction, BlockPos entry);
    void onEnter(PAParticle particle, Direction direction);
    @Nullable BlockPos getExitPos(PAParticle particle);
}
