package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.config.GeneralConfig;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class TileEntityEnergyConverter extends TileEntityLoadedBase {
    public static final long HE_CAPACITY = 5_000_000;
    public static final int FE_CAPACITY = 1_000_000;

    private long power;
    protected int forgeEnergy;
    private LazyOptional<IEnergyStorage> forgeCapability = LazyOptional.of(ForgePort::new);

    protected TileEntityEnergyConverter(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public final long getMaxPower() {
        return HE_CAPACITY;
    }

    public final long getPower() {
        return power;
    }

    public final void setPower(long amount) {
        long bounded = Math.max(0, Math.min(amount, HE_CAPACITY));
        if (power != bounded) {
            power = bounded;
            setChanged();
        }
    }

    protected abstract boolean exportsForgeEnergy();

    protected abstract void convertAndTransfer();

    public final void tick() {
        if (level != null && !level.isClientSide) convertAndTransfer();
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ENERGY) return forgeCapability.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        forgeCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        forgeCapability = LazyOptional.of(ForgePort::new);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putInt("forgeEnergy", forgeEnergy);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = Math.max(0, Math.min(tag.getLong("power"), HE_CAPACITY));
        forgeEnergy = Math.max(0, Math.min(tag.getInt("forgeEnergy"), FE_CAPACITY));
    }

    private final class ForgePort implements IEnergyStorage {
        @Override
        public int receiveEnergy(int limit, boolean simulate) {
            if (!canReceive() || limit <= 0 || isRemoved()) return 0;
            int accepted = Math.min(limit, FE_CAPACITY - forgeEnergy);
            if (!simulate && accepted > 0) {
                forgeEnergy += accepted;
                setChanged();
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int limit, boolean simulate) {
            if (!canExtract() || limit <= 0 || isRemoved()) return 0;
            int transferred = Math.min(limit, forgeEnergy);
            if (!simulate && transferred > 0) {
                forgeEnergy -= transferred;
                setChanged();
            }
            return transferred;
        }

        @Override public int getEnergyStored() { return forgeEnergy; }
        @Override public int getMaxEnergyStored() { return FE_CAPACITY; }
        @Override public boolean canExtract() { return exportsForgeEnergy(); }
        @Override public boolean canReceive() { return !exportsForgeEnergy(); }
    }

    public static final class HeToFe extends TileEntityEnergyConverter implements IEnergyReceiver {
        public HeToFe(BlockPos pos, BlockState state) {
            super(ModTileEntity.CONVERTER_HE_RF.get(), pos, state);
        }

        @Override protected boolean exportsForgeEnergy() { return true; }
        @Override public ConnectionPriority getPriority() { return ConnectionPriority.LOW; }

        @Override
        protected void convertAndTransfer() {
            int input = GeneralConfig.converterHeInput.get();
            int output = GeneralConfig.converterFeOutput.get();
            int batches = (int) Math.min((FE_CAPACITY - forgeEnergy) / output, getPower() / input);
            forgeEnergy += batches * output;
            long remaining = getPower() - (long) batches * input;
            setPower(remaining - (long) Math.ceil(remaining * GeneralConfig.converterHeDecay.get()));
            for (Direction direction : Direction.values()) {
                BlockPos adjacent = worldPosition.relative(direction);
                if (!level.hasChunkAt(adjacent)) continue;
                trySubscribe(level, adjacent, direction);
                if (forgeEnergy == 0) continue;
                var neighbor = level.getBlockEntity(adjacent);
                if (neighbor == null) continue;
                IEnergyStorage receiver = neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite())
                        .resolve().orElse(null);
                if (receiver == null || !receiver.canReceive()) continue;
                int offered = forgeEnergy;
                forgeEnergy -= offered;
                int accepted = receiver.receiveEnergy(offered, false);
                forgeEnergy += offered - Math.max(0, Math.min(offered, accepted));
                if (accepted > 0) setChanged();
            }
        }
    }

    public static final class FeToHe extends TileEntityEnergyConverter implements IEnergyProvider {
        public FeToHe(BlockPos pos, BlockState state) {
            super(ModTileEntity.CONVERTER_RF_HE.get(), pos, state);
        }

        @Override protected boolean exportsForgeEnergy() { return false; }

        @Override
        protected void convertAndTransfer() {
            // Дробные остатки остаются во входном буфере до следующей порции.
            int input = GeneralConfig.converterFeInput.get();
            int output = GeneralConfig.converterHeOutput.get();
            int batches = (int) Math.min(forgeEnergy / input, (HE_CAPACITY - getPower()) / output);
            int afterConversion = forgeEnergy - batches * input;
            int remaining = afterConversion - (int) Math.ceil(afterConversion * GeneralConfig.converterFeDecay.get());
            if (forgeEnergy != remaining) {
                forgeEnergy = remaining;
                setChanged();
            }
            setPower(getPower() + (long) batches * output);
            for (Direction direction : Direction.values()) {
                BlockPos adjacent = worldPosition.relative(direction);
                if (level.hasChunkAt(adjacent)) tryProvide(level, adjacent, direction);
            }
        }
    }
}
