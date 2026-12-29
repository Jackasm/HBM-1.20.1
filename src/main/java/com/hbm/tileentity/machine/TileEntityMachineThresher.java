package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.blocks.generic.BlockTallPlant;
import com.hbm.blocks.machine.MachineThresher;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.ModItems;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHelper;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.ModDamageSource;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

public final class TileEntityMachineThresher extends TileEntityFieldHarvester
        implements IBufPacketReceiver, IFluidStandardReceiver, IFluidCopiable {
    private static final float MAX_ANGLE = 82.5F;
    private static final float STEP = MAX_ANGLE / 60F;
    private final FluidTankHBM tank = new FluidTankHBM(Fluids.WOODOIL.get(), FUEL_CAPACITY);
    private final LazyOptional<IFluidHandler> fluid = LazyOptional.of(() -> tank);
    public boolean running;
    public boolean suspended;
    public float angle, previousAngle, spin, previousSpin;
    private float targetAngle;
    private int delay;
    private int phase;
    private AudioWrapper audio;

    public TileEntityMachineThresher(BlockPos pos, BlockState state) {
        super(ModTileEntity.THRESHER.get(), pos, state);
    }

    public Direction facing() {
        return getBlockState().getValue(MachineThresher.FACING);
    }

    public void tick() {
        if (level == null) return;
        if (level instanceof ServerLevel server) {
            if (server.getGameTime() % 20 == 0) {
                loadFuel();
                Direction left = facing().getCounterClockWise();
                trySubscribe(tank.getTankType(), server, worldPosition.relative(left), left);
                trySubscribe(tank.getTankType(), server, worldPosition.relative(left.getOpposite()), left.getOpposite());
                running = !suspended && tank.getFill() > 0;
                if (running) {
                    tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
                    setChanged();
                }
            }
            if (running && !suspended) advanceArm(server);
            networkPackNT(100);
        } else {
            previousAngle = angle;
            angle = Mth.lerp(1F / 3F, angle, targetAngle);
            previousSpin = spin;
            if (running && !suspended) {
                if (angle > 0.1F) spin += 15F;
                if (level.random.nextInt(3) == 0) {
                    level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + 0.5,
                            worldPosition.getY() + 1.56, worldPosition.getZ() + 0.5, 0, 0, 0);
                }
            }
            if (running && !suspended) {
                if (audio == null) {
                    audio = SoundHelper.createLoopedSound(ModSounds.DIESEL_ENGINE.get(), worldPosition.getX() + 0.5F,
                            worldPosition.getY() + 0.5F, worldPosition.getZ() + 0.5F, 0.6F, 10F, 1F, 20);
                    audio.startSound();
                }
                audio.keepAlive();
            } else {
                stopAudio();
            }
            if (spin >= 360F) {
                spin -= 360F;
                previousSpin -= 360F;
            }
        }
    }

    private void stopAudio() {
        if (audio != null) {
            audio.stopSound();
            audio = null;
        }
    }

    @Override public void setRemoved() {
        stopAudio();
        super.setRemoved();
    }

    @Override public void onChunkUnloaded() {
        stopAudio();
        super.onChunkUnloaded();
    }

    private void advanceArm(ServerLevel server) {
        if (phase == 0 && --delay <= 0) phase = 1;
        if (phase == 1) {
            angle = Math.min(MAX_ANGLE, angle + STEP);
            if (angle >= MAX_ANGLE) phase = 2;
        } else if (phase == 2) {
            angle = Math.max(0, angle - STEP);
            if (angle == 0) {
                phase = 0;
                delay = 200 + server.random.nextInt(100);
            }
        }
        if (angle == 0) return;
        Direction forward = facing();
        Direction across = forward.getClockWise();
        double distance = 3 + 8 * Math.cos(Math.toRadians(MAX_ANGLE - angle));
        Vec3 tip = Vec3.atCenterOf(worldPosition).relative(forward, distance);
        for (int offset = -3; offset <= 3; offset++) {
            BlockPos pos = BlockPos.containing(tip.relative(across, offset));
            if (!server.hasChunkAt(pos)) continue;
            if (!harvestAt(server, pos) && server.getBlockState(pos).isCollisionShapeFullBlock(server, pos)) {
                phase = 2;
                break;
            }
        }
        AABB path = new AABB(tip, tip).inflate(across.getStepX() == 0 ? 0.5 : 4.5,
                0.5, across.getStepZ() == 0 ? 0.5 : 4.5);
        for (LivingEntity entity : server.getEntitiesOfClass(LivingEntity.class, path, LivingEntity::isAlive)) {
            if (entity.hurt(ModDamageSource.createDamageSource(ModDamageSource.TURBOFAN, null, null, server), 100)
                    && entity instanceof Enemy && !entity.isAlive()) eject(server, new ItemStack(ModItems.NITRA_SMALL.get()));
        }
    }

    @Override protected Direction outputDirection() { return facing().getOpposite(); }

    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return direction != null && direction.getAxis().isHorizontal() && direction.getAxis() != facing().getAxis()
                && TileEntityMachineAutosaw.acceptedFuels.contains(type);
    }

    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{tank}; }
    @Override public FluidTankHBM[] getReceivingTanks() { return getAllTanks(); }
    @Override public FluidTankHBM getTankToPaste() { return tank; }

    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER && (side == null || canConnect(tank.getTankType(), side))) {
            return fluid.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        fluid.invalidate();
    }

    @Override public void serialize(ByteBuf buffer) {
        buffer.writeBoolean(running).writeBoolean(suspended).writeFloat(angle);
        tank.serialize(buffer);
    }

    @Override public void deserialize(ByteBuf buffer) {
        running = buffer.readBoolean();
        suspended = buffer.readBoolean();
        targetAngle = buffer.readFloat();
        tank.deserialize(buffer);
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("suspended", suspended);
        tag.putFloat("angle", angle);
        tag.putInt("phase", phase);
        tag.putInt("delay", delay);
        tank.writeToNBT(tag, "tank");
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        suspended = tag.getBoolean("suspended");
        angle = Mth.clamp(tag.getFloat("angle"), 0, MAX_ANGLE);
        targetAngle = angle;
        phase = Mth.clamp(tag.getInt("phase"), 0, 2);
        delay = tag.getInt("delay");
        tank.readFromNBT(tag, "tank");
        tank.changeTankSize(FUEL_CAPACITY);
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(12, 8, 12);
    }
}
