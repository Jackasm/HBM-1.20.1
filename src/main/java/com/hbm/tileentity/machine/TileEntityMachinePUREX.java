package com.hbm.tileentity.machine;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.inventory.container.ContainerMachinePUREX;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import com.hbm.tileentity.TileEntityMachineBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

/** Persistent PUREX core state; processing and recipe module integration follow separately. */
public class TileEntityMachinePUREX extends TileEntityMachineBase implements IEnergyReceiver, IFluidStandardTransceiver, MenuProvider, com.hbm.interfaces.IControlReceiver, com.hbm.tileentity.IUpgradeInfoProvider {
    public final ItemStackHandler inventory = new ItemStackHandler(13) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull net.minecraft.world.item.ItemStack stack) {
            // Slots 7-12 are exclusively machine-generated outputs.
            return slot >= 0 && slot < 7;
        }
    };
    public final FluidTankHBM[] inputTanks = new FluidTankHBM[3];
    public final FluidTankHBM[] outputTanks = new FluidTankHBM[1];
    private final LazyOptional<IItemHandler> itemCapability = LazyOptional.of(() -> new RangedWrapper(inventory, 4, 13));
    public long power;
    public long maxPower = 1_000_000L;
    public boolean didProcess;
    public String selectedRecipe = "";
    public double progress;
    public final com.hbm.inventory.UpgradeManagerNT upgradeManager = new com.hbm.inventory.UpgradeManagerNT();
    public int anim;
    public int prevAnim;
    public boolean frame;

    public TileEntityMachinePUREX(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_PUREX.get(), pos, state);
        for (int i = 0; i < inputTanks.length; i++) inputTanks[i] = new FluidTankHBM(Fluids.NONE.get(), 24_000);
        outputTanks[0] = new FluidTankHBM(Fluids.NONE.get(), 24_000);
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            prevAnim = anim;
            if (didProcess) anim++;
            return;
        }
        upgradeManager.checkSlots(this, inventory, 2, 3);
        prepareTanks();
        var recipe = getRecipe();
        maxPower = Math.max(power, Math.max(1_000_000L, recipe == null ? 0L : recipe.power * 100L));
        power = Library.chargeTEFromItems(inventory, 0, power, maxPower);
        frame = !level.isEmptyBlock(worldPosition.above(5));
        for (Library.PosDir port : getPortConnections()) {
            trySubscribe(level, port.pos(), port.dir());
            for (FluidTankHBM tank : inputTanks) trySubscribe(tank.getTankType(), level, port.pos(), port.dir());
            for (FluidTankHBM tank : outputTanks) sendFluid(tank, level, port.pos(), port.dir());
        }
        processRecipe();
        if (level.getGameTime() % 10 == 0) networkPackNT(100);
    }

    @Override public java.util.HashMap<com.hbm.items.machine.ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
        var allowed = new java.util.HashMap<com.hbm.items.machine.ItemMachineUpgrade.UpgradeType, Integer>();
        allowed.put(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.SPEED, 3);
        allowed.put(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.POWER, 3);
        allowed.put(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3);
        return allowed;
    }

    @Override public boolean canProvideInfo(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType type, int tier, boolean extended) {
        return getValidUpgrades().containsKey(type);
    }

    @Override public void provideInfo(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType type, int tier,
            java.util.List<Component> info, boolean extended) {
        info.add(com.hbm.tileentity.IUpgradeInfoProvider.getStandardLabel(com.hbm.blocks.ModBlocks.MACHINE_PUREX.get()));
    }

    private void prepareTanks() {
        var recipe = getRecipe();
        if (recipe == null) return;
        for (int i = 0; i < inputTanks.length; i++) {
            var fluid = recipe.inputFluid != null && i < recipe.inputFluid.length ? recipe.inputFluid[i] : null;
            var tank = inputTanks[i];
            if (tank.getFill() == 0) {
                tank.setType(fluid == null ? Fluids.NONE.get() : fluid.type);
                tank.withPressure(fluid == null ? 0 : fluid.pressure);
            }
            tank.changeTankSize(Math.max(24_000, Math.max(tank.getFill(), fluid == null ? 0 : fluid.fill * 2)));
        }
        var fluid = recipe.outputFluid != null && recipe.outputFluid.length > 0 ? recipe.outputFluid[0] : null;
        var tank = outputTanks[0];
        if (tank.getFill() == 0) {
            tank.setType(fluid == null ? Fluids.NONE.get() : fluid.type);
            tank.withPressure(fluid == null ? 0 : fluid.pressure);
        }
        tank.changeTankSize(Math.max(24_000, Math.max(tank.getFill(), fluid == null ? 0 : fluid.fill * 2)));
    }

    /** Atomic multi-output processing: validate all slots and tanks before consuming energy. */
    private void processRecipe() {
        didProcess = false;
        var recipe = getRecipe();
        if (recipe == null || (recipe.isPooled() &&
                !recipe.isPartOfPool(com.hbm.items.machine.ItemBlueprints.grabPool(inventory.getStackInSlot(1))))) {
            progress = 0;
            return;
        }
        int inputs = recipe.inputItem == null ? 0 : recipe.inputItem.length;
        int outputs = recipe.outputItem == null ? 0 : recipe.outputItem.length;
        if (recipe.duration <= 0 || recipe.power < 0 || inputs > 3 || outputs > 6
                || (recipe.inputFluid != null && recipe.inputFluid.length > 3)
                || (recipe.outputFluid != null && recipe.outputFluid.length > 1)) {
            progress = 0;
            return;
        }
        for (int i = 0; i < inputs; i++) {
            if (recipe.inputItem[i] == null ||
                    !recipe.inputItem[i].matchesRecipe(inventory.getStackInSlot(4 + i), false)) return;
        }
        if (recipe.inputFluid != null) for (int i = 0; i < recipe.inputFluid.length; i++) {
            var fluid = recipe.inputFluid[i];
            if (fluid == null || inputTanks[i].getTankType() != fluid.type ||
                    inputTanks[i].getPressure() != fluid.pressure ||
                    inputTanks[i].getFill() < fluid.fill) return;
        }
        for (int i = 0; i < outputs; i++) {
            var output = recipe.outputItem[i];
            if (output == null) return;
            var existing = inventory.getStackInSlot(7 + i);
            var possibilities = output.getAllPossibilities();
            if (possibilities == null || possibilities.length == 0) return;
            for (var result : possibilities) {
                if (result == null || result.isEmpty()) continue;
                if (!existing.isEmpty() && !net.minecraft.world.item.ItemStack.isSameItemSameTags(existing, result))
                    return;
                if (existing.getCount() + result.getCount() >
                        Math.min(inventory.getSlotLimit(7 + i), result.getMaxStackSize())) return;
            }
        }
        if (recipe.outputFluid != null && recipe.outputFluid.length > 0) {
            var fluid = recipe.outputFluid[0];
            if (fluid == null || (outputTanks[0].getFill() > 0 &&
                    (outputTanks[0].getTankType() != fluid.type ||
                            outputTanks[0].getPressure() != fluid.pressure)) ||
                    (long) outputTanks[0].getFill() + fluid.fill > outputTanks[0].getCapacity()) return;
        }
        maxPower = Math.max(1_000_000L, Math.max(power, recipe.power * 100L));
        double powerFactor = 1D - upgradeManager.getLevel(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.POWER) * 0.25D
                + upgradeManager.getLevel(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.SPEED)
                + upgradeManager.getLevel(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.OVERDRIVE) * 10D / 3D;
        long required = Math.max(0L, (long) (recipe.power * powerFactor));
        if (power < required) return;
        power -= required;
        progress += 1D + Math.min(3, upgradeManager.getLevel(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.SPEED)) / 3D
                + Math.min(3, upgradeManager.getLevel(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.OVERDRIVE));
        didProcess = true;
        setChanged();
        if (progress < recipe.duration) return;
        progress -= recipe.duration;
        for (int i = 0; i < inputs; i++)
            inventory.extractItem(4 + i, recipe.inputItem[i].getStackSize(), false);
        if (recipe.inputFluid != null) for (int i = 0; i < recipe.inputFluid.length; i++)
            inputTanks[i].setFill(inputTanks[i].getFill() - recipe.inputFluid[i].fill);
        for (int i = 0; i < outputs; i++) {
            var result = recipe.outputItem[i].collapse();
            if (result == null || result.isEmpty()) continue;
            var existing = inventory.getStackInSlot(7 + i);
            if (!existing.isEmpty()) result.setCount(result.getCount() + existing.getCount());
            inventory.setStackInSlot(7 + i, result);
        }
        if (recipe.outputFluid != null && recipe.outputFluid.length > 0) {
            var fluid = recipe.outputFluid[0];
            if (outputTanks[0].getFill() == 0) {
                outputTanks[0].setType(fluid.type);
                outputTanks[0].withPressure(fluid.pressure);
            }
            outputTanks[0].setFill(outputTanks[0].getFill() + fluid.fill);
        }
    }

    @Override public boolean hasPermission(Player player) {
        return player.containerMenu instanceof ContainerMachinePUREX menu
                && menu.machine == this && menu.stillValid(player);
    }

    @Override public void receiveControl(CompoundTag data) {
        if (level != null && !level.isClientSide && data != null && data.contains("recipe", 8))
            selectRecipe(data.getString("recipe"));
    }

    /** Server-authoritative selection; never accepts an unknown or locked recipe. */
    public boolean selectRecipe(String id) {
        if (level == null || level.isClientSide || id == null || id.length() > 512) return false;
        if (id.isEmpty()) {
            selectedRecipe = "";
            progress = 0;
            didProcess = false;
            setChanged();
            return true;
        }
        var recipe = com.hbm.inventory.recipes.PUREXRecipes.INSTANCE.recipeNameMap.get(id);
        if (recipe == null || (recipe.isPooled()
                && !recipe.isPartOfPool(com.hbm.items.machine.ItemBlueprints.grabPool(inventory.getStackInSlot(1)))))
            return false;
        if (!id.equals(selectedRecipe)) {
            selectedRecipe = id;
            progress = 0;
            didProcess = false;
            setChanged();
        }
        return true;
    }

    public com.hbm.inventory.recipes.loader.GenericRecipe getRecipe() {
        return com.hbm.inventory.recipes.PUREXRecipes.INSTANCE.recipeNameMap.get(selectedRecipe);
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return inputTanks;
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        FluidTankHBM[] tanks = Arrays.copyOf(
                inputTanks, inputTanks.length + outputTanks.length);

        System.arraycopy(outputTanks, 0, tanks,
                inputTanks.length, outputTanks.length);

        return tanks;
    }

    @Override
    public FluidTankHBM[] getSendingTanks() {
        return outputTanks;
    }

    @Override public @NotNull Component getDisplayName() { return Component.translatable("container.hbm.machine_purex"); }
    @Override public @NotNull AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory, @NotNull Player player) {
        return new ContainerMachinePUREX(id, inventory, this);
    }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public long getReceiverSpeed() { return maxPower; }
    @Override public long transferPower(long amount) {
        long accepted = Math.min(Math.max(0, amount), Math.max(0, maxPower - power));
        power += accepted;
        return amount - accepted;
    }
    @Override public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
    }
    @Override public void setPower(long value) { power = Math.max(0L, Math.min(value, maxPower)); }
    @Override public boolean canConnect(FluidTypeHBM type, Direction side) {
        for (FluidTankHBM tank : inputTanks) if (tank.getTankType() == type) return true;
        for (FluidTankHBM tank : outputTanks) if (tank.getTankType() == type) return true;
        return false;
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeLong(maxPower);
        buf.writeBoolean(didProcess);
        buf.writeBoolean(frame);
        new net.minecraft.network.FriendlyByteBuf(buf).writeUtf(selectedRecipe, 512);
        buf.writeDouble(progress);
        for (FluidTankHBM tank : inputTanks) tank.serialize(buf);
        for (FluidTankHBM tank : outputTanks) tank.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        maxPower = buf.readLong();
        didProcess = buf.readBoolean();
        frame = buf.readBoolean();
        selectedRecipe = new net.minecraft.network.FriendlyByteBuf(buf).readUtf(512);
        progress = buf.readDouble();
        for (FluidTankHBM tank : inputTanks) tank.deserialize(buf);
        for (FluidTankHBM tank : outputTanks) tank.deserialize(buf);
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        for (int i = 0; i < inputTanks.length; i++) inputTanks[i].writeToNBT(tag, "i" + i);
        outputTanks[0].writeToNBT(tag, "o0");
        tag.putLong("power", power);
        tag.putLong("maxPower", maxPower);
        tag.putBoolean("didProcess", didProcess);
        tag.putBoolean("frame", frame);
        tag.putString("selectedRecipe", selectedRecipe);
        tag.putDouble("progress", progress);
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("inventory"));
        for (int i = 0; i < inputTanks.length; i++) inputTanks[i].readFromNBT(tag, "i" + i);
        outputTanks[0].readFromNBT(tag, "o0");
        power = tag.getLong("power");
        maxPower = tag.contains("maxPower") ? tag.getLong("maxPower") : 1_000_000L;
        didProcess = tag.getBoolean("didProcess");
        frame = tag.getBoolean("frame");
        selectedRecipe = tag.getString("selectedRecipe");
        progress = tag.getDouble("progress");
    }
}
