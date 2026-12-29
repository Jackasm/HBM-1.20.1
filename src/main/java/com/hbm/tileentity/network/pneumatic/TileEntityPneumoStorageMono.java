package com.hbm.tileentity.network.pneumatic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TileEntityPneumoStorageMono extends TileEntityPneumaticStorageBase {
    public static final int CAPACITY = 100_000;
    private final NonNullList<ItemStack> types = NonNullList.withSize(3, ItemStack.EMPTY);
    private final int[] amounts = new int[3];

    public TileEntityPneumoStorageMono(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 3);
    }

    @Override public ItemStack getSlotAt(int index) { return types.get(index).copy(); }
    @Override public long getAmountAt(int index) { return amounts[index]; }
    @Override public boolean allowTypeSetting() { return false; }

    /** Образец можно изменить только в пустом отсеке. */
    public boolean setType(int index, ItemStack stack) {
        if (!canMutate() || index < 0 || index >= types.size() || amounts[index] != 0) return false;
        ItemStack sample = stack.copy();
        if (!sample.isEmpty()) sample.setCount(1);
        types.set(index, sample);
        setChanged();
        return true;
    }

    @Override public long useUpItem(int index, long amount) {
        if (!canMutate() || amount <= 0) return amount;
        int taken = (int)Math.min(amount, amounts[index]);
        amounts[index] -= taken;
        if (taken > 0) setChanged();
        return amount - taken;
    }

    @Override public long addItem(int index, long amount) {
        if (!canMutate() || amount <= 0 || types.get(index).isEmpty()) return amount;
        int added = (int)Math.min(amount, CAPACITY - amounts[index]);
        amounts[index] += added;
        if (added > 0) setChanged();
        return amount - added;
    }

    @Override public long setupType(int index, ItemStack type, long amount) { return amount; }

    public CompoundTag saveContents() {
        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, types, false);
        tag.putIntArray("amounts", amounts.clone());
        return tag;
    }

    public void loadContents(CompoundTag tag) {
        if (!canMutate()) return;
        readContents(tag);
        setChanged();
    }

    private void readContents(CompoundTag tag) {
        types.clear();
        ContainerHelper.loadAllItems(tag, types);
        int[] stored = tag.getIntArray("amounts");
        for (int i = 0; i < amounts.length; i++) {
            amounts[i] = i < stored.length && !types.get(i).isEmpty() ? Math.max(0, Math.min(CAPACITY, stored[i])) : 0;
            if (!types.get(i).isEmpty()) types.get(i).setCount(1);
        }
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, types);
        tag.putIntArray("amounts", amounts.clone());
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        readContents(tag);
    }

    @Override public void serialize(io.netty.buffer.ByteBuf buf) {
        super.serialize(buf);
        for (int i = 0; i < amounts.length; i++) {
            buf.writeInt(amounts[i]);
            com.hbm.util.BufferUtil.writeItemStack(buf, types.get(i));
        }
    }

    @Override public void deserialize(io.netty.buffer.ByteBuf buf) {
        super.deserialize(buf);
        for (int i = 0; i < amounts.length; i++) {
            amounts[i] = buf.readInt();
            types.set(i, com.hbm.util.BufferUtil.readItemStack(buf));
        }
    }
}
