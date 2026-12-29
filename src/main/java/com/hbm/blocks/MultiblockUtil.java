package com.hbm.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.concurrent.atomic.LongAdder;

/**
 * Утилитный класс для работы с мультиблоками
 */
public class MultiblockUtil {

    /**
     * Сколько заглушек поставлено за время жизни процесса. Нужен стенду #204:
     * «ноль предупреждений» на регионе без мультиблоков ничего не доказывает,
     * поэтому он считает и работу генерации, и осиротевшие теги.
     */
    private static final LongAdder DUMMIES_PLACED = new LongAdder();

    public static long dummiesPlaced() {
        return DUMMIES_PLACED.sum();
    }

    public static void resetDummiesPlaced() {
        DUMMIES_PLACED.reset();
    }

    /** Учесть заглушку, поставленную не через {@link #fillRegion} (счётчик стенда #204). */
    public static void countDummyPlaced() {
        DUMMIES_PLACED.increment();
    }

    // when looking north
    //                                        U  D  N  S  W  E
    public static int[] uni = new int[]{3, 0, 4, 4, 4, 4};

    /**
     * Снимает отложенные теги {@code DUMMY} с заглушек внутри габарита.
     *
     * <p>Нужен для мультиблоков, которые ставит не {@link #fillSpace}, а шаблон
     * структуры: {@code WorldGenRegion.setBlock} пишет тег на каждую часть, у
     * которой {@code hasBlockEntity()}, а {@code newBlockEntity} у заглушек
     * возвращает {@code null} — на загрузке чанка это даёт
     * «Tried to load a block entity … but failed» (#204). Ядро не трогаем: у него
     * сущность настоящая.</p>
     *
     * @return сколько тегов снято
     */
    public static int clearPendingTags(LevelAccessor level, BoundingBox box) {
        int cleared = 0;
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (!(state.getBlock() instanceof BlockDummyable dummy)) continue;
                    if (dummy.isCore(state)) continue;
                    level.getChunk(pos).removeBlockEntity(pos);
                    cleared++;
                }
            }
        }
        return cleared;
    }

    /**
     * Проверяет, свободно ли пространство для размещения мультиблока
     *
     * @param level    мир
     * @param corePos  позиция ядра
     * @param dim      размеры {up, down, north, south, west, east}
     * @param source   позиция, с которой ставится блок (игнорируется при проверке)
     * @param dir      направление взгляда
     * @return true если место свободно
     */
    public static boolean checkSpace(LevelAccessor level, BlockPos corePos, int[] dim, BlockPos source, Direction dir) {
        if (dim == null || dim.length != 6) return false;

        int count = 0;
        int[] rot = rotate(dim, dir);

        for (int a = corePos.getX() - rot[4]; a <= corePos.getX() + rot[5]; a++) {
            for (int b = corePos.getY() - rot[1]; b <= corePos.getY() + rot[0]; b++) {
                for (int c = corePos.getZ() - rot[2]; c <= corePos.getZ() + rot[3]; c++) {
                    BlockPos checkPos = new BlockPos(a, b, c);

                    // Пропускаем позицию, с которой ставится блок
                    if (checkPos.equals(source)) continue;

                    if (!canReplaceForMultiblock(level.getBlockState(checkPos))) {
                        return false;
                    }

                    count++;
                    if (count > 2000) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Заполняет пространство заглушками мультиблока
     *
     * @param level    мир
     * @param corePos  позиция ядра
     * @param dim      размеры
     * @param block    блок-заглушка (обычно BlockDummyable)
     * @param dir      направление
     */
    public static void fillSpace(LevelAccessor level, BlockPos corePos, int[] dim, Block block, Direction dir) {
        if (dim == null || dim.length != 6) return;

        int count = 0;
        int[] rot = rotate(dim, dir);

        boolean previousSafeRem = BlockDummyable.safeRem;
        BlockDummyable.setSafeRem(true);
        try {

            for (int a = corePos.getX() - rot[4]; a <= corePos.getX() + rot[5]; a++) {
                for (int b = corePos.getY() - rot[1]; b <= corePos.getY() + rot[0]; b++) {
                    for (int c = corePos.getZ() - rot[2]; c <= corePos.getZ() + rot[3]; c++) {
                        BlockPos pos = new BlockPos(a, b, c);

                        // Пропускаем ядро
                        if (pos.equals(corePos)) continue;

                        Direction side = getSide(corePos, pos);

                        if (side != null) {
                            BlockState dummyState = ((BlockDummyable) block).getDummyState(side);
                            level.setBlock(pos, dummyState, 3);
                            DUMMIES_PLACED.increment();

                            // Заглушке своя BE не нужна, но «висячая» появляется двумя путями:
                            // 1) в живом мире setBlock не удаляет BE, если тип блока не менялся
                            //    (ядро, ставшее заглушкой);
                            // 2) при генерации WorldGenRegion.setBlock пишет на любое состояние с
                            //    hasBlockEntity() отложенный тег id=DUMMY, а newBlockEntity у
                            //    заглушек возвращает null — на загрузке чанка это давало
                            //    «Tried to load a block entity … but failed» на каждую заглушку (#204).
                            // Чистим ПОСЛЕ setBlock: до него убирать нечего, тег пишет сам setBlock.
                            level.getChunk(pos).removeBlockEntity(pos);
                        }

                        count++;
                        if (count > 2000) {
                            return;
                        }
                    }
                }
            }

        } finally {
            BlockDummyable.setSafeRem(previousSafeRem);
        }
    }

    /**
     * Клетки одного региона мультиблока в мировых координатах, кроме якоря
     * региона. Якорь — та позиция, от которой считается форма; её занимает
     * либо ядро, либо другой регион, поэтому сама она не заливается.
     *
     * <p>Один и тот же набор идёт в проверку места, заливку и разборку:
     * {@link #checkPositions}, {@link #fillRegion} и
     * {@link BlockDummyable#getFilledPositions} не могут разойтись.</p>
     */
    public static java.util.List<BlockPos> regionPositions(BlockPos origin, int[] dim, Direction dir) {
        java.util.List<BlockPos> positions = new java.util.ArrayList<>();
        // 9 элементов — это те же 6 плюс сдвиг якоря; длина 9 допустима.
        if (dim == null || dim.length < 6) return positions;

        int[] rot = rotate(dim, dir);
        for (int a = origin.getX() - rot[4]; a <= origin.getX() + rot[5]; a++) {
            for (int b = origin.getY() - rot[1]; b <= origin.getY() + rot[0]; b++) {
                for (int c = origin.getZ() - rot[2]; c <= origin.getZ() + rot[3]; c++) {
                    BlockPos pos = new BlockPos(a, b, c);
                    if (pos.equals(origin)) continue;
                    positions.add(pos);
                }
            }
        }
        return positions;
    }

    /** Проверка свободного места для набора клеток; {@code skip} — блок, который ставит игрок. */
    public static boolean checkPositions(LevelAccessor level, Iterable<BlockPos> positions, BlockPos skip) {
        int count = 0;
        for (BlockPos pos : positions) {
            if (pos.equals(skip)) continue;
            if (!canReplaceForMultiblock(level.getBlockState(pos))) return false;
            if (++count > 2000) return false;
        }
        return true;
    }

    /** Цветы и листва внутри корпуса не мешают установке; блок-сущности сохраняем. */
    public static boolean canReplaceForMultiblock(BlockState state) {
        return state.canBeReplaced() || (!state.hasBlockEntity()
                && (state.is(BlockTags.FLOWERS) || state.is(BlockTags.LEAVES)));
    }

    /**
     * Заливает один регион мультиблока, как 1.7.10 {@code MultiblockHandlerXR.fillSpace}:
     * весь объём, кроме якоря региона. Заглушка получает FACING в сторону якоря —
     * по нему {@link BlockDummyable#findCore} доходит до ядра.
     *
     * <p>Заглушки без собственной BE: чистим отложенный тег {@code DUMMY} сразу
     * после {@code setBlock} — см. {@link #fillSpace} и #204.</p>
     */
    public static void fillRegion(LevelAccessor level, BlockPos origin, int[] dim, Direction dir, Block block) {
        if (!(block instanceof BlockDummyable dummy)) return;

        boolean previousSafeRem = BlockDummyable.safeRem;
        BlockDummyable.setSafeRem(true);
        try {
            for (BlockPos pos : regionPositions(origin, dim, dir)) {
                Direction side;
                if (pos.getY() < origin.getY()) side = Direction.DOWN;
                else if (pos.getY() > origin.getY()) side = Direction.UP;
                else if (pos.getX() < origin.getX()) side = Direction.WEST;
                else if (pos.getX() > origin.getX()) side = Direction.EAST;
                else if (pos.getZ() < origin.getZ()) side = Direction.NORTH;
                else side = Direction.SOUTH;

                level.setBlock(pos, dummy.getDummyState(side), 3);
                DUMMIES_PLACED.increment();
                level.getChunk(pos).removeBlockEntity(pos);
            }
        } finally {
            BlockDummyable.setSafeRem(previousSafeRem);
        }
    }

    /**
     * Сдвиг якоря региона по схеме 1.7.10: (назад по взгляду, вверх, влево).
     * Девятиэлементные регионы в {@link BlockDummyable#getAllDimensions()} несут
     * этот сдвиг от ядра; шестиэлементные — нет.
     */
    public static BlockPos offset3(BlockPos core, Direction dir, int back, int up, int left) {
        Direction leftDir = dir.getClockWise();
        return core.offset(dir.getStepX() * back + leftDir.getStepX() * left, up,
                dir.getStepZ() * back + leftDir.getStepZ() * left);
    }

    /**
     * Определяет направление от ядра к заглушке
     */
    private static Direction getSide(BlockPos core, BlockPos part) {
        int dx = part.getX() - core.getX();
        int dy = part.getY() - core.getY();
        int dz = part.getZ() - core.getZ();

        if (dy < 0) return Direction.DOWN;
        if (dy > 0) return Direction.UP;
        if (dx < 0) return Direction.WEST;
        if (dx > 0) return Direction.EAST;
        if (dz < 0) return Direction.NORTH;
        if (dz > 0) return Direction.SOUTH;

        return null; // это ядро
    }

    /**
     * Поворачивает размеры в соответствии с направлением
     *
     * @param dim исходные размеры [up, down, north, south, west, east]
     * @param dir направление, в котором смотрит блок
     * @return повёрнутые размеры
     */
    public static int[] rotate(int[] dim, Direction dir) {
        if (dim == null) return null;

        return switch (dir) {
            case SOUTH -> dim;
            case NORTH -> new int[]{dim[0], dim[1], dim[3], dim[2], dim[5], dim[4]};
            case EAST -> new int[]{dim[0], dim[1], dim[5], dim[4], dim[2], dim[3]};
            case WEST -> new int[]{dim[0], dim[1], dim[4], dim[5], dim[3], dim[2]};
            default -> dim;
        };
    }
}
