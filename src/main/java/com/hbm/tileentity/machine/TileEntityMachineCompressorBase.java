package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.CompressorRecipes;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.util.Library;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import java.util.HashMap;
import java.util.List;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/**
 * Общая логика компрессоров: поднимает давление жидкости на единицу.
 *
 * <p>Два танка: вход принимает жидкость ровно на своём давлении, выход держит
 * давление на единицу выше и отдаётся в сеть. Если для пары «жидкость + давление»
 * есть запись в {@link CompressorRecipes}, выход берётся из неё (PETROLEUM 1 → LPG 0).
 * Так PU становится достижимым: 0 → 1 → 2 …</p>
 *
 * <p>Эталон: 1.7.10 {@code TileEntityMachineCompressorBase}. Общая реализация питания, улучшений и компрессии для обеих машин.</p>
 */
public abstract class TileEntityMachineCompressorBase extends TileEntityMachineBase
        implements IEnergyReceiver, IFluidStandardTransceiver, net.minecraft.world.MenuProvider,
        IUpgradeInfoProvider, com.hbm.api.fluid.IFluidCopiable, com.hbm.blocks.ICraftingMachine {
    @Override public com.hbm.inventory.recipes.RecipeType getRecipeType() { return com.hbm.inventory.recipes.RecipeType.COMPRESSOR; }


    public static final long MAX_POWER = 100_000;
    public static final int POWER_PER_TICK = 2_500;
    public static final int PROCESS_TIME = 100;
    /** Сколько жидкости без рецепта прогоняется за один цикл (эталон). */
    public static final int GENERIC_AMOUNT = 1_000;

    public FluidTankHBM[] tanks = new FluidTankHBM[2];
    public long power;
    public int progress;
    public boolean isOn;
    /** Длительность и расход цикла: их двигают улучшения. */
    public int processTime = PROCESS_TIME;
    public int powerRequirement = POWER_PER_TICK;

    /** 0 — идентификатор жидкости, 1 — батарея, 2..3 — улучшения (как в эталоне). */
    private final ItemStackHandler inventory =
            new ItemStackHandler(4) {
                @Override
                protected void onContentsChanged(int slot) {
                    setChanged();
                }

                @Override
                public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                    return switch (slot) {
                        case 0 -> stack.getItem() instanceof IItemFluidIdentifier;
                        case 1 -> stack.getItem() instanceof IBatteryItem;
                        default -> stack.getItem() instanceof ItemMachineUpgrade;
                    };
                }
            };

    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();

    protected TileEntityMachineCompressorBase(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tanks[0] = new FluidTankHBM(Fluids.NONE.get(), 16_000);
        tanks[1] = new FluidTankHBM(Fluids.NONE.get(), 16_000).withPressure(1);
    }

    public IItemHandler getItemHandler() {
        return inventory;
    }

    public void tick() {
        if (level == null || level.isClientSide) return;

        power = Library.chargeTEFromItems(inventory, 1, power, MAX_POWER);

        var identifier = inventory.getStackInSlot(0);
        if (!identifier.isEmpty() && identifier.getItem() instanceof IItemFluidIdentifier id) {
            tanks[0].setType(id.getType(level, worldPosition, identifier));
        }

        upgradeManager.checkSlots(this, inventory, 2, 3);
        int speed = upgradeManager.getLevel(UpgradeType.SPEED);
        int efficiency = upgradeManager.getLevel(UpgradeType.POWER);
        int overdrive = upgradeManager.getLevel(UpgradeType.OVERDRIVE);

        CompressorRecipes.CompressorRecipe recipe =
                CompressorRecipes.get(
                        tanks[0].getTankType(),
                        tanks[0].getPressure()
                );

        int baseTime = recipe != null
                ? recipe.duration()
                : PROCESS_TIME;

        if (recipe == null) {
            processTime = switch (speed) {
                case 1 -> 60;
                case 2 -> 20;
                case 3 -> 10;
                default -> baseTime;
            };
        } else {
            processTime = baseTime / (speed + 1);
        }

        processTime = Math.max(1, processTime / (overdrive + 1));

        powerRequirement =
                POWER_PER_TICK / (efficiency + 1)
                        * (overdrive * 2 + 1);

        setupTanks();
        connect();

        if (canProcess()) {
            power -= powerRequirement;
            progress++;
            isOn = true;
            if (progress >= processTime) {
                progress = 0;
                process();
                setChanged();
            }
        } else {
            progress = 0;
            isOn = false;
        }

        networkPackNT(50);
        setChanged();
    }

    /** Выходной танк всегда описывает то, что получится из текущего входа. */
    public void setupTanks() {
        FluidTypeHBM inputType = tanks[0].getTankType();
        int inputPressure = tanks[0].getPressure();
        tanks[1].withPressure(CompressorRecipes.outputPressure(inputType, inputPressure))
                .setType(CompressorRecipes.outputType(inputType, inputPressure));
    }


    private void connect() {
        for (Library.PosDir port : getPortConnections()) {
            BlockPos pos = port.pos();
            Direction dir = port.dir();

            // Подключение питания.
            trySubscribe(level, pos, dir);

            // Вход жидкости.
            if (tanks[0].getTankType() != Fluids.NONE.get()) {
                trySubscribe(
                        tanks[0].getTankType(),
                        level, pos, dir);
            }

            // Выход жидкости.
            sendFluid(tanks[1], level, pos, dir);
        }
    }


    public boolean canProcess() {
        if (power <= powerRequirement) return false;
        if (tanks[0].getTankType() == Fluids.NONE.get()) return false;

        CompressorRecipes.CompressorRecipe recipe =
                CompressorRecipes.get(tanks[0].getTankType(), tanks[0].getPressure());

        int input = recipe == null ? GENERIC_AMOUNT : recipe.inputAmount();
        FluidStackHBM output = recipe == null
                ? new FluidStackHBM(tanks[0].getTankType(), GENERIC_AMOUNT, tanks[0].getPressure() + 1)
                : recipe.output();

        return tanks[0].getFill() >= input
                && tanks[1].getFill() + output.fill <= tanks[1].getMaxFill()
                && tanks[1].getTankType() == output.type
                && tanks[1].getPressure() == output.pressure;
    }

    public void process() {
        CompressorRecipes.CompressorRecipe recipe =
                CompressorRecipes.get(tanks[0].getTankType(), tanks[0].getPressure());

        int input = recipe == null ? GENERIC_AMOUNT : recipe.inputAmount();
        FluidStackHBM output = recipe == null
                ? new FluidStackHBM(tanks[0].getTankType(), GENERIC_AMOUNT, tanks[0].getPressure() + 1)
                : recipe.output();

        tanks[0].setFill(tanks[0].getFill() - input);
        tanks[1].setFill(tanks[1].getFill() + output.fill);
    }


    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);

        buf.writeLong(power);
        buf.writeInt(progress);
        buf.writeInt(processTime);
        buf.writeInt(powerRequirement);
        buf.writeBoolean(isOn);

        tanks[0].serialize(buf);
        tanks[1].serialize(buf);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);

        power = buf.readLong();
        progress = buf.readInt();
        processTime = buf.readInt();
        powerRequirement = buf.readInt();
        isOn = buf.readBoolean();

        tanks[0].deserialize(buf);
        tanks[1].deserialize(buf);
    }


    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putInt("progress", progress);
        tanks[0].writeToNBT(tag, "0");
        tanks[1].writeToNBT(tag, "1");
        tag.put("inventory", inventory.serializeNBT());
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power");
        progress = tag.getInt("progress");
        tanks[0].readFromNBT(tag, "0");
        tanks[1].readFromNBT(tag, "1");
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public void setPower(long power) {
        this.power = Math.min(power, MAX_POWER);
    }

    @Override
    public long getMaxPower() {
        return MAX_POWER;
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[]{tanks[0]};
    }
    @Override
    public FluidTankHBM[] getSendingTanks() {
        return new FluidTankHBM[]{tanks[1]};
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return tanks;
    }

    // --- Улучшения ---

    @Override
    public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
        return type == UpgradeType.SPEED
                || type == UpgradeType.POWER
                || type == UpgradeType.OVERDRIVE;
    }

    @Override
    public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level,
                            List<Component> info, boolean extendedInfo) {
        info.add(IUpgradeInfoProvider.getStandardLabel(
                getBlockState().getBlock()));
        if (type == UpgradeType.SPEED) {
            info.add(Component.translatable(KEY_DELAY, "-" + (100 - 100 / (level + 1)) + "%")
                    .withStyle(ChatFormatting.GREEN));
        }
        if (type == UpgradeType.POWER) {
            info.add(Component.translatable(KEY_CONSUMPTION, "-" + (100 - 100 / (level + 1)) + "%")
                    .withStyle(ChatFormatting.GREEN));
        }
        if (type == UpgradeType.OVERDRIVE) {
            info.add(Component.literal("OVERDRIVE")
                    .withStyle(ChatFormatting.DARK_RED));
        }
    }

    @Override
    public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
        HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
        upgrades.put(UpgradeType.SPEED, 3);
        upgrades.put(UpgradeType.POWER, 3);
        upgrades.put(UpgradeType.OVERDRIVE, 9);
        return upgrades;
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return dir != null && (type == tanks[0].getTankType() || type == tanks[1].getTankType());
    }

    // Копирование типа жидкости и входного давления.
    @Override
    public int[] getFluidIDToCopy() {
        return new int[]{Fluids.getID(tanks[0].getTankType())};
    }

    @Override
    public CompoundTag getSettings(net.minecraft.world.level.Level world, BlockPos pos) {
        CompoundTag tag = com.hbm.api.fluid.IFluidCopiable.super.getSettings(world, pos);
        tag.putInt("compression", tanks[0].getPressure());
        return tag;
    }

    @Override
    public void pasteSettings(CompoundTag tag, int index, net.minecraft.world.level.Level world,
                              net.minecraft.world.entity.player.Player player, BlockPos pos) {
        if (index != 0) return;
        com.hbm.api.fluid.IFluidCopiable.super.pasteSettings(tag, index, world, player, pos);
        if (tag.contains("compression")) {
            int pressure = tag.getInt("compression");
            if (pressure >= 0 && pressure <= 4) tanks[0].withPressure(pressure);
        }
        setupTanks();
        setChanged();
    }

    // --- Меню ---

    @Override
    public @NotNull Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int windowId,
                                                                         @NotNull net.minecraft.world.entity.player.Inventory inventory,
                                                                         @NotNull net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerCompressor(windowId, inventory, this);
    }
}
