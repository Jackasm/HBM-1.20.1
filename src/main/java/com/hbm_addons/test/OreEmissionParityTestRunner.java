package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.IRadiationData;
import com.hbm.handler.radiation.RadiationCapability;
import com.hbm.handler.radiation.RadiationEvents;
import com.hbm.handler.radiation.RadiationSourceTicker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Паритет прямой эмиссии руд с 1.7.10 и живучесть настоящих источников.
 *
 * <p>Уран и торий (камень, глубинный сланец, scorched, gneiss) не должны давать
 * прямой фон: в оригинале это {@code BlockOutgas} с радоном. Жёлтая бочка — реальный
 * источник, она обязана возобновить эмиссию после повторной активации чанка.
 * Шрабидий проверяется по импульсам в изолированном чанке, вдали от бочки.</p>
 */
public class OreEmissionParityTestRunner extends TestRunner {

    private static final int BASE_X = 400;
    private static final int BASE_Y = 120;
    private static final int BASE_Z = 400;
    private static final int BARREL_Z = BASE_Z + 80;
    private static final int SCHRABIDIUM_Z = BASE_Z + 160;

    private final List<BlockPos> silentOres = new ArrayList<>();
    private final List<String> silentNames = new ArrayList<>();
    private final List<ChunkPos> forced = new ArrayList<>();
    private final List<String> pulses = new ArrayList<>();

    private BlockPos schrabidium;
    private BlockPos barrel;
    private BlockPos barrelChunkPos;
    private BlockPos schrabidiumChunkPos;
    private ChunkPos oresChunk;
    private ChunkPos sourceChunk;
    private ChunkPos schrabidiumChunk;
    private int originalRandomTick;
    private int phase;
    private int phaseTick;
    private float lastSchrabidium;
    private int lastPulseTick = -100;
    private int pulseIntervalsValid;
    private float maxPulse;
    private boolean placed;
    private boolean cleaned;

    public OreEmissionParityTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (!placed) {
            place(server);
            placed = true;
            return false;
        }

