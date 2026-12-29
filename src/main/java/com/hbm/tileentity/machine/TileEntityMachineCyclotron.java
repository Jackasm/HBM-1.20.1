package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.api.fluid.IFluidStandardSender;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineCyclotron;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import com.hbm.inventory.recipes.CyclotronRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.ModItems;
import com.hbm.items.ModToolItems;
import net.minecraft.world.item.Item;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import java.util.HashMap;
import java.util.List;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Cyclotron: 12 слотов, энергия, охлаждение, производство и синхронизация.
 */
public class TileEntityMachineCyclotron extends TileEntityMachineBase implements IEnergyReceiver, IFluidReceiver, IFluidStandardSender, IUpgradeInfoProvider, MenuProvider {
    public static final long MAX_POWER = 100_000_000L;
    public static final long BASE_CONSUMPTION = 1_000_000L;
    public static final int DURATION = 690;
    public static final int WATER_CAPACITY = 32_000;
    public static final int SPENT_STEAM_CAPACITY = 32_000;
    public static final int ANTIMATTER_CAPACITY = 8_000;

    public final FluidTankHBM[] tanks = {
            new FluidTankHBM(Fluids.WATER.get(), WATER_CAPACITY),
            new FluidTankHBM(Fluids.SPENTSTEAM.get(), SPENT_STEAM_CAPACITY),
            new FluidTankHBM(Fluids.AMAT.get(), ANTIMATTER_CAPACITY)
    };

    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();

    public long power;
    public int progress;
    private byte plugs;

