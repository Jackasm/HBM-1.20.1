package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.storage.TileEntityBat9000;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public class MachineBat9000 extends BlockDummyable {

    public MachineBat9000(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{4, 0, 2, 2, 1, 1}; }
    @Override public int getZOffset() { return -2; }

    @Override
    public int[][] getAllDimensions() {
        return new int[][]{getDimensions(), {4, 0, 1, 1, 2, -2}, {4, 0, 1, 1, -2, 2}};
    }

    @Override
    public int[][] getAllPorts(Direction facing) {
        return new int[][]{
                {1, 0, 2, Direction.SOUTH.ordinal()}, {-1, 0, 2, Direction.SOUTH.ordinal()},
                {1, 0, -2, Direction.NORTH.ordinal()}, {-1, 0, -2, Direction.NORTH.ordinal()},
                {2, 0, 1, Direction.EAST.ordinal()}, {2, 0, -1, Direction.EAST.ordinal()},
                {-2, 0, 1, Direction.WEST.ordinal()}, {-2, 0, -1, Direction.WEST.ordinal()}
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) {
            return new TileEntityBat9000(pos, state);
        }
        if (isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setFluid();
        }
        return null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.BAT9000.get()) return null;
        return (world, pos, blockState, entity) -> ((TileEntityBat9000) entity).tick();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!player.isShiftKeyDown()) return super.use(state, level, pos, player, hand, hit);
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityBat9000 tank)) {
            return InteractionResult.PASS;
        }
        var stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof IItemFluidIdentifier identifier && !level.isClientSide) {
            var type = identifier.getType(level, core, stack);
            tank.tank.setType(type);
            tank.setChanged();
            player.sendSystemMessage(Component.translatable("hbm.bat9000.changed_type", type.getDescription()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public List<ItemStack> getMachineDrops(Level level, BlockPos pos, BlockState state, BlockEntity core) {
        return core instanceof TileEntityBat9000 tank ? tank.getDrops(this) : super.getMachineDrops(level, pos, state, core);
    }

    @Override public boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockPos core = findCore(level, pos);
        return core != null && level.getBlockEntity(core) instanceof TileEntityBat9000 tank
                ? tank.getComparatorPower() : 0;
    }
}
