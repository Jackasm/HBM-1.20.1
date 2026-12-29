package com.hbm.tileentity.network;

import com.hbm.blocks.network.PowerPylon;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.uninos.EnergyNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TileEntityPowerPylon extends TileEntityPylonBase {
    public TileEntityPowerPylon(BlockPos pos, BlockState state) {
        super(ModTileEntity.POWER_PYLON.get(), pos, state);
    }

    public PowerPylon pylon() { return (PowerPylon) getBlockState().getBlock(); }
    public Direction crossarm() { return getBlockState().getValue(PowerPylon.FACING); }

    @Override public ConnectionType getConnectionType() {
        return pylon().medium() ? ConnectionType.TRIPLE : ConnectionType.SINGLE;
    }

    @Override public double getMaxWireLength() { return pylon().medium() ? 45 : 25; }

    @Override public Vec3[] getMountPos() {
        if (!pylon().medium()) return new Vec3[]{new Vec3(0.5, 5.5, 0.5)};
        Vec3 center = new Vec3(0.5, 7.5, 0.5);
        return new Vec3[]{center, center.relative(crossarm(), 1), center.relative(crossarm(), 2)};
    }

    @Override public boolean canConnect(Direction side) {
        if (side == null || !side.getAxis().isHorizontal()) return false;
        return !pylon().medium() || (pylon().transformer() && side == crossarm().getOpposite());
    }

    @Override public EnergyNode createNode(BlockEntity tile) { return createNode(); }

    @Override public EnergyNode createNode() {
        // Cable ports are local. TileEntityCableBaseNT joins the remote wire endpoints separately.
        EnergyNode node = new EnergyNode(worldPosition);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (canConnect(side)) node.addConnection(worldPosition.relative(side), side);
        }
        return node;
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(getMaxWireLength()).expandTowards(0, 8, 0);
    }
}
