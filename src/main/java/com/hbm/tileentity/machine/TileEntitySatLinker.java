package com.hbm.tileentity.machine;

import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.api.redstoneoverradio.IRORValueProvider;
import com.hbm.inventory.container.ContainerSatLinker;
import com.hbm.items.ISatChip;
import com.hbm.saveddata.SatelliteSavedData;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;

public final class TileEntitySatLinker extends BlockEntity implements MenuProvider, IRORValueProvider, IRORInteractive {
    public static final int SAT_ID_RANGE = 10_000_000;
    public final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override public boolean isItemValid(int slot, ItemStack stack) { return stack.getItem() instanceof ISatChip; }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private LazyOptional<IItemHandler> automation = LazyOptional.of(this::copySlot);

    public TileEntitySatLinker(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_SATLINKER.get(), pos, state);
    }

    private IItemHandler copySlot() {
        return new RangedWrapper(inventory, 1, 2) {
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                ItemStack source = inventory.getStackInSlot(0);
                if (source.isEmpty() || ISatChip.getFreq(source) != ISatChip.getFreq(inventory.getStackInSlot(1)))
                    return ItemStack.EMPTY;
                return super.extractItem(slot, amount, simulate);
            }
        };
    }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.ITEM_HANDLER ? automation.cast() : super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); automation.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); automation = LazyOptional.of(this::copySlot); }

    private void writeFrequency(int slot, int frequency) {
        var stack = inventory.getStackInSlot(slot);
        if (stack.getItem() instanceof ISatChip && ISatChip.getFreq(stack) != frequency) {
            ISatChip.setFreq(stack, frequency);
            setChanged();
        }
    }

    public void tick() {
        var source = inventory.getStackInSlot(0);
        if (!source.isEmpty() && !inventory.getStackInSlot(1).isEmpty()) writeFrequency(1, ISatChip.getFreq(source));
        if (!inventory.getStackInSlot(2).isEmpty()) {
            int id = level.random.nextInt(SAT_ID_RANGE);
            if (!SatelliteSavedData.getData(level).isFreqTaken(id)) writeFrequency(2, id);
        }
    }

    @Override public String[] getFunctionInfo() {
        return new String[]{PREFIX_VALUE + "freq", PREFIX_FUNCTION + "setfreq" + NAME_SEPARATOR + "freq"};
    }
    @Override public String provideRORValue(String name) {
        return (PREFIX_VALUE + "freq").equals(name) ? Integer.toString(ISatChip.getFreq(inventory.getStackInSlot(0))) : null;
    }
    @Override public String runRORFunction(String name, String[] params) {
        if ((PREFIX_FUNCTION + "setfreq").equals(name) && params.length == 1 && !level.isClientSide)
            writeFrequency(0, IRORInteractive.parseInt(params[0], 1, SAT_ID_RANGE));
        return null;
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("inventory"));
    }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerSatLinker(id, inv, this);
    }
}
