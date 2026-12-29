package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.blocks.ICraftingMachine;
import com.hbm.inventory.container.ContainerBlastFurnace;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Polluting;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.recipes.BlastFurnaceRecipes;
import com.hbm.inventory.recipes.BlastFurnaceRecipes.BlastFurnaceRecipe;
import com.hbm.inventory.recipes.RecipeType;
import com.hbm.module.ModuleBurnTime;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TileEntityBlastFurnace extends TileEntityMachineBase
        implements MenuProvider, ICraftingMachine, IFluidStandardTransceiver {
    public static final int SLOT_UPPER = 0;
    public static final int SLOT_LOWER = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_OUTPUT = 3;
    public static final int SLOT_SLAG = 4;
    public static final int SLOT_COUNT = 5;
    public static final int MAX_FUEL = 1600 * 24;
    public static final int FUEL_RATE = 800;
    public static final int FLUE_GAS = 8;

    private final FluidTankHBM blast = new FluidTankHBM(Fluids.AIRBLAST.get(), 4_000);
    private final FluidTankHBM flue = new FluidTankHBM(Fluids.FLUE.get(), 1_000);
    public final ModuleBurnTime burnModule = new ModuleBurnTime().setWoodHeatMod(0D);
    private int fuel;
    private float progress;
    private float speed;
    private BlastFurnaceRecipe activeRecipe;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == SLOT_FUEL ? getBurnTime(stack) > 0 : slot < SLOT_FUEL;
        }
    };
    private final LazyOptional<IItemHandler> inventoryHandler = LazyOptional.of(() -> inventory);
    private final LazyOptional<IItemHandler> automationHandler = LazyOptional.of(() -> new IItemHandler() {
        @Override public int getSlots() { return SLOT_COUNT; }
        @Override public @NotNull ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }
        @Override public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (!inventory.isItemValid(slot, stack)) return false;
            if (slot == SLOT_FUEL) return true;
            int other = slot == SLOT_UPPER ? SLOT_LOWER : SLOT_UPPER;
            return !ItemStack.isSameItemSameTags(stack, inventory.getStackInSlot(other))
                    && BlastFurnaceRecipes.getRecipes().stream().anyMatch(recipe -> recipe.accepts(stack));
        }
        @Override public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return isItemValid(slot, stack) ? inventory.insertItem(slot, stack, simulate) : stack;
        }
        @Override public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= SLOT_OUTPUT ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    });

    private final ContainerData dataAccess = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> Math.round(progress * 10_000);
                case 1 -> fuel & 0xffff;
                case 2 -> Math.round(speed * 100);
                case 3 -> blast.getFill();
                case 4 -> flue.getFill();
                default -> 0;
            };
        }
        @Override public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value / 10_000F;
                case 1 -> fuel = value & 0xffff;
                case 2 -> speed = value / 100F;
                case 3 -> blast.setFill(value);
                case 4 -> flue.setFill(value);
            }
        }
        @Override public int getCount() { return 5; }
    };

    public TileEntityBlastFurnace(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_BLAST_FURNACE.get(), pos, state);
    }

    @Override public RecipeType getRecipeType() { return RecipeType.BLAST_FURNACE; }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            BlockPos chimney = worldPosition.above(7);
            if (speed > 0 && level.getGameTime() % 2 == 0 && level.isEmptyBlock(chimney)) {
                level.addParticle(ParticleTypes.LAVA, chimney.getX() + 0.5, chimney.getY() + 0.25, chimney.getZ() + 0.5, 0, 0, 0);
                if (flue.getFill() == flue.getMaxFill()) {
                    level.addParticle(ParticleTypes.LARGE_SMOKE, chimney.getX() + 0.5, chimney.getY() + 0.25, chimney.getZ() + 0.5, 0, 0.1, 0);
                }
            }
            return;
        }

        for (var port : getPortConnections()) {
            trySubscribe(Fluids.AIRBLAST.get(), level, port.pos(), port.dir());
            if (flue.getFill() > 0) sendFluid(flue, level, port.pos(), port.dir());
        }

        checkTilt(TiltType.CONFIG, false);
        int burn = getBurnTime(inventory.getStackInSlot(SLOT_FUEL));
        if (burn > 0 && burn <= MAX_FUEL - fuel) {
            fuel += burn;
            inventory.extractItem(SLOT_FUEL, 1, false);
        }

        ItemStack upper = inventory.getStackInSlot(SLOT_UPPER);
        ItemStack lower = inventory.getStackInSlot(SLOT_LOWER);
        BlastFurnaceRecipe recipe = BlastFurnaceRecipes.findRecipe(upper, lower);
        if (recipe != activeRecipe) progress = 0;
        activeRecipe = recipe;

        if (!tilted && recipe != null && fuel >= FUEL_RATE && fits(SLOT_OUTPUT, recipe.output()) && fits(SLOT_SLAG, recipe.byproduct())) {
            speed = Mth.clamp(1F + 8F * blast.getFill() / blast.getMaxFill(), 1F, 5F);
            progress += speed / recipe.duration();
            if (progress >= 1F - 0.00001F) {
                boolean normalOrder = recipe.matches(upper, lower);
                inventory.extractItem(SLOT_UPPER, normalOrder ? recipe.count1() : recipe.count2(), false);
                inventory.extractItem(SLOT_LOWER, normalOrder ? recipe.count2() : recipe.count1(), false);
                addOutput(SLOT_OUTPUT, recipe.output());
                addOutput(SLOT_SLAG, recipe.byproduct());
                fuel -= FUEL_RATE;
                progress = 0;
                int totalFlue = flue.getFill() + (int) (FLUE_GAS * recipe.duration() / speed);
                flue.setFill(Math.min(totalFlue, flue.getMaxFill()));
                int spill = totalFlue - flue.getFill();
                if (spill > 0) {
                    flue.getTankType().onFluidRelease(level, worldPosition.above(7), flue, spill);
                    FT_Polluting.pollute(level, worldPosition, flue.getTankType(), FluidTrait.FluidReleaseType.SPILL, spill);
                }
            }
            if (!muffled && level.random.nextInt(10) == 0) {
                level.playSound(null, worldPosition, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1F, 0.5F + level.random.nextFloat() * 0.25F);
            }
        } else {
            speed = 0;
            progress = 0;
        }

        if (blast.getFill() > 0) blast.setFill((int) (blast.getFill() * 0.95));
        setChanged();
        if (level.getGameTime() % 5 == 0) networkPackNT(25);
    }

    private boolean fits(int slot, ItemStack output) {
        ItemStack stored = inventory.getStackInSlot(slot);
        return output.isEmpty() || stored.isEmpty()
                || (ItemStack.isSameItemSameTags(output, stored) && stored.getCount() + output.getCount() <= stored.getMaxStackSize());
    }

    private void addOutput(int slot, ItemStack output) {
        if (!output.isEmpty()) {
            ItemStack stored = inventory.getStackInSlot(slot);
            inventory.setStackInSlot(slot, output.copyWithCount(stored.getCount() + output.getCount()));
        }
    }

    public int getBurnTime(ItemStack stack) {
        return stack.isEmpty() || stack.is(ItemTags.PLANKS) || stack.hasCraftingRemainingItem() ? 0
                : burnModule.getBurnHeat(burnModule.getBurnTime(stack), stack);
    }

    public ContainerData getContainerData() { return dataAccess; }
    public IItemHandler getInventory() { return inventory; }
    public FluidTankHBM getBlastTank() { return blast; }
    public FluidTankHBM getFlueTank() { return flue; }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return direction != null && (type == blast.getTankType() || type == flue.getTankType());
    }

    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{blast}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{flue}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{blast, flue}; }
    @Override public long getProviderSpeed(FluidTypeHBM type, int pressure) { return Math.max(flue.getFill() * 50 / flue.getMaxFill(), 8); }

    @Override public int getFloorCount() { return 4; }
    @Override public BlockPos getFloorPosFromIndex(int index) { return standardFloor3x3(index); }

    @Override public @NotNull AABB getRenderBoundingBox() {
        return new AABB(-1, 0, -1, 2, 7, 2).move(worldPosition);
    }

    public boolean canPlayerAccessInventory(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5,
                Mth.clamp(player.getY(), worldPosition.getY(), worldPosition.getY() + 7), worldPosition.getZ() + 0.5) <= 64;
    }

    @Override public @NotNull Component getDisplayName() { return Component.translatable("container.blast_furnace"); }
    @Override public ContainerBlastFurnace createMenu(int id, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new ContainerBlastFurnace(id, playerInventory, this);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putFloat("progress", progress);
        tag.putInt("Fuel", fuel);
        blast.writeToNBT(tag, "blast");
        flue.writeToNBT(tag, "flue");
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inventory")) {
            CompoundTag items = tag.getCompound("inventory").copy();
            items.putInt("Size", SLOT_COUNT);
            inventory.deserializeNBT(items);
        }
        progress = tag.getFloat("progress");
        activeRecipe = BlastFurnaceRecipes.findRecipe(inventory.getStackInSlot(SLOT_UPPER), inventory.getStackInSlot(SLOT_LOWER));
        fuel = Mth.clamp(tag.getInt("Fuel"), 0, MAX_FUEL);
        if (tag.contains("blast_type")) blast.readFromNBT(tag, "blast");
        if (tag.contains("flue_type")) flue.readFromNBT(tag, "flue");
    }

    @Override
    public void serialize(io.netty.buffer.ByteBuf buffer) {
        super.serialize(buffer);
        buffer.writeFloat(speed);
        flue.serialize(buffer);
    }

    @Override
    public void deserialize(io.netty.buffer.ByteBuf buffer) {
        super.deserialize(buffer);
        speed = buffer.readFloat();
        flue.deserialize(buffer);
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return (side == null ? inventoryHandler : automationHandler).cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inventoryHandler.invalidate();
        automationHandler.invalidate();
    }
}
