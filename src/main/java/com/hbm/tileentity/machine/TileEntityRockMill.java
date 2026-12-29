package com.hbm.tileentity.machine;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.container.ContainerRockMill;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.recipes.common.TagStack;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.RockMillRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class TileEntityRockMill extends TileEntityMachineBase
        implements IEnergyReceiver, IFluidStandardTransceiver, IBufPacketReceiver, IControlReceiver, MenuProvider {
    private static final long MAX_POWER = 2500;
    private static final int CAPACITY = 4000;
    private static final int INPUT = 2;
    private static final int OUTPUT = 5;
    private final FluidTankHBM input = new FluidTankHBM(Fluids.NONE.get(), CAPACITY);
    private final FluidTankHBM output = new FluidTankHBM(Fluids.NONE.get(), CAPACITY);
    private final ItemStackHandler inventory = new ItemStackHandler(8) {
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == 0) return stack.getItem() instanceof IBatteryItem;
            if (slot == 1) return stack.getItem() instanceof ItemBlueprints;
            return slot < OUTPUT;
        }

        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private final LazyOptional<IItemHandler> itemCapability = LazyOptional.of(() -> inventory);
    private long power;
    private String recipeId = "";
    private int progress;
    private boolean running;
    public float rotation;
    public float previousRotation;
    private float rotationSpeed;

    public TileEntityRockMill(BlockPos pos, BlockState state) {
        super(ModTileEntity.ROCK_MILL.get(), pos, state);
    }

    public ItemStackHandler inventory() { return inventory; }
    public FluidTankHBM input() { return input; }
    public FluidTankHBM output() { return output; }
    public String recipeId() { return recipeId; }
    public int progress() { return progress; }
    public boolean isRunning() { return running; }
    public GenericRecipe recipe() { return RockMillRecipes.INSTANCE.recipeNameMap.get(recipeId); }

    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return MAX_POWER; }
    @Override public void setPower(long value) {
        power = Math.max(0, Math.min(MAX_POWER, value));
        setChanged();
    }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
        return super.getCapability(capability, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
    }

    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return direction != null && type != Fluids.NONE.get()
                && (type == input.getTankType() || type == output.getTankType());
    }

    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{input}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{output}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{input, output}; }

    public boolean selectRecipe(String id) {
        GenericRecipe selected = RockMillRecipes.INSTANCE.recipeNameMap.get(id);
        if (!id.isEmpty() && selected == null) return false;
        if (recipeId.equals(id)) return true;
        recipeId = id;
        progress = 0;
        running = false;
        FluidStackHBM required = selected == null ? null : firstFluid(selected.inputFluid);
        input.setType(required == null ? Fluids.NONE.get() : required.type);
        input.withPressure(required == null ? 0 : required.pressure);
        setChanged();
        return true;
    }

    private static FluidStackHBM firstFluid(FluidStackHBM[] fluids) {
        return fluids == null || fluids.length == 0 ? null : fluids[0];
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            previousRotation = rotation;
            rotationSpeed = Math.max(0F, Math.min(15F, rotationSpeed + (running ? 0.1F : -0.1F)));
            rotation += rotationSpeed;
            if (rotation >= 360F) {
                rotation -= 360F;
                previousRotation -= 360F;
            }
            return;
        }

        long oldPower = power;
        int oldInput = input.getFill();
        int oldOutput = output.getFill();
        power = Library.chargeTEFromItems(inventory, 0, power, MAX_POWER);
        for (var port : getPortConnections()) {
            trySubscribe(level, port);
            if (input.getTankType() != Fluids.NONE.get()) trySubscribe(input.getTankType(), level, port.pos(), port.dir());
            if (output.getFill() > 0) tryProvide(output, level, port.pos(), port.dir());
        }
        process();
        if (power != oldPower || input.getFill() != oldInput || output.getFill() != oldOutput) setChanged();
        networkPackNT(100);
    }

    private void process() {
        running = false;
        GenericRecipe recipe = recipe();
        if (recipe == null || recipe.power > power) return;
        if (recipe.isPooled() && !recipe.isPartOfPool(ItemBlueprints.grabPool(inventory.getStackInSlot(1)))) return;

        int[] consumed = new int[3];
        for (var ingredient : recipe.inputItem == null ? new AStack[0] : recipe.inputItem) {
            int remaining = ingredient.getStackSize();
            for (int i = 0; i < consumed.length && remaining > 0; i++) {
                ItemStack stack = inventory.getStackInSlot(INPUT + i);
                boolean matches = ingredient instanceof TagStack tagged
                        ? !stack.isEmpty() && stack.is(tagged.tag)
                        : ingredient.matchesRecipe(stack, true);
                if (matches) {
                    int take = Math.min(remaining, stack.getCount() - consumed[i]);
                    consumed[i] += take;
                    remaining -= take;
                }
            }
            if (remaining > 0) return;
        }

        FluidStackHBM required = firstFluid(recipe.inputFluid);
        if (required != null && (input.getTankType() != required.type || input.getPressure() != required.pressure
                || input.getFill() < required.fill)) return;
        FluidStackHBM produced = firstFluid(recipe.outputFluid);
        if (produced != null && (output.getFill() + produced.fill > output.getMaxFill()
                || output.getFill() > 0 && (output.getTankType() != produced.type || output.getPressure() != produced.pressure))) return;

        // Все встроенные операции дают один предметный выход, в том числе из взвешенной таблицы.
        var reward = recipe.outputItem[0];
        for (ItemStack possible : reward.getAllPossibilities()) {
            if (!possible.isEmpty() && findOutputSlot(possible) < 0) return;
        }

        power -= recipe.power;
        running = true;
        progress++;
        setChanged();
        if (progress < recipe.duration) return;

        ItemStack result = reward.collapse();
        for (int i = 0; i < consumed.length; i++) {
            if (consumed[i] > 0) inventory.extractItem(INPUT + i, consumed[i], false);
        }
        if (required != null) input.setFill(input.getFill() - required.fill);
        if (produced != null) {
            output.setType(produced.type);
            output.withPressure(produced.pressure);
            output.setFill(output.getFill() + produced.fill);
        }
        if (result != null && !result.isEmpty()) {
            int slot = findOutputSlot(result);
            ItemStack current = inventory.getStackInSlot(slot);
            inventory.setStackInSlot(slot, current.isEmpty() ? result : current.copyWithCount(current.getCount() + result.getCount()));
        }
        progress = 0;
    }

    private int findOutputSlot(ItemStack reward) {
        for (int slot = OUTPUT; slot < inventory.getSlots(); slot++) {
            ItemStack existing = inventory.getStackInSlot(slot);
            if (existing.isEmpty() || (ItemStack.isSameItemSameTags(existing, reward)
                    && existing.getCount() + reward.getCount() <= reward.getMaxStackSize())) return slot;
        }
        return -1;
    }

    @Override public boolean hasPermission(Player player) {
        return isUsableByPlayer(player) && player.containerMenu instanceof ContainerRockMill menu && menu.mill() == this;
    }

    @Override public void receiveControl(CompoundTag tag) {
        if (tag.contains("recipe")) selectRecipe(tag.getString("recipe"));
    }

    @Override public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new ContainerRockMill(id, playerInventory, this);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("inventory"));
        input.readFromNBT(tag, "input");
        output.readFromNBT(tag, "output");
        power = Math.max(0, Math.min(MAX_POWER, tag.getLong("power")));
        recipeId = tag.getString("recipe");
        progress = Math.max(0, tag.getInt("progress"));
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        input.writeToNBT(tag, "input");
        output.writeToNBT(tag, "output");
        tag.putLong("power", power);
        tag.putString("recipe", recipeId);
        tag.putInt("progress", progress);
    }

    @Override public void serialize(ByteBuf buffer) {
        super.serialize(buffer);
        new net.minecraft.network.FriendlyByteBuf(buffer).writeUtf(recipeId);
        input.serialize(buffer);
        output.serialize(buffer);
        buffer.writeLong(power);
        buffer.writeInt(progress);
        buffer.writeBoolean(running);
    }

    @Override public void deserialize(ByteBuf buffer) {
        super.deserialize(buffer);
        recipeId = new net.minecraft.network.FriendlyByteBuf(buffer).readUtf();
        input.deserialize(buffer);
        output.deserialize(buffer);
        power = buffer.readLong();
        progress = buffer.readInt();
        running = buffer.readBoolean();
    }
}
