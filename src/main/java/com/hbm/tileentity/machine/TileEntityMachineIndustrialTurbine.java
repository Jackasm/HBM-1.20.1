package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.container.ContainerMachineIndustrialTurbine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Индустриальная турбина: пар на входе, отработанный пар на выходе, HE в сеть.
 * <p>
 * Первая из трёх турбин, ставится на общую базу {@link TileEntityTurbineBase}.
 * Термодинамика (трейт {@code FT_Coolable}) уже в базе, здесь только объёмы
 * баков и коэффициенты машины.
 */
public class TileEntityMachineIndustrialTurbine extends TileEntityTurbineBase
        implements IEnergyProvider, IFluidStandardTransceiver, MenuProvider {

    /** Предел буфера, который может забрать сеть. */
    public static long maxPower = 50_000_000L; // FLYWHEEL_MAX_ENERGY 0.5e8

    /** Ёмкость входного бака с паром. */
    public static int steamCapacity = 750_000;
    /** Ёмкость бака отработанного пара. */
    public static int spentCapacity = 3_000_000;
    /** КПД машины поверх эффективности трейта. */
    public static double efficiency = 1.0D;
    /** Доля содержимого входного бака, расходуемая за тик. */
    public static double consumption = 0.2D;
    /** Сколько HE выдаётся за единицу работы трейта. */
    public static long outputMultiplier = 1L;
    public long flywheelEnergy;
    public long lastPowerTarget;
    public long maxPowerTarget;
    public double spin;

    public TileEntityMachineIndustrialTurbine(BlockPos pos, BlockState state) {
        super(com.hbm.tileentity.ModTileEntity.MACHINE_INDUSTRIAL_TURBINE.get(), pos, state);
        this.tanks = new FluidTankHBM[2];
        this.tanks[0] = new FluidTankHBM(Fluids.STEAM.get(), steamCapacity);
        this.tanks[1] = new FluidTankHBM(Fluids.SPENTSTEAM.get(), spentCapacity);
    }

    @Override
    public double getEfficiency() {
        return efficiency;
    }

    @Override
    public double consumptionPercent() {
        return consumption;
    }

    @Override
    public String getTurbineName() {
        return "machine_industrial_turbine";
    }

    /** Original compressor lever: cycle steam grades while the rotor is idle. */
    public boolean onLeverPull() {
        if (operational) return false;
        var input = tanks[0].getTankType();
        if (input == Fluids.STEAM.get()) {
            tanks[0].setType(Fluids.HOTSTEAM.get());
            tanks[1].setType(Fluids.STEAM.get());
        } else if (input == Fluids.HOTSTEAM.get()) {
            tanks[0].setType(Fluids.SUPERHOTSTEAM.get());
            tanks[1].setType(Fluids.HOTSTEAM.get());
        } else if (input == Fluids.SUPERHOTSTEAM.get()) {
            tanks[0].setType(Fluids.ULTRAHOTSTEAM.get());
            tanks[1].setType(Fluids.SUPERHOTSTEAM.get());
        } else {
            tanks[0].setType(Fluids.STEAM.get());
            tanks[1].setType(Fluids.SPENTSTEAM.get());
        }
        // Grade compression reduces both capacities by a factor of ten.
        // Reset to configured capacities on the fourth lever position.
        int divisor = input == Fluids.ULTRAHOTSTEAM.get() ? 1
                : input == Fluids.STEAM.get() ? 10
                : input == Fluids.HOTSTEAM.get() ? 100 : 1000;
        tanks[0].changeTankSize(Math.max(1, steamCapacity / divisor));
        tanks[1].changeTankSize(Math.max(1, spentCapacity / divisor));
        setChanged();
        return true;
    }

    @Override
    public void generatePower(long power, int steamConsumed) {
        var input = tanks[0].getTankType();
        if (input != null && input.hasTrait(com.hbm.inventory.fluid.trait.FT_Coolable.class)) {
            var trait = input.getTrait(com.hbm.inventory.fluid.trait.FT_Coolable.class);
            double eff = trait.getEfficiency(com.hbm.inventory.fluid.trait.FT_Coolable.CoolingType.TURBINE) * getEfficiency();
            int maxOps = (int) Math.ceil(tanks[0].getMaxFill() * consumptionPercent() / trait.amountReq);
            maxPowerTarget = (long) (maxOps * trait.heatEnergy * eff);
        }
        flywheelEnergy = Math.max(0L, flywheelEnergy + Math.max(0L, power));
    }

    @Override
    public void serialize(io.netty.buffer.ByteBuf buf) {
        super.serialize(buf);
        buf.writeDouble(spin);
    }

    @Override
    public void deserialize(io.netty.buffer.ByteBuf buf) {
        super.deserialize(buf);
        spin = buf.readDouble();
    }

    /** Один серверный тик машины. */
    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            tickLoopSound();
            return;
        }
        tickTurbine();
        // Original flywheel converts stored rotational energy to output.
        spin = Math.max(0D, (double) flywheelEnergy / maxPower);
        lastPowerTarget = Math.min((long) (Math.max(spin, 0.05D) * maxPowerTarget), flywheelEnergy);
        flywheelEnergy -= lastPowerTarget;
        // Keep undelivered HE: the network may consume only part of the output each tick.
        powerBuffer = Math.min(maxPower, Math.max(0L, powerBuffer) + lastPowerTarget);
        // The original machine has six steam ports and one separate rear HE port.
        // HBM networks require explicit registration every server tick.
        if (getBlockState().getBlock() instanceof com.hbm.blocks.machine.MachineIndustrialTurbine block) {
            Direction facing = getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
            for (com.hbm.util.Library.PosDir port : block.getFluidPortConnections(worldPosition, facing)) {
                trySubscribe(tanks[0].getTankType(), level, port.pos(), port.dir());
                if (tanks[1].getFill() > 0) {
                    sendFluid(tanks[1], level, port.pos(), port.dir());
                }
            }
            if (powerBuffer > 0) {
                com.hbm.util.Library.PosDir port = block.getPowerPortConnection(worldPosition, facing);
                tryProvide(level, port.pos(), port.dir());
            }
        }
        if (level != null && level.getGameTime() % 20 == 0) if (!level.isClientSide) networkPackNT(15);
    }

    // --- энергосеть ---

    @Override
    public long getPower() {
        return powerBuffer;
    }

    @Override
    public void setPower(long power) {
        powerBuffer = power;
    }

    @Override
    public long getMaxPower() {
        return maxPower;
    }

    @Override
    public boolean canConnect(Direction dir) {
        return true;
    }

    // --- жидкости ---

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return type == tanks[0].getTankType() || type == tanks[1].getTankType();
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[] { tanks[0] };
    }

    @Override
    public FluidTankHBM[] getSendingTanks() {
        return new FluidTankHBM[] { tanks[1] };
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return tanks;
    }

    // --- сохранение ---

    @Override
    protected void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        writeTurbineNbt(nbt);
        nbt.putLong("flywheelEnergy", flywheelEnergy);
        nbt.putLong("lastPowerTarget", lastPowerTarget);
        nbt.putLong("maxPowerTarget", maxPowerTarget);
        nbt.putDouble("spin", spin);
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        readTurbineNbt(nbt);
        flywheelEnergy = nbt.getLong("flywheelEnergy");
        lastPowerTarget = nbt.getLong("lastPowerTarget");
        maxPowerTarget = nbt.getLong("maxPowerTarget");
        spin = nbt.getDouble("spin");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.hbm.machines.machine_industrial_turbine");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerMachineIndustrialTurbine(id, inv, worldPosition);
    }
}
