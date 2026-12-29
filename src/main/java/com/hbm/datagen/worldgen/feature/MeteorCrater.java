package com.hbm.datagen.worldgen.feature;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockUberConcrete;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.LongAdder;

/**
 * #144: shared impact geometry for falling and naturally generated meteorites.
 * It does not call explosion, damage entities, or generate the meteor's ore body.
 *
 * World-generation safety: never writes into an unavailable chunk and never
 * destroys an unbreakable block, fluid, existing meteor ore or BlockEntity.
 */
public final class MeteorCrater {

    public static final int RADIUS = 3;
    public static final int MAX_WOOD_DEPTH = 7;
    public static final int MAX_GROUND_SEARCH = 48;
    private static final int MAX_DISPLACED = 112;
    private static final int SCATTER_RADIUS = 7;

    public static final LongAdder CRATERS = new LongAdder();
    public static final LongAdder BLOCKS_CHECKED = new LongAdder();
    public static final LongAdder BLOCKS_EXCAVATED = new LongAdder();
    public static final LongAdder DEBRIS_PLACED = new LongAdder();
    public static final LongAdder ELAPSED_NANOS = new LongAdder();

    private MeteorCrater() {}

    public record Result(int checked, int excavated, int debrisPlaced, long nanos) {}

    /**
     * Descend through up to seven wooden blocks/leaves to the first solid
     * terrain or masonry below the meteor. Empty air does not count against
     * the wooden penetration limit; this prevents side-of-canopy contacts
     * (4x4 meteor collision box) from being treated as ground.
     *
     * @return world Y of terrain top, or Integer.MIN_VALUE on no valid surface.
     */
    public static int groundBelow(LevelAccessor level, int x, int topY, int z) {
        if (!level.hasChunk(x >> 4, z >> 4)) return Integer.MIN_VALUE;
        int wooded = 0;
        int bottom = Math.max(level.getMinBuildHeight(), topY - MAX_GROUND_SEARCH);
        for (int y = Math.min(topY, level.getMaxBuildHeight() - 1); y >= bottom; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.canBeReplaced()) continue;
            if (isWood(state)) {
                if (++wooded > MAX_WOOD_DEPTH) return Integer.MIN_VALUE;
                continue;
            }
            if (!state.getFluidState().isEmpty()) return Integer.MIN_VALUE;
            // Bedrock/indestructible masonry still stops the meteor; the
            // crater excavation separately refuses to destroy such blocks.
            return y;
        }
        return Integer.MIN_VALUE;
    }

    /** Select actual terrain instead of a random level inside tree leaves. */
    public static int surfaceY(LevelAccessor level, int x, int z) {
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
        return groundBelow(level, x, top, z);
    }

    /** Carves a narrow corridor through up to seven wooden layers per column. */
    public static int clearWoodCorridor(LevelAccessor level, int x, int topY, int groundY, int z) {
        int removed = 0;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int penetrated = 0;
                for (int y = topY; y > groundY && penetrated < MAX_WOOD_DEPTH; y--) {
                    if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) continue;
                    BlockPos pos = new BlockPos(x + dx, y, z + dz);
                    if (!inLoadedChunk(level, pos)) continue;
                    BlockState state = level.getBlockState(pos);
                    if (!isWood(state) || level.getBlockEntity(pos) != null) continue;
                    if (level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2)) removed++;
                    penetrated++;
                }
            }
        }
        return removed;
    }

    /**
     * Produces a shallow bowl in terrain. Centre excavation depth:
     * soil/sand/gravel/ores = 3, rock = 2, concrete = 1, wood = 7.
     * The depth falls towards the edge. Soil/stone debris and unstable
     * super-concrete fragments are scattered as actual blocks (bounded).
     */
    public static Result carve(LevelAccessor level, RandomSource random, int x, int y, int z) {
        long started = System.nanoTime();
        int checked = 0;
        int excavated = 0;
        List<BlockState> debris = new ArrayList<>(64);

        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > RADIUS * RADIUS) continue;
                BlockPos top = new BlockPos(x + dx, y, z + dz);
                if (!inLoadedChunk(level, top)) continue;

                // Sample the material of the first non-air block in this column.
                BlockState material = Blocks.AIR.defaultBlockState();
                for (int drop = 0; drop <= 3; drop++) {
                    BlockPos at = top.below(drop);
                    if (!inLoadedChunk(level, at)) continue;
                    checked++;
                    BlockState state = level.getBlockState(at);
                    if (!state.isAir() && !state.canBeReplaced()) {
                        material = state;
                        break;
                    }
                }
                if (material.isAir() || !material.getFluidState().isEmpty()) continue;

                int distance = (int) Math.floor(Math.sqrt(d2));
                int maxDepth = materialDepth(material);
                int depth = Math.max(1, maxDepth - distance);
                for (int down = 0; down < depth; down++) {
                    BlockPos at = top.below(down);
                    if (!inLoadedChunk(level, at)) continue;
                    checked++;
                    BlockState state = level.getBlockState(at);
                    if (!canExcavate(level, at, state)) continue;
                    if (level.setBlock(at, Blocks.AIR.defaultBlockState(), 2)) {
                        excavated++;
                        if (debris.size() < MAX_DISPLACED) {
                            BlockState fragment = debrisFrom(state);
                            if (fragment != null) debris.add(fragment);
                        }
                    }
                }
            }
        }

        int scattered = scatter(level, random, x, y, z, debris);
        long elapsed = System.nanoTime() - started;
        CRATERS.increment();
        BLOCKS_CHECKED.add(checked);
        BLOCKS_EXCAVATED.add(excavated);
        DEBRIS_PLACED.add(scattered);
        ELAPSED_NANOS.add(elapsed);
        if (Boolean.getBoolean("hbm.meteor.bench")) {
            System.out.println("HBM_METEOR_BENCH: checked=" + checked
                    + " excavated=" + excavated + " debris=" + scattered
                    + " elapsed_ns=" + elapsed);
        }
        return new Result(checked, excavated, scattered, elapsed);
    }

    /**
     * Fresh craters have scorched earth; old, naturally generated craters
     * regain a grass rim. Called after meteor-body generation to avoid
     * overwriting ore and meteor blocks.
     */
    public static void finishRim(LevelAccessor level, int x, int y, int z, boolean oldCrater) {
        BlockState rim = oldCrater
                ? Blocks.GRASS_BLOCK.defaultBlockState()
                : ModBlocks.DIRT_DEAD.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 < 10 || d2 > 16) continue;
                for (int dy = 1; dy >= -2; dy--) {
                    BlockPos at = new BlockPos(x + dx, y + dy, z + dz);
                    if (!inLoadedChunk(level, at)) break;
                    BlockState state = level.getBlockState(at);
                    // Old craters gradually grow grass even over exposed
                    // stone/sand rim; fresh impacts scorch existing soil.
                    boolean soil = state.is(BlockTags.DIRT) || state.is(Blocks.GRASS_BLOCK)
                            || state.is(ModBlocks.DIRT_DEAD.get())
                            || state.is(ModBlocks.WASTE_EARTH.get());
                    boolean erodedRock = oldCrater && (state.is(Blocks.STONE)
                            || state.is(Blocks.COBBLESTONE) || state.is(Blocks.GRAVEL)
                            || state.is(BlockTags.SAND) || state.is(Blocks.DEEPSLATE)
                            || state.is(Blocks.SANDSTONE));
                    if ((soil || erodedRock) && !state.hasBlockEntity()) {
                        BlockPos above = at.above();
                        if (inLoadedChunk(level, above)
                                && level.getBlockState(above).canBeReplaced()) {
                            level.setBlock(at, rim, 2);
                        }
                        break;
                    }
                    if (!state.isAir() && !state.canBeReplaced()) break;
                }
            }
        }
    }

    public static int materialDepth(BlockState state) {
        if (isWood(state)) return MAX_WOOD_DEPTH;
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (path.contains("concrete")) return 1;
        if (state.is(BlockTags.DIRT) || state.is(BlockTags.SAND)
                || state.is(Blocks.GRAVEL) || path.contains("_ore")
                || path.contains("gravel") || path.contains("sand")) return 3;
        return 2;
    }

    public static boolean isWood(BlockState state) {
        return state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)
                || state.is(BlockTags.PLANKS) || state.is(BlockTags.WOODEN_FENCES)
                || state.is(BlockTags.WOODEN_DOORS) || state.is(BlockTags.WOODEN_TRAPDOORS)
                || state.is(BlockTags.WOODEN_STAIRS) || state.is(BlockTags.WOODEN_SLABS);
    }

    private static boolean inLoadedChunk(LevelAccessor level, BlockPos pos) {
        return pos.getY() >= level.getMinBuildHeight()
                && pos.getY() < level.getMaxBuildHeight()
                && level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4);
    }

    private static boolean canExcavate(LevelAccessor level, BlockPos pos, BlockState state) {
        if (state.isAir() || state.canBeReplaced()
                || !state.getFluidState().isEmpty()
                || level.getBlockEntity(pos) != null
                // A meteor must not refresh an already damaged super-concrete
                // block to a new value or turn the strongest construction
                // material into freely collectible meteor fragments.
                || state.is(ModBlocks.CONCRETE_SUPER.get())) return false;
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0 || hardness >= 10_000) return false;
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return !path.contains("meteor");
    }

    /**
     * A destroyed concrete block becomes a heavily damaged (DAMAGE=15)
     * super-concrete fragment. BlockUberConcrete naturally ages that state
     * into CONCRETE_SUPER_BROKEN, unlike new undamaged fortification.
     *
     * Existing broken super-concrete stays broken; existing intact
     * super-concrete is protected in canExcavate. Wood and leaves vanish
     * without drops. Each fragment consumes one excavated block: no duplication.
     */
    private static BlockState debrisFrom(BlockState state) {
        if (isWood(state) || state.hasBlockEntity()) return null;
        if (state.is(ModBlocks.CONCRETE_SUPER_BROKEN.get())) return state;
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (path.contains("concrete") && !path.contains("powder")) {
            return ModBlocks.CONCRETE_SUPER.get().defaultBlockState()
                    .setValue(BlockUberConcrete.DAMAGE, 15);
        }
        if (state.is(BlockTags.DIRT) || state.is(BlockTags.SAND)
                || state.is(Blocks.GRAVEL) || path.contains("_ore")
                || path.contains("stone") || path.contains("deepslate")
                || path.contains("tuff")) return state;
        return null;
    }

    private static int scatter(LevelAccessor level, RandomSource rand, int x, int y, int z,
                               List<BlockState> displaced) {
        if (displaced.isEmpty()) return 0;
        List<BlockPos> sites = new ArrayList<>();
        for (int dx = -SCATTER_RADIUS; dx <= SCATTER_RADIUS; dx++) {
            for (int dz = -SCATTER_RADIUS; dz <= SCATTER_RADIUS; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 < 25 || d2 > SCATTER_RADIUS * SCATTER_RADIUS) continue;
                sites.add(new BlockPos(x + dx, y, z + dz));
            }
        }
        // Fisher-Yates with worldgen's deterministic RandomSource.
        for (int i = sites.size() - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            BlockPos swap = sites.get(i);
            sites.set(i, sites.get(j));
            sites.set(j, swap);
        }

        int nextSite = 0;
        int placed = 0;
        for (BlockState block : displaced) {
            while (nextSite < sites.size()) {
                BlockPos site = sites.get(nextSite++);
                int ground = groundBelow(level, site.getX(), site.getY() + 4, site.getZ());
                if (ground == Integer.MIN_VALUE || ground < y - 5 || ground > y + 4) continue;
                BlockPos drop = new BlockPos(site.getX(), ground + 1, site.getZ());
                if (!inLoadedChunk(level, drop)) continue;
                BlockState present = level.getBlockState(drop);
                if (!present.canBeReplaced() || !present.getFluidState().isEmpty()) continue;
                if (level.setBlock(drop, block, 2)) placed++;
                break;
            }
            if (nextSite >= sites.size()) break;
        }
        return placed;
    }
}
