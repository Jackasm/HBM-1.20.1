package com.hbm.blocks.turret;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.turret.TileEntityStandardTurret;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StandardTurretBlock extends TurretBaseNT {
    public final StandardTurret turret;

    public StandardTurretBlock(StandardTurret turret) {
        super(createProperties().noLootTable());
        this.turret = turret;
    }

    @Override
    public int getZOffset() {
        return -getDimensions()[2];
    }

    @Override
    protected int getPlacementLateralOffset() {
        int[] dimensions = getDimensions();
        return dimensions[5] - (dimensions[4] + dimensions[5]) / 2;
    }

    public net.minecraft.world.phys.Vec3 getModelOffset(Direction facing) {
        int[] bounds = com.hbm.blocks.MultiblockUtil.rotate(getDimensions(), facing);
        return new net.minecraft.world.phys.Vec3(
                (1 + bounds[5] - bounds[4]) / 2.0, 0,
                (1 + bounds[3] - bounds[2]) / 2.0);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getDetailedShape(state, context);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getDetailedShape(state, context);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return TileEntityStandardTurret.create(pos, state);
        // Временное состояние при установке не должно оставлять прокси на месте ядра.
        if (!isExtra(state)) return null;
        if (turret == StandardTurret.FRITZ) return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        return new TileEntityProxyCombo(pos, state).setInventory().setPower();
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.TURRET_STANDARD.get()) return null;
        return (world, pos, block, tile) -> ((TileEntityStandardTurret) tile).tick();
    }

    @Override
    public VoxelShape getDetailedShape(BlockState state, CollisionContext context) {
        return Shapes.box(0, 0, 0, 1, 0.5, 1);
    }

    @Override
    public java.util.List<BlockPos> getPortPositions(BlockPos core, Direction facing) {
        var ports = com.hbm.blocks.MultiblockUtil.regionPositions(core, getDimensions(), facing);
        ports.add(core);
        return ports;
    }

    @Override
    public java.util.List<com.hbm.util.Library.PosDir> getPortConnections(BlockPos core, Direction facing) {
        var cells = getPortPositions(core, facing);
        var ports = new java.util.ArrayList<com.hbm.util.Library.PosDir>();
        for (BlockPos cell : cells) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                var neighbor = cell.relative(side);
                if (!cells.contains(neighbor)) ports.add(new com.hbm.util.Library.PosDir(neighbor, side));
            }
        }
        return ports;
    }
}