        switch (phase) {
            case 0 -> {
                if (++phaseTick < 200) return false;
                checkSilentOres();
                phase = 1;
                phaseTick = 0;
                return false;
            }
            case 1 -> {
                // Без игроков сервер не крутит случайные тики, поэтому дергаем randomTick явно.
                var oreState = level.getBlockState(silentOres.get(0));
                oreState.randomTick(level, silentOres.get(0), level.random);
                if (++phaseTick < 400 && countRadon() == 0) return false;
                metric("radon_blocks", countRadon());
                check("radon_appears", countRadon() > 0);
                phase = 2;
                phaseTick = 0;
                return false;
            }
            case 2 -> {
                float now = rawSchrabidiumCell();
                float delta = now - lastSchrabidium;
                if (delta > 0.02F) {
                    pulses.add(String.format("t%d:+%.3f", phaseTick, delta));
                    if (lastPulseTick > 0) {
                        int gap = phaseTick - lastPulseTick;
                        if (gap >= 15 && gap <= 25) pulseIntervalsValid++;
                    }
                    lastPulseTick = phaseTick;
                    maxPulse = Math.max(maxPulse, delta);
                }
                lastSchrabidium = now;
                if (++phaseTick < 100) return false;
                metric("schrabidium_pulses", pulses.isEmpty() ? "none" : String.join(" ", pulses));
                metric("schrabidium_max_pulse", maxPulse);
                metric("schrabidium_valid_intervals", pulseIntervalsValid);
                check("schrabidium_pulses_observed", pulses.size() >= 2);
                check("schrabidium_interval_20", pulseIntervalsValid >= 1);
                check("schrabidium_amplitude", maxPulse >= 0.05F && maxPulse <= 0.2F);
                phase = 3;
                phaseTick = 0;
                return false;
            }
            case 3 -> {
                if (++phaseTick == 1) {
                    // Обнуляем бочку: она должна снова дать фон после активации, а не жить старым.
                    RadiationEvents.setRadiation(level, barrel, 0F);
                    ChunkAccess chunk = level.getChunk(sourceChunk.x, sourceChunk.z, ChunkStatus.FULL, false);
                    if (chunk != null) RadiationSourceTicker.activate(level, chunk);
                }
                if (phaseTick < 120) return false;
                float after = RadiationEvents.getRadiation(level, barrel);
                metric("barrel_after_reactivation", after);
                check("barrel_revived", after > 0.001F);
                finishWithCleanup(allPassed(server));
                return true;
            }
            default -> {
                finishWithCleanup(allPassed(server));
                return true;
            }
        }
    }

    private void place(MinecraftServer server) {
        clearArea(new BlockPos(BASE_X, BASE_Y, BASE_Z), 14, 6, 14);
        clearArea(new BlockPos(BASE_X, BASE_Y, BARREL_Z), 6, 6, 6);
        clearArea(new BlockPos(BASE_X, BASE_Y, SCHRABIDIUM_Z), 6, 6, 6);

        Block[] ores = {
                ModBlocks.ORE_URANIUM.get(), ModBlocks.ORE_URANIUM_DEEPSLATE.get(),
                ModBlocks.ORE_URANIUM_SCORCHED.get(), ModBlocks.ORE_GNEISS_URANIUM.get(),
                ModBlocks.ORE_THORIUM.get(), ModBlocks.ORE_THORIUM_DEEPSLATE.get()
        };
        for (int i = 0; i < ores.length; i++) {
            BlockPos pos = new BlockPos(BASE_X - 6 + i * 2, BASE_Y, BASE_Z);
            level.setBlock(pos, ores[i].defaultBlockState(), 3);
            silentOres.add(pos);
            silentNames.add(ores[i].getDescriptionId());
        }

        barrel = new BlockPos(BASE_X, BASE_Y, BARREL_Z);
        level.setBlock(barrel, ModBlocks.YELLOW_BARREL.get().defaultBlockState(), 3);
        barrelChunkPos = barrel;

        schrabidium = new BlockPos(BASE_X, BASE_Y, SCHRABIDIUM_Z);
        level.setBlock(schrabidium, ModBlocks.ORE_SCHRABIDIUM.get().defaultBlockState(), 3);
        schrabidiumChunkPos = schrabidium;

        oresChunk = new ChunkPos(BASE_X >> 4, BASE_Z >> 4);
        sourceChunk = new ChunkPos(barrel.getX() >> 4, barrel.getZ() >> 4);
        schrabidiumChunk = new ChunkPos(schrabidium.getX() >> 4, schrabidium.getZ() >> 4);
        for (ChunkPos pos : List.of(oresChunk, sourceChunk, schrabidiumChunk)) {
            if (!forced.contains(pos)) {
                level.setChunkForced(pos.x, pos.z, true);
                forced.add(pos);
            }
        }

        originalRandomTick = level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING);
        level.getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(200, server);

        for (ChunkPos pos : forced) {
            ChunkAccess chunk = level.getChunk(pos.x, pos.z, ChunkStatus.FULL, false);
            if (chunk != null) RadiationSourceTicker.activate(level, chunk);
        }
        lastSchrabidium = 0F;
        metric("ores_chunk_max", chunkMax(oresChunk));
    }

    private void checkSilentOres() {
        boolean silent = true;
        for (int i = 0; i < silentOres.size(); i++) {
            float value = RadiationEvents.getRadiation(level, silentOres.get(i));
            metric("ore_" + silentNames.get(i), value);
            if (value > 0F) silent = false;
        }
        check("uranium_thorium_silent", silent);
        metric("barrel_initial", RadiationEvents.getRadiation(level, barrel));
    }

    /** Импульс 0.1 в одной ячейке интерполяция размывает, поэтому читаем сырую ячейку. */
    private float rawSchrabidiumCell() {
        IRadiationData data = RadiationCapability.getChunkData(level, schrabidiumChunk);
        if (data == null) return 0F;
        int lx = schrabidium.getX() & 15;
        int lz = schrabidium.getZ() & 15;
        int gy = (schrabidium.getY() - level.getMinBuildHeight()) / 16;
        return data.getRawCell(lx >> 2, gy, lz >> 2);
    }

    private int countRadon() {
        int count = 0;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -1; dy <= 2; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    BlockPos pos = silentOres.get(0).offset(dx, dy, dz);
                    if (level.getBlockState(pos).is(ModBlocks.GAS_RADON.get())) count++;
                }
            }
        }
        return count;
    }

    private float chunkMax(ChunkPos pos) {
        IRadiationData data = RadiationCapability.getChunkData(level, pos);
        return data == null ? 0F : data.maxRadiation();
    }

    private void finishWithCleanup(boolean pass) {
        if (cleaned) return;
        cleaned = true;
        level.getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(originalRandomTick, null);
        for (ChunkPos pos : forced) {
            level.setChunkForced(pos.x, pos.z, false);
        }
        clearArea(new BlockPos(BASE_X, BASE_Y, BASE_Z), 14, 6, 14);
        clearArea(new BlockPos(BASE_X, BASE_Y, BARREL_Z), 6, 6, 6);
        clearArea(new BlockPos(BASE_X, BASE_Y, SCHRABIDIUM_Z), 6, 6, 6);
        finish(pass);
    }

    private boolean allPassed(MinecraftServer server) {
        for (CheckResult result : checks) {
            if (!result.pass) return false;
        }
        return true;
    }
}
