package com.hbm.tileentity.network.pneumatic;

import com.hbm.api.pneumatic.PneumaticNode;
import com.hbm.api.pneumatic.StackCache;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.uninos.UniNodespace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Arrays;

public abstract class TileEntityPneumaticMachineBase extends TileEntityMachineBase {
    private PneumaticNode node;
    private StackCache cache;

    protected TileEntityPneumaticMachineBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void tick() {
        if (!(level instanceof ServerLevel server)) return;
        if (node == null || node.isExpired()) {
            detachNode();
            node = PneumaticNode.pipe(worldPosition, Arrays.asList(Direction.values()));
            UniNodespace.createNode(server, node);
        }
        if (cache == null || cache.hasExpired()) cache = new StackCache(node, worldPosition);
    }

    protected final StackCache getCache() {
        return level instanceof ServerLevel && !isRemoved() && node != null && !node.isExpired()
                && node.hasValidNet() && cache != null && !cache.hasExpired() ? cache : null;
    }

    private void detachNode() {
        if (cache != null) cache.dissolveCache();
        cache = null;
        if (level instanceof ServerLevel && node != null && !node.isExpired()) UniNodespace.destroyNode(level, node);
        node = null;
    }

    @Override public void setRemoved() { detachNode(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { detachNode(); super.onChunkUnloaded(); }
}
