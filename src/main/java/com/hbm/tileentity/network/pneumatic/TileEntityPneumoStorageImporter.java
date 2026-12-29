package com.hbm.tileentity.network.pneumatic;

import com.hbm.api.pneumatic.StackCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TileEntityPneumoStorageImporter extends TileEntityPneumaticMachineBase implements WorldlyContainer {
    private final NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
    private final int[] delay = new int[9];
    private static final int[] SLOTS = {0,1,2,3,4,5,6,7,8};

    public TileEntityPneumoStorageImporter(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override public void tick() {
        super.tick();
        StackCache cache = getCache();
        if (cache == null) return;
        for (int i = 0; i < items.size(); i++) {
            if (delay[i] > 0) { delay[i]--; continue; }
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            int count = stack.getCount();
            int left = (int)cache.addItemsAndReturnQuantity(stack, count);
            if (left == count) delay[i] = 100;
            else {
                if (left == 0) items.set(i, ItemStack.EMPTY);
                else stack.setCount(left);
                setChanged();
            }
        }
    }

    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public @NotNull ItemStack getItem(int slot) { return items.get(slot); }
    @Override public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) setChanged();
        return result;
    }
    @Override public @NotNull ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, @NotNull ItemStack stack) {
        ItemStack copy = stack.copy();
        if (!copy.isEmpty()) copy.setCount(Math.min(copy.getCount(), Math.min(getMaxStackSize(), copy.getMaxStackSize())));
        items.set(slot, copy);
        delay[slot] = 1;
        setChanged();
    }
    @Override public boolean stillValid(@NotNull Player player) { return isUsableByPlayer(player); }
    @Override public void clearContent() { items.clear(); setChanged(); }
    @Override public int[] getSlotsForFace(@NotNull Direction side) { return SLOTS.clone(); }
    @Override public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack stack, Direction side) { return true; }
    @Override public boolean canTakeItemThroughFace(int slot, @NotNull ItemStack stack, @NotNull Direction side) { return true; }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        java.util.Arrays.fill(delay, 1);
    }
}
