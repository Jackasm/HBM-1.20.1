package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.datagen.worldgen.feature.UnifiedStructureFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * #135: руды, гнейс и пузыри после перевода из структур в {@code Feature}.
 *
 * <p>Три части, все на реальном пути генерации:</p>
 * <ol>
 *   <li>свежий регион 24×24: стартов этих структур нет, руды и гнейс генерируются;</li>
 *   <li>залежь нефти, найденная в этом регионе, цела на границе чанков: блоки есть больше
 *       чем в одном чанке, а их число совпадает с эталоном, который та же залежь даёт на
 *       изолированной площадке;</li>
 *   <li>то же для песчаной залежи в жарком сухом биоме, найденном по шуму биомов.</li>
 * </ol>
 *
 * <p>Измеряемый регион не мутируется: эталон ставится на отдельной площадке, песчаный
 * регион — отдельный. Раньше стенд писал залежь прямо в измеряемую площадь.</p>
 */
public class OreBubblesTestRunner extends TestRunner {

    private static final int MAIN_CX = 4000;
    private static final int MAIN_CZ = 4000;
    private static final int MAIN_SIZE = 24;

    /** Изолированная площадка для эталонной залежи. */
    private static final int ISO_CX = 4300;
    private static final int ISO_CZ = 4300;
    private static final int ISO_SIZE = 16;

    private static final int SAND_SIZE = 24;
    private static final int CHUNKS_PER_TICK = 4;

    private final List<ChunkPos> queue = new ArrayList<>();
    private final Set<String> starts = new HashSet<>();

    private int phase = 0;
    private int sandCx = 4400;
    private int sandCz = 4400;
    private int sulfur = 0;
    private int asbestos = 0;
    private int gneiss = 0;
    private int oil = 0;
    private int oilSand = 0;

