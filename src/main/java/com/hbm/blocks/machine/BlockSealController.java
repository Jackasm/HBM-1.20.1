package com.hbm.blocks.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IBomb;
import com.hbm.tileentity.machine.TileEntitySealHatch;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;

public class BlockSealController extends HorizontalDirectionalBlock implements IBomb {
    private static final int MAX_RADIUS = 6;

    public BlockSealController(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(BlockStateProperties.POWERED, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BlockStateProperties.POWERED);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(BlockStateProperties.POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) toggle(server, pos, state);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (!(level instanceof ServerLevel server)) return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(BlockStateProperties.POWERED)) return;
        level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, powered), Block.UPDATE_CLIENTS);
        if (powered) toggle(server, pos, state);
    }

    @Override
    public BombReturnCode explode(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server)) return BombReturnCode.UNDEFINED;
        return toggle(server, pos, level.getBlockState(pos)) ? BombReturnCode.TRIGGERED : BombReturnCode.ERROR_INCOMPATIBLE;
    }

    private boolean toggle(ServerLevel level, BlockPos controller, BlockState state) {
        if (!state.is(this)) return false;
        Frame frame = findFrame(level, controller, state.getValue(FACING));
        if (frame == null) return false;

        var owned = new ArrayList<BlockPos>();
        boolean allClear = true;
        for (BlockPos pos : frame.interior()) {
            if (level.getBlockEntity(pos) instanceof TileEntitySealHatch hatch && hatch.belongsTo(controller)) {
                owned.add(pos.immutable());
            } else if (!level.isEmptyBlock(pos)) {
                allClear = false;
            }
        }
        if (!owned.isEmpty()) {
            for (BlockPos pos : owned) level.removeBlock(pos, false);
            return true;
        }

        if (!allClear || !level.getEntitiesOfClass(LivingEntity.class, frame.bounds(), entity -> entity.isAlive() && !entity.isSpectator()).isEmpty()) {
            return false;
        }
        var placed = new ArrayList<BlockPos>();
        for (BlockPos pos : frame.interior()) {
            if (!level.isEmptyBlock(pos) || !level.setBlock(pos, ModBlocks.SEAL_HATCH.get().defaultBlockState(), Block.UPDATE_ALL)) {
                for (BlockPos part : placed) level.removeBlock(part, false);
                return false;
            }
            if (!(level.getBlockEntity(pos) instanceof TileEntitySealHatch hatch)) {
                level.removeBlock(pos, false);
                for (BlockPos part : placed) level.removeBlock(part, false);
                return false;
            }
            hatch.bind(controller, frame.radius());
            placed.add(pos.immutable());
        }
        return true;
    }

    private Frame findFrame(Level level, BlockPos controller, Direction facing) {
        for (int radius = 1; radius <= MAX_RADIUS; radius++) {
            Frame frame = new Frame(controller.relative(facing.getOpposite(), radius), radius);
            if (frame.isValid(level)) return frame;
        }
        return null;
    }

    public static boolean validatesHatch(Level level, BlockPos controller, BlockPos hatch, int radius) {
        if (radius < 1 || radius > MAX_RADIUS) return false;
        BlockState state = level.getBlockState(controller);
        if (!(state.getBlock() instanceof BlockSealController)) return false;
        var frame = new Frame(controller.relative(state.getValue(FACING).getOpposite(), radius), radius);
        return hatch.getY() == frame.center().getY()
                && Math.abs(hatch.getX() - frame.center().getX()) < radius
                && Math.abs(hatch.getZ() - frame.center().getZ()) < radius
                && frame.isValid(level);
    }

    public static boolean frameAreaLoaded(Level level, BlockPos controller, int radius) {
        return level.hasChunksAt(controller.offset(-radius * 2, 0, -radius * 2),
                controller.offset(radius * 2, 0, radius * 2));
    }

    private record Frame(BlockPos center, int radius) {
        boolean isValid(Level level) {
            if (!level.hasChunksAt(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) return false;
            for (int i = -radius; i <= radius; i++) {
                if (!isFrameBlock(level.getBlockState(center.offset(i, 0, -radius)))
                        || !isFrameBlock(level.getBlockState(center.offset(i, 0, radius)))
                        || !isFrameBlock(level.getBlockState(center.offset(-radius, 0, i)))
                        || !isFrameBlock(level.getBlockState(center.offset(radius, 0, i)))) return false;
            }
            return true;
        }

        Iterable<BlockPos> interior() {
            int inner = radius - 1;
            return BlockPos.betweenClosed(center.offset(-inner, 0, -inner), center.offset(inner, 0, inner));
        }

        AABB bounds() {
            return new AABB(center.offset(1 - radius, 0, 1 - radius), center.offset(radius, 1, radius));
        }

        private static boolean isFrameBlock(BlockState state) {
            return state.is(ModBlocks.SEAL_FRAME.get()) || state.is(ModBlocks.SEAL_CONTROLLER.get());
        }
    }
}
