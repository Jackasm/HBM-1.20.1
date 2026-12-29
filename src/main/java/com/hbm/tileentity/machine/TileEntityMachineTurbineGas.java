package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.container.ContainerMachineTurbineGas;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.fluid.trait.FT_Combustible.FuelGrade;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.SoundHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Газовая турбина: камера сгорания, а не паровая машина.
 * <p>
 * Четыре бака как в 1.7.10: топливо ({@code GAS}), смазка, вода и горячий пар на
 * выходе. Топливо берётся по трейту {@link FT_Combustible} с классом
 * {@link FuelGrade#GAS}. Обороты, ползунок мощности и автоматический режим
 * оригинала ещё не перенесены — сейчас турбина всегда работает на полной тяге.
 */
public class TileEntityMachineTurbineGas extends TileEntityTurbineBase
        implements IEnergyProvider, IFluidStandardTransceiver, MenuProvider {

    // Оригинальные слоты: 0 — батарея, 1 — идентификатор газового топлива.
    private final net.minecraftforge.items.ItemStackHandler inventory = new net.minecraftforge.items.ItemStackHandler(2) {
        @Override protected void onContentsChanged(int slot) {
            setChanged();
        }
        @Override public boolean isItemValid(int slot, net.minecraft.world.item.@NotNull ItemStack stack) {
            if (slot == 0) return stack.getItem() instanceof com.hbm.api.energy.IBatteryItem;
            if (slot == 1 && stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier identifier && level != null) {
                FluidTypeHBM type = identifier.getType(level, worldPosition, stack);
                return type != null && type.hasTrait(FT_Combustible.class)
                        && type.getTrait(FT_Combustible.class).getGrade() == FuelGrade.GAS;
            }
            return false;
        }
    };

    public net.minecraftforge.items.IItemHandler getInventory() { return inventory; }

    public static int fuelCapacity = 100_000;
    public static int lubricantCapacity = 16_000;
    public static int waterCapacity = 16_000;
    public static int steamCapacity = 160_000;

    /** Обороты 0-100: выработка растёт пропорционально. */
    public int rpm;
    public int rpmIdle = 10;
    /** Тяга 0-100, в эталоне задаётся ползунком 0-60. */
    public int throttle = 0;
    /** Slider position 0..60, matching the original GUI and controller. */
    public int powerSliderPos;
    public boolean autoMode = true;
    /** Operator start/stop switch, controlled by the GUI. */
    public boolean enabled = false;
    public int state; // 0 offline, -1 startup, 1 online
    public int counter;
    public int temp = 20;
    private int shutdownRpm;
    private int shutdownTemp;
    /** Fractional fuel consumption, retained between ticks like original fuelToConsume. */
    private double fuelToConsume;
    /** Shutdown must finish before a new startup can begin. */
    private boolean stopping;
    /** Calculated steam demand before tank capacity limits (mB/t). */
    public double waterToBoil;
    /** Мгновенная выработка за последний серверный тик (HE/t), для GUI. */
    public long instantPowerOutput;

    /** Расход топлива на тик при полной тяге, по типу топлива (эталон fuelMaxCons). */
    public static final java.util.Map<String, Double> FUEL_CONSUMPTION = java.util.Map.of(
            "gas", 50.0D, "syngas", 10.0D, "oxyhydrogen", 100.0D, "reformgas", 5.0D);

    /** Запасной расход, если топливо не описано в карте. */
    public static double fuelPerTick = 50.0D;
    /** Вода на тик. */
    public static int waterPerTick = 10;
    /** Смазка на тик. */
    public static int lubricantPerTick = 1;
    /** Сколько горячего пара даёт один миллибакет топлива. */
    public static int steamPerFuel = 2;

    public static long maxPower = 1_000_000L;

    public static final int STEAM_PER_WATER = 10;

    public TileEntityMachineTurbineGas(BlockPos pos, BlockState state) {
        super(com.hbm.tileentity.ModTileEntity.MACHINE_TURBINEGAS.get(), pos, state);
        this.tanks = new FluidTankHBM[4];
        this.tanks[0] = new FluidTankHBM(Fluids.GAS.get(), fuelCapacity);
        this.tanks[1] = new FluidTankHBM(Fluids.LUBRICANT.get(), lubricantCapacity);
        this.tanks[2] = new FluidTankHBM(Fluids.WATER.get(), waterCapacity);
        this.tanks[3] = new FluidTankHBM(Fluids.HOTSTEAM.get(), steamCapacity);
    }

    @Override public double getEfficiency() { return 1.0D; }
    @Override public double consumptionPercent() { return 1.0D; }
    @Override public String getTurbineName() { return "machine_turbinegas"; }


    public void tick() {
        if (level == null) return;

        if (level.isClientSide) {
            tickLoopSound();

            return;
        }

        // Идентификатор топлива выбирает тип газа для первого бака.
        var identifierStack = inventory.getStackInSlot(1);
        if (!identifierStack.isEmpty()
                && identifierStack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier identifier) {
            FluidTypeHBM selected = identifier.getType(level, worldPosition, identifierStack);

            if (selected != null
                    && selected.hasTrait(FT_Combustible.class)
                    && selected.getTrait(FT_Combustible.class).getGrade() == FuelGrade.GAS
                    && tanks[0].getFill() == 0) {
                tanks[0].setType(selected);
            }
        }

        FluidTypeHBM startupFuel = tanks[0].getTankType();

        boolean ready = tanks[0].getFill() > 0
                && tanks[1].getFill() > 0
                && startupFuel != null
                && startupFuel.hasTrait(FT_Combustible.class)
                && startupFuel.getTrait(FT_Combustible.class).getGrade() == FuelGrade.GAS;

        if (enabled && ready && state == 0 && !stopping) {
            state = -1;
            counter = 0;
        }

        if ((!enabled || !ready) && state != 0) {
            if (!ready) enabled = false;
            state = 0;
            counter = 225;
            shutdownRpm = rpm;
            shutdownTemp = temp;
            autoMode = false;
            stopping = true;
        }

        if (state == 0 && counter > 0) {
            if (rpm > 11) {
                rpm--;
            } else {
                if (counter == 225) {
                    shutdownRpm = rpm;
                    shutdownTemp = temp;
                }
                counter--;
                rpm = Math.max(0, shutdownRpm * counter / 225);
                temp = Math.max(20, shutdownTemp * counter / 225);
            }
        }

        if (state == -1) {
            counter++;

            if (counter <= 20) {
                rpm = 5 * counter;
            } else if (counter <= 40) {
                rpm = 100 - 5 * (counter - 20);
            } else if (counter > 50) {
                rpm = Math.max(0, 10 * (counter - 50) / 530);
                temp = Math.max(20, 300 * (counter - 50) / 530);
            }

            if (counter >= 580) {
                counter = 225;
                state = 1;
            }
        }

        if (state == 0 && counter == 0) {
            stopping = false;
            temp = Math.max(20, temp - 2);
        }

        if (state != 1) instantPowerOutput = 0;

        waterToBoil = 0;
        this.operational = false;

        // Автоматическое управление тягой.
        if (enabled && autoMode) {
            int target = 60 - (int) (
                    60D * Math.min(maxPower, Math.max(0L, powerBuffer)) / maxPower
            );

            if ((long) tanks[0].getFill() * 10 <= tanks[0].getMaxFill()) {
                target = (int) (tanks[0].getFill() * 0.0001D * target);
            }

            target = Math.max(0, Math.min(60, target));

            if (target > powerSliderPos) {
                powerSliderPos++;
            } else if (target < powerSliderPos) {
                powerSliderPos--;
            }
        }

        throttle = powerSliderPos * 100 / 60;

        FluidTypeHBM fuel = tanks[0].getTankType();

        if (state == 1 && enabled && fuel != null
                && fuel.hasTrait(FT_Combustible.class)) {

            FT_Combustible trait = fuel.getTrait(FT_Combustible.class);

            if (trait.getGrade() == FuelGrade.GAS) {
                double maxCons = FUEL_CONSUMPTION.getOrDefault(
                        fuel.getName().toLowerCase(), fuelPerTick
                );

                // Инерция ротора.
                int rpmTarget = rpmIdle + (int) (throttle * 0.9D);

                if (rpm < rpmTarget && level.getGameTime() % 5 == 0) {
                    rpm++;
                } else if (rpm > rpmTarget && level.getGameTime() % 2 == 0) {
                    rpm--;
                }

                // Температура сгорания.
                double combustion = trait.getCombustionEnergy();
                int maxTemp = (int) Math.floor(
                        800D - Math.exp(-combustion / 100_000D) * 300D
                );
                int tempTarget = 300 + throttle * (maxTemp - 300) / 100;

                if (level.getGameTime() % 2 == 0) {
                    if (temp < tempTarget) {
                        temp++;
                    } else if (temp > tempTarget) {
                        temp--;
                    }
                }

                // Расход топлива с учётом дробных миллибакетов.
                double consumption = maxCons * 0.05D
                        + maxCons * throttle / 100D;

                fuelToConsume += consumption;
                int fuelUse = (int) Math.floor(fuelToConsume);
                fuelToConsume -= fuelUse;

                fuelUse = Math.min(fuelUse, tanks[0].getFill());

                if (fuelUse > 0) {
                    tanks[0].setFill(tanks[0].getFill() - fuelUse);
                }

                // Смазка: 1 mB каждые 10 тиков.
                if (level.getGameTime() % 10 == 0 && tanks[1].getFill() > 0) {
                    tanks[1].setFill(tanks[1].getFill() - 1);
                }

                // Генерация электроэнергии.
                long energyPerMb = trait.getCombustionEnergy() / 1000L;

                long targetOutput = Math.max(
                        0L,
                        (long) (maxCons * energyPerMb
                                * Math.max(0, rpm - rpmIdle) / 90D)
                );

                if (instantPowerOutput < targetOutput) {
                    long step = (long) (
                            level.random.nextDouble() * 0.005D
                                    * maxCons * energyPerMb
                    );
                    instantPowerOutput = Math.min(
                            targetOutput, instantPowerOutput + step
                    );
                } else if (instantPowerOutput > targetOutput) {
                    long step = (long) (
                            level.random.nextDouble() * 0.011D
                                    * maxCons * energyPerMb
                    );
                    instantPowerOutput = Math.max(
                            targetOutput, instantPowerOutput - step
                    );
                }

                generatePower(instantPowerOutput, fuelUse);

                // Производство горячего пара.
                waterToBoil = maxCons * energyPerMb
                        * Math.max(0, temp - 300) / 220_000D;

                int cycles = Math.min(
                        (int) Math.floor(waterToBoil),
                        Math.min(
                                tanks[2].getFill(),
                                (tanks[3].getMaxFill() - tanks[3].getFill()) / STEAM_PER_WATER
                        )
                );

                if (cycles > 0
                        && tanks[3].getTankType() == Fluids.HOTSTEAM.get()) {
                    tanks[2].setFill(tanks[2].getFill() - cycles);
                    tanks[3].setFill(tanks[3].getFill() + cycles * STEAM_PER_WATER);
                }

                this.operational = fuelUse > 0 || instantPowerOutput > 0;
            }
        }

        if (state == 0 && counter == 0) {
            rpm = Math.max(0, rpm - 5);
        }

        lastRotor = rotor;
        if (operational) {
            rotor += 12.0F;
        }

        // Регистрация жидкостных и электрического портов.
        if (getBlockState().getBlock()
                instanceof com.hbm.blocks.machine.MachineTurbineGas block) {

            Direction facing = getBlockState().getValue(
                    com.hbm.blocks.BlockDummyable.FACING
            );

            for (com.hbm.util.Library.PosDir port :
                    block.getFluidPortConnections(worldPosition, facing)) {

                for (FluidTankHBM receiving : getReceivingTanks()) {
                    trySubscribe(
                            receiving.getTankType(),
                            level,
                            port.pos(),
                            port.dir()
                    );
                }

                if (tanks[3].getFill() > 0) {
                    sendFluid(
                            tanks[3],
                            level,
                            port.pos(),
                            port.dir()
                    );
                }
            }

            if (powerBuffer > 0) {
                com.hbm.util.Library.PosDir port =
                        block.getPowerPortConnection(worldPosition, facing);

                tryProvide(level, port.pos(), port.dir());
            }
        }

        // Зарядка предмета в слоте батареи.
        powerBuffer = Math.min(
                maxPower,
                Math.max(
                        0L,
                        com.hbm.util.Library.chargeItemsFromTE(
                                inventory, 0, powerBuffer, maxPower
                        )
                )
        );

        tickLoopSound();

        // Синхронизация показаний GUI каждые 5 тиков.
        if (level.getGameTime() % 5 == 0) {
            networkPackNT(15);
        }
    }


    // База передаёт только два бака; у газовой турбины их четыре.
    @Override
    public void serialize(io.netty.buffer.ByteBuf buf) {
        super.serialize(buf);
        tanks[2].serialize(buf);
        tanks[3].serialize(buf);
        buf.writeInt(rpm);
        buf.writeInt(throttle);
        buf.writeInt(powerSliderPos);
        buf.writeBoolean(autoMode);
        buf.writeBoolean(enabled);
        buf.writeInt(state);
        buf.writeInt(counter);
        buf.writeInt(temp);
        buf.writeLong(instantPowerOutput);
    }

    @Override
    public void deserialize(io.netty.buffer.ByteBuf buf) {
        super.deserialize(buf);
        tanks[2].deserialize(buf);
        tanks[3].deserialize(buf);
        rpm = buf.readInt();
        throttle = buf.readInt();
        powerSliderPos = buf.readInt();
        autoMode = buf.readBoolean();
        enabled = buf.readBoolean();
        state = buf.readInt();
        counter = buf.readInt();
        temp = buf.readInt();
        instantPowerOutput = buf.readLong();
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag nbt) {
        super.saveAdditional(nbt);
        writeTurbineNbt(nbt);
        tanks[2].writeToNBT(nbt, "t2");
        tanks[3].writeToNBT(nbt, "t3");
        nbt.put("inventory", inventory.serializeNBT());
        nbt.putInt("rpm", rpm);
        nbt.putInt("throttle", throttle);
        nbt.putInt("powerSliderPos", powerSliderPos);
        nbt.putBoolean("autoMode", autoMode);
        nbt.putBoolean("enabled", enabled);
        nbt.putInt("state", state);
        nbt.putInt("counter", counter);
        nbt.putInt("temp", temp);
        nbt.putInt("shutdownRpm", shutdownRpm);
        nbt.putInt("shutdownTemp", shutdownTemp);
        nbt.putDouble("fuelToConsume", fuelToConsume);
        nbt.putBoolean("stopping", stopping);
        nbt.putLong("instantPowerOutput", instantPowerOutput);
    }

    @Override
    public void load(@NotNull CompoundTag nbt) {
        super.load(nbt);
        readTurbineNbt(nbt);
        tanks[2].readFromNBT(nbt, "t2");
        tanks[3].readFromNBT(nbt, "t3");
        if (nbt.contains("inventory")) inventory.deserializeNBT(nbt.getCompound("inventory"));
        rpm = nbt.getInt("rpm");
        throttle = nbt.getInt("throttle");
        powerSliderPos = nbt.contains("powerSliderPos") ? nbt.getInt("powerSliderPos") : throttle * 60 / 100;
        autoMode = nbt.contains("autoMode") ? nbt.getBoolean("autoMode") : true;
        enabled = nbt.contains("enabled") && nbt.getBoolean("enabled");
        state = nbt.getInt("state");
        counter = nbt.getInt("counter");
        temp = nbt.contains("temp") ? nbt.getInt("temp") : 20;
        shutdownRpm = nbt.getInt("shutdownRpm");
        shutdownTemp = nbt.getInt("shutdownTemp");
        fuelToConsume = nbt.getDouble("fuelToConsume");
        stopping = nbt.getBoolean("stopping");
        instantPowerOutput = nbt.getLong("instantPowerOutput");
    }

    // --- энергосеть ---

    @Override public long getPower() { return powerBuffer; }
    @Override public void setPower(long power) { powerBuffer = power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public boolean canConnect(Direction dir) { return true; }

    // --- жидкости: три входа и один выход ---

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        for (FluidTankHBM tank : tanks) if (type == tank.getTankType()) return true;
        return false;
    }

    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[] { tanks[0], tanks[1], tanks[2] }; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[] { tanks[3] }; }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }

    // --- звук ---

    @Override
    public AudioWrapper createAudioLoop() {
        return SoundHelper.createLoopedSound(
                com.hbm.sound.ModSounds.TURBINEGAS_RUNNING.get(),
                worldPosition.getX() + 0.5F, worldPosition.getY() + 0.5F, worldPosition.getZ() + 0.5F,
                1.0F, 32.0F, 1.0F, 20);
    }

    @Override
    protected void onOperationalChanged(boolean operational) {
        var event = operational ? com.hbm.sound.ModSounds.TURBINEGAS_STARTUP.get()
                                : com.hbm.sound.ModSounds.TURBINEGAS_SHUTDOWN.get();
        Objects.requireNonNull(level).playSound(null, worldPosition, event, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    // --- GUI ---

    @Override public @NotNull Component getDisplayName() {
        return Component.translatable("block.hbm.machines.machine_turbinegas");
    }

    @Override public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return new ContainerMachineTurbineGas(id, inv, worldPosition);
    }

    // --- сохранение ---


}
