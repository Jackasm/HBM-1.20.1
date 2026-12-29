package com.hbm.tileentity.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.uninos.networkproviders.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class TileEntityFusionCoupler extends TileEntityLoadedBase implements IFusionPowerReceiver {
    private final FusionNodePort<KlystronNetwork> ignitionPort = new FusionNodePort<>(KlystronNetworkProvider.INSTANCE);
    private final FusionNodePort<PlasmaNetwork> plasmaPort = new FusionNodePort<>(PlasmaNetworkProvider.INSTANCE);
    private KlystronNetwork ignition;

    public TileEntityFusionCoupler(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void tick() {
        if (level == null || level.isClientSide || !isLoaded() || isRemoved()) return;
        Direction side = getBlockState().getValue(BlockDummyable.FACING).getClockWise();
        ignition = ignitionPort.update(level, worldPosition.above(2).relative(side), side);
        Direction input = side.getOpposite();
        PlasmaNetwork plasma = plasmaPort.update(level, worldPosition.above(2).relative(input), input);
        if (ignition != null) ignition.addProvider(this);
        if (plasma != null) plasma.addReceiver(this);
    }

    @Override public boolean receivesFusionPower() { return true; }
    @Override public void receiveFusionPower(long power, double flux, float r, float g, float b) {
        if (level != null && !level.isClientSide && isLoaded() && !isRemoved() && power > 0
                && ignition != null && ignition.isValid()) ignition.provide(power);
    }
    private void detach() { ignitionPort.detach(level); plasmaPort.detach(level); ignition = null; }
    @Override public void onChunkUnloaded() { detach(); super.onChunkUnloaded(); }
    @Override public void setRemoved() { detach(); super.setRemoved(); }
}
