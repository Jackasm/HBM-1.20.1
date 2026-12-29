package com.hbm.tileentity.machine;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.inventory.fluid.trait.FT_Coolable.CoolingType;
import com.hbm.tileentity.TileEntityLoadedBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Общая база турбин: принимает горячую жидкость с трейтом {@link FT_Coolable},
 * отдаёт охлаждённую жидкость и вырабатывает HE.
 * <p>
 * Перенесено из {@code TileEntityTurbineBase} 1.7.10. Отличие: интерфейсы
 * энергосети и жидкостных портов реализует наследник, потому что набор портов
 * у каждой турбины свой.
 */
public abstract class TileEntityTurbineBase extends TileEntityLoadedBase {

    /** Накопленная за тик выработка, разбирается сетью. */
    public long powerBuffer;

    /** tanks[0] — горячая жидкость на входе, tanks[1] — охлаждённая на выходе. */
    public FluidTankHBM[] tanks;

    /** Для оверлея: [0] расход, [1] выход жидкости, [2] выработка. */
    protected double[] info = new double[3];

    public boolean operational = false;

    /** Угол ротора для анимации: растёт, пока машина в работе. */
    public float rotor;
    public float lastRotor;

    public TileEntityTurbineBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** КПД конкретной турбины поверх эффективности трейта. */
    public abstract double getEfficiency();

    /** Какая доля накопленной жидкости расходуется за тик. */
    public abstract double consumptionPercent();

    public void generatePower(long power, int steamConsumed) {
        this.powerBuffer += power;
    }

    /**
     * Один серверный тик: снять трейт, посчитать операции, перелить жидкость,
     * выработать HE. Вызывается наследником из его тика.
     */
    private boolean wasOperational = false;

    private com.hbm.sound.AudioWrapper loopSound;

    /** Петля работы машины: запускается на клиенте, пока operational. */
    protected void tickLoopSound() {
        if (level == null || !level.isClientSide) return;
        if (operational) {
            if (loopSound == null) {
                loopSound = createAudioLoop();
                if (loopSound != null) {
                    loopSound.setDoesRepeat(true);
                    loopSound.startSound();
                }
            }
            if (loopSound != null) loopSound.keepAlive();
        } else if (loopSound != null) {
            loopSound.stopSound();
            loopSound = null;
        }
    }

    /** Хук для звуков и частиц: вызывается при смене состояния работы. */
    protected void onOperationalChanged(boolean operational) {
    }

    protected void tickTurbine() {
        // Energy is persistent storage; the network and battery discharge it.
        // Resetting it every tick discards generated power before extraction.
        this.info = new double[3];
        this.operational = false;

        FluidTypeHBM input = tanks[0].getTankType();
        if (input == null || !input.hasTrait(FT_Coolable.class)) return;

        FT_Coolable trait = input.getTrait(FT_Coolable.class);
        double efficiency = trait.getEfficiency(CoolingType.TURBINE) * getEfficiency();
        if (efficiency <= 0) return;

        tanks[1].setType(trait.coolsTo);

        int inputOps = (int) (Math.min(Math.ceil(tanks[0].getFill() * consumptionPercent()), tanks[0].getFill()) / trait.amountReq);
        int outputOps = (tanks[1].getMaxFill() - tanks[1].getFill()) / trait.amountProduced;
        int ops = Math.min(inputOps, outputOps);

        if (ops > 0) {
            tanks[0].setFill(tanks[0].getFill() - ops * trait.amountReq);
            tanks[1].setFill(tanks[1].getFill() + ops * trait.amountProduced);
            generatePower((long) (ops * trait.heatEnergy * efficiency), ops * trait.amountReq);
            info[0] = ops * trait.amountReq;
            info[1] = ops * trait.amountProduced;
            info[2] = ops * trait.heatEnergy * efficiency;
            operational = true;
        }

        tickLoopSound();

        lastRotor = rotor;
        if (operational) rotor += 12.0F;

        if (operational != wasOperational) {
            wasOperational = operational;
            if (level != null && !level.isClientSide) onOperationalChanged(operational);
        }
    }

    /** Имя турбины для локализации оверлея. */
    public abstract String getTurbineName();

    /** Тип жидкости на входе, если он уже известен. */
    public FluidTypeHBM inputType() {
        return tanks[0].getTankType();
    }

    /** Сериализация для клиента: заполнение баков и буфер мощности. */
    @Override
    public void serialize(io.netty.buffer.ByteBuf buf) {
        buf.writeLong(powerBuffer);
        buf.writeBoolean(operational);
        tanks[0].serialize(buf);
        tanks[1].serialize(buf);
    }

    @Override
    public void deserialize(io.netty.buffer.ByteBuf buf) {
        powerBuffer = buf.readLong();
        operational = buf.readBoolean();
        tanks[0].deserialize(buf);
        tanks[1].deserialize(buf);
    }

    protected void writeTurbineNbt(CompoundTag nbt) {
        nbt.putLong("powerBuffer", powerBuffer);
        nbt.putBoolean("operational", operational);
        tanks[0].writeToNBT(nbt, "t0");
        tanks[1].writeToNBT(nbt, "t1");
    }

    protected void readTurbineNbt(CompoundTag nbt) {
        powerBuffer = nbt.getLong("powerBuffer");
        operational = nbt.getBoolean("operational");
        tanks[0].readFromNBT(nbt, "t0");
        tanks[1].readFromNBT(nbt, "t1");
    }
}
