package com.hbm_addons.test;

import com.hbm.handler.radiation.IRadiationData;
import com.hbm.handler.radiation.RadiationCapability;
import com.hbm.handler.radiation.RadiationEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkStatus;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A/B по затуханию без worldgen: плоский мир, один искусственный источник с
 * фиксированным значением. Замеры на 0/60/120/600 секунд реального времени.
 *
 * <p>Нужен, чтобы отделить коэффициенты затухания от плотности руд: в плоском
 * мире естественных источников нет.</p>
 */
public class RadiationDecayProbeTestRunner extends TestRunner {

    private static final int SOURCE_X = 8;
    private static final int SOURCE_Y = -50;
    private static final int SOURCE_Z = 8;
    private static final int START_CX = 0;
    private static final int START_CZ = 0;
    private static final int SIZE = 3;
    private static final float SEED_VALUE = 1000F;
    private static final int SAMPLE_LIMIT = Integer.getInteger("hbm.decay.samples", 4);
    private static final int[] OFFSETS = {0, 1200, 2400, 12000};

    private final Map<ChunkPos, Integer> chunkIndex = new LinkedHashMap<>();
    private int seedTick = -1;
    private int sample = 0;
    private boolean generated;

    public RadiationDecayProbeTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (!generated) {
            for (int dx = 0; dx < SIZE; dx++) {
                for (int dz = 0; dz < SIZE; dz++) {
                    ChunkPos pos = new ChunkPos(START_CX + dx, START_CZ + dz);
                    level.getChunk(pos.x, pos.z, ChunkStatus.FULL, true);
                    level.setChunkForced(pos.x, pos.z, true);
                    chunkIndex.put(pos, chunkIndex.size());
                }
            }
            generated = true;
            return false;
        }

        if (seedTick < 0) {
            seedTick = tickCount;
            RadiationEvents.setRadiation(level, new BlockPos(SOURCE_X, SOURCE_Y, SOURCE_Z), SEED_VALUE);
            // Без источников чанк не попадает в активную очередь и не тикает.
            com.hbm.handler.radiation.RadiationTicker.markActive(level, new ChunkPos(SOURCE_X >> 4, SOURCE_Z >> 4));
            metric("seed_value", SEED_VALUE);
            metric("source", SOURCE_X + "," + SOURCE_Y + "," + SOURCE_Z);
        }

        if (sample >= Math.min(SAMPLE_LIMIT, OFFSETS.length)) {
            for (ChunkPos pos : chunkIndex.keySet()) level.setChunkForced(pos.x, pos.z, false);
            finish(true);
            return true;
        }

        if (tickCount < seedTick + OFFSETS[sample]) return false;

        BlockPos source = new BlockPos(SOURCE_X, SOURCE_Y, SOURCE_Z);
        metric("sample_" + OFFSETS[sample] + "_source", RadiationEvents.getRadiation(level, source));
        metric("sample_" + OFFSETS[sample] + "_chunk_max", chunkMax(new ChunkPos(SOURCE_X >> 4, SOURCE_Z >> 4)));

        float neighbors = 0F;
        for (Map.Entry<ChunkPos, Integer> entry : chunkIndex.entrySet()) {
            ChunkPos pos = entry.getKey();
            if (pos.x == SOURCE_X >> 4 && pos.z == SOURCE_Z >> 4) continue;
            neighbors = Math.max(neighbors, chunkMax(pos));
        }
        metric("sample_" + OFFSETS[sample] + "_neighbor_max", neighbors);
        sample++;
        return false;
    }

    private float chunkMax(ChunkPos pos) {
        IRadiationData data = RadiationCapability.getChunkData(level, pos);
        return data == null ? 0F : data.maxRadiation();
    }
}
