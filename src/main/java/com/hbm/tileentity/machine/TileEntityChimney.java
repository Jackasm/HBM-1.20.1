package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.MachineChimney;
import com.hbm.config.MobConfig;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.pollution.PollutionType;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TileEntityChimney extends TileEntityLoadedBase implements IFluidReceiver, IBufPacketReceiver {
    private final FluidTankHBM[] tanks = {
            new FluidTankHBM(Fluids.SMOKE.get(), 1_000_000),
            new FluidTankHBM(Fluids.SMOKE_LEADED.get(), 1_000_000),
            new FluidTankHBM(Fluids.SMOKE_POISON.get(), 1_000_000)
    };
    private int smokeTicks;

    public TileEntityChimney(BlockPos pos, BlockState state) {
        super(ModTileEntity.CHIMNEY.get(), pos, state);
    }

    @Override public FluidTankHBM[] getAllTanks() {
        return tanks;
    }

    public MachineChimney chimney() {
        return (MachineChimney) getBlockState().getBlock();
    }

    private PollutionType pollutionType(FluidTypeHBM fluid) {
        if (fluid == Fluids.SMOKE.get()) return PollutionType.SOOT;
        if (fluid == Fluids.SMOKE_LEADED.get()) return PollutionType.HEAVYMETAL;
        if (fluid == Fluids.SMOKE_POISON.get()) return PollutionType.POISON;
        return null;
    }

    @Override public boolean canConnect(FluidTypeHBM fluid, Direction side) {
        return side != null && side.getAxis().isHorizontal() && pollutionType(fluid) != null;
    }

    @Override public long getDemand(FluidTypeHBM fluid, int pressure) {
        return pollutionType(fluid) == null ? 0 : 1_000_000;
    }

    @Override public long transferFluid(FluidTypeHBM fluid, int pressure, long amount) {
        PollutionType pollution = pollutionType(fluid);
        if (level == null || level.isClientSide || pollution == null || amount <= 0) return amount;

        smokeTicks = 20;
        boolean industrial = chimney().isIndustrial();
        if (level.getBlockEntity(worldPosition.below()) instanceof TileEntityAshpit ashpit) {
            ashpit.ashLevelFly = addAsh(ashpit.ashLevelFly, amount);
            if (industrial) ashpit.ashLevelSoot = addAsh(ashpit.ashLevelSoot, amount);
            ashpit.setChanged();
        }

        double multiplier = MobConfig.rampantMode
                ? MobConfig.rampantSmokeStackOverride / (industrial ? 2 : 1)
                : industrial ? 0.1D : 0.25D;
        PollutionHandler.incrementPollution(level, worldPosition, pollution, (float) (amount * multiplier / 100));
        return 0;
    }

    private static int addAsh(int current, long amount) {
        return current + (int) Math.min(Integer.MAX_VALUE - (long) current, amount);
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            if (smokeTicks > 0 && level.getGameTime() % 2 == 0) spawnSmoke();
        } else {
            for (var port : chimney().getPortConnections(worldPosition, getBlockState().getValue(BlockDummyable.FACING))) {
                trySubscribe(Fluids.SMOKE.get(), level, port.pos(), port.dir());
                trySubscribe(Fluids.SMOKE_LEADED.get(), level, port.pos(), port.dir());
                trySubscribe(Fluids.SMOKE_POISON.get(), level, port.pos(), port.dir());
            }
            networkPackNT(150);
        }
        if (smokeTicks > 0) smokeTicks--;
    }

    private void spawnSmoke() {
        CompoundTag effect = new CompoundTag();
        effect.putString("type", "tower");
        effect.putFloat("lift", 10F);
        effect.putFloat("base", chimney().isIndustrial() ? 0.75F : 0.5F);
        effect.putFloat("max", 3F);
        effect.putInt("life", 250 + level.random.nextInt(50));
        effect.putInt("color", 0x404040);
        effect.putDouble("posX", worldPosition.getX() + 0.5);
        effect.putDouble("posY", worldPosition.getY() + chimney().getHeight());
        effect.putDouble("posZ", worldPosition.getZ() + 0.5);
        MainRegistry.proxy.effectNT(effect);
    }

    @Override public void serialize(ByteBuf buffer) {
        super.serialize(buffer);
        buffer.writeByte(smokeTicks);
    }

    @Override public void deserialize(ByteBuf buffer) {
        super.deserialize(buffer);
        smokeTicks = buffer.readUnsignedByte();
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-1, 0, -1), worldPosition.offset(2, chimney().getHeight() + 1, 2));
    }
}
