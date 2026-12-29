package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.inventory.container.ContainerMachineEPress;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import java.util.HashMap;
import java.util.List;
import com.hbm.items.machine.ItemStamp;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.RefStrings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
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

import javax.annotation.Nonnull;

import static com.hbm.util.ResLocation.ResLocation;

public class TileEntityMachineEPress extends TileEntityMachineBase implements MenuProvider, IEnergyReceiver, IUpgradeInfoProvider, com.hbm.blocks.ICraftingMachine {
    @Override public com.hbm.inventory.recipes.RecipeType getRecipeType() { return com.hbm.inventory.recipes.RecipeType.PRESS; }


    public int speed = 0;
    public static final int maxSpeed = 400;
    public static final int progressAtMax = 25;
    public long power = 0;
    // Значения энергопотребления соответствуют оригинальному электрическому прессу 1.7.10.
    public static final long maxPower = 50_000;
    public static final long powerPerTick = 100;
    public int press = 0;
    public static final int maxPress = 200;
    boolean isRetracting = false;
    private int delay = 0;
    private boolean wasIdle = true;

    // ========== КЛИЕНТСКИЕ ПОЛЯ ДЛЯ ИНТЕРПОЛЯЦИИ ==========
    // Для хранения клиентских данных интерполяции
    private InterpolationData interpolationData;

    // Внутренний класс для клиентских данных
    private static class InterpolationData {
        double renderPress = 0;
        double lastPress = 0;
        int syncPress = 0;
        int turnProgress = 0;

        public void update() {
            lastPress = renderPress;

            if (turnProgress > 0) {
                renderPress = renderPress + ((syncPress - renderPress) / (double) turnProgress);
                turnProgress--;
            } else {
                renderPress = syncPress;
            }
        }

        public double getInterpolatedPress(float partialTicks) {
            return lastPress + (renderPress - lastPress) * partialTicks;
        }
    }

    // ========== ГЕТТЕР ДЛЯ РЕНДЕРЕРА ==========
    public double getInterpolatedPress(float partialTicks) {
        if (level != null && level.isClientSide()) {
            // Инициализируем данные, если их нет
            if (interpolationData == null) {
                interpolationData = new InterpolationData();
                interpolationData.syncPress = press;
                interpolationData.renderPress = press;
                interpolationData.lastPress = press;
            }

            // Синхронизируем с серверным значением
            if (press != interpolationData.syncPress) {
                interpolationData.syncPress = press;
                interpolationData.turnProgress = 2;
            }

            return interpolationData.getInterpolatedPress(partialTicks);
        }
        return press; // На сервере возвращаем простое значение
    }

    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();

