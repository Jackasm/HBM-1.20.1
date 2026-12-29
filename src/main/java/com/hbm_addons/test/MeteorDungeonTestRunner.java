package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.datagen.worldgen.structure.pieces.ConformingNBTStructurePiece;
import com.hbm.datagen.worldgen.structure.pieces.NBTStructurePiece;
import com.hbm.items.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.hbm.util.ResLocation.ResLocation;

public final class MeteorDungeonTestRunner extends TestRunner {
    private final List<ChunkPos> placementChunks = new ArrayList<>();
    private StructureStart start;
    private ConformingNBTStructurePiece spike;
    private ChunkPos origin;
    private int cursor;
    private boolean layoutValid;

    public MeteorDungeonTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (start == null) return prepare(server);
        if (cursor < placementChunks.size()) {
            placeChunk(placementChunks.get(cursor++));
            return false;
        }
        verifyPlacement();
        return true;
    }

    private boolean prepare(MinecraftServer server) {
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var structure = registry.get(ResLocation("meteor_dungeon"));
        check("structure_registered", structure != null);
        if (structure == null) {
            finish(false);
            return true;
        }

        var chunks = level.getChunkSource();
        var generator = chunks.getGenerator();
        origin = new ChunkPos(level.getSharedSpawnPos());
        var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        boolean biomeRule = true;
        for (var entry : Map.of(Biomes.FOREST, true, Biomes.DARK_FOREST, true, Biomes.PLAINS, true,
                Biomes.OCEAN, false, Biomes.RIVER, false, Biomes.SWAMP, false,
                Biomes.MANGROVE_SWAMP, false).entrySet()) {
            var biomeSource = new FixedBiomeSource(biomes.getHolderOrThrow(entry.getKey()));
            boolean valid = structure.generate(level.registryAccess(), generator, biomeSource,
                    chunks.randomState(), server.getStructureManager(), level.getSeed(), origin, 0,
                    level, biome -> true).isValid();
            biomeRule &= valid == entry.getValue();
        }
        check("surface_biome_rule", biomeRule);
        start = structure.generate(level.registryAccess(), generator, generator.getBiomeSource(),
                chunks.randomState(), server.getStructureManager(), level.getSeed(), origin, 0, level, biome -> true);
        check("valid_start", start.isValid());
        if (!start.isValid()) {
            finish(false);
            return true;
        }

        var pieces = start.getPieces();
        boolean countValid = pieces.size() > 5 && pieces.size() <= 1024;
        boolean coreAtY = pieces.get(0) instanceof NBTStructurePiece && pieces.get(0).getBoundingBox().minY() == 32;
        spike = pieces.stream().filter(ConformingNBTStructurePiece.class::isInstance)
                .map(ConformingNBTStructurePiece.class::cast).findFirst().orElse(null);
        check("piece_count", countValid);
        check("core_y_32", coreAtY);
        check("surface_spike", spike != null);

        BoundingBox bounds = start.getBoundingBox();
        int layoutsInRange = 0;
        for (int i = 0; i < 16; i++) {
            StructureStart sample = structure.generate(level.registryAccess(), generator, generator.getBiomeSource(),
                    chunks.randomState(), server.getStructureManager(), level.getSeed() + i, origin, 0,
                    level, biome -> true);
            if (sample.isValid() && isWithinReferences(sample.getBoundingBox())) layoutsInRange++;
        }
        metric("layouts_within_vanilla_references", layoutsInRange);
        check("vanilla_reference_radius", layoutsInRange == 16);
        boolean trapLoot = trapChestHasOriginalLoot(server);
        check("trap_chest_original_inventory", trapLoot);
        for (int x = bounds.minX() >> 4; x <= bounds.maxX() >> 4; x++) {
            for (int z = bounds.minZ() >> 4; z <= bounds.maxZ() >> 4; z++) {
                placementChunks.add(new ChunkPos(x, z));
            }
        }
        layoutValid = biomeRule && countValid && coreAtY && spike != null && layoutsInRange == 16 && trapLoot;
        metric("pieces", pieces.size());
        return false;
    }

    private boolean isWithinReferences(BoundingBox bounds) {
        return Math.abs((bounds.minX() >> 4) - origin.x) <= 8
                && Math.abs((bounds.maxX() >> 4) - origin.x) <= 8
                && Math.abs((bounds.minZ() >> 4) - origin.z) <= 8
                && Math.abs((bounds.maxZ() >> 4) - origin.z) <= 8;
    }

    private boolean trapChestHasOriginalLoot(MinecraftServer server) {
        var template = server.getStructureManager().get(ResLocation("meteor_dungeon/room10/headloot/loot-trap"));
        if (template.isEmpty()) return false;
        var chests = template.get().filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.TRAPPED_CHEST);
        if (chests.size() != 1 || chests.get(0).nbt() == null) return false;
        var items = NonNullList.withSize(27, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(chests.get(0).nbt(), items);
        Map<Integer, Item> expected = Map.ofEntries(
                Map.entry(0, Items.REDSTONE_TORCH), Map.entry(3, ModItems.FRAGMENT_LANTHANIUM.get()),
                Map.entry(5, ModItems.FRAGMENT_BORON.get()), Map.entry(8, Items.REDSTONE_TORCH),
                Map.entry(9, Items.REDSTONE_TORCH), Map.entry(12, ModItems.NUGGET_MERCURY.get()),
                Map.entry(14, ModItems.NUGGET_MERCURY.get()), Map.entry(17, Items.REDSTONE_TORCH),
                Map.entry(18, Items.REDSTONE_TORCH), Map.entry(22, ModItems.PIPE_IRON.get()),
                Map.entry(26, Items.REDSTONE_TORCH));
        for (int slot = 0; slot < items.size(); slot++) {
            Item item = expected.get(slot);
            ItemStack stack = items.get(slot);
            if (item == null ? !stack.isEmpty() : !stack.is(item) || stack.getCount() != 1) return false;
        }
        return true;
    }

    private void placeChunk(ChunkPos chunk) {
        level.getChunk(chunk.x, chunk.z);
        start.placeInChunk(level, level.structureManager(), level.getChunkSource().getGenerator(),
                RandomSource.create(94 ^ chunk.toLong()),
                new BoundingBox(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ(),
                        chunk.getMaxBlockX(), level.getMaxBuildHeight() - 1, chunk.getMaxBlockZ()), chunk);
    }

    private void verifyPlacement() {
        int bricks = 0;
        for (BlockPos pos : BlockPos.betweenClosed(origin.getMinBlockX(), 32, origin.getMinBlockZ(),
                origin.getMaxBlockX(), 37, origin.getMaxBlockZ())) {
            var state = level.getBlockState(pos);
            if (state.is(ModBlocks.METEOR_BRICK.get()) || state.is(ModBlocks.METEOR_BRICK_MOSSY.get())
                    || state.is(ModBlocks.METEOR_BRICK_CRACKED.get())) bricks++;
        }
        int spikeBlocks = 0;
        if (spike != null) {
            for (var entry : spike.layout(level).blocks().entrySet()) {
                BlockPos world = spike.localToWorld(entry.getKey());
                if (world != null && !entry.getValue().isAir()
                        && level.getBlockState(world).is(entry.getValue().getBlock())) spikeBlocks++;
            }
        }
        metric("placement_chunks", placementChunks.size());
        metric("surface_spike_blocks", spikeBlocks);
        metric("core_bricks_in_start_chunk", bricks);
        check("core_template_placed", bricks > 0);
        check("surface_spike_placed", spikeBlocks > 0);
        finish(layoutValid && bricks > 0 && spikeBlocks > 0);
    }
}
