package com.hbm.tileentity.network.pneumatic;

import com.hbm.api.pneumatic.PneumaticNode;
import com.hbm.tileentity.network.PipeAnchor;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.uninos.UniNodespace;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class TileEntityPneumaticPipeAnchor extends TileEntityLoadedBase implements PipeAnchor {
    private final Set<BlockPos> links = new LinkedHashSet<>();
    private PneumaticNode node;

    public TileEntityPneumaticPipeAnchor(BlockPos pos, BlockState state) {
        super(ModTileEntity.PIPE_ANCHOR_PNEUMATIC.get(), pos, state);
    }

    public void tick() {
        if (!(level instanceof ServerLevel server)) return;
        if (node == null || node.isExpired()) {
            node = PneumaticNode.pipe(worldPosition, List.of(getTubeSide()));
            UniNodespace.createNode(server, node);
        }
        if (!node.hasValidNet()) return;
        // Удалённое соединение не притворяется соседним портом: объединяем только взаимные загруженные анкеры.
        for (BlockPos target : Set.copyOf(links)) {
            if (!server.hasChunkAt(target)) continue;
            if (!(server.getBlockEntity(target) instanceof TileEntityPneumaticPipeAnchor other)
                    || !other.links.contains(worldPosition) || worldPosition.distSqr(target) > MAX_RANGE * MAX_RANGE) {
                links.remove(target);
                detachNode();
                sync();
                return;
            }
            if (other.node == null || !other.node.hasValidNet()) continue;
            var firstNet = node.getNet();
            var secondNet = other.node.getNet();
            if (firstNet == secondNet) continue;
            if (firstNet.getLinks().size() >= secondNet.getLinks().size()) firstNet.merge(secondNet);
            else secondNet.merge(firstNet);
        }
    }

    @Override public void detachNode() {
        if (level instanceof ServerLevel && node != null) UniNodespace.destroyNode(level, node);
        node = null;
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
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }
}
