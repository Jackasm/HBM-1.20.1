package com.hbm.tileentity.machine;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.ModTileEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/** Powered condenser: consumes energy in proportion to spent steam condensed. */
public class TileEntityCondenserPowered extends TileEntityCondenser implements IEnergyReceiver {
    public long power;
    public float spin;
    public float lastSpin;
    public static long maxPower = 10_000_000L;
    public static int inputTankSizeP = 1_000_000;
    public static int outputTankSizeP = 1_000_000;
    public static int powerConsumption = 10;

    public TileEntityCondenserPowered(BlockPos pos, BlockState state) {
        super(ModTileEntity.CONDENSER_POWERED.get(), pos, state, inputTankSizeP, outputTankSizeP);
    }

    @Override public String getConfigName() { return "condenserPowered"; }

    @Override public void readIfPresent(JsonObject obj) {
        maxPower = IConfigurableMachine.grab(obj, "L:maxPower", maxPower);
        inputTankSizeP = IConfigurableMachine.grab(obj, "I:inputTankSize", inputTankSizeP);
        outputTankSizeP = IConfigurableMachine.grab(obj, "I:outputTankSize", outputTankSizeP);
        powerConsumption = IConfigurableMachine.grab(obj, "I:powerConsumption", powerConsumption);
    }

    @Override public void writeConfig(JsonWriter writer) throws IOException {
        writer.name("L:maxPower").value(maxPower);
        writer.name("I:inputTankSize").value(inputTankSizeP);
        writer.name("I:outputTankSize").value(outputTankSizeP);
        writer.name("I:powerConsumption").value(powerConsumption);
    }

    @Override public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            if (waterTimer > 0 && level.getGameTime() % 4 == 0) {
                Direction facing = getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
                double dx = facing.getStepX() * 1.5D;
                double dz = facing.getStepZ() * 1.5D;
                level.addParticle(net.minecraft.core.particles.ParticleTypes.CLOUD,
                        worldPosition.getX() + 0.5D + dx, worldPosition.getY() + 1.5D,
                        worldPosition.getZ() + 0.5D + dz,
                        facing.getStepX() * 0.1D, 0, facing.getStepZ() * 0.1D);
                level.addParticle(net.minecraft.core.particles.ParticleTypes.CLOUD,
                        worldPosition.getX() + 0.5D - dx, worldPosition.getY() + 1.5D,
                        worldPosition.getZ() + 0.5D - dz,
                        -facing.getStepX() * 0.1D, 0, -facing.getStepZ() * 0.1D);
            }
            // Original condenser fan rotates 30 degrees/tick while condensation is active.
            lastSpin = spin;
            if (waterTimer > 0) {
                spin += 30.0F;
                if (spin >= 360.0F) {
                    spin -= 360.0F;
                    lastSpin -= 360.0F;
                }
            }
            return;
        }
        if (level.getGameTime() % 20 == 0) {
            var state = level.getBlockState(worldPosition);
            if (state.getBlock() instanceof com.hbm.blocks.BlockDummyable machine) {
                for (com.hbm.util.Library.PosDir port : machine.getPortConnections(
                        worldPosition, state.getValue(com.hbm.blocks.BlockDummyable.FACING))) {
                    trySubscribe(level, port);
                }
            } else {
                for (Direction dir : Direction.values()) {
                    trySubscribe(level, worldPosition.relative(dir), dir);
                }
            }
        }
        super.tick();
    }

    @Override public boolean extraCondition(int convert) {
        return powerConsumption <= 0 || power >= (long) Math.ceil(convert * (double) powerConsumption * 0.95D);
    }

    @Override public void postConvert(int convert) {
        power = Math.max(0L, power - (long) convert * Math.max(0, powerConsumption));
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power");
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
    }

    @Override public long getPower() { return power; }
    @Override public void setPower(long value) { power = Math.max(0L, Math.min(maxPower, value)); }
    @Override public long getMaxPower() { return maxPower; }

    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(
                worldPosition.getX() - 3, worldPosition.getY(), worldPosition.getZ() - 3,
                worldPosition.getX() + 4, worldPosition.getY() + 3, worldPosition.getZ() + 4);
    }
}
