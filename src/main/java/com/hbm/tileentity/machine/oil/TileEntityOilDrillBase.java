package com.hbm.tileentity.machine.oil;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.fluid.ItemFluidContainer;
import com.hbm.items.fluid.ItemFluidTank;
import com.hbm.items.fluid.ItemGasTank;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Общая основа нефтедобычи: бурение вниз, скважинные трубы и выкачка залежи.
 *
 * <p>Каждый {@code getDelayEff()} тиков машина смотрит вниз от своей позиции:
 * если под ней не {@code oil_pipe}, она пробует качать — и, если качать нечего,
 * бурит блок и ставит трубу. Дойдя до {@link #getDrillDepth()} без нефти,
 * показывает «сухо». Залежь расходуется поштучно: {@code ore_oil} превращается
 * в {@code ore_oil_empty} по воле наследника ({@link #onSuck}).</p>
 *
 * <p>Эталон: 1.7.10 {@code TileEntityOilDrillBase}. Отличия: нет предметных
 * танков (жидкость уходит только в сеть), индикатор и апгрейды те же.</p>
 */
public abstract class TileEntityOilDrillBase extends TileEntityMachineBase
        implements IEnergyReceiver, IFluidStandardTransceiver, IUpgradeInfoProvider,
        net.minecraft.world.MenuProvider, IPersistentNBT {

    /** 0 — бурит/качает, 1 — до дна без нефти, 2 — нет питания или препятствие. */
    public static final int INDICATOR_WORKING = 0;
    public static final int INDICATOR_DRY = 1;
    public static final int INDICATOR_BLOCKED = 2;

    public final FluidTankHBM[] tanks;
    public long power;
    public int indicator = INDICATOR_WORKING;

    public int speedLevel;
    public int energyLevel;
    public int overLevel;

    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();

    /** 0 — батарея, 5..7 — улучшения; 1..4 оставлены под будущие предметные танки. */
    private final ItemStackHandler inventory = new ItemStackHandler(8) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot == 0) return stack.getItem() instanceof com.hbm.api.energy.IBatteryItem;
            if (slot >= 5 && slot <= 7) return stack.getItem() instanceof ItemMachineUpgrade;
            boolean isLiquidContainer = stack.getItem() instanceof ItemFluidContainer && !(stack.getItem() instanceof ItemGasTank);
            if (slot == 1) return isLiquidContainer;
            if (slot == 3) return ItemFluidContainer.acceptsGasContainerSlot(stack);
            return false;
        }
    };


    protected TileEntityOilDrillBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, 2);
    }

    protected TileEntityOilDrillBase(BlockEntityType<?> type, BlockPos pos, BlockState state, int tankCount) {
        super(type, pos, state);
        tanks = new FluidTankHBM[tankCount];
        tanks[0] = new FluidTankHBM(Fluids.OIL.get(), 64_000);
        tanks[1] = new FluidTankHBM(Fluids.GAS.get(), 64_000);
    }

    public ItemStackHandler getItemHandler() {
        return inventory;
    }

    public void tick() {
        if (level == null || level.isClientSide) return;

        tanks[0].unloadTank(1, 2, slots(), inventory);
        tanks[1].unloadTank(3, 4, slots(), inventory);

        upgradeManager.checkSlots(this, inventory, 5, 7);
        speedLevel = upgradeManager.getLevel(UpgradeType.SPEED);
        energyLevel = upgradeManager.getLevel(UpgradeType.POWER);
        overLevel = upgradeManager.getLevel(UpgradeType.OVERDRIVE) + 1;

        connect();

        int afterburn = upgradeManager.getLevel(UpgradeType.AFTERBURN);
        int toBurn = Math.min(tanks[1].getFill(), afterburn * 10);
        if (toBurn > 0) {
            tanks[1].setFill(tanks[1].getFill() - toBurn);
            power = Math.min(power + toBurn * 5, getMaxPower());
        }

        power = Library.chargeTEFromItems(inventory, 0, power, getMaxPower());

        if (power >= getPowerReqEff()
                && tanks[0].getFill() < tanks[0].getMaxFill()
                && tanks[1].getFill() < tanks[1].getMaxFill()) {
            power -= getPowerReqEff();

            if (level.getGameTime() % getDelayEff() == 0) {
                indicator = INDICATOR_WORKING;
                for (int y = worldPosition.getY() - 1; y >= getDrillDepth(); y--) {
                    BlockPos drillPos = new BlockPos(worldPosition.getX(), y, worldPosition.getZ());
                    if (!level.getBlockState(drillPos).is(ModBlocks.OIL_PIPE.get())) {
                        if (trySuck(drillPos)) break;
                        else tryDrill(drillPos);
                        break;
                    }
                    if (y == getDrillDepth()) indicator = INDICATOR_DRY;
                }
            }
        } else {
            indicator = INDICATOR_BLOCKED;
        }

        networkPackNT(25);
        setChanged();
    }

    private ItemStack[]  slots() {
        // Создаём массив из всех 6 слотов
        ItemStack[] allSlots = new ItemStack[inventory.getSlots()];
        for (int i = 0; i < allSlots.length; i++) {
            allSlots[i] = inventory.getStackInSlot(i);
        }

        return allSlots;
    }

    /**
     * Порты машины: грани ядра (в эталоне {@code TilePortShapes.horizontal}
     * давал четыре горизонтальные связи и одну вниз) плюс подключения через
     * порты-заглушки, если наследник их объявил.
     */
    private void connect() {
        Set<Library.PosDir> connections = new java.util.LinkedHashSet<>();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            connections.add(new Library.PosDir(worldPosition.relative(dir), dir));
        }
        connections.add(new Library.PosDir(worldPosition.below(), Direction.DOWN));
        connections.addAll(getPortConnections());
        for (Library.PosDir port : connections) {
            connectSide(port.pos(), port.dir());
        }
    }

    private void connectSide(BlockPos pos, Direction dir) {
        trySubscribe(level, pos, dir);
        for (FluidTankHBM tank : getReceivingTanks()) {
            trySubscribe(tank.getTankType(), level, pos, dir);
        }
        sendFluid(tanks[0], level, pos, dir);
        sendFluid(tanks[1], level, pos, dir);
    }

    public int getPowerReqEff() {
        int req = getPowerReq();
        return (req + (req / 4 * speedLevel) - (req / 4 * energyLevel)) * overLevel;
    }

    public int getDelayEff() {
        int delay = getDelay();
        return Math.max((delay - (delay / 4 * speedLevel) + (delay / 10 * energyLevel)) / overLevel, 1);
    }

    /** Расход энергии за попытку, в эталоне — 100 HE. */
    public abstract int getPowerReq();

    public boolean canPump() { return true; }

    /** Период попыток в тиках, в эталоне — 50. */
    public abstract int getDelay();

    /** Что делать с найденной нефтью: в эталоне — налить танки и, с шансом, истощить блок. */
    public abstract void onSuck(int x, int y, int z);

    public abstract long getMaxPower();

    public void tryDrill(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock().getExplosionResistance() < 1000) {
            onDrill(pos);
            level.setBlock(pos, ModBlocks.OIL_PIPE.get().defaultBlockState(), 3);
        } else {
            indicator = INDICATOR_BLOCKED;
        }
    }

    /** Крючок для наследников: побочные эффекты при бурении (радон, асбест). */
    public void onDrill(BlockPos pos) { }

    /** Абсолютная высота, ниже которой не бурим. В эталоне — 5. */
    public int getDrillDepth() {
        return 5;
    }

    public boolean trySuck(BlockPos pos) {
        if (!canSuckBlock(level.getBlockState(pos))) return false;

        if (!canPump()) return true;
        return suckRec(pos, 0, new HashSet<>());
    }

    private boolean suckRec(BlockPos pos, int layer, Set<BlockPos> trace) {
        if (!trace.add(pos) || layer > 64) return false;
        BlockState state = level.getBlockState(pos);
        if (state.is(ModBlocks.ORE_OIL.get()) || state.is(ModBlocks.ORE_BEDROCK_OIL.get())) {
            doSuck(pos);
            return true;
        }
        if (state.is(ModBlocks.ORE_OIL_EMPTY.get())) {
            Direction[] dirs = Direction.values();
            for (int i = dirs.length - 1; i > 0; i--) {
                int j = level.random.nextInt(i + 1);
                Direction tmp = dirs[i];
                dirs[i] = dirs[j];
                dirs[j] = tmp;
            }
            for (Direction dir : dirs)
                if (suckRec(pos.relative(dir), layer + 1, trace)) return true;
        }
        return false;
    }

    protected void doSuck(BlockPos pos) {
        if (level.getBlockState(pos).is(ModBlocks.ORE_OIL.get()))
            onSuck(pos.getX(), pos.getY(), pos.getZ());
    }

    public boolean canSuckBlock(BlockState state) {
        return state.is(ModBlocks.ORE_OIL.get()) || state.is(ModBlocks.ORE_OIL_EMPTY.get());
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeInt(indicator);
        for (FluidTankHBM tank : tanks) tank.serialize(buf);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        indicator = buf.readInt();
        for (FluidTankHBM tank : tanks) tank.deserialize(buf);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putInt("indicator", indicator);
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(tag, "t" + i);
        tag.put("inventory", inventory.serializeNBT());
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power");
        indicator = tag.getInt("indicator");
        for (int i = 0; i < tanks.length; i++) tanks[i].readFromNBT(tag, "t" + i);
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
    }

    /**
     * Перенос питания и обеих жидкостей в предмет при разборке — паритет с
     * эталоном: 1.7.10 {@code TileEntityOilDrillBase.writeNBT} писал
     * {@code power} и танки, а {@code MachineOilWell.getDrops} отдавал предмет
     * через {@link IPersistentNBT#getDrops}. Содержимое слотов сюда не входит:
     * оно выпадает отдельными стаками, иначе был бы дубль.
     */
    @Override
    public void writeNBT(@NotNull CompoundTag nbt) {
        boolean empty = power == 0 && tanks[0].getFill() == 0 && tanks[1].getFill() == 0;
        if (empty) return;

        CompoundTag data = new CompoundTag();
        data.putLong("power", power);
        tanks[0].writeToNBT(data, "t0");
        tanks[1].writeToNBT(data, "t1");
        nbt.put(NBT_PERSISTENT_KEY, data);
    }

    @Override
    public void readNBT(@NotNull CompoundTag nbt) {
        // An item can have unrelated NBT (custom name, enchantments, etc.).
        // restoreData() calls us for *any* tagged stack, so missing persistent
        // data must not erase the default OIL/GAS tank types.
        if (!nbt.contains(NBT_PERSISTENT_KEY, net.minecraft.nbt.Tag.TAG_COMPOUND)) return;

        CompoundTag data = nbt.getCompound(NBT_PERSISTENT_KEY);
        setPower(data.getLong("power"));

        // An item tag is untrusted: keep the registered tank capacities and
        // fixed product types instead of accepting arbitrary item-provided values.
        if (data.contains("t0_type", net.minecraft.nbt.Tag.TAG_STRING)) {
            int capacity = tanks[0].getMaxFill();
            tanks[0].readFromNBT(data, "t0");
            tanks[0].changeTankSize(capacity);
            if (tanks[0].getTankType() != Fluids.OIL.get()) tanks[0].setType(Fluids.OIL.get());
        }
        if (data.contains("t1_type", net.minecraft.nbt.Tag.TAG_STRING)) {
            int capacity = tanks[1].getMaxFill();
            tanks[1].readFromNBT(data, "t1");
            tanks[1].changeTankSize(capacity);
            if (tanks[1].getTankType() != Fluids.GAS.get()) tanks[1].setType(Fluids.GAS.get());
        }
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public void setPower(long power) {
        this.power = Math.min(Math.max(0, power), getMaxPower());
    }

    @Override
    public FluidTankHBM[] getSendingTanks() {
        return new FluidTankHBM[]{tanks[0], tanks[1]};
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[0];
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return tanks;
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return dir != null && (type == tanks[0].getTankType() || type == tanks[1].getTankType());
    }

    @Override
    public boolean canProvideInfo(UpgradeType type, int level, boolean extendedInfo) {
        return type == UpgradeType.SPEED || type == UpgradeType.POWER
                || type == UpgradeType.OVERDRIVE || type == UpgradeType.AFTERBURN;
    }

    @Override
    public void provideInfo(UpgradeType type, int level, List<Component> info, boolean extendedInfo) {
        if (type == UpgradeType.SPEED) {
            info.add(Component.translatable(KEY_DELAY, "-" + (100 - 100 / (level + 1)) + "%")
                    .withStyle(ChatFormatting.GREEN));
        }
        if (type == UpgradeType.POWER) {
            info.add(Component.translatable(KEY_CONSUMPTION, "-" + (100 - 100 / (level + 1)) + "%")
                    .withStyle(ChatFormatting.GREEN));
        }
        if (type == UpgradeType.OVERDRIVE) {
            info.add(Component.literal("OVERDRIVE").withStyle(ChatFormatting.DARK_RED));
        }
        if (type == UpgradeType.AFTERBURN) {
            info.add(Component.literal("AFTERBURN").withStyle(ChatFormatting.GOLD));
        }
    }

    @Override
    public HashMap<UpgradeType, Integer> getValidUpgrades() {
        HashMap<UpgradeType, Integer> upgrades = new HashMap<>();
        upgrades.put(UpgradeType.SPEED, 3);
        upgrades.put(UpgradeType.POWER, 3);
        upgrades.put(UpgradeType.OVERDRIVE, 3);
        upgrades.put(UpgradeType.AFTERBURN, 3);
        return upgrades;
    }
    public record Production(int oil, int gasMin, int gasMax, int solution) {}
}
