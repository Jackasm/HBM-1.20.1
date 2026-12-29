package com.hbm_addons.commands;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class LegacyLightCleanup {
    private LegacyLightCleanup() {}

    // Старые источники неотличимы от ручных. Без явного remove только считаем.
    public static int run(CommandSourceStack source, int radius, boolean remove) {
        ServerLevel level = source.getLevel();
        ChunkPos center = new ChunkPos(BlockPos.containing(source.getPosition()));
        int count = 0;
        int loaded = 0;
        for (int x = center.x - radius; x <= center.x + radius; x++) {
            for (int z = center.z - radius; z <= center.z + radius; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                loaded++;
                for (int i = 0; i < chunk.getSectionsCount(); i++) {
                    LevelChunkSection section = chunk.getSection(i);
                    if (!section.maybeHas(LegacyLightCleanup::candidate)) continue;
                    int y = level.getMinBuildHeight() + i * 16;
                    for (BlockPos pos : BlockPos.betweenClosed(x * 16, y, z * 16,
                            x * 16 + 15, y + 15, z * 16 + 15)) {
                        if (candidate(chunk.getBlockState(pos)) && (!remove || level.removeBlock(pos.immutable(), false))) {
                            count++;
                        }
                    }
                }
            }
        }
        String report = (remove ? "Удалено " : "Найдено ") + count + " minecraft:light в " + loaded
                + " загруженных чанках вокруг " + center + (remove ? "" : ". Включая ручной свет! Для удаления добавьте remove.");
        source.sendSuccess(() -> Component.literal(report), remove);
        return count;
    }

    private static boolean candidate(BlockState state) {
        return state.is(Blocks.LIGHT) && state.getFluidState().isEmpty() && state.getValue(LightBlock.LEVEL) > 0;
    }
}
