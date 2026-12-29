package com.hbm.entity.mob;

import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityTesla;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class EntityTeslaCrab extends EntityCyberCrab {
    private static final EntityDataAccessor<CompoundTag> ARC_TARGETS =
            SynchedEntityData.defineId(EntityTeslaCrab.class, EntityDataSerializers.COMPOUND_TAG);

    public EntityTeslaCrab(EntityType<? extends EntityCyberCrab> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ARC_TARGETS, new CompoundTag());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityCyberCrab.createAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide) {
            ListTag hits = new ListTag();
            for (double[] target : TileEntityTesla.zap(level(), getX(), getY() + 1, getZ(), 3, this)) {
                CompoundTag point = new CompoundTag();
                point.putDouble("x", target[0]);
                point.putDouble("y", target[1]);
                point.putDouble("z", target[2]);
                hits.add(point);
            }
            CompoundTag update = new CompoundTag();
            update.put("targets", hits);
            entityData.set(ARC_TARGETS, update);
        }

        super.tick();
    }

    public List<Vec3> getArcTargets() {
        ListTag hits = entityData.get(ARC_TARGETS).getList("targets", Tag.TAG_COMPOUND);
        List<Vec3> targets = new ArrayList<>(hits.size());
        for (int i = 0; i < hits.size(); i++) {
            CompoundTag point = hits.getCompound(i);
            targets.add(new Vec3(point.getDouble("x"), point.getDouble("y"), point.getDouble("z")));
        }
        return targets;
    }

    @Override
    protected void dropCustomDeathLoot(@NotNull DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);

        // Редкий дроп
        if (this.random.nextInt(100) == 0) {
            this.spawnAtLocation(new ItemStack(ModItems.COIL_COPPER.get()));
        }
    }

    @Override
    protected void dropEquipment() {
        // Можно добавить дополнительный дроп
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        // Загрузка данных при необходимости
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        // Сохранение данных при необходимости
    }
}
