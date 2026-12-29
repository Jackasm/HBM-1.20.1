package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityCargoElevator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

public final class BlockCargoElevator extends BlockDummyable {
    public BlockCargoElevator() {
        super(Properties.of().strength(5, 10).sound(SoundType.METAL).noOcclusion().dynamicShape().noLootTable());
    }

    @Override public int[] getDimensions() { return new int[]{0, 0, 1, 1, 1, 1}; }
    @Override public int getZOffset() { return 1; }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCore(state) ? new TileEntityCargoElevator(pos, state) : null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return isCore(state) ? createTickerHelper(type, ModTileEntity.CARGO_ELEVATOR.get(), TileEntityCargoElevator::tick) : null;
    }

    private TileEntityCargoElevator elevator(BlockGetter world, BlockPos pos) {
        while (!world.isOutsideBuildHeight(pos)) {
            var state = world.getBlockState(pos);
            if (!state.is(this)) return null;
            if (isCore(state)) return world.getBlockEntity(pos) instanceof TileEntityCargoElevator lift ? lift : null;
            if (!isExtra(state)) break;
            pos = pos.below();
        }
        if (!(world instanceof LevelAccessor level)) return null;
        var core = super.findCore(level, pos);
        return core != null && world.getBlockEntity(core) instanceof TileEntityCargoElevator lift ? lift : null;
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                             InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        var lift = elevator(level, pos);
        if (lift == null) return InteractionResult.FAIL;
        var stack = player.getItemInHand(hand);
        if (stack.is(asItem())) {
            if (lift.extend(this) && !player.isCreative()) stack.shrink(1);
        } else lift.toggle();
        return InteractionResult.CONSUME;
    }

    @Override public List<ItemStack> getMachineDrops(Level level, BlockPos pos, BlockState state, BlockEntity be) {
        List<ItemStack> drops = new ArrayList<>();
        if (be instanceof TileEntityCargoElevator lift) {
            for (int n = lift.height() + 1; n > 0; n -= 64) drops.add(new ItemStack(this, Math.min(n, 64)));
        }
        return drops;
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!isExtra(state)) {
            super.onRemove(state, level, pos, replacement, moving);
        } else if (!safeRem && !replacement.is(this)) {
            // Avoid recursively breaking a whole column before reaching the base.
            var lift = elevator(level, pos.below());
            if (lift != null) level.removeBlock(lift.getBlockPos(), false);
        }
    }

    @Override protected void removeAllDummies(Level level, BlockPos core, Direction facing) {
        if (level.getBlockEntity(core) instanceof TileEntityCargoElevator lift && lift.height() > 0) {
            // Remove bottom first so no remaining section points back to a live core.
            for (BlockPos p : BlockPos.betweenClosed(core.offset(-1, 1, -1), core.offset(1, lift.height(), 1))) {
                var state = level.getBlockState(p);
                if (state.is(this) && isExtra(state)) level.removeBlock(p, false);
            }
        }
        super.removeAllDummies(level, core, facing);
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        var lift = elevator(world, pos);
        if (lift == null) return Shapes.empty();
        var core = lift.getBlockPos();
        int x = pos.getX() - core.getX(), z = pos.getZ() - core.getZ();
        VoxelShape shape = Shapes.empty();
        if (x != 0 && z != 0) {
            double u = x < 0 ? 0 : 0.75, v = z < 0 ? 0 : 0.75;
            shape = Shapes.box(u, 0, v, u + 0.25, 1, v + 0.25);
        }
        double top = core.getY() + 1 + lift.extension() - pos.getY();
        if (top > 0 && top < 1.25) {
            shape = Shapes.or(shape, Shapes.box(0, Math.max(0, top - 0.25), 0, 1, Math.min(1, top), 1));
        }
        return shape;
    }

    @Override public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return getShape(state, world, pos, context);
    }
}