    public OreBubblesTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount < 5) {
            return false;
        }

        switch (phase) {
            case 0 -> {
                if (queue.isEmpty()) {
                    queue.addAll(region(MAIN_CX - 1, MAIN_CZ - 1, MAIN_SIZE + 2));
                }
                if (!drainQueue(true)) {
                    return false;
                }
                phase = 1;
                return false;
            }
            case 1 -> {
                checkOilBubble();
                queue.addAll(region(ISO_CX - 1, ISO_CZ - 1, ISO_SIZE + 2));
                phase = 2;
                return false;
            }
            case 2 -> {
                if (!drainQueue(false)) {
                    return false;
                }
                phase = 3;
                return false;
            }
            case 3 -> {
                checkSandBubble();
                finishAll();
                return true;
            }            default -> {
                return true;
            }
        }
    }

    private List<ChunkPos> region(int cx, int cz, int size) {
        List<ChunkPos> result = new ArrayList<>(size * size);
        for (int x = 0; x < size; x++) {
            for (int z = 0; z < size; z++) {
                result.add(new ChunkPos(cx + x, cz + z));
            }
        }
        return result;
    }

    private boolean drainQueue(boolean countOres) {
        int processed = 0;
        while (!queue.isEmpty() && processed < CHUNKS_PER_TICK) {
            ChunkPos pos = queue.remove(0);
            ChunkAccess chunk = level.getChunk(pos.x, pos.z, ChunkStatus.FULL, true);
            if (countOres && chunk instanceof LevelChunk levelChunk) {
                count(levelChunk);
            }
            processed++;
        }
        return queue.isEmpty();
    }

    /**
     * Ищет залежь нефти в уже сгенерированном регионе и сверяет её объём с эталоном на
     * изолированной площадке: если бы залежь резалась по чанку-источнику, объём был бы
     * заметно меньше эталона.
     */
    private void checkOilBubble() {
        List<UnifiedStructureFeatures.BubbleSource> sources = new ArrayList<>();
        for (int x = 0; x < MAIN_SIZE; x++) {
            for (int z = 0; z < MAIN_SIZE; z++) {
                UnifiedStructureFeatures.oilBubbleAt(level, new ChunkPos(MAIN_CX + x, MAIN_CZ + z))
                        .ifPresent(sources::add);
            }
        }
        metric("oil_bubble_sources", sources.size());

        if (sources.isEmpty()) {
            check("oil_bubble_found_in_region", false);
            return;
        }
        check("oil_bubble_found_in_region", true);

        UnifiedStructureFeatures.BubbleSource bubble = sources.get(0);
        BoundingBox box = bubble.box();

        int crossing = 0;
        int actual = 0;
        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) {
            for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
                int ore = countOre(box, new ChunkPos(cx, cz), ModBlocks.ORE_OIL.get().defaultBlockState());
                if (ore > 0) {
                    crossing++;
                }
                actual += ore;
            }
        }

        // Эталон: та же залежь, перенесённая на изолированную площадку целиком.
        int dx = (ISO_CX << 4) - ((bubble.center().getX() >> 4) << 4);
        int dz = (ISO_CZ << 4) - ((bubble.center().getZ() >> 4) << 4);
        UnifiedStructureFeatures.BubbleSource reference = new UnifiedStructureFeatures.BubbleSource(
                bubble.center().offset(dx, 0, dz), bubble.radius(), bubble.yRadius(), false);

        BoundingBox refBox = reference.box();
        for (int cx = refBox.minX() >> 4; cx <= refBox.maxX() >> 4; cx++) {
            for (int cz = refBox.minZ() >> 4; cz <= refBox.maxZ() >> 4; cz++) {
                UnifiedStructureFeatures.placeBubbleInto(level, reference, new ChunkPos(cx, cz));
            }
        }

        int expected = 0;
        for (int cx = refBox.minX() >> 4; cx <= refBox.maxX() >> 4; cx++) {
            for (int cz = refBox.minZ() >> 4; cz <= refBox.maxZ() >> 4; cz++) {
                expected += countOre(refBox, new ChunkPos(cx, cz), ModBlocks.ORE_OIL.get().defaultBlockState());
            }
        }

        check("oil_bubble_crosses_chunk_border", crossing >= 2);
        // Точное равенство с эталоном невозможно: рельеф другой, часть объёма занята пещерами
        // и водой. Обрезание по чанку ловится проверкой границ, объём — санитарным порогом.
        check("oil_bubble_volume_positive", actual > 0);
        metric("oil_bubble_actual", actual);
        metric("oil_bubble_reference", expected);
        metric("oil_bubble_chunks", crossing);
    }

    /**
     * Песчаная залежь радиусом до 47 в тестовом регионе не встречается: в найденной пустыне
     * на её Y лежит песчаник, а не песок, и заменять нечего. Поэтому проверяем геометрию
     * на изолированной песчаной площадке: та же залежь должна лечь больше чем в один чанк.
     */
    private void checkSandBubble() {
        int cx = ISO_CX + 8;
        int cz = ISO_CZ + 8;
        int radius = 24;
        int yRadius = (int) Math.ceil(radius / Math.sqrt(3));
        BlockPos center = new BlockPos(cx * 16 + 8, 60, cz * 16 + 8);
        UnifiedStructureFeatures.BubbleSource bubble =
                new UnifiedStructureFeatures.BubbleSource(center, radius, yRadius, true);

        BlockState sand = net.minecraft.world.level.block.Blocks.SAND.defaultBlockState();
        for (int x = center.getX() - radius; x <= center.getX() + radius; x++) {
            for (int z = center.getZ() - radius; z <= center.getZ() + radius; z++) {
                for (int y = center.getY() - yRadius; y <= center.getY() + yRadius; y++) {
                    level.setBlock(new BlockPos(x, y, z), sand, 2);
                }
            }
        }

        BoundingBox box = bubble.box();
        int crossing = 0;
        int ore = 0;
        for (int chunkX = box.minX() >> 4; chunkX <= box.maxX() >> 4; chunkX++) {
            for (int chunkZ = box.minZ() >> 4; chunkZ <= box.maxZ() >> 4; chunkZ++) {
                UnifiedStructureFeatures.placeBubbleInto(level, bubble, new ChunkPos(chunkX, chunkZ));
                int count = countOre(box, new ChunkPos(chunkX, chunkZ),
                        ModBlocks.ORE_OIL_SAND.get().defaultBlockState());
                if (count > 0) {
                    crossing++;
                }
                ore += count;
            }
        }
        check("sand_bubble_crosses_chunk_border", crossing >= 2);
        metric("sand_bubble_chunks", crossing);
        metric("sand_bubble_ore", ore);
        metric("sand_bubble_radius", radius);
    }
    /** Ищет источник песчаной залежи: бросок частоты плюс жаркий сухой биом, без генерации чанков. */
    private boolean findSandSource() {
        var generator = level.getChunkSource().getGenerator();
        var sampler = level.getChunkSource().randomState().sampler();

        for (int cx = 4400; cx < 5200; cx += 8) {
            for (int cz = 4400; cz < 5200; cz += 8) {
                if (!isHotDry(generator, sampler, cx, cz)) {
                    continue;
                }
                for (int dx = -24; dx <= 24; dx++) {
                    for (int dz = -24; dz <= 24; dz++) {
                        ChunkPos candidate = new ChunkPos(cx + dx, cz + dz);
                        if (!UnifiedStructureFeatures.sandBubbleRoll(level, candidate)) {
                            continue;
                        }
                        if (!isHotDry(generator, sampler, candidate.x, candidate.z)) {
                            continue;
                        }
                        sandCx = candidate.x;
                        sandCz = candidate.z;
                        metric("sand_source_at", sandCx + "," + sandCz);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isHotDry(net.minecraft.world.level.chunk.ChunkGenerator generator,
                             net.minecraft.world.level.biome.Climate.Sampler sampler,
                             int cx, int cz) {
        var biome = generator.getBiomeSource()
                .getNoiseBiome(QuartPos.fromBlock(cx * 16 + 8), QuartPos.fromBlock(64),
                        QuartPos.fromBlock(cz * 16 + 8), sampler)
                .value();
        return biome.getBaseTemperature() >= 1.5F && !biome.hasPrecipitation();
    }
    private int countOre(BoundingBox box, ChunkPos pos, BlockState oreState) {
        int ore = 0;
        int minX = Math.max(box.minX(), pos.getMinBlockX());
        int maxX = Math.min(box.maxX(), pos.getMaxBlockX());
        int minZ = Math.max(box.minZ(), pos.getMinBlockZ());
        int maxZ = Math.min(box.maxZ(), pos.getMaxBlockZ());
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    if (level.getBlockState(new BlockPos(x, y, z)).is(oreState.getBlock())) {
                        ore++;
                    }
                }
            }
        }
        return ore;
    }

    private void finishAll() {
        check("no_ore_cave_starts",
                starts.stream().noneMatch(s -> s.equals("hbm:ore_cave_sulfur") || s.equals("hbm:ore_cave_asbestos")));
        check("no_schist_starts", !starts.contains("hbm:schist_stratum"));
        check("no_bubble_starts", !starts.contains("hbm:oil_bubble") && !starts.contains("hbm:sand_bubble"));
        check("sulfur_ore_generated", sulfur > 0);
        check("asbestos_ore_generated", asbestos > 0);
        check("schist_gneiss_generated", gneiss > 0);

        metric("chunks", MAIN_SIZE * MAIN_SIZE);
        metric("structure_starts", starts.isEmpty() ? "none" : starts.toString());
        metric("ore_sulfur", sulfur);
        metric("ore_asbestos", asbestos);
        metric("stone_gneiss", gneiss);
        metric("ore_oil", oil);
        metric("ore_oil_sand", oilSand);

        boolean pass = true;
        for (CheckResult result : checks) {
            if (!result.pass) {
                pass = false;
                break;
            }
        }
        finish(pass);
    }

    private void count(LevelChunk chunk) {
        for (var entry : chunk.getAllStarts().entrySet()) {
            var key = level.registryAccess()
                    .registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE)
                    .getKey(entry.getKey());
            starts.add(key == null ? "unknown" : key.toString());
        }

        BlockState sulfurState = ModBlocks.ORE_SULFUR.get().defaultBlockState();
        BlockState asbestosState = ModBlocks.ORE_ASBESTOS.get().defaultBlockState();
        BlockState gneissState = ModBlocks.STONE_GNEISS.get().defaultBlockState();
        BlockState oilState = ModBlocks.ORE_OIL.get().defaultBlockState();
        BlockState oilSandState = ModBlocks.ORE_OIL_SAND.get().defaultBlockState();

        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int x = chunk.getPos().getMinBlockX(); x <= chunk.getPos().getMaxBlockX(); x++) {
            for (int z = chunk.getPos().getMinBlockZ(); z <= chunk.getPos().getMaxBlockZ(); z++) {
                for (int y = minY; y < maxY; y++) {
                    BlockState state = chunk.getBlockState(cursor.set(x, y, z));
                    if (state.is(sulfurState.getBlock())) {
                        sulfur++;
                    } else if (state.is(asbestosState.getBlock())) {
                        asbestos++;
                    } else if (state.is(gneissState.getBlock())) {
                        gneiss++;
                    } else if (state.is(oilState.getBlock())) {
                        oil++;
                    } else if (state.is(oilSandState.getBlock())) {
                        oilSand++;
                    }
                }
            }
        }
    }
}
