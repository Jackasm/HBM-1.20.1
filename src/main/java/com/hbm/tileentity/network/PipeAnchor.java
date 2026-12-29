package com.hbm.tileentity.network;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public interface PipeAnchor {
    static final int MAX_RANGE = 10;
    Set<BlockPos> links();
    void detachNode();
    BlockState getBlockState();
    BlockPos getBlockPos();
    Level getLevel();
    void setChanged();

    default Direction getTubeSide() { return getBlockState().getValue(BlockStateProperties.FACING).getOpposite(); }
    default Set<BlockPos> getConnected() { return Set.copyOf(links()); }

    default boolean prepareConnection(PipeAnchor other) { return true; }

    default boolean connect(PipeAnchor other) {
        if (!(getLevel() instanceof ServerLevel) || other == this || !getBlockState().is(other.getBlockState().getBlock()) || other.getLevel() != getLevel()
                || getBlockPos().distSqr(other.getBlockPos()) > MAX_RANGE * MAX_RANGE || !prepareConnection(other)) return false;
        links().add(other.getBlockPos().immutable());
        other.links().add(getBlockPos().immutable());
        detachNode();
        other.detachNode();
        sync();
        other.sync();
        return true;
    }

    default void disconnectAll() {
        if (!(getLevel() instanceof ServerLevel server)) return;
        for (BlockPos target : Set.copyOf(links())) {
            if (!server.hasChunkAt(target)) continue;
            if (server.getBlockEntity(target) instanceof PipeAnchor other) {
                other.links().remove(getBlockPos());
                other.detachNode();
                other.sync();
            }
        }
        links().clear();
        detachNode();
        sync();
    }

    default void sync() {
        setChanged();
        if (getLevel() != null) getLevel().sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
    }

    default void saveLinks(@NotNull CompoundTag tag) {
        tag.putLongArray("links", links().stream().mapToLong(BlockPos::asLong).toArray());
    }
    default void loadLinks(@NotNull CompoundTag tag) {
        links().clear();
        for (long value : tag.getLongArray("links")) {
            BlockPos pos = BlockPos.of(value);
            if (!pos.equals(getBlockPos()) && getBlockPos().distSqr(pos) <= MAX_RANGE * MAX_RANGE) links().add(pos);
        }
    }
    default AABB linkBounds() {
        AABB bounds = new AABB(getBlockPos());
        for (BlockPos target : links()) bounds = bounds.minmax(new AABB(target));
        return bounds;
    }
}
