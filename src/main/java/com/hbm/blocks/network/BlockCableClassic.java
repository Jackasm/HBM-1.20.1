package com.hbm.blocks.network;

import com.hbm.util.Library;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Та же сеть HE, что у нового кабеля, но классическая геометрия 5/16. */
public class BlockCableClassic extends BlockCable {
    public static final BooleanProperty[] CONNECTIONS = {BlockStateProperties.DOWN, BlockStateProperties.UP, BlockStateProperties.NORTH, BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.EAST};
    public BlockCableClassic(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any();
        for (BooleanProperty property : CONNECTIONS) state = state.setValue(property, false);
        registerDefaultState(state);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(CONNECTIONS); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return connections(defaultBlockState(), context.getLevel(), context.getClickedPos()); }
    private BlockState connections(BlockState state, Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) state = state.setValue(CONNECTIONS[direction.ordinal()], Library.canConnect(level, pos.relative(direction), direction));
        return state;
    }
    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, block, from, moving);
        if (!level.isClientSide) {
            BlockState next = connections(state, level, pos);
            if (next != state) level.setBlock(pos, next, 2);
        }
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
}
