package com.hbm.tileentity.network;

import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.api.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.network.FluidValve;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.sound.ModSounds;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.uninos.UniNodespace;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class TileEntityFluidValve extends TileEntityPipeBaseNT implements IRORInteractive, IRORValueProvider {
    private long counter;
    private long lastSample = Long.MIN_VALUE;
    private long lastSent;

    public TileEntityFluidValve(BlockPos pos, BlockState state) {
        super(ModTileEntity.FLUID_VALVE.get(), pos, state);
    }

    private boolean metered() {
        return getBlockState().is(ModBlocks.FLUID_COUNTER_VALVE.get());
    }

    @Override
    public void tick() {
        if (level == null) return;
        if (level.isClientSide || getBlockState().getValue(FluidValve.OPEN)) super.tick();
        if (level.isClientSide) return;
        if (!getBlockState().getValue(FluidValve.OPEN)) disconnect();
        if (metered()) {
            sample();
            if (counter != lastSent && level.getGameTime() % 10 == 0) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
                lastSent = counter;
            }
        }
    }

    // The tracker measures the entire connected network, as in the original counter valve.
    private void sample() {
        if (node == null || node.expired || node.net == null || type == Fluids.NONE.get()
                || lastSample == level.getGameTime()) return;
        lastSample = level.getGameTime();
        long amount = node.net.fluidTracker;
        if (amount > 0) {
            counter += Math.min(amount, Long.MAX_VALUE - counter);
            setChanged();
        }
    }

    private void disconnect() {
        if (node == null) return;
        if (metered()) sample();
        UniNodespace.destroyNode(level, worldPosition, type.getNetworkProvider());
        node = null;
    }

    public void setOpen(boolean open) {
        if (level == null || level.isClientSide || getBlockState().getValue(FluidValve.OPEN) == open) return;
        if (!open) disconnect();
        level.setBlock(worldPosition, getBlockState().setValue(FluidValve.OPEN, open), Block.UPDATE_CLIENTS);
        level.playSound(null, worldPosition, ModSounds.REACTOR_START.get(), SoundSource.BLOCKS, 1, open ? 1 : 0.85F);
    }

    public long getCounter() {
        return counter;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("counter", counter);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        counter = Math.max(0, tag.getLong("counter"));
    }

    @Override
    public String[] getFunctionInfo() {
        if (!metered()) return new String[0];
        return new String[]{PREFIX_VALUE + "value", PREFIX_VALUE + "state",
                PREFIX_FUNCTION + "reset", PREFIX_FUNCTION + "setstate" + NAME_SEPARATOR + "state"};
    }

    @Override
    public String provideRORValue(String name) {
        if (!metered()) return null;
        if ((PREFIX_VALUE + "state").equals(name)) return getBlockState().getValue(FluidValve.OPEN) ? "1" : "0";
        if ((PREFIX_VALUE + "value").equals(name)) {
            if (level != null && !level.isClientSide) sample();
            return Long.toString(counter);
        }
        return null;
    }

    @Override
    public String runRORFunction(String name, String[] params) {
        if (!metered() || level == null || level.isClientSide) return null;
        if ((PREFIX_FUNCTION + "reset").equals(name)) {
            sample();
            counter = 0;
            setChanged();
        } else if ((PREFIX_FUNCTION + "setstate").equals(name) && params.length > 0) {
            setOpen(IRORInteractive.parseInt(params[0], 0, 1) == 1);
        }
        return null;
    }
}
