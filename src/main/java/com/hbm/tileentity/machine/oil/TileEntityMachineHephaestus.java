package com.hbm.tileentity.machine.oil;

import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingStep;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingType;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHelper;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * «Гефест» — нагрев нефти в HOTOIL теплом снизу.
 *
 * <p>Машина сканирует 10 слоёв под собой раз в тик (по слою за тик, радиус 7)
 * и складывает тепло: лава — 5, вулканическая лава — 150, вулканическая руда —
 * 300. Затем греет вход по трейту {@link FT_Heatable}: для нефти это
 * 10 мБ + 1 тепло → 10 мБ HOTOIL. Эталон: 1.7.10
 * {@code TileEntityMachineHephaestus}.</p>
 */
public class TileEntityMachineHephaestus extends TileEntityMachineBase implements IFluidStandardTransceiver {

    public static final int RANGE = 7;
    public static final int LAYERS = 10;

    public final FluidTankHBM input = new FluidTankHBM(Fluids.OIL.get(), 24_000);
    public final FluidTankHBM output = new FluidTankHBM(Fluids.HOTOIL.get(), 24_000);

    private final int[] heat = new int[LAYERS];
    private long fissureScanTime;
    public int bufferedHeat;
    public float rot;
    public float prevRot;

    private AudioWrapper audio;

    public TileEntityMachineHephaestus(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_HEPHAESTUS.get(), pos, state);
    }

    public void tick() {
        if (level == null) return;

        if (level.isClientSide) {
            prevRot = rot;
            boolean isRunning = bufferedHeat > 0;

            if (isRunning) {
                this.rot += 0.5F;

                if (level.random.nextInt(7) == 0) {
                    double x = level.random.nextGaussian() * 2;
                    double y = level.random.nextGaussian() * 3;
                    double z = level.random.nextGaussian() * 2;
                    level.addParticle(ParticleTypes.CLOUD,
                            worldPosition.getX() + 0.5 + x,
                            worldPosition.getY() + 6 + y,
                            worldPosition.getZ() + 0.5 + z, 0, 0, 0);
                }

                if (audio == null) {
                    audio = this.createAudioLoop();
                    audio.startSound();
                } else if (!audio.isPlaying()) {
                    audio = this.rebootAudio(audio);
                }

                if (audio != null) {
                    audio.keepAlive();
                }

            } else {
                if (audio != null) {
                    audio.stopSound();
                    audio = null;
                }
            }

            if (rot >= 360F) {
                prevRot -= 360F;
                rot -= 360F;
            }
            return;
        }

        setupTanks();
        scanHeat();
        heatFluid();

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos pos = worldPosition.relative(dir);
            trySubscribe(input.getTankType(), level, pos, dir);
            sendFluid(output, level, pos, dir);
        }
        // Порты: нефть входит снизу, горячая нефть выходит сверху; снаружи
        // трубы стоят у extra-заглушек корпуса.
        for (com.hbm.util.Library.PosDir port : getPortConnections()) {
            trySubscribe(input.getTankType(), level, port.pos(), port.dir());
            sendFluid(output, level, port.pos(), port.dir());
        }

        networkPackNT(150);
    }

    public AudioWrapper createAudioLoop() {
        return SoundHelper.createLoopedSound(ModSounds.HEPHAESTUS_LOOP.get(), worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 0.75F, 10F, 1.0F, 20);
    }

    @Override
    protected void saveAdditional(@NotNull net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        input.writeToNBT(tag, "in");
        output.writeToNBT(tag, "out");
        tag.putInt("bufferedHeat", bufferedHeat);
    }

    @Override
    public void load(@NotNull net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        input.readFromNBT(tag, "in");
        output.readFromNBT(tag, "out");
        bufferedHeat = tag.getInt("bufferedHeat");
    }

    @Override
    public void serialize(io.netty.buffer.ByteBuf buf) {
        super.serialize(buf);
        input.serialize(buf);
        output.serialize(buf);
        buf.writeInt(this.getTotalHeat());
    }

    @Override
    public void deserialize(io.netty.buffer.ByteBuf buf) {
        super.deserialize(buf);
        input.deserialize(buf);
        output.deserialize(buf);
        bufferedHeat = buf.readInt();
    }

    private void setupTanks() {
        FluidTypeHBM type = input.getTankType();
        if (type != null && type.hasTrait(FT_Heatable.class)) {
            FT_Heatable trait = type.getTrait(FT_Heatable.class);
            if (trait.getEfficiency(HeatingType.HEATEXCHANGER) > 0) {
                output.setType(trait.getFirstStep().typeProduced);
                return;
            }
        }
        input.setType(Fluids.NONE.get());
        output.setType(Fluids.NONE.get());
    }

    /** Один слой за тик: за 10 тиков обходим всё пространство под машиной. */
    private void scanHeat() {
        int layer = (int) (Objects.requireNonNull(level).getGameTime() % LAYERS);
        int y = worldPosition.getY() - 1 - layer;
        heat[layer] = 0;
        if (y < level.getMinBuildHeight()) return;

        for (int x = -RANGE; x <= RANGE; x++) {
            for (int z = -RANGE; z <= RANGE; z++) {
                heat[layer] += heatFromBlock(new BlockPos(worldPosition.getX() + x, y, worldPosition.getZ() + z));
            }
        }
    }

    private int heatFromBlock(BlockPos pos) {
        BlockState state = Objects.requireNonNull(level).getBlockState(pos);
        if (state.is(Blocks.LAVA)) return 5;
        if (state.is(ModBlocks.VOLCANIC_LAVA_BLOCK.get())) return 150;
        if (state.is(ModBlocks.VOLCANO_CORE.get())) {
            fissureScanTime = level.getGameTime();
            return 300;
        }
        return 0;
    }

    public int getTotalHeat() {
        boolean fissure = level != null && level.getGameTime() - fissureScanTime < 20;
        int total = 0;
        for (int h : heat) total += h;
        return fissure ? total * 3 : total;
    }

    private void heatFluid() {
        FluidTypeHBM type = input.getTankType();
        if (type == null || !type.hasTrait(FT_Heatable.class)) {
            bufferedHeat = getTotalHeat();
            return;
        }

        FT_Heatable trait = type.getTrait(FT_Heatable.class);
        bufferedHeat = getTotalHeat();
        if (trait.getEfficiency(HeatingType.HEATEXCHANGER) <= 0) return;

        HeatingStep step = trait.getFirstStep();
        int inputOps = input.getFill() / step.amountReq;
        int outputOps = (output.getMaxFill() - output.getFill()) / step.amountProduced;
        int heatOps = bufferedHeat / step.heatReq;
        int ops = Math.min(Math.min(inputOps, outputOps), heatOps);
        if (ops <= 0) return;

        input.setFill(input.getFill() - step.amountReq * ops);
        output.setFill(output.getFill() + step.amountProduced * ops);
        bufferedHeat -= step.heatReq * ops;
        setChanged();
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[]{input};
    }

    @Override
    public FluidTankHBM[] getSendingTanks() {
        return new FluidTankHBM[]{output};
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return new FluidTankHBM[]{input, output};
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return dir != null && (type == input.getTankType() || type == output.getTankType());
    }
}
