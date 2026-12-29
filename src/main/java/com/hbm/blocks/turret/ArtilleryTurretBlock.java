package com.hbm.blocks.turret;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.turret.TileEntityArtilleryTurret;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ArtilleryTurretBlock extends StandardTurretBlock {
    public ArtilleryTurretBlock(StandardTurret variant) {
        super(variant);
    }

    @Override public int[] getDimensions() { return new int[]{1, 0, 2, 1, 2, 1}; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityArtilleryTurret(pos, state);
        return isExtra(state) ? new TileEntityProxyCombo(pos, state).setInventory().setPower() : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.TURRET_ARTILLERY.get()) return null;
        return (world, pos, block, tile) -> ((TileEntityArtilleryTurret) tile).tick();
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getDetailedShape(BlockState state,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.block();
    }
}
