package com.hbm.entity.item;

import com.hbm.entity.ModEntities;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.client.AuxParticlePacketNT;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class EntityFireworks extends Entity {
    private int color, letter, flight;

    public EntityFireworks(EntityType<? extends EntityFireworks> type, Level level) {
        super(type, level);
    }

    public EntityFireworks(Level level, double x, double y, double z, int color, int letter) {
        this(ModEntities.FIREWORKS.get(), level);
        setPos(x, y, z);
        this.color = color;
        this.letter = letter;
    }

    @Override protected void defineSynchedData() {}

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, -0.3, 0);
            level().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, -0.2, 0);
            return;
        }
        move(MoverType.SELF, new Vec3(0, 3, 0));
        if (++flight <= 30) return;
        playSound(SoundEvents.FIREWORK_ROCKET_BLAST, 20, 1 + random.nextFloat() * 0.2F);
        var data = new CompoundTag();
        data.putString("type", "fireworks");
        data.putInt("color", color);
        data.putInt("char", letter);
        PacketDispatcher.sendToAllAround(new AuxParticlePacketNT(data, getX(), getY(), getZ()), level(), blockPosition(), 300);
        discard();
    }

    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("char", letter);
        tag.putInt("color", color);
        tag.putInt("ticksExisted", flight);
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        letter = tag.getInt("char");
        color = tag.getInt("color");
        flight = tag.getInt("ticksExisted");
    }
}
