package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.tile.IHeatSource;
import com.hbm.blocks.BlockDummyable;
import com.hbm.interfaces.ICopiable;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHelper;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TileEntityElectricHeater extends TileEntityLoadedBase
        implements IEnergyReceiver, IHeatSource, IBufPacketReceiver, ICopiable {
    private long power;
    private int heat;
    private int setting;
    private boolean running;
    private AudioWrapper audio;

    public TileEntityElectricHeater(BlockPos pos, BlockState state) {
        super(ModTileEntity.ELECTRIC_HEATER.get(), pos, state);
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            tickAudio();
            return;
        }

        if (getBlockState().getBlock() instanceof BlockDummyable machine) {
            for (var port : machine.getPortConnections(worldPosition, getBlockState().getValue(BlockDummyable.FACING))) {
                trySubscribe(level, port);
            }
        }

        long previousPower = power;
        int previousHeat = heat;
        heat = (int) (heat * 0.999D);
        if (level.getBlockEntity(worldPosition.below()) instanceof IHeatSource source) {
            int stored = source.getHeatStored();
            addHeat((int) (stored * 0.85D));
            source.useUpHeat(stored);
        }

        long consumption = getConsumption();
        running = consumption > 0 && power >= consumption;
        if (running) {
            power -= consumption;
            addHeat(getHeatGeneration());
        }
        if (power != previousPower || heat != previousHeat) setChanged();
        networkPackNT(25);
    }

    private void tickAudio() {
        if (!running) {
            stopAudio();
            return;
        }
        if (audio == null) {
            audio = SoundHelper.createLoopedSound(ModSounds.ELECTRIC_HUM.get(),
                    worldPosition.getX() + 0.5F, worldPosition.getY() + 0.5F, worldPosition.getZ() + 0.5F,
                    0.25F, 7.5F, 1.0F, 20);
            audio.setDoesRepeat(true);
            audio.startSound();
        }
        audio.keepAlive();
    }

    private void stopAudio() {
        if (audio != null) {
            audio.stopSound();
            audio = null;
        }
    }

    @Override public void onChunkUnloaded() {
        stopAudio();
        super.onChunkUnloaded();
    }

    @Override public void setRemoved() {
        stopAudio();
        super.setRemoved();
    }

    private void addHeat(int amount) {
        heat = (int) Math.min(Integer.MAX_VALUE, (long) heat + amount);
    }

    public int getSetting() {
        return setting;
    }

    public void setSetting(int value) {
        setting = Mth.clamp(value, 0, 10);
        power = Math.min(power, getMaxPower());
        setChanged();
    }

    public long getConsumption() {
        return (long) (Math.pow(setting, 1.4D) * 200D);
    }

    public int getHeatGeneration() {
        return setting * 100;
    }

    @Override public long getPower() {
        return power;
    }

    @Override public long getMaxPower() {
        return getConsumption() * 20;
    }

    @Override public void setPower(long value) {
        power = Math.max(0, Math.min(value, getMaxPower()));
        setChanged();
    }

    @Override public int getHeatStored() {
        return heat;
    }

    @Override public void useUpHeat(int amount) {
        if (amount <= 0) return;
        heat = Math.max(0, heat - amount);
        setChanged();
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        setting = Mth.clamp(tag.getInt("setting"), 0, 10);
        power = Math.max(0, Math.min(tag.getLong("power"), getMaxPower()));
        heat = Math.max(0, tag.getInt("heatEnergy"));
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("setting", setting);
        tag.putLong("power", power);
        tag.putInt("heatEnergy", heat);
    }

    @Override public void serialize(ByteBuf buffer) {
        super.serialize(buffer);
        buffer.writeByte(setting);
        buffer.writeInt(heat);
        buffer.writeBoolean(running);
    }

    @Override public void deserialize(ByteBuf buffer) {
        super.deserialize(buffer);
        setting = buffer.readUnsignedByte();
        heat = buffer.readInt();
        running = buffer.readBoolean();
    }

    @Override public CompoundTag getSettings(Level world, BlockPos pos) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("setting", setting);
        return tag;
    }

    @Override public void pasteSettings(CompoundTag tag, int index, Level world, Player player, BlockPos pos) {
        setSetting(tag.getInt("setting"));
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-2, 0, -2), worldPosition.offset(3, 1, 3));
    }
}
