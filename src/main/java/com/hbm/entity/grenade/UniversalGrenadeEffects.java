package com.hbm.entity.grenade;

import com.hbm.entity.ModEntities;
import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.effect.EntityFireLingering;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.*;
import com.hbm.items.weapon.ItemGrenadeUniversal.*;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import com.hbm.items.weapon.sedna.factory.XFactoryCatapult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class UniversalGrenadeEffects {
    private UniversalGrenadeEffects() {}

    static void apply(EntityGrenadeUniversal grenade, Parts parts) {
        var level = grenade.level();
        var pos = grenade.blockPosition();
        switch (parts.filling()) {
            case POWDER -> blast(grenade, 5, new EntityProcessorCrossSmooth(1, 10).setupPiercing(5, 0), false, false);
            case HE -> blast(grenade, 7.5F, new EntityProcessorCrossSmooth(1, 25).setupPiercing(10, 0.1F), false, false);
            case DEMO -> blast(grenade, 5, new EntityProcessorCrossSmooth(1, 10), true, false);
            case INC, WP -> ignite(grenade, parts.filling() == Filling.WP);
            case CLUSTER, CLUSTER_HEAVY -> {
                blast(grenade, 7.5F, new EntityProcessorCrossSmooth(1, 15).setupPiercing(10, 0.1F), false, false);
                boolean heavy = parts.filling() == Filling.CLUSTER_HEAVY;
                int count = heavy ? 15 : parts.shell() == Shell.FRAG ? 37 : 30;
                spray(grenade, heavy ? BulletConfigRegistry.GRENADE_HEAVY_PELLET : BulletConfigRegistry.GRENADE_PELLET,
                        count, heavy ? 30 : 15, 0.5, heavy ? 1.25 : 0.75, false);
            }
            case EMP -> {
                blast(grenade, 3, new EntityProcessorCrossSmooth(1, 15).setDamageClass(BulletConfig.DamageClass.ELECTRIC), false, false);
                ExplosionNukeGeneric.empBlast(level, pos.getX(), pos.getY(), pos.getZ(), 5);
            }
            case PLASMA -> blast(grenade, 5, new EntityProcessorCrossSmooth(1, 50)
                    .setDamageClass(BulletConfig.DamageClass.OTHER), false, false);
            case LASER -> laser(grenade);
            case NUCLEAR, NUCLEAR_DEMO -> {
                boolean demolition = parts.filling() == Filling.NUCLEAR_DEMO;
                blast(grenade, 10, new EntityProcessorCrossSmooth(2, demolition ? 50 : 100)
                        .withRangeMod(1.5F), demolition, demolition);
                XFactoryCatapult.incrementRad(level, grenade.getX(), grenade.getY(), grenade.getZ(), demolition ? 1.5F : 1);
                XFactoryCatapult.spawnMush(level, grenade.position());
            }
            case SCHRAB -> {
                var explosion = EntityNukeExplosionMK3.statFacFleija((ServerLevel) level, grenade.getX(), grenade.getY(), grenade.getZ(), 20);
                if (!explosion.isRemoved()) {
                    level.addFreshEntity(explosion);
                    var cloud = new EntityCloudFleija(ModEntities.CLOUD_FLEIJA.get(), level);
                    cloud.setPos(grenade.position());
                    cloud.setScale(20);
                    level.addFreshEntity(cloud);
                }
            }
        }
        if (parts.extra() == Extra.FRAG_SLEEVE) {
            spray(grenade, BulletConfigRegistry.GRENADE_FRAGMENT, parts.shell() == Shell.FRAG ? 38 : 25,
                    10, 1, 1, true);
        }
    }

    private static void blast(EntityGrenadeUniversal grenade, float size, EntityProcessorCross processor,
                              boolean blocks, boolean fire) {
        var vnt = new ExplosionVNT(grenade.level(), grenade.getX(), grenade.getY(), grenade.getZ(), size, grenade.getOwner());
        vnt.setEntityProcessor(processor).setPlayerProcessor(new PlayerProcessorStandard())
                .setSFX(new ExplosionEffectWeapon(10, 2.5F, 1));
        if (blocks) {
            var blockProcessor = new BlockProcessorStandard();
            if (fire) blockProcessor.withBlockEffect(BlockMutatorFire.fire());
            vnt.setBlockAllocator(fire ? new BlockAllocatorStandard(64) : new BlockAllocatorStandard())
                    .setBlockProcessor(blockProcessor);
        }
        vnt.explodeWithProcessors();
    }

    private static void ignite(EntityGrenadeUniversal grenade, boolean phosphorus) {
        blast(grenade, 3, new EntityProcessorCrossSmooth(1, 10), false, false);
        var level = grenade.level();
        var fire = new EntityFireLingering(ModEntities.FIRE_LINGERING.get(), level).setArea(6, 2)
                .setDuration(phosphorus ? 600 : 200)
                .setType(phosphorus ? EntityFireLingering.TYPE_PHOSPHORUS : EntityFireLingering.TYPE_DIESEL);
        fire.setPos(grenade.position());
        level.addFreshEntity(fire);
        int radius = phosphorus ? 3 : 2;
        var start = grenade.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(start.offset(-radius, -radius, -radius), start.offset(radius, radius, radius))) {
            if (!level.isEmptyBlock(pos)) continue;
            for (Direction direction : Direction.values()) {
                var neighbor = pos.relative(direction);
                if (level.getBlockState(neighbor).isFlammable(level, neighbor, direction.getOpposite())) {
                    level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
                    break;
                }
            }
        }
    }

    private static void spray(EntityGrenadeUniversal grenade, BulletConfig config, int count, int damage,
                              double horizontal, double vertical, boolean allDirections) {
        var level = grenade.level();
        for (int i = 0; i < count; i++) {
            float yaw = level.random.nextFloat() * (float) (2 * Math.PI);
            float pitch = (allDirections ? (level.random.nextFloat() - 0.5F) * 2
                    : level.random.nextFloat() * 0.5F + 0.5F) * (float) Math.PI;
            var bullet = new EntityBulletBaseMK4(level, config, damage, 0, yaw, pitch);
            bullet.setOwner(grenade.getOwner());
            bullet.setPos(grenade.position().add(0, 0.05, 0));
            bullet.setDeltaMovement(bullet.getDeltaMovement().multiply(horizontal, vertical, horizontal));
            level.addFreshEntity(bullet);
        }
    }

    private static void laser(EntityGrenadeUniversal grenade) {
        blast(grenade, 2, new EntityProcessorCrossSmooth(0.5, 5), false, false);
        Vec3 origin = grenade.position().add(0, 0.125, 0);
        var level = grenade.level();
        LivingEntity owner = grenade.getOwner() instanceof LivingEntity living ? living : null;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, grenade.getBoundingBox().inflate(15),
                mob -> mob != owner && mob.isAlive() && mob.distanceToSqr(origin) <= 225)) {
            Vec3 delta = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(origin);
            if (delta.lengthSqr() < 1.0E-6) continue;
            var beam = new EntityBulletBeamBase(ModEntities.BULLET_BEAM.get(), level, owner, BulletConfigRegistry.GRENADE_LASER, 30);
            beam.setPos(origin);
            beam.setRotationsFromVector(delta);
            beam.performHitscanExternal(delta.length());
            level.addFreshEntity(beam);
        }
    }
}
