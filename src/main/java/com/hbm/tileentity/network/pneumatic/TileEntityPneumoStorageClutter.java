package com.hbm.tileentity.network.pneumatic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TileEntityPneumoStorageClutter extends TileEntityPneumaticStorageBase implements Container {
    private final NonNullList<ItemStack> items = NonNullList.withSize(54, ItemStack.EMPTY);

    public TileEntityPneumoStorageClutter(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 54);
    }

    @Override public ItemStack getSlotAt(int index) { return items.get(index).copy(); }
    @Override public long getAmountAt(int index) { return items.get(index).getCount(); }
    @Override public boolean allowTypeSetting() { return true; }
    @Override public long useUpItem(int index, long amount) {
        if (!canMutate() || amount <= 0) return amount;
        return amount - removeItem(index, (int)Math.min(amount, Integer.MAX_VALUE)).getCount();
    }
    @Override public long addItem(int index, long amount) {
        if (!canMutate() || amount <= 0) return amount;
        ItemStack stack = items.get(index);
        if (stack.isEmpty()) return amount;
        int added = (int)Math.min(amount, Math.max(0, Math.min(getMaxStackSize(), stack.getMaxStackSize()) - stack.getCount()));
        stack.grow(added);
        if (added > 0) setChanged();
        return amount - added;
    }
    @Override public long setupType(int index, ItemStack type, long amount) {
        if (!canMutate() || amount <= 0 || type.isEmpty() || !items.get(index).isEmpty()) return amount;
        int added = (int)Math.min(amount, Math.min(getMaxStackSize(), type.getMaxStackSize()));
        ItemStack stack = type.copy();
        stack.setCount(added);
        items.set(index, stack);
        setChanged();
        return amount - added;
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
        stack = stack.copy();
        if (!stack.isEmpty()) stack.setCount(Math.min(stack.getCount(), Math.min(getMaxStackSize(), stack.getMaxStackSize())));
        items.set(slot, stack);
        setChanged();
    }
    @Override public boolean stillValid(@NotNull Player player) { return isUsableByPlayer(player); }
    @Override public void clearContent() { items.clear(); setChanged(); }

    public CompoundTag saveContents() {
        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, items, false);
        return tag;
    }

    public void loadContents(CompoundTag tag) {
        if (!canMutate()) return;
        readContents(tag);
        setChanged();
    }

    private void readContents(CompoundTag tag) {
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) stack.setCount(Math.min(stack.getCount(), Math.min(getMaxStackSize(), stack.getMaxStackSize())));
        }
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        readContents(tag);
    }
}
