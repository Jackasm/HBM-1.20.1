package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.RadiationEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Настоящий рестарт мира: фаза {@code prepare} ставит U/Th и жёлтую бочку и
 * сохраняет мир, фаза {@code verify} запускается на том же мире заново и читает
 * значения после реальной загрузки чанков (срабатывает {@code ChunkEvent.Load}).
 *
 * <p>Это то, что не проверяет прямой вызов {@code RadiationSourceTicker.activate}:
 * сериализацию, выгрузку и повторную загрузку с нуля.</p>
 */
public class OreReloadTestRunner extends TestRunner {

    private static final int BASE_X = 600;
    private static final int BASE_Y = 120;
    private static final int BASE_Z = 600;
    private static final int BARREL_Z = BASE_Z + 40;

    private final List<BlockPos> ores = new ArrayList<>();
    private final List<String> names = new ArrayList<>();
    private BlockPos barrel;
    private ChunkPos oresChunk;
    private ChunkPos barrelChunk;
    private boolean done;

    public OreReloadTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        String phase = System.getProperty("hbm.reload.phase", "prepare");
        metric("phase", phase);
        boolean verify = "verify".equals(phase);

        if (tickCount == 1) {
            if (verify) {
                loadChunks();
            } else {
                prepare();
            }
            return false;
        }
        if (tickCount < 200) return false;

        if (verify) {
            verifyPhase();
        } else {
            metric("prepared_ores", ores.size());
            metric("barrel_before_restart", RadiationEvents.getRadiation(level, barrel));
            check("prepared", ores.size() == 4);
            finish(ores.size() == 4);
        }
        return true;
    }

    private void prepare() {
        clearArea(new BlockPos(BASE_X, BASE_Y, BASE_Z), 12, 6, 12);
        clearArea(new BlockPos(BASE_X, BASE_Y, BARREL_Z), 6, 6, 6);

        Block[] blocks = {
                ModBlocks.ORE_URANIUM.get(), ModBlocks.ORE_URANIUM_DEEPSLATE.get(),
                ModBlocks.ORE_THORIUM.get(), ModBlocks.ORE_THORIUM_DEEPSLATE.get()
        };
        for (int i = 0; i < blocks.length; i++) {
            BlockPos pos = new BlockPos(BASE_X - 4 + i * 2, BASE_Y, BASE_Z);
            level.setBlock(pos, blocks[i].defaultBlockState(), 3);
            ores.add(pos);
            names.add(blocks[i].getDescriptionId());
        }
        barrel = new BlockPos(BASE_X, BASE_Y, BARREL_Z);
        level.setBlock(barrel, ModBlocks.YELLOW_BARREL.get().defaultBlockState(), 3);

        oresChunk = new ChunkPos(BASE_X >> 4, BASE_Z >> 4);
        barrelChunk = new ChunkPos(barrel.getX() >> 4, barrel.getZ() >> 4);
        level.setChunkForced(oresChunk.x, oresChunk.z, true);
        level.setChunkForced(barrelChunk.x, barrelChunk.z, true);
        level.getChunk(oresChunk.x, oresChunk.z, ChunkStatus.FULL, true);
        level.getChunk(barrelChunk.x, barrelChunk.z, ChunkStatus.FULL, true);
    }

    private void loadChunks() {
        oresChunk = new ChunkPos(BASE_X >> 4, BASE_Z >> 4);
        barrelChunk = new ChunkPos(BASE_X >> 4, BARREL_Z >> 4);
        level.setChunkForced(oresChunk.x, oresChunk.z, true);
        level.setChunkForced(barrelChunk.x, barrelChunk.z, true);
        // Загрузка чанков обязана сработать как при старте мира.
        level.getChunk(oresChunk.x, oresChunk.z, ChunkStatus.FULL, true);
        level.getChunk(barrelChunk.x, barrelChunk.z, ChunkStatus.FULL, true);
    }

    private void verifyPhase() {

        Block[] blocks = {
                ModBlocks.ORE_URANIUM.get(), ModBlocks.ORE_URANIUM_DEEPSLATE.get(),
                ModBlocks.ORE_THORIUM.get(), ModBlocks.ORE_THORIUM_DEEPSLATE.get()
        };
        boolean silent = true;
        for (int i = 0; i < blocks.length; i++) {
            BlockPos pos = new BlockPos(BASE_X - 4 + i * 2, BASE_Y, BASE_Z);
            float value = RadiationEvents.getRadiation(level, pos);
            metric("after_reload_" + blocks[i].getDescriptionId(), value);
            if (value > 0F) silent = false;
        }
        check("ores_silent_after_reload", silent);

        barrel = new BlockPos(BASE_X, BASE_Y, BARREL_Z);
        float barrelRad = RadiationEvents.getRadiation(level, barrel);
        metric("barrel_after_restart", barrelRad);
        check("barrel_revived_after_restart", barrelRad > 0.001F);
        finish(silent && barrelRad > 0.001F);
    }
}
