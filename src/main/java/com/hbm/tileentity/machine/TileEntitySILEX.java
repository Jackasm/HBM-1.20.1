package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.machine.ItemFELCrystal.EnumWavelengths;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class TileEntitySILEX extends TileEntityMachineBase implements IFluidStandardReceiver, net.minecraft.world.MenuProvider, net.minecraft.world.WorldlyContainer {
    public static final int MAX_FILL = 16000;
    public static final int PROCESS_TIME = 100;
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.PEROXIDE.get(), MAX_FILL);
    public final ItemStackHandler inventory = new ItemStackHandler(11) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    public EnumWavelengths mode = EnumWavelengths.NULL;
    public int fill;
    public int progress;
    public int recipeIndex;
    private int loadDelay;
    public ItemStack currentMaterial = ItemStack.EMPTY;

    public TileEntitySILEX(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_SILEX.get(), pos, state);
    }

    @Override public boolean canConnect(com.hbm.inventory.fluid.FluidTypeHBM type, Direction side) {
        return side != null && type == tank.getTankType();
    }

    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{tank}; }

    @Override public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[]{tank};
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        for (Library.PosDir port : getPortConnections()) {
            trySubscribe(tank.getTankType(), level, port.pos(), port.dir());
        }
        ItemStack[] slots = new ItemStack[inventory.getSlots()];
        for (int i = 0; i < slots.length; i++) slots[i] = inventory.getStackInSlot(i);
        tank.setType(1, 1, slots, inventory);
        tank.loadTank(2, 3, slots, inventory);
        loadFluidMaterial();
        processMaterial();
        moveOutputToQueue();
        if (fill <= 0) currentMaterial = ItemStack.EMPTY;
        networkPackNT(50);
        mode = EnumWavelengths.NULL;
        setChanged();
    }

    private void loadFluidMaterial() {
        var recipe = com.hbm.inventory.recipes.SILEXRecipes.findFluid(tank.getTankType());
        if (recipe == null || (fill > 0 && !ItemStack.isSameItemSameTags(currentMaterial, recipe.input()))) return;
        int amount = Math.min(50, Math.min(MAX_FILL - fill, tank.getFill()));
        if (amount <= 0) return;
        currentMaterial = recipe.input().copyWithCount(1);
        fill += amount;
        tank.setFill(tank.getFill() - amount);
    }

    private void processMaterial() {
        var input = inventory.getStackInSlot(0);
        var incoming = com.hbm.inventory.recipes.SILEXRecipes.findSolid(input);
        if (++loadDelay > 20) loadDelay = 0;
        if (incoming != null && loadDelay == 0 && tank.getTankType() == Fluids.PEROXIDE.get()
                && (fill == 0 || ItemStack.isSameItemSameTags(currentMaterial, incoming.input()))
                && fill <= MAX_FILL - incoming.produced()
                && tank.getFill() >= incoming.produced()) {
            currentMaterial = incoming.input().copyWithCount(1);
            tank.setFill(tank.getFill() - incoming.produced());
            inventory.extractItem(0, 1, false);
            fill += incoming.produced();
        }
        var recipe = com.hbm.inventory.recipes.SILEXRecipes.find(currentMaterial);
        if (recipe == null || fill < recipe.consumed()
                || mode.ordinal() < recipe.wavelength().ordinal()
                || !inventory.getStackInSlot(4).isEmpty()) {
            progress = 0;
            return;
        }
        progress += 1 << (mode.ordinal() - recipe.wavelength().ordinal());
        if (progress >= PROCESS_TIME) {
            inventory.setStackInSlot(4, recipe.select(recipeIndex));
            recipeIndex += 137;
            fill -= recipe.consumed();
            progress = 0;
            if (fill == 0) currentMaterial = ItemStack.EMPTY;
        }
    }

    public void clearMaterial() {
        currentMaterial = ItemStack.EMPTY;
        fill = 0;
        progress = 0;
        setChanged();
    }

    public void acceptLaser(EnumWavelengths wavelength) {
        mode = wavelength;
        setChanged();
    }

    private void moveOutputToQueue() {
        ItemStack output = inventory.getStackInSlot(4);
        if (output.isEmpty()) return;
        for (int i = 5; i < 11; i++) {
            ItemStack target = inventory.getStackInSlot(i);
            if (target.isEmpty() || !ItemStack.isSameItemSameTags(target, output)) continue;
            if (inventory.insertItem(i, output.copyWithCount(1), false).isEmpty()) {
                inventory.extractItem(4, 1, false);
                return;
            }
        }
        for (int i = 5; i < 11; i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) continue;
            inventory.setStackInSlot(4, inventory.insertItem(i, output, false));
            return;
        }
    }

    @Override public int @NotNull [] getSlotsForFace(@NotNull Direction side) { return new int[]{0, 5, 6, 7, 8, 9, 10}; }
    @Override public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack stack, Direction side) {
        return slot == 0 && com.hbm.inventory.recipes.SILEXRecipes.findSolid(stack) != null;
    }
    @Override public boolean canTakeItemThroughFace(int slot, @NotNull ItemStack stack, @NotNull Direction side) {
        return slot >= 5 && slot <= 10;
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

    private net.minecraftforge.common.util.LazyOptional<net.minecraftforge.items.IItemHandler> inventoryCap =
            net.minecraftforge.common.util.LazyOptional.of(() -> new net.minecraftforge.items.wrapper.SidedInvWrapper(this, Direction.NORTH));
    @Override public <T> net.minecraftforge.common.util.@NotNull LazyOptional<T> getCapability(
            @NotNull net.minecraftforge.common.capabilities.Capability<T> cap, Direction side) {
        if (cap == net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) return inventoryCap.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); inventoryCap.invalidate(); }
    @Override public void reviveCaps() {
        super.reviveCaps();
        inventoryCap = net.minecraftforge.common.util.LazyOptional.of(() -> new net.minecraftforge.items.wrapper.SidedInvWrapper(this, Direction.NORTH));
    }

    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.hbm.machines.machine_silex");
    }

    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerSILEX(id, inv, this);
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tank.writeToNBT(tag, "tank");
        tag.put("inventory", inventory.serializeNBT());
        tag.put("currentMaterial", currentMaterial.save(new CompoundTag()));
        tag.putInt("fill", fill);
        tag.putInt("progress", progress);
        tag.putInt("recipeIndex", recipeIndex);
        tag.putInt("mode", mode.ordinal());
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("tank_type")) tank.readFromNBT(tag, "tank");
        inventory.deserializeNBT(tag.getCompound("inventory"));
        currentMaterial = ItemStack.of(tag.getCompound("currentMaterial"));
        fill = Math.max(0, Math.min(MAX_FILL, tag.getInt("fill")));
        progress = Math.max(0, Math.min(PROCESS_TIME, tag.getInt("progress")));
        recipeIndex = tag.getInt("recipeIndex");
        mode = EnumWavelengths.NULL;
    }

    private static EnumWavelengths readMode(int index) {
        return index >= 0 && index < EnumWavelengths.values().length
                ? EnumWavelengths.values()[index] : EnumWavelengths.NULL;
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        tank.serialize(buf);
        buf.writeInt(fill);
        buf.writeInt(progress);
        buf.writeInt(mode.ordinal());
        new net.minecraft.network.FriendlyByteBuf(buf).writeItem(currentMaterial);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        tank.deserialize(buf);
        fill = buf.readInt();
        progress = buf.readInt();
        mode = readMode(buf.readInt());
        currentMaterial = new net.minecraft.network.FriendlyByteBuf(buf).readItem();
    }
}
