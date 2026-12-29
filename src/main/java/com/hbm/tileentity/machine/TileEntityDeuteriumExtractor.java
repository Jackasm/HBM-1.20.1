package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityDeuteriumExtractor extends TileEntityLoadedBase
        implements IEnergyReceiver, IFluidStandardTransceiver, IFluidCopiable, IBufPacketReceiver {

    public static final int WATER_PER_UNIT = 50;
    public static final int MIN_WATER = 100;

    private final long maxPower;
    private final FluidTankHBM water;
    private final FluidTankHBM heavyWater;
    private long power;

    public TileEntityDeuteriumExtractor(BlockPos pos, BlockState state) {
        this(ModTileEntity.DEUTERIUM_EXTRACTOR.get(), pos, state, 10_000, 1_000, 100);
    }

    public static TileEntityDeuteriumExtractor createTower(BlockPos pos, BlockState state) {
        return new TileEntityDeuteriumExtractor(ModTileEntity.DEUTERIUM_TOWER.get(), pos, state,
                100_000, 50_000, 5_000);
    }

    private TileEntityDeuteriumExtractor(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                        long maxPower, int waterCapacity, int outputCapacity) {
        super(type, pos, state);
        this.maxPower = maxPower;
        this.water = new FluidTankHBM(Fluids.WATER.get(), waterCapacity);
        this.heavyWater = new FluidTankHBM(Fluids.HEAVYWATER.get(), outputCapacity);
    }

    public void tick() {
        if (level == null || level.isClientSide) {
            return;
        }

        BlockState state = getBlockState();
        if (state.getBlock() instanceof BlockDummyable tower) {
            for (var port : tower.getPortConnections(worldPosition, state.getValue(BlockDummyable.FACING))) {
                connect(port.pos(), port.dir());
            }
        } else {
            for (Direction side : Direction.values()) {
                connect(worldPosition.relative(side), side);
            }
        }

        long batchPower = maxPower / 20;
        if (power >= batchPower && water.getFill() >= MIN_WATER) {
            int amount = Math.min(Math.min(heavyWater.getMaxFill(), water.getFill()) / WATER_PER_UNIT,
                    heavyWater.getMaxFill() - heavyWater.getFill());
            if (amount > 0) {
                water.setFill(water.getFill() - amount * WATER_PER_UNIT);
                heavyWater.setFill(heavyWater.getFill() + amount);
                setPower(power - batchPower);
            }
        }
        networkPackNT(50);
    }

    private void connect(BlockPos neighbor, Direction side) {
        trySubscribe(level, neighbor, side);
        trySubscribe(water.getTankType(), level, neighbor, side);
        tryProvide(heavyWater, level, neighbor, side);
    }

    @Override
    public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        long left = IFluidStandardTransceiver.super.transferFluid(type, pressure, amount);
        if (left != amount) setChanged();
        return left;
    }

    @Override
    public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
        int before = heavyWater.getFill();
        IFluidStandardTransceiver.super.useUpFluid(type, pressure, amount);
        if (heavyWater.getFill() != before) setChanged();
    }

    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }

    @Override
    public void setPower(long power) {
        this.power = Math.max(0, Math.min(power, maxPower));
        setChanged();
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return type == water.getTankType() || type == heavyWater.getTankType();
    }

    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{water}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{heavyWater}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{water, heavyWater}; }
    @Override public FluidTankHBM getTankToPaste() { return null; }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        water.serialize(buf);
        heavyWater.serialize(buf);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        water.deserialize(buf);
        heavyWater.deserialize(buf);
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        power = Math.max(0, Math.min(nbt.getLong("power"), maxPower));
        water.readFromNBT(nbt, "water");
        heavyWater.readFromNBT(nbt, "heavyWater");
    }

    @Override
    protected void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        nbt.putLong("power", power);
        water.writeToNBT(nbt, "water");
        heavyWater.writeToNBT(nbt, "heavyWater");
    }
}
