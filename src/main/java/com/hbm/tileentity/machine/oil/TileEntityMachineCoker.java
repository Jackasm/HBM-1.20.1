package com.hbm.tileentity.machine.oil;

import com.hbm.api.fluid.IFluidCopiable;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.api.tile.IHeatSource;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import io.netty.buffer.ByteBuf;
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
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TileEntityMachineCoker extends TileEntityMachineBase
        implements IFluidStandardTransceiver, IFluidCopiable, MenuProvider {

    public static final int PROCESS_TIME = 20_000;
    public static final int MAX_HEAT = 100_000;
    public static final double DIFFUSION = 0.25D;

    public boolean wasOn;
    public int progress;
    public int heat;
    public final FluidTankHBM[] tanks = {
            new FluidTankHBM(Fluids.HEAVYOIL.get(), 16_000),
            new FluidTankHBM(Fluids.OIL_COKER.get(), 8_000)
    };

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == 0 && stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier;
        }
    };
    private final LazyOptional<net.minecraftforge.items.IItemHandler> itemCap =
            LazyOptional.of(() -> new net.minecraftforge.items.IItemHandler() {
                @Override public int getSlots() { return 1; }
                @Override public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(1); }
                @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
                @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                    return inventory.extractItem(1, amount, simulate);
                }
                @Override public int getSlotLimit(int slot) { return inventory.getSlotLimit(1); }
                @Override public boolean isItemValid(int slot, ItemStack stack) { return false; }
            });

    public TileEntityMachineCoker(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_COKER.get(), pos, state);
    }

    public ItemStackHandler getItemHandler() { return inventory; }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) { tickClient(); return; }

        for (var port : getPortConnections()) {
            if (tanks[0].getTankType() != Fluids.NONE.get())
                trySubscribe(tanks[0].getTankType(), level, port.pos(), port.dir());
            if (tanks[1].getFill() > 0) sendFluid(tanks[1], level, port.pos(), port.dir());
        }

        pullHeat();
        ItemStack[] slots = {inventory.getStackInSlot(0), inventory.getStackInSlot(1)};
        tanks[0].setType(0, 0, slots, inventory);
        wasOn = false;
        var recipe = com.hbm.inventory.recipes.CokerRecipes.getOutput(tanks[0].getTankType());
        if (recipe != null && recipe.byproduct() != null)
            tanks[1].setType(recipe.byproduct());
        if (canProcess(recipe)) {
            int burn = heat / 100;
            if (burn > 0) {
                wasOn = true;
                progress += burn;
                heat -= burn;
                if (progress >= PROCESS_TIME) {
                    progress -= PROCESS_TIME;
                    ItemStack output = recipe.output();
                    if (!output.isEmpty()) {
                        ItemStack existing = inventory.getStackInSlot(1);
                        if (existing.isEmpty()) inventory.setStackInSlot(1, output.copy());
                        else existing.grow(output.getCount());
                    }
                    if (recipe.byproduct() != null)
                        tanks[1].setFill(tanks[1].getFill() + recipe.byproductAmount());
                    tanks[0].setFill(tanks[0].getFill() - recipe.inputAmount());
                    setChanged();
                }
            }
        }

        if (wasOn && level.getGameTime() % 5 == 0)
            com.hbm.handler.pollution.PollutionHandler.incrementPollution(level, worldPosition,
                    com.hbm.handler.pollution.PollutionType.SOOT,
                    com.hbm.handler.pollution.PollutionHandler.SOOT_PER_SECOND * 5);
        networkPackNT(25);
        setChanged();
    }

    public boolean canProcess(com.hbm.inventory.recipes.CokerRecipes.Recipe recipe) {
        if (recipe == null || tanks[0].getFill() < recipe.inputAmount()) return false;
        if (recipe.byproduct() != null &&
                tanks[1].getFill() + recipe.byproductAmount() > tanks[1].getMaxFill()) return false;
        ItemStack output = recipe.output();
        ItemStack existing = inventory.getStackInSlot(1);
        return output.isEmpty() || existing.isEmpty() ||
                (ItemStack.isSameItem(existing, output)
                        && existing.getCount() + output.getCount() <= existing.getMaxStackSize());
    }

    private void tickClient() {
        if (!wasOn || level.getGameTime() % 2 != 0) return;
        CompoundTag fx = new CompoundTag();
        fx.putString("type", "tower");
        fx.putFloat("lift", 10F);
        fx.putFloat("base", 0.75F);
        fx.putFloat("max", 3F);
        fx.putInt("life", 200 + level.random.nextInt(50));
        fx.putInt("color", 0x404040);
        fx.putDouble("posX", worldPosition.getX() + 0.5);
        fx.putDouble("posY", worldPosition.getY() + 22);
        fx.putDouble("posZ", worldPosition.getZ() + 0.5);
        com.hbm.main.MainRegistry.proxy.effectNT(fx);
    }

    private void pullHeat() {
        if (heat >= MAX_HEAT || level == null) return;
        BlockEntity below = level.getBlockEntity(worldPosition.below());
        if (below instanceof IHeatSource source) {
            int diff = source.getHeatStored() - heat;
            if (diff == 0) return;
            if (diff > 0) {
                int absorbed = (int) Math.ceil(diff * DIFFUSION);
                source.useUpHeat(absorbed);
                heat = Math.min(MAX_HEAT, heat + absorbed);
                return;
            }
        }
        heat = Math.max(heat - Math.max(heat / 1000, 1), 0);
    }

    @Override public @NotNull Component getDisplayName() {
        return Component.translatable("container.machineCoker");
    }

    @Override public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new com.hbm.inventory.container.ContainerMachineCoker(id, playerInventory, this);
    }

    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tanks[0]}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tanks[1]}; }
    @Override public FluidTankHBM getTankToPaste() { return tanks[0]; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return dir != null && (type == tanks[0].getTankType() || type == tanks[1].getTankType());
    }

    @Override public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull net.minecraftforge.common.capabilities.Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() { super.invalidateCaps(); itemCap.invalidate(); }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putInt("prog", progress);
        tag.putInt("heat", heat);
        tanks[0].writeToNBT(tag, "t0");
        tanks[1].writeToNBT(tag, "t1");
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("inventory"));
        progress = tag.getInt("prog");
        heat = tag.getInt("heat");
        tanks[0].readFromNBT(tag, "t0");
        tanks[1].readFromNBT(tag, "t1");
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeBoolean(wasOn);
        buf.writeInt(heat);
        buf.writeInt(progress);
        tanks[0].serialize(buf);
        tanks[1].serialize(buf);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        wasOn = buf.readBoolean();
        heat = buf.readInt();
        progress = buf.readInt();
        tanks[0].deserialize(buf);
        tanks[1].deserialize(buf);
    }

    @Override public @NotNull AABB getRenderBoundingBox() {
        return new AABB(-2, 0, -2, 3, 23, 3).move(worldPosition);
    }

}
