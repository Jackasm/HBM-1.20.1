package com.hbm.tileentity.machine;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.inventory.container.ContainerMachinePrecAss;

import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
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
import com.hbm.sound.AudioWrapper;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

/** Persistent PrecAss core state; processing and recipe module integration follow separately. */
public class TileEntityMachinePrecAss extends TileEntityMachineBase implements net.minecraft.world.WorldlyContainer, net.minecraftforge.fluids.capability.IFluidHandler, IEnergyReceiver, IFluidStandardTransceiver, MenuProvider, com.hbm.interfaces.IControlReceiver, com.hbm.tileentity.IUpgradeInfoProvider {
    public final ItemStackHandler inventory = new ItemStackHandler(22) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull net.minecraft.world.item.ItemStack stack) {
            return switch (slot) {
                case 0 -> stack.getItem() instanceof com.hbm.api.energy.IBatteryItem;
                case 1 -> stack.getItem() instanceof com.hbm.items.machine.ItemBlueprints;
                case 2, 3 -> stack.getItem() instanceof com.hbm.items.machine.ItemMachineUpgrade upgrade
                        && (upgrade.type == com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.SPEED
                        || upgrade.type == com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.POWER
                        || upgrade.type == com.hbm.items.machine.ItemMachineUpgrade.UpgradeType.OVERDRIVE);
                case 4, 5, 6, 7, 8, 9, 10, 11, 12 -> true;
                default -> false;
            };
        }
    };
    public final FluidTankHBM[] inputTanks = new FluidTankHBM[1];
    public final FluidTankHBM[] outputTanks = new FluidTankHBM[1];
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.of(() -> new SidedInvWrapper(this, Direction.UP));
    private LazyOptional<net.minecraftforge.fluids.capability.IFluidHandler> fluidCap = LazyOptional.of(() -> this);
    public long power;
    public long maxPower = 100_000L;
    public boolean didProcess;
    public final com.hbm.inventory.UpgradeManagerNT upgradeManager = new com.hbm.inventory.UpgradeManagerNT();
    public String selectedRecipe = "";
    public double progress;
    public double ring;
    public double prevRing;
    public final double[] armAngles = {45, -15, -5};
    public final double[] prevArmAngles = {45, -15, -5};
    public final double[] strikers = new double[4];
    public final double[] prevStrikers = new double[4];
    public boolean frame;
    private AudioWrapper audio;
    private boolean wasRunning;
    public double ringSpeed, ringTarget;
    public int ringDelay, strikerIndex, strikerDelay;
    public final boolean[] strikerDir = new boolean[4];

    public TileEntityMachinePrecAss(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_PRECASS.get(), pos, state);
        for (int i = 0; i < inputTanks.length; i++) inputTanks[i] = new FluidTankHBM(Fluids.NONE.get(), 4_000);
        outputTanks[0] = new FluidTankHBM(Fluids.NONE.get(), 4_000);
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            prevRing = ring;
            System.arraycopy(armAngles, 0, prevArmAngles, 0, armAngles.length);
            System.arraycopy(strikers, 0, prevStrikers, 0, strikers.length);
            tickAnimation();
            tickSounds();
            return;
        }
        upgradeManager.checkSlots(this, inventory, 2, 3);
        prepareTanks();
        var recipe = getRecipe();
        long capacity = Math.max(power, Math.max(100_000L, recipe == null ? 0L : recipe.power * 100L));
        if (capacity != maxPower) { maxPower = capacity; setChanged(); }
        long charged = Library.chargeTEFromItems(inventory, 0, power, maxPower);
        if (charged != power) setPower(charged);
        frame = !level.isEmptyBlock(worldPosition.above(3));
        for (Library.PosDir port : getPortConnections()) {
            trySubscribe(level, port.pos(), port.dir());
            for (FluidTankHBM tank : inputTanks) if (tank.getTankType() != Fluids.NONE.get()) trySubscribe(tank.getTankType(), level, port.pos(), port.dir());
            for (FluidTankHBM tank : outputTanks) if (tank.getFill() > 0) tryProvide(tank, level, port.pos(), port.dir());
        }
        processRecipe();
        if (level.getGameTime() % 10 == 0) networkPackNT(25);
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
        info.add(com.hbm.tileentity.IUpgradeInfoProvider.getStandardLabel(com.hbm.blocks.ModBlocks.MACHINE_PRECASS.get()));
    }

    private void prepareTanks() {
        var recipe = getRecipe();
        if (recipe == null) return;
        if (recipe.inputFluid != null && recipe.inputFluid.length > 0 && recipe.inputFluid[0] != null) {
            var fluid = recipe.inputFluid[0];
            var tank = inputTanks[0];
            tank.changeTankSize(Math.max(4_000, Math.max(tank.getFill(), fluid.fill * 2)));
            if (tank.getFill() == 0) {
                tank.setType(fluid.type);
                tank.withPressure(fluid.pressure);
            }
        }
        if (recipe.outputFluid != null && recipe.outputFluid.length > 0 && recipe.outputFluid[0] != null) {
            var fluid = recipe.outputFluid[0];
            var tank = outputTanks[0];
            tank.changeTankSize(Math.max(4_000, Math.max(tank.getFill(), fluid.fill * 2)));
            if (tank.getFill() == 0) {
                tank.setType(fluid.type);
                tank.withPressure(fluid.pressure);
            }
        }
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
        if (recipe.duration <= 0 || recipe.power < 0 || inputs > 9 || outputs > 9
                || (recipe.inputFluid != null && recipe.inputFluid.length > 1)
                || (recipe.outputFluid != null && recipe.outputFluid.length > 1)) {
            progress = 0;
            return;
        }
        for (int i = 0; i < inputs; i++) {
            if (recipe.inputItem[i] == null ||
                    !recipe.inputItem[i].matchesRecipe(inventory.getStackInSlot(4 + i), false)) return;
        }
        if (recipe.inputFluid != null && recipe.inputFluid.length > 0) {
            var fluid = recipe.inputFluid[0];
            if (fluid == null || inputTanks[0].getTankType() != fluid.type ||
                    inputTanks[0].getPressure() != fluid.pressure ||
                    inputTanks[0].getFill() < fluid.fill) return;
        }
        for (int i = 0; i < outputs; i++) {
            var output = recipe.outputItem[i];
            if (output == null) return;
            var existing = inventory.getStackInSlot(13 + i);
            var possibilities = output.getAllPossibilities();
            if (possibilities == null || possibilities.length == 0) return;
            for (var result : possibilities) {
                if (result == null || result.isEmpty()) continue;
                if (!existing.isEmpty() && !net.minecraft.world.item.ItemStack.isSameItemSameTags(existing, result))
                    return;
                if (existing.getCount() + result.getCount() >
                        Math.min(inventory.getSlotLimit(13 + i), result.getMaxStackSize())) return;
            }
        }
        if (recipe.outputFluid != null && recipe.outputFluid.length > 0) {
            var fluid = recipe.outputFluid[0];
            if (fluid == null || (outputTanks[0].getFill() > 0 &&
                    (outputTanks[0].getTankType() != fluid.type ||
                            outputTanks[0].getPressure() != fluid.pressure)) ||
                    (long) outputTanks[0].getFill() + fluid.fill > outputTanks[0].getCapacity()) return;
        }
        maxPower = Math.max(100_000L, Math.max(power, recipe.power * 100L));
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
        if (recipe.inputFluid != null && recipe.inputFluid.length > 0)
            inputTanks[0].setFill(inputTanks[0].getFill() - recipe.inputFluid[0].fill);
        for (int i = 0; i < outputs; i++) {
            var result = recipe.outputItem[i].collapse();
            if (result == null || result.isEmpty()) continue;
            var existing = inventory.getStackInSlot(13 + i);
            if (!existing.isEmpty()) result.setCount(result.getCount() + existing.getCount());
            inventory.setStackInSlot(13 + i, result);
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
        return player.containerMenu instanceof ContainerMachinePrecAss menu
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
        var recipe = com.hbm.inventory.recipes.PrecAssRecipes.INSTANCE.recipeNameMap.get(id);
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
        return com.hbm.inventory.recipes.PrecAssRecipes.INSTANCE.recipeNameMap.get(selectedRecipe);
    }

    /** Original precision assembler client-side ring, arm and striker timing. */
    private void tickAnimation() {
        var random = level.random;
        for (int i = 0; i < 4; i++) {
            if (strikerDir[i]) {
                strikers[i] = -0.75D;
                strikerDir[i] = false;
                playSound(com.hbm.sound.ModSounds.ASSEMBLY_STRIKE.get(), 0.5F, 1.25F);
            } else {
                strikers[i] = Math.min(0D, strikers[i] + 0.5D);
            }
        }
        if (ring != ringTarget) {
            double delta = Math.abs(ringTarget - ring);
            if (delta <= ringSpeed) ring = ringTarget;
            else ring += Math.copySign(ringSpeed, ringTarget - ring);
            if (ring == ringTarget) {
                double wrap = ringTarget >= 360D ? -360D : 360D;
                ringTarget += wrap;
                ring += wrap;
                prevRing += wrap;
                ringDelay = 100 + random.nextInt(21);
            }
        }
        if (didProcess) {
            if (ring == ringTarget && --ringDelay <= 0) {
                ringTarget += 45D * (random.nextBoolean() ? -1 : 1);
                ringSpeed = 10D + random.nextDouble() * 5D;
                playSound(com.hbm.sound.ModSounds.ASSEMBLY_START.get(), 0.25F, 1.25F + random.nextFloat() * 0.25F);
            }
            if (!armsWorking() && strikersRetracted()) moveArms(new double[]{45, -15, -5});
            if (armsWorking() && --strikerDelay <= 0) {
                strikerDir[strikerIndex] = true;
                strikerIndex = (strikerIndex + 1) % strikers.length;
                strikerDelay = strikerIndex == 3 ? 10 + random.nextInt(3) : 2;
            }
        } else {
            java.util.Arrays.fill(strikerDir, false);
            if (strikersRetracted()) moveArms(new double[]{45, -30, 45});
        }
    }

    private void tickSounds() {
        if (didProcess) {
            if (audio == null) {
                audio = com.hbm.sound.SoundHelper.createLoopedSound(
                        com.hbm.sound.ModSounds.ASSEMBLY_MOTOR.get(),
                        worldPosition.getX() + 0.5F, worldPosition.getY() + 0.5F, worldPosition.getZ() + 0.5F,
                        0.5F, 15F, 0.75F, 20);
                audio.startSound();
            }
            audio.keepAlive();
        } else {
            stopAudio();
            if (wasRunning) playSound(com.hbm.sound.ModSounds.ASSEMBLY_STOP.get(), 0.25F, 1.5F);
        }
        wasRunning = didProcess;
    }

    private void playSound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        level.playLocalSound(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D,
                worldPosition.getZ() + 0.5D, sound, net.minecraft.sounds.SoundSource.BLOCKS,
                volume, pitch, false);
    }

    private void stopAudio() {
        if (audio != null) { audio.stopSound(); audio = null; }
    }

    @Override public void setRemoved() { stopAudio(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { stopAudio(); super.onChunkUnloaded(); }

    private boolean armsWorking() {
        return armAngles[0] == 45 && armAngles[1] == -15 && armAngles[2] == -5;
    }

    private boolean strikersRetracted() {
        for (double striker : strikers) if (striker != 0D) return false;
        return true;
    }

    private void moveArms(double[] target) {
        for (int i = 0; i < 3; i++) {
            double difference = target[i] - armAngles[i];
            armAngles[i] += Math.copySign(Math.min(15D, Math.abs(difference)), difference);
        }
    }

    @Override public @NotNull Component getDisplayName() { return Component.translatable("container.machinePrecAss"); }
    @Override public @NotNull AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory, @NotNull Player player) {
        return new ContainerMachinePrecAss(id, inventory, this);
    }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public long getReceiverSpeed() { return maxPower; }
    @Override public long transferPower(long amount) {
        long accepted = Math.min(Math.max(0, amount), Math.max(0, maxPower - power));
        if (accepted > 0) setPower(power + accepted);
        return amount - accepted;
    }
    @Override public void setPower(long value) { power = Math.max(0L, Math.min(value, maxPower)); setChanged(); }
    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0) return amount;
        long remaining = IFluidStandardTransceiver.super.transferFluid(type, pressure, amount);
        if (remaining != amount) setChanged();
        return remaining;
    }
    @Override public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0) return;
        IFluidStandardTransceiver.super.useUpFluid(type, pressure, amount);
        setChanged();
    }
    @Override public boolean canConnect(FluidTypeHBM type, Direction side) { return true; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{inputTanks[0]}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{outputTanks[0]}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{inputTanks[0], outputTanks[0]}; }
    @Override public int getTanks() { return 2; }
    @Override public FluidStack getFluidInTank(int tank) { return getAllTanks()[tank].getFluid(); }
    @Override public int getTankCapacity(int tank) { return getAllTanks()[tank].getCapacity(); }
    @Override public boolean isFluidValid(int tank, FluidStack stack) {
        return tank == 0 && inputTanks[0].getPressure() == 0 && inputTanks[0].isFluidValid(stack);
    }
    @Override public int fill(FluidStack stack, FluidAction action) {
        if (inputTanks[0].getPressure() != 0) return 0;
        int filled = inputTanks[0].fill(stack, action);
        if (filled > 0 && action.execute()) setChanged();
        return filled;
    }
    @Override public FluidStack drain(FluidStack stack, FluidAction action) {
        if (stack.isEmpty() || outputTanks[0].getPressure() != 0) return FluidStack.EMPTY;
        FluidStack drained = outputTanks[0].drain(stack, action);
        if (!drained.isEmpty() && action.execute()) setChanged();
        return drained;
    }
    @Override public FluidStack drain(int amount, FluidAction action) {
        if (amount <= 0 || outputTanks[0].getPressure() != 0) return FluidStack.EMPTY;
        FluidStack drained = outputTanks[0].drain(amount, action);
        if (!drained.isEmpty() && action.execute()) setChanged();
        return drained;
    }
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() {
        super.invalidateCaps(); itemCapability.invalidate(); fluidCap.invalidate();
    }
    @Override public void reviveCaps() {
        super.reviveCaps();
        itemCapability = LazyOptional.of(() -> new SidedInvWrapper(this, Direction.UP));
        fluidCap = LazyOptional.of(() -> this);
    }
    @Override public int getContainerSize() { return 22; }
    @Override public boolean isEmpty() {
        for (int i = 0; i < 22; i++) if (!inventory.getStackInSlot(i).isEmpty()) return false;
        return true;
    }
    @Override public ItemStack getItem(int slot) { return inventory.getStackInSlot(slot); }
    @Override public ItemStack removeItem(int slot, int amount) { return inventory.extractItem(slot, amount, false); }
    @Override public ItemStack removeItemNoUpdate(int slot) { return inventory.extractItem(slot, Integer.MAX_VALUE, false); }
    @Override public void setItem(int slot, ItemStack stack) { inventory.setStackInSlot(slot, stack); }
    @Override public boolean stillValid(Player player) { return isUsableByPlayer(player); }
    @Override public void clearContent() { for (int i = 0; i < 22; i++) setItem(i, ItemStack.EMPTY); }
    @Override public int[] getSlotsForFace(Direction side) { return java.util.stream.IntStream.range(4, 22).toArray(); }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return inventory.isItemValid(slot, stack); }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= 4 && slot < 13 && inventory.isItemValid(slot, stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return slot >= 13 && slot < 22; }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        new net.minecraft.network.FriendlyByteBuf(buf).writeNbt(saveWithoutMetadata());
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        CompoundTag tag = new net.minecraft.network.FriendlyByteBuf(buf).readNbt();
        if (tag != null) load(tag);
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
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
        for (int i = 0; i < inputTanks.length; i++) inputTanks[i].readFromNBT(tag, "i" + i);
        outputTanks[0].readFromNBT(tag, "o0");
        power = Math.max(0L, tag.getLong("power"));
        maxPower = Math.max(power, Math.max(100_000L, tag.getLong("maxPower")));
        didProcess = tag.getBoolean("didProcess");
        frame = tag.getBoolean("frame");
        String id = tag.getString("selectedRecipe");
        selectedRecipe = id.length() <= 512 ? id : "";
        progress = tag.getDouble("progress");
        var recipe = getRecipe();
        if (!Double.isFinite(progress) || progress < 0 || recipe == null || progress >= recipe.duration) progress = 0;
    }
}
