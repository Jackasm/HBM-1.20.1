package com.hbm.tileentity.machine.fusion;

import com.hbm.uninos.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/** Владелец одного специализированного сетевого порта. */
final class FusionNodePort<N extends NodeNet> {
    private final INetworkProvider<N> provider;
    private GenNode<N> node;

    FusionNodePort(INetworkProvider<N> provider) { this.provider = provider; }

    N update(Level level, BlockPos pos, Direction side) {
        if (level == null || level.isClientSide) return null;
        if (!level.hasChunkAt(pos)) { detach(level); return null; }
        if (node != null && !node.isExpired() && !node.containsPos(pos)) detach(level);
        if (node == null || node.isExpired()) {
            if (UniNodespace.getNode(level, pos, provider) != null) return null;
            node = new GenNode<>(provider, pos);
            node.addConnection(pos.relative(side), side);
            UniNodespace.createNode(level, node);
        }
        return node.hasValidNet() ? node.getNet() : null;
    }

    void detach(Level level) {
        if (node != null && level != null && !level.isClientSide && !node.isExpired())
            UniNodespace.destroyNode(level, node);
        node = null;
    }
}
