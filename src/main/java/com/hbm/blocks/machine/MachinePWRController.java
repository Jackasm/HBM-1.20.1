package com.hbm.blocks.machine;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.items.ModItems;
import com.hbm.blocks.generic.CTBlocks;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.pwr.TileEntityPWRController;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;

public class MachinePWRController extends Block implements EntityBlock, ITooltipProvider {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public MachinePWRController() {
        super(BlockPWRComponent.createProperties().pushReaction(PushReaction.BLOCK));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityPWRController(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.PWR_CONTROLLER.get()) return null;
        return (world, pos, current, tile) -> {
            if (tile instanceof TileEntityPWRController controller) {
                if (world.isClientSide) controller.clientTick();
                else controller.serverTick();
            }
        };
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        if (player.getItemInHand(hand).is(ModItems.PWR_PRINTER.get())) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof TileEntityPWRController controller))
            return InteractionResult.PASS;
        if (!controller.isAssembled()) {
            controller.assemble(player, state.getValue(FACING));
        } else {
            if (player instanceof ServerPlayer serverPlayer)
                NetworkHooks.openScreen(serverPlayer, controller, pos);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        CTBlocks.notifyArea(level, pos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof TileEntityPWRController core) {
                core.disassemble(null);
                core.dropInventory();
            }
            CTBlocks.notifyArea(level, pos);
        }
        super.onRemove(state, level, pos, replacement, moving);
    }
}
