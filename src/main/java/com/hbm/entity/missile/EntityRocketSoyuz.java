package com.hbm.entity.missile;

import com.hbm.entity.ModEntities;
import com.hbm.items.ModItems;
import com.hbm.saveddata.satellites.Satellite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.network.NetworkHooks;

public class EntityRocketSoyuz extends Entity {
    public static final int ORBIT_ALTITUDE = 600;
    private static final double ACCELERATION_STEP = 0.00025;
    private static final double MAX_SPEED = 2;

    private ItemStack payload = ItemStack.EMPTY;
    private BlockPos launchPos;
    private int frequency;
    private double acceleration;

    public EntityRocketSoyuz(EntityType<? extends EntityRocketSoyuz> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** Создаёт полёт. Площадка списывает груз только после успешного добавления сущности. */
    public static boolean launch(ServerLevel level, BlockPos pos, ItemStack cargo, int frequency) {
        return launch(level, pos, cargo, frequency, ItemStack.EMPTY);
    }

    public static boolean launch(ServerLevel level, BlockPos pos, ItemStack cargo, int frequency, ItemStack orbitalModule) {
        if (frequency < 0 || !acceptsCargo(cargo)
                || (requiresOrbitalModule(cargo) && !orbitalModule.is(ModItems.MISSILE_SOYUZ_LANDER.get()))) return false;
        return launchFlight(level, pos, cargo, frequency, new EntityRocketSoyuz(ModEntities.SOYUZ_ROCKET.get(), level));
    }

    protected static boolean launchFlight(ServerLevel level, BlockPos pos, ItemStack cargo, int frequency, EntityRocketSoyuz rocket) {
        rocket.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        rocket.launchPos = pos.immutable();
        rocket.payload = cargo.copyWithCount(1);
        rocket.frequency = frequency;
        return level.addFreshEntity(rocket);
    }

    public static boolean requiresOrbitalModule(ItemStack cargo) {
        return cargo.is(ModItems.SAT_GERALD.get()) || cargo.is(ModItems.SAT_LUNAR_MINER.get());
    }

    public static boolean acceptsCargo(ItemStack cargo) {
        return !cargo.isEmpty() && (Satellite.getIDFromItem(cargo.getItem()) >= 0
                || cargo.is(ModItems.SAT_SCIENCE_SENSOR.get()) || cargo.is(ModItems.SAT_SCIENCE_ASSEMBLER.get())
                || cargo.is(ModItems.ORBITAL_CRYSTAL_CIRCUIT.get()) || cargo.is(ModItems.SAT_ASAT_AMMO.get()));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            spawnExhaust();
            return;
        }
        if (!(level() instanceof ServerLevel server)) return;
        if (payload.isEmpty() || launchPos == null) {
            discard();
            return;
        }
        double speed = getDeltaMovement().y;
        if (speed < MAX_SPEED) {
            acceleration += ACCELERATION_STEP;
            speed = Math.min(MAX_SPEED, speed + acceleration);
        }
        setDeltaMovement(0, speed, 0);
        setPos(getX(), getY() + speed, getZ());
        if (getY() <= ORBIT_ALTITUDE) return;

        if (!Satellite.deliverPayload(server, payload, frequency, getX(), getY(), getZ())) {
            Block.popResource(server, launchPos, payload);
        }
        payload = ItemStack.EMPTY;
        discard();
    }

    protected void spawnExhaust() {
        for (double offset : new double[] {-2.75, 0, 2.75}) {
            level().addParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
                    getX() + offset, getY(), getZ(), 0, -0.3, 0);
            if (offset != 0) level().addParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
                    getX(), getY(), getZ() + offset, 0, -0.3, 0);
        }
    }

    @Override
    protected void defineSynchedData() { }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("payload", payload.save(new CompoundTag()));
        if (launchPos != null) tag.putLong("launchPos", launchPos.asLong());
        tag.putInt("frequency", frequency);
        tag.putDouble("acceleration", acceleration);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        payload = ItemStack.of(tag.getCompound("payload"));
        launchPos = tag.contains("launchPos") ? BlockPos.of(tag.getLong("launchPos")) : null;
        frequency = tag.getInt("frequency");
        acceleration = tag.getDouble("acceleration");
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
