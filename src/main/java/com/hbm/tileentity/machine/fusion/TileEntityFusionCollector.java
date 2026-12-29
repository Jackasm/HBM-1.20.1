package com.hbm.tileentity.machine.fusion;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class TileEntityFusionCollector extends TileEntityFusionConsumer implements IFusionCollector {
    public TileEntityFusionCollector(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type,pos,state); }
    @Override protected int plasmaDistance() { return 2; }
    @Override public void tick() { if (serverActive()) connectPlasma(); }
    @Override public boolean receivesFusionPower() { return false; }
    @Override public void receiveFusionPower(long power, double flux, float r, float g, float b) {}
}
