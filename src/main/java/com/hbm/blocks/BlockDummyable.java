package com.hbm.blocks;

import com.hbm.handler.ThreeInts;
import com.hbm.interfaces.ICopiable;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.TileEntityProxyBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class BlockDummyable extends BaseEntityBlock implements ICopiable {

    public static final IntegerProperty DUMMY_STATE = IntegerProperty.create("dummy_state", 0, 2);
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    protected static final Set<BlockPos> NEW_STRUCTURES = new HashSet<>();

    public static boolean safeRem = false;

    /**
     * Предметное представление машины — обычный стек этого блока.
     *
     * <p>Метод не регистрирует {@code BlockItem}, не добавляет его в творческий
     * инвентарь и не управляет дропом: это отдельные обязанности регистрации
     * блока и лут-таблицы. Особые предметы (например, {@code STRUCT_LAUNCHER_CORE})
     * переопределяют его и остаются как есть (#292).</p>
     */
    public ItemStack getMachineItem() {
        return new ItemStack(this);
    }

    public static void setSafeRem(boolean value) {
        safeRem = value;
    }

    /** Удаляет блок, не запуская структурную логику {@link #onRemove}. */
    private static void removeSafely(Level level, BlockPos pos) {
        boolean previous = safeRem;
        safeRem = true;
        try {
            level.removeBlock(pos, false);
        } finally {
            safeRem = previous;
        }
    }

    public BlockDummyable(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(DUMMY_STATE, 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DUMMY_STATE, FACING);
    }

    // ---------- Работа с состоянием ----------
    protected boolean isDummy(BlockState state) {
        return state.getValue(DUMMY_STATE) == 0;
    }

    protected boolean isExtra(BlockState state) {
        return state.getValue(DUMMY_STATE) == 1;
    }

    public boolean isCore(BlockState state) {
        return state.getValue(DUMMY_STATE) == 2;
    }

    protected Direction getDummyFacing(BlockState state) {
        return state.getValue(FACING);
    }

    public BlockState getDummyState(Direction facing) {
        return defaultBlockState()
                .setValue(DUMMY_STATE, 0)
                .setValue(FACING, facing.getOpposite());
    }

    public BlockState getExtraState(Direction facing) {
        return defaultBlockState()
                .setValue(DUMMY_STATE, 1)
                .setValue(FACING, facing.getOpposite());
    }

    public BlockState getCoreState(Direction facing) {
        return defaultBlockState()
                .setValue(DUMMY_STATE, 2)
                .setValue(FACING, facing);
    }

    // ---------- Поиск ядра ----------
    public BlockPos findCore(LevelAccessor world, BlockPos pos) {
        List<ThreeInts> visited = new ArrayList<>();
        return findCoreRec(world, pos, visited);
    }

    private BlockPos findCoreRec(LevelAccessor world, BlockPos pos, List<ThreeInts> visited) {
        ThreeInts tp = new ThreeInts(pos.getX(), pos.getY(), pos.getZ());
        if (visited.contains(tp)) return null;

        BlockState state = world.getBlockState(pos);
        if (!state.is(this)) return null;

        if (isCore(state)) return pos;

        Direction dir = getDummyFacing(state);
        BlockPos nextPos = pos.relative(dir);

        visited.add(tp);
        return findCoreRec(world, nextPos, visited);
    }

    // ---------- Размещение ----------
    @Override
    public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state,
                            @Nullable LivingEntity placer, @NotNull ItemStack stack) {
        if (!(placer instanceof Player player)) return;
        if (level.isClientSide) return;

        // Свежепоставленный блок убираем без структурных побочек: его FACING
        // смотрит по взгляду игрока, а onRemove заглушки уходит в соседнюю клетку
        // и сносит чужое ядро того же типа (#300).
        removeSafely(level, pos);

        Direction dir = getPlacementDirection(player);

        int offset = -getZOffset();
        int heightOffset = getHeightOffset();
        BlockPos corePos = pos.relative(dir, offset)
                .relative(dir.getClockWise(), getPlacementLateralOffset())
                .above(heightOffset);

        if (!checkRequirement(level, pos, corePos, dir)) {
            if (!player.isCreative()) {
                ItemStack dropStack = stack.copy();
                dropStack.setCount(1);
                ItemEntity itemEntity = new ItemEntity(level,
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, dropStack);
                level.addFreshEntity(itemEntity);
            }
            return;
        }

        BlockState coreState = getCoreStateForPlacement(dir);
        level.setBlock(corePos, coreState, 3);
        IPersistentNBT.restoreData(level, corePos, stack);

        fillSpace(level, pos, corePos, dir);

        NEW_STRUCTURES.add(corePos);
        level.scheduleTick(corePos, this, 100);
    }

    @Override
    public void tick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        super.tick(state, level, pos, random);
        NEW_STRUCTURES.remove(pos);
    }

    protected Direction getPlacementDirection(Player player) {
        int yaw = Math.floorMod((int) player.getYRot(), 360);
        return getDirModified(Direction.fromYRot(yaw));
    }

    protected BlockState getCoreStateForPlacement(Direction facing) {
        return getCoreState(facing);
    }

    /**
     * Форма мультиблока: список регионов по 6 чисел (U D N S W E) либо по 9
     * (плюс сдвиг якоря «назад, вверх, влево» от ядра). По умолчанию — одна
     * коробка {@link #getDimensions()}; машины со сложной формой переопределяют.
     *
     * <p>1.7.10 описывала такие формы несколькими вызовами
     * {@code MultiblockHandlerXR.fillSpace} — здесь то же самое, но одним
     * списком, по которому идут проверка, заливка и разборка.</p>
     */
    public int[][] getAllDimensions() {
        return new int[][]{getDimensions()};
    }

    /**
     * Порты машины в локальных координатах эталона: {x, y, z, грань}, где
     * грань — наружу, туда подключаются труба или кабель. По умолчанию портов
     * нет: у машины с незанятыми боковыми клетками роль портов играют грани
     * самого ядра.
     */
    public int[][] getAllPorts(Direction dir) {
        return new int[0][];
    }

    /** Мировые позиции портов-заглушек (extra) — они же клетки формы. */
    public java.util.List<BlockPos> getPortPositions(BlockPos corePos, Direction dir) {
        java.util.List<BlockPos> result = new java.util.ArrayList<>();
        for (int[] port : getAllPorts(dir)) {
            result.add(portPos(corePos, dir, port));
        }
        return result;
    }

    /** Куда подключаться снаружи: сосед порта и его грань. */
    public java.util.List<com.hbm.util.Library.PosDir> getPortConnections(BlockPos corePos, Direction dir) {
        java.util.List<com.hbm.util.Library.PosDir> result = new java.util.ArrayList<>();
        for (int[] port : getAllPorts(dir)) {
            Direction side = rotateDirection(Direction.from3DDataValue(port[3]), dir);
            result.add(new com.hbm.util.Library.PosDir(portPos(corePos, dir, port).relative(side), side));
        }
        return result;
    }

    /** Мировая позиция порта: локальные x/z поворачиваются вместе с машиной. */
    protected BlockPos portPos(BlockPos corePos, Direction dir, int[] port) {
        int x = port[0];
        int z = port[2];
        return switch (dir) {
            case SOUTH -> corePos.offset(x, port[1], z);
            case NORTH -> corePos.offset(-x, port[1], -z);
            case EAST -> corePos.offset(z, port[1], -x);
            case WEST -> corePos.offset(-z, port[1], x);
            default -> corePos.offset(x, port[1], z);
        };
    }

    /** Поворот локального направления вместе с машиной (та же схема, что у {@link #portPos}). */
    public static Direction rotateDirection(Direction local, Direction dir) {
        if (local.getAxis().isVertical()) return local;
        return switch (dir) {
            case SOUTH -> local;
            case NORTH -> local.getOpposite();
            case EAST -> switch (local) {
                case EAST -> Direction.NORTH;
                case SOUTH -> Direction.EAST;
                case WEST -> Direction.SOUTH;
                case NORTH -> Direction.WEST;
                default -> local;
            };
            case WEST -> switch (local) {
                case EAST -> Direction.SOUTH;
                case SOUTH -> Direction.WEST;
                case WEST -> Direction.NORTH;
                case NORTH -> Direction.EAST;
                default -> local;
            };
            default -> local;
        };
    }

    /** Якорь региона: свой при 9-элементном описании, иначе само ядро. */
    protected BlockPos regionOrigin(BlockPos corePos, Direction dir, int[] dim) {
        if (dim.length > 8) {
            return MultiblockUtil.offset3(corePos, dir, dim[6], dim[7], dim[8]);
        }
        return corePos;
    }

    /**
     * Единый набор клеток мультиблока (без ядра): по нему проверяется место,
     * ставятся заглушки и идёт разборка. Якоря регионов входят в набор, если
     * их заливает другой регион.
     */
    public Set<BlockPos> getFilledPositions(BlockPos corePos, Direction dir) {
        Set<BlockPos> positions = new LinkedHashSet<>();
        for (int[] dim : getAllDimensions()) {
            positions.addAll(MultiblockUtil.regionPositions(regionOrigin(corePos, dir, dim), dim, dir));
        }
        positions.remove(corePos);
        return positions;
    }

    /** Тот же набор клеток, что {@link #getFilledPositions}, но списком — для стендов и сноса. */
    public java.util.List<BlockPos> getPlacementPositions(BlockPos corePos, Direction dir) {
        return new java.util.ArrayList<>(getFilledPositions(corePos, dir));
    }

    public boolean checkRequirement(Level level, BlockPos originalPos, BlockPos corePos, Direction dir) {
        // Ядро не входит в набор клеток формы, но занимает место: с ненулевым
        // смещением оно может прийтись на чужой блок, и молча перезаписывать
        // его нельзя.
        if (!corePos.equals(originalPos)
                && !MultiblockUtil.canReplaceForMultiblock(level.getBlockState(corePos))) return false;
        return MultiblockUtil.checkPositions(level, getFilledPositions(corePos, dir), originalPos);
    }

    protected void fillSpace(LevelAccessor level, BlockPos originalPos, BlockPos corePos, Direction dir) {
        for (int[] dim : getAllDimensions()) {
            MultiblockUtil.fillRegion(level, regionOrigin(corePos, dir, dim), dim, dir, this);
        }
        // Порты машины — extra-заглушки на клетках формы: через них труба и
        // кабель попадают к ядру, когда корпус закрыт со всех сторон.
        for (BlockPos port : getPortPositions(corePos, dir)) {
            makeExtra(level, port);
        }
    }

    /**
     * Ставит машину целиком. Fail-closed: при занятой клетке формы мир не
     * трогается — проверка и размещение идут по одному набору.
     */
    public boolean placeMultiblock(LevelAccessor level, BlockPos corePos, Direction facing) {
        if (level instanceof Level lvl && !checkRequirement(lvl, corePos, corePos, facing)) {
            return false;
        }
        fillSpace(level, corePos, corePos, facing);
        return true;
    }

    /** Local rightward shift from the clicked block to the core (ADR-0035). */
    protected int getPlacementLateralOffset() {
        return 0;
    }

    protected Direction getDirModified(Direction dir) {
        return dir;
    }

    // ---------- Взаимодействие ----------
    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return standardOpenBehavior(level, pos, player, getGuiID()) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    protected boolean standardOpenBehavior(Level level, BlockPos pos, Player player, int guiId) {
        if (level.isClientSide) return true;
        if (player instanceof ServerPlayer serverPlayer && !player.isShiftKeyDown()) {
            BlockPos core = findCore(level, pos);
            if (core == null) return false;
            if (level.getBlockEntity(core) instanceof MenuProvider provider) {
                openMachineScreen(serverPlayer, provider, core);
                return true;
            }
        }
        return true;
    }

    protected static void openMachineScreen(ServerPlayer player, MenuProvider provider, BlockPos core) {
        // При установке со смещением ядро может ещё ждать отправки в обновлении чанка.
        // Клиентская фабрика меню ищет его блок-сущность сразу при чтении пакета.
        player.connection.send(new ClientboundBlockUpdatePacket(player.serverLevel(), core));
        NetworkHooks.openScreen(player, provider, core);
    }

    /**
     * Временно: идентификатор GUI больше не выбирает меню — окно открывается
     * через {@code MenuProvider}/{@code NetworkHooks}. Нулевая реализация нужна,
     * чтобы не держать десятки одинаковых override; сам мёртвый контракт и
     * аргумент {@code guiId} удаляются отдельным шагом после полного поиска
     * потребителей (#292).
     */
    protected int getGuiID() {
        return 0;
    }

    /**
     * Предметы, которые машина отдаёт при демонтаже игроком.
     *
     * <p>По умолчанию — один {@link #getMachineItem()}. Особые машины
     * переопределяют результат: например, разбитый тепловой котёл отдаёт
     * запчасти вместо целой машины. Содержимое инвентаря сюда не входит —
     * его выдаёт {@link #handleDrops}.</p>
     */
    public List<ItemStack> getMachineDrops(Level level, BlockPos corePos, BlockState coreState, @Nullable BlockEntity coreBe) {
        ItemStack item = getMachineItem();
        if (item.isEmpty()) return List.of();
        return List.of(item.copy());
    }

    /**
     * Демонтаж игроком: ровно один результат {@link #getMachineDrops} с ядра.
     *
     * <p>Срабатывает только у машин, перешедших на {@code noLootTable()}: у них
     * нет ванильного лута, и предмет иначе пропал бы. CREATIVE, выключенный
     * {@code doTileDrops} и техническое удаление предмет не выдают. Содержимое
     * инвентаря выдаёт {@link #handleDrops}.</p>
     *
     * <p>Классы с собственным {@code playerWillDestroy} (нефтяной эпик) сохраняют
     * свой результат: база не дублирует выдачу. Это временная совместимость до
     * перевода этих машин на общий контракт.</p>
     */
    @Override
    public void playerWillDestroy(Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Player player) {
        if (!level.isClientSide
                && !player.isCreative()
                && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)
                && getLootTable() == BuiltInLootTables.EMPTY
                && !ownsPlayerWillDestroy(getClass())) {
            BlockPos core = findCore(level, pos);
            if (core != null) {
                BlockEntity coreBe = level.getBlockEntity(core);
                for (ItemStack stack : getMachineDrops(level, core, level.getBlockState(core), coreBe)) {
                    Containers.dropItemStack(level, core.getX() + 0.5, core.getY() + 0.5, core.getZ() + 0.5, stack);
                }
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    private static final Map<Class<?>, Boolean> OWNS_PLAYER_WILL_DESTROY = new HashMap<>();

    /** Есть ли у класса собственный {@code playerWillDestroy} помимо базы. */
    private static boolean ownsPlayerWillDestroy(Class<?> type) {
        return OWNS_PLAYER_WILL_DESTROY.computeIfAbsent(type, t -> {
            try {
                return t.getMethod("playerWillDestroy", Level.class, BlockPos.class, BlockState.class, Player.class)
                        .getDeclaringClass() != BlockDummyable.class;
            } catch (NoSuchMethodException e) {
                return false;
            }
        });
    }

    // ---------- Разрушение ----------
    @Override
    public void onRemove(BlockState state, @NotNull Level level, @NotNull BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.is(newState.getBlock())) return;

        if (!safeRem) {
            if (isCore(state)) {
                handleDrops(level, pos, state);
                removeAllDummies(level, pos, state.getValue(FACING));
                level.removeBlockEntity(pos);
                level.removeBlock(pos, false);
            } else {
                Direction dir = getDummyFacing(state);
                BlockPos corePos = pos.relative(dir);
                if (level.getBlockState(corePos).is(this)) {
                    level.removeBlock(corePos, false);
                }
            }
        }
        // Ванильный onRemove снимает block entity старого блока. Без него после
        // замены заглушки другим блоком в клетке остаётся proxy_combo, и новый
        // блок (например, литейный выпуск) получает чужой TE и не работает.
        super.onRemove(state, level, pos, newState, isMoving);
    }

    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) return;
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null) {
            be.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(handler -> {
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack stack = handler.getStackInSlot(i);
                    if (!stack.isEmpty()) {
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                    }
                }
            });
        }
    }

    protected void removeAllDummies(Level level, BlockPos corePos, Direction facing) {
        for (BlockPos p : getFilledPositions(corePos, facing)) {
            if (level.getBlockState(p).is(this)) {
                level.removeBlockEntity(p);
                level.removeBlock(p, false);
            }
        }
    }

    // ---------- Рендер и формы ----------
    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public VoxelShape getDetailedShape(BlockState state, CollisionContext context) {
        if (bounding.isEmpty()) return Shapes.block();
        VoxelShape shape = Shapes.empty();
        Direction rot = state.getValue(FACING);
        for (AABB aabb : bounding) {
            AABB rotated = getAABBRotationOffset(aabb, 0, 0, 0, rot);
            shape = Shapes.or(shape, Shapes.create(rotated));
        }
        return shape.optimize();
    }

    protected List<AABB> bounding = new ArrayList<>();

    public boolean useDetailedHitbox() {
        return !bounding.isEmpty();
    }

    @Nullable
    private VoxelShape getMultiblockShape(BlockGetter level, BlockPos pos, BlockState state, CollisionContext context) {
        if (useDetailedHitbox() && level instanceof LevelAccessor accessor) {
            BlockPos core = findCore(accessor, pos);
            if (core != null) {
                return getDetailedShape(state, context);
            }
        }
        return null;
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level,
                                        @NotNull BlockPos pos, @NotNull CollisionContext context) {
        VoxelShape shape = getMultiblockShape(level, pos, state, context);
        return shape != null ? shape : super.getShape(state, level, pos, context);
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(@NotNull BlockState state, @NotNull BlockGetter level,
                                                 @NotNull BlockPos pos, @NotNull CollisionContext context) {
        VoxelShape shape = getMultiblockShape(level, pos, state, context);
        return shape != null ? shape : super.getCollisionShape(state, level, pos, context);
    }

    public static AABB getAABBRotationOffset(AABB aabb, double x, double y, double z, Direction dir) {
        return switch (dir) {
            case SOUTH -> new AABB(-aabb.maxX, aabb.minY, -aabb.maxZ, -aabb.minX, aabb.maxY, -aabb.minZ).move(x, y, z);
            case EAST -> new AABB(aabb.minZ, aabb.minY, -aabb.maxX, aabb.maxZ, aabb.maxY, -aabb.minX).move(x, y, z);
            case WEST -> new AABB(-aabb.maxZ, aabb.minY, aabb.minX, -aabb.minZ, aabb.maxY, aabb.maxX).move(x, y, z);
            case NORTH, UP, DOWN -> aabb.move(x, y, z);
        };
    }

    // ---------- ICopiable ----------
    @Override
    public CompoundTag getSettings(Level world, BlockPos pos) {
        BlockPos core = findCore(world, pos);
        if (core != null && world.getBlockEntity(core) instanceof ICopiable copiable) {
            return copiable.getSettings(world, core);
        }
        return null;
    }

    @Override
    public void pasteSettings(CompoundTag nbt, int index, Level world, Player player, BlockPos pos) {
        BlockPos core = findCore(world, pos);
        if (core != null && world.getBlockEntity(core) instanceof ICopiable copiable) {
            copiable.pasteSettings(nbt, index, world, player, core);
        }
    }

    @Override
    public String[] infoForDisplay(Level world, BlockPos pos) {
        BlockPos core = findCore(world, pos);
        if (core != null && world.getBlockEntity(core) instanceof ICopiable copiable) {
            return copiable.infoForDisplay(world, core);
        }
        return null;
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }

    // ---------- Абстрактные методы ----------
    public abstract int[] getDimensions();
    public abstract int getZOffset();
    public int getHeightOffset() { return 0; }

    // ---------- Утилиты ----------
    public void makeExtra(LevelAccessor world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (!state.is(this)) return;
        if (state.getValue(DUMMY_STATE) != 0) return;

        boolean previousSafeRem = safeRem;
        setSafeRem(true);
        try {
            BlockState newState = state.setValue(DUMMY_STATE, 1);
            world.setBlock(pos, newState, 3);

            // В генерации block entity ещё нет: WorldGenRegion.setBlock кладёт на заглушку
            // отложенный тег DUMMY, а getBlockEntity сразу после него пишет
            // «Tried to access a block entity before it was created». Прокси-сущности там
            // не бывает вовсе, поэтому тег снимаем, а BE не спрашиваем (#204).
            if (world instanceof Level level && !level.isClientSide) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof TileEntityProxyBase proxy) {
                    proxy.setExtra(true);
                }
            } else {
                world.getChunk(pos).removeBlockEntity(pos);
            }
        } finally {
            setSafeRem(previousSafeRem);
        }
    }

    /**
     * Возвращает боксы для подсветки мультиблока (мировые координаты) — по
     * одному на регион формы. Наследники могут переопределять.
     */
    public List<AABB> getHighlightBoxes(Level level, BlockPos corePos, Direction rotation) {
        List<AABB> boxes = new ArrayList<>();
        for (int[] dim : getAllDimensions()) {
            BlockPos origin = regionOrigin(corePos, rotation, dim);
            int[] rot = MultiblockUtil.rotate(dim, rotation);
            boxes.add(new AABB(
                    origin.getX() - rot[4],
                    origin.getY() - rot[1],
                    origin.getZ() - rot[2],
                    origin.getX() + rot[5] + 1,
                    origin.getY() + rot[0] + 1,
                    origin.getZ() + rot[3] + 1));
        }
        return boxes;
    }

    public void removeExtra(Level world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (!state.is(this)) return;
        if (state.getValue(DUMMY_STATE) != 1) return;

        boolean previousSafeRem = safeRem;
        setSafeRem(true);
        try {
            BlockState newState = state.setValue(DUMMY_STATE, 0);
            world.setBlock(pos, newState, 3);

            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof TileEntityProxyBase proxy) {
                proxy.setExtra(false);
            }
        } finally {
            setSafeRem(previousSafeRem);
        }
    }

    public boolean hasExtra(BlockState state) { return isExtra(state); }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 10.0F)
                .noOcclusion()
                .requiresCorrectToolForDrops();
    }

    @Override
    public @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}