    private final ItemStackHandler inventory = new ItemStackHandler(12) {
        @Override protected void onContentsChanged(int slot) {
            setChanged();
            syncWithClient();
        }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot >= 6 && slot <= 8) return false;
            if (slot == 9) return stack.getItem() instanceof com.hbm.api.energy.IBatteryItem;
            if (slot == 10 || slot == 11)
                return stack.getItem() instanceof ItemMachineUpgrade upgrade
                        && (upgrade.type == UpgradeType.SPEED || upgrade.type == UpgradeType.POWER
                        || upgrade.type == UpgradeType.EFFECT);
            if (slot >= 0 && slot < 3) return isCyclotronParticle(stack);
            return slot >= 3 && slot < 6 && !isCyclotronParticle(stack);
        }
    };

    public static boolean isCyclotronParticle(ItemStack stack) {
        return stack.is(ModItems.PART_LITHIUM.get())
                || stack.is(ModItems.PART_BERYLLIUM.get())
                || stack.is(ModItems.PART_CARBON.get())
                || stack.is(ModItems.PART_COPPER.get())
                || stack.is(ModItems.PART_PLUTONIUM.get());
    }

    // Только шесть технологических входов и три выхода. Батарея/улучшения скрыты от автоматики.
    private final LazyOptional<IItemHandler> automation = LazyOptional.of(() -> new IItemHandler() {
        @Override public int getSlots() { return 9; }
        @Override public @NotNull ItemStack getStackInSlot(int slot) {
            return slot >= 0 && slot < 9 ? inventory.getStackInSlot(slot) : ItemStack.EMPTY;
        }
        @Override public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return slot >= 0 && slot < 6 ? inventory.insertItem(slot, stack, simulate) : stack;
        }
        @Override public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= 6 && slot < 9 && amount > 0
                    ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
        @Override public int getSlotLimit(int slot) {
            return slot >= 0 && slot < 9 ? inventory.getSlotLimit(slot) : 0;
        }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot >= 0 && slot < 6 && inventory.isItemValid(slot, stack);
        }
    });

    public TileEntityMachineCyclotron(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_CYCLOTRON.get(), pos, state);
    }

    public IItemHandler getInventory() { return inventory; }
    public boolean canPlayerAccessInventory(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5,
                        worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64.0;
    }
    @Override public @NotNull Component getDisplayName() {
        return Component.translatable("container.cyclotron");
    }
    @Override public @Nullable AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory,
                                                                  @NotNull Player player) {
        return new ContainerMachineCyclotron(id, inventory, this);
    }
    public int getSpeed() { return speedForLevel(upgradeManager.getLevel(UpgradeType.SPEED)); }
    public int getConsumption() { return consumptionForLevel(upgradeManager.getLevel(UpgradeType.POWER)); }
    public int getCoolantConsumption() {
        return coolantForLevels(upgradeManager.getLevel(UpgradeType.EFFECT),
                upgradeManager.getLevel(UpgradeType.SPEED));
    }

    @Override public boolean canProvideInfo(UpgradeType type, int level, boolean extendedInfo) {
        return getValidUpgrades().containsKey(type);
    }
    @Override public void provideInfo(UpgradeType type, int level, List<Component> info, boolean extendedInfo) {
        info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.MACHINE_CYCLOTRON.get()));
        if (type == UpgradeType.SPEED)
            info.add(Component.literal("Speed: x" + speedForLevel(level)).withStyle(ChatFormatting.GREEN));
        else if (type == UpgradeType.POWER)
            info.add(Component.literal("Consumption: " + consumptionForLevel(level) + " HE/t")
                    .withStyle(ChatFormatting.GREEN));
        else if (type == UpgradeType.EFFECT)
            info.add(Component.literal("Cooling: " + coolantForLevels(level, 0) + " mB/t at base speed")
                    .withStyle(ChatFormatting.GREEN));
    }
    @Override public HashMap<UpgradeType, Integer> getValidUpgrades() {
        HashMap<UpgradeType, Integer> valid = new HashMap<>();
        valid.put(UpgradeType.SPEED, 3);
        valid.put(UpgradeType.POWER, 3);
        valid.put(UpgradeType.EFFECT, 3);
        return valid;
    }

    // Формулы из оригинала 1.7.10. Уровни пока передаются явно,
    // пока не интегрирован UpgradeManagerNT.
    public static int speedForLevel(int speedLevel) {
        return Math.max(1, Math.min(4, speedLevel + 1));
    }
    public static int consumptionForLevel(int powerLevel) {
        return (int) BASE_CONSUMPTION - 100_000 * Math.max(0, Math.min(3, powerLevel));
    }
    public static int coolantForLevels(int effectLevel, int speedLevel) {
        int effect = Math.max(0, Math.min(3, effectLevel));
        return (500 / (effect + 1)) * speedForLevel(speedLevel);
    }

    public boolean hasCoolantForTick(int effectLevel, int speedLevel) {
        int amount = coolantForLevels(effectLevel, speedLevel);
        return tanks[0].getFill() >= amount
                && tanks[1].getFill() + amount <= tanks[1].getMaxFill();
    }

    public void convertCoolant(int effectLevel, int speedLevel) {
        int amount = coolantForLevels(effectLevel, speedLevel);
        if (!hasCoolantForTick(effectLevel, speedLevel)) return;
        tanks[0].setFill(tanks[0].getFill() - amount);
        tanks[1].setFill(tanks[1].getFill() + amount);
        setChanged();
        syncWithClient();
    }

    private final LazyOptional<IFluidHandler> fluidHandler = LazyOptional.of(() -> new IFluidHandler() {
        @Override public int getTanks() { return 3; }
        @Override public @NotNull FluidStack getFluidInTank(int tank) {
            return tank >= 0 && tank < 3 ? tanks[tank].getFluid() : FluidStack.EMPTY;
        }
        @Override public int getTankCapacity(int tank) {
            return tank >= 0 && tank < 3 ? tanks[tank].getCapacity() : 0;
        }
        @Override public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
            return tank == 0 && tanks[0].isFluidValid(stack);
        }
        @Override public int fill(FluidStack resource, FluidAction action) {
            int filled = tanks[0].fill(resource, action);
            if (filled > 0 && action.execute()) { setChanged(); syncWithClient(); }
            return filled;
        }
        @Override public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) return FluidStack.EMPTY;
            for (int i = 1; i < 3; i++) {
                if (tanks[i].isFluidValid(resource)) {
                    FluidStack result = tanks[i].drain(resource, action);
                    if (!result.isEmpty() && action.execute()) { setChanged(); syncWithClient(); }
                    return result;
                }
            }
            return FluidStack.EMPTY;
        }
        @Override public @NotNull FluidStack drain(int amount, FluidAction action) {
            for (int i = 1; i < 3; i++) {
                FluidStack result = tanks[i].drain(amount, action);
                if (!result.isEmpty()) {
                    if (action.execute()) { setChanged(); syncWithClient(); }
                    return result;
                }
            }
            return FluidStack.EMPTY;
        }
    });
    // HBM fluid network API: proxy ports delegate these methods to the core.
    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return type == Fluids.WATER.get() || type == Fluids.SPENTSTEAM.get() || type == Fluids.AMAT.get();
    }

    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tanks[1], tanks[2]}; }

    @Override public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0) return;
        IFluidStandardSender.super.useUpFluid(type, pressure, amount);
        setChanged();
    }

    @Override public FluidTankHBM[] getAllTanks() { return tanks; }

    @Override public long getDemand(FluidTypeHBM type, int pressure) {
        return type == Fluids.WATER.get() && pressure == 0
                ? Math.max(0, tanks[0].getMaxFill() - tanks[0].getFill()) : 0;
    }

    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0 || type != Fluids.WATER.get() || pressure != 0) return amount;
        int accepted = (int) Math.min(amount, getDemand(type, pressure));
        if (accepted > 0) {
            tanks[0].setFill(tanks[0].getFill() + accepted);
            setChanged();
            syncWithClient();
        }
        return amount - accepted;
    }

    public static Item getItemForPlug(int index) {
        return switch (index) {
            case 0 -> ModItems.POWDER_BALEFIRE.get();
            case 1 -> ModItems.BOOK_OF_.get();
            case 2 -> ModToolItems.DIAMOND_GAVEL.get();
            case 3 -> ModItems.COIN_MASKMAN.get();
            default -> null;
        };
    }

    public boolean getPlug(int index) { return index >= 0 && index < 4 && (plugs & (1 << index)) != 0; }
    public void setPlug(int index) {
        if (index < 0 || index >= 4 || getPlug(index)) return;
        plugs = (byte) (plugs | (1 << index));
        setChanged();
        syncWithClient();
    }

    @Override public AABB getRenderBoundingBox() {
        BlockPos pos = getBlockPos();
        return new AABB(pos.getX() - 2, pos.getY(), pos.getZ() - 2,
                pos.getX() + 3, pos.getY() + 4, pos.getZ() + 3);
    }

    public void clientTick() { }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityMachineCyclotron tile) {
        if (level.isClientSide) return;
        tile.upgradeManager.checkSlots(tile, tile.inventory, 10, 11);
        long oldPower = tile.power;
        tile.power = Library.chargeTEFromItems(tile.inventory, 9, tile.power, MAX_POWER);
        // Подписка на сети должна обновляться каждый тик, как у остальных
        // мультиблоков (например, сборочной машины). После перестройки
        // кабеля/сети ожидание 20 тиков может оставлять устаревшее подключение.
        for (Library.PosDir connection : tile.getPortConnections()) {
            tile.trySubscribe(level, connection.pos(), connection.dir());
            tile.trySubscribe(Fluids.WATER.get(), level, connection.pos(), connection.dir());
            if (tile.tanks[1].getFill() > 0)
                tile.tryProvide(tile.tanks[1], level, connection.pos(), connection.dir());
            if (tile.tanks[2].getFill() > 0)
                tile.tryProvide(tile.tanks[2], level, connection.pos(), connection.dir());
        }
        int previousProgress = tile.progress;
        if (tile.canProcess()) {
            tile.progress += tile.getSpeed();
            tile.power -= tile.getConsumption();
            tile.convertCoolant(tile.upgradeManager.getLevel(UpgradeType.EFFECT),
                    tile.upgradeManager.getLevel(UpgradeType.SPEED));
            if (tile.progress >= DURATION) {
                tile.process();
                tile.progress = 0;
            }
        } else {
            tile.progress = 0;
        }
        if (oldPower != tile.power || previousProgress != tile.progress) {
            tile.setChanged();
        }
        // GUI читает поля непосредственно из клиентской BlockEntity.
        // sendBlockUpdated не заменяет регулярную синхронизацию через BufPacket:
        // энергию может менять сеть через IEnergyReceiver.setPower() между тиками.
        // networkPackNT сравнивает сериализованные поля и рассылает их при
        // изменениях (с периодическим обновлением раз в 20 тиков).
        tile.networkPackNT(25);
    }

    private boolean canProcess() {
        if (power < getConsumption()) return false;
        if (!hasCoolantForTick(upgradeManager.getLevel(UpgradeType.EFFECT),
                upgradeManager.getLevel(UpgradeType.SPEED))) return false;
        for (int i = 0; i < 3; i++) {
            CyclotronRecipes.Result recipe = CyclotronRecipes.getOutput(
                    inventory.getStackInSlot(i + 3), inventory.getStackInSlot(i));
            if (recipe != null && canFit(i + 6, recipe.output())) return true;
        }
        return false;
    }

    private boolean canFit(int slot, ItemStack result) {
        ItemStack current = inventory.getStackInSlot(slot);
        if (result.isEmpty()) return false;
        int limit = Math.min(inventory.getSlotLimit(slot), result.getMaxStackSize());
        if (current.isEmpty()) return result.getCount() <= limit;
        return ItemStack.isSameItemSameTags(current, result)
                && current.getCount() + result.getCount() <= limit;
    }

    private void process() {
        for (int i = 0; i < 3; i++) {
            CyclotronRecipes.Result recipe = CyclotronRecipes.getOutput(
                    inventory.getStackInSlot(i + 3), inventory.getStackInSlot(i));
            if (recipe == null || !canFit(i + 6, recipe.output())) continue;
            ItemStack current = inventory.getStackInSlot(i + 6);
            ItemStack output = recipe.output().copy();
            if (!current.isEmpty()) output.setCount(current.getCount() + output.getCount());
            inventory.setStackInSlot(i + 6, output);
            inventory.extractItem(i, 1, false);
            inventory.extractItem(i + 3, 1, false);
            tanks[2].setFill(Math.min(tanks[2].getMaxFill(),
                    tanks[2].getFill() + recipe.antimatter()));
        }
        setChanged();
        syncWithClient();
    }

    private void syncWithClient() {
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    @Override public long getPower() { return Math.max(0L, Math.min(power, MAX_POWER)); }
    @Override public void setPower(long value) {
        power = Math.max(0L, Math.min(value, MAX_POWER));
        setChanged();
    }
    @Override public long getMaxPower() { return MAX_POWER; }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putLong("power", power);
        tag.putInt("progress", progress);
        tag.putByte("plugs", plugs);
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(tag, "t" + i);
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        CompoundTag saved = tag.getCompound("inventory").copy();
        saved.putInt("Size", 12);
        inventory.deserializeNBT(saved);
        power = Math.max(0L, Math.min(tag.getLong("power"), MAX_POWER));
        progress = Math.max(0, Math.min(tag.getInt("progress"), DURATION));
        plugs = (byte) (tag.getByte("plugs") & 15);
        for (int i = 0; i < tanks.length; i++) {
            if (tag.contains("t" + i + "_type")) tanks[i].readFromNBT(tag, "t" + i);
        }
    }
    @Override public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }
    @Override public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) load(packet.getTag());
    }
    @Override public void handleUpdateTag(CompoundTag tag) { load(tag); }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeInt(progress);
        buf.writeByte(plugs);
        for (FluidTankHBM tank : tanks) tank.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        progress = buf.readInt();
        plugs = buf.readByte();
        for (FluidTankHBM tank : tanks) tank.deserialize(buf);
    }

    public void dropInventoryItems(Level level, BlockPos pos) {
        if (level.isClientSide) return;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            // Извлекаем предметы из хранилища, а не просто копируем их в мир:
            // повторный вызов дропа не должен создавать дубликаты.
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            ItemStack dropped = stack.copy();
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), dropped);
        }
    }
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return automation.cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER) return fluidHandler.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() {
        super.invalidateCaps();
        automation.invalidate();
        fluidHandler.invalidate();
    }
}
