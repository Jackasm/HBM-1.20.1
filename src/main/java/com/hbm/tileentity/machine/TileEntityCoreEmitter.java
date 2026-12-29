package com.hbm.tileentity.machine;

import com.hbm.api.block.ILaserable;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.inventory.container.ContainerCoreEmitter;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.ModDamageSource;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TileEntityCoreEmitter extends TileEntityLoadedBase implements IEnergyReceiver, IFluidStandardReceiver, ILaserable, MenuProvider {
    public static final int RANGE = 50;
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.CRYOGEL.get(), 64_000);
    private long power;
    private long incoming;
    public long previous;
    public int watts = 1;
    public int beam;
    public boolean isOn;

    public TileEntityCoreEmitter(BlockPos pos, BlockState state) {
        super(ModTileEntity.DFC_EMITTER.get(), pos, state);
    }

    public Direction facing() { return getBlockState().getValue(BlockStateProperties.FACING); }
    @Override public long getMaxPower() { return 1_000_000_000L; }
    @Override public long getPower() { return power; }
    @Override public void setPower(long value) {
        power = Math.min(getMaxPower(), Math.max(0, value));
        setChanged();
    }

    @Override public boolean canConnect(FluidTypeHBM fluid, Direction side) { return fluid == Fluids.CRYOGEL.get(); }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tank}; }
    @Override public FluidTankHBM[] getAllTanks() { return getReceivingTanks(); }

    @Override public void addEnergy(Level world, BlockPos pos, long energy, Direction dir) {
        if (!world.isClientSide && dir.getOpposite() != facing() && energy > 0) {
            incoming += energy;
            setChanged();
        }
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        for (Direction side : Direction.values()) {
            BlockPos port = worldPosition.relative(side);
            trySubscribe(level, port, side);
            trySubscribe(tank.getTankType(), level, port, side);
        }
        beam = 0;
        // The original cools incoming beams and the previous pulse, even on shutdown.
        if (incoming > 0 || previous > 0) {
            if (tank.getFill() < 20) {
                level.setBlockAndUpdate(worldPosition, Blocks.LAVA.defaultBlockState());
                return;
            }
            tank.setFill(tank.getFill() - 20);
        }
        previous = 0;
        if (isOn) {
            long demand = getMaxPower() * watts / 2000;
            if (power >= demand) {
                power -= demand;
                incoming += watts * 100L;
            }
            previous = incoming;
            if (previous > 0) fire(previous * 95 / 100);
        }
        incoming = 0;
        setChanged();
        networkPackNT(250);
    }

    private void fire(long output) {
        Direction dir = facing();
        for (int i = 1; i <= RANGE; i++) {
            BlockPos pos = worldPosition.relative(dir, i);
            if (!level.hasChunkAt(pos)) break;
            beam = i;
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ILaserable target) {
                target.addEnergy(level, pos, output, dir);
                break;
            }
            if (level.getBlockEntity(pos) instanceof ILaserable target) {
                target.addEnergy(level, pos, output, dir);
                break;
            }
            if (state.isAir()) continue;
            if (state.getBlock() instanceof LiquidBlock) {
                level.levelEvent(1009, pos, 0);
                level.removeBlock(pos, false);
            } else if (state.getBlock().getExplosionResistance() < 6000 && level.random.nextInt(20) == 0) {
                level.destroyBlock(pos, false);
            }
            break;
        }
        if (beam == 0) return;
        AABB path = new AABB(Vec3.atCenterOf(worldPosition), Vec3.atCenterOf(worldPosition.relative(dir, beam))).inflate(0.3);
        for (var entity : level.getEntities(null, path)) {
            entity.hurt(ModDamageSource.createDamageSource(ModDamageSource.AMS_CORE, null, null, level), 50F);
            entity.setSecondsOnFire(10);
        }
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(Vec3.atLowerCornerOf(facing().getNormal()).scale(RANGE));
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public ContainerCoreEmitter createMenu(int id, Inventory inventory, Player player) {
        return new ContainerCoreEmitter(id, inventory, this);
    }

    @Override public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putLong("joules", incoming);
        tag.putLong("prev", previous);
        tag.putInt("watts", watts);
        tag.putBoolean("isOn", isOn);
        tank.writeToNBT(tag, "tank");
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power");
        incoming = tag.getLong("joules");
        previous = tag.getLong("prev");
        watts = Mth.clamp(tag.getInt("watts"), 1, 100);
        isOn = tag.getBoolean("isOn");
        tank.readFromNBT(tag, "tank");
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power).writeInt(watts).writeLong(previous).writeInt(beam).writeBoolean(isOn);
        tank.serialize(buf);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        watts = buf.readInt();
        previous = buf.readLong();
        beam = buf.readInt();
        isOn = buf.readBoolean();
        tank.deserialize(buf);
    }
}
