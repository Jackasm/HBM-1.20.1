package com.hbm.tileentity.machine;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.api.tile.IHeatSource;
import com.hbm.blocks.BlockDummyable;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorStandard;
import com.hbm.explosion.vanillant.standard.ExplosionEffectStandard;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Heatable;

import com.hbm.sound.AudioWrapper;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHelper;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;

import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Objects;

public class TileEntityHeatBoilerIndustrial extends TileEntityLoadedBase implements IBufPacketReceiver, IFluidStandardTransceiver, IConfigurableMachine, IFluidCopiable, com.hbm.api.redstoneoverradio.IRORValueProvider {

    public int heat;
    public FluidTankHBM[] tanks;
    public boolean isOn;

    private AudioWrapper audio;
    private int audioTime;

    /* CONFIGURABLE */
    public static int maxHeat = 12_800_000;
    public static double diffusion = 0.1D;


    public TileEntityHeatBoilerIndustrial(BlockPos pos, BlockState state) {
        super(ModTileEntity.INDUSTRIAL_BOILER.get(), pos, state);
        this.tanks = new FluidTankHBM[2];
        this.tanks[0] = new FluidTankHBM(Fluids.WATER.get(), 64_000);
        this.tanks[1] = new FluidTankHBM(Fluids.STEAM.get(), 16_000 * 100);
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return dir != null && (type == this.tanks[0].getTankType() || type == this.tanks[1].getTankType());
    }

    public void tick() {
        if (level == null) return;

        if (!level.isClientSide) {
            setupTanks();
            updateConnections();
            tryPullHeat();
            if (level.getBrightness(net.minecraft.world.level.LightLayer.SKY, worldPosition) > 7
                    && com.hbm.saveddata.TomSaveData.forWorld(level).fire > 1e-5) {
                heat += (int)((maxHeat - heat) * 0.000005D);
            }
            isOn = false;
            tryConvert();
            if (tanks[1].getFill() > 0) sendFluid();
            setChanged();
            networkPackNT(25);
        } else {
            if (this.isOn) audioTime = 20;

            if (audioTime > 0) {
                audioTime--;

                if (audio == null) {
                    audio = this.createAudioLoop();
                    audio.startSound();
                } else if (!audio.isPlaying()) {
                    audio = this.rebootAudio(audio);
                }

                audio.updateVolume(this.getVolume(1.0F));
                audio.keepAlive();

            } else {
                if (audio != null) {
                    audio.stopSound();
                    audio = null;
                }
            }
        }
    }

    public AudioWrapper createAudioLoop() {
        return SoundHelper.createLoopedSound(ModSounds.BLOCK_BOILER.get(), worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 0.125F, 10F, 1.0F, 20);
    }

