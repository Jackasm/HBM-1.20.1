package com.hbm.tileentity.network;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.uninos.EnergyNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TileEntityLargePylon extends TileEntityPylonBase {
    public TileEntityLargePylon(BlockPos pos, BlockState state) {
        super(ModTileEntity.LARGE_PYLON.get(), pos, state);
    }

    @Override public ConnectionType getConnectionType() { return ConnectionType.QUAD; }
    @Override public double getMaxWireLength() { return 100; }

    public int getWireAngle() {
        return switch (getBlockState().getValue(BlockDummyable.FACING)) {
            case WEST -> 45;
            case SOUTH -> 90;
            case EAST -> 135;
            default -> 0;
        };
    }

    @Override public Vec3[] getMountPos() {
        Vec3 side = new Vec3(3.375D, 0, 0).yRot((float) Math.toRadians(getWireAngle()));
        return new Vec3[] {
                new Vec3(0.5 + side.x, 12.3125, 0.5 + side.z),
                new Vec3(0.5 + side.x, 10.6875, 0.5 + side.z),
                new Vec3(0.5 - side.x, 12.3125, 0.5 - side.z),
                new Vec3(0.5 - side.x, 10.6875, 0.5 - side.z)
        };
    }

    @Override public EnergyNode createNode(BlockEntity tile) {
        return createNode();
    }

    @Override public boolean canConnect(Direction side) { return false; }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(getMaxWireLength()).expandTowards(0, 14, 0);
    }
}
