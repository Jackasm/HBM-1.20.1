package com.hbm.tileentity.machine;

import com.hbm.inventory.container.ContainerTapeDrive;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;

public final class TileEntityTapeDrive extends BlockEntity implements MenuProvider {
    public static final int SLOTS = 12;
    public static final int BROKEN = 1, BLANK = 2, FILLED = 3;
    private int indicators;
    private LazyOptional<IItemHandler> automation = LazyOptional.of(this::ports);

    public TileEntityTapeDrive(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_TAPE_DRIVE.get(), pos, state);
    }

    private static int status(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (stack.is(ModItems.DRIVE_DISK_EMPTY.get()) || stack.is(ModItems.DRIVE_FLASH_EMPTY.get())) return BLANK;
        if (stack.is(ModItems.DRIVE_DISK_BROKEN.get()) || stack.is(ModItems.DRIVE_FLASH_BROKEN.get())) return BROKEN;
        if (stack.is(ModItems.DRIVE_DISK_FLIGHTDATA.get()) || stack.is(ModItems.DRIVE_DISK_FLIGHTDATA_PROCESSED.get())
                || stack.is(ModItems.DRIVE_DISK_ORBITDATA.get()) || stack.is(ModItems.DRIVE_DISK_ORBITDATA_PROCESSED.get())
                || stack.is(ModItems.DRIVE_FLASH_PARTICLESIM.get()) || stack.is(ModItems.DRIVE_FLASH_FLIGHTSIM.get())) return FILLED;
        return 0;
    }

    public final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override public boolean isItemValid(int slot, ItemStack stack) { return status(stack) != 0; }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide)
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    };

    private IItemHandler ports() {
        return new RangedWrapper(inventory, 0, SLOTS) {
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (status(getStackInSlot(slot)) == BLANK) return ItemStack.EMPTY;
                return super.extractItem(slot, amount, simulate);
            }
        };
    }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.ITEM_HANDLER ? automation.cast() : super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); automation.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); automation = LazyOptional.of(this::ports); }

    public void record() {
        if (level == null || level.isClientSide) return;
        var rear = worldPosition.relative(getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite());
        if (!level.hasChunkAt(rear)) return;
        BlockEntity station = level.getBlockEntity(rear);
        if (station instanceof TileEntityProxyBase proxy) station = proxy.getTE();
        if (!(station instanceof TileEntityMachineSatLink link) || !link.connected) return;
        for (int slot = 0; slot < SLOTS; slot++) {
            var disk = inventory.getStackInSlot(slot);
            if (!disk.is(ModItems.DRIVE_DISK_EMPTY.get()) || disk.getCount() != 1) continue;
            var result = link.recordFlightData(disk);
            if (!result.isEmpty()) inventory.setStackInSlot(slot, result);
            return;
        }
    }

    // Only the two-bit indicator for each bay is needed outside the menu.
    public int indicator(int slot) { return (indicators >>> (slot * 2)) & 3; }
    @Override public CompoundTag getUpdateTag() {
        var tag = new CompoundTag();
        int bits = 0;
        for (int i = 0; i < SLOTS; i++) bits |= status(inventory.getStackInSlot(i)) << (i * 2);
        tag.putInt("indicators", bits);
        return tag;
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("indicators")) indicators = tag.getInt("indicators");
        else inventory.deserializeNBT(tag.getCompound("inventory"));
    }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerTapeDrive(id, inv, this);
    }
}
