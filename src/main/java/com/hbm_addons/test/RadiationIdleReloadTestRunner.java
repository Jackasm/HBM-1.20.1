package com.hbm_addons.test;

import com.hbm.handler.radiation.RadiationEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;

/**
 * #349: поле, положенное напрямую и сохранённое, должно спадать после перезапуска.
 *
 * <p>Фаза {@code prepare} кладёт радиацию в пустой чанк, явно сохраняет уровень и
 * записывает значение до выключения. Фаза {@code verify} стартует на том же мире,
 * сразу после загрузки чанка фиксирует {@code loaded_initial} (доказательство, что
 * NBT восстановился), и только потом проверяет спад от этого значения.</p>
 */
public class RadiationIdleReloadTestRunner extends TestRunner {

    private static final int CHUNK_X = 2;
    private static final int CHUNK_Z = 2;
    private static final int Y = -50;
    private static final float SEED = 500F;

    private final ChunkPos chunkPos = new ChunkPos(CHUNK_X, CHUNK_Z);
    private final BlockPos sourcePos = new BlockPos(CHUNK_X * 16 + 8, Y, CHUNK_Z * 16 + 8);

    private float loadedInitial = -1F;
    private boolean loaded;

    public RadiationIdleReloadTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        String phase = System.getProperty("hbm.reload.phase", "prepare");
        metric("phase", phase);
        boolean verify = "verify".equals(phase);

        if (!loaded) {
            level.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.FULL, true);
            level.setChunkForced(chunkPos.x, chunkPos.z, true);
            loaded = true;

            if (!verify) {
                RadiationEvents.setRadiation(level, sourcePos, SEED);
                metric("seeded", SEED);
                metric("saved_value", RadiationEvents.getRadiation(level, sourcePos));
                // Явное сохранение до выключения: проверяем именно NBT, а не память.
                float saved = RadiationEvents.getRadiation(level, sourcePos);
                level.save(null, true, false);
                level.setChunkForced(chunkPos.x, chunkPos.z, false);
                check("seeded", saved > 0F);
                finish(saved > 0F);
                return true;
            }

            // Сразу после загрузки — до сколько-нибудь заметного спада.
            loadedInitial = RadiationEvents.getRadiation(level, sourcePos);
            metric("loaded_initial", loadedInitial);
            check("loaded_from_nbt", loadedInitial > 0F && loadedInitial <= SEED * 1.1F);
            return false;
        }

        if (!verify) return true;
        if (tickCount < 1200) return false;

        float after = RadiationEvents.getRadiation(level, sourcePos);
        metric("after_restart", after);
        level.setChunkForced(chunkPos.x, chunkPos.z, false);
        check("decayed_after_restart", after < loadedInitial * 0.5F);
        check("decay_from_loaded", after >= 0F);
        finish(after < loadedInitial * 0.5F && after >= 0F);
        return true;
    }
}
