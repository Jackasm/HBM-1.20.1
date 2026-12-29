package com.hbm.tileentity.network;

import com.hbm.api.fluid.FluidNode;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.uninos.UniNodespace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class TileEntityFluidPipeAnchor extends TileEntityPipeBaseNT implements PipeAnchor {
    private final Set<BlockPos> links = new LinkedHashSet<>();
    private final boolean exhaust;
    private final List<FluidTypeHBM> channels;

    public TileEntityFluidPipeAnchor(BlockPos pos, BlockState state) {
        super(ModTileEntity.PIPE_ANCHOR.get(), pos, state);
        exhaust = state.is(ModBlocks.PIPE_ANCHOR_EXHAUST.get());
        channels = exhaust ? List.of(Fluids.SMOKE.get(), Fluids.SMOKE_LEADED.get(), Fluids.SMOKE_POISON.get()) : List.of();
    }

    @Override public boolean prepareConnection(PipeAnchor other) {
        if (!(other instanceof TileEntityFluidPipeAnchor pipe)) return false;
        if (exhaust || type == pipe.type) return true;
        if (type == Fluids.NONE.get()) return setFluidType(pipe.type);
        if (pipe.type == Fluids.NONE.get()) return pipe.setFluidType(type);
        return false;
    }

    @Override public FluidTypeHBM getFluidType() { return exhaust ? channels.get(0) : type; }
    @Override public boolean setFluidType(FluidTypeHBM fluid) { return !exhaust && super.setFluidType(fluid); }
    @Override public boolean canConnect(FluidTypeHBM fluid, Direction dir) {
        return dir == getTubeSide() && (exhaust ? channels.contains(fluid) : fluid == type);
    }

    @Override public FluidNode createNode(FluidTypeHBM fluid) {
        Direction side = getTubeSide();
        return new FluidNode(fluid.getNetworkProvider(), worldPosition).addConnection(worldPosition.relative(side), side);
    }

    @Override public void tick() {
        if (!(level instanceof ServerLevel server)) return;
        for (BlockPos target : getConnected()) {
            if (!server.hasChunkAt(target)) continue;
            if (!(server.getBlockEntity(target) instanceof TileEntityFluidPipeAnchor other)
                    || exhaust != other.exhaust || !other.links.contains(worldPosition)) {
                links.remove(target);
                detachNode();
                sync();
            }
        }
        if (exhaust) channels.forEach(this::tickChannel);
        else tickChannel(type);
    }

    private void tickChannel(FluidTypeHBM fluid) {
        var provider = fluid.getNetworkProvider();
        FluidNode local = (FluidNode) UniNodespace.getNode(level, worldPosition, provider);
        if (local == null || local.isExpired()) {
            UniNodespace.createNode(level, createNode(fluid));
            return;
        }
        if (!local.hasValidNet()) return;
        for (BlockPos target : links) {
            if (!level.hasChunkAt(target)) continue;
            FluidNode remote = (FluidNode) UniNodespace.getNode(level, target, provider);
            if (remote == null || !remote.hasValidNet()) continue;
            var first = local.getNet();
            var second = remote.getNet();
            if (first == second) continue;
            if (first.getLinks().size() >= second.getLinks().size()) first.merge(second);
            else second.merge(first);
        }
    }

    @Override public void detachNode() {
        if (!(level instanceof ServerLevel)) return;
        if (exhaust) {
            for (FluidTypeHBM fluid : channels) UniNodespace.destroyNode(level, worldPosition, fluid.getNetworkProvider());
        } else UniNodespace.destroyNode(level, worldPosition, type.getNetworkProvider());
    }

    @Override public void onChunkUnloaded() { detachNode(); super.onChunkUnloaded(); }
    @Override public void setRemoved() { detachNode(); super.setRemoved(); }

    @Override public Set<BlockPos> links() { return links; }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        saveLinks(tag);
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        loadLinks(tag);
    }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() { return linkBounds(); }
}
