package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.LaunchPadSoyuz;
import com.hbm.entity.missile.EntityRocketSoyuz;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class TileEntityLaunchPadSoyuz extends TileEntityMachineBase implements IEnergyReceiver, IFluidStandardReceiver {
    public static final int FUEL_PER_LAUNCH = 100_000;
    public static final int COUNTDOWN_TICKS = 15 * 20;
    private static final long LAUNCH_POWER = 10_000;

    private final FluidTankHBM[] tanks;
    private ItemStack rocket = ItemStack.EMPTY;
    private ItemStack cargo = ItemStack.EMPTY;
    private ItemStack orbitalModule = ItemStack.EMPTY;
    private long power;
    private int frequency;
    private int countdown;

    public TileEntityLaunchPadSoyuz(BlockPos pos, BlockState state) {
        this(ModTileEntity.LAUNCH_PAD_SOYUZ.get(), pos, state, Fluids.KEROSENE_REFORM.get(), Fluids.OXYGEN.get(), 128_000);
    }

    protected TileEntityLaunchPadSoyuz(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                      FluidTypeHBM fuel, FluidTypeHBM oxidizer, int tankCapacity) {
        super(type, pos, state);
        tanks = new FluidTankHBM[] {new FluidTankHBM(fuel, tankCapacity), new FluidTankHBM(oxidizer, tankCapacity)};
    }

    protected Item rocketItem() { return ModItems.MISSILE_SOYUZ_ORIG.get(); }
    protected int fuelPerLaunch() { return FUEL_PER_LAUNCH; }
    protected int countdownTicks() { return COUNTDOWN_TICKS; }
    protected boolean supportsOrbitalModule() { return true; }
    protected boolean acceptsPayload(ItemStack stack) { return EntityRocketSoyuz.acceptsCargo(stack); }

    protected boolean launchVehicle(ServerLevel level, ItemStack payload, int frequency, ItemStack module) {
        return EntityRocketSoyuz.launch(level, launchPosition(), payload, frequency, module);
    }

    public boolean acceptsItem(ItemStack stack) {
        return stack.is(rocketItem()) || (supportsOrbitalModule() && stack.is(ModItems.MISSILE_SOYUZ_LANDER.get()))
                || acceptsPayload(stack);
    }

    public boolean loadItem(ItemStack stack) {
        if (countdown > 0) return false;
        if (rocket.isEmpty() && stack.is(rocketItem())) {
            rocket = stack.copyWithCount(1);
        } else if (orbitalModule.isEmpty() && supportsOrbitalModule() && stack.is(ModItems.MISSILE_SOYUZ_LANDER.get())) {
            orbitalModule = stack.copyWithCount(1);
        } else if (cargo.isEmpty() && acceptsPayload(stack)) {
            cargo = stack.copyWithCount(1);
            if (stack.getItem() instanceof ISatChip) frequency = Math.max(0, ISatChip.getFreq(stack));
        } else {
            return false;
        }
        setChanged();
        return true;
    }

    public void setFrequency(int frequency) {
        if (countdown > 0) return;
        this.frequency = Math.max(0, frequency);
        setChanged();
    }

    public List<ItemStack> unload() {
        var items = new ArrayList<ItemStack>(3);
        if (!rocket.isEmpty()) items.add(rocket);
        if (!cargo.isEmpty()) items.add(cargo);
        if (!orbitalModule.isEmpty()) items.add(orbitalModule);
        rocket = ItemStack.EMPTY;
        cargo = ItemStack.EMPTY;
        orbitalModule = ItemStack.EMPTY;
        countdown = 0;
        setChanged();
        return items;
    }

    public boolean requestLaunch() {
        if (countdown > 0 || !ready()) return false;
        countdown = countdownTicks();
        setChanged();
        return true;
    }

    private boolean ready() {
        return rocket.is(rocketItem()) && acceptsPayload(cargo) && power >= LAUNCH_POWER
                && tanks[0].getFill() >= fuelPerLaunch() && tanks[1].getFill() >= fuelPerLaunch()
                && (!EntityRocketSoyuz.requiresOrbitalModule(cargo) || !orbitalModule.isEmpty());
    }

    public Component status() {
        var status = Component.translatable("soyuz.pad.status", rocket.getHoverName(), cargo.getHoverName(), frequency,
                tanks[0].getFill(), tanks[1].getFill(), power, (countdown + 19) / 20);
        if (!orbitalModule.isEmpty()) return status.append(Component.translatable("soyuz.pad.module.loaded"));
        if (EntityRocketSoyuz.requiresOrbitalModule(cargo)) return status.append(Component.translatable("soyuz.pad.module.required"));
        return status;
    }

    public void tick() {
        if (!(level instanceof ServerLevel server)) return;
        if (server.getGameTime() % 20 == 0 && getBlockState().getBlock() instanceof LaunchPadSoyuz pad) {
            for (var port : pad.getPortConnections(worldPosition, getBlockState().getValue(BlockDummyable.FACING))) {
                if (!server.hasChunkAt(port.pos())) continue;
                trySubscribe(server, port);
                for (var tank : tanks) trySubscribe(tank.getTankType(), server, port.pos(), port.dir());
            }
        }
        if (countdown == 0) return;
        if (!ready()) {
            countdown = 0;
            setChanged();
            return;
        }
        countdown--;
        if (countdown == 0 && launchVehicle(server, cargo, frequency, orbitalModule)) {
            if (EntityRocketSoyuz.requiresOrbitalModule(cargo)) orbitalModule = ItemStack.EMPTY;
            rocket = ItemStack.EMPTY;
            cargo = ItemStack.EMPTY;
            power -= LAUNCH_POWER;
            for (var tank : tanks) tank.setFill(tank.getFill() - fuelPerLaunch());
        }
        setChanged();
    }

    public BlockPos launchPosition() {
        Direction direction = getBlockState().getValue(BlockDummyable.FACING);
        return worldPosition.relative(direction, -4).relative(direction.getCounterClockWise(), -4).above(4);
    }

    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return 1_000_000; }
    @Override public void setPower(long power) {
        this.power = Math.max(0, Math.min(power, getMaxPower()));
        setChanged();
    }
    @Override public FluidTankHBM[] getReceivingTanks() { return tanks; }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return type == tanks[0].getTankType() || type == tanks[1].getTankType();
    }
    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        long remainder = IFluidStandardReceiver.super.transferFluid(type, pressure, amount);
        if (remainder != amount) setChanged();
        return remainder;
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("rocket", rocket.save(new CompoundTag()));
        tag.put("cargo", cargo.save(new CompoundTag()));
        tag.put("orbitalModule", orbitalModule.save(new CompoundTag()));
        tag.putLong("power", power);
        tag.putInt("frequency", frequency);
        tag.putInt("countdown", countdown);
        tanks[0].writeToNBT(tag, "fuel");
        tanks[1].writeToNBT(tag, "oxygen");
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        rocket = ItemStack.of(tag.getCompound("rocket"));
        cargo = ItemStack.of(tag.getCompound("cargo"));
        var module = ItemStack.of(tag.getCompound("orbitalModule"));
        orbitalModule = supportsOrbitalModule() && module.is(ModItems.MISSILE_SOYUZ_LANDER.get()) ? module.copyWithCount(1) : ItemStack.EMPTY;
        power = Math.max(0, Math.min(tag.getLong("power"), getMaxPower()));
        frequency = Math.max(0, tag.getInt("frequency"));
        countdown = Mth.clamp(tag.getInt("countdown"), 0, countdownTicks());
        if (tag.contains("fuel_fill")) tanks[0].readFromNBT(tag, "fuel");
        if (tag.contains("oxygen_fill")) tanks[1].readFromNBT(tag, "oxygen");
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(65);
    }
}
