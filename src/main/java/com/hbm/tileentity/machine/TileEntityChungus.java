package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.MachineChungus;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/** HBM Leviathan steam turbine (machine_chungus). No inventory or GUI in original. */
public class TileEntityChungus extends TileEntityTurbineBase implements IEnergyProvider, IFluidStandardTransceiver {
    public static int inputTankSize = 1_000_000_000;
    public static int outputTankSize = 1_000_000_000;
    public static double efficiency = 0.85D;
    public static long maxPower = 1_000_000_000L;

    public int turnTimer;
    public float fanAcceleration;
    private com.hbm.sound.AudioWrapper leviAudio;
    private final float audioDesync = (float) (Math.random() * 0.05D);

    public TileEntityChungus(BlockPos pos, BlockState state) {
        super(com.hbm.tileentity.ModTileEntity.MACHINE_CHUNGUS.get(), pos, state);
        tanks = new FluidTankHBM[] {
                new FluidTankHBM(Fluids.STEAM.get(), inputTankSize),
                new FluidTankHBM(Fluids.SPENTSTEAM.get(), outputTankSize)
        };
    }

    @Override public double consumptionPercent() { return 1.0D; }
    @Override public double getEfficiency() { return efficiency; }
    @Override public String getTurbineName() { return "machine_chungus"; }

    /** Compressor selector cycles through the four original steam grades. */
    public boolean onLeverPull() {
        if (operational) return false;
        var current = tanks[0].getTankType();
        if (current == Fluids.STEAM.get()) tanks[0].setType(Fluids.HOTSTEAM.get());
        else if (current == Fluids.HOTSTEAM.get()) tanks[0].setType(Fluids.SUPERHOTSTEAM.get());
        else if (current == Fluids.SUPERHOTSTEAM.get()) tanks[0].setType(Fluids.ULTRAHOTSTEAM.get());
        else tanks[0].setType(Fluids.STEAM.get());
        var type = tanks[0].getTankType();
        if (type != null && type.hasTrait(com.hbm.inventory.fluid.trait.FT_Coolable.class))
            tanks[1].setType(type.getTrait(com.hbm.inventory.fluid.trait.FT_Coolable.class).coolsTo);
        networkPackNT(15);
        setChanged();
        return true;
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            lastRotor = rotor;
            if (turnTimer > 0) fanAcceleration = Math.min(25F, fanAcceleration + 0.075F + audioDesync);
            else fanAcceleration = Math.max(0F, fanAcceleration - 0.1F);
            rotor += fanAcceleration;
            if (rotor >= 360F) {
                rotor -= 360F;
                lastRotor -= 360F;
            }
            if (turnTimer > 0) {
                Direction forward = getBlockState().getValue(BlockDummyable.FACING);
                Direction side = forward.getClockWise();
                for (int i = 0; i < 10; i++) {
                    double along = level.random.nextDouble() + 1.25D;
                    double across = level.random.nextGaussian() * 0.65D;
                    level.addParticle(net.minecraft.core.particles.ParticleTypes.CLOUD,
                            worldPosition.getX() + 0.5D + forward.getStepX() * along + side.getStepX() * across,
                            worldPosition.getY() + 2.5D + level.random.nextGaussian() * 0.65D,
                            worldPosition.getZ() + 0.5D + forward.getStepZ() * along + side.getStepZ() * across,
                            -forward.getStepX() * 0.2D, 0D, -forward.getStepZ() * 0.2D);
                }
            }
            updateLeviAudio();
            return;
        }
        tickTurbine();
        turnTimer = operational ? 25 : Math.max(0, turnTimer - 1);
        if (getBlockState().getBlock() instanceof MachineChungus block) {
            Direction facing = getBlockState().getValue(BlockDummyable.FACING);
            for (var port : block.getFluidPortConnections(worldPosition, facing)) {
                trySubscribe(tanks[0].getTankType(), level, port.pos(), port.dir());
                if (tanks[1].getFill() > 0)
                    sendFluid(tanks[1], level, port.pos(), port.dir());
            }
            if (powerBuffer > 0) {
                var port = block.getPowerPortConnection(worldPosition, facing);
                tryProvide(level, port.pos(), port.dir());
            }
        }
        if (level.getGameTime() % 5 == 0) networkPackNT(15);
        setChanged();
    }

    @Override public void serialize(io.netty.buffer.ByteBuf buf) {
        super.serialize(buf);
        buf.writeInt(turnTimer);
    }
    @Override public void deserialize(io.netty.buffer.ByteBuf buf) {
        super.deserialize(buf);
        turnTimer = buf.readInt();
    }

    /** Original Leviathan sound follows the rotor even while it coasts to a stop. */
    private void updateLeviAudio() {
        if (fanAcceleration > 0F) {
            if (leviAudio == null || !leviAudio.isPlaying()) {
                if (leviAudio != null) leviAudio.stopSound();
                leviAudio = createAudioLoop();
                if (leviAudio != null) {
                    leviAudio.setDoesRepeat(true);
                    leviAudio.startSound();
                }
            }
            if (leviAudio != null) {
                float speed = fanAcceleration / 25F;
                leviAudio.updateVolume(getVolume(0.5F * speed));
                leviAudio.updatePitch(0.25F + 0.75F * speed);
                leviAudio.keepAlive();
            }
        } else {
            stopLeviAudio();
        }
    }

    private void stopLeviAudio() {
        if (leviAudio != null) {
            leviAudio.stopSound();
            leviAudio = null;
        }
    }

    @Override public void onChunkUnloaded() {
        stopLeviAudio();
        super.onChunkUnloaded();
    }

    @Override public void setRemoved() {
        stopLeviAudio();
        super.setRemoved();
    }

    @Override
    public com.hbm.sound.AudioWrapper createAudioLoop() {
        return com.hbm.sound.SoundHelper.createLoopedSound(
                com.hbm.sound.ModSounds.TURBINE_LEVI_LOOP.get(),
                worldPosition.getX() + 0.5F, worldPosition.getY() + 0.5F, worldPosition.getZ() + 0.5F,
                0.5F, 20.0F, 0.25F, 20);
    }

    @Override public long getPower() { return powerBuffer; }
    @Override public void setPower(long power) { powerBuffer = power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public boolean canConnect(Direction direction) { return direction.getAxis().isHorizontal(); }
    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return type == tanks[0].getTankType() || type == tanks[1].getTankType();
    }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[] {tanks[0]}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[] {tanks[1]}; }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        writeTurbineNbt(tag);
        tag.putInt("turnTimer", turnTimer);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        readTurbineNbt(tag);
        turnTimer = tag.getInt("turnTimer");
    }
}