    private final ItemStackHandler inventory = new ItemStackHandler(5) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide) {
                syncWithClient();
            }
        }

        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            return switch(slot) {
                case 0 -> stack.getItem() instanceof com.hbm.api.energy.IBatteryItem;
                case 1 -> stack.getItem() instanceof ItemStamp;
                case 2 -> true;
                case 3 -> false;
                case 4 -> stack.getItem() instanceof ItemMachineUpgrade upgrade
                        && upgrade.type == UpgradeType.SPEED;
                default -> super.isItemValid(slot, stack);
            };
        }
    };

    private int clientPowerPercent = 0;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch(index) {
                case 0 -> speed;
                case 1 -> level != null && level.isClientSide ? clientPowerPercent : (int) (power * 100 / maxPower);
                case 2 -> press;
                case 3 -> isRetracting ? 1 : 0;
                case 4 -> delay;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch(index) {
                case 0 -> speed = value;
                case 1 -> clientPowerPercent = value;
                case 2 -> press = value;
                case 3 -> isRetracting = value == 1;
                case 4 -> delay = value;
            }
            setChanged();
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    // Сторонняя автоматизация повторяет оригинал: ввод штампа/сырья, вывод результата.
    // Слоты питания и улучшения не выставляем наружу.
    private final LazyOptional<IItemHandler> inventoryHandler = LazyOptional.of(() -> new IItemHandler() {
        @Override public int getSlots() { return 3; }
        private int actualSlot(int slot) { return slot + 1; }
        @Override public @NotNull ItemStack getStackInSlot(int slot) {
            return slot >= 0 && slot < 3 ? inventory.getStackInSlot(actualSlot(slot)) : ItemStack.EMPTY;
        }
        @Override public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            if (slot < 0 || slot > 1 || stack.isEmpty()) return stack;
            return inventory.insertItem(actualSlot(slot), stack, simulate);
        }
        @Override public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 2 || amount <= 0) return ItemStack.EMPTY;
            return inventory.extractItem(3, amount, simulate);
        }
        @Override public int getSlotLimit(int slot) {
            return slot >= 0 && slot < 3 ? inventory.getSlotLimit(actualSlot(slot)) : 0;
        }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot >= 0 && slot < 2 && inventory.isItemValid(actualSlot(slot), stack);
        }
    });

    public TileEntityMachineEPress(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_EPRESS.get(), pos, state);
    }


    public void clientTick() {
        if (level != null && level.isClientSide()) {
            if (interpolationData == null) {
                interpolationData = new InterpolationData();
                interpolationData.syncPress = press;
                interpolationData.renderPress = press;
                interpolationData.lastPress = press;
            }

            interpolationData.update();

            // Синхронизируем с серверным значением
            if (press != interpolationData.syncPress) {
                interpolationData.syncPress = press;
                interpolationData.turnProgress = 2;
            }
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }



    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null) {
            CompoundTag tag = pkt.getTag();
            load(tag);

            // Обновляем интерполяцию при получении данных с сервера
            if (level != null && level.isClientSide()) {
                if (interpolationData == null) {
                    interpolationData = new InterpolationData();
                }
                interpolationData.syncPress = press;
                interpolationData.turnProgress = 2;
            }
        }
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    public void syncWithClient() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 2);
            setChanged();
        }
    }

    public static void serverTick(Level level, BlockPos ignoredPos, BlockState ignoredState, TileEntityMachineEPress press) {
        if(!level.isClientSide) {
            press.updateServer();
        }
    }

    private void updateServer() {

        long oldPower = power;
        int oldSpeed = speed;
        int oldPress = press;
        boolean oldRetracting = isRetracting;
        power = Library.chargeTEFromItems(inventory, 0, power, maxPower);
        boolean canProcess = canProcess();
        upgradeManager.checkSlots(this, inventory, 4, 4);
        int upgradeSpeed = 1 + upgradeManager.getLevel(UpgradeType.SPEED);
        if (level.getGameTime() % 20 == 0) {
            for (Direction direction : Direction.values()) {
                trySubscribe(level, worldPosition.relative(direction), direction);
            }
        }

        // В оригинале 1.7.10 нет разгона: при отсутствии улучшений скорость фиксирована.
        // Скорость определяется уровнем SPEED-улучшения, без механики разгона.
        boolean active = canProcess || isRetracting || delay > 0;
        speed = active && power >= powerPerTick ? maxSpeed : 0;
        if (active && power >= powerPerTick) {
            power -= powerPerTick;
            if (delay <= 0) {
                // Формула оригинала: (20 или 45) * (1 + (1 + уровень SPEED) / 4).
                int stampSpeed = (int) ((isRetracting ? 20 : 45) * (1D + upgradeSpeed / 4D));
                if (isRetracting) {
                    press -= stampSpeed;
                    if (press <= 0) {
                        press = 0;
                        isRetracting = false;
                        delay = 6 - upgradeSpeed;
                    }
                } else if (canProcess) {
                    press += stampSpeed;
                    if (press >= maxPress) {
                        completeOperation();
                        isRetracting = true;
                        delay = 6 - upgradeSpeed;
                    }
                } else if (press > 0) {
                    isRetracting = true;
                }
            } else {
                delay--;
            }
        }
        wasIdle = !active;

        if (oldPower != power || oldSpeed != speed || oldPress != press || oldRetracting != isRetracting) {
            if (oldSpeed != speed || oldPress != press || oldRetracting != isRetracting
                    || oldPower / 1000 != power / 1000) syncWithClient();
            setChanged();
        }
        networkPackNT(25);
    }

    @Override
    public boolean canProvideInfo(UpgradeType type, int level, boolean extendedInfo) {
        return type == UpgradeType.SPEED;
    }

    @Override
    public void provideInfo(UpgradeType type, int level, List<Component> info, boolean extendedInfo) {
        info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.MACHINE_EPRESS.get()));
        if (type == UpgradeType.SPEED) {
            info.add(Component.translatable(KEY_DELAY, "-" + (50 * level / 3) + "%")
                    .withStyle(ChatFormatting.GREEN));
        }
    }

    @Override
    public HashMap<UpgradeType, Integer> getValidUpgrades() {
        HashMap<UpgradeType, Integer> upgrades = new HashMap<>();
        upgrades.put(UpgradeType.SPEED, 3);
        return upgrades;
    }

    private boolean canProcess() {
        if(power < powerPerTick) {
            return false;
        }

        ItemStack stamp = inventory.getStackInSlot(1);
        ItemStack input = inventory.getStackInSlot(2);

        if(stamp.isEmpty() || input.isEmpty()) {
            return false;
        }

        ItemStack output = PressRecipes.getOutput(input, stamp);
        if(output.isEmpty()) {
            return false;
        }

        return canFitOutput(output);
    }

    private boolean canFitOutput(ItemStack output) {
        ItemStack current = inventory.getStackInSlot(3);
        return current.isEmpty() || (ItemStack.isSameItemSameTags(current, output)
                && current.getCount() + output.getCount() <= current.getMaxStackSize());
    }

    private void completeOperation() {
        ItemStack stamp = inventory.getStackInSlot(1);
        ItemStack input = inventory.getStackInSlot(2);
        ItemStack output = PressRecipes.getOutput(input, stamp);

        if(output.isEmpty() || !canFitOutput(output)) {
            return;
        }

        ItemStack currentOutput = inventory.getStackInSlot(3);
        if(currentOutput.isEmpty()) {
            inventory.setStackInSlot(3, output.copy());
        } else {
            inventory.setStackInSlot(3, currentOutput.copyWithCount(currentOutput.getCount() + output.getCount()));
        }

        ItemStack remainingInput = input.copy();
        remainingInput.shrink(1);
        inventory.setStackInSlot(2, remainingInput);

        if(stamp.isDamageableItem()) {
            ItemStack wornStamp = stamp.copy();
            wornStamp.setDamageValue(wornStamp.getDamageValue() + 1);
            inventory.setStackInSlot(1, wornStamp.getDamageValue() >= wornStamp.getMaxDamage()
                    ? ItemStack.EMPTY : wornStamp);
        }

        if(level != null) {
            playPressSound();
        }

        setChanged();
    }

    private void playPressSound() {
        SoundEvent soundEvent = SoundEvent.createFixedRangeEvent(
                ResLocation(RefStrings.MODID, "press.operate"),
                16.0f
        );

        if (level != null) {
            level.playSound(null, worldPosition, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    public IItemHandler getInventory() {
        return inventory;
    }

    public ContainerData getContainerData() {
        return dataAccess;
    }

    public boolean canPlayerAccessInventory(Player player) {
        if (level == null || level.getBlockEntity(worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D) <= 64.0D;
    }


    public void dropInventoryItems(Level level, BlockPos pos) {
        if (level.isClientSide) return;

        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.epress");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new ContainerMachineEPress(windowId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putInt("speed", speed);
        tag.putLong("power", power);
        tag.putInt("press", press);
        tag.putBoolean("isRetracting", isRetracting);
        tag.putInt("delay", delay);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        // Старые сохранения Electric Press содержат 4 слота. ItemStackHandler
        // восстанавливает размер из NBT, поэтому мигрируем их в новый инвентарь
        // из 5 слотов, не меняя позиции существующих предметов.
        CompoundTag savedInventory = tag.getCompound("inventory").copy();
        savedInventory.putInt("Size", 5);
        inventory.deserializeNBT(savedInventory);
        speed = tag.getInt("speed");
        power = tag.getLong("power");
        press = tag.getInt("press");
        isRetracting = tag.getBoolean("isRetracting");
        delay = tag.getInt("delay");
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return inventoryHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inventoryHandler.invalidate();
    }
    @Override public long getPower() { return Math.max(0, Math.min(power, maxPower)); }
    @Override public void setPower(long incoming) { power = Math.max(0, Math.min(incoming, maxPower)); setChanged(); }
    @Override public long getMaxPower() { return maxPower; }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeInt(speed);
        buf.writeInt(press);
        buf.writeBoolean(isRetracting);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        speed = buf.readInt();
        press = buf.readInt();
        isRetracting = buf.readBoolean();
    }

}