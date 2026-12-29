package com.hbm.tileentity.machine;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.container.ContainerMachineAssemblyMachine;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Сборочная машина: серверный цикл рецептов, 17 слотов, HE и два бака. */
public class TileEntityMachineAssemblyMachine extends TileEntityMachineBase
        implements MenuProvider, WorldlyContainer, IEnergyReceiver, IFluidStandardTransceiver, IFluidHandler, com.hbm.interfaces.IControlReceiver, com.hbm.tileentity.IUpgradeInfoProvider {
    public static final int TANK_CAPACITY = 4_000;
    public static final long MAX_POWER = 100_000;
    public final AssemblyMachineAnimation animation = new AssemblyMachineAnimation();
    private com.hbm.sound.AudioWrapper audio;
    private boolean wasRunning;
    private long power;
    private long maxPower = MAX_POWER;
    public double progress;
    public boolean didProcess;
    private int status;
    public long powerRequirement;
    public final com.hbm.inventory.UpgradeManagerNT upgradeManager = new com.hbm.inventory.UpgradeManagerNT();
    public String selectedRecipe = "";
    public final FluidTankHBM inputTank = new FluidTankHBM(Fluids.NONE.get(), TANK_CAPACITY);
    public final FluidTankHBM outputTank = new FluidTankHBM(Fluids.NONE.get(), TANK_CAPACITY);
    private final ItemStackHandler inventory = new ItemStackHandler(17) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return switch (slot) {
                case 0 -> stack.getItem() instanceof IBatteryItem;
                case 1 -> stack.getItem() instanceof ItemBlueprints;
                case 2, 3 -> stack.getItem() instanceof ItemMachineUpgrade upgrade
                        && (upgrade.type == ItemMachineUpgrade.UpgradeType.SPEED
                        || upgrade.type == ItemMachineUpgrade.UpgradeType.POWER
                        || upgrade.type == ItemMachineUpgrade.UpgradeType.OVERDRIVE);
                case 16 -> false;
                default -> true;
            };
        }
    };
    private LazyOptional<IItemHandler> automationCap = LazyOptional.of(() -> new SidedInvWrapper(this, Direction.UP));
    private LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> this);

    public TileEntityMachineAssemblyMachine(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_ASSEMBLY_MACHINE.get(), pos, state);
    }
    public ItemStackHandler getItemHandler() { return inventory; }
    @Override public Component getDisplayName() { return Component.translatable("container.machineAssemblyMachine"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory player, Player viewer) {
        return new ContainerMachineAssemblyMachine(id, player, this);
    }
    public com.hbm.inventory.recipes.loader.GenericRecipe getRecipe() {
        return com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.recipeNameMap.get(selectedRecipe);
    }
    public boolean hasBlueprint() {
        var recipe = getRecipe();
        return recipe != null && (!recipe.isPooled()
                || recipe.isPartOfPool(ItemBlueprints.grabPool(inventory.getStackInSlot(1))));
    }
    /** Выбор авторитетен на сервере; неподходящий чертёж не обходит проверку через пакет. */
    public boolean selectRecipe(String id) {
        if (id == null || id.length() > 512 || level != null && level.isClientSide) return false;
        if (id.isEmpty()) {
            selectedRecipe = ""; resetProgress();
            setChanged();
            return true;
        }
        var recipe = com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.recipeNameMap.get(id);
        if (recipe == null || recipe.isPooled()
                && !recipe.isPartOfPool(ItemBlueprints.grabPool(inventory.getStackInSlot(1)))) return false;
        if (!selectedRecipe.equals(id)) {
            selectedRecipe = id; resetProgress();
            var fluid = recipe.inputFluid == null || recipe.inputFluid.length == 0 ? null : recipe.inputFluid[0];
            if (fluid == null) {
                inputTank.setFill(0); inputTank.setType(Fluids.NONE.get()); inputTank.withPressure(0);
            } else {
                if (inputTank.getTankType() != fluid.type || inputTank.getPressure() != fluid.pressure) inputTank.setFill(0);
                inputTank.changeTankSize(Math.max(inputTank.getFill(), Math.max(TANK_CAPACITY, fluid.fill * 2)));
                inputTank.setType(fluid.type); inputTank.withPressure(fluid.pressure);
            }
            prepareSelectedTanks();
            setChanged();
        }
        return true;
    }
    private void prepareSelectedTanks() {
        var recipe = getRecipe();
        if (recipe == null || !hasBlueprint()) return;
        var oldInput = inputTank.getTankType(); var oldOutput = outputTank.getTankType();
        int inputCapacity = inputTank.getCapacity(), outputCapacity = outputTank.getCapacity();
        int inputPressure = inputTank.getPressure(), outputPressure = outputTank.getPressure();
        var needed = recipe.inputFluid == null || recipe.inputFluid.length == 0 ? null : recipe.inputFluid[0];
        if (inputTank.getFill() == 0) {
            inputTank.changeTankSize(Math.max(TANK_CAPACITY, needed == null ? 0 : needed.fill * 2));
            inputTank.setType(needed == null ? Fluids.NONE.get() : needed.type);
            inputTank.withPressure(needed == null ? 0 : needed.pressure);
        }
        var fluid = recipe.outputFluid == null || recipe.outputFluid.length == 0 ? null : recipe.outputFluid[0];
        outputTank.changeTankSize(Math.max(outputTank.getFill(), Math.max(TANK_CAPACITY, fluid == null ? 0 : fluid.fill * 2)));
        if (outputTank.getFill() == 0) {
            outputTank.setType(fluid == null ? Fluids.NONE.get() : fluid.type);
            outputTank.withPressure(fluid == null ? 0 : fluid.pressure);
        }
        if (oldInput != inputTank.getTankType() || oldOutput != outputTank.getTankType()
                || inputCapacity != inputTank.getCapacity() || outputCapacity != outputTank.getCapacity()
                || inputPressure != inputTank.getPressure() || outputPressure != outputTank.getPressure()) setChanged();
    }
    @Override public boolean hasPermission(Player player) {
        return isUsableByPlayer(player) && player.containerMenu instanceof ContainerMachineAssemblyMachine menu
                && menu.getMachine() == this;
    }
    @Override public void receiveControl(CompoundTag data) {
        if (level != null && !level.isClientSide && data != null && data.contains("recipe", 8))
            selectRecipe(data.getString("recipe"));
    }
    public String getStatusKey() {
        return "gui.hbm.assembly_machine." + switch (status) {
            case 1 -> "running";
            case 2 -> "no_power";
            case 3 -> "no_input";
            case 4 -> "full_output";
            case 5 -> "blueprint";
            default -> "select";
        };
    }
    public int getActivityIndicator() { return didProcess ? 2 : getRecipe() != null ? 1 : 0; }
    public int getEnergyIndicator() { return didProcess ? 2 : hasBlueprint() && power >= powerRequirement ? 1 : 0; }
    public double getSpeedMultiplier() {
        return 1D + upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED) / 3D
                + upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE);
    }
    public long getPowerRequirement() {
        var recipe = getRecipe();
        if (recipe == null) return 0;
        double factor = 1D - upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER) * 0.25D
                + upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED)
                + upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE) * 10D / 3D;
        return (long) (recipe.power * factor);
    }
    private void resetProgress() {
        if (progress != 0) setChanged();
        progress = 0; didProcess = false; status = 0; powerRequirement = 0;
    }

    /** Все входы и выходы проверяются до оплаты тика; ресурсы списываются при завершении. */
    private void processRecipe() {
        didProcess = false;
        var recipe = getRecipe();
        if (recipe == null || !hasBlueprint()) {
            resetProgress(); status = recipe == null ? 0 : 5; return;
        }
        // Группа пластин переключается по первому входу, как в ModuleMachineBase эталона.
        if (recipe.autoSwitchGroup != null && !inventory.getStackInSlot(4).isEmpty()
                && (recipe.inputItem == null || recipe.inputItem.length == 0
                || !recipe.inputItem[0].matchesRecipe(inventory.getStackInSlot(4), true))) {
            var group = com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.autoSwitchGroups.get(recipe.autoSwitchGroup);
            if (group != null) for (var next : group) {
                if (next != recipe && next.inputItem != null && next.inputItem.length > 0
                        && next.inputItem[0].matchesRecipe(inventory.getStackInSlot(4), true)
                        && selectRecipe(next.getInternalName())) return;
            }
        }
        powerRequirement = getPowerRequirement();
        status = getBlockage(recipe);
        if (status != 0) { if (progress != 0) { progress = 0; setChanged(); } return; }
        // Нехватка энергии приостанавливает оплаченный прогресс без бесплатного продвижения.
        if (power < powerRequirement) { status = 2; return; }
        power -= powerRequirement;
        progress += Math.min(getSpeedMultiplier(), recipe.duration);
        didProcess = true; status = 1; setChanged();
        if (progress + 1E-9 < recipe.duration) return;
        progress = Math.max(0, progress - recipe.duration);
        if (recipe.inputItem != null) for (int i = 0; i < recipe.inputItem.length; i++)
            inventory.extractItem(4 + i, recipe.inputItem[i].getStackSize(), false);
        if (recipe.inputFluid != null && recipe.inputFluid.length > 0)
            inputTank.setFill(inputTank.getFill() - recipe.inputFluid[0].fill);
        if (recipe.outputItem != null && recipe.outputItem.length > 0) {
            ItemStack result = recipe.outputItem[0].collapse();
            ItemStack existing = inventory.getStackInSlot(16);
            if (!existing.isEmpty()) result.setCount(existing.getCount() + result.getCount());
            inventory.setStackInSlot(16, result);
        }
        if (recipe.outputFluid != null && recipe.outputFluid.length > 0) {
            var fluid = recipe.outputFluid[0];
            if (outputTank.getFill() == 0) { outputTank.setType(fluid.type); outputTank.withPressure(fluid.pressure); }
            outputTank.setFill(outputTank.getFill() + fluid.fill);
        }
    }
    private int getBlockage(com.hbm.inventory.recipes.loader.GenericRecipe recipe) {
        if (!com.hbm.inventory.recipes.AssemblyMachineRecipes.isValidRecipe(recipe)) return 3;
        if (recipe.inputItem != null) for (int i = 0; i < recipe.inputItem.length; i++)
            if (!recipe.inputItem[i].matchesRecipe(inventory.getStackInSlot(4 + i), false)) return 3;
        if (recipe.inputFluid != null && recipe.inputFluid.length > 0) {
            var fluid = recipe.inputFluid[0];
            if (inputTank.getTankType() != fluid.type || inputTank.getPressure() != fluid.pressure
                    || inputTank.getFill() < fluid.fill) return 3;
        }
        if (!com.hbm.inventory.recipes.AssemblyMachineRecipes.canAcceptItemOutput(
                recipe, inventory.getStackInSlot(16), inventory.getSlotLimit(16))) return 4;
        if (recipe.outputFluid != null && recipe.outputFluid.length > 0) {
            var fluid = recipe.outputFluid[0];
            if (outputTank.getFill() > 0 && (outputTank.getTankType() != fluid.type || outputTank.getPressure() != fluid.pressure)) return 4;
            if ((long) outputTank.getFill() + fluid.fill > outputTank.getCapacity()) return 4;
        }
        return 0;
    }
    @Override public java.util.HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
        var allowed = new java.util.HashMap<ItemMachineUpgrade.UpgradeType, Integer>();
        allowed.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
        allowed.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
        allowed.put(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3);
        return allowed;
    }
    @Override public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int tier, boolean extended) {
        return getValidUpgrades().containsKey(type);
    }
    @Override public void provideInfo(ItemMachineUpgrade.UpgradeType type, int tier, java.util.List<Component> info, boolean extended) {
        info.add(com.hbm.tileentity.IUpgradeInfoProvider.getStandardLabel(com.hbm.blocks.ModBlocks.MACHINE_ASSEMBLY_MACHINE.get()));
    }
    public void tick() {
        if (level == null) return;
        if (level.isClientSide) { tickClient(); return; }
        upgradeManager.checkSlots(this, inventory, 2, 3);
        var recipe = getRecipe();
        long desired = recipe == null ? MAX_POWER : Math.max(recipe.power * 100, getPowerRequirement());
        long capacity = Math.max(power, Math.max(MAX_POWER, desired));
        if (maxPower != capacity) { maxPower = capacity; setChanged(); }
        prepareSelectedTanks();
        for (Library.PosDir port : getPortConnections()) {
            trySubscribe(level, port.pos(), port.dir());
            if (inputTank.getTankType() != Fluids.NONE.get())
                trySubscribe(inputTank.getTankType(), level, port.pos(), port.dir());
            if (outputTank.getFill() > 0) tryProvide(outputTank, level, port.pos(), port.dir());
        }
        long charged = Library.chargeTEFromItems(inventory, 0, power, maxPower);
        if (charged != power) { power = charged; setChanged(); }
        processRecipe();
        if (level.getGameTime() % 10 == 0) networkPackNT(25);
    }
    private void tickClient() {
        animation.tick(didProcess);
        if (didProcess) {
            if (audio == null) {
                audio = com.hbm.sound.SoundHelper.createLoopedSound(com.hbm.sound.ModSounds.ASSEMBLY_MOTOR.get(),
                        worldPosition.getX() + 0.5F, worldPosition.getY() + 0.5F, worldPosition.getZ() + 0.5F,
                        0.5F, 15F, 0.75F, 20);
                audio.startSound();
            }
            audio.keepAlive();
            if (animation.strike) playAssemblySound(com.hbm.sound.ModSounds.ASSEMBLY_STRIKE.get(), 0.5F, 1F);
            if (animation.ringStarted) playAssemblySound(com.hbm.sound.ModSounds.ASSEMBLY_START.get(), 0.25F, 1.25F + level.random.nextFloat() * 0.25F);
        } else {
            stopAudio();
            if (wasRunning) playAssemblySound(com.hbm.sound.ModSounds.ASSEMBLY_STOP.get(), 0.25F, 1.5F);
        }
        wasRunning = didProcess;
    }
    private void playAssemblySound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                sound, net.minecraft.sounds.SoundSource.BLOCKS, volume, pitch, false);
    }
    private void stopAudio() { if (audio != null) { audio.stopSound(); audio = null; } }
    @Override public void setRemoved() { stopAudio(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { stopAudio(); super.onChunkUnloaded(); }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public void setPower(long amount) { power = Math.max(0, Math.min(maxPower, amount)); setChanged(); }
    @Override public long transferPower(long offered) {
        if (offered <= 0) return offered;
        long accepted = Math.min(offered, maxPower - power);
        if (accepted > 0) setPower(power + accepted);
        return offered - accepted;
    }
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
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{inputTank}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{outputTank}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{inputTank, outputTank}; }
    @Override public int getTanks() { return 2; }
    @Override public FluidStack getFluidInTank(int tank) { return getAllTanks()[tank].getFluid(); }
    @Override public int getTankCapacity(int tank) { return getAllTanks()[tank].getCapacity(); }
    @Override public boolean isFluidValid(int tank, FluidStack stack) {
        return tank == 0 && inputTank.getPressure() == 0 && inputTank.isFluidValid(stack);
    }
    @Override public int fill(FluidStack stack, FluidAction action) {
        if (inputTank.getPressure() != 0) return 0;
        int filled = inputTank.fill(stack, action);
        if (filled > 0 && action.execute()) setChanged();
        return filled;
    }
    @Override public FluidStack drain(FluidStack stack, FluidAction action) {
        if (stack.isEmpty() || outputTank.getPressure() != 0) return FluidStack.EMPTY;
        FluidStack drained = outputTank.drain(stack, action);
        if (!drained.isEmpty() && action.execute()) setChanged();
        return drained;
    }
    @Override public FluidStack drain(int amount, FluidAction action) {
        if (amount <= 0 || outputTank.getPressure() != 0) return FluidStack.EMPTY;
        FluidStack drained = outputTank.drain(amount, action);
        if (!drained.isEmpty() && action.execute()) setChanged();
        return drained;
    }
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return automationCap.cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() {
        super.invalidateCaps(); automationCap.invalidate(); fluidCap.invalidate();
    }
    @Override public void reviveCaps() {
        super.reviveCaps();
        automationCap = LazyOptional.of(() -> new SidedInvWrapper(this, Direction.UP));
        fluidCap = LazyOptional.of(() -> this);
    }
    @Override public int getContainerSize() { return 17; }
    @Override public boolean isEmpty() {
        for (int i = 0; i < 17; i++) if (!inventory.getStackInSlot(i).isEmpty()) return false;
        return true;
    }
    @Override public ItemStack getItem(int slot) { return inventory.getStackInSlot(slot); }
    @Override public ItemStack removeItem(int slot, int amount) { return inventory.extractItem(slot, amount, false); }
    @Override public ItemStack removeItemNoUpdate(int slot) { return inventory.extractItem(slot, Integer.MAX_VALUE, false); }
    @Override public void setItem(int slot, ItemStack stack) { inventory.setStackInSlot(slot, stack); }
    @Override public boolean stillValid(Player player) { return isUsableByPlayer(player); }
    @Override public void clearContent() { for (int i = 0; i < 17; i++) setItem(i, ItemStack.EMPTY); }
    @Override public int[] getSlotsForFace(Direction side) { return java.util.stream.IntStream.range(4, 17).toArray(); }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return inventory.isItemValid(slot, stack); }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= 4 && slot < 16 && inventory.isItemValid(slot, stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return slot == 16; }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT()); tag.putLong("power", power);
        tag.putString("selectedRecipe", selectedRecipe);
        tag.putLong("maxPower", maxPower); tag.putDouble("progress", progress);
        tag.putBoolean("didProcess", didProcess); tag.putInt("status", status); tag.putLong("powerRequirement", powerRequirement);
        inputTank.writeToNBT(tag, "input"); outputTank.writeToNBT(tag, "output");
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
        power = Math.max(0, tag.getLong("power"));
        maxPower = Math.max(power, Math.max(MAX_POWER, tag.getLong("maxPower")));
        inputTank.readFromNBT(tag, "input"); outputTank.readFromNBT(tag, "output");
        String id = tag.getString("selectedRecipe");
        selectedRecipe = id.length() <= 512 ? id : "";
        progress = tag.getDouble("progress");
        var recipe = getRecipe();
        if (!Double.isFinite(progress) || progress < 0 || recipe == null || progress >= recipe.duration) progress = 0;
        didProcess = tag.getBoolean("didProcess"); status = tag.getInt("status");
        powerRequirement = Math.max(0, tag.getLong("powerRequirement"));
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf); new FriendlyByteBuf(buf).writeNbt(saveWithoutMetadata());
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        CompoundTag tag = new FriendlyByteBuf(buf).readNbt();
        if (tag != null) load(tag);
    }
}
