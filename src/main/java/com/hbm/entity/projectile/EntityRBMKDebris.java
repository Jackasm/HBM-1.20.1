package com.hbm.entity.projectile;

import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.potion.HbmPotion;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class EntityRBMKDebris extends Entity implements ItemSupplier {
    private static final EntityDataAccessor<Integer> TYPE =
            SynchedEntityData.defineId(EntityRBMKDebris.class, EntityDataSerializers.INT);

    public EntityRBMKDebris(EntityType<? extends EntityRBMKDebris> type, Level level) {
        super(type, level);
    }

    public enum Fragment {
        BEAM(3600), CASING(3600), FUEL(12000), ROD(1200), GRAPHITE(18000), LID(600), GLASS_LID(600);

        private final int lifetime;

        Fragment(int lifetime) {
            this.lifetime = lifetime;
        }
    }

    public void setFragment(Fragment fragment) {
        entityData.set(TYPE, fragment.ordinal());
    }

    public Fragment fragment() {
        return Fragment.values()[entityData.get(TYPE)];
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(switch (fragment()) {
            case FUEL -> ModItems.DEBRIS_FUEL.get();
            case GRAPHITE -> ModItems.DEBRIS_GRAPHITE.get();
            case LID -> ModItems.RBMK_LID.get();
            case GLASS_LID -> ModItems.RBMK_LID_GLASS.get();
            default -> ModItems.DEBRIS_METAL.get();
        });
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        Fragment fragment = fragment();
        if (tickCount > fragment.lifetime + getId() % 50
                && !level().getGameRules().getBoolean(MainRegistry.RBMK_PERMANENT_SCRAP)) {
            discard();
            return;
        }

        Vec3 motion = getDeltaMovement().add(0, -0.04, 0);
        if ((fragment == Fragment.LID || fragment == Fragment.GLASS_LID) && motion.y > 0) {
            BlockHitResult hit = level().clip(new ClipContext(position(), position().add(motion.scale(2)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() == HitResult.Type.BLOCK) {
                breakThrough(hit.getBlockPos());
                discard();
                return;
            }
        }
        setDeltaMovement(motion);
        move(MoverType.SELF, motion);
        setDeltaMovement(onGround() ? motion.multiply(0.85, -0.5, 0.85) : getDeltaMovement());
        if (tickCount % 10 == 0 && (fragment == Fragment.FUEL || fragment == Fragment.GRAPHITE)) {
            int strength = fragment == Fragment.FUEL ? 9 : 4;
            for (LivingEntity nearby : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2.5))) {
                nearby.addEffect(new MobEffectInstance(HbmPotion.RADIATION.get(), 1200, strength));
            }
        }
    }

    private void breakThrough(BlockPos hit) {
        for (BlockPos pos : BlockPos.betweenClosed(hit.offset(-1, -1, -1), hit.offset(1, 1, 1))) {
            if (!level().hasChunkAt(pos)) continue;
            int distance = pos.distManhattan(hit);
            if ((distance <= 1 || random.nextInt(distance) == 0)
                    && level().getBlockState(pos).getDestroySpeed(level(), pos) >= 0) {
                level().destroyBlock(pos, false, this);
            }
        }
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!level().isClientSide && player.getInventory().add(getItem())) discard();
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(TYPE, Fragment.BEAM.ordinal());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        int type = tag.getInt("DebrisType");
        if (type >= 0 && type < Fragment.values().length) setFragment(Fragment.values()[type]);
        tickCount = Math.max(0, tag.getInt("Age"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("DebrisType", entityData.get(TYPE));
        tag.putInt("Age", tickCount);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
