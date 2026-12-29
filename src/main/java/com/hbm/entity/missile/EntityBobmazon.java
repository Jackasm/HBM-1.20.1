package com.hbm.entity.missile;

import com.hbm.entity.ModEntities;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.main.MainRegistry;
import com.hbm.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

public class EntityBobmazon extends Entity {

    public ItemStack payload;

    public EntityBobmazon(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public EntityBobmazon(Level level) {
        this(ModEntities.BOBMAZON.get(), level);
    }

    @Override
    protected void defineSynchedData() {
        // Нет изменяемых синхронизируемых параметров.
    }

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(0, -0.5, 0);

        for (int i = 0; i < 4; i++) {
            // Проверяем центр нижней части ракеты, не соседний блок.
            BlockPos pos = BlockPos.containing(getX(), getY(), getZ());
            BlockState blockState = level().getBlockState(pos);

            // Приземление: любой не-воздух (включая жидкости)
            if ((!blockState.isAir() || getY() <= level().getMinBuildHeight()) && !level().isClientSide) {
                ExplosionLarge.spawnParticles(level(), this.getX(), this.getY() + 1, this.getZ(), 50);

                // Звук из мода
                level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        ModSounds.OLD_EXPLOSION.get(),
                        SoundSource.PLAYERS, 10.0F, 0.5F + this.random.nextFloat() * 0.1F);

                if (payload != null && !payload.isEmpty()) {
                    ItemEntity pack = new ItemEntity(level(), this.getX(), Math.max(this.getY() + 2, level().getMinBuildHeight() + 2), this.getZ(), payload);
                    pack.setDeltaMovement(0, 0, 0);
                    level().addFreshEntity(pack);
                }

                this.discard();
                return;
            }

            this.setPos(this.getX() + this.getDeltaMovement().x,
                    this.getY() + this.getDeltaMovement().y,
                    this.getZ() + this.getDeltaMovement().z);
        }

        if (level().isClientSide) {
            CompoundTag data = new CompoundTag();
            data.putString("type", "exhaust");
            data.putString("mode", "meteor");
            data.putInt("count", 1);
            data.putDouble("width", 0);
            data.putDouble("posX", this.getX());
            data.putDouble("posY", this.getY() + 1);
            data.putDouble("posZ", this.getZ());

            MainRegistry.proxy.effectNT(data);
        }
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag nbt) {
        if (nbt.contains("payload")) {
            this.payload = ItemStack.of(nbt.getCompound("payload"));
        }
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag nbt) {
        if (payload != null) {
            nbt.put("payload", payload.save(new CompoundTag()));
        }
    }

    @Override
    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 500000;
    }

}