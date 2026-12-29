package com.hbm.entity.logic;

import com.hbm.util.RefStrings;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.world.ForgeChunkManager;
import org.jetbrains.annotations.NotNull;

public abstract class EntityExplosionChunkloading extends Entity implements IChunkLoader {

    private ChunkPos loadedChunk;
    private String modId = RefStrings.MODID;

    public EntityExplosionChunkloading(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        // Нет синхронизируемых данных
    }

    @Override
    public void init(ServerLevel level, String modId) {
        loadNeighboringChunks(level, new ChunkPos(blockPosition()), modId);
    }

    public void loadChunk(BlockPos pos) {
        if (level() instanceof ServerLevel serverLevel) {
            loadNeighboringChunks(serverLevel, new ChunkPos(pos), modId);
        }
    }

    @Override
    public void clearChunkLoader() {
        if (level() instanceof ServerLevel serverLevel && loadedChunk != null) {
            ForgeChunkManager.forceChunk(serverLevel, modId, this, loadedChunk.x, loadedChunk.z, false, true);
            loadedChunk = null;
        }
    }

    @Override
    public void loadNeighboringChunks(ServerLevel level, ChunkPos centerChunk, String modId) {
        if (level.isClientSide || isRemoved()) return;
        com.hbm.entity.logic.ChunkTicketRecovery.reconcile(level, this);
        if (centerChunk.equals(loadedChunk) && this.modId.equals(modId)) return;
        if (loadedChunk != null) {
            ForgeChunkManager.forceChunk(level, this.modId, this, loadedChunk.x, loadedChunk.z, false, true);
        }
        this.modId = modId;
        ForgeChunkManager.forceChunk(level, modId, this, centerChunk.x, centerChunk.z, true, true);
        loadedChunk = centerChunk;
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        super.remove(reason);
        this.clearChunkLoader();
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        // Нет данных для загрузки
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        // Нет данных для сохранения
    }
}