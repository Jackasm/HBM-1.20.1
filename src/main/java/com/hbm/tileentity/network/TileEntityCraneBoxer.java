package com.hbm.tileentity.network;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.interfaces.IControlReceiver;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import com.hbm.inventory.container.ContainerCraneBoxer;
import net.minecraft.core.Direction;
import com.hbm.blocks.network.BlockConveyor;
import com.hbm.entity.item.EntityMovingPackage;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * HBM boxer: 21 inventory slots and four package trigger modes.
 * Packaging is transactional: stacks are removed only after entity spawn succeeds.
 */
public class TileEntityCraneBoxer extends TileEntityCraneBase implements IControlReceiver, MenuProvider {
    public static final int MODE_4 = 0, MODE_8 = 1, MODE_16 = 2, MODE_REDSTONE = 3;
    private int mode;
    private boolean lastRedstone;
    private final ItemStackHandler inventory = new ItemStackHandler(21) {
        @Override protected void onContentsChanged(int slot) { notifyDirectionChanged(); }
    };

    private LazyOptional<net.minecraftforge.items.IItemHandler> itemCapability = LazyOptional.of(() -> inventory);

    public TileEntityCraneBoxer(BlockPos pos, BlockState state) {
        super(ModTileEntity.CRANE_BOXER.get(), pos, state);
    }

    @Override public Component getDisplayName() { return Component.translatable("container.craneBoxer"); }

    @Override public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new ContainerCraneBoxer(id, playerInventory, this);
    }

    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap,
            @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
    }

    @Override public void reviveCaps() {
        super.reviveCaps();
        itemCapability = LazyOptional.of(() -> inventory);
    }

    public ItemStackHandler inventory() { return inventory; }
    public int mode() { return mode; }
    public boolean lastRedstone() { return lastRedstone; }

    public int requiredFullStacks() {
        return switch (mode) { case MODE_4 -> 4; case MODE_8 -> 8; case MODE_16 -> 16; default -> 0; };
    }

    public boolean readyToPackage() {
        if (mode == MODE_REDSTONE) return false;
        int count = 0;
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getCount() == stack.getMaxStackSize()) count++;
        }
        return count >= requiredFullStacks();
    }

    public static void serverTick(net.minecraft.world.level.Level level, BlockPos pos,
            BlockState state, TileEntityCraneBoxer boxer) {
        if (level.isClientSide) return;
        boolean powered = level.hasNeighborSignal(pos);
        boolean pulse = powered && !boxer.lastRedstone;
        boxer.updateRedstoneState(powered);
        if (boxer.mode == MODE_REDSTONE) {
            if (pulse) boxer.packageStacks(false, 21);
        } else if (level.getGameTime() % 2 == 0 && boxer.readyToPackage()) {
            boxer.packageStacks(true, boxer.requiredFullStacks());
        }
    }

    private void packageStacks(boolean fullOnly, int maximum) {
        if (level == null || level.isClientSide) return;
        Direction output = directions().output();
        BlockPos target = worldPosition.relative(output);
        if (!level.hasChunkAt(target)
                || !(level.getBlockState(target).getBlock() instanceof BlockConveyor)) return;
        if (!level.getEntitiesOfClass(EntityMovingPackage.class,
                new net.minecraft.world.phys.AABB(target)).isEmpty()) return;
        List<ItemStack> packed = new ArrayList<>();
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < inventory.getSlots() && packed.size() < maximum; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.isEmpty() || (fullOnly && stack.getCount() != stack.getMaxStackSize())) continue;
            packed.add(stack.copy());
            slots.add(i);
        }
        if (packed.size() < (fullOnly ? maximum : 1)) return;
        EntityMovingPackage moving = new EntityMovingPackage(level, Vec3.atCenterOf(target), packed);
        if (!level.addFreshEntity(moving)) return;
        for (int slot : slots) inventory.setStackInSlot(slot, ItemStack.EMPTY);
        notifyDirectionChanged();
    }

    public void updateRedstoneState(boolean powered) {
        if (lastRedstone != powered) {
            lastRedstone = powered;
            notifyDirectionChanged();
        }
    }

    @Override public boolean hasPermission(Player player) {
        return level != null && player.level() == level && !isRemoved()
                && player.distanceToSqr(worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
    }

    @Override public void receiveControl(CompoundTag data) {
        if (level == null || level.isClientSide) return;
        if (data.contains("toggle")) {
            mode = (mode + 1) % 4;
            notifyDirectionChanged();
        }
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("BoxerInventory", inventory.serializeNBT());
        tag.putInt("mode", mode);
        tag.putBoolean("lastRedstone", lastRedstone);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("BoxerInventory", 10)) inventory.deserializeNBT(tag.getCompound("BoxerInventory"));
        mode = Math.max(0, Math.min(3, tag.getInt("mode")));
        lastRedstone = tag.getBoolean("lastRedstone");
    }
}
