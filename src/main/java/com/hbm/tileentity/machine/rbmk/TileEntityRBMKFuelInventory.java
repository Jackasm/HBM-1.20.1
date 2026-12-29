package com.hbm.tileentity.machine.rbmk;

import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.inventory.container.ContainerRBMKFuelInventory;
import com.hbm.items.machine.ItemRBMKFuel;
import com.hbm.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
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

public final class TileEntityRBMKFuelInventory extends TileEntityRBMKColumn implements MenuProvider {
    public static final int BANK_SIZE = 9;
    private static final int STORAGE_SLOTS = 12;
    private static final int TRAVEL_TICKS = 200;
    private static final int PAUSE_TICKS = 40;

    private final boolean autoloader;
    private final ItemStackHandler rods;
    private final IItemHandler automation;
    private LazyOptional<IItemHandler> inventoryCap;
    private int threshold = 50;
    private int travelTicks;
    private boolean extending;
    private int pause;
    private long animationReceivedAt;

    TileEntityRBMKFuelInventory(BlockPos pos, BlockState state) {
        super(pos, state);
        autoloader = kind() == RBMKColumn.Kind.AUTOLOADER;
        rods = new ItemStackHandler(autoloader ? 2 * BANK_SIZE : STORAGE_SLOTS) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return stack.getItem() instanceof ItemRBMKFuel fuel
                        && (!autoloader || (slot < BANK_SIZE && fuel.enrichment(stack) * 100 >= threshold));
            }

            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
        automation = autoloader ? new AutoloaderAutomation() : rods;
        inventoryCap = LazyOptional.of(() -> automation);
    }

    @Override
    ItemStack takeCraneFuel() {
        return autoloader ? ItemStack.EMPTY : rods.extractItem(0, 1, false);
    }

    @Override
    boolean insertCraneFuel(ItemStack rod) {
        return !autoloader && rod.getCount() == 1 && rods.insertItem(STORAGE_SLOTS - 1, rod, false).isEmpty();
    }

    @Override
    protected void tickChannel(Level level, BlockPos pos, RBMKColumn.Kind kind) {
        if (!autoloader) {
            if (level.getGameTime() % 10 == 0) {
                for (int i = 0; i + 1 < rods.getSlots(); i++) {
                    if (rods.getStackInSlot(i).isEmpty() && !rods.getStackInSlot(i + 1).isEmpty()) {
                        rods.setStackInSlot(i, rods.getStackInSlot(i + 1));
                        rods.setStackInSlot(i + 1, ItemStack.EMPTY);
                    }
                }
            }
            return;
        }

        if (pause > 0) {
            pause--;
            setChanged();
            return;
        }
        if (extending) {
            travelTicks++;
            if (travelTicks == TRAVEL_TICKS) {
                exchangeFuel(level, pos);
                extending = false;
                pause = PAUSE_TICKS;
                playStop(level, pos);
                syncPiston();
            }
            setChanged();
        } else if (travelTicks > 0) {
            travelTicks--;
            if (travelTicks == 0) {
                pause = PAUSE_TICKS;
                playStop(level, pos);
                syncPiston();
            }
            setChanged();
        } else if (level.getGameTime() % 20 == 0) {
            TileEntityRBMKColumn channel = findChannel(level, pos);
            if (channel != null && findSlot(0, BANK_SIZE, false) >= 0
                    && findSlot(BANK_SIZE, 2 * BANK_SIZE, true) >= 0 && channel.canReplaceFuel(threshold)) {
                extending = true;
                syncPiston();
                setChanged();
            }
        }
    }

    private void exchangeFuel(Level level, BlockPos pos) {
        TileEntityRBMKColumn channel = findChannel(level, pos);
        int input = findSlot(0, BANK_SIZE, false);
        int output = findSlot(BANK_SIZE, 2 * BANK_SIZE, true);
        if (channel == null || input < 0 || output < 0 || !channel.canReplaceFuel(threshold)) {
            return;
        }
        ItemStack replacement = rods.extractItem(input, 1, false);
        rods.setStackInSlot(output, channel.replaceFuel(replacement));
    }

    private int findSlot(int start, int end, boolean empty) {
        for (int i = start; i < end; i++) {
            ItemStack stack = rods.getStackInSlot(i);
            if (empty ? stack.isEmpty() : rods.isItemValid(i, stack)) {
                return i;
            }
        }
        return -1;
    }

    @Nullable
    private static TileEntityRBMKColumn findChannel(Level level, BlockPos loader) {
        BlockPos below = loader.below();
        if (!(level.getBlockState(below).getBlock() instanceof RBMKColumn block) || !block.kind().isFuelChannel()) {
            return null;
        }
        BlockPos core = block.findCore(level, below);
        if (core != null && level.getBlockEntity(core) instanceof TileEntityRBMKColumn channel
                && core.above(channel.columnHeight()).equals(below)) {
            return channel;
        }
        return null;
    }

    private static void playStop(Level level, BlockPos pos) {
        level.playSound(null, pos, ModSounds.DOOR_WGH_STOP.get(), SoundSource.BLOCKS, 1, 1);
    }

    private void syncPiston() {
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        writeBuiltHeight(tag);
        if (autoloader) {
            tag.putInt("travelTicks", travelTicks);
            tag.putBoolean("extending", extending);
            tag.putInt("pause", pause);
        }
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        readBuiltHeight(tag);
        travelTicks = Mth.clamp(tag.getInt("travelTicks"), 0, TRAVEL_TICKS);
        extending = tag.getBoolean("extending");
        pause = Mth.clamp(tag.getInt("pause"), 0, PAUSE_TICKS);
        animationReceivedAt = level == null ? 0 : level.getGameTime();
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) {
            handleUpdateTag(packet.getTag());
        }
    }

    public float pistonPosition(float partialTick) {
        if (level == null || !level.isClientSide) {
            return travelTicks / (float) TRAVEL_TICKS;
        }
        float elapsed = Math.max(0, level.getGameTime() - animationReceivedAt + partialTick - pause);
        float position = travelTicks + (extending ? elapsed : -elapsed);
        return Mth.clamp(position / TRAVEL_TICKS, 0, 1);
    }

    public boolean isAutoloader() {
        return autoloader;
    }

    public IItemHandler inventory() {
        return rods;
    }

    public int threshold() {
        return threshold;
    }

    public boolean changeThreshold(int delta) {
        if (!autoloader || (delta != -5 && delta != 5)) {
            return false;
        }
        int value = Mth.clamp(threshold + delta, 5, 95);
        if (value == threshold) {
            return false;
        }
        threshold = value;
        setChanged();
        return true;
    }

    public boolean isUsableBy(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5) <= 64;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return new ContainerRBMKFuelInventory(windowId, inventory, this);
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction direction) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return inventoryCap.cast();
        }
        return super.getCapability(capability, direction);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        inventoryCap = LazyOptional.of(() -> automation);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        for (int i = 0; i < rods.getSlots(); i++) {
            rods.setStackInSlot(i, ItemStack.EMPTY);
        }
        ListTag items = tag.getCompound("rods").getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag entry = items.getCompound(i);
            int slot = entry.getInt("Slot");
            ItemStack stack = ItemStack.of(entry);
            if (slot >= 0 && slot < rods.getSlots() && stack.getItem() instanceof ItemRBMKFuel) {
                rods.setStackInSlot(slot, stack.copyWithCount(1));
            }
        }
        threshold = tag.contains("threshold", Tag.TAG_ANY_NUMERIC) ? Mth.clamp(tag.getInt("threshold"), 5, 95) : 50;
        travelTicks = Mth.clamp(tag.getInt("travelTicks"), 0, TRAVEL_TICKS);
        extending = tag.getBoolean("extending") && travelTicks < TRAVEL_TICKS;
        pause = Mth.clamp(tag.getInt("pause"), 0, PAUSE_TICKS);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("rods", rods.serializeNBT());
        if (autoloader) {
            tag.putInt("threshold", threshold);
            tag.putInt("travelTicks", travelTicks);
            tag.putBoolean("extending", extending);
            tag.putInt("pause", pause);
        }
    }

    private class AutoloaderAutomation implements IItemHandler {
        @Override public int getSlots() { return rods.getSlots(); }
        @Override public int getSlotLimit(int slot) { return rods.getSlotLimit(slot); }
        @Override public @NotNull ItemStack getStackInSlot(int slot) { return rods.getStackInSlot(slot); }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return travelTicks == 0 && !extending && rods.isItemValid(slot, stack);
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return isItemValid(slot, stack) ? rods.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return travelTicks == 0 && !extending && slot >= BANK_SIZE
                    ? rods.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    }
}
