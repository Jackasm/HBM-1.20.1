package com.hbm.tileentity.machine;

import com.hbm.entity.ModEntities;
import com.hbm.entity.mob.EntityCyberCrab;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class TileEntityMeteorSpawner extends BlockEntity {
    private static final int SPAWN_INTERVAL = 201;
    private static final int MAX_NEARBY_CRABS = 5;
    private static final double PLAYER_RANGE = 25.0;

    private int age;

    public TileEntityMeteorSpawner(BlockPos pos, BlockState state) {
        super(ModTileEntity.METEOR_SPAWNER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileEntityMeteorSpawner spawner) {
        spawner.age = Math.min(spawner.age + 1, SPAWN_INTERVAL);
        if (spawner.age < SPAWN_INTERVAL || !level.isEmptyBlock(pos.above())) {
            return;
        }

        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1;
        double z = pos.getZ() + 0.5;
        if (level.getNearestPlayer(x, y, z, PLAYER_RANGE, false) == null) {
            return;
        }

        spawner.age = 0;
        AABB bounds = new AABB(pos.getX() - 5, pos.getY() - 2, pos.getZ() - 5,
                pos.getX() + 6, pos.getY() + 4, pos.getZ() + 6);
        if (level.getEntitiesOfClass(EntityCyberCrab.class, bounds).size() >= MAX_NEARBY_CRABS) {
            return;
        }

        EntityCyberCrab crab = level.getRandom().nextInt(5) == 0
                ? ModEntities.TESLA_CRAB.get().create(level)
                : ModEntities.CYBER_CRAB.get().create(level);
        if (crab != null) {
            crab.moveTo(x, y, z, 0, 0);
            level.addFreshEntity(crab);
        }
    }
}
