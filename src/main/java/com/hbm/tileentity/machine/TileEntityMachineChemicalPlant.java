package com.hbm.tileentity.machine;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineChemicalPlant;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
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

/** Химический завод: серверный цикл, шесть резервуаров и раскладка 22 слотов эталона. */
public class TileEntityMachineChemicalPlant extends TileEntityMachineBase
        implements IEnergyReceiver, IFluidStandardTransceiver, IUpgradeInfoProvider,
        IControlReceiver, MenuProvider, WorldlyContainer, IFluidHandler, com.hbm.blocks.ICraftingMachine {
    @Override public com.hbm.inventory.recipes.RecipeType getRecipeType() { return com.hbm.inventory.recipes.RecipeType.CHEMICAL_PLANT; }

    public static final int TANK_CAPACITY = 24_000;
    public long power;
    public long maxPower = 100_000;
    private com.hbm.sound.AudioWrapper audio;
    public boolean didProcess;
    public int status;
    public long powerRequirement;
    public boolean frame;
    public int anim;
    public int prevAnim;
    public double progress;
    public String selectedRecipe = "";

    public final FluidTankHBM[] inputTanks = new FluidTankHBM[3];
    public final FluidTankHBM[] outputTanks = new FluidTankHBM[3];
    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
    private final ItemStackHandler inventory = new ItemStackHandler(22) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return switch (slot) {
                case 0 -> stack.getItem() instanceof IBatteryItem;
                case 1 -> stack.getItem() instanceof ItemBlueprints;
                case 2, 3 -> stack.getItem() instanceof ItemMachineUpgrade upgrade
                        && getValidUpgrades().containsKey(upgrade.type);
                case 7, 8, 9, 13, 14, 15, 19, 20, 21 -> false;
                default -> true;
            };
        }
    };
    // Полный инвентарь нужен общему демонтажу; стороны открывают только разрешённый IO.
    private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> inventory);
    private LazyOptional<IItemHandler> automationCap = LazyOptional.of(() ->
            new SidedInvWrapper(this, Direction.UP));

    private final IFluidHandler forgeFluids = createFluidHandler();
    private LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> forgeFluids);

    /** Forge IO ограничен входом/выходом и нулевым PU: обычный FluidStack не хранит давление HBM. */
    private IFluidHandler createFluidHandler() {
        return new IFluidHandler() {
            @Override public int getTanks() { return 6; }
            @Override public FluidStack getFluidInTank(int index) { return getAllTanks()[index].getFluid(); }
            @Override public int getTankCapacity(int index) { return TANK_CAPACITY; }
            @Override public boolean isFluidValid(int index, FluidStack stack) {
                return index < 3 && inputTanks[index].getPressure() == 0 && inputTanks[index].isFluidValid(stack);
            }
            @Override public int fill(FluidStack resource, FluidAction action) {
                int filled = 0;
                for (FluidTankHBM tank : inputTanks) {
                    if (tank.getPressure() != 0 || filled == resource.getAmount()) continue;
                    var remaining = resource.copy();
                    remaining.setAmount(resource.getAmount() - filled);
                    filled += tank.fill(remaining, action);
                }
                if (filled > 0 && action.execute()) setChanged();
                return filled;
            }
            @Override public FluidStack drain(FluidStack resource, FluidAction action) {
                if (resource.isEmpty()) return FluidStack.EMPTY;
                var result = FluidStack.EMPTY;
                for (FluidTankHBM tank : outputTanks) {
                    if (tank.getPressure() != 0 || !tank.isFluidValid(resource)) continue;
                    var requested = resource.copy();
                    requested.setAmount(resource.getAmount() - result.getAmount());
                    var part = tank.drain(requested, action);
                    if (result.isEmpty()) result = part;
                    else result.grow(part.getAmount());
                    if (result.getAmount() >= resource.getAmount()) break;
                }
                if (!result.isEmpty() && action.execute()) setChanged();
                return result;
            }
            @Override public FluidStack drain(int maxDrain, FluidAction action) {
                if (maxDrain <= 0) return FluidStack.EMPTY;
                for (FluidTankHBM tank : outputTanks) {
                    if (tank.getPressure() != 0 || tank.getFill() == 0) continue;
                    var request = tank.getFluid();
                    request.setAmount(maxDrain);
                    return drain(request, action);
                }
                return FluidStack.EMPTY;
            }
        };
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

    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return (side == null ? inventoryCap : automationCap).cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        fluidCap.invalidate();
        inventoryCap.invalidate();
        automationCap.invalidate();
    }

    @Override public void reviveCaps() {
        super.reviveCaps();
        fluidCap = LazyOptional.of(() -> forgeFluids);
        inventoryCap = LazyOptional.of(() -> inventory);
        automationCap = LazyOptional.of(() -> new SidedInvWrapper(this, Direction.UP));
    }

    // Общая прокси порта читает WorldlyContainer и IFluidHandler ядра.
    @Override public int getContainerSize() { return inventory.getSlots(); }
    @Override public boolean isEmpty() {
        for (int i = 0; i < inventory.getSlots(); i++) if (!inventory.getStackInSlot(i).isEmpty()) return false;
        return true;
    }
    @Override public ItemStack getItem(int slot) { return inventory.getStackInSlot(slot); }
    @Override public ItemStack removeItem(int slot, int amount) { return inventory.extractItem(slot, amount, false); }
    @Override public ItemStack removeItemNoUpdate(int slot) { return inventory.extractItem(slot, Integer.MAX_VALUE, false); }
    @Override public void setItem(int slot, ItemStack stack) { inventory.setStackInSlot(slot, stack); }
    @Override public boolean stillValid(Player player) { return isUsableByPlayer(player); }
    @Override public void clearContent() {
        for (int i = 0; i < inventory.getSlots(); i++) inventory.setStackInSlot(i, ItemStack.EMPTY);
    }
    @Override public int[] getSlotsForFace(Direction side) { return java.util.stream.IntStream.range(4, 22).toArray(); }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return inventory.isItemValid(slot, stack); }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= 4 && inventory.isItemValid(slot, stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= 7 && slot <= 9 || slot >= 13 && slot <= 15 || slot >= 19 && slot <= 21;
    }
    @Override public int getTanks() { return 6; }
    @Override public FluidStack getFluidInTank(int index) { return forgeFluids.getFluidInTank(index); }
    @Override public int getTankCapacity(int index) { return TANK_CAPACITY; }
    @Override public boolean isFluidValid(int index, FluidStack stack) { return forgeFluids.isFluidValid(index, stack); }
    @Override public int fill(FluidStack stack, FluidAction action) { return forgeFluids.fill(stack, action); }
    @Override public FluidStack drain(FluidStack stack, FluidAction action) { return forgeFluids.drain(stack, action); }
    @Override public FluidStack drain(int amount, FluidAction action) { return forgeFluids.drain(amount, action); }

    public TileEntityMachineChemicalPlant(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_CHEMICAL_PLANT.get(), pos, state);
        for (int i = 0; i < 3; i++) {
            inputTanks[i] = new FluidTankHBM(Fluids.NONE.get(), TANK_CAPACITY);
            outputTanks[i] = new FluidTankHBM(Fluids.NONE.get(), TANK_CAPACITY);
        }
    }

    public ItemStackHandler getItemHandler() { return inventory; }

    @Override public Component getDisplayName() {
        return Component.translatable("container.machineChemicalPlant");
    }

    @Override public AbstractContainerMenu createMenu(int id,
            Inventory player, Player viewer) {
        return new ContainerMachineChemicalPlant(id, player, this);
    }

    @Override public boolean canConnect(FluidTypeHBM type, Direction side) { return true; }

    @Override public FluidTankHBM[] getReceivingTanks() { return inputTanks; }
    @Override public FluidTankHBM[] getSendingTanks() { return outputTanks; }
    public FluidTankHBM[] getAllTanks() {
        return new FluidTankHBM[]{inputTanks[0], inputTanks[1], inputTanks[2],
                outputTanks[0], outputTanks[1], outputTanks[2]};
    }

    private ItemStack[] getSlots() {
        ItemStack[] slots = new ItemStack[inventory.getSlots()];
        for (int i = 0; i < slots.length; i++) slots[i] = inventory.getStackInSlot(i);
        return slots;
    }

    public void tick() {
        if (level == null) return;
        if (!level.isClientSide) {
            prepareTanks();
            for (Library.PosDir connection : getPortConnections()) {
                trySubscribe(level, connection.pos(), connection.dir());
                for (FluidTankHBM tank : inputTanks)
                    trySubscribe(tank.getTankType(), level, connection.pos(), connection.dir());
                for (FluidTankHBM tank : outputTanks)
                    tryProvide(tank, level, connection.pos(), connection.dir());
            }
            power = Library.chargeTEFromItems(inventory, 0, power, maxPower);
            upgradeManager.checkSlots(this, inventory, 2, 3);
            ItemStack[] slots = getSlots();
            for (int i = 0; i < 3; i++) {
                if (inputTanks[i].loadTank(10 + i, 13 + i, slots, inventory)) setChanged();
                if (outputTanks[i].unloadTank(16 + i, 19 + i, slots, inventory)) setChanged();
            }
            processRecipes();
            networkPackNT(25);
        } else {
            prevAnim = anim;
            if (didProcess) anim++;
            tickAudio();
            if (level.getGameTime() % 20 == 0)
                frame = !level.getBlockState(worldPosition.above(3)).isAir();
        }

    }


    private void tickAudio() {
        var client = net.minecraft.client.Minecraft.getInstance();
        var listener = client.gameRenderer.getMainCamera().getPosition();
        if (didProcess && client.level == level && listener.distanceToSqr(worldPosition.getX()+0.5, worldPosition.getY()+0.5, worldPosition.getZ()+0.5) <= 17D * 17D) {
            if (audio == null || !audio.isPlaying()) {
                stopAudio();
                audio = com.hbm.sound.SoundHelper.createLoopedSound(com.hbm.sound.ModSounds.CHEMPLANT_LOOP.get(),
                        worldPosition.getX()+0.5F, worldPosition.getY()+0.5F, worldPosition.getZ()+0.5F, 1F, 15F, 1F, 20);
                audio.startSound();
            }
            audio.keepAlive();
        } else stopAudio();
    }
    private void stopAudio() { if (audio != null) { audio.stopSound(); audio = null; } }
    @Override public void setRemoved() { stopAudio(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { stopAudio(); super.onChunkUnloaded(); }

    /** Выбор проверяется на сервере; неизвестный ID и чужой чертёж не меняют машину. */
    public boolean selectRecipe(String id) {
        if ("".equals(id)) {
            selectedRecipe = "";
            progress = 0;
            didProcess = false;
            powerRequirement = 0;
            setChanged();
            return true;
        }
        GenericRecipe recipe = ChemicalPlantRecipes.INSTANCE.recipeNameMap.get(id);
        if (recipe == null || !hasBlueprint(recipe)) return false;
        if (!selectedRecipe.equals(id)) {
            selectedRecipe = id;
            progress = 0;
            didProcess = false;
            conformInputTanks(recipe);
            prepareTanks();
            powerRequirement = getPowerRequirement();
            setChanged();
        }
        return true;
    }

    public GenericRecipe getRecipe() {
        return ChemicalPlantRecipes.INSTANCE.recipeNameMap.get(selectedRecipe);
    }

    private boolean hasBlueprint(GenericRecipe recipe) {
        return !recipe.isPooled() || recipe.isPartOfPool(ItemBlueprints.grabPool(inventory.getStackInSlot(1)));
    }

    @Override public boolean hasPermission(Player player) {
        return isUsableByPlayer(player) && player.containerMenu instanceof ContainerMachineChemicalPlant menu
                && menu.getMachine() == this;
    }

    @Override public void receiveControl(CompoundTag data) {
        if (level != null && !level.isClientSide && data != null && data.contains("recipe"))
            selectRecipe(data.getString("recipe"));
    }

    /** Входы при смене рецепта подчиняются conform/resetTank из эталона 1.7.10. */
    private void conformInputTanks(GenericRecipe recipe) {
        for (int i = 0; i < inputTanks.length; i++) {
            FluidStackHBM needed = recipe.inputFluid != null && i < recipe.inputFluid.length ? recipe.inputFluid[i] : null;
            FluidTankHBM tank = inputTanks[i];
            if (needed == null) {
                tank.setFill(0);
                tank.setType(Fluids.NONE.get());
                tank.withPressure(0);
            } else {
                if (tank.getTankType() != needed.type || tank.getPressure() != needed.pressure) tank.setFill(0);
                tank.setType(needed.type);
                tank.withPressure(needed.pressure);
            }
        }
    }

    /** При работе переназначаются только пустые баки; накопленные выходные продукты сохраняются. */
    private void prepareTanks() {
        GenericRecipe recipe = getRecipe();
        if (recipe == null || !hasBlueprint(recipe)) return;
        for (int i = 0; i < 3; i++) {
            if (inputTanks[i].getFill() == 0 && recipe.inputFluid != null && i < recipe.inputFluid.length) {
                inputTanks[i].setType(recipe.inputFluid[i].type);
                inputTanks[i].withPressure(recipe.inputFluid[i].pressure);
            }
            if (outputTanks[i].getFill() == 0 && recipe.outputFluid != null && i < recipe.outputFluid.length) {
                outputTanks[i].setType(recipe.outputFluid[i].type);
                outputTanks[i].withPressure(recipe.outputFluid[i].pressure);
            }
        }
        long desired = recipe.power > Long.MAX_VALUE / 100 ? Long.MAX_VALUE : recipe.power * 100;
        maxPower = Math.max(power, Math.max(100_000, desired));
    }

    public String getStatusKey() {
        return "gui.hbm.chemical_plant." + switch (status) {
            case 1 -> "running";
            case 2 -> "no_power";
            case 3 -> "no_input";
            case 4 -> "full_output";
            case 5 -> "blueprint";
            default -> "select";
        };
    }

    /** Состояния стандартных LED эталона: 0 — красный, 1 — оранжевый, 2 — зелёный. */
    public int getActivityIndicator() { return didProcess ? 2 : getRecipe() != null ? 1 : 0; }
    public int getEnergyIndicator() {
        return didProcess ? 2 : getRecipe() != null && power >= powerRequirement ? 1 : 0;
    }

    public double getSpeedMultiplier() {
        return 1D + upgradeManager.getLevel(UpgradeType.SPEED) / 3D
                + upgradeManager.getLevel(UpgradeType.OVERDRIVE);
    }

    public long getPowerRequirement() {
        GenericRecipe recipe = getRecipe();
        if (recipe == null) return 0;
        double multiplier = 1D - upgradeManager.getLevel(UpgradeType.POWER) * 0.25D
                + upgradeManager.getLevel(UpgradeType.SPEED)
                + upgradeManager.getLevel(UpgradeType.OVERDRIVE) * 10D / 3D;
        return (long) (recipe.power * multiplier);
    }

    /** Входы и все выходы проверяются до списания ресурсов; за тик — не больше одной операции. */
    private void processRecipes() {
        GenericRecipe recipe = getRecipe();
        didProcess = false;
        if (recipe == null || !hasBlueprint(recipe)) {
            powerRequirement = 0;
            status = recipe == null ? 0 : 5;
            if (!selectedRecipe.isEmpty() || progress != 0) {
                selectedRecipe = "";
                progress = 0;
                setChanged();
            }
            return;
        }
        // Потребление должно быть актуально и при нехватке реагентов/занятом выходе: его показывает LED питания.
        long requirement = getPowerRequirement();
        powerRequirement = requirement;
        status = getBlockage(recipe);
        if (status != 0) {
            if (progress != 0) { progress = 0; setChanged(); }
            return;
        }
        if (power < requirement) { status = 2; return; }
        status = 1;
        didProcess = true;
        power -= requirement;
        progress += getSpeedMultiplier();
        setChanged();
        if (progress + 1E-9 < recipe.duration) return;
        progress = Math.max(0, progress - recipe.duration);

        if (recipe.inputItem != null) {
            for (int i = 0; i < recipe.inputItem.length; i++)
                inventory.extractItem(4 + i, recipe.inputItem[i].getStackSize(), false);
        }
        if (recipe.inputFluid != null) {
            for (int i = 0; i < recipe.inputFluid.length; i++)
                inputTanks[i].setFill(inputTanks[i].getFill() - recipe.inputFluid[i].fill);
        }
        if (recipe.outputItem != null) {
            for (int i = 0; i < recipe.outputItem.length; i++) {
                ItemStack result = recipe.outputItem[i].collapse();
                if (result == null || result.isEmpty()) continue;
                ItemStack existing = inventory.getStackInSlot(7 + i);
                if (existing.isEmpty()) inventory.setStackInSlot(7 + i, result.copy());
                else { ItemStack combined = existing.copy(); combined.grow(result.getCount()); inventory.setStackInSlot(7 + i, combined); }
            }
        }
        if (recipe.outputFluid != null) {
            for (int i = 0; i < recipe.outputFluid.length; i++) {
                FluidStackHBM fluid = recipe.outputFluid[i];
                FluidTankHBM tank = outputTanks[i];
                if (tank.getFill() == 0) { tank.setType(fluid.type); tank.withPressure(fluid.pressure); }
                tank.setFill(tank.getFill() + fluid.fill);
            }
        }
        setChanged();
    }

    private int getBlockage(GenericRecipe recipe) {
        if (!ChemicalPlantRecipes.isValidRecipe(recipe)) return 3;
        if (recipe.isPooled()) {
            String pool = ItemBlueprints.grabPool(inventory.getStackInSlot(1));
            if (pool == null || !recipe.isPartOfPool(pool)) return 5;
        }
        if (recipe.inputItem != null) {
            if (recipe.inputItem.length > 3) return 3;
            for (int i = 0; i < recipe.inputItem.length; i++) {
                AStack needed = recipe.inputItem[i];
                if (!needed.matchesRecipe(inventory.getStackInSlot(4 + i), false)) return 3;
            }
        }
        if (recipe.inputFluid != null) {
            if (recipe.inputFluid.length > 3) return 3;
            for (int i = 0; i < recipe.inputFluid.length; i++) {
                FluidStackHBM needed = recipe.inputFluid[i];
                FluidTankHBM tank = inputTanks[i];
                if (tank.getTankType() != needed.type || tank.getFill() < needed.fill
                        || tank.getPressure() != needed.pressure) return 3;
            }
        }
        if (recipe.outputItem != null) {
            if (recipe.outputItem.length > 3) return 4;
            for (int i = 0; i < recipe.outputItem.length; i++) {
                ItemStack slot = inventory.getStackInSlot(7 + i);
                // До оплаты цикла место должно быть доступно для каждого возможного результата.
                for (ItemStack result : recipe.outputItem[i].getAllPossibilities()) {
                    if (!slot.isEmpty() && !ItemStack.isSameItemSameTags(slot, result)) return 4;
                    if (slot.getCount() + result.getCount() > Math.min(inventory.getSlotLimit(7 + i),
                            result.getMaxStackSize())) return 4;
                }
            }
        }
        if (recipe.outputFluid != null) {
            if (recipe.outputFluid.length > 3) return 4;
            for (int i = 0; i < recipe.outputFluid.length; i++) {
                FluidStackHBM fluid = recipe.outputFluid[i];
                FluidTankHBM tank = outputTanks[i];
                if (tank.getFill() > 0 && (tank.getTankType() != fluid.type || tank.getPressure() != fluid.pressure)) return 4;
                if (tank.getFill() + fluid.fill > tank.getMaxFill()) return 4;
            }
        }
        return 0;
    }

    @Override public HashMap<UpgradeType, Integer> getValidUpgrades() {
        HashMap<UpgradeType, Integer> allowed = new HashMap<>();
        allowed.put(UpgradeType.SPEED, 3);
        allowed.put(UpgradeType.POWER, 3);
        allowed.put(UpgradeType.OVERDRIVE, 3);
        return allowed;
    }

    @Override public boolean canProvideInfo(UpgradeType type, int level, boolean extendedInfo) {
        return getValidUpgrades().containsKey(type);
    }

    @Override public void provideInfo(UpgradeType type, int level, List<Component> info, boolean extendedInfo) {
        info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.MACHINE_CHEMICAL_PLANT.get()));
        info.add(Component.literal(type.name() + ": " + level));
    }

    @Override public long getPower() { return power; }
    @Override public void setPower(long value) { power = Math.max(0, Math.min(value, maxPower)); setChanged(); }
    @Override public long getMaxPower() { return maxPower; }
    @Override public long getReceiverSpeed() { return maxPower; }
    @Override public long transferPower(long offered) {
        if (offered <= 0) return offered;
        long accepted = Math.min(Math.max(0, offered), Math.max(0, maxPower - power));
        power += accepted;
        if (accepted > 0) setChanged();
        return offered - accepted;
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        for (FluidTankHBM tank : inputTanks) tank.serialize(buf);
        for (FluidTankHBM tank : outputTanks) tank.serialize(buf);
        buf.writeLong(power);
        buf.writeLong(maxPower);
        buf.writeBoolean(didProcess);
        buf.writeInt(status);
        buf.writeLong(powerRequirement);
        buf.writeDouble(progress);
        byte[] recipeBytes = selectedRecipe.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        buf.writeInt(recipeBytes.length);
        buf.writeBytes(recipeBytes);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        for (FluidTankHBM tank : inputTanks) tank.deserialize(buf);
        for (FluidTankHBM tank : outputTanks) tank.deserialize(buf);
        power = buf.readLong();
        maxPower = buf.readLong();
        didProcess = buf.readBoolean();
        status = buf.readInt();
        powerRequirement = buf.readLong();
        progress = buf.readDouble();
        int length = buf.readInt();
        if (length < 0 || length > 512) throw new IllegalArgumentException("Invalid chemical recipe ID length");
        byte[] recipeBytes = new byte[length];
        buf.readBytes(recipeBytes);
        selectedRecipe = new String(recipeBytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putLong("power", power);
        tag.putLong("maxPower", maxPower);
        tag.putDouble("progress", progress);
        tag.putString("selectedRecipe", selectedRecipe);
        for (int i = 0; i < 3; i++) {
            inputTanks[i].writeToNBT(tag, "i" + i);
            outputTanks[i].writeToNBT(tag, "o" + i);
        }
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
        power = Math.max(0, tag.getLong("power"));
        maxPower = Math.max(power, Math.max(100_000, tag.getLong("maxPower")));
        progress = tag.getDouble("progress");
        if (!Double.isFinite(progress) || progress < 0) progress = 0;
        selectedRecipe = tag.getString("selectedRecipe");
        GenericRecipe recipe = getRecipe();
        if (recipe == null || progress >= recipe.duration) progress = 0;
        for (int i = 0; i < 3; i++) {
            inputTanks[i].readFromNBT(tag, "i" + i);
            outputTanks[i].readFromNBT(tag, "o" + i);
        }
    }
}
