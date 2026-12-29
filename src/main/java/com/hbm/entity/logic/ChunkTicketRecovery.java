package com.hbm.entity.logic;

import com.hbm.util.RefStrings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ChunkTicketRecovery {
    private ChunkTicketRecovery() {}

    private static final Map<ServerLevel, Map<UUID, SavedTickets>> PENDING = new WeakHashMap<>();

    private static final class SavedTickets {
        final Set<Long> loading = new HashSet<>();
        final Set<Long> ticking = new HashSet<>();
        int loadedTicks;

        boolean entitiesLoaded(ServerLevel level) {
            return loading.stream().allMatch(level::areEntitiesLoaded)
                    && ticking.stream().allMatch(level::areEntitiesLoaded);
        }
    }

    // Forge runs this before it reinstates the saved tickets. Do not query
    // getEntity here: the owner's entity data may not have been loaded yet.
    public static void validate(ServerLevel level, ForgeChunkManager.TicketHelper helper) {
        Map<UUID, SavedTickets> pending = PENDING.computeIfAbsent(level, l -> new HashMap<>());
        helper.getEntityTickets().forEach((owner, pair) -> {
            SavedTickets saved = new SavedTickets();
            for (long chunk : pair.getFirst()) saved.loading.add(chunk);
            for (long chunk : pair.getSecond()) saved.ticking.add(chunk);
            pending.put(owner, saved);
        });
        // HBM currently has no production block-owned ticket loaders.
        // Leave block tickets untouched until their ownership is reviewed.
    }

    // Called before a loader computes its current desired ticket set.
    // Release the old persisted set, including legacy non-ticking tickets,
    // then let the normal loader immediately acquire its current set.
    public static void reconcile(ServerLevel level, Entity entity) {
        Map<UUID, SavedTickets> pending = PENDING.get(level);
        if (pending == null) return;
        SavedTickets saved = pending.remove(entity.getUUID());
        if (saved != null) release(level, entity.getUUID(), saved);
        if (pending.isEmpty()) PENDING.remove(level);
    }

    private static void release(ServerLevel level, UUID owner, SavedTickets saved) {
        for (long packed : saved.loading) {
            ChunkPos pos = new ChunkPos(packed);
            ForgeChunkManager.forceChunk(level, RefStrings.MODID, owner, pos.x, pos.z, false, false);
        }
        for (long packed : saved.ticking) {
            ChunkPos pos = new ChunkPos(packed);
            ForgeChunkManager.forceChunk(level, RefStrings.MODID, owner, pos.x, pos.z, false, true);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        Map<UUID, SavedTickets> pending = PENDING.get(level);
        if (pending == null) return;
        // init/reconcile can mutate pending, so iterate a snapshot.
        for (UUID owner : new HashSet<>(pending.keySet())) {
            SavedTickets saved = pending.get(owner);
            if (saved == null) continue;
            Entity entity = level.getEntity(owner);
            if (entity instanceof IChunkLoader loader && !entity.isRemoved()) {
                loader.init(level, RefStrings.MODID);
            } else if (entity != null || (saved.entitiesLoaded(level) && ++saved.loadedTicks >= 40)) {
                pending.remove(owner);
                release(level, owner, saved);
            } else if (!saved.entitiesLoaded(level)) {
                saved.loadedTicks = 0;
            }
        }
        if (pending.isEmpty()) PENDING.remove(level);
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) PENDING.remove(level);
    }
}
