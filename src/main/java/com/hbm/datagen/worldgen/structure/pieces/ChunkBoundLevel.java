package com.hbm.datagen.worldgen.structure.pieces;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Обёртка над {@link WorldGenLevel}, которая гасит запись за пределы текущего чанка.
 *
 * <p>Структуры, написанные кодом, а не шаблоном, пишут всю постройку за один проход,
 * а {@code StructurePiece#postProcess} вызывается на каждый чанк габарита. Без обёртки
 * {@code WorldGenRegion} пишет «Detected setBlock in a far chunk», а блок может не
 * сохраниться в чужом чанке (#156). Свой проход этого чанка поставит его блоки сам.</p>
 *
 * <p>Гасятся все известные способы записи, а не только {@code setBlock}: раньше
 * {@code removeBlock}/{@code destroyBlock}/{@code setBlockEntity} проходили мимо и снова
 * могли уйти в дальний чанк. Счётчик {@link #clippedWrites()} и {@link #lastClipped()}
 * нужны стенду, чтобы отличать «дефекта нет» от «обёртка не вызывалась вовсе».</p>
 */
public final class ChunkBoundLevel {

    private static final Set<String> WRITE_METHODS = Set.of(
            "setBlock", "setBlockAndUpdate", "removeBlock", "destroyBlock", "setBlockEntity");

    private static final AtomicLong CLIPPED = new AtomicLong();
    private static volatile BlockPos lastClipped;

    private ChunkBoundLevel() {
    }

    public static WorldGenLevel clip(WorldGenLevel level, ChunkPos chunkPos) {
        BoundingBox chunkBox = new BoundingBox(
                chunkPos.getMinBlockX(), level.getMinBuildHeight(), chunkPos.getMinBlockZ(),
                chunkPos.getMaxBlockX(), level.getMaxBuildHeight() - 1, chunkPos.getMaxBlockZ());

        return (WorldGenLevel) Proxy.newProxyInstance(
                WorldGenLevel.class.getClassLoader(),
                new Class<?>[]{WorldGenLevel.class},
                (proxy, method, args) -> {
                    if (args != null && args.length > 0 && args[0] instanceof BlockPos blockPos
                            && WRITE_METHODS.contains(method.getName())
                            && !chunkBox.isInside(blockPos)) {
                        CLIPPED.incrementAndGet();
                        lastClipped = blockPos.immutable();
                        return defaultValue(method.getReturnType());
                    }
                    try {
                        return method.invoke(level, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }

    /** Сколько записей срезано с момента старта JVM. */
    public static long clippedWrites() {
        return CLIPPED.get();
    }

    /** Позиция последней срезанной записи; {@code null}, если срезов не было. */
    public static BlockPos lastClipped() {
        return lastClipped;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == void.class) return null;
        if (type == long.class) return 0L;
        if (type == float.class) return 0F;
        if (type == double.class) return 0D;
        if (type == char.class) return (char) 0;
        return 0;
    }
}
