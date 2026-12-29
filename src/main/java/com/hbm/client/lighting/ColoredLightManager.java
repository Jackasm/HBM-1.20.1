package com.hbm.client.lighting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

/** Client-thread source discovery; chunk build threads see only immutable snapshots. */
@Mod.EventBusSubscriber(value = Dist.CLIENT)
public final class ColoredLightManager {
    private static final int SCAN_RADIUS = 3;
    private static final int MAX_SOURCES = 32;
    private static final int UPDATE_INTERVAL = 20;
    private static volatile ColoredLightField field = ColoredLightField.empty();
    private static ClientLevel world;
    private static int ticks;

    private ColoredLightManager() {}

    public static ColoredLightField snapshot() {
        return field;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (world != level) {
            world = level;
            field = ColoredLightField.empty();
            ticks = UPDATE_INTERVAL;
        }
        if (level == null || mc.player == null) return;
        if (++ticks < UPDATE_INTERVAL) return;
        ticks = 0;

        BlockPos center = mc.player.blockPosition();
        int cx = center.getX() >> 4, cz = center.getZ() >> 4;
        var sources = new ArrayList<BlockPos>();
        for (int x = cx - SCAN_RADIUS; x <= cx + SCAN_RADIUS; x++) {
            for (int z = cz - SCAN_RADIUS; z <= cz + SCAN_RADIUS; z++) {
                var chunk = level.getChunkSource().getChunk(x, z, ChunkStatus.FULL, false);
                if (chunk == null) continue;
                for (BlockPos pos : chunk.getBlockEntities().keySet()) {
                    if (ColoredLampLight.isSource(level.getBlockState(pos))) sources.add(pos.immutable());
                }
            }
        }
        sources.sort(Comparator.<BlockPos>comparingDouble(center::distSqr)
                .thenComparingInt(BlockPos::getX).thenComparingInt(BlockPos::getY).thenComparingInt(BlockPos::getZ));
        ColoredLightField next = ColoredLampLight.snapshot(level,
                sources.subList(0, Math.min(MAX_SOURCES, sources.size())));
        ColoredLightField old = field;
        if (old.cells().equals(next.cells())) return;
        field = next;
        Set<SectionPos> dirty = new HashSet<>();
        old.cells().forEach((cell, rgb) -> {
            if (next.rgb(cell) != rgb) mark(dirty, cell);
        });
        next.cells().forEach((cell, rgb) -> {
            if (old.rgb(cell) != rgb) mark(dirty, cell);
        });
        for (SectionPos section : dirty) {
            mc.levelRenderer.setSectionDirty(section.x(), section.y(), section.z());
        }
    }

    private static void mark(Set<SectionPos> dirty, ColoredLightField.Cell cell) {
        // Вершины соседних граней читают ячейку, в том числе по диагонали.
        int minX = (cell.x() - 1) >> 4, maxX = (cell.x() + 1) >> 4;
        int minY = (cell.y() - 1) >> 4, maxY = (cell.y() + 1) >> 4;
        int minZ = (cell.z() - 1) >> 4, maxZ = (cell.z() + 1) >> 4;
        for (int x = minX; x <= maxX; x++)
            for (int y = minY; y <= maxY; y++)
                for (int z = minZ; z <= maxZ; z++) dirty.add(SectionPos.of(x, y, z));
    }
}
