package com.hbm.blocks.machine.rbmk;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.MultiblockUtil;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import net.minecraft.util.Mth;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemTooling;
import com.hbm.blocks.IProxyController;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RBMKColumn extends BlockDummyable implements IProxyController, IToolable {
    public static final int COLUMN_HEIGHT = 3;
    public static final int MAX_COLUMN_HEIGHT = 15;

    private static int placementHeight(Level level) {
        return Mth.clamp(level.getGameRules().getInt(RBMKDials.COLUMN_HEIGHT), 1, MAX_COLUMN_HEIGHT);
    }
    public static final int AUTOLOADER_HEIGHT = 8;
    private static final VoxelShape AUTOLOADER_SHAFT = Block.box(6, 0, 6, 10, 16, 10);

    public static final EnumProperty<Lid> LID = EnumProperty.create("lid", Lid.class);
    private static final VoxelShape COVERED_SHAPE = Block.box(0, 0, 0, 16, 20, 16);

    public enum Lid implements StringRepresentable {
        NONE("none"), OPAQUE("opaque"), GLASS("glass");

        private final String name;

        Lid(String name) { this.name = name; }

        @Override public String getSerializedName() { return name; }

        ItemStack asItem() {
            return switch (this) {
                case NONE -> ItemStack.EMPTY;
                case OPAQUE -> new ItemStack(ModItems.RBMK_LID.get());
                case GLASS -> new ItemStack(ModItems.RBMK_LID_GLASS.get());
            };
        }
    }

    private final Kind kind;

    public RBMKColumn(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(LID, Lid.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LID);
    }

    public boolean supportsRemovableLid() {
        return !kind.isStandalone() && !kind.isControlChannel();
    }

    public boolean hasLid(Level level, BlockPos core) {
        BlockState top = level.getBlockState(core.above(heightAt(level, core)));
        return kind.isControlChannel() || top.is(this) && top.getValue(LID) != Lid.NONE;
    }

    public boolean installLid(Level level, BlockPos pos, Lid lid) {
        if (!supportsRemovableLid() || lid == Lid.NONE) {
            return false;
        }
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityRBMKColumn)) {
            return false;
        }
        BlockPos top = core.above(heightAt(level, core));
        BlockState state = level.getBlockState(top);
        if (!state.is(this) || isCore(state) || state.getValue(LID) != Lid.NONE) {
            return false;
        }
        if (level.isClientSide) {
            return true;
        }
        if (!level.setBlock(top, state.setValue(LID, lid), Block.UPDATE_ALL)) {
            return false;
        }
        level.playSound(null, top, lid == Lid.GLASS ? SoundEvents.GLASS_PLACE : SoundEvents.STONE_PLACE,
                SoundSource.BLOCKS, 1, 0.8F);
        return true;
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                           float x, float y, float z, ToolType tool) {
        if (tool != ToolType.SCREWDRIVER || !supportsRemovableLid()) {
            return false;
        }
        BlockPos core = findCore(level, pos);
        if (core == null) {
            return false;
        }
        BlockPos top = core.above(heightAt(level, core));
        BlockState state = level.getBlockState(top);
        if (!state.is(this) || state.getValue(LID) == Lid.NONE) {
            return false;
        }
        if (level.isClientSide) {
            return true;
        }
        if (!level.setBlock(top, state.setValue(LID, Lid.NONE), Block.UPDATE_ALL)) {
            return false;
        }
        popResource(level, top, state.getValue(LID).asItem());
        return true;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!safeRem && kind.isFuelChannel() && !replacement.is(this) && level instanceof ServerLevel server) {
            BlockPos core = isCore(state) ? pos : findCore(level, pos.below());
            if (core != null && level.getBlockEntity(core) instanceof TileEntityRBMKColumn column
                    && pos.getY() - core.getY() <= column.columnHeight()
                    && column.isDismantlingOverheat(level)) {
                column.meltWhileDismantling(server, this, pos);
                level.removeBlockEntity(pos);
                return;
            }
        }
        if (!safeRem && !level.isClientSide && !replacement.is(this)
                && state.getValue(LID) != Lid.NONE && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
            popResource(level, pos, state.getValue(LID).asItem());
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    public Kind kind() {
        return kind;
    }

    public enum Kind {
        PASSIVE, FUEL, MODERATED_FUEL, CONTROL, MODERATED_CONTROL, CONTROL_AUTO, BOILER, COOLER, REASIM_INLET, REASIM_OUTLET,
        STORAGE, AUTOLOADER, CONNECTOR, HEATER, OUTGASSER,
        REASIM_FUEL, MODERATED_REASIM_FUEL, REASIM_CONTROL, REASIM_CONTROL_AUTO;

        public boolean hasInventory() {
            return this == STORAGE || this == AUTOLOADER;
        }

        public boolean isStandalone() {
            return isReasimPort() || this == AUTOLOADER || this == CONNECTOR;
        }

        public boolean isReasimPort() {
            return this == REASIM_INLET || this == REASIM_OUTLET;
        }

        public boolean hasFluidPorts() {
            return this == BOILER || this == COOLER || this == HEATER || this == OUTGASSER || isReasimPort();
        }

        public boolean isFuelChannel() {
            return this == FUEL || this == MODERATED_FUEL || isReasimFuel();
        }

        public boolean isManualControl() {
            return this == CONTROL || this == MODERATED_CONTROL || this == REASIM_CONTROL;
        }

        public boolean isControlChannel() {
            return isManualControl() || isAutomaticControl();
        }

        public boolean isReasimFuel() {
            return this == REASIM_FUEL || this == MODERATED_REASIM_FUEL;
        }

        public boolean isAutomaticControl() {
            return this == CONTROL_AUTO || this == REASIM_CONTROL_AUTO;
        }

        public boolean needsControlPower() {
            return this == REASIM_CONTROL || this == REASIM_CONTROL_AUTO;
        }

        public boolean isModerated() {
            return this == MODERATED_FUEL || this == MODERATED_CONTROL || this == MODERATED_REASIM_FUEL;
        }
    }

    private int heightAt(Level level, BlockPos core) {
        return level.getBlockEntity(core) instanceof TileEntityRBMKColumn column ? column.columnHeight() : height();
    }

    @Override
    public int[] getDimensions() {
        return new int[] {height(), 0, 0, 0, 0, 0};
    }

    private int height() {
        return kind == Kind.AUTOLOADER ? AUTOLOADER_HEIGHT : kind.isStandalone() ? 0 : COLUMN_HEIGHT;
    }

    @Override
    public int[][] getAllPorts(Direction direction) {
        return kind.hasFluidPorts() && !kind.isReasimPort()
                ? new int[][] {{0, COLUMN_HEIGHT, 0, Direction.UP.get3DDataValue()}}
                : super.getAllPorts(direction);
    }

    @Override
    protected void fillSpace(LevelAccessor level, BlockPos originalPos, BlockPos core, Direction direction) {
        if (!kind.isStandalone() && level instanceof Level world) {
            int height = placementHeight(world);
            if (world.getBlockEntity(core) instanceof TileEntityRBMKColumn column) column.setColumnHeight(height);
            MultiblockUtil.fillRegion(level, core, new int[]{height, 0, 0, 0, 0, 0}, direction, this);
            if (kind.hasFluidPorts()) makeExtra(level, core.above(height));
            return;
        }
        super.fillSpace(level, originalPos, core, direction);
        if (kind == Kind.AUTOLOADER) {
            for (int height = 1; height <= AUTOLOADER_HEIGHT; height++) {
                makeExtra(level, core.above(height));
            }
        }
    }

    @Override
    public int getZOffset() {
        return 0;
    }

    @Override
    public boolean checkRequirement(Level level, BlockPos originalPos, BlockPos corePos, Direction direction) {
        int height = kind.isStandalone() ? height() : placementHeight(level);
        if (level.isOutsideBuildHeight(corePos.above(height))) return false;
        if (kind.isStandalone()) return super.checkRequirement(level, originalPos, corePos, direction);
        if (!corePos.equals(originalPos) && !MultiblockUtil.canReplaceForMultiblock(level.getBlockState(corePos))) return false;
        for (int step = 1; step <= height; step++) {
            BlockPos part = corePos.above(step);
            if (!part.equals(originalPos) && !MultiblockUtil.canReplaceForMultiblock(level.getBlockState(part))) return false;
        }
        return true;
    }

    @Override
    protected void removeAllDummies(Level level, BlockPos core, Direction facing) {
        int height = heightAt(level, core);
        for (int step = 1; step <= height; step++) {
            BlockPos part = core.above(step);
            BlockState state = level.getBlockState(part);
            if (!state.is(this) || isCore(state)) continue;
            level.removeBlockEntity(part);
            level.removeBlock(part, false);
        }
    }

    @Override
    protected Direction getDirModified(Direction direction) {
        return Direction.NORTH;
    }

    @Override
    protected Direction getDummyFacing(BlockState state) {
        return Direction.DOWN;
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return kind == Kind.AUTOLOADER ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level,
                                       @NotNull BlockPos pos, @NotNull CollisionContext context) {
        if (state.getValue(LID) != Lid.NONE) {
            return COVERED_SHAPE;
        }
        if (kind == Kind.AUTOLOADER && level instanceof LevelAccessor accessor) {
            BlockPos core = findCore(accessor, pos);
            if (core != null && pos.getY() - core.getY() < 4) {
                return AUTOLOADER_SHAFT;
            }
        }
        return super.getShape(state, level, pos, context);
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(@NotNull BlockState state, @NotNull BlockGetter level,
                                                @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return kind == Kind.AUTOLOADER || state.getValue(LID) != Lid.NONE ? getShape(state, level, pos, context)
                : super.getCollisionShape(state, level, pos, context);
    }

    @Override
    public @NotNull VoxelShape getOcclusionShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return kind == Kind.AUTOLOADER ? Shapes.empty() : super.getOcclusionShape(state, level, pos);
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand,
                                          @NotNull BlockHitResult hit) {
        if (supportsRemovableLid() && player.getItemInHand(hand).getItem() instanceof ItemTooling tool
                && tool.getToolType() == ToolType.SCREWDRIVER) {
            BlockPos core = findCore(level, pos);
            if (core != null && hasLid(level, core)) {
                return InteractionResult.PASS;
            }
        }
        if (kind.hasInventory() || kind.isAutomaticControl() || kind == Kind.OUTGASSER
                || (kind == Kind.HEATER && player.getItemInHand(hand).isEmpty() && !player.isShiftKeyDown())) {
            return super.use(state, level, pos, player, hand, hit);
        }
        if (kind == Kind.PASSIVE || kind == Kind.CONNECTOR) {
            return InteractionResult.PASS;
        }
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityRBMKColumn column)) {
            return InteractionResult.PASS;
        }
        return column.interact(player, hand);
    }

    @Override
    public List<ItemStack> getMachineDrops(Level level, BlockPos pos, BlockState state, @Nullable BlockEntity core) {
        if (kind.isFuelChannel() && core instanceof TileEntityRBMKColumn column && column.isDismantlingOverheat(level)) {
            return List.of();
        }
        return super.getMachineDrops(level, pos, state, core);
    }

    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TileEntityRBMKColumn column) {
            ItemStack fuel = column.removeFuel();
            if (!fuel.isEmpty() && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
                popResource(level, pos, fuel);
            }
        }
        super.handleDrops(level, pos, state);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) {
            return kind == Kind.CONNECTOR ? new TileEntityProxyCombo(pos, state).setFluid()
                    : TileEntityRBMKColumn.create(pos, state);
        }
        if (kind == Kind.AUTOLOADER && isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setInventory();
        }
        if (kind.hasFluidPorts() && !kind.isReasimPort() && isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setFluid();
        }
        return null;
    }

    @Override
    public @Nullable BlockEntity getCore(Level level, BlockPos pos) {
        if (kind != Kind.CONNECTOR) {
            return null;
        }
        for (int height = 1; height <= 2; height++) {
            BlockPos above = pos.above(height);
            if (level.getBlockEntity(above) instanceof TileEntityRBMKColumn column
                    && column.getBlockState().getBlock() instanceof RBMKColumn block
                    && block.kind.hasFluidPorts() && !block.kind.isReasimPort()
                    && pos.equals(lowerConnector(level, above))) {
                return column;
            }
        }
        return null;
    }

    public static @Nullable BlockPos lowerConnector(Level level, BlockPos core) {
        if (level.getBlockState(core.below(2)).is(ModBlocks.RBMK_LOADER.get())) {
            return core.below(2);
        }
        return level.getBlockState(core.below()).is(ModBlocks.RBMK_LOADER.get()) ? core.below() : null;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || !isCore(state)) {
            return null;
        }
        return createTickerHelper(type, ModTileEntity.RBMK_COLUMN.get(), TileEntityRBMKColumn::serverTick);
    }
}
