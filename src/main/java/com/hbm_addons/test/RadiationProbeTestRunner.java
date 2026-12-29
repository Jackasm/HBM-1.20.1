package com.hbm_addons.test;

import com.hbm.config.RadiationConfig;
import com.hbm.handler.radiation.IRadiationData;
import com.hbm.handler.radiation.RadiationCapability;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Диагностика «тумана в новом мире»: генерирует свежие чанки в стороне от спавна,
 * держит их загруженными и раз в минуту снимает радиацию по чанкам.
 *
 * <p>Фон в порте включается, когда {@code maxRadiation()} чанка выше
 * {@link RadiationConfig#FOG_RAD}. Если в только что сгенерированных чанках
 * радиация появляется сама по себе — это и есть источник тумана.</p>
 */
public class RadiationProbeTestRunner extends TestRunner {

    private static final int START_CX = Integer.getInteger("hbm.probe.cx", 1000);
    private static final int START_CZ = Integer.getInteger("hbm.probe.cz", 1000);
    private static final int SIZE = 5;
    private static final int SAMPLE_PERIOD = 1200;
    private static final int SAMPLES = Integer.getInteger("hbm.probe.samples", 10);

    private final List<ChunkPos> chunks = new ArrayList<>();
    private int nextSampleTick = 40;
    private int sample = 0;
    private float maxOverall = 0F;
    private final List<String> nonzero = new ArrayList<>();

    public RadiationProbeTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (chunks.isEmpty()) {
            generate();
            return false;
        }

        if (sample >= SAMPLES) {
            metric("samples", sample);
            metric("chunks", chunks.size());
            metric("fog_threshold", RadiationConfig.FOG_RAD);
            metric("max_overall", maxOverall);
            metric("nonzero_chunks", nonzero.isEmpty() ? "none" : String.join(" | ", nonzero));
            // В регионе могут быть легитимные источники (структуры, шрабидий), поэтому
            // проверяем именно отсутствие тумана, а не абсолютный ноль.
            check("below_fog_threshold", maxOverall < RadiationConfig.FOG_RAD);
            for (ChunkPos pos : chunks) level.setChunkForced(pos.x, pos.z, false);
            finish(maxOverall < RadiationConfig.FOG_RAD);
            return true;
        }

        if (tickCount < nextSampleTick) return false;

        float sampleMax = 0F;
        int nonzeroCount = 0;
        for (ChunkPos pos : chunks) {
            IRadiationData data = RadiationCapability.getChunkData(level, pos);
            if (data == null) continue;
            float max = data.maxRadiation();
            if (max > 0F) {
                nonzeroCount++;
                if (max > maxOverall) maxOverall = max;
                nonzero.add("tick" + tickCount + " " + pos.x + "," + pos.z + "=" + max);
            }
            if (max > sampleMax) sampleMax = max;
        }

        metric("sample_" + sample + "_max", sampleMax);
        metric("sample_" + sample + "_nonzero", nonzeroCount);
        metric("sample_" + sample + "_tick", tickCount);

        sample++;
        nextSampleTick = tickCount + SAMPLE_PERIOD;
        return false;
    }

    private void generate() {
        for (int dx = 0; dx < SIZE; dx++) {
            for (int dz = 0; dz < SIZE; dz++) {
                ChunkPos pos = new ChunkPos(START_CX + dx, START_CZ + dz);
                ChunkAccess chunk = level.getChunk(pos.x, pos.z, ChunkStatus.FULL, true);
                if (chunk != null) {
                    chunks.add(pos);
                    level.setChunkForced(pos.x, pos.z, true);
                }
            }
        }
        metric("generated_chunks", chunks.size());
        metric("origin", START_CX + "," + START_CZ);
        scanSources();
    }

    /** Какие блоки-источники вообще есть в свежих чанках: оре, waste и прочее. */
    private void scanSources() {
        java.util.Map<String, Integer> counts = new java.util.TreeMap<>();
        net.minecraft.core.BlockPos.MutableBlockPos cursor = new net.minecraft.core.BlockPos.MutableBlockPos();
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
        for (ChunkPos pos : chunks) {
            for (int x = pos.getMinBlockX(); x <= pos.getMaxBlockX(); x++) {
                for (int z = pos.getMinBlockZ(); z <= pos.getMaxBlockZ(); z++) {
                    for (int y = minY; y < maxY; y++) {
                        var state = level.getBlockState(cursor.set(x, y, z));
                        if (state.getBlock() instanceof com.hbm.blocks.IRadiationSource source && source.emitsRadiation()) {
                            counts.merge(state.getBlock().getDescriptionId(), 1, Integer::sum);
                        }
                    }
                }
            }
        }
        metric("sources", counts.isEmpty() ? "none" : counts.toString());
        metric("source_blocks_total", counts.values().stream().mapToInt(Integer::intValue).sum());
    }
}
