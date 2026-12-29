package com.hbm.tileentity.network;

import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.entity.item.EntityDeliveryDrone;
import com.hbm.inventory.container.ContainerDroneCrate;
import com.hbm.inventory.fluid.*;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.ModTileEntity;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.*;
import net.minecraftforge.items.wrapper.RangedWrapper;

public class TileEntityDroneCrate extends TileEntityDroneWaypoint
        implements MenuProvider, IFluidStandardTransceiver {
    public boolean sending, items = true;
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.NONE.get(), 64000);
    public final ItemStackHandler inventory =
            new ItemStackHandler(19) {
                protected void onContentsChanged(int slot) {
                    setChanged();
                }

                public boolean isItemValid(int slot, ItemStack stack) {
                    return slot < 18 || stack.getItem() instanceof IItemFluidIdentifier;
                }
            };
    private int lastFill;
    private LazyOptional<IItemHandler> cap =
            LazyOptional.of(() -> new RangedWrapper(inventory, 0, 18));

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> type, Direction side) {
        return type == ForgeCapabilities.ITEM_HANDLER
                ? cap.cast()
                : super.getCapability(type, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        cap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        cap = LazyOptional.of(() -> new RangedWrapper(inventory, 0, 18));
    }

    public TileEntityDroneCrate(BlockPos pos, BlockState state) {
        super(ModTileEntity.DRONE_CRATE.get(), pos, state);
    }

    @Override
    public BlockPos point() {
        return worldPosition.above();
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public ContainerDroneCrate createMenu(int id, Inventory inv, Player player) {
        return new ContainerDroneCrate(id, inv, worldPosition);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", inventory.serializeNBT());
        tag.putBoolean("Sending", sending);
        tag.putBoolean("Items", items);
        tank.writeToNBT(tag, "tank");
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (!tag.contains("Inventory")) return;
        inventory.deserializeNBT(tag.getCompound("Inventory"));
        sending = tag.getBoolean("Sending");
        items = tag.getBoolean("Items");
        tank.readFromNBT(tag, "tank");
    }

    @Override
    protected void transfer(EntityDeliveryDrone drone) {
        if (items) {
            if (drone.tank.getFill() > 0) return;
            var from = sending ? inventory : drone.cargo;
            var to = sending ? drone.cargo : inventory;
            if (sending) for (int i = 0; i < 18; i++) if (!to.getStackInSlot(i).isEmpty()) return;
            for (int i = 0; i < 18; i++)
                if (to.getStackInSlot(i).isEmpty() && !from.getStackInSlot(i).isEmpty()) {
                    to.setStackInSlot(i, from.getStackInSlot(i));
                    from.setStackInSlot(i, ItemStack.EMPTY);
                }
        } else {
            for (int i = 0; i < 18; i++) if (!drone.cargo.getStackInSlot(i).isEmpty()) return;
            var from = sending ? tank : drone.tank;
            var to = sending ? drone.tank : tank;
            if (from.getFill() == 0) return;
            if (sending && to.getFill() > 0) return;
            if (sending)
                to.setType(from.getTankType());
            if (from.getTankType() != to.getTankType()) return;
            int amount = Math.min(from.getFill(), to.getMaxFill() - to.getFill());
            to.setFill(to.getFill() + amount);
            from.setFill(from.getFill() - amount);
            setChanged();
        }
    }

    @Override
    public void tick() {
        if (!level.isClientSide && !items) {
            var id = inventory.getStackInSlot(18);
            if (tank.getFill() == 0 && id.getItem() instanceof IItemFluidIdentifier identifier) {
                var type = identifier.getType(level, worldPosition, id);
                if (type != null && type != tank.getTankType()) {
                    tank.setType(type);
                    setChanged();
                }
            }
            if (tank.getTankType() != Fluids.NONE.get()) {
                if (sending) subscribeToAllAround(tank.getTankType(), level, worldPosition);
                else if (tank.getFill() > 0)
                    for (Direction dir : Direction.values())
                        sendFluid(tank, level, worldPosition.relative(dir), dir);
            }
        }
        super.tick();
        if (!level.isClientSide && tank.getFill() != lastFill) {
            lastFill = tank.getFill();
            setChanged();
        }
    }

    public FluidTankHBM[] getAllTanks() {
        return new FluidTankHBM[] {tank};
    }

    public FluidTankHBM[] getReceivingTanks() {
        return sending && !items ? getAllTanks() : new FluidTankHBM[0];
    }

    public FluidTankHBM[] getSendingTanks() {
        return !sending && !items ? getAllTanks() : new FluidTankHBM[0];
    }

    public boolean canConnect(FluidTypeHBM type, Direction side) {
        return !items && type == tank.getTankType();
    }
}
