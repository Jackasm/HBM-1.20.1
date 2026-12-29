package com.hbm.tileentity.machine.rbmk;

import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.inventory.container.ContainerRBMKHeater;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.machine.IItemFluidIdentifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public final class TileEntityRBMKHeater extends TileEntityRBMKFluidColumn implements MenuProvider {
    public static final int CAPACITY = 16_000;

    private final ItemStackHandler identifier = new ItemStackHandler(1) {
        @Override public int getSlotLimit(int slot) { return 1; }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return level != null && stack.getItem() instanceof IItemFluidIdentifier fluid
                    && canHeat(fluid.getType(level, worldPosition, stack));
        }

        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private LazyOptional<IItemHandler> inventory = LazyOptional.of(() -> identifier);

    TileEntityRBMKHeater(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    public IItemHandler identifier() { return identifier; }
    public FluidTankHBM feed() { return input; }
    public FluidTankHBM product() { return output; }

    @Override
    protected void tickChannel(Level level, BlockPos pos, RBMKColumn.Kind kind) {
        ItemStack stack = identifier.getStackInSlot(0);
        if (stack.getItem() instanceof IItemFluidIdentifier fluid) {
            selectHeaterFluid(fluid.getType(level, worldPosition, stack));
        }
        super.tickChannel(level, pos, kind);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.ITEM_HANDLER ? inventory.cast() : super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() { super.invalidateCaps(); inventory.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); inventory = LazyOptional.of(() -> identifier); }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        identifier.deserializeNBT(tag.getCompound("identifier"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!identifier.getStackInSlot(0).isEmpty()) tag.put("identifier", identifier.serializeNBT());
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public ContainerRBMKHeater createMenu(int window, Inventory inv, Player player) {
        return new ContainerRBMKHeater(window, inv, this);
    }
}