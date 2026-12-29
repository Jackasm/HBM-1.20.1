package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityRockMill;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class RockMill extends BlockDummyable {
    public RockMill(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{2, 0, 2, 2, 2, 2}; }
    @Override public int getZOffset() { return -2; }

    @Override public int[][] getAllPorts(Direction facing) {
        return new int[][] {
                {2, 0, 1, Direction.EAST.get3DDataValue()}, {2, 0, -1, Direction.EAST.get3DDataValue()},
                {-2, 0, 1, Direction.WEST.get3DDataValue()}, {-2, 0, -1, Direction.WEST.get3DDataValue()},
                {1, 0, 2, Direction.SOUTH.get3DDataValue()}, {-1, 0, 2, Direction.SOUTH.get3DDataValue()},
                {1, 0, -2, Direction.NORTH.get3DDataValue()}, {-1, 0, -2, Direction.NORTH.get3DDataValue()}
        };
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityRockMill(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        return null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.ROCK_MILL.get()) return null;
        return (world, pos, current, entity) -> ((TileEntityRockMill) entity).tick();
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                            InteractionHand hand, BlockHitResult hit) {
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityRockMill mill)) return InteractionResult.PASS;
        if (player instanceof ServerPlayer serverPlayer) NetworkHooks.openScreen(serverPlayer, mill, core);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
