package com.hbm.tileentity.network;

import com.hbm.blocks.network.RadioTorchBase;
import com.hbm.entity.item.EntityDeliveryDrone;
import com.hbm.tileentity.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;

public class TileEntityDroneWaypoint extends TileEntityLoadedBase {
    private static final DustParticleOptions ROUTE =
            new DustParticleOptions(new org.joml.Vector3f(0, .8F, 1), 1);
    private BlockPos next;
    private int distance = 5;

    public TileEntityDroneWaypoint(BlockPos pos, BlockState state) {
        this(ModTileEntity.DRONE_WAYPOINT.get(), pos, state);
    }

    protected TileEntityDroneWaypoint(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public BlockPos point() {
        return worldPosition.relative(
                getBlockState().getValue(RadioTorchBase.FACING).getOpposite(), distance);
    }

    public int adjust(int step) {
        distance = Mth.clamp(distance + step, 1, 15);
        syncRoute();
        return distance;
    }

    public void setNext(BlockPos pos) {
        next = pos;
        syncRoute();
    }

    private void syncRoute() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    @Override
    public CompoundTag getUpdateTag() {
        var tag = new CompoundTag();
        tag.putInt("Distance", distance);
        if (next != null) tag.putLong("Next", next.asLong());
        return tag;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.merge(getUpdateTag());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        distance = Mth.clamp(tag.getInt("Distance"), 1, 15);
        next = tag.contains("Next") ? BlockPos.of(tag.getLong("Next")) : null;
    }

    protected void transfer(EntityDeliveryDrone drone) {}

    public void tick() {
        if (level.isClientSide) {
            if (level.getGameTime() % 2 != 0) return;
            var start = Vec3.atCenterOf(point());
            level.addParticle(DustParticleOptions.REDSTONE, start.x, start.y, start.z, 0, 0, 0);
            if (next != null) {
                var end = Vec3.atCenterOf(next);
                int count = Math.min(64, (int) start.distanceTo(end) * 2);
                for (int i = 1; i < count; i++) {
                    var p = start.lerp(end, (double) i / count);
                    level.addParticle(ROUTE, p.x, p.y, p.z, 0, 0, 0);
                }
            }
            return;
        }
        if (next == null || next.equals(point())) return;
        for (var drone :
                level.getEntitiesOfClass(
                        EntityDeliveryDrone.class,
                        new AABB(point()),
                        d -> d.idle() && !(d instanceof com.hbm.entity.item.EntityRequestDrone))) {
            transfer(drone);
            drone.dispatch(next);
        }
    }
}
