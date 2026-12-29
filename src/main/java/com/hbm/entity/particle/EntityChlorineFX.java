package com.hbm.entity.particle;

import com.hbm.explosion.ExplosionChaos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class EntityChlorineFX extends EntityCloudFX {
    public EntityChlorineFX(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override protected int cloudLifetime() {
        return 700 + random.nextInt(101);
    }

    @Override protected void applyCloudEffect(BlockPos pos) {
        ExplosionChaos.poison(level(), pos.getX(), pos.getY(), pos.getZ(), 2);
    }
}
