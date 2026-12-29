package com.hbm.tileentity.network;

import com.hbm.blocks.network.BlockSubstation;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.uninos.EnergyNode;
import com.hbm.uninos.GenNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class TileEntitySubstation extends TileEntityPylonBase {
    public TileEntitySubstation(BlockPos pos, BlockState state) {
        super(ModTileEntity.SUBSTATION.get(), pos, state);
    }

    @Override public ConnectionType getConnectionType() { return ConnectionType.QUAD; }
    @Override public double getMaxWireLength() { return 20; }

    @Override
    public Vec3[] getMountPos() {
        boolean alongX = getBlockState().getValue(BlockSubstation.FACING).getAxis() == Direction.Axis.Z;
        return new Vec3[] {mount(0.5, alongX), mount(1.5, alongX), mount(-0.5, alongX), mount(-1.5, alongX)};
    }

    private Vec3 mount(double offset, boolean alongX) {
        return new Vec3(alongX ? 0.5 + offset : 0.5, 5.25, alongX ? 0.5 : 0.5 + offset);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(20);
    }

    @Override
    public EnergyNode createNode(BlockEntity tile) {
        return createNode();
    }

    @Override
    public EnergyNode createNode() {
        List<BlockPos> occupied = new ArrayList<>();
        occupied.add(worldPosition);
        List<GenNode.ConnectionPoint> points = new ArrayList<>();
        for (int x : new int[]{-1, 1}) {
            for (int z : new int[]{-1, 1}) {
                BlockPos port = worldPosition.offset(x, 0, z);
                occupied.add(port);
                Direction eastWest = x > 0 ? Direction.EAST : Direction.WEST;
                Direction northSouth = z > 0 ? Direction.SOUTH : Direction.NORTH;
                points.add(new GenNode.ConnectionPoint(port.relative(eastWest), eastWest));
                points.add(new GenNode.ConnectionPoint(port.relative(northSouth), northSouth));
            }
        }
        return new EnergyNode(occupied.toArray(BlockPos[]::new)).setConnections(points.toArray(GenNode.ConnectionPoint[]::new));
    }
}
