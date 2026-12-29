package com.hbm.tileentity.machine.fusion;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.FluidBreederRecipes;
import com.hbm.inventory.recipes.OutgasserRecipes;
import com.hbm.items.machine.IItemFluidIdentifier;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public final class TileEntityFusionBreeder extends TileEntityFusionFluidConsumer implements net.minecraft.world.MenuProvider {
    public static final double CAPACITY = 10000D;
    public double neutronEnergy, progress;
    private double pendingFlux;
    private final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 ? stack.getItem() instanceof IItemFluidIdentifier
                    : slot == 1 && OutgasserRecipes.getOutput(stack) != null;
        }
    };
    public ItemStackHandler getInventory() { return inventory; }
    private final IItemHandler automation = new IItemHandler() {
        public int getSlots() { return 2; }
        public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot + 1); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? inventory.insertItem(1, stack, simulate) : stack;
        }
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 1 ? inventory.extractItem(2, amount, simulate) : ItemStack.EMPTY;
        }
        public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot + 1); }
        public boolean isItemValid(int slot, ItemStack stack) { return slot == 0 && inventory.isItemValid(1, stack); }
    };
    private LazyOptional<IItemHandler> itemCap = LazyOptional.of(() -> automation);
    public TileEntityFusionBreeder(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, Fluids.NONE.get(), Fluids.NONE.get(), 16000);
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); itemCap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); itemCap = LazyOptional.of(() -> automation); }
    @Override public net.minecraft.network.chat.Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerFusionBreeder(id, inv, this);
    }
    @Override protected int plasmaDistance() { return 2; }
    @Override public boolean receivesFusionPower() { return false; }
    @Override public long getDemand(com.hbm.inventory.fluid.FluidTypeHBM type, int pressure) {
        return type == Fluids.NONE.get() ? 0 : super.getDemand(type, pressure);
    }
    @Override public void receiveFusionPower(long power, double flux, float r, float g, float b) {
        if (serverActive() && Double.isFinite(flux) && flux > 0) pendingFlux = Math.min(CAPACITY + 1, pendingFlux + flux);
    }
    private boolean fits(com.hbm.inventory.fluid.FluidTypeHBM type, int amount) {
        return (tanks[1].getFill() == 0 || tanks[1].getTankType() == type)
                && amount <= tanks[1].getMaxFill() - tanks[1].getFill();
    }
    private void output(com.hbm.inventory.fluid.FluidTypeHBM type, int amount) {
        tanks[1].setType(type);
        tanks[1].setFill(tanks[1].getFill() + amount);
    }
    private boolean fits(ItemStack stack) {
        var existing = inventory.getStackInSlot(2);
        return stack.isEmpty() || existing.isEmpty() || ItemStack.isSameItemSameTags(existing, stack)
                && existing.getCount() + stack.getCount() <= Math.min(existing.getMaxStackSize(), inventory.getSlotLimit(2));
    }
    @Override public void tick() {
        if (!serverActive()) return;
        var id = inventory.getStackInSlot(0);
        if (id.getItem() instanceof IItemFluidIdentifier identifier) {
            var type = identifier.getType(level, worldPosition, id);
            if (type != null && type != tanks[0].getTankType()) {
                tanks[0].setType(type); progress = 0; setChanged();
            }
        }
        connectPlasma(); updatePorts();
        neutronEnergy = pendingFlux; pendingFlux = 0;
        var solid = OutgasserRecipes.getOutput(inventory.getStackInSlot(1));
        var liquid = FluidBreederRecipes.getOutput(tanks[0].getTankType());
        boolean solidReady = solid != null && fits(solid.solidOutput())
                && (solid.liquidOutput() == null || fits(solid.liquidOutput().type, solid.liquidOutput().fill));
        boolean liquidReady = liquid != null && tanks[0].getFill() >= liquid.inputAmount()
                && fits(liquid.outputType(), liquid.outputAmount());
        if (!solidReady && !liquidReady) {
            if (progress != 0) { progress = 0; setChanged(); }
        } else if (neutronEnergy > 0) {
            progress += neutronEnergy;
            if (progress > CAPACITY) {
                if (solidReady) {
                    inventory.extractItem(1, solid.input().getStackSize(), false);
                    var out = solid.solidOutput();
                    if (!out.isEmpty()) {
                        var existing = inventory.getStackInSlot(2).copy();
                        if (existing.isEmpty()) existing = out.copy(); else existing.grow(out.getCount());
                        inventory.setStackInSlot(2, existing);
                    }
                    if (solid.liquidOutput() != null) output(solid.liquidOutput().type, solid.liquidOutput().fill);
                } else {
                    tanks[0].setFill(tanks[0].getFill() - liquid.inputAmount());
                    output(liquid.outputType(), liquid.outputAmount());
                }
                progress = 0;
            }
            setChanged();
        }
        networkPackNT(25);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag); tag.putDouble("progress", progress); tag.put("inventory", inventory.serializeNBT());
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag); double p = tag.getDouble("progress");
        progress = Double.isFinite(p) ? Math.max(0, Math.min(CAPACITY, p)) : 0;
        var inv = tag.getCompound("inventory"); inv.putInt("Size", 3); inventory.deserializeNBT(inv);
    }
    @Override public void serialize(ByteBuf buf) { super.serialize(buf); buf.writeDouble(neutronEnergy); buf.writeDouble(progress); }
    @Override public void deserialize(ByteBuf buf) { super.deserialize(buf); neutronEnergy = buf.readDouble(); progress = buf.readDouble(); }
}
