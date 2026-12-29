package com.hbm_addons.test;

import com.hbm.handler.radiation.IRadiationData;
import com.hbm.handler.radiation.RadiationCapability;
import com.hbm.handler.radiation.RadiationEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;

import java.util.List;

/**
 * #349: радиация, положенная напрямую, должна спадать без ручной активации чанка.
 *
 * <p>Плоский мир без руд, единственный источник — {@code setRadiation}. Никакого
 * {@code markActive} стенд не вызывает: чанк обязан попасть в очередь сам.
 * Все смещения — в игровых тиках; при 20 TPS 1200 тиков = 60 с.</p>
 */
public class RadiationIdleDecayTestRunner extends TestRunner {

    private static final int SOURCE_X = 8;
    private static final int SOURCE_Y = -50;
    private static final int SOURCE_Z = 8;
    private static final float SEED = 1000F;
    private static final int[] OFFSETS = {0, 1200, 2400, 12000};
    private static final int SAMPLE_LIMIT = Integer.getInteger("hbm.idle.samples", 4);

    private final ChunkPos chunkPos = new ChunkPos(SOURCE_X >> 4, SOURCE_Z >> 4);
    private final BlockPos sourcePos = new BlockPos(SOURCE_X, SOURCE_Y, SOURCE_Z);

    private int seedTick = -1;
    private int sample;
    private float initial;
    private boolean generated;

    public RadiationIdleDecayTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (!generated) {
            level.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.FULL, true);
            level.setChunkForced(chunkPos.x, chunkPos.z, true);
            generated = true;
            return false;
        }

        if (seedTick < 0) {
            seedTick = tickCount;
            RadiationEvents.setRadiation(level, sourcePos, SEED);
            metric("seed", SEED);
            metric("tps", server.getAverageTickTime());
        }

        if (sample >= Math.min(SAMPLE_LIMIT, OFFSETS.length)) {
            finishWithCleanup(allPassed());
            return true;
        }

        if (tickCount < seedTick + OFFSETS[sample]) return false;

        float chunkMax = chunkMax();
        float block = RadiationEvents.getRadiation(level, sourcePos);
        metric("sample_" + OFFSETS[sample] + "_chunk_max", chunkMax);
        metric("sample_" + OFFSETS[sample] + "_block", block);

        if (OFFSETS[sample] == 0) {
            initial = chunkMax;
            check("seed_applied", chunkMax >= SEED * 0.9F && chunkMax <= SEED * 1.5F);
        } else if (OFFSETS[sample] == 1200) {
            check("decay_started", chunkMax < initial * 0.9F);
        } else if (OFFSETS[sample] == 2400) {
            Float previous = metricFloat("sample_1200_chunk_max");
            check("decay_monotone", previous != null ? chunkMax <= previous : chunkMax < initial * 0.5F);
        } else if (OFFSETS[sample] == 12000) {
            check("decay_reaches_zero", chunkMax < 0.05F);
        }
        check("decay_not_negative", chunkMax >= 0F);
        sample++;
        return false;
    }

    private Float metricFloat(String key) {
        Object value = metrics.get(key);
        return value instanceof Number number ? number.floatValue() : null;
    }

    private float chunkMax() {
        IRadiationData data = RadiationCapability.getChunkData(level, chunkPos);
        return data == null ? 0F : data.maxRadiation();
    }

    private void finishWithCleanup(boolean pass) {
        level.setChunkForced(chunkPos.x, chunkPos.z, false);
        finish(pass);
    }

    private boolean allPassed() {
        for (CheckResult result : checks) {
            if (!result.pass) return false;
        }
        return true;
    }
}
