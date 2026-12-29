package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.api.fluid.IFluidCopiable;
import com.hbm.inventory.container.ContainerRadiolysis;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.RadiolysisRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemRTGPellet;
import com.hbm.items.machine.ItemRTGPelletDepleted;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import com.hbm.util.RTGUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class TileEntityMachineRadiolysis extends TileEntityMachineBase
        implements IEnergyProvider, IFluidStandardTransceiver, IFluidCopiable, MenuProvider, WorldlyContainer {
    public long power;
    public static final int maxPower = 1_000_000;
    public int heat;
    public final FluidTankHBM[] tanks = {
            new FluidTankHBM(Fluids.NONE.get(), 2_000),
            new FluidTankHBM(Fluids.NONE.get(), 2_000),
            new FluidTankHBM(Fluids.NONE.get(), 2_000)
    };
    private static final int[] SLOT_IO = {0,1,2,3,4,5,6,7,8,9,12,13};
    private static final int[] SLOT_RTG = {0,1,2,3,4,5,6,7,8,9};
    private final ItemStackHandler inventory = new ItemStackHandler(15) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    public TileEntityMachineRadiolysis(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_RADIOLYSIS.get(), pos, state);
    }

    public ItemStackHandler getItemHandler() { return inventory; }

    public void tick() {
        if (level == null || level.isClientSide) return;
        for (Library.PosDir port : getPortConnections()) {
            tryProvide(level, port.pos(), port.dir());
            if (tanks[0].getTankType() != Fluids.NONE.get()) trySubscribe(tanks[0].getTankType(), level, port.pos(), port.dir());
            for (int i = 1; i < tanks.length; i++) {
                if (tanks[i].getTankType() != Fluids.NONE.get() && tanks[i].getFill() > 0)
                    sendFluid(tanks[i], level, port.pos(), port.dir());
            }
        }
        power = Library.chargeItemsFromTE(inventory, 14, power, maxPower);
        heat = RTGUtil.updateRTGs(inventory, SLOT_RTG);
        power = Math.min(maxPower, power + heat * 10L);
        ItemStack[] slots = new ItemStack[15];
        for (int i = 0; i < slots.length; i++) slots[i] = inventory.getStackInSlot(i);
        tanks[0].setType(10, 11, slots, inventory);
        setupTanks();
        if (heat > 100) {
            int crackTime = (int) Math.max(-0.1 * (heat - 100) + 30, 5);
            if (level.getGameTime() % crackTime == 0) crack();
            if (heat >= 200 && level.getGameTime() % 100 == 0) sterilize();
        }
        networkPackNT(50);
        setChanged();
    }

    private void setupTanks() {
        var recipe = RadiolysisRecipes.getRadiolysis(tanks[0].getTankType());
        if (recipe == null) {
            for (FluidTankHBM tank : tanks) tank.setType(Fluids.NONE.get());
        } else {
            tanks[1].setType(recipe.out1());
            tanks[2].setType(recipe.out2());
        }
    }

    private void crack() {
        var recipe = RadiolysisRecipes.getRadiolysis(tanks[0].getTankType());
        if (recipe == null || tanks[0].getFill() < 100
                || tanks[1].getFill() + recipe.fill1() > tanks[1].getMaxFill()
                || tanks[2].getFill() + recipe.fill2() > tanks[2].getMaxFill()) return;
        tanks[0].setFill(tanks[0].getFill() - 100);
        tanks[1].setFill(tanks[1].getFill() + recipe.fill1());
        tanks[2].setFill(tanks[2].getFill() + recipe.fill2());
    }

    private void sterilize() {
        ItemStack input = inventory.getStackInSlot(12);
        if (input.isEmpty()) return;
        if (input.getItem().isEdible() && input.getItem() != ModItems.PANCAKE.get()) {
            inventory.extractItem(12, 1, false);
        }
        input = inventory.getStackInSlot(12);
        if (input.isEmpty() || !input.hasTag() || !Objects.requireNonNull(input.getTag()).getBoolean("ntmContagion")) return;
        ItemStack output = input.copy();
        output.setCount(1);
        ItemStack existing = inventory.getStackInSlot(13);
        if (existing.isEmpty()) {
            inventory.extractItem(12, 1, false);
            removeContagion(output);
            inventory.setStackInSlot(13, output);
        } else if (ItemStack.isSameItem(existing, output) && existing.getCount() < existing.getMaxStackSize()) {
            inventory.extractItem(12, 1, false);
            existing.grow(1);
            removeContagion(existing);
        }
    }

    private static void removeContagion(ItemStack stack) {
        if (stack.hasTag()) {
            Objects.requireNonNull(stack.getTag()).remove("ntmContagion");
            if (stack.getTag().isEmpty()) stack.setTag(null);
        }
    }

    @Override public int @NotNull [] getSlotsForFace(@NotNull Direction side) { return SLOT_IO; }
    @Override public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack stack, Direction side) {
        return slot == 12 || (slot >= 0 && slot < 10 && stack.getItem() instanceof ItemRTGPellet);
    }
    @Override public boolean canTakeItemThroughFace(int slot, @NotNull ItemStack stack, @NotNull Direction side) {
        return slot == 13 || (slot >= 0 && slot < 10 && stack.getItem() instanceof ItemRTGPelletDepleted);
    }
    @Override public int getContainerSize() { return inventory.getSlots(); }
    @Override public boolean isEmpty() {
        for (int i = 0; i < getContainerSize(); i++) if (!getItem(i).isEmpty()) return false;
        return true;
    }
    @Override public @NotNull ItemStack getItem(int slot) { return inventory.getStackInSlot(slot); }
    @Override public @NotNull ItemStack removeItem(int slot, int amount) { return inventory.extractItem(slot, amount, false); }
    @Override public @NotNull ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = getItem(slot);
        inventory.setStackInSlot(slot, ItemStack.EMPTY);
        return stack;
    }
    @Override public void setItem(int slot, @NotNull ItemStack stack) { inventory.setStackInSlot(slot, stack); }
    @Override public boolean stillValid(@NotNull Player player) { return isUsableByPlayer(player); }
    @Override public void clearContent() {
        for (int i = 0; i < getContainerSize(); i++) inventory.setStackInSlot(i, ItemStack.EMPTY);
    }

    private final net.minecraftforge.common.util.LazyOptional<net.minecraftforge.items.IItemHandler> inventoryCap =
            net.minecraftforge.common.util.LazyOptional.of(() -> new net.minecraftforge.items.wrapper.SidedInvWrapper(this, Direction.NORTH));
    @Override public <T> net.minecraftforge.common.util.@NotNull LazyOptional<T> getCapability(
            @NotNull net.minecraftforge.common.capabilities.Capability<T> cap, Direction side) {
        if (cap == net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) return inventoryCap.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); inventoryCap.invalidate(); }

    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public void setPower(long value) { power = value; }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tanks[0]}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tanks[1], tanks[2]}; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) { return dir != null && dir != Direction.DOWN; }

    @Override public @NotNull Component getDisplayName() { return Component.translatable("container.radiolysis"); }
    @Override public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return new ContainerRadiolysis(id, inv, this);
    }
    @Override public @NotNull AABB getRenderBoundingBox() { return new AABB(-1, 0, -1, 2, 3, 2).move(worldPosition); }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putInt("heat", heat);
        tag.put("inventory", inventory.serializeNBT());
        tanks[0].writeToNBT(tag, "input");
        tanks[1].writeToNBT(tag, "output1");
        tanks[2].writeToNBT(tag, "output2");
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power");
        heat = tag.getInt("heat");
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
        tanks[0].readFromNBT(tag, "input");
        tanks[1].readFromNBT(tag, "output1");
        tanks[2].readFromNBT(tag, "output2");
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeInt(heat);
        for (FluidTankHBM tank : tanks) tank.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        heat = buf.readInt();
        for (FluidTankHBM tank : tanks) tank.deserialize(buf);
    }
}
