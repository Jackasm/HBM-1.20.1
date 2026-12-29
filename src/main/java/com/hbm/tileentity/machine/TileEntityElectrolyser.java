package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Электролизёр. Раскладка оригинала: 0 батарея, 1–2 улучшения,
 * 3–4 идентификаторы жидкости, 5–10 жидкостный ввод-вывод, 11–13 побочные,
 * 14 кристалл, 15–20 выходы. Четыре бака: вода, водород, кислород, азотная кислота.
 *
 * <p>Пока это каркас хранения: слоты, баки, питание, NBT и синхронизация.
 * Логика двух режимов (жидкостный и металлический) и рецепты — следующими шагами.</p>
 */
public class TileEntityElectrolyser extends TileEntityMachineBase
        implements IEnergyReceiver, IFluidStandardReceiver, net.minecraft.world.MenuProvider,
        com.hbm.interfaces.IControlReceiver, IUpgradeInfoProvider {

    public static final long MAX_POWER = 20_000_000L;
    public static final int TANK_CAPACITY = 16_000;
    public static final int MAX_MATERIAL = MaterialShapes.BLOCK.q(16);

    public int lastSelectedGUI = 1;

    public long power;
    public int progressFluid;
    public int progressOre;
    public int processFluidTime = 100;
    public int processOreTime = 600;
    public int usageOre;
    public int usageFluid;

    @Nullable
    public MaterialStack leftStack;
    @Nullable
    public MaterialStack rightStack;

    public final com.hbm.inventory.UpgradeManagerNT upgradeManager = new com.hbm.inventory.UpgradeManagerNT();

    public final FluidTankHBM[] tanks = {
            new FluidTankHBM(Fluids.WATER.get(), TANK_CAPACITY),
            new FluidTankHBM(Fluids.HYDROGEN.get(), TANK_CAPACITY),
            new FluidTankHBM(Fluids.OXYGEN.get(), TANK_CAPACITY),
            new FluidTankHBM(Fluids.NITRIC_ACID.get(), TANK_CAPACITY)
    };

    public static final int USAGE_FLUID_BASE = 10_000;
    public static final int USAGE_ORE_BASE = 10_000;

    private final ItemStackHandler inventory = new ItemStackHandler(21) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return TileEntityElectrolyser.this.isItemValid(slot, stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == 0 || slot == 14 ? 1 : 64;
        }
    };
    private final LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> inventory);
    private final LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> tanks[0]);

    public TileEntityElectrolyser(BlockPos pos, BlockState state) {
        super(ModTileEntity.ELECTROLYSER.get(), pos, state);
    }

    public IItemHandler getItemHandler() {
        return inventory;
    }

    public FluidTankHBM getTank(int index) {
        return tanks[index];
    }

    @Override
    public boolean canConnect(com.hbm.inventory.fluid.FluidTypeHBM type, Direction dir) {
        for (FluidTankHBM tank : getReceivingTanks()) {
            if (tank.getTankType() == type) return true;
        }
        return false;
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return tanks;
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        // Вода и азотная кислота — вход; водород и кислород выдаются наружу.
        return new FluidTankHBM[]{tanks[0], tanks[3]};
    }

    public FluidTankHBM[] getSendingTanks() {
        return new FluidTankHBM[]{tanks[1], tanks[2]};
    }

    /**
     * Слоты жидкости и батареи разрешены; кристалл принимается, когда появится
     * проверка металлических рецептов (следующий шаг порта).
     */
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (slot == 0) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
        if (slot == 1 || slot == 2) return stack.getItem() instanceof ItemMachineUpgrade;
        if (slot == 3 || slot == 4) return true;
        // 5–10: жидкостные контейнеры и баллоны, как в оригинальном GUI.
        if (slot >= 5 && slot <= 10) return true;
        if (slot == 14) return true;
        return false;
    }

    public void tick() {
        if (level == null) return;

        if (level.isClientSide) {
            return;
        }

        upgradeManager.checkSlots(this, inventory, 1, 2);
        for (Library.PosDir port : getPortConnections()) trySubscribe(level, port);
        power = Library.chargeTEFromItems(inventory, 0, power, MAX_POWER);

        ItemStack[] items = new ItemStack[inventory.getSlots()];
        for (int i = 0; i < items.length; i++) items[i] = inventory.getStackInSlot(i);
        tanks[0].setType(3, 4, items, inventory);
        tanks[0].loadTank(5, 6, items, inventory);
        tanks[1].unloadTank(7, 8, items, inventory);
        tanks[2].unloadTank(9, 10, items, inventory);

        // Формула оригинала: скорость повышает расход, POWER его снижает на четверть за уровень.
        int speedLevel = upgradeManager.getLevel(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.SPEED);
        int powerLevel = upgradeManager.getLevel(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.POWER);
        usageFluid = USAGE_FLUID_BASE - USAGE_FLUID_BASE * powerLevel / 4 + USAGE_FLUID_BASE * speedLevel;
        usageOre = USAGE_ORE_BASE - USAGE_ORE_BASE * powerLevel / 4 + USAGE_ORE_BASE * speedLevel;

        // За тик проходит до нескольких циклов: OVERDRIVE ускоряет обе ванны сразу.
        for (int cycle = 0; cycle < getCycleCount(); cycle++) {
            tickFluidOnce();
            tickMetalOnce();
        }
        pourMetals();

        networkPackNT(50);
    }

    @Override
    public @NotNull net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("container.machineElectrolyser");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,
            @NotNull net.minecraft.world.entity.player.Inventory inv,
            @NotNull net.minecraft.world.entity.player.Player player) {
        return lastSelectedGUI == 2
                ? new com.hbm.inventory.container.ContainerElectrolyserMetal(id, inv, this)
                : new com.hbm.inventory.container.ContainerElectrolyserFluid(id, inv, this);
    }

    @Override
    public boolean hasPermission(@NotNull net.minecraft.world.entity.player.Player player) {
        return true;
    }

    @Override
    public void receiveControl(@NotNull CompoundTag data) {
        if (data.contains("gui")) lastSelectedGUI = data.getInt("gui") == 2 ? 2 : 1;
        setChanged();
    }

    @Override
    public void receiveControl(@NotNull net.minecraft.world.entity.player.Player player, @NotNull CompoundTag data) {
        receiveControl(data);
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, this, worldPosition);
        }
    }

    @Override
    public boolean canProvideInfo(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
        return true;
    }

    @Override
    public void provideInfo(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType type, int level,
                            java.util.List<net.minecraft.network.chat.Component> info, boolean extendedInfo) {
    }

    @Override
    public java.util.HashMap<com.hbm.items.machine.ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
        java.util.HashMap<com.hbm.items.machine.ItemMachineUpgrade.UpgradeType, Integer> upgrades = new java.util.HashMap<>();
        upgrades.put(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.SPEED, 3);
        upgrades.put(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.POWER, 3);
        upgrades.put(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3);
        return upgrades;
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public void setPower(long power) {
        this.power = Math.max(0L, Math.min(power, MAX_POWER));
    }

    @Override
    public long getMaxPower() {
        return MAX_POWER;
    }

    private void tickFluidOnce() {
        var recipe = com.hbm.inventory.recipes.ElectrolyserFluidRecipes.get(tanks[0].getTankType());
        if (recipe == null || power < usageFluid) {
            progressFluid = 0;
            return;
        }
        if (recipe.amount() > tanks[0].getFill()) {
            progressFluid = 0;
            return;
        }
        if (tanks[1].getTankType() != recipe.output1().type && tanks[1].getFill() > 0) {
            progressFluid = 0;
            return;
        }
        if (tanks[2].getTankType() != recipe.output2().type && tanks[2].getFill() > 0) {
            progressFluid = 0;
            return;
        }
        if (tanks[1].getFill() + recipe.output1().fill > tanks[1].getMaxFill()) {
            progressFluid = 0;
            return;
        }
        if (tanks[2].getFill() + recipe.output2().fill > tanks[2].getMaxFill()) {
            progressFluid = 0;
            return;
        }
        for (int i = 0; i < recipe.byproducts().length; i++) {
            ItemStack byproduct = recipe.byproducts()[i];
            ItemStack slot = inventory.getStackInSlot(11 + i);
            if (!slot.isEmpty() && (!ItemStack.isSameItemSameTags(slot, byproduct)
                    || slot.getCount() + byproduct.getCount() > slot.getMaxStackSize())) {
                progressFluid = 0;
                return;
            }
        }

        int duration = getDurationFluid();
        progressFluid++;
        power -= usageFluid;
        if (progressFluid >= duration) {
            progressFluid = 0;
            tanks[0].setFill(tanks[0].getFill() - recipe.amount());
            tanks[1].setType(recipe.output1().type);
            tanks[2].setType(recipe.output2().type);
            tanks[1].setFill(tanks[1].getFill() + recipe.output1().fill);
            tanks[2].setFill(tanks[2].getFill() + recipe.output2().fill);
            for (int i = 0; i < recipe.byproducts().length; i++) {
                ItemStack byproduct = recipe.byproducts()[i].copy();
                ItemStack slot = inventory.getStackInSlot(11 + i);
                if (slot.isEmpty()) inventory.setStackInSlot(11 + i, byproduct);
                else {
                    ItemStack merged = slot.copy();
                    merged.grow(byproduct.getCount());
                    inventory.setStackInSlot(11 + i, merged);
                }
            }
            setChanged();
        }
    }

    private void tickMetalOnce() {
        var recipe = com.hbm.inventory.recipes.ElectrolyserMetalRecipes.getRecipe(inventory.getStackInSlot(14));
        if (recipe == null || power < usageOre || tanks[3].getFill() < 100) {
            progressOre = 0;
            return;
        }
        if (recipe.output1() != null) {
            if (leftStack != null && (leftStack.material != recipe.output1().material
                    || leftStack.amount + recipe.output1().amount > MAX_MATERIAL)) {
                progressOre = 0;
                return;
            }
        }
        if (recipe.output2() != null) {
            if (rightStack != null && (rightStack.material != recipe.output2().material
                    || rightStack.amount + recipe.output2().amount > MAX_MATERIAL)) {
                progressOre = 0;
                return;
            }
        }

        int duration = getDurationMetal();
        progressOre++;
        power -= usageOre;
        if (progressOre >= duration) {
            progressOre = 0;
            if (recipe.output1() != null) {
                leftStack = leftStack == null ? recipe.output1().copy()
                        : new MaterialStack(leftStack.material, leftStack.amount + recipe.output1().amount);
            }
            if (recipe.output2() != null) {
                rightStack = rightStack == null ? recipe.output2().copy()
                        : new MaterialStack(rightStack.material, rightStack.amount + recipe.output2().amount);
            }
            for (int i = 0; i < recipe.byproducts().length; i++) {
                ItemStack byproduct = recipe.byproducts()[i].copy();
                ItemStack slot = inventory.getStackInSlot(15 + i);
                if (slot.isEmpty()) inventory.setStackInSlot(15 + i, byproduct);
                else {
                    ItemStack merged = slot.copy();
                    merged.grow(byproduct.getCount());
                    inventory.setStackInSlot(15 + i, merged);
                }
            }
            tanks[3].setFill(tanks[3].getFill() - 100);
            inventory.extractItem(14, 1, false);
            setChanged();
        }
    }

    /** Расплавы выливаются наружу, как в оригинале: два жёлоба по бокам корпуса. */
    private void pourMetals() {
        Direction dir = getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING).getOpposite();
        if (leftStack != null) {
            leftStack = pour(leftStack, dir);
        }
        if (rightStack != null) {
            rightStack = pour(rightStack, dir);
        }
    }

    @Nullable
    private MaterialStack pour(MaterialStack stack, Direction dir) {
        java.util.List<MaterialStack> single = new java.util.ArrayList<>();
        single.add(stack);
        net.minecraft.world.phys.Vec3[] impact = new net.minecraft.world.phys.Vec3[]{net.minecraft.world.phys.Vec3.ZERO};
        com.hbm.util.CrucibleUtil.pourFullStack(level,
                worldPosition.getX() + 0.5D + dir.getStepX() * 5.875D,
                worldPosition.getY() + 2D,
                worldPosition.getZ() + 0.5D + dir.getStepZ() * 5.875D,
                6, true, single, MaterialShapes.NUGGET.q(3) * Math.max(getCycleCount(), 1), impact);
        return stack.amount <= 0 ? null : stack;
    }

    public int getCycleCount() {
        int overdrive = upgradeManager.getLevel(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.OVERDRIVE);
        return Math.min(1 + overdrive * 2, 7);
    }

    public int getDurationFluid() {
        var recipe = com.hbm.inventory.recipes.ElectrolyserFluidRecipes.get(tanks[0].getTankType());
        return duration(recipe == null ? 100 : recipe.duration());
    }

    public int getDurationMetal() {
        var recipe = com.hbm.inventory.recipes.ElectrolyserMetalRecipes.getRecipe(inventory.getStackInSlot(14));
        return duration(recipe == null ? 600 : recipe.duration());
    }

    private int duration(int base) {
        int speed = upgradeManager.getLevel(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.SPEED)
                - Math.min(upgradeManager.getLevel(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.POWER), 1);
        return (int) Math.ceil(base * Math.max(1F - 0.25F * speed, 0.2F));
    }

    @Override
    public void load(@NotNull CompoundTag nbt) {
        super.load(nbt);
        inventory.deserializeNBT(nbt.getCompound("inventory"));
        power = nbt.getLong("power");
        lastSelectedGUI = nbt.contains("lastSelectedGUI") ? nbt.getInt("lastSelectedGUI") : 1;
        progressFluid = nbt.getInt("progressFluid");
        progressOre = nbt.getInt("progressOre");
        for (int i = 0; i < tanks.length; i++) tanks[i].readFromNBT(nbt, "t" + i);
        leftStack = readMaterial(nbt, "left");
        rightStack = readMaterial(nbt, "right");
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag nbt) {
        super.saveAdditional(nbt);
        nbt.put("inventory", inventory.serializeNBT());
        nbt.putLong("power", power);
        nbt.putInt("lastSelectedGUI", lastSelectedGUI);
        nbt.putInt("progressFluid", progressFluid);
        nbt.putInt("progressOre", progressOre);
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(nbt, "t" + i);
        writeMaterial(nbt, "left", leftStack);
        writeMaterial(nbt, "right", rightStack);
    }

    private static MaterialStack readMaterial(CompoundTag nbt, String key) {
        if (!nbt.contains(key)) return null;
        CompoundTag tag = nbt.getCompound(key);
        var material = com.hbm.inventory.material.Mats.matById.get(tag.getInt("m"));
        return material == null ? null : new MaterialStack(material, tag.getInt("a"));
    }

    private static void writeMaterial(CompoundTag nbt, String key, @Nullable MaterialStack stack) {
        if (stack == null) return;
        CompoundTag tag = new CompoundTag();
        tag.putInt("m", stack.material.id);
        tag.putInt("a", stack.amount);
        nbt.put(key, tag);
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeInt(progressFluid);
        buf.writeInt(progressOre);
        for (FluidTankHBM tank : tanks) {
            buf.writeInt(Fluids.getID(tank.getTankType()));
            buf.writeInt(tank.getFill());
        }
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        progressFluid = buf.readInt();
        progressOre = buf.readInt();
        for (FluidTankHBM tank : tanks) {
            tank.setType(Fluids.fromID(buf.readInt()));
            tank.setFill(buf.readInt());
        }
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return inventoryCap.cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCap.invalidate();
        fluidCap.invalidate();
    }
}
