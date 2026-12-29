package com.hbm.datagen.worldgen.feature;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.datagen.worldgen.structure.OilBubblePiece;
import com.hbm.datagen.worldgen.structure.pieces.OreVeinPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Рудные жилы, стратиграфия и пузырьковые залежи как {@link Feature}, а не структуры (#135).
 *
 * <p>В 1.7.10 это декораторы: попытка на каждый чанк. В порте они были структурами со
 * {@code spacing=1}, то есть давали {@code StructureStart} в каждом чанке — лишний NBT на
 * диске и в памяти, а кусок с боксом от центра чанка вызывал {@code postProcess} четыре
 * раза.</p>
 *
 * <p>Залежи больше самого чанка, поэтому одного прохода на чанк мало: при генерации чанка
 * детерминированно пересчитываются источники в окрестности максимального радиуса, и в
 * текущий чанк пишется только пересечение. Так соседние чанки видят одну и ту же залежь,
 * а {@code StructureStart} не нужны.</p>
 */
public final class UnifiedStructureFeatures {

    /** Широкий песчаный пузырь: радиус до 47 блоков, значит окрестность — 3 чанка. */
    private static final int MAX_BUBBLE_RADIUS = 48;

    private UnifiedStructureFeatures() {
    }

    private static BoundingBox chunkBox(WorldGenLevel level, ChunkPos chunkPos) {
        return new BoundingBox(
                chunkPos.getMinBlockX(), level.getMinBuildHeight(), chunkPos.getMinBlockZ(),
                chunkPos.getMaxBlockX(), level.getMaxBuildHeight() - 1, chunkPos.getMaxBlockZ());
    }

    /** Источник залежи: детерминированно выводится из сида мира и позиции чанка-источника. */
    public record BubbleSource(BlockPos center, int radius, int yRadius, boolean sand) {

        public BoundingBox box() {
            return new BoundingBox(
                    center.getX() - radius, center.getY() - yRadius, center.getZ() - radius,
                    center.getX() + radius, center.getY() + yRadius, center.getZ() + radius);
        }
    }

    /**
     * Считает залежь для чанка-источника. Один и тот же результат получают и сам чанк,
     * и любой сосед, который пересчитывает окрестность.
     */
    public static Optional<BubbleSource> oilBubbleAt(WorldGenLevel level, ChunkPos source) {
        RandomSource rand = RandomSource.create(bubbleSeed(level, source, 0x0L));
        BlockPos biomePos = new BlockPos(source.getMinBlockX() + 8, 64, source.getMinBlockZ() + 8);
        Biome biome = level.getBiome(biomePos).value();
        boolean hotDry = biome.getBaseTemperature() >= 2.0F && !biome.hasPrecipitation();

        int frequency = hotDry ? Math.max(1, WorldConfig.OIL_SPAWN / 3) : WorldConfig.OIL_SPAWN;
        if (frequency <= 0 || rand.nextInt(frequency) != 0) {
            return Optional.empty();
        }

        int x = source.getMinBlockX() + 8;
        int z = source.getMinBlockZ() + 8;
        int y = 15 + rand.nextInt(25);
        int radius = 8 + rand.nextInt(8);

        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;
        int clampedY = Math.min(Math.max(y, minY + radius), maxY - radius);
        return Optional.of(new BubbleSource(new BlockPos(x, clampedY, z), radius, radius, false));
    }

    /** Бросок частоты песчаной залежи: 1/200, отдельно от биома — чтобы искать источник без генерации. */
    public static boolean sandBubbleRoll(WorldGenLevel level, ChunkPos source) {
        return RandomSource.create(bubbleSeed(level, source, 0x5A5D)).nextInt(200) == 0;
    }

    /** Песчаная залежь: только жаркие сухие биомы, 1/200 чанков. */
    public static Optional<BubbleSource> sandBubbleAt(WorldGenLevel level, ChunkPos source) {
        RandomSource rand = RandomSource.create(bubbleSeed(level, source, 0x5A5D));
        if (rand.nextInt(200) != 0) {
            return Optional.empty();
        }

        BlockPos biomePos = new BlockPos(source.getMinBlockX() + 8, 64, source.getMinBlockZ() + 8);
        Biome biome = level.getBiome(biomePos).value();
        if (!(biome.getBaseTemperature() >= 1.5F && !biome.hasPrecipitation())) {
            return Optional.empty();
        }

        int x = source.getMinBlockX() + 8;
        int z = source.getMinBlockZ() + 8;
        int y = 56 + rand.nextInt(16);
        int radius = 16 + rand.nextInt(32);
        int yRadius = (int) Math.ceil(radius / Math.sqrt(3));

        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;
        int clampedY = Math.min(Math.max(y, minY + yRadius), maxY - yRadius);
        return Optional.of(new BubbleSource(new BlockPos(x, clampedY, z), radius, yRadius, true));
    }

    private static long bubbleSeed(WorldGenLevel level, ChunkPos source, long salt) {
        return level.getSeed() ^ source.toLong() ^ salt;
    }

    /**
     * Дорисовывает в чанк ту часть залежи, которая в него попадает.
     * Публичный, чтобы стенд мог проверить одну и ту же залежь в разных чанках.
     */
    public static boolean placeBubbleInto(WorldGenLevel level, BubbleSource bubble, ChunkPos chunkPos) {
        BoundingBox chunkBox = chunkBox(level, chunkPos);
        if (!bubble.box().intersects(chunkBox)) {
            return false;
        }

        BlockState target = bubble.sand() ? Blocks.SAND.defaultBlockState() : Blocks.STONE.defaultBlockState();
        BlockState place = bubble.sand()
                ? ModBlocks.ORE_OIL_SAND.get().defaultBlockState()
                : ModBlocks.ORE_OIL.get().defaultBlockState();
        RandomSource rand = RandomSource.create(bubble.center().asLong() ^ 0x5DEECE66DL);

        new OilBubblePiece(bubble.box(), bubble.center(), bubble.radius(),
                target, place, bubble.sand(), false, bubble.sand()).generate(level, rand, chunkBox);
        return true;
    }

    /**
     * Дорисовывает в текущий чанк все залежи, чьи источники лежат в окрестности.
     * Рандом генерации выводится из центра залежи, поэтому части одной залежи в разных
     * чанках считаются одинаково.
     */
    private static boolean placeBubbles(WorldGenLevel level, ChunkPos chunkPos, boolean sand) {
        int chunkRadius = (MAX_BUBBLE_RADIUS + 15) / 16;
        boolean placed = false;

        for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
            for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
                ChunkPos source = new ChunkPos(chunkPos.x + dx, chunkPos.z + dz);
                Optional<BubbleSource> candidate = sand ? sandBubbleAt(level, source) : oilBubbleAt(level, source);
                if (candidate.isPresent() && placeBubbleInto(level, candidate.get(), chunkPos)) {
                    placed = true;
                }
            }
        }
        return placed;
    }

    /** Рудная пещера: сера или асбест, как {@code OreCaveStructure} до #135. */
    public static class OreCave extends Feature<NoneFeatureConfiguration> {

        private final String caveType;

        public OreCave(String caveType) {
            super(NoneFeatureConfiguration.CODEC);
            this.caveType = caveType;
        }

        @Override
        public boolean place(@NotNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            var chunkPos = new net.minecraft.world.level.ChunkPos(context.origin());
            var rand = context.random();

            int minY = 5;
            int maxY = 55;
            BoundingBox box = new BoundingBox(
                    chunkPos.getMinBlockX(), minY, chunkPos.getMinBlockZ(),
                    chunkPos.getMaxBlockX(), maxY, chunkPos.getMaxBlockZ());

            long seed = bubbleSeed(level, chunkPos, (long) caveType.hashCode());

            int yLevel = 30;
            int maxRange = 4;
            double scale = 0.01;
            double threshold = 0.15;

            BlockState ore;
            BlockState fluid = Blocks.AIR.defaultBlockState();
            BlockState stalactite;
            BlockState stalagmite;

            if ("asbestos".equals(caveType)) {
                threshold = 0.25;
                yLevel = 25;
                ore = ModBlocks.ORE_ASBESTOS.get().defaultBlockState();
                stalactite = ModBlocks.STALACTITE_ASBESTOS.get().defaultBlockState();
                stalagmite = ModBlocks.STALAGMITE_ASBESTOS.get().defaultBlockState();
            } else {
                ore = ModBlocks.ORE_SULFUR.get().defaultBlockState();
                stalactite = ModBlocks.STALACTITE_SULFUR.get().defaultBlockState();
                stalagmite = ModBlocks.STALAGMITE_SULFUR.get().defaultBlockState();
            }

            new OreVeinPiece(box, seed, yLevel, maxRange, threshold, scale, ore, fluid, stalactite, stalagmite)
                    .generate(level, rand, box);
            return true;
        }
    }

    /** Стратиграфия гнейса. */
    public static class Schist extends Feature<NoneFeatureConfiguration> {

        public Schist() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(@NotNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            var chunkPos = new net.minecraft.world.level.ChunkPos(context.origin());

            BoundingBox box = new BoundingBox(
                    chunkPos.getMinBlockX(), 20, chunkPos.getMinBlockZ(),
                    chunkPos.getMaxBlockX(), 40, chunkPos.getMaxBlockZ());

            long seed = bubbleSeed(level, chunkPos, 4444444L);
            new OreVeinPiece(box, seed, 30, 4, 0.3, 0.01)
                    .generate(level, context.random(), box);
            return true;
        }
    }

    /** Нефтяная залежь: эллипсоид из ORE_OIL, 1/100 чанков (в жарких сухих — 1/33). */
    public static class OilBubble extends Feature<NoneFeatureConfiguration> {

        public OilBubble() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(@NotNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
            return placeBubbles(context.level(), new ChunkPos(context.origin()), false);
        }
    }

    /** Песчаная нефтяная залежь: только жаркие сухие биомы, 1/200 чанков. */
    public static class SandBubble extends Feature<NoneFeatureConfiguration> {

        public SandBubble() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(@NotNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
            return placeBubbles(context.level(), new ChunkPos(context.origin()), true);
        }
    }
}
