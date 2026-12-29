package com.hbm.blocks.network.pneumatic;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumaticPipeAnchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import org.jetbrains.annotations.NotNull;

public class PneumoPipeAnchor extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public PneumoPipeAnchor(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getClickedFace()); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new TileEntityPneumaticPipeAnchor(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModTileEntity.PIPE_ANCHOR_PNEUMATIC.get(),
                (world, pos, blockState, anchor) -> anchor.tick());
    }
    @Override public @NotNull RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override public @NotNull VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
        return switch (state.getValue(FACING).getOpposite()) {
            case DOWN -> box(4, 0, 4, 12, 12, 12);
            case UP -> box(4, 4, 4, 12, 16, 12);
            case NORTH -> box(4, 4, 0, 12, 12, 12);
            case SOUTH -> box(4, 4, 4, 12, 12, 16);
            case WEST -> box(0, 4, 4, 12, 12, 12);
            case EAST -> box(4, 4, 4, 16, 12, 12);
        };
    }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && level.getBlockEntity(pos) instanceof TileEntityPneumaticPipeAnchor anchor) anchor.disconnectAll();
        super.onRemove(state, level, pos, replacement, moving);
    }
}
