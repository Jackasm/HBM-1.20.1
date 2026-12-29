package com.hbm.tileentity.bomb;

import com.hbm.inventory.container.ContainerNukeSolinium;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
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

public class TileEntityNukeSolinium extends BlockEntity implements net.minecraft.world.Container, net.minecraft.world.MenuProvider {

    private final NonNullList<ItemStack> slots = NonNullList.withSize(9, ItemStack.EMPTY);

    public TileEntityNukeSolinium(BlockPos pos, BlockState state) {
        super(ModTileEntity.NUKE_SOLINIUM.get(), pos, state);
    }

    public net.minecraft.world.item.Item componentForSlot(int slot) {
        return switch (slot) {
            case 0, 3, 5, 8 -> ModItems.SOLINIUM_IGNITER.get();
            case 4 -> ModItems.SOLINIUM_CORE.get();
            default -> ModItems.SOLINIUM_PROPELLANT.get();
        };
    }

    public boolean hasComponent(int slot) {
        return getItem(slot).is(componentForSlot(slot));
    }

    public boolean isReady() {
        for (int slot = 0; slot < getContainerSize(); slot++) {
            if (!hasComponent(slot)) return false;
        }
        return true;
    }

    public void clearSlots() {
        Collections.fill(slots, ItemStack.EMPTY);
        setChanged();
    }

    // === MenuProvider ===

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.hbm.nuke_solinium");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return new ContainerNukeSolinium(id, inv, this);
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
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, slots);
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