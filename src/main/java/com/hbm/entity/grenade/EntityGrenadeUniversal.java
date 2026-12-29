package com.hbm.entity.grenade;

import com.hbm.entity.ModEntities;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemGrenadeUniversal;
import com.hbm.items.weapon.ItemGrenadeUniversal.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class EntityGrenadeUniversal extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Boolean> TRIPLET =
            SynchedEntityData.defineId(EntityGrenadeUniversal.class, EntityDataSerializers.BOOLEAN);
    private int timer;
    private boolean stuck;

    public EntityGrenadeUniversal(EntityType<? extends EntityGrenadeUniversal> type, Level level) {
        super(type, level);
    }

    public EntityGrenadeUniversal(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.GRENADE_UNIVERSAL.get(), owner, level);
        // ThrowableItemProjectile использует синхронизируемый стак, включая NBT сборки.
        setItem(stack.copyWithCount(1));
        Vec3 look = owner.getLookAngle();
        shoot(look.x, look.y, look.z, parts().shell().speed, 0);
    }

    @Override protected Item getDefaultItem() { return ModItems.GRENADE_UNIVERSAL.get(); }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TRIPLET, false);
    }

    Parts parts() { return ItemGrenadeUniversal.parts(getItem()); }

    @Override public void tick() {
        super.tick();
        if (isRemoved()) return;
        if (level().isClientSide) {
            if (entityData.get(TRIPLET)) level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0, 0);
            return;
        }
        timer++;
        Parts parts = parts();
        boolean due = switch (parts.fuze()) {
            case S3 -> timer >= 60;
            case S7 -> timer >= 140;
            case S15 -> timer >= 300;
            case IMPACT -> false;
            case AIRBURST -> timer >= 30 && level().clip(new ClipContext(position(), position().add(0, -10, 0),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.BLOCK;
        };
        boolean nearby = parts.extra() == Extra.PROXY_FUZE && timer >= 10 && timer % 3 == 0
                && !level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(10),
                target -> target != getOwner() && target.isAlive() && distanceToSqr(target) <= 100).isEmpty();
        if (due || nearby) detonate();
        else if (timer >= 1200) discard();
    }

    @Override protected void onHit(HitResult hit) {
        if (stuck) return;
        Parts parts = parts();
        if (parts.fuze() == Fuze.IMPACT && timer >= 10) {
            if (!level().isClientSide) {
                setPos(hit.getLocation());
                detonate();
            }
            return;
        }
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK) return;
        var face = block.getDirection();
        setPos(block.getLocation().add(face.getStepX() * 0.05, face.getStepY() * 0.05, face.getStepZ() * 0.05));
        if (parts.extra() == Extra.GLUE) {
            stuck = true;
            setNoGravity(true);
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        double bounce = -parts.shell().bounce;
        setDeltaMovement(getDeltaMovement().multiply(face.getStepX() != 0 ? bounce : 0.8,
                face.getStepY() != 0 ? bounce : 0.8, face.getStepZ() != 0 ? bounce : 0.8));
    }

    private void detonate() {
        Parts parts = parts();
        discard();
        UniversalGrenadeEffects.apply(this, parts);
        if (parts.extra() == Extra.TRIPLEX) {
            Vec3 velocity = new Vec3(0.25, 0.75, 0).yRot(random.nextFloat() * 6.2831855F);
            for (int i = 0; i < 3; i++) {
                var child = new EntityGrenadeUniversal(ModEntities.GRENADE_UNIVERSAL.get(), level());
                child.setItem(new Parts(parts.shell(), parts.filling(), Fuze.S3, null).stack());
                child.setOwner(getOwner());
                child.setPos(position());
                child.setDeltaMovement(velocity);
                child.entityData.set(TRIPLET, true);
                level().addFreshEntity(child);
                velocity = velocity.yRot(2.0943952F);
            }
        }
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Timer", timer);
        tag.putBoolean("Stuck", stuck);
        tag.putBoolean("Triplet", entityData.get(TRIPLET));
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        timer = tag.getInt("Timer");
        stuck = tag.getBoolean("Stuck");
        entityData.set(TRIPLET, tag.getBoolean("Triplet"));
    }

    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
