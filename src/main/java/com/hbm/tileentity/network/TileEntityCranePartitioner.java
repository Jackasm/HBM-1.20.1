package com.hbm.tileentity.network;

import com.hbm.blocks.network.BlockConveyor;
import com.hbm.blocks.network.CranePartitioner;
import com.hbm.entity.item.EntityConveyorItem;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * HBM partitioner: slots 0..44 hold crystallizer inputs, slots 45..89
 * hold rejected/overflow items. Batch emission uses recipe input amounts.
 */
public class TileEntityCranePartitioner extends BlockEntity {
    public static final int SLOT_COUNT = 45;
    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT * 2) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot >= SLOT_COUNT || CrystallizerRecipes.getAmount(stack) > 0;
        }
    };
    /**
     * Upstream exposes all 90 slots to automation but only allows extraction
     * from slots 45..89 (declog). The first 45 slots are recipe-only inputs.
     */
    private final IItemHandler sidedInventory = new IItemHandler() {
        @Override public int getSlots() { return inventory.getSlots(); }
        @Override public @NotNull ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }
        @Override public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            if (slot >= SLOT_COUNT) return stack;
            return inventory.insertItem(slot, stack, simulate);
        }
        @Override public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < SLOT_COUNT ? ItemStack.EMPTY : inventory.extractItem(slot, amount, simulate);
        }
        @Override public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot < SLOT_COUNT && inventory.isItemValid(slot, stack);
        }
    };
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.of(() -> sidedInventory);

    public TileEntityCranePartitioner(BlockPos pos, BlockState state) {
        super(ModTileEntity.CRANE_PARTITIONER.get(), pos, state);
    }

    public ItemStackHandler inventory() { return inventory; }

    /** Only accept conveyor items from the rear; never silently void remainders. */
    public ItemStack receiveFromConveyor(Direction incomingFace, ItemStack offered) {
        if (level == null || level.isClientSide || offered.isEmpty()) return offered;
        Direction forward = getBlockState().getValue(CranePartitioner.FACING);
        if (incomingFace != forward.getOpposite()) return offered;
        int start = CrystallizerRecipes.getAmount(offered) > 0 ? 0 : SLOT_COUNT;
        ItemStack remainder = offered.copy();
        for (int i = start; i < start + SLOT_COUNT && !remainder.isEmpty(); i++)
            remainder = inventory.insertItem(i, remainder, false);
        // Upstream drops the portion that cannot fit into either queue.
        // Only consume the moving item after the drop entity was spawned.
        if (!remainder.isEmpty()) {
            ItemEntity dropped = new ItemEntity(level,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, remainder.copy());
            if (level.addFreshEntity(dropped)) return ItemStack.EMPTY;
        }
        return remainder;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityCranePartitioner tile) {
        if (level.isClientSide || level.getGameTime() % 2 != 0) return;
        Direction forward = state.getValue(CranePartitioner.FACING);
        BlockPos output = pos.relative(forward);
        if (!level.hasChunkAt(output) || !(level.getBlockState(output).getBlock() instanceof BlockConveyor)) return;
        if (!level.getEntitiesOfClass(EntityConveyorItem.class, new AABB(output)).isEmpty()) return;

        List<Integer> sorted = new ArrayList<>();
        for (int i = 0; i < SLOT_COUNT; i++)
            if (!tile.inventory.getStackInSlot(i).isEmpty()) sorted.add(i);
        sorted.sort(Comparator.comparingInt(i -> tile.inventory.getStackInSlot(i).getCount()));
        for (int slot : sorted) {
            ItemStack stored = tile.inventory.getStackInSlot(slot);
            int amount = CrystallizerRecipes.getAmount(stored);
            if (amount <= 0) amount = stored.getCount();
            if (stored.getCount() < amount) continue;
            ItemStack batch = stored.copyWithCount(amount);
            EntityConveyorItem moving = new EntityConveyorItem(level, Vec3.atCenterOf(output), batch);
            if (level.addFreshEntity(moving)) tile.inventory.extractItem(slot, amount, false);
            break;
        }
    }

    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
    }

    @Override public void reviveCaps() {
        super.reviveCaps();
        itemCapability = LazyOptional.of(() -> sidedInventory);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("PartitionerInventory", inventory.serializeNBT());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("PartitionerInventory", 10))
            inventory.deserializeNBT(tag.getCompound("PartitionerInventory"));
    }
}
