package com.hbm.blocks.machine.rbmk;

import com.hbm.api.block.IToolable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKDisplay;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRadioPanel;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKTerminal;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RBMKMiniPanel extends BaseEntityBlock implements IToolable {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public enum Kind {
        BLANK(0, 0), DISPLAY(0, 0), KEYPAD(4, 2), LEVER(2, 1), INDICATOR(6, 2), GAUGE(4, 2), NUMITRON(2, 2), GRAPH(2, 2), TERMINAL(0, 0);

        public final int count;
        public final int rows;

        Kind(int count, int rows) {
            this.count = count;
            this.rows = rows;
        }

        public int columns() { return count / rows; }
        public boolean sendsCommands() { return this == KEYPAD || this == LEVER; }
        public boolean hasBounds() { return this == INDICATOR || this == GAUGE || this == GRAPH; }
    }

    private final Kind kind;

    public RBMKMiniPanel(Kind kind) {
        super(Properties.of().strength(3F, 30F).requiresCorrectToolForDrops().noOcclusion());
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> box(0, 0, 0, 16, 16, 12);
            case WEST -> box(4, 0, 0, 16, 16, 16);
            case EAST -> box(0, 0, 0, 12, 16, 16);
            default -> box(0, 0, 4, 16, 16, 16);
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (kind) {
            case BLANK -> null;
            case DISPLAY -> new TileEntityRBMKDisplay(pos, state);
            case TERMINAL -> new TileEntityRBMKTerminal(pos, state);
            default -> new TileEntityRBMKRadioPanel(pos, state);
        };
    }

    public Kind kind() { return kind; }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (kind == Kind.TERMINAL && !player.isShiftKeyDown()
                && level.getBlockEntity(pos) instanceof TileEntityRBMKTerminal terminal) {
            if (player instanceof ServerPlayer serverPlayer) NetworkHooks.openScreen(serverPlayer, terminal, pos);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        Direction face = state.getValue(FACING);
        if (!kind.sendsCommands() || player.isShiftKeyDown() || hit.getDirection() != face
                || !(level.getBlockEntity(pos) instanceof TileEntityRBMKRadioPanel panel)) {
            return InteractionResult.PASS;
        }
        double x = hit.getLocation().x - pos.getX();
        double z = hit.getLocation().z - pos.getZ();
        double horizontal = switch (face) {
            case EAST -> z;
            case SOUTH -> 1 - x;
            case WEST -> 1 - z;
            default -> x;
        };
        int column = net.minecraft.util.Mth.clamp((int) (horizontal * kind.columns()), 0, kind.columns() - 1);
        int row = net.minecraft.util.Mth.clamp((int) ((1 - (hit.getLocation().y - pos.getY())) * kind.rows),
                0, kind.rows - 1);
        int index = row * kind.columns() + column;
        if (!panel.settings(index).active()) return InteractionResult.PASS;
        if (!level.isClientSide) panel.activate(index);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return switch (kind) {
            case BLANK -> null;
            case DISPLAY -> createTickerHelper(type, ModTileEntity.RBMK_DISPLAY.get(), TileEntityRBMKDisplay::serverTick);
            case TERMINAL -> createTickerHelper(type, ModTileEntity.RBMK_TERMINAL.get(), TileEntityRBMKTerminal::serverTick);
            default -> createTickerHelper(type, ModTileEntity.RBMK_RADIO_PANEL.get(), TileEntityRBMKRadioPanel::serverTick);
        };
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                           float hitX, float hitY, float hitZ, ToolType tool) {
        if (kind == Kind.BLANK || kind == Kind.TERMINAL || tool != ToolType.SCREWDRIVER) return false;
        if (!level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof TileEntityRBMKDisplay screen) {
                screen.rotateGrid();
            } else if (player instanceof ServerPlayer serverPlayer
                    && level.getBlockEntity(pos) instanceof TileEntityRBMKRadioPanel panel) {
                NetworkHooks.openScreen(serverPlayer, panel, pos);
            }
        }
        return true;
    }
}