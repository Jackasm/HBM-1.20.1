package com.hbm.entity.item;

import com.hbm.entity.logic.*;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.WorkbenchItems;
import com.hbm.util.RefStrings;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.items.ItemStackHandler;

import java.util.HashSet;
import java.util.Set;

public class EntityDeliveryDrone extends Entity implements IChunkLoader {
    private static final EntityDataAccessor<Byte> FLAGS =
            SynchedEntityData.defineId(EntityDeliveryDrone.class, EntityDataSerializers.BYTE);
    public final ItemStackHandler cargo = new ItemStackHandler(18);
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.NONE.get(), 64000);
    private BlockPos target;
    private final Set<ChunkPos> tickets = new HashSet<>();

    public EntityDeliveryDrone(EntityType<? extends EntityDeliveryDrone> type, Level level) {
        super(type, level);
    }

    protected void defineSynchedData() {
        entityData.define(FLAGS, (byte) 0);
    }

    public void configure(boolean express, boolean loading) {
        entityData.set(FLAGS, (byte) ((express ? 1 : 0) | (loading ? 2 : 0)));
    }

    public boolean express() {
        return (entityData.get(FLAGS) & 1) != 0;
    }

    public boolean loading() {
        return (entityData.get(FLAGS) & 2) != 0;
    }

    public int appearance() {
        return entityData.get(FLAGS) >> 2;
    }

    public boolean idle() {
        return target == null;
    }

    public void dispatch(BlockPos point) {
        target = point;
        int kind = tank.getFill() > 0 ? 2 : 0;
        for (int i = 0; i < 18; i++) if (!cargo.getStackInSlot(i).isEmpty()) kind = 1;
        entityData.set(FLAGS, (byte) ((entityData.get(FLAGS) & 3) | (kind << 2)));
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putByte("Flags", entityData.get(FLAGS));
        if (target != null) tag.putLong("Target", target.asLong());
        tag.put("Items", cargo.serializeNBT());
        tank.writeToNBT(tag, "cargo");
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(FLAGS, tag.getByte("Flags"));
        target = tag.contains("Target") ? BlockPos.of(tag.getLong("Target")) : null;
        cargo.deserializeNBT(tag.getCompound("Items"));
        tank.readFromNBT(tag, "cargo");
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            for (int x : new int[] {-1, 1})
                for (int z : new int[] {-1, 1})
                    level().addParticle(
                                    net.minecraft.core.particles.ParticleTypes.SMOKE,
                                    getX() + x * 1.125,
                                    getY() + .75,
                                    getZ() + z * 1.125,
                                    0,
                                    -.1,
                                    0);
            return;
        }
        if (loading()) init((ServerLevel) level(), RefStrings.MODID);
        if (target == null) return;
        Vec3 offset = Vec3.atBottomCenterOf(target).subtract(position());
        double speed = express() ? 1.125 : .375;
        Vec3 step = offset.length() > speed ? offset.normalize().scale(speed) : offset;
        if (horizontalCollision) step = step.add(0, 1, 0);
        setDeltaMovement(step);
        move(MoverType.SELF, step);
        if (position().distanceToSqr(Vec3.atBottomCenterOf(target)) < .001) {
            target = null;
            setDeltaMovement(Vec3.ZERO);
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (!(attacker instanceof Player)) return false;
        if (!level().isClientSide && !isRemoved()) {
            var item =
                    this instanceof EntityRequestDrone
                            ? WorkbenchItems.DRONE_REQUEST
                            : express()
                                    ? (loading()
                                            ? WorkbenchItems.DRONE_PATROL_EXPRESS_CHUNKLOADING
                                            : WorkbenchItems.DRONE_PATROL_EXPRESS)
                                    : (loading()
                                            ? WorkbenchItems.DRONE_PATROL_CHUNKLOADING
                                            : WorkbenchItems.DRONE_PATROL);
            spawnAtLocation(item.get());
            for (int i = 0; i < 18; i++) spawnAtLocation(cargo.getStackInSlot(i).copy());
            discard();
        }
        return true;
    }

    public void init(ServerLevel server, String modId) {
        ChunkTicketRecovery.reconcile(server, this);
        if (loading()) loadNeighboringChunks(server, chunkPosition(), modId);
    }

    public void loadNeighboringChunks(ServerLevel server, ChunkPos center, String modId) {
        Set<ChunkPos> needed = new HashSet<>();
        for (int x = -8; x <= 8; x += 16)
            for (int z = -8; z <= 8; z += 16)
                needed.add(new ChunkPos(blockPosition().offset(x, 0, z)));
        tickets.removeIf(
                pos -> {
                    if (needed.contains(pos)) return false;
                    ForgeChunkManager.forceChunk(server, modId, this, pos.x, pos.z, false, true);
                    return true;
                });
        for (var pos : needed)
            if (!tickets.contains(pos)
                    && ForgeChunkManager.forceChunk(server, modId, this, pos.x, pos.z, true, true))
                tickets.add(pos);
    }

    public void clearChunkLoader() {
        if (level() instanceof ServerLevel server)
            for (var pos : tickets)
                ForgeChunkManager.forceChunk(
                        server, RefStrings.MODID, this, pos.x, pos.z, false, true);
        tickets.clear();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason != RemovalReason.UNLOADED_TO_CHUNK) clearChunkLoader();
        super.remove(reason);
    }
}
