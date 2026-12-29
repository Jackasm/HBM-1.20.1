package com.hbm.blocks.network;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityCableBaseNT;
import com.hbm.tileentity.storage.TileEntityBatteryREDD;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class MachineBatteryREDD extends BlockDummyable {
    public MachineBatteryREDD(Properties properties) {
        super(properties);
    }

    @Override public int[] getDimensions() { return new int[] {9, 0, 2, 2, 4, 4}; }
    @Override public int getZOffset() { return -2; }

    @Override
    public int[][] getAllPorts(Direction facing) {
        return new int[][] {
                {2, 0, 2, Direction.SOUTH.ordinal()}, {-2, 0, 2, Direction.SOUTH.ordinal()},
                {2, 0, -2, Direction.NORTH.ordinal()}, {-2, 0, -2, Direction.NORTH.ordinal()},
                {4, 0, 0, Direction.EAST.ordinal()}, {-4, 0, 0, Direction.WEST.ordinal()}
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityBatteryREDD(pos, state);
        return isExtra(state) ? new TileEntityCableBaseNT(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !isCore(state) ? null
                : createTickerHelper(type, ModTileEntity.REDD_BATTERY.get(), (world, pos, block, battery) -> battery.tick());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return isCore(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override
    public List<ItemStack> getMachineDrops(Level level, BlockPos core, BlockState state, BlockEntity tile) {
        return tile instanceof TileEntityBatteryREDD battery ? battery.getDrops(this) : super.getMachineDrops(level, core, state, tile);
    }
}
