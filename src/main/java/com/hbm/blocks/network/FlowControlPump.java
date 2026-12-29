package com.hbm.blocks.network;

import com.hbm.blocks.BlockDummyable;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityFlowControlPump;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class FlowControlPump extends BlockDummyable {
    public FlowControlPump(Properties properties) {
        super(properties);
    }

    @Override public int[] getDimensions() { return new int[] {0, 0, 0, 0, 1, 1}; }
    @Override public int getZOffset() { return 0; }

    @Override
    public int[][] getAllPorts(Direction facing) {
        return new int[][] {{1, 0, 0, Direction.EAST.ordinal()}, {-1, 0, 0, Direction.WEST.ordinal()}};
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityFlowControlPump(pos, state);
        return isExtra(state) ? new TileEntityFlowControlPump.Port(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || !isCore(state) ? null
                : createTickerHelper(type, ModTileEntity.FLOW_CONTROL_PUMP.get(), (world, pos, block, pump) -> pump.tick());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return isCore(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityFlowControlPump pump)) return InteractionResult.PASS;
        var held = player.getItemInHand(hand);
        if (held.getItem() instanceof IItemFluidIdentifier identifier) {
            if (!level.isClientSide) {
                var fluid = identifier.getType(level, pos, held);
                player.displayClientMessage(pump.configureFluid(fluid) ? fluid.getDescription()
                        : Component.translatable("hbm.flow_pump.empty"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        return standardOpenBehavior(level, pos, player, getGuiID()) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }
}
