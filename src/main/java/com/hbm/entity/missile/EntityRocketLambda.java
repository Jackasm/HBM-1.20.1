package com.hbm.entity.missile;

import com.hbm.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class EntityRocketLambda extends EntityRocketSoyuz {
    public EntityRocketLambda(EntityType<? extends EntityRocketLambda> type, Level level) {
        super(type, level);
    }

    public static boolean acceptsCargo(ItemStack cargo) {
        return EntityRocketSoyuz.acceptsCargo(cargo) && !requiresOrbitalModule(cargo);
    }

    public static boolean launch(ServerLevel level, BlockPos pos, ItemStack cargo, int frequency) {
        if (frequency < 0 || !acceptsCargo(cargo)) return false;
        return launchFlight(level, pos, cargo, frequency, new EntityRocketLambda(ModEntities.LAMBDA_ROCKET.get(), level));
    }

    @Override protected void spawnExhaust() {
        level().addParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, getX(), getY() + 1, getZ(), 0, -0.3, 0);
    }
}
