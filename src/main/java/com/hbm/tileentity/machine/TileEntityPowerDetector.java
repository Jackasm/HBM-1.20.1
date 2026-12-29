package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;

public final class TileEntityPowerDetector extends TileEntityLoadedBase implements IEnergyReceiver {
    private long power;

    public TileEntityPowerDetector(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_DETECTOR.get(), pos, state);
    }

    @Override public long getMaxPower() { return 5; }
    @Override public long getPower() { return power; }
    @Override public ConnectionPriority getPriority() { return ConnectionPriority.HIGH; }
    @Override public void setPower(long value) {
        power = Math.max(0, Math.min(getMaxPower(), value));
        setChanged();
    }

    public void tick() {
        for (Direction side : Direction.values()) {
            BlockPos neighbor = worldPosition.relative(side);
            if (level.hasChunkAt(neighbor)) trySubscribe(level, neighbor, side);
        }
        boolean active = power > 0;
        if (active) setPower(power - 1);
        BlockState state = getBlockState();
        if (state.getValue(POWERED) != active) {
            level.setBlockAndUpdate(worldPosition, state.setValue(POWERED, active));
        }
    }

    @Override public void setRemoved() {
        if (level != null && !level.isClientSide) {
            for (Direction side : Direction.values()) {
                BlockPos neighbor = worldPosition.relative(side);
                if (level.hasChunkAt(neighbor)) tryUnsubscribe(level, neighbor);
            }
        }
        super.setRemoved();
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        power = Math.max(0, Math.min(getMaxPower(), tag.getLong("power")));
    }
}
