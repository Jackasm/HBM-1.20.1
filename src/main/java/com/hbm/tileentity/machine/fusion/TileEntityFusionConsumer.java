package com.hbm.tileentity.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.uninos.networkproviders.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileEntityFusionConsumer extends TileEntityMachineBase implements IFusionPowerReceiver {
    private final FusionNodePort<PlasmaNetwork> port = new FusionNodePort<>(PlasmaNetworkProvider.INSTANCE);
    protected TileEntityFusionConsumer(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type,pos,state); }
    protected abstract int plasmaDistance();
    protected void connectPlasma() {
        Direction side = getBlockState().getValue(BlockDummyable.FACING).getOpposite();
        PlasmaNetwork net = port.update(level, worldPosition.above(2).relative(side, plasmaDistance()), side);
        if (net != null) net.addReceiver(this);
    }
    protected boolean serverActive() { return level != null && !level.isClientSide && isLoaded() && !isRemoved(); }
    @Override public void onChunkUnloaded() { port.detach(level); super.onChunkUnloaded(); }
    @Override public void setRemoved() { port.detach(level); super.setRemoved(); }
    public abstract void tick();
}
