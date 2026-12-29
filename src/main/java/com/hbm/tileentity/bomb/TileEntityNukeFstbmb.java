package com.hbm.tileentity.bomb;

import com.hbm.inventory.container.ContainerNukeFstbmb;
import com.hbm.items.ModItems;
import com.hbm.blocks.bomb.BlockNukeFstbmb;
import com.hbm.sound.ModSounds;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;

public class TileEntityNukeFstbmb extends BlockEntity implements net.minecraft.world.Container, net.minecraft.world.MenuProvider {

    private final NonNullList<ItemStack> slots = NonNullList.withSize(2, ItemStack.EMPTY);

    public static final int MAX_SECONDS = 999;
    private static final int DEFAULT_TICKS = 900 * 20;

    private int remainingTicks = DEFAULT_TICKS;
    private boolean started;

    public TileEntityNukeFstbmb(BlockPos pos, BlockState state) {
        super(ModTileEntity.NUKE_FSTBMB.get(), pos, state);
    }

    public boolean acceptsComponent(int slot, ItemStack stack) {
        return switch (slot) {
            case 0 -> stack.is(ModItems.EGG_BALEFIRE.get());
            case 1 -> stack.is(ModItems.BATTERY_SPARK.get()) || stack.is(ModItems.BATTERY_TRIXITE.get());
            default -> false;
        };
    }

    public boolean isReady() {
        return acceptsComponent(0, slots.get(0)) && acceptsComponent(1, slots.get(1));
    }

    public boolean isStarted() {
        return started;
    }

    public int remainingTicks() {
        return remainingTicks;
    }

    public boolean startCountdown(int seconds) {
        if (!(level instanceof ServerLevel serverLevel) || started || !isReady()
                || seconds < 0 || seconds > MAX_SECONDS) return false;
        if (seconds > 0) remainingTicks = seconds * 20;
        started = true;
        setChanged();
        serverLevel.playSound(null, worldPosition, ModSounds.FSTBMB_START.get(), SoundSource.BLOCKS, 5.0F, 1.0F);
        return true;
    }

    public void tickCountdown() {
        if (!started || !(level instanceof ServerLevel serverLevel)) return;
        if (!isReady()) {
            started = false;
            setChanged();
            return;
        }
        remainingTicks--;
        setChanged();
        if (remainingTicks <= 0) {
            if (getBlockState().getBlock() instanceof BlockNukeFstbmb bomb) bomb.explode(serverLevel, worldPosition);
        } else if (remainingTicks % 20 == 0) {
            serverLevel.playSound(null, worldPosition, ModSounds.FSTBMB_PING.get(), SoundSource.BLOCKS, 5.0F, 1.0F);
        }
    }

    public void clearSlots() {
        Collections.fill(slots, ItemStack.EMPTY);
        setChanged();
    }

    // === MenuProvider ===

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.hbm.nuke_fstbmb");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return new ContainerNukeFstbmb(id, inv, this);
    }

    // === Container ===

    @Override public int getContainerSize() { return slots.size(); }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : slots) if (!s.isEmpty()) return false;
        return true;
    }

    @Override public @NotNull ItemStack getItem(int slot) { return slots.get(slot); }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack s = ContainerHelper.removeItem(slots, slot, amount);
        if (!s.isEmpty()) setChanged();
        return s;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(slots, slot);
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        slots.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }

    @Override public int getMaxStackSize() { return 1; }
    @Override public boolean canPlaceItem(int slot, @NotNull ItemStack stack) { return false; }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return level != null
                && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64.0;
    }

    @Override public void clearContent() { clearSlots(); }

    // === NBT ===

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        ContainerHelper.loadAllItems(tag, slots);
        remainingTicks = tag.contains("RemainingTicks") ? Mth.clamp(tag.getInt("RemainingTicks"), 1, MAX_SECONDS * 20) : DEFAULT_TICKS;
        started = tag.getBoolean("Started");
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, slots);
        tag.putInt("RemainingTicks", remainingTicks);
        tag.putBoolean("Started", started);
    }

    // === Рендер ===

    @Override
    public @NotNull AABB getRenderBoundingBox() {
        return new AABB(
                worldPosition.getX() - 1, worldPosition.getY() - 1, worldPosition.getZ() - 1,
                worldPosition.getX() + 2, worldPosition.getY() + 2, worldPosition.getZ() + 2
        );
    }
}