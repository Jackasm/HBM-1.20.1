package com.hbm_addons.test;

import com.hbm.datagen.worldgen.structure.pieces.ChunkBoundLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * #156: обёртка {@link ChunkBoundLevel} действительно гасит запись за пределы чанка.
 *
 * <p>Стенд проверяет сам инвариант, а не конкретную структуру: запись внутрь чанка
 * проходит, запись в соседний чанк отбрасывается и считается, а не падает с ошибкой.
 * Вместе со стражем {@code structures_scan} (ноль строк «far chunk» на свежем регионе)
 * это закрывает дефект с двух сторон: механизм работает и в мире не срабатывает.</p>
 */
public class FarChunkClipTestRunner extends TestRunner {

    public FarChunkClipTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ < 5) {
            return false;
        }

        ChunkPos chunkPos = new ChunkPos(8, -4);
        List<BlockPos> passed = new ArrayList<>();

        WorldGenLevel raw = (WorldGenLevel) Proxy.newProxyInstance(
                WorldGenLevel.class.getClassLoader(),
                new Class<?>[]{WorldGenLevel.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getMinBuildHeight" -> {
                            return -64;
                        }
                        case "getMaxBuildHeight" -> {
                            return 320;
                        }
                        case "setBlock", "setBlockAndUpdate" -> {
                            if (args != null && args.length > 0 && args[0] instanceof BlockPos pos) {
                                passed.add(pos.immutable());
                            }
                            return true;
                        }
                        case "removeBlock", "destroyBlock" -> {
                            if (args != null && args.length > 0 && args[0] instanceof BlockPos pos) {
                                passed.add(pos.immutable());
                            }
                            return true;
                        }
                        default -> {
                        }
                    }
                    Class<?> type = method.getReturnType();
                    if (!type.isPrimitive()) return null;
                    if (type == boolean.class) return false;
                    if (type == long.class) return 0L;
                    if (type == float.class) return 0F;
                    if (type == double.class) return 0D;
                    if (type == char.class) return (char) 0;
                    if (type == void.class) return null;
                    return 0;
                });

        WorldGenLevel clipped = ChunkBoundLevel.clip(raw, chunkPos);

        BlockPos inside = new BlockPos(chunkPos.getMinBlockX() + 3, 70, chunkPos.getMinBlockZ() + 3);
        BlockPos neighbour = new BlockPos(chunkPos.getMaxBlockX() + 5, 70, chunkPos.getMinBlockZ() + 3);
        BlockPos farAway = new BlockPos(chunkPos.getMinBlockX() + 200, 70, chunkPos.getMinBlockZ() + 200);

        long clippedBefore = ChunkBoundLevel.clippedWrites();

        boolean insidePlaced = clipped.setBlock(inside, Blocks.STONE.defaultBlockState(), 2);
        clipped.setBlock(neighbour, Blocks.STONE.defaultBlockState(), 2);
        clipped.setBlock(farAway, Blocks.STONE.defaultBlockState(), 2);
        clipped.removeBlock(neighbour, false);

        long clippedAfter = ChunkBoundLevel.clippedWrites();

        check("inside_write_passes", insidePlaced && passed.contains(inside));
        check("neighbour_write_dropped", !passed.contains(neighbour));
        check("far_write_dropped", !passed.contains(farAway));
        check("clipped_counter_counts_three", clippedAfter - clippedBefore == 3);
        check("last_clipped_reported", neighbour.equals(ChunkBoundLevel.lastClipped()));
        check("only_one_write_reached_level", passed.size() == 1);

        metric("clipped_writes", clippedAfter - clippedBefore);
        metric("passed_writes", passed.size());

        boolean pass = true;
        for (CheckResult result : checks) {
            if (!result.pass) {
                pass = false;
                break;
            }
        }
        finish(pass);
        return true;
    }
}
