package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.datagen.worldgen.feature.UnifiedStructureFeatures;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Обзор мира под #135: ищет биомы по шуму, генерирует найденные площадки и проверяет
 * залежи и руды на реальной генерации. Пишет компактный JSON, чтобы длинный прогон
 * не приходилось читать по логу.
 *
 * <p>Параметры: {@code hbm.survey.cx/cz} — левый верхний чанк квадрата поиска,
 * {@code hbm.survey.chunks} — сторона квадрата в чанках, {@code hbm.survey.areas} —
 * сколько жарких сухих площадок проверять, {@code hbm.survey.patch} — сторона патча
 * генерации на площадку.</p>
 */
public class WorldSurveyTestRunner extends TestRunner {

    /** Биомы из тега hbm:sand_bubble_biomes: только там вообще бывают песчаные залежи. */
    private static final java.util.Set<String> SAND_BIOMES = java.util.Set.of(
            "minecraft:desert", "minecraft:badlands",
            "minecraft:eroded_badlands", "minecraft:wooded_badlands");

    private final int startCx;
    private final int startCz;
    private final int scanChunks;
    private final int maxAreas;
    private final int patchSize;
    private final int scanStep;

    private final List<BlockPos> areas = new ArrayList<>();
    private final List<ChunkPos> queue = new ArrayList<>();
    private final Map<String, Integer> biomeHistogram = new LinkedHashMap<>();
    private final JsonArray areaReports = new JsonArray();
    private final JsonArray sandWithoutOre = new JsonArray();
    private final JsonArray oilWithoutOre = new JsonArray();
    private final Set<String> structureStarts = new HashSet<>();

    private int phase = 0;
    private int areaIndex = -1;
    private int chunksGenerated = 0;
    private int sandSources = 0;
    private int sandSourcesWithSand = 0;
    private int sandSourcesWithOre = 0;
    private int oilSources = 0;
    private int oilSourcesWithOre = 0;
    private int oreCaveBlocks = 0;
    private int schistBlocks = 0;

