package com.hbm.blocks.generic;

import com.hbm.api.block.IToolable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.deco.TileEntityDecoEmitter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.phys.BlockHitResult;

public class DecoEmitter extends BaseEntityBlock implements IToolable {
    public DecoEmitter(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.FACING);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new TileEntityDecoEmitter(pos, state); }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModTileEntity.DECO_EMITTER.get(), (world, pos, block, emitter) -> emitter.tick());
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                            InteractionHand hand, BlockHitResult hit) {
        var stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof DyeItem dye)
                || !(level.getBlockEntity(pos) instanceof TileEntityDecoEmitter emitter)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            emitter.dye(dye.getDyeColor().getFireworkColor());
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                                     float x, float y, float z, ToolType tool) {
        return level.getBlockEntity(pos) instanceof TileEntityDecoEmitter emitter && emitter.adjust(tool);
    }
}
