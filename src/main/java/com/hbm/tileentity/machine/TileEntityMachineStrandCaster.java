package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.MachineStrandCaster;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.items.machine.ItemMold;
import com.hbm.items.machine.ItemScraps;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityFoundryBase;
import com.hbm.tileentity.network.TileEntityFoundryCastingBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TileEntityMachineStrandCaster extends TileEntityFoundryCastingBase implements IFluidStandardTransceiver, net.minecraft.world.MenuProvider {
    @Override public net.minecraft.network.chat.Component getDisplayName() { return net.minecraft.network.chat.Component.translatable("block.hbm.machines.machine_strand_caster"); }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.entity.player.Player player) { return new com.hbm.inventory.container.ContainerMachineStrandCaster(id,inv,worldPosition); }
    public final FluidTankHBM water = new FluidTankHBM(Fluids.WATER.get(), 64000);
    public final FluidTankHBM steam = new FluidTankHBM(Fluids.SPENTSTEAM.get(), 64000);
    private long lastProgressTick;

    public TileEntityMachineStrandCaster(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_STRAND_CASTER.get(), pos, state, 7);
    }

    private final net.minecraftforge.common.util.LazyOptional<net.minecraftforge.items.IItemHandler> outputCapability =
            net.minecraftforge.common.util.LazyOptional.of(() -> new net.minecraftforge.items.IItemHandler() {
                public int getSlots() { return 6; }
                public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot+1); }
                public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
                public ItemStack extractItem(int slot, int amount, boolean simulate) { return inventory.extractItem(slot+1, amount, simulate); }
                public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot+1); }
                public boolean isItemValid(int slot, ItemStack stack) { return false; }
            });

    @Override public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(
            net.minecraftforge.common.capabilities.Capability<T> cap, Direction side) {
        if (cap == net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) return outputCapability.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() {
        super.invalidateCaps();
        outputCapability.invalidate();
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        if (getBlockState().getBlock() instanceof MachineStrandCaster block) {
            for (var port : block.getPortConnections(worldPosition, getBlockState().getValue(BlockDummyable.FACING))) {
                if (!level.hasChunkAt(port.pos())) continue;
                trySubscribe(water.getTankType(), level, port.pos(), port.dir());
                sendFluid(steam, level, port.pos(), port.dir());
            }
        }
        TileEntityFoundryBase.serverTick(level, worldPosition, getBlockState(), this);
        if (amount > getCapacity()) {
            if (type != null) level.addFreshEntity(new ItemEntity(level, worldPosition.getX()+0.5,
                    worldPosition.getY()+2, worldPosition.getZ()+0.5,
                    ItemScraps.create(new MaterialStack(type, amount-getCapacity()))));
            amount = getCapacity();
            setChanged();
        }
        if (amount == 0) type = null;
        int count = maxProcessable();
        if (count > 0 && (count >= 9 || level.getGameTime() >= lastProgressTick + 200)) {
            ItemMold.MoldType mold = getInstalledMold();
            ItemStack output = mold.getOutput(type);
            int remaining = output.getCount() * count;
            for (int i = 1; i < 7 && remaining > 0; i++) {
                ItemStack existing = inventory.getStackInSlot(i);
                if (!existing.isEmpty() && !ItemStack.isSameItemSameTags(existing, output)) continue;
                int deposit = Math.min(remaining, output.getMaxStackSize() - existing.getCount());
                if (deposit <= 0) continue;
                ItemStack result = output.copy();
                result.setCount(existing.getCount() + deposit);
                inventory.setStackInSlot(i, result);
                remaining -= deposit;
            }
            amount -= count * mold.getCost();
            int coolant = getWaterRequired() * count;
            water.setFill(water.getFill() - coolant);
            steam.setFill(steam.getFill() + coolant);
            lastProgressTick = level.getGameTime();
            setChanged();
        }
        networkPackNT(150);
    }

    private int maxProcessable() {
        ItemMold.MoldType mold = getInstalledMold();
        if (type == null || mold == null || mold.getCost() <= 0) return 0;
        ItemStack output = mold.getOutput(type);
        if (output == null || output.isEmpty()) return 0;
        int free = 0;
        for (int i = 1; i < 7; i++) {
            ItemStack existing = inventory.getStackInSlot(i);
            if (existing.isEmpty() || ItemStack.isSameItemSameTags(existing, output))
                free += Math.max(0, output.getMaxStackSize() - existing.getCount());
        }
        return Math.min(Math.min(amount / mold.getCost(), free / output.getCount()),
                Math.min(water.getFill() / getWaterRequired(), (steam.getMaxFill()-steam.getFill()) / getWaterRequired()));
    }

    @Override public int getMoldSize() {
        ItemMold.MoldType mold = getInstalledMold();
        return mold == null ? 0 : mold.size;
    }
    @Override public int getCapacity() {
        ItemMold.MoldType mold = getInstalledMold();
        return mold == null ? 50000 : mold.getCost()*10;
    }
    private int getWaterRequired() {
        ItemMold.MoldType mold = getInstalledMold();
        return mold == null ? 50 : waterPerCast(mold);
    }
    public static int waterPerCast(ItemMold.MoldType mold) {
        return 5 * mold.getCost();
    }

    @Override public boolean standardCheck(Level level, BlockPos pos, MaterialStack stack, Direction side) {
        ItemMold.MoldType mold = getInstalledMold();
        return mold != null && (type == null || type == stack.material) && amount < mold.getCost()*9;
    }
    @Override public MaterialStack standardAdd(Level level, BlockPos pos, MaterialStack stack, Direction side) {
        if (!standardCheck(level,pos,stack,side)) return stack;
        type = stack.material;
        int accepted = Math.min(stack.amount, getInstalledMold().getCost()*9-amount);
        amount += accepted;
        setChanged();
        if (accepted == stack.amount) return null;
        lastProgressTick = level.getGameTime();
        return new MaterialStack(stack.material, stack.amount-accepted);
    }
    @Override public boolean canAcceptPartialFlow(Level level, BlockPos pos, Direction side, MaterialStack stack) { return false; }
    @Override public MaterialStack flow(Level level, BlockPos pos, Direction side, MaterialStack stack) { return stack; }

    @Override public boolean canConnect(com.hbm.inventory.fluid.FluidTypeHBM type, Direction dir) {
        return dir != null && dir.getAxis().isHorizontal() && (type == water.getTankType() || type == steam.getTankType());
    }

    @Override public long transferFluid(com.hbm.inventory.fluid.FluidTypeHBM type,int pressure,long amount) {
        long remaining=IFluidStandardTransceiver.super.transferFluid(type,pressure,amount);
        if(remaining!=amount) setChanged();
        return remaining;
    }
    @Override public void useUpFluid(com.hbm.inventory.fluid.FluidTypeHBM type,int pressure,long amount) {
        int before=steam.getFill();
        IFluidStandardTransceiver.super.useUpFluid(type,pressure,amount);
        if(before!=steam.getFill()) setChanged();
    }

    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{water}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{steam}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{water,steam}; }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        water.readFromNBT(tag,"w");
        steam.readFromNBT(tag,"s");
        lastProgressTick = tag.getLong("t");
    }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        water.writeToNBT(tag,"w");
        steam.writeToNBT(tag,"s");
        tag.putLong("t",lastProgressTick);
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        water.serialize(buf);
        steam.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        water.deserialize(buf);
        steam.deserialize(buf);
    }
}
