package com.hbm.datagen.worldgen.structure;

import com.google.gson.Gson;
import com.hbm.config.StructureConfig;
import com.hbm.datagen.worldgen.structure.pieces.ConformingNBTStructurePiece;
import com.hbm.datagen.worldgen.structure.pieces.NBTStructurePiece;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class MeteorDungeonStructure extends Structure {
    public static final Codec<MeteorDungeonStructure> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(StructureSettings.CODEC.fieldOf("settings").forGetter(s -> s.settings))
                    .apply(instance, MeteorDungeonStructure::new));

    private static final int CORE_Y = 32;
    private static final int SIZE_LIMIT = 128;
    private static final int RANGE_LIMIT = 128;
    private static final int HARD_LIMIT = 1024;
    private static final int REFERENCE_CHUNKS = 8;
    private static final String SPIKE = "meteor-spike";
    private static final Rotation[] ROTATIONS = Rotation.values();
    private static final String ROOM = "room10/room-";
    private static final String HEAD = "room10/headloot/loot-";
    private static final Map<String, Pool> POOLS = Map.of(
            "spike", new Pool(null, List.of(new Entry(SPIKE, 1))),
            "default", new Pool("fallback", List.of(new Entry("meteor-corner", 2),
                    new Entry("meteor-t", 3), new Entry("meteor-stairs", 1),
                    new Entry(ROOM + "base-thru", 3), new Entry(ROOM + "base-end", 4))),
            "10room", pool("roomback", ROOM, "basic", "balcony", "dragon", "ladder",
                    "ooze", "split", "stairs", "triple"),
            "3x3loot", pool("3x3loot", "loot3x3/meteor-3-", "bale", "blank", "block", "crab",
                    "crab-tesla", "crate", "dirt", "lead", "ooze", "pillar", "star", "tesla",
                    "book", "mku", "statue", "glow"),
            "headloot", pool("headback", HEAD, "chest", "tesla", "trap", "crate-crab"),
            "fallback", pool(null, "meteor-", "fallback"),
            "roomback", pool(null, ROOM, "fallback"),
            "headback", pool(null, HEAD, "fallback"));
    private static final Map<String, Template> TEMPLATES = loadTemplates();

    private final StructureSettings settings;

    public MeteorDungeonStructure(StructureSettings settings) {
        super(settings);
        this.settings = settings;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (!StructureConfig.isGenerationAllowed("meteor_dungeon")) return Optional.empty();
        int x = context.chunkPos().getMinBlockX();
        int z = context.chunkPos().getMinBlockZ();
        int surface = height(context, x, z, Heightmap.Types.WORLD_SURFACE_WG);
        var biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(surface),
                QuartPos.fromBlock(z), context.randomState().sampler());
        // В 1.7.10 допуск определялся базовой высотой биома, а не наличием
        // листвы или жидкости в колонке. Океаны, реки и болота имели отрицательную высоту.
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER)
                || biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) return Optional.empty();

        BlockPos core = new BlockPos(x, CORE_Y, z);
        List<Placed> layout = assemble(core, context.random(), context.heightAccessor().getMinBuildHeight(),
                context.heightAccessor().getMaxBuildHeight());
        return Optional.of(new GenerationStub(core, builder -> {
            for (Placed piece : layout) addPiece(context, builder, piece);
        }));
    }

    private static List<Placed> assemble(BlockPos root, RandomSource random, int minY, int maxY) {
        ChunkPos originChunk = new ChunkPos(root);
        // За пределами этих чанков ваниль не создаёт ссылки на старт структуры.
        BoundingBox placementBounds = new BoundingBox(
                (originChunk.x - REFERENCE_CHUNKS) * 16, minY, (originChunk.z - REFERENCE_CHUNKS) * 16,
                (originChunk.x + REFERENCE_CHUNKS + 1) * 16 - 1, maxY - 1,
                (originChunk.z + REFERENCE_CHUNKS + 1) * 16 - 1);
        List<Placed> pieces = new ArrayList<>();
        List<Placed> queue = new ArrayList<>();
        Placed core = new Placed(TEMPLATES.get("meteor-core"), root, random.nextInt(4), null, 0);
        pieces.add(core);
        queue.add(core);
        while (!queue.isEmpty() && pieces.size() < HARD_LIMIT) {
            queue.sort(Comparator.comparingInt(Placed::priority).reversed());
            int equal = 1;
            while (equal < queue.size() && queue.get(equal).priority == queue.get(0).priority) equal++;
            Placed parent = queue.remove(random.nextInt(equal));
            BlockPos center = parent.bounds().getCenter();
            int distance = Math.max(Math.abs(center.getX() - root.getX()), Math.abs(center.getZ() - root.getZ()));
            boolean closing = pieces.size() >= SIZE_LIMIT || distance >= RANGE_LIMIT;
            List<Connector> ports = new ArrayList<>(List.of(parent.template.connectors));
            shuffle(ports, random);
            ports.sort(Comparator.comparingInt(Connector::selectionPriority).reversed());
            for (Connector port : ports) {
                if (port == parent.incoming || pieces.size() >= HARD_LIMIT) continue;
                Pool pool = POOLS.get(port.pool);
                Direction direction = ROTATIONS[parent.rotation].rotate(Direction.byName(port.facing));
                BlockPos target = parent.origin.offset(transform(pos(port.pos), parent.rotation)).relative(direction);
                if (!closing) {
                    Placed child = choose(pool, port, direction, target, parent, pieces, placementBounds, random, true);
                    if (child != null) {
                        pieces.add(child);
                        queue.add(child);
                        continue;
                    }
                    if (pieces.stream().anyMatch(p -> p != parent && p.bounds().isInside(target))) continue;
                }
                if (pool.fallback != null) {
                    Placed end = choose(POOLS.get(pool.fallback), port, direction, target, parent, pieces,
                            placementBounds, random, false);
                    if (end != null) pieces.add(end);
                }
            }
        }
        return pieces;
    }

    private static Placed choose(Pool pool, Connector outgoing, Direction direction, BlockPos target,
                                 Placed parent, List<Placed> pieces, BoundingBox placementBounds,
                                 RandomSource random, boolean checkBounds) {
        List<Entry> remaining = new ArrayList<>(pool.entries);
        while (!remaining.isEmpty()) {
            int roll = random.nextInt(remaining.stream().mapToInt(Entry::weight).sum());
            int index = 0;
            while (roll >= remaining.get(index).weight) roll -= remaining.get(index++).weight;
            Template template = TEMPLATES.get(remaining.remove(index).template);
            List<Connector> compatible = List.of(template.connectors).stream()
                    .filter(c -> outgoing.target.equals(c.name))
                    .filter(c -> {
                        Direction face = Direction.byName(c.facing);
                        return direction.getAxis().isVertical() ? face == direction.getOpposite()
                                : face.getAxis().isHorizontal();
                    }).toList();
            if (compatible.isEmpty()) continue;
            Connector incoming = compatible.get(random.nextInt(compatible.size()));
            int rotation = parent.rotation;
            if (direction.getAxis().isHorizontal()) {
                Direction face = Direction.byName(incoming.facing);
                rotation = IntStream.range(0, 4)
                        .filter(r -> ROTATIONS[r].rotate(face) == direction.getOpposite())
                        .findFirst().orElseThrow();
            } else if (outgoing.roll) {
                rotation = random.nextInt(4);
            }
            Placed result = new Placed(template, target.subtract(transform(pos(incoming.pos), rotation)),
                    rotation, incoming, outgoing.placementPriority);
            BoundingBox box = result.bounds();
            if (!placementBounds.isInside(new BlockPos(box.minX(), box.minY(), box.minZ()))
                    || !placementBounds.isInside(new BlockPos(box.maxX(), box.maxY(), box.maxZ()))) continue;
            if (!checkBounds || pieces.stream().noneMatch(p -> p != parent && p.bounds().intersects(box))) return result;
        }
        return null;
    }

    private static void addPiece(GenerationContext context, StructurePiecesBuilder builder, Placed piece) {
        String path = "meteor_dungeon/" + piece.template.template;
        if (!SPIKE.equals(piece.template.template)) {
            builder.addPiece(new NBTStructurePiece(context.structureTemplateManager(), path, piece.origin, piece.rotation));
            return;
        }
        // Шаблон шпиля хранится без поворота вокруг центра. Готовим выборку в координатах
        // уже повёрнутого шаблона, затем компенсируем поворот вокруг центра в типе куска.
        BoundingBox box = piece.bounds();
        int sx = box.getXSpan(), sz = box.getZSpan();
        int[] heights = new int[sx * sz];
        for (int dx = 0; dx < sx; dx++) {
            for (int dz = 0; dz < sz; dz++) {
                heights[dx * sz + dz] = height(context, box.minX() + dx, box.minZ() + dz,
                        Heightmap.Types.OCEAN_FLOOR_WG);
            }
        }
        BlockPos size = pos(piece.template.size);
        BlockPos pivot = new BlockPos(size.getX() / 2, 0, size.getZ() / 2);
        BlockPos pivotOffset = StructureTemplate.transform(BlockPos.ZERO, Mirror.NONE, ROTATIONS[piece.rotation], pivot);
        builder.addPiece(new ConformingNBTStructurePiece(context.structureTemplateManager(), path,
                piece.origin.subtract(pivotOffset), piece.rotation, -3, sx, sz, heights, true));
    }

    private static int height(GenerationContext context, int x, int z, Heightmap.Types heightmap) {
        return context.chunkGenerator().getBaseHeight(x, z, heightmap, context.heightAccessor(), context.randomState());
    }

    private static <T> void shuffle(List<T> values, RandomSource random) {
        for (int i = values.size() - 1; i > 0; i--) {
            java.util.Collections.swap(values, i, random.nextInt(i + 1));
        }
    }

    private static Pool pool(String fallback, String prefix, String... names) {
        return new Pool(fallback, java.util.Arrays.stream(names).map(name -> new Entry(prefix + name, 1)).toList());
    }

    private static Map<String, Template> loadTemplates() {
        var stream = Objects.requireNonNull(MeteorDungeonStructure.class.getResourceAsStream(
                "/data/hbm/meteor_dungeon_connectors.json"));
        Template[] templates = new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), Template[].class);
        return List.of(templates).stream().collect(Collectors.toUnmodifiableMap(Template::template, Function.identity()));
    }

    private static BlockPos pos(int[] values) {
        return new BlockPos(values[0], values[1], values[2]);
    }

    private static BlockPos transform(BlockPos position, int rotation) {
        return StructureTemplate.transform(position, Mirror.NONE, ROTATIONS[rotation], BlockPos.ZERO);
    }

    @Override
    public StructureType<?> type() {
        return ModStructureTypes.METEOR_DUNGEON.get();
    }

    private record Entry(String template, int weight) {}
    private record Pool(String fallback, List<Entry> entries) {}
    private record Template(String template, int[] size, Connector[] connectors) {}
    private record Connector(int[] pos, String facing, String name, String target, String pool,
                             boolean roll, int placementPriority, int selectionPriority) {}
    private record Placed(Template template, BlockPos origin, int rotation, Connector incoming, int priority) {
        BoundingBox bounds() {
            BlockPos end = origin.offset(transform(pos(template.size).offset(-1, -1, -1), rotation));
            return BoundingBox.fromCorners(origin, end);
        }
    }
}
