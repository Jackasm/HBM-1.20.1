package com.hbm.blocks.machine;

import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityRefueler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

public final class BlockRefueler extends BaseEntityBlock {
    public BlockRefueler() {
        super(Properties.of().strength(5, 10).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion());
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> box(0, 0, 12, 16, 16, 16);
            case SOUTH -> box(0, 0, 0, 16, 16, 4);
            case WEST -> box(12, 0, 0, 16, 16, 16);
            case EAST -> box(0, 0, 0, 4, 16, 16);
            default -> throw new IllegalStateException("Vertical refueler");
        };
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityRefueler(pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModTileEntity.REFUELER.get(), TileEntityRefueler::tick);
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                            InteractionHand hand, BlockHitResult hit) {
        var stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || !(stack.getItem() instanceof IItemFluidIdentifier id)
                || !(level.getBlockEntity(pos) instanceof TileEntityRefueler station)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            var type = id.getType(level, pos, stack);
            if (type == null) return InteractionResult.FAIL;
            station.setFluidType(type);
            player.displayClientMessage(Component.translatable("block.hbm.refueler.type", type.getDescription())
                    .withStyle(ChatFormatting.YELLOW), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
