package com.hbm.tileentity.machine.albion;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.recipes.ParticleAcceleratorRecipes;
import com.hbm.util.Library;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Terminates the simulated beam and resolves its collision recipe. */
public class TileEntityPADetector extends TileEntityCooledBase implements IParticleUser {
    public static final long USAGE = 100_000L;
    public static final long MAX_POWER = 1_000_000L;

    private final ItemStackHandler inventory = new ItemStackHandler(5) {
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == 0 ? stack.getItem() instanceof IBatteryItem : slot == 1 || slot == 2;
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    public TileEntityPADetector(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler getInventory() { return inventory; }

    private final PAItemPort automation = new PAItemPort(inventory, 1, 2, 3, 4);
    public PAItemPort itemHandlerAt(BlockPos port) { return automation; }

    @Override public long getMaxPower() { return MAX_POWER; }

    public void tick() {
        if (level == null || level.isClientSide) return;
        updateNetworks();
        setPower(Library.chargeTEFromItems(inventory, 0, power, MAX_POWER));
        tickCooling();
    }

    @Override public boolean canParticleEnter(PAParticle particle, Direction direction, BlockPos entry) {
        Direction beam = getBlockState().getValue(BlockDummyable.FACING).getClockWise();
        return direction == beam && worldPosition.relative(beam, -4).equals(entry);
    }

    @Override public void onEnter(PAParticle particle, Direction direction) {
        if (particle.invalid) return;
        if (particle.defocus > 0) { particle.crash(PAState.CRASH_DEFOCUS); return; }
        if (power < USAGE) { particle.crash(PAState.CRASH_NOPOWER); return; }
        if (!isCool()) { particle.crash(PAState.CRASH_NOCOOL); return; }
        setPower(power - USAGE);

        ParticleAcceleratorRecipes.Recipe recipe = ParticleAcceleratorRecipes.getOutput(
                particle.input1, particle.input2);
        if (recipe == null) { particle.crash(PAState.CRASH_NORECIPE); return; }
        if (particle.momentum < recipe.momentum()) {
            particle.crash(PAState.CRASH_UNDERSPEED);
            return;
        }

        ItemStack first = recipe.output1();
        ItemStack second = recipe.output2();
        if (checkSlot(first, 1, 3) && checkSlot(second, 2, 4)) {
            produce(first, 1, 3);
            produce(second, 2, 4);
        }
        // Upstream terminates successfully even if the storage could not accept products.
        com.hbm.saveddata.satellites.SatelliteDetector.reportEmission(level, worldPosition);
        com.hbm.saveddata.satellites.SatelliteRayScan.reportEmission(level, worldPosition,
                com.hbm.saveddata.satellites.SatelliteRayScan.Emission.HIGH_ENERGY_PARTICLES, 600);
        particle.crash(PAState.SUCCESS);
    }

    public boolean canAccept(ParticleAcceleratorRecipes.Recipe recipe) {
        return checkSlot(recipe.output1(), 1, 3) && checkSlot(recipe.output2(), 2, 4);
    }

    public boolean checkSlot(ItemStack output, int containerSlot, int outputSlot) {
        if (output.isEmpty()) return true;
        ItemStack current = inventory.getStackInSlot(outputSlot);
        int limit = Math.min(inventory.getSlotLimit(outputSlot), output.getMaxStackSize());
        if (!current.isEmpty() && !ItemStack.isSameItemSameTags(current, output)) return false;
        if (current.getCount() + output.getCount() > limit) return false;

        ItemStack container = output.getCraftingRemainingItem();
        if (container.isEmpty()) return true;
        ItemStack stored = inventory.getStackInSlot(containerSlot);
        return !stored.isEmpty() && ItemStack.isSameItemSameTags(stored, container);
    }

    private void produce(ItemStack output, int containerSlot, int outputSlot) {
        if (output.isEmpty()) return;
        if (!output.getCraftingRemainingItem().isEmpty()) inventory.extractItem(containerSlot, 1, false);
        ItemStack result = output.copy();
        result.grow(inventory.getStackInSlot(outputSlot).getCount());
        inventory.setStackInSlot(outputSlot, result);
    }

    @Override @Nullable public BlockPos getExitPos(PAParticle particle) { return null; }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        CompoundTag inv = tag.getCompound("inventory").copy();
        inv.putInt("Size", 5);
        inventory.deserializeNBT(inv);
    }
}
