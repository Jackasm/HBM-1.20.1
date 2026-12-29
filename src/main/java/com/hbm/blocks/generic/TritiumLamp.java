package com.hbm.blocks.generic;

import com.hbm.blocks.ISpotlight;
import com.hbm.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Один ID вместо пары on/off; освещение лучами по шести сторонам сохранено. */
public final class TritiumLamp extends Block implements ISpotlight {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public TritiumLamp(Properties properties) { super(properties); registerDefaultState(stateDefinition.any().setValue(POWERED, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(POWERED); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos())); }
    @Override public int getBeamLength() { return 8; }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!level.isClientSide) { updatePower(state, level, pos); if (state.getValue(POWERED)) propagate(level, pos); }
    }
    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        if (!level.isClientSide) {
            updatePower(state, level, pos);
            if (level.hasNeighborSignal(pos)) propagate(level, pos);
        }
    }
    private void updatePower(BlockState state, Level level, BlockPos pos) {
        boolean signal = level.hasNeighborSignal(pos);
        if (state.getValue(POWERED) && !signal) level.scheduleTick(pos, this, 4);
        else if (!state.getValue(POWERED) && signal) {
            level.setBlock(pos, state.setValue(POWERED, true), 2);
            propagate(level, pos);
        }
    }
    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED) && !level.hasNeighborSignal(pos)) level.setBlock(pos, state.setValue(POWERED, false), 2);
    }
    public void propagate(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) for (int i = 1; i <= getBeamLength(); i++) {
            BlockPos beam = pos.relative(direction, i);
            BlockState current = level.getBlockState(beam);
            if (!current.isAir() && !current.is(ModBlocks.TRITIUM_LAMP_BEAM.get())) break;
            if (current.isAir()) level.setBlock(beam, ModBlocks.TRITIUM_LAMP_BEAM.get().defaultBlockState(), 2);
        }
    }
}
