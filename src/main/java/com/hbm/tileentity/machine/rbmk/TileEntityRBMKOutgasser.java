package com.hbm.tileentity.machine.rbmk;

import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.inventory.container.ContainerRBMKOutgasser;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.recipes.OutgasserRecipes;
import com.hbm.inventory.recipes.OutgasserDataRecipe;
import com.hbm.inventory.recipes.OutgasserRecipes.Product;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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

public final class TileEntityRBMKOutgasser extends TileEntityRBMKFluidColumn implements MenuProvider {
    public static final int CAPACITY = OutgasserDataRecipe.TANK_CAPACITY;
    private static final double REQUIRED_FLUX = 10_000;

    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == 0 && OutgasserRecipes.get(level, stack) != null;
        }
        @Override protected void onContentsChanged(int slot) {
            if (slot == 0) {
                ItemStack current = items.getStackInSlot(0);
                if (!ItemStack.isSameItemSameTags(progressItem, current)) {
                    progress = 0;
                    progressItem = current.copy();
                }
            }
            setChanged();
        }
    };
    private final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return items.getSlots(); }
        @Override public int getSlotLimit(int slot) { return items.getSlotLimit(slot); }
        @Override public @NotNull ItemStack getStackInSlot(int slot) { return items.getStackInSlot(slot); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) { return items.isItemValid(slot, stack); }
        @Override public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return items.insertItem(slot, stack, simulate);
        }
        @Override public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 1 ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    };
    private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> automation);
    private double progress;
    private ItemStack progressItem = ItemStack.EMPTY;

    TileEntityRBMKOutgasser(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected void tickChannel(Level level, BlockPos pos, RBMKColumn.Kind kind) {
        if (progress != 0 && availableProduct() == null) {
            progress = 0;
            setChanged();
        }
        super.tickChannel(level, pos, kind);
    }

    public boolean irradiate(double flux, boolean slow) {
        return irradiateMixed(flux, slow ? 0 : 1);
    }

    boolean irradiateMixed(double flux, double fastShare) {
        Product product = availableProduct();
        if (level == null || product == null || !Double.isFinite(flux) || flux <= 0) {
            return false;
        }
        double speed = RBMKDials.milli(level, RBMKDials.OUTGASSER_SPEED, 100_000);
        if (speed == 0) return false;
        progress += flux * ((1 - fastShare) + 0.2 * fastShare) * speed;
        if (progress > REQUIRED_FLUX) {
            items.extractItem(0, product.inputCount(), false);
            if (product.fluid() != null) {
                if (output.getTankType() != product.fluid()) {
                    output.setType(product.fluid());
                }
                output.setFill(output.getFill() + product.amount());
            }
            if (!product.item().isEmpty()) {
                ItemStack existing = items.getStackInSlot(1);
                items.setStackInSlot(1, product.item().copyWithCount(existing.getCount() + product.item().getCount()));
            }
            progress = 0;
        }
        setChanged();
        return true;
    }

    @Nullable
    private Product availableProduct() {
        Product product = OutgasserRecipes.get(level, items.getStackInSlot(0));
        if (product == null) {
            return null;
        }
        if (product.fluid() != null && (output.getMaxFill() - output.getFill() < product.amount()
                || output.getFill() > 0 && output.getTankType() != product.fluid())) {
            return null;
        }
        ItemStack existing = items.getStackInSlot(1);
        if (!product.item().isEmpty() && !existing.isEmpty() && (!ItemStack.isSameItemSameTags(existing, product.item())
                || existing.getCount() + product.item().getCount() > existing.getMaxStackSize())) {
            return null;
        }
        return product;
    }


    public IItemHandler items() { return items; }
    public int displayedProgress() { return (int) (progress * 100 / REQUIRED_FLUX); }
    public int gasAmount() { return output.getFill(); }
    public FluidTypeHBM gasType() { return output.getTankType(); }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override
    public AbstractContainerMenu createMenu(int window, Inventory inventory, Player player) {
        return new ContainerRBMKOutgasser(window, inventory, this);
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction direction) {
        return cap == ForgeCapabilities.ITEM_HANDLER ? inventoryCap.cast() : super.getCapability(cap, direction);
    }

    @Override public void invalidateCaps() { super.invalidateCaps(); inventoryCap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); inventoryCap = LazyOptional.of(() -> automation); }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        CompoundTag inventory = tag.getCompound("items");
        inventory.putInt("Size", 2);
        items.deserializeNBT(inventory);
        progressItem = items.getStackInSlot(0).copy();
        double value = tag.getDouble("progress");
        progress = Double.isFinite(value) ? Math.min(REQUIRED_FLUX, Math.max(0, value)) : 0;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", items.serializeNBT());
        tag.putDouble("progress", progress);
    }
}
