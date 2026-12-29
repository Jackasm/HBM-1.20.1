package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardSender;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHelper;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TileEntityMachineIntake extends TileEntityMachineBase implements IEnergyReceiver, IFluidStandardSender {
    private static final long MAX_POWER = 2_000;
    public static final long POWER_PER_TICK = MAX_POWER / 20;

    public static final int AIR_CAPACITY = 1_000;

    private final FluidTankHBM air = new FluidTankHBM(Fluids.AIR.get(), AIR_CAPACITY);
    private long power;
    private boolean running;
    private float fan;
    private float previousFan;
    private AudioWrapper audio;

    public TileEntityMachineIntake(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_INTAKE.get(), pos, state);
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            tickFan();
            return;
        }

        running = power >= POWER_PER_TICK;
        if (running) {
            power -= POWER_PER_TICK;
            air.setFill(air.getMaxFill());
            setChanged();
        }
        for (var port : getPortConnections()) {
            trySubscribe(level, port);
            if (air.getFill() > 0) sendFluid(air, level, port.pos(), port.dir());
        }
        networkPackNT(50);
    }

    private void tickFan() {
        previousFan = fan;
        if (!running) {
            stopAudio();
            return;
        }
        fan += 45;
        if (fan >= 360) {
            fan -= 360;
            previousFan -= 360;
        }
        if (audio == null || !audio.isPlaying()) {
            stopAudio();
            audio = SoundHelper.createLoopedSound(ModSounds.ASSEMBLY_MOTOR.get(), worldPosition.getX(),
                    worldPosition.getY(), worldPosition.getZ(), 0.25F, 10F, 1.0F, 20);
            audio.startSound();
        }
        audio.keepAlive();
        audio.updateVolume(getVolume(0.25F));
    }

    public float getFanAngle(float partialTicks) { return Mth.lerp(partialTicks, previousFan, fan); }

    private void stopAudio() {
        if (audio != null) {
            audio.stopSound();
            audio = null;
        }
    }

    @Override public void setRemoved() { stopAudio(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { stopAudio(); super.onChunkUnloaded(); }

    @Override public boolean canConnect(Direction side) { return side != null && side.getAxis().isHorizontal(); }
    @Override public boolean canConnect(FluidTypeHBM type, Direction side) {
        return type == air.getTankType() && canConnect(side);
    }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return MAX_POWER; }
    @Override public void setPower(long power) {
        this.power = Math.max(0, Math.min(power, MAX_POWER));
        setChanged();
    }

    @Override
    public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
        int before = air.getFill();
        IFluidStandardSender.super.useUpFluid(type, pressure, amount);
        if (air.getFill() != before) setChanged();
    }

    public FluidTankHBM getAirTank() { return air; }
    @Override public FluidTankHBM[] getAllTanks() { return getSendingTanks(); }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{air}; }

    @Override
    public void serialize(ByteBuf buffer) {
        super.serialize(buffer);
        buffer.writeLong(power);
        buffer.writeBoolean(running);
        air.serialize(buffer);
    }

    @Override
    public void deserialize(ByteBuf buffer) {
        super.deserialize(buffer);
        power = buffer.readLong();
        running = buffer.readBoolean();
        air.deserialize(buffer);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        air.writeToNBT(tag, "air");
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power");
        air.readFromNBT(tag, "air");
    }
}
