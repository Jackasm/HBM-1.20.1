package com.hbm.entity.projectile;

import com.hbm.items.ModAmmoItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class EntityTurretOrdnance extends ThrowableItemProjectile {
    public static final float GRAVITY = 9.81F * 0.05F;
    private Vec3 destination;
    private java.util.UUID targetId;
    private double splitHeight = Double.NaN;
    private ChunkPos flightChunk;

    public EntityTurretOrdnance(EntityType<? extends EntityTurretOrdnance> type, Level level) {
        super(type, level);
    }

    public void configure(Vec3 destination) {
        this.destination = destination;
        setNoGravity(destination != null);
    }

    public void armCluster(double targetHeight) {
        splitHeight = targetHeight + 300D;
    }

    public void follow(net.minecraft.world.entity.Entity target) {
        targetId = target.getUUID();
    }

    @Override protected Item getDefaultItem() { return ModAmmoItems.AMMO_ARTY_STANDARD.get(); }
    @Override protected float getGravity() { return GRAVITY; }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel server) {
            if (tickCount >= 1200) {
                discard();
                return;
            }
            if (getDeltaMovement().y <= 0 && getY() <= splitHeight && TurretPayload.from(getItem()).split(this)) {
                discard();
                return;
            }
            if (destination != null) {
                if (targetId != null && server.getEntity(targetId) instanceof net.minecraft.world.entity.LivingEntity target && target.isAlive()) {
                    destination = target.position().add(0, target.getBbHeight() * 0.5, 0);
                }
                Vec3 delta = destination.subtract(position());
                if (delta.lengthSqr() <= 4) {
                    detonate(destination);
                    return;
                }
                double climb = Math.min(64D, delta.horizontalDistance() * 0.22D);
                Vec3 course = delta.add(0, climb, 0).normalize().scale(Math.min(6, delta.length()));
                setDeltaMovement(tickCount < 14 ? getDeltaMovement().normalize().scale(2.5) : course);
            } else {
                // Cancel vanilla throwable drag to match the ballistic solver.
                setDeltaMovement(getDeltaMovement().scale(1D / 0.99D));
            }
            var next = new ChunkPos(BlockPos.containing(position().add(getDeltaMovement())));
            if (!next.equals(flightChunk)) {
                releaseTicket();
                flightChunk = next;
                server.getChunkSource().addRegionTicket(TicketType.POST_TELEPORT, next, 2, getId());
                server.getChunk(next.x, next.z);
            }
        }
        super.tick();
    }

    @Override protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide) detonate(result.getLocation());
    }

    private void detonate(Vec3 pos) {
        TurretPayload.from(getItem()).detonate(this, pos);
        discard();
    }

    @Override public void remove(RemovalReason reason) {
        releaseTicket();
        super.remove(reason);
    }

    private void releaseTicket() {
        if (flightChunk != null && level() instanceof ServerLevel server) {
            server.getChunkSource().removeRegionTicket(TicketType.POST_TELEPORT, flightChunk, 2, getId());
            flightChunk = null;
        }
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (targetId != null) tag.putUUID("TargetEntity", targetId);
        if (Double.isFinite(splitHeight)) tag.putDouble("SplitHeight", splitHeight);
        if (destination != null) {
            tag.putDouble("TargetX", destination.x);
            tag.putDouble("TargetY", destination.y);
            tag.putDouble("TargetZ", destination.z);
        }
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        Vec3 target = tag.contains("TargetX") ? new Vec3(tag.getDouble("TargetX"), tag.getDouble("TargetY"), tag.getDouble("TargetZ")) : null;
        configure(target);
        splitHeight = tag.contains("SplitHeight") ? tag.getDouble("SplitHeight") : Double.NaN;
        targetId = tag.hasUUID("TargetEntity") ? tag.getUUID("TargetEntity") : null;
    }

    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
