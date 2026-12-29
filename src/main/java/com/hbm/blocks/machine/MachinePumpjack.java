package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachinePumpjack;
import com.hbm.tileentity.machine.oil.TileEntityOilDrillBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Качалка: тело 3×4×7 и две балки, как в 1.7.10 {@code MachinePumpjack}.
 *
 * <p>Форма считается в эталонной системе координат (машина «смотрит» на юг) и
 * целиком поворачивается под FACING. Список клеток один и тот же для проверки
 * места, заливки и разборки ({@link #getFilledPositions}): иначе проверка
 * видела бы габарит, машина занимала бы форму, а после сноса оставались
 * заглушки. Порты — четыре extra-заглушки на длинных сторонах тела, через них
 * труба и кабель попадают в ядро.</p>
 */
public class MachinePumpjack extends BlockDummyable {

    private static final int BODY_LENGTH = 6;
    private static final int BODY_HEIGHT = 3;
    private static final int ARM_A_Z = 1;
    private static final int ARM_A_MIN_X = -1;
    private static final int ARM_A_MAX_X = 1;
    private static final int ARM_B_Z = -1;
    private static final int ARM_B_MIN_X = -2;
    private static final int ARM_B_MAX_X = 2;

    public MachinePumpjack(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachinePumpjack(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Override
    public int[] getDimensions() {
        // Bounds for highlight rendering (the exact occupied cells still come from shape()).
        // The 7-block body extends along local +Z (0..6), with a crossbeam at Z=-1.
        // MultiblockUtil.rotate() maps this SOUTH-facing box to the other three facings.
        return new int[]{BODY_HEIGHT, 0, 1, BODY_LENGTH, 2, 2};
    }

    /**
     * Порты: по два на длинных сторонах тела, грань наружу. Клетки портов —
     * тело формы, их заливает {@link #getFilledPositions}; {@code extra} лишь
     * вешает на них прокси, чтобы труба снаружи дотянулась до ядра.
     */
    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][]{
                {1, 0, 2, Direction.EAST.ordinal()},
                {1, 0, 4, Direction.EAST.ordinal()},
                {-1, 0, 2, Direction.WEST.ordinal()},
                {-1, 0, 4, Direction.WEST.ordinal()},
        };
    }

    @Override
    public int getZOffset() {
        return 0;
    }


    /** Клетки формы: мир-позиция → направление «от ядра», которое развернёт {@link #getDummyState}. */
    private Map<BlockPos, Direction> shape(BlockPos corePos, Direction dir) {
        Map<BlockPos, Direction> cells = new LinkedHashMap<>();

        for (int x = 0; x < 1; x++) {
            for (int y = 0; y < 5; y++) {
                for (int z = 0; z < 7; z++) {
                    addCell(cells, corePos, dir, x, y, z);
                }
            }
        }

        for (int x = -1; x < 0; x++) {
            for (int y = 0; y < 1; y++) {
                for (int z = 2; z < 5; z++) {
                    addCell(cells, corePos, dir, x, y, z);
                }
            }
        }

        for (int x = 1; x < 2; x++) {
            for (int y = 0; y < 1; y++) {
                for (int z = 1; z < 6; z++) {
                    addCell(cells, corePos, dir, x, y, z);
                }
            }
        }

        return cells;
    }

    private void addCell(Map<BlockPos, Direction> cells, BlockPos corePos, Direction dir,
                         int x, int y, int z) {
        BlockPos world = world(corePos, dir, x, y, z);
        if (world.equals(corePos)) return;
        cells.putIfAbsent(world, rotateDirection(outwardOf(x, y, z), dir));
    }

    /** Единый набор клеток: им же проверяется место и разбирается машина. */
    @Override
    public Set<BlockPos> getFilledPositions(BlockPos corePos, Direction dir) {
        return new LinkedHashSet<>(shape(corePos, dir).keySet());
    }

    @Override
    protected void fillSpace(LevelAccessor level, BlockPos originalPos, BlockPos corePos, Direction dir) {
        Map<BlockPos, Direction> cells = shape(corePos, dir);
        boolean previousSafeRem = safeRem;
        setSafeRem(true);
        try {
            for (Map.Entry<BlockPos, Direction> cell : cells.entrySet()) {
                level.setBlock(cell.getKey(), getDummyState(cell.getValue()), 3);
                level.getChunk(cell.getKey()).removeBlockEntity(cell.getKey());
            }
            for (BlockPos port : getPortPositions(corePos, dir)) {
                makeExtra(level, port);
            }
        } finally {
            setSafeRem(previousSafeRem);
        }
    }

    /** Направление «от ядра к блоку» в эталонной системе. */
    private Direction outwardOf(int x, int y, int z) {
        if (y != 0) return y > 0 ? Direction.UP : Direction.DOWN;
        // Боковые балки примыкают к телу по X. Вдоль Z левая балка
        // заканчивается у пустой клетки (-1, 0, 1), поэтому к ядру идём
        // сначала через тело, не меняя занимаемые клетки и позиции портов.
        if (x != 0) return x > 0 ? Direction.EAST : Direction.WEST;
        return z >= 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /** Перенос эталонной точки в мир под FACING. */
    private BlockPos world(BlockPos corePos, Direction dir, int x, int y, int z) {
        return switch (dir) {
            case SOUTH -> corePos.offset(x, y, z);
            case NORTH -> corePos.offset(-x, y, -z);
            case EAST -> corePos.offset(z, y, -x);
            case WEST -> corePos.offset(-z, y, x);
            default -> corePos.offset(x, y, z);
        };
    }

    /**
     * Предмет выходит здесь, с NBT (питание и оба танка), как у эталонной
     * качалки: лут-таблицы у блока нет. Содержимое слотов выгружает
     * {@link #handleDrops} при удалении ядра, поэтому дубля нет.
     */
    @Override
    public void playerWillDestroy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state,
                                  @NotNull Player player) {
        if (!level.isClientSide && !player.isCreative()) {
            BlockPos core = findCore(level, pos);
            ItemStack drop = null;
            if (core != null && level.getBlockEntity(core) instanceof IPersistentNBT persistent) {
                for (ItemStack stack : persistent.getDrops(this)) drop = stack;
            }
            if (drop == null) drop = new ItemStack(this);
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    /** Слоты (батарея и улучшения) при разрушении ядра — отдельными стаками. */
    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (!(level.getBlockEntity(pos) instanceof TileEntityOilDrillBase drill)) return;

        ItemStackHandler inventory = drill.getItemHandler();
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_PUMPJACK.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachinePumpjack pumpjack) {
                    if (lvl.isClientSide) pumpjack.clientTick();
                    else pumpjack.tick();
                }
            };
        }
        return null;
    }

    @Override
    public List<AABB> getHighlightBoxes(Level level, BlockPos corePos, Direction rotation) {
        List<AABB> boxes = new ArrayList<>();

        switch (rotation) {
            case SOUTH -> {
                boxes.add(new AABB(0, 0, 0, 1, 5, 7));
                boxes.add(new AABB(-1, 0, 2, 0, 1, 5));
                boxes.add(new AABB(1, 0, 1, 2, 1, 6));
            }
            case NORTH -> {
                boxes.add(new AABB(0, 0, -6, 1, 5, 1));
                boxes.add(new AABB(1, 0, -4, 2, 1, -1));
                boxes.add(new AABB(-1, 0, -5, 0, 1, 0));
            }
            case EAST -> {
                boxes.add(new AABB(0, 0, 0, 7, 5, 1));
                boxes.add(new AABB(2, 0, 1, 5, 1, 2));
                boxes.add(new AABB(1, 0, -1, 6, 1, 0));
            }
            case WEST -> {
                boxes.add(new AABB(-6, 0, 0, 1, 5, 1));
                boxes.add(new AABB(-4, 0, -1, -1, 1, 0));
                boxes.add(new AABB(-5, 0, 1, 0, 1, 2));
            }
        }

        boxes.replaceAll(aabb -> aabb.move(corePos.getX(), corePos.getY(), corePos.getZ()));

        return boxes;
    }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 10.0F)
                .noOcclusion()
                .noLootTable();
    }
}
