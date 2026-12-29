package com.hbm.tileentity.machine.pwr;

import com.hbm.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Проверка игровой структуры без изменения мира и принудительной загрузки чанков. */
public final class PWRStructure {
    public static final int MAX_PARTS = 4096;

    private PWRStructure() {}

    public enum Failure { NONE, UNLOADED, TOO_LARGE, FOREIGN_BLOCK, NO_FUEL, NO_SOURCE }

    public record Result(Map<BlockPos, BlockState> parts, Failure failure, BlockPos errorPos) {
        public Result {
            parts = Collections.unmodifiableMap(new LinkedHashMap<>(parts));
        }

        public boolean valid() {
            return failure == Failure.NONE;
        }
    }

    /**
     * Повторяет обход оригинального PWR: внутренние элементы расширяют поиск
     * по шести сторонам, внешние элементы завершают ветку обхода.
     * Контроллер учитывается в лимите; обход начинается за его лицевой стороной.
     */
    public static Result inspect(Level level, BlockPos controller, Direction front) {
        Map<BlockPos, BlockState> parts = new LinkedHashMap<>();
        if (!level.hasChunkAt(controller))
            return new Result(parts, Failure.UNLOADED, controller.immutable());

        parts.put(controller.immutable(), level.getBlockState(controller));
        Set<BlockPos> scheduled = new HashSet<>();
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        scheduled.add(controller.immutable());
        BlockPos first = controller.relative(front.getOpposite());
        scheduled.add(first);
        pending.add(first);
        boolean hasFuel = false;
        boolean hasSource = false;

        while (!pending.isEmpty()) {
            BlockPos pos = pending.removeFirst();
            if (parts.size() >= MAX_PARTS)
                return new Result(parts, Failure.TOO_LARGE, pos);
            if (level.isOutsideBuildHeight(pos))
                return new Result(parts, Failure.FOREIGN_BLOCK, pos);
            if (!level.hasChunkAt(pos))
                return new Result(parts, Failure.UNLOADED, pos);

            BlockState state = level.getBlockState(pos);
            if (isCasing(state)) {
                parts.put(pos, state);
                continue;
            }
            if (!isCore(state))
                return new Result(parts, Failure.FOREIGN_BLOCK, pos);

            parts.put(pos, state);
            hasFuel |= state.is(ModBlocks.PWR_FUEL.get());
            hasSource |= state.is(ModBlocks.PWR_NEUTRON_SOURCE.get());
            for (Direction side : Direction.values()) {
                BlockPos neighbor = pos.relative(side);
                if (scheduled.add(neighbor)) pending.addLast(neighbor);
            }
        }
        if (!hasFuel) return new Result(parts, Failure.NO_FUEL, controller);
        if (!hasSource) return new Result(parts, Failure.NO_SOURCE, controller);
        return new Result(parts, Failure.NONE, null);
    }

    public static boolean isCasing(BlockState state) {
        return state.is(ModBlocks.PWR_CASING.get()) || state.is(ModBlocks.PWR_REFLECTOR.get())
                || state.is(ModBlocks.PWR_PORT.get());
    }

    public static boolean isCore(BlockState state) {
        return state.is(ModBlocks.PWR_FUEL.get()) || state.is(ModBlocks.PWR_CONTROL.get())
                || state.is(ModBlocks.PWR_CHANNEL.get()) || state.is(ModBlocks.PWR_HEATEX.get())
                || state.is(ModBlocks.PWR_HEATSINK.get()) || state.is(ModBlocks.PWR_NEUTRON_SOURCE.get());
    }
}