    @Override
    public void onChunkUnloaded() {
        if (audio != null) {
            audio.stopSound();
            audio = null;
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (audio != null) {
            audio.stopSound();
            audio = null;
        }
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeInt(heat);
        tanks[0].serialize(buf);
        tanks[1].serialize(buf);
        buf.writeBoolean(muffled);
        buf.writeBoolean(isOn);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        heat = buf.readInt();
        tanks[0].deserialize(buf);
        tanks[1].deserialize(buf);
        muffled = buf.readBoolean();
        isOn = buf.readBoolean();
    }

    protected void tryPullHeat() {
        if (level == null) return;

        // Находим потенциальный источник тепла
        IHeatSource source = null;
        BlockEntity con = level.getBlockEntity(worldPosition.below());

        if (con != null) {
            // Если это мультиблок, берём его ядро
            if (con.getBlockState().getBlock() instanceof BlockDummyable dummy) {
                BlockPos corePos = dummy.findCore(level, con.getBlockPos());
                if (corePos != null) {
                    BlockEntity core = level.getBlockEntity(corePos);
                    if (core instanceof IHeatSource heatSource) {
                        source = heatSource;
                    }
                }
            }
            // Если это не мультиблок или ядро не нашлось, проверяем сам блок
            if (source == null && con instanceof IHeatSource heatSource) {
                source = heatSource;
            }
        }

        // Если нашли источник, работаем с ним
        if (source != null) {
            int diff = source.getHeatStored() - this.heat;
            if (diff == 0) return;
            if (diff > 0) {
                diff = (int) Math.ceil(diff * diffusion);
                diff = Math.min(diff, maxHeat - this.heat);
                source.useUpHeat(diff);
                this.heat += diff;
                if (this.heat > maxHeat) this.heat = maxHeat;
                return;
            }
        }

        // Остывание
        this.heat = Math.max(this.heat - Math.max(this.heat / 1000, 1), 0);
    }

    protected void setupTanks() {
        if (tanks[0].getTankType().hasTrait(FT_Heatable.class)) {
            FT_Heatable trait = tanks[0].getTankType().getTrait(FT_Heatable.class);
            if (trait.getEfficiency(FT_Heatable.HeatingType.BOILER) > 0) {
                FT_Heatable.HeatingStep entry = trait.getFirstStep();
                tanks[1].setType(entry.typeProduced);
                tanks[1].changeTankSize(tanks[0].getMaxFill() * entry.amountProduced / entry.amountReq);
                return;
            }
        }

        tanks[0].setType(Fluids.NONE.get());
        tanks[1].setType(Fluids.NONE.get());
    }

    protected void tryConvert() {
        if (tanks[0].getTankType().hasTrait(FT_Heatable.class)) {
            FT_Heatable trait = tanks[0].getTankType().getTrait(FT_Heatable.class);
            if (trait.getEfficiency(FT_Heatable.HeatingType.BOILER) > 0) {

                FT_Heatable.HeatingStep entry = trait.getFirstStep();
                int inputOps = this.tanks[0].getFill() / entry.amountReq;
                int outputOps = (this.tanks[1].getMaxFill() - this.tanks[1].getFill()) / entry.amountProduced;
                int heatReq = (int) Math.max(entry.heatReq / trait.getEfficiency(FT_Heatable.HeatingType.BOILER), 1);
                int heatOps = this.heat / heatReq;

                int ops = Math.min(inputOps, Math.min(outputOps, heatOps));

                this.tanks[0].setFill(this.tanks[0].getFill() - entry.amountReq * ops);
                this.tanks[1].setFill(this.tanks[1].getFill() + entry.amountProduced * ops);
                this.heat -= heatReq * ops;

                if (ops > 0 && Objects.requireNonNull(level).random.nextInt(400) == 0) {
                    level.playSound(null, worldPosition.getX() + 0.5, worldPosition.getY() + 2, worldPosition.getZ() + 0.5,
                            ModSounds.BOILER_GROAN.get(), SoundSource.BLOCKS, 0.5F, 1.0F);
                }

                if (ops > 0) {
                    this.isOn = true;
                }

            }
        }
    }

    private void updateConnections() {
        for (Library.PosDir pos : getConPos()) {
            this.trySubscribe(tanks[0].getTankType(), level, pos.pos(), pos.dir());
        }
    }

    private void sendFluid() {
        for (Library.PosDir pos : getConPos()) {
            this.sendFluid(tanks[1], level, pos.pos(), pos.dir());
        }
    }

    private Library.PosDir[] getConPos() {
        if (getBlockState().getBlock() instanceof com.hbm.blocks.machine.MachineHeatBoilerIndustrial block) {
            return block.getPortConnections(worldPosition, getBlockState().getValue(BlockDummyable.FACING))
                    .toArray(Library.PosDir[]::new);
        }
        return new Library.PosDir[0];
    }

    @Override
    public void load(@NotNull CompoundTag nbt) {
        super.load(nbt);
        tanks[0].readFromNBT(nbt, "water");
        tanks[1].readFromNBT(nbt, "steam");
        heat = nbt.getInt("heat");
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag nbt) {
        super.saveAdditional(nbt);
        tanks[0].writeToNBT(nbt, "water");
        tanks[1].writeToNBT(nbt, "steam");
        nbt.putInt("heat", heat);
    }


    public FluidTankHBM[] getAllTanks() {
        return tanks;
    }

    public FluidTankHBM[] getSendingTanks() {
        return new FluidTankHBM[]{tanks[1]};
    }

    public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[]{tanks[0]};
    }

    private AABB renderBB = null;

    @Override
    public AABB getRenderBoundingBox() {
        if (renderBB == null) {
            renderBB = new AABB(
                    worldPosition.getX() - 1,
                    worldPosition.getY(),
                    worldPosition.getZ() - 1,
                    worldPosition.getX() + 2,
                    worldPosition.getY() + 5,
                    worldPosition.getZ() + 2
            );
        }
        return renderBB;
    }

    @Override
    public String getConfigName() {
        return "boilerIndustrial";
    }

    @Override
    public void readIfPresent(JsonObject obj) {
        maxHeat = IConfigurableMachine.grab(obj, "I:maxHeat", maxHeat);
        diffusion = IConfigurableMachine.grab(obj, "D:diffusion", diffusion);
    }

    @Override
    public void writeConfig(JsonWriter writer) throws IOException {
        writer.name("I:maxHeat").value(maxHeat);
        writer.name("D:diffusion").value(diffusion);
    }
    @Override public String[] getFunctionInfo() {
        return new String[]{PREFIX_VALUE + "input", PREFIX_VALUE + "output"};
    }

    @Override public String provideRORValue(String name) {
        return switch (name) {
            case PREFIX_VALUE + "input" -> String.valueOf(tanks[0].getFill());
            case PREFIX_VALUE + "output" -> String.valueOf(tanks[1].getFill());
            default -> null;
        };
    }
}
