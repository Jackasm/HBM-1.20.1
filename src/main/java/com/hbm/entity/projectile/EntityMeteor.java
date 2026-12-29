package com.hbm.entity.projectile;

import com.hbm.config.WorldConfig;
import com.hbm.datagen.worldgen.feature.MeteorCrater;
import com.hbm.datagen.worldgen.feature.MeteoriteFeature;
import com.hbm.entity.ModEntities;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.main.MainRegistry;

import com.hbm.sound.AudioWrapper;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

public class EntityMeteor extends Entity {

    private static final float FLIGHT_SOUND_RANGE = 200F;
    private static final double FLIGHT_SOUND_START_DISTANCE_SQUARED = 210.0 * 210.0;
    private AudioWrapper flightAudio;

    public boolean safe = false;

    public EntityMeteor(EntityType<? extends EntityMeteor> type, Level world) {
        super(type, world);
        this.setInvulnerable(true);
        // ModEntities.METEOR already declares sized(4F, 4F). Inflating the
        // collision AABB by 4 on EVERY face turned it into a 12x12 box and
        // caused remote canopy collisions. Keep the original 1.7.10 size.
    }

    public EntityMeteor(Level world) {
        this(ModEntities.METEOR.get(), world);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide && !WorldConfig.ENABLE_METEOR_STIKES) {
            this.discard();
            return;
        }

        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();

        this.setDeltaMovement(this.getDeltaMovement().add(0, -0.03, 0));
        if (this.getDeltaMovement().y < -2.5) {
            this.setDeltaMovement(this.getDeltaMovement().x, -2.5, this.getDeltaMovement().z);
        }

        this.move(MoverType.SELF, this.getDeltaMovement());

        if (!this.level().isClientSide && this.onGround() && this.getY() < 260) {
            // A 4x4 meteor can collide with an outer leaf before reaching the
            // terrain under its centre. A grounded flag alone is NOT a ground
            // impact. Trace a bounded column once on collision, not per tick.
            int x = (int) Math.floor(this.getX() - 0.5);
            int z = (int) Math.floor(this.getZ() - 0.5);
            int contactY = (int) Math.floor(this.getY() - 0.01);
            int groundY = MeteorCrater.groundBelow(this.level(), x, contactY, z);
            if (groundY == Integer.MIN_VALUE) {
                // Dense wooden structures: penetrate at most seven layers,
                // then resume ordinary gravity rather than explode in leaves.
                if (!safe && MeteorCrater.clearWoodCorridor(this.level(), x, contactY,
                        contactY - MeteorCrater.MAX_WOOD_DEPTH, z) > 0) {
                    this.setPos(this.getX(), Math.max(this.level().getMinBuildHeight() + 2,
                            this.getY() - MeteorCrater.MAX_WOOD_DEPTH), this.getZ());
                }
                return;
            }

            if (!safe) {
                MeteorCrater.clearWoodCorridor(this.level(), x, contactY, groundY, z);
            }
            // Impact height is the actual terrain, not the canopy contact.
            this.setPos(this.getX(), groundY + 1.0, this.getZ());

            // Excavation is performed before the existing TNT blast:
            // otherwise TNT may leave only air in the three-deep bowl and
            // the material-dependent crater/debris stage becomes a no-op.
            // The original explosion still applies its own block damage.
            if (!safe) {
                MeteorCrater.carve(this.level(), this.random, x, groundY, z);
            }
            boolean explosive = !safe;
            // Preserve the original TNT interaction, blast power and damage.
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 5.0F + this.random.nextFloat(),
                    explosive ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);

            if (WorldConfig.ENABLE_METEOR_TAILS) {
                ExplosionLarge.spawnParticles(this.level(), this.getX(), this.getY() + 5, this.getZ(), 75);
                ExplosionLarge.spawnParticles(this.level(), this.getX() + 5, this.getY(), this.getZ(), 75);
                ExplosionLarge.spawnParticles(this.level(), this.getX() - 5, this.getY(), this.getZ(), 75);
                ExplosionLarge.spawnParticles(this.level(), this.getX(), this.getY(), this.getZ() + 5, 75);
                ExplosionLarge.spawnParticles(this.level(), this.getX(), this.getY(), this.getZ() - 5, 75);
            }

            // Store meteor material inside the crater; keep its existing
            // special/ore generation and explosion settings unchanged.
            MeteoriteFeature.generate(this.level(), this.random,
                    x, groundY - 3, z, safe, true, true);

            if (!safe) {
                MeteorCrater.finishRim(this.level(), x, groundY, z, false);
            }
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,
                    net.minecraft.sounds.SoundSource.HOSTILE, 10000.0F, 0.5F + this.random.nextFloat() * 0.1F);

            this.discard();
        }

        if (this.level().isClientSide) tickFlightSound();

        if (WorldConfig.ENABLE_METEOR_TAILS && this.level().isClientSide) {
            CompoundTag data = new CompoundTag();
            data.putString("type", "exhaust");
            data.putString("mode", "meteor");
            data.putInt("count", 10);
            data.putDouble("width", 1);
            data.putDouble("posX", this.getX() - this.getDeltaMovement().x);
            data.putDouble("posY", this.getY() - this.getDeltaMovement().y);
            data.putDouble("posZ", this.getZ() - this.getDeltaMovement().z);
            MainRegistry.proxy.effectNT(data);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        stopFlightSound();
        super.remove(reason);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onClientRemoval() {
        stopFlightSound();
        super.onClientRemoval();
    }

    private void stopFlightSound() {
        if (flightAudio != null) {
            flightAudio.stopSound();
            flightAudio = null;
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void tickFlightSound() {
        var player = Minecraft.getInstance().player;
        if (player == null || player.distanceToSqr(this) >= FLIGHT_SOUND_START_DISTANCE_SQUARED) return;

        float x = (float) getX();
        float y = (float) (getY() + getBbHeight() / 2);
        float z = (float) getZ();
        if (flightAudio == null) {
            flightAudio = SoundHelper.createLoopedSound(ModSounds.METEORITE_FALLING_LOOP.get(), x, y, z,
                    1F, FLIGHT_SOUND_RANGE, 0.9F + random.nextFloat() * 0.2F, 10);
            flightAudio.startSound();
        } else {
            flightAudio.updatePosition(x, y, z);
            flightAudio.keepAlive();
        }
    }

    @Override
    protected void defineSynchedData() {
        // Нет данных для синхронизации
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.safe = nbt.getBoolean("safe");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putBoolean("safe", safe);
    }

    @Override
    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}