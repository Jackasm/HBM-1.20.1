package com.hbm.tileentity.machine.pile;

import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.blocks.machine.pile.PileChannelType;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.ModTileEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/** Подвод сжатого воздуха через штатную жидкостную сеть HBM. */
public class TileEntityPileVent extends TileEntityPileDeviceBase implements IFluidStandardReceiver {
    private static final int AIR_CAPACITY = 4000;
    private final FluidTankHBM air = new FluidTankHBM(Fluids.AIR.get(), AIR_CAPACITY).withPressure(1);
    public boolean active;
    public float fan, lastFan;

    public TileEntityPileVent(BlockPos pos, BlockState state) {
        super(ModTileEntity.PILE_MK2_VENT.get(), pos, state);
    }

    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{air}; }
    @Override public FluidTankHBM[] getReceivingTanks() { return getAllTanks(); }

    @Override public boolean canConnect(FluidTypeHBM type, Direction side) {
        return type == Fluids.AIR.get() && side == facing();
    }

    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        long remainder = IFluidStandardReceiver.super.transferFluid(type, pressure, amount);
        if (remainder != amount) setChanged();
        return remainder;
    }

    @Override public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            lastFan = fan;
            if (active) {
                fan += 45;
                if (level.random.nextInt(20) == 0)
                    level.addParticle(ParticleTypes.CLOUD, worldPosition.getX() + 0.5,
                            worldPosition.getY() + 1, worldPosition.getZ() + 0.5, 0, 0.05, 0);
            }
            if (fan >= 360) { fan -= 360; lastFan -= 360; }
            return;
        }
        BlockPos input = worldPosition.relative(facing());
        if (level.hasChunkAt(input)) trySubscribe(air.getTankType(), level, input, facing());
        Connection connection = connect(PileChannelType.VENTILATION);
        int used = connection == null ? 0 : connection.channel().acceptAir(air.getFill());
        if (used > 0) {
            air.setFill(air.getFill() - used);
            connection.core().setChanged();
            setChanged();
        }
        active = used > 0;
        networkPackNT(35);
    }

    @Override public void serialize(ByteBuf buf) { super.serialize(buf); buf.writeBoolean(active); }
    @Override public void deserialize(ByteBuf buf) { super.deserialize(buf); active = buf.readBoolean(); }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        air.writeToNBT(tag, "Air");
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        // Тип, давление и ёмкость задаёт само устройство, а не содержимое NBT.
        boolean valid = tag.getInt("Air_pressure") == 1
                && Fluids.AIR.get().getName().equals(tag.getString("Air_type"));
        air.setFill(valid ? Math.max(0, Math.min(AIR_CAPACITY, tag.getInt("Air_fill"))) : 0);
    }
}