    public WorldSurveyTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
        this.startCx = intProperty("hbm.survey.cx", 8000);
        this.startCz = intProperty("hbm.survey.cz", 8000);
        this.scanChunks = intProperty("hbm.survey.chunks", 256);
        this.maxAreas = intProperty("hbm.survey.areas", 8);
        this.patchSize = intProperty("hbm.survey.patch", 24);
        this.scanStep = Math.max(1, intProperty("hbm.survey.step", 2));
    }

    private static int intProperty(String name, int fallback) {
        String raw = System.getProperty(name);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount < 5) {
            return false;
        }

        switch (phase) {
            case 0 -> {
                scanBiomes();
                if (areas.isEmpty()) {
                    metric("desert_areas_found", false);
                    writeReport();
                    finish(true);
                    return true;
                }
                metric("desert_areas_found", true);
                metric("areas", areas.size());
                metric("biomes", biomeHistogram.toString());
                phase = 1;
                nextArea();
                return false;
            }
            case 1 -> {
                if (!drainQueue(false)) {
                    return false;
                }
                evaluateArea();
                nextArea();
                return false;
            }
            default -> {
                return true;
            }
        }
    }

    private void scanBiomes() {
        var generator = level.getChunkSource().getGenerator();
        Climate.Sampler sampler = level.getChunkSource().randomState().sampler();

        for (int cx = startCx; cx < startCx + scanChunks; cx += scanStep) {
            for (int cz = startCz; cz < startCz + scanChunks; cz += scanStep) {
                var biome = generator.getBiomeSource()
                        .getNoiseBiome(QuartPos.fromBlock(cx * 16 + 8), QuartPos.fromBlock(64),
                                QuartPos.fromBlock(cz * 16 + 8), sampler)
                        .value();
                var key = level.registryAccess()
                        .registryOrThrow(net.minecraft.core.registries.Registries.BIOME)
                        .getKey(biome);
                String name = key == null ? "unknown" : key.toString();
                biomeHistogram.merge(name, 1, Integer::sum);

                if (SAND_BIOMES.contains(name) && areas.size() < maxAreas && farEnough(cx, cz)) {
                    areas.add(new BlockPos(cx * 16, 64, cz * 16));
                }
            }
        }
    }

    private boolean farEnough(int cx, int cz) {
        for (BlockPos area : areas) {
            if (Math.abs((area.getX() >> 4) - cx) < 32 && Math.abs((area.getZ() >> 4) - cz) < 32) {
                return false;
            }
        }
        return true;
    }

    private void nextArea() {
        areaIndex++;
        if (areaIndex >= areas.size()) {
            writeReport();
            finish(passedSoFar());
            phase = 2;
            return;
        }
        BlockPos area = areas.get(areaIndex);
        int cx = area.getX() >> 4;
        int cz = area.getZ() >> 4;
        queue.addAll(patch(cx - patchSize / 2, cz - patchSize / 2, patchSize));
        metric("current_area", cx + "," + cz);
    }

    private List<ChunkPos> patch(int cx, int cz, int size) {
        List<ChunkPos> result = new ArrayList<>(size * size);
        for (int x = 0; x < size; x++) {
            for (int z = 0; z < size; z++) {
                result.add(new ChunkPos(cx + x, cz + z));
            }
        }
        return result;
    }

    private boolean drainQueue(boolean unused) {
        int processed = 0;
        while (!queue.isEmpty() && processed < 4) {
            ChunkPos pos = queue.remove(0);
            ChunkAccess chunk = level.getChunk(pos.x, pos.z, ChunkStatus.FULL, true);
            if (chunk instanceof LevelChunk levelChunk) {
                chunksGenerated++;
                collectStarts(levelChunk);
                countOres(levelChunk);
            }
            processed++;
        }
        return queue.isEmpty();
    }

    private void evaluateArea() {
        BlockPos area = areas.get(areaIndex);
        int cx = area.getX() >> 4;
        int cz = area.getZ() >> 4;

        JsonObject report = new JsonObject();
        report.addProperty("area", cx + "," + cz);
        report.addProperty("biome", level.getBiome(area).unwrapKey()
                .map(key -> key.location().toString()).orElse("unknown"));

        int areaSand = 0;
        int areaSandWithSand = 0;
        int areaSandWithOre = 0;
        int areaOil = 0;
        int areaOilWithOre = 0;

        for (int x = 0; x < patchSize; x++) {
            for (int z = 0; z < patchSize; z++) {
                ChunkPos pos = new ChunkPos(cx - patchSize / 2 + x, cz - patchSize / 2 + z);

                Optional<UnifiedStructureFeatures.BubbleSource> sand =
                        UnifiedStructureFeatures.sandBubbleAt(level, pos);
                if (sand.isPresent()) {
                    areaSand++;
                    sandSources++;
                    BoundingBox box = sand.get().box();
                    int sandBlocks = countBlocks(box, Blocks.SAND.defaultBlockState(), 4);
                    int oreBlocks = countBlocks(box, ModBlocks.ORE_OIL_SAND.get().defaultBlockState(), 1);
                    if (sandBlocks > 0) {
                        areaSandWithSand++;
                        sandSourcesWithSand++;
                    }
                    if (oreBlocks > 0) {
                        areaSandWithOre++;
                        sandSourcesWithOre++;
                    } else if (sandBlocks > 0) {
                        JsonObject row = new JsonObject();
                        row.addProperty("chunk", pos.x + "," + pos.z);
                        row.addProperty("radius", sand.get().radius());
                        row.addProperty("center_y", sand.get().center().getY());
                        row.addProperty("sand_sample", sandBlocks);
                        row.addProperty("ore", oreBlocks);
                        sandWithoutOre.add(row);
                    }
                }

                Optional<UnifiedStructureFeatures.BubbleSource> oil =
                        UnifiedStructureFeatures.oilBubbleAt(level, pos);
                if (oil.isPresent()) {
                    areaOil++;
                    oilSources++;
                    BoundingBox box = oil.get().box();
                    int oilBlocks = countBlocks(box, ModBlocks.ORE_OIL.get().defaultBlockState(), 1);
                    if (oilBlocks > 0) {
                        areaOilWithOre++;
                        oilSourcesWithOre++;
                    } else {
                        JsonObject row = new JsonObject();
                        row.addProperty("chunk", pos.x + "," + pos.z);
                        row.addProperty("radius", oil.get().radius());
                        row.addProperty("center_y", oil.get().center().getY());
                        oilWithoutOre.add(row);
                    }
                }
            }
        }

        report.addProperty("sand_sources", areaSand);
        report.addProperty("sand_with_sand_layer", areaSandWithSand);
        report.addProperty("sand_with_ore", areaSandWithOre);
        report.addProperty("oil_sources", areaOil);
        report.addProperty("oil_with_ore", areaOilWithOre);
        areaReports.add(report);
    }

    private int countBlocks(BoundingBox box, BlockState state, int step) {
        int count = 0;
        for (int x = box.minX(); x <= box.maxX(); x += step) {
            for (int z = box.minZ(); z <= box.maxZ(); z += step) {
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    if (level.getBlockState(new BlockPos(x, y, z)).is(state.getBlock())) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private void collectStarts(LevelChunk chunk) {
        var registry = level.registryAccess()
                .registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
        for (StructureStart start : chunk.getAllStarts().values()) {
            Structure structure = start.getStructure();
            var key = registry.getKey(structure);
            structureStarts.add(key == null ? "unknown" : key.toString());
        }
    }

    private void countOres(LevelChunk chunk) {
        BlockState sulfur = ModBlocks.ORE_SULFUR.get().defaultBlockState();
        BlockState gneiss = ModBlocks.STONE_GNEISS.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();

        for (int x = chunk.getPos().getMinBlockX(); x <= chunk.getPos().getMaxBlockX(); x++) {
            for (int z = chunk.getPos().getMinBlockZ(); z <= chunk.getPos().getMaxBlockZ(); z++) {
                for (int y = minY; y < maxY; y++) {
                    BlockState state = chunk.getBlockState(cursor.set(x, y, z));
                    if (state.is(sulfur.getBlock())) {
                        oreCaveBlocks++;
                    } else if (state.is(gneiss.getBlock())) {
                        schistBlocks++;
                    }
                }
            }
        }
    }

    private boolean passedSoFar() {
        return sandSourcesWithSand == 0 || sandSourcesWithOre > 0;
    }

    private void writeReport() {
        JsonObject root = new JsonObject();
        root.addProperty("start_cx", startCx);
        root.addProperty("start_cz", startCz);
        root.addProperty("scan_chunks", scanChunks);
        root.addProperty("patch_size", patchSize);
        root.addProperty("chunks_generated", chunksGenerated);
        root.addProperty("hot_dry_areas", areas.size());
        root.addProperty("sand_sources", sandSources);
        root.addProperty("sand_with_sand_layer", sandSourcesWithSand);
        root.addProperty("sand_with_ore", sandSourcesWithOre);
        root.addProperty("oil_sources", oilSources);
        root.addProperty("oil_with_ore", oilSourcesWithOre);
        root.addProperty("ore_cave_blocks", oreCaveBlocks);
        root.addProperty("schist_blocks", schistBlocks);
        root.addProperty("structure_starts", structureStarts.toString());
        root.add("biome_histogram", new GsonBuilder().create().toJsonTree(biomeHistogram));
        root.add("areas_report", areaReports);
        root.add("sand_without_ore", sandWithoutOre);
        root.add("oil_without_ore", oilWithoutOre);

        String json = new GsonBuilder().setPrettyPrinting().create().toJson(root);
        Path out = Paths.get("test-results", "world-survey_report.json");
        try {
            Files.createDirectories(out.getParent());
            Files.writeString(out, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            info("survey_write_failed", e.toString());
        }

        metric("sand_sources", sandSources);
        metric("sand_with_sand_layer", sandSourcesWithSand);
        metric("sand_with_ore", sandSourcesWithOre);
        metric("oil_sources", oilSources);
        metric("oil_with_ore", oilSourcesWithOre);
        metric("chunks_generated", chunksGenerated);
    }
}
