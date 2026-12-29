package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.datagen.worldgen.structure.OilBubbleStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * Нефтяные залежи в порте: что реально ставит генерация (#246, P1).
 *
 * <p>Регион генерируется целиком, потом ищутся старты {@link OilBubbleStructure}
 * и их куски. Внутри габаритов считается `ore_oil` и `ore_oil_empty`. Свежий мир
 * не должен содержать истощённых блоков — они появляются только после добычи.</p>
 *
 * <p>Стенд не проверяет детектор и бурение: машины пока нет. Он отвечает на
 * вопрос, на который опирается весь P1 — залежи вообще генерируются, и в каком
 * объёме.</p>
 */
public class OilScanTestRunner extends TestRunner {

    /** Регион сканирования. Менять каждый прогон — иначе чанки уже сгенерированы. */
    private static final int CHUNKS = 24;
    private static final int BASE_CX = 46000;
    private static final int BASE_CZ = 46000;

    private int cursor = 0;
    private int stage = 0;
    private int chunksGenerated = 0;

    private int bubbles = 0;
    private int oilBlocks = 0;
    private int emptyBlocks = 0;
    private int bubblesWithoutOil = 0;
    private int maxOilInBubble = 0;
    private int minOilInBubble = Integer.MAX_VALUE;
    private int hotDryBubbles = 0;

    public OilScanTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (stage == 0) {
            int total = CHUNKS * CHUNKS;
            if (cursor < total) {
                int cx = BASE_CX + cursor % CHUNKS;
                int cz = BASE_CZ + cursor / CHUNKS;
                level.getChunk(cx, cz);
                chunksGenerated++;
                scanChunk(cx, cz);
                cursor++;
                if (cursor % 64 == 0) progress("generated " + cursor + "/" + total);
                return false;
            }
            progress("scan_done");
            stage = 1;
            return false;
        }

        info("chunks", chunksGenerated);
        info("bubbles", bubbles);
        info("oil_blocks", oilBlocks);
        info("empty_blocks", emptyBlocks);
        info("bubbles_without_oil", bubblesWithoutOil);
        info("oil_per_bubble_min", bubbles == 0 ? 0 : minOilInBubble);
        info("oil_per_bubble_max", maxOilInBubble);
        info("hot_dry_bubbles", hotDryBubbles);

        boolean ok = true;
        ok &= expect("region_generated", chunksGenerated == CHUNKS * CHUNKS);
        ok &= expect("bubbles_found", bubbles > 0);
        ok &= expect("oil_present", oilBlocks > 0);
        ok &= expect("no_depleted_in_fresh_world", emptyBlocks == 0);
        ok &= expect("every_bubble_has_oil", bubblesWithoutOil == 0);

        metric("bubbles", bubbles);
        metric("oil", oilBlocks);
        metric("empty", emptyBlocks);
        metric("oil_min", bubbles == 0 ? 0 : minOilInBubble);
        metric("oil_max", maxOilInBubble);
        metric("hot_dry", hotDryBubbles);

        finish(ok);
        return true;
    }

    private void scanChunk(int cx, int cz) {
        LevelChunk chunk = level.getChunk(cx, cz);
        for (StructureStart start : chunk.getAllStarts().values()) {
            if (!(start.getStructure() instanceof OilBubbleStructure)) continue;

            boolean hotDry = level.getBiome(new BlockPos(start.getBoundingBox().getCenter().getX(), 64,
                    start.getBoundingBox().getCenter().getZ())).value().getBaseTemperature() >= 2.0F;
            if (hotDry) hotDryBubbles++;

            int found = 0;
            for (StructurePiece piece : start.getPieces()) {
                BoundingBox box = piece.getBoundingBox();
                for (int x = box.minX(); x <= box.maxX(); x++) {
                    for (int y = Math.max(box.minY(), level.getMinBuildHeight()); y <= Math.min(box.maxY(), level.getMaxBuildHeight()); y++) {
                        for (int z = box.minZ(); z <= box.maxZ(); z++) {
                            BlockState state = level.getBlockState(new BlockPos(x, y, z));
                            if (state.is(ModBlocks.ORE_OIL.get())) {
                                oilBlocks++;
                                found++;
                            } else if (state.is(ModBlocks.ORE_OIL_EMPTY.get())) {
                                emptyBlocks++;
                            }
                        }
                    }
                }
            }

            bubbles++;
            if (found == 0) bubblesWithoutOil++;
            maxOilInBubble = Math.max(maxOilInBubble, found);
            minOilInBubble = Math.min(minOilInBubble, found);
        }
    }

    private boolean expect(String name, boolean pass) {
        check(name, pass);
        return pass;
    }
}
