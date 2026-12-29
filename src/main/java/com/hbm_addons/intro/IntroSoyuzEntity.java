package com.hbm_addons.intro;

import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.storage.TileEntitySoyuzCapsule;
import com.hbm_addons.main.AddonRegistry;
import com.hbm_addons.config.AddonConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Летящий «Союз» стартового задания. Штатные части модели Capsule и Chute
 * рисует отдельный renderer; после посадки остаётся корпоративный блок снабжения.
 */
public final class IntroSoyuzEntity extends Entity {
    public static final double DESCENT_SPEED = 0.16D;
    private static final EntityDataAccessor<Float> LANDING_HEIGHT = SynchedEntityData.defineId(IntroSoyuzEntity.class, EntityDataSerializers.FLOAT);
    private BlockPos landing;
    private UUID delivery;
    private double lerpX, lerpY, lerpZ;
    private float lerpYaw, lerpPitch;
    private int lerpSteps;

    public IntroSoyuzEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void configure(BlockPos landing, UUID delivery) {
        this.landing = landing.immutable();
        this.delivery = delivery;
        syncDescent();
    }

    private void syncDescent() {
        if (landing != null && level() instanceof net.minecraft.server.level.ServerLevel server)
            entityData.set(LANDING_HEIGHT, (float) (IntroSoyuzController.landingHeight(server, landing) + 0.1D));
    }

    @Override
    public void tick() {
        super.tick();
        // Сохраняем полёт и deliveryId до повторного включения квестов.
        if (!AddonConfig.enableQuests) return;
        // Посадочные данные принадлежат серверу; клиенту достаточно сетевой цели движения.
        if (level().isClientSide) {
            float floor = entityData.get(LANDING_HEIGHT);
            boolean descending = !Float.isNaN(floor);
            double x = getX(), y = getY() - (descending ? DESCENT_SPEED : 0), z = getZ();
            if (lerpSteps > 0) {
                x += (lerpX - x) / lerpSteps;
                z += (lerpZ - z) / lerpSteps;
                double correction = (lerpY - y) / lerpSteps;
                // Не останавливаем и не разворачиваем спуск из-за задержанного пакета.
                y += descending ? Mth.clamp(correction, -DESCENT_SPEED / 4, DESCENT_SPEED / 4) : correction;
                setRot(getYRot() + Mth.wrapDegrees(lerpYaw - getYRot()) / lerpSteps,
                        getXRot() + (lerpPitch - getXRot()) / lerpSteps);
                if (descending) lerpY -= DESCENT_SPEED;
                lerpSteps--;
            }
            setPos(x, descending ? Math.max(floor, y) : y, z);
            return;
        }
        if (landing == null || delivery == null) {
            discard();
            return;
        }
        if (!(level() instanceof net.minecraft.server.level.ServerLevel server)) return;
        double landingY = IntroSoyuzController.landingHeight(server, landing);
        entityData.set(LANDING_HEIGHT, (float) (landingY + 0.1D));

        if (getY() > landingY + 0.15D) {
            setPos(getX(), Math.max(landingY + 0.1D, getY() - DESCENT_SPEED), getZ());
            return;
        }

        IntroSoyuzData state = IntroSoyuzData.get(server);

        // Никаких разрушений: при изменении поверхности повторим поиск с тем же deliveryId.
        if (state.phase != IntroSoyuzData.DESCENDING
                || !delivery.equals(state.delivery)
                || !IntroSoyuzController.prepareLanding(server, landing)) {
            if (state.phase == IntroSoyuzData.DESCENDING && delivery.equals(state.delivery)) {
                state.phase = IntroSoyuzData.PENDING;
                state.landing = null;
                state.fallingEntity = null;
                state.requestedAt = server.getGameTime() + 40;
                state.setDirty();
                IntroSoyuzController.syncOwner(server, state);
            }
            discard();
            return;
        }

        if (server.setBlock(landing, AddonRegistry.CORPORATE_SOYUZ.get().defaultBlockState(), 3)
                && server.getBlockEntity(landing) instanceof com.hbm_addons.supply.TileEntityCorporateSoyuzCapsule capsule) {
            if (state.cargo == null) state.cargo = com.hbm_addons.supply.SupplyCargo.create();
            capsule.bind(delivery);
            state.phase = IntroSoyuzData.LANDED;
            state.fallingEntity = null;
            state.setDirty();
            IntroSoyuzController.syncOwner(server, state);
        } else {
            state.phase = IntroSoyuzData.PENDING;
            state.landing = null;
            state.fallingEntity = null;
            state.requestedAt = server.getGameTime() + 40;
            state.setDirty();
        }
        discard();
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        // Обычный абсолютный пакет тоже сглаживаем: он приходит периодически во время спуска.
        // Большую коррекцию не растягиваем в полёт через мир.
        if (steps <= 0 || distanceToSqr(x, y, z) > 64.0D) {
            lerpSteps = 0;
            setPos(x, y, z);
            setRot(yaw, pitch);
            setOldPosAndRot();
            return;
        }
        lerpX = x; lerpY = y; lerpZ = z;
        lerpYaw = yaw; lerpPitch = pitch;
        lerpSteps = steps;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected void defineSynchedData() { entityData.define(LANDING_HEIGHT, Float.NaN); }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        if (tag.contains("introLanding")) landing = BlockPos.of(tag.getLong("introLanding"));
        if (tag.hasUUID("introDelivery")) delivery = tag.getUUID("introDelivery");
        syncDescent();
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        if (landing != null) tag.putLong("introLanding", landing.asLong());
        if (delivery != null) tag.putUUID("introDelivery", delivery);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256.0D * 256.0D;
    }
}
