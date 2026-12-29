package com.hbm.blocks.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class RailBooster extends RailGeneric {
    public RailBooster(Properties properties) { super(properties); }
    @Override public boolean isFlexibleRail(BlockState state, BlockGetter level, BlockPos pos) { return false; }
    @Override public float getRailMaxSpeed(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) { return 1.0F; }
    @Override public void onMinecartPass(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
        cart.setDeltaMovement(cart.getDeltaMovement().scale(1.15F));
    }
}
