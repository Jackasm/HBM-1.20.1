package com.hbm_addons.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.TreeMap;

/**
 * Диагностический зонд: палитра блоков вокруг точки.
 *
 * <p>Нужен, чтобы по одному месту понять, какая структура его поставила: сам
 * проблемный блок часто air или вода, а соседи называют шаблон. Точка —
 * {@code -Phbm.probe.x/y/z}, радиус — {@code -Phbm.probe.r} (по умолчанию 6),
 * чанки вокруг догенерируются.</p>
 */
public class BlockProbeTestRunner extends TestRunner {

    private static final int RADIUS = intProperty("hbm.probe.r", 6);
    private static final int PX = intProperty("hbm.probe.x", 0);
    private static final int PY = intProperty("hbm.probe.y", 64);
    private static final int PZ = intProperty("hbm.probe.z", 0);

    private boolean done;

    public BlockProbeTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (done) {
            report();
            return true;
        }
        done = true;
        // Догенерировать окно целиком, иначе зонд читает пустые чанки.
        for (int cx = (PX - RADIUS) >> 4; cx <= (PX + RADIUS) >> 4; cx++) {
            for (int cz = (PZ - RADIUS) >> 4; cz <= (PZ + RADIUS) >> 4; cz++) {
                level.getChunk(cx, cz);
            }
        }
        return false;
    }

    private void report() {
        BlockPos center = new BlockPos(PX, PY, PZ);
        Map<String, Integer> palette = new TreeMap<>();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    BlockState state = level.getBlockState(center.offset(dx, dy, dz));
                    String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
                    if (state.isAir()) id = "air";
                    palette.merge(id, 1, Integer::sum);
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        palette.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(25)
                .forEach(e -> sb.append(e.getKey()).append('=').append(e.getValue()).append(' '));

        info("center", PX + "," + PY + "," + PZ);
        info("radius", RADIUS);
        info("seed", level.getSeed());
        info("palette", sb.toString().trim());
        metric("distinct_blocks", palette.size());
        finish(true);
    }

    private static int intProperty(String key, int fallback) {
        String raw = System.getProperty(key);
        if (raw == null || raw.isEmpty()) return fallback;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
