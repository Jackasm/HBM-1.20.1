package com.hbm.tileentity.machine.albion;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.api.fluid.IFluidStandardSender;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/** Common cryogenic cooling and HBM network integration for active accelerator modules. */
public abstract class TileEntityCooledBase extends TileEntityMachineBase
        implements IEnergyReceiver, IFluidReceiver, IFluidStandardSender, net.minecraft.world.MenuProvider {

    public static final float KELVIN = 273F;
    public static final float AMBIENT_TEMPERATURE = KELVIN + 20F;
    public static final float TARGET_TEMPERATURE = KELVIN - 150F;
    public static final float TEMPERATURE_PER_MB = 0.5F;
    public static final float PASSIVE_HEATING = 2.5F;
    public static final float MAX_COOLING_PER_TICK = 5F + PASSIVE_HEATING;
    public static final int COOLANT_CAPACITY = 4000;

    public final FluidTankHBM[] coolantTanks = {
            new FluidTankHBM(Fluids.PERFLUOROMETHYL_COLD.get(), COOLANT_CAPACITY),
            new FluidTankHBM(Fluids.PERFLUOROMETHYL.get(), COOLANT_CAPACITY)
    };
    public float temperature = AMBIENT_TEMPERATURE;
    public long power;

    protected TileEntityCooledBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract net.minecraftforge.items.ItemStackHandler getInventory();

    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(
            int id, net.minecraft.world.entity.player.Inventory inventory, net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerParticleAccelerator(id, inventory, this);
    }

    /** Subscribe before executing the module's own server logic. */
    protected final void updateNetworks() {
        if (level == null || level.isClientSide) return;
        for (Library.PosDir port : getPortConnections()) {
            if (!level.hasChunkAt(port.pos())) continue;
            trySubscribe(level, port.pos(), port.dir());
            trySubscribe(Fluids.PERFLUOROMETHYL_COLD.get(), level, port.pos(), port.dir());
            if (coolantTanks[1].getFill() > 0) {
                tryProvide(coolantTanks[1], level, port.pos(), port.dir());
            }
        }
    }

    /** Called after module logic, preserving the original tick order. */
    protected final void tickCooling() {
        if (level == null || level.isClientSide) return;
        float previous = temperature;
        temperature = Math.min(AMBIENT_TEMPERATURE, temperature + PASSIVE_HEATING);
        int cycles = coolingCycles(temperature, coolantTanks[0].getFill(),
                coolantTanks[1].getMaxFill() - coolantTanks[1].getFill());
        if (cycles > 0) {
            coolantTanks[0].setFill(coolantTanks[0].getFill() - cycles);
            coolantTanks[1].setFill(coolantTanks[1].getFill() + cycles);
            temperature -= TEMPERATURE_PER_MB * cycles;
        }
        if (cycles > 0 || previous != temperature) setChanged();
        networkPackNT(50);
    }

    public static int coolingCycles(float temperature, int cold, int freeOutput) {
        if (temperature <= TARGET_TEMPERATURE) return 0;
        int thermal = (int) Math.ceil(Math.min(temperature - TARGET_TEMPERATURE,
                MAX_COOLING_PER_TICK) / TEMPERATURE_PER_MB);
        return Math.max(0, Math.min(thermal, Math.min(cold, freeOutput)));
    }

    public boolean isCool() { return temperature <= TARGET_TEMPERATURE; }

    @Override public long getPower() { return power; }
    @Override public void setPower(long value) {
        long next = Math.max(0L, Math.min(value, getMaxPower()));
        if (power != next) { power = next; setChanged(); }
    }

    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return type == Fluids.PERFLUOROMETHYL_COLD.get() || type == Fluids.PERFLUOROMETHYL.get();
    }

    @Override public FluidTankHBM[] getAllTanks() { return coolantTanks; }
    public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[] {coolantTanks[0]}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[] {coolantTanks[1]}; }

    @Override public long getDemand(FluidTypeHBM type, int pressure) {
        return type == Fluids.PERFLUOROMETHYL_COLD.get() && pressure == 0
                ? Math.max(0, coolantTanks[0].getMaxFill() - coolantTanks[0].getFill()) : 0;
    }

    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0) return amount;
        int accepted = (int) Math.min(amount, getDemand(type, pressure));
        if (accepted > 0) {
            coolantTanks[0].setFill(coolantTanks[0].getFill() + accepted);
            setChanged();
        }
        return amount - accepted;
    }

    @Override public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0) return;
        int previous = coolantTanks[1].getFill();
        IFluidStandardSender.super.useUpFluid(type, pressure, amount);
        if (previous != coolantTanks[1].getFill()) setChanged();
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        for (FluidTankHBM tank : coolantTanks) tank.serialize(buf);
        buf.writeFloat(temperature);
        buf.writeLong(power);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        for (FluidTankHBM tank : coolantTanks) tank.deserialize(buf);
        temperature = buf.readFloat();
        power = buf.readLong();
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        coolantTanks[0].writeToNBT(tag, "t0");
        coolantTanks[1].writeToNBT(tag, "t1");
        tag.putFloat("temperature", temperature);
        tag.putLong("power", power);
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("t0_type")) coolantTanks[0].readFromNBT(tag, "t0");
        if (tag.contains("t1_type")) coolantTanks[1].readFromNBT(tag, "t1");
        temperature = tag.contains("temperature") ? tag.getFloat("temperature") : AMBIENT_TEMPERATURE;
        if (!Float.isFinite(temperature)) temperature = AMBIENT_TEMPERATURE;
        power = Math.max(0L, Math.min(tag.getLong("power"), getMaxPower()));
    }
}
