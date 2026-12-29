package com.hbm.tileentity.machine;

import com.hbm.inventory.container.ContainerWasteDrum;
import com.hbm.inventory.recipes.FuelPoolRecipes;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/** Барабан бассейна выдержки: 12 одиночных игровых предметов, охлаждение на сервере. */
public class TileEntityWasteDrum extends BlockEntity implements MenuProvider {
    private final ItemStackHandler inventory = new ItemStackHandler(12) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return FuelPoolRecipes.accepts(stack);
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    // В оригинале выгрузка автоматикой запрещена до охлаждения,
    // но игрок может в любой момент забрать горячий предмет вручную.
    private final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return inventory.getSlots(); }
        @Override public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }
        @Override public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return inventory.isItemValid(slot, stack); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return inventory.insertItem(slot, stack, simulate);
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return FuelPoolRecipes.accepts(inventory.getStackInSlot(slot)) ? ItemStack.EMPTY
                    : inventory.extractItem(slot, amount, simulate);
        }
    };
    private LazyOptional<IItemHandler> capability = LazyOptional.of(() -> automation);

    public TileEntityWasteDrum(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_WASTE_DRUM.get(), pos, state);
    }

    public ItemStackHandler getInventory() { return inventory; }

    public int waterNeighbors() {
        if (level == null) return 0;
        int count = 0;
        for (Direction dir : Direction.values()) {
            BlockPos pos = worldPosition.relative(dir);
            if (level.hasChunkAt(pos) && level.getBlockState(pos).is(Blocks.WATER)) count++;
        }
        return count;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) return;
        int interval = FuelPoolRecipes.interval(waterNeighbors());
        if (interval == 0) return;
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack input = inventory.getStackInSlot(i);
            if (!input.isEmpty() && level.random.nextInt(interval) == 0) {
                ItemStack output = FuelPoolRecipes.cool(input);
                if (!output.isEmpty()) inventory.setStackInSlot(i, output);
            }
        }
    }

    public boolean isUsableByPlayer(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5) <= 64;
    }

    public void dropInventory() {
        if (level == null || level.isClientSide) return;
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                inventory.setStackInSlot(i, ItemStack.EMPTY);
                Block.popResource(level, worldPosition, stack);
            }
        }
    }

    @Override public Component getDisplayName() { return Component.translatable("container.wasteDrum"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerWasteDrum(id, inv, worldPosition);
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.ITEM_HANDLER ? capability.cast() : super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() {
        super.invalidateCaps();
        capability.invalidate();
    }
    @Override public void reviveCaps() {
        super.reviveCaps();
        capability = LazyOptional.of(() -> automation);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", inventory.serializeNBT());
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("Inventory"));
    }
}
