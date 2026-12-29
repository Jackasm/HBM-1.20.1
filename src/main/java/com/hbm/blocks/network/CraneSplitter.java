package com.hbm.blocks.network;

import com.hbm.api.block.IToolable;
import com.hbm.tileentity.network.TileEntityCraneSplitter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Two-lane crane splitter. The left half owns the block entity; the right
 * half is a linked dummy with its own screwdriver target.
 */
public class CraneSplitter extends BaseEntityBlock implements IToolable {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty RIGHT_HALF = BooleanProperty.create("right_half");

    public CraneSplitter() {
        super(Properties.of().strength(2.5F).sound(SoundType.METAL).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(RIGHT_HALF, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, RIGHT_HALF);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        BlockPos other = context.getClickedPos().relative(facing.getClockWise());
        return context.getLevel().getBlockState(other).canBeReplaced(context)
                && context.getLevel().getWorldBorder().isWithinBounds(other)
                ? defaultBlockState().setValue(FACING, facing).setValue(RIGHT_HALF, false)
                : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            net.minecraft.world.entity.LivingEntity placer, net.minecraft.world.item.ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!state.getValue(RIGHT_HALF)) {
            BlockPos other = pos.relative(state.getValue(FACING).getClockWise());
            level.setBlock(other, state.setValue(RIGHT_HALF, true), 3);
        }
    }

    /**
     * The right dummy removes its core without drops. Supply its one item
     * through the regular loot path so explosions and player mining agree.
     * Creative mining bypasses block drops as usual.
     */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return state.getValue(RIGHT_HALF) ? List.of(new ItemStack(this)) : super.getDrops(state, params);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock())) {
            BlockPos other = pos.relative(state.getValue(FACING).getClockWise(),
                    state.getValue(RIGHT_HALF) ? -1 : 1);
            BlockState otherState = level.getBlockState(other);
            if (otherState.is(this) && otherState.getValue(RIGHT_HALF) != state.getValue(RIGHT_HALF)
                    && otherState.getValue(FACING) == state.getValue(FACING)) {
                level.removeBlock(other, false);
            }
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                           float hitX, float hitY, float hitZ, ToolType tool) {
        if (tool != ToolType.SCREWDRIVER || !player.mayBuild() || !level.mayInteract(player, pos)) return false;
        if (level.isClientSide) return true;
        BlockState state = level.getBlockState(pos);
        BlockPos core = state.getValue(RIGHT_HALF) ? pos.relative(state.getValue(FACING).getCounterClockWise()) : pos;
        BlockState coreState = level.getBlockState(core);
        if (!coreState.is(this) || coreState.getValue(RIGHT_HALF)
                || coreState.getValue(FACING) != state.getValue(FACING)) return false;
        if (!(level.getBlockEntity(core) instanceof TileEntityCraneSplitter splitter)) return false;

        splitter.adjustRatio(!state.getValue(RIGHT_HALF), player.isShiftKeyDown() ? -1 : 1);
        return true;
    }

    // The original splitter OBJ occupies 12 of the 16 vertical pixels.
    private static final VoxelShape HALF_SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return HALF_SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(RIGHT_HALF) ? null : new TileEntityCraneSplitter(pos, state);
    }
}
