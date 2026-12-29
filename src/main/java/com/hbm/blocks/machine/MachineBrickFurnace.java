package com.hbm.blocks.machine;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityFurnaceBrick;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineBrickFurnace extends FurnaceBlock {
    public MachineBrickFurnace() {
        super(Properties.of().strength(5, 10).requiresCorrectToolForDrops()
                .lightLevel(state -> state.getValue(LIT) ? 13 : 0));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityFurnaceBrick(pos, state);
    }

    @Override protected void openContainer(Level level, BlockPos pos, Player player) {
        if (level.getBlockEntity(pos) instanceof TileEntityFurnaceBrick furnace) player.openMenu(furnace);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModTileEntity.MACHINE_FURNACE_BRICK.get(),
                (world, pos, block, furnace) -> furnace.tick());
    }
}
