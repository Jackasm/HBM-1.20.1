package com.hbm.saveddata.satellites;

import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.saveddata.SatelliteSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import org.joml.Vector3f;

public class SatellitePrecisionLaser extends Satellite {
    private static final int CHARGE_TICKS = 100;
    private static final int MAX_TARGET_RANGE = 1_000;
    private static final DustParticleOptions BEAM = new DustParticleOptions(new Vector3f(1, 0.2F, 0.05F), 2);

    private long readyAt;
    private int entityTarget = -1;

    public SatellitePrecisionLaser() {
        satIface = Interfaces.SAT_COORD;
    }

    @Override
    public String getType() {
        return "ORBITAL_TATOO_REMOVER";
    }

    @Override
    public void onCommandImpl(Level level, String... args) {
        if (!(level instanceof ServerLevel server) || args.length == 0) return;
        switch (args[0]) {
            case "canfire" -> tx = server.getGameTime() >= readyAt ? "TRUE" : "FALSE";
            case "setentitytarget" -> {
                if (args.length == 2) entityTarget = IRORInteractive.parseInt(args[1], -1, Integer.MAX_VALUE);
            }
            case "fire" -> fire(server);
            default -> { }
        }
    }

    @Override
    public void onCoordAction(Level level, Player player, int x, int y, int z) {
        if (!(level instanceof ServerLevel server)) return;
        targetX = x;
        targetZ = z;
        fireAtGround(server);
        SatelliteSavedData.getData(server).setDirty();
    }

    private void fire(ServerLevel level) {
        if (entityTarget != -1) {
            var target = level.getEntity(entityTarget);
            entityTarget = -1;
            if (target == null || !target.isAlive()) return;
            double dx = target.getX() - targetX;
            double dz = target.getZ() - targetZ;
            if (dx * dx + dz * dz <= MAX_TARGET_RANGE * MAX_TARGET_RANGE) {
                strike(level, target.getX(), target.getY(), target.getZ());
                return;
            }
        }
        fireAtGround(level);
    }

    private void fireAtGround(ServerLevel level) {
        if (level.getGameTime() < readyAt) return;
        BlockPos column = new BlockPos(targetX, level.getMinBuildHeight(), targetZ);
        if (!level.hasChunkAt(column) || !level.getWorldBorder().isWithinBounds(column)) return;
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, targetX, targetZ);
        strike(level, targetX + 0.5, y, targetZ + 0.5);
    }

    private void strike(ServerLevel level, double x, double y, double z) {
        if (level.getGameTime() < readyAt) return;
        readyAt = level.getGameTime() + CHARGE_TICKS;
        SatelliteSavedData.getData(level).setDirty();

        new ExplosionVNT(level, x, y, z, 5F)
                .setBlockAllocator(new BlockAllocatorStandard())
                .setBlockProcessor(new BlockProcessorStandard())
                .setEntityProcessor(new EntityProcessorCrossSmooth(1, 1_000F)
                        .setupPiercing(50F, 0.5F).setDamageClass(BulletConfig.DamageClass.LASER))
                .setPlayerProcessor(new PlayerProcessorStandard())
                .setSFX(new ExplosionEffectWeapon(15, 3.5F, 1.25F))
                .explodeWithProcessors();
        for (int height = 0; height <= 64 && y + height < level.getMaxBuildHeight(); height++) {
            level.sendParticles(BEAM, x, y + height, z, 1, 0, 0, 0, 0);
        }
    }

    @Override
    public void writeToNBT(CompoundTag tag) {
        super.writeToNBT(tag);
        tag.putLong("readyAt", readyAt);
    }

    @Override
    public void readFromNBT(CompoundTag tag) {
        super.readFromNBT(tag);
        readyAt = tag.getLong("readyAt");
        entityTarget = -1;
    }
}
