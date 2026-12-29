package com.hbm.tileentity.machine;

import com.hbm.inventory.container.ContainerStorageDrum;
import com.hbm.api.fluid.IFluidStandardSender;
import com.hbm.config.VersatileConfig;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemSilexMaterial;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class TileEntityStorageDrum extends BlockEntity implements MenuProvider, IFluidStandardSender {
    private final ItemStackHandler inventory = new ItemStackHandler(24) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return decay(stack) != null;
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    private final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return inventory.getSlots(); }
        @Override public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }
        @Override public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return automaticInput(stack) && inventory.isItemValid(slot, stack); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return automaticInput(stack) ? inventory.insertItem(slot, stack, simulate) : stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return !automaticOutput(inventory.getStackInSlot(slot)) ? ItemStack.EMPTY
                    : inventory.extractItem(slot, amount, simulate);
        }
    };
    private LazyOptional<IItemHandler> capability = LazyOptional.of(() -> automation);

    public TileEntityStorageDrum(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_STORAGE_DRUM.get(), pos, state);
    }

    public ItemStackHandler getInventory() { return inventory; }

    public static final int CAPACITY = 16_000;
    private final FluidTankHBM[] tanks = {
            new FluidTankHBM(Fluids.WASTEFLUID.get(), CAPACITY), new FluidTankHBM(Fluids.WASTEGAS.get(), CAPACITY)
    };
    // Indexed by the same CustomModelData variants used by SILEX and the radiation generator.
    private static final int[] SHORT_LIQUID = {0, 50, 150, 250, 350, 500, 750, 1000};
    private static final int[] SHORT_GAS = {100, 100, 500, 1000, 1000, 1000, 1000, 1000};
    private static final int[] LONG_GAS = {0, 50, 100, 0, 250};

    private record Decay(Item output, int chance, int variant, int liquid, int gas) {
        Decay(Item output, int chance) { this(output, chance, -1, 0, 0); }

        ItemStack result() {
            return variant < 0 ? new ItemStack(output) : ItemSilexMaterial.stack(output, 1, variant);
        }
    }

    private static Decay decay(ItemStack stack) {
        if (stack.isEmpty()) return null;
        int shortChance = VersatileConfig.getShortDecayChance();
        if (stack.is(ModItems.INGOT_AU198.get())) return new Decay(ModItems.INGOT_MERCURY.get(), shortChance / 20);
        if (stack.is(ModItems.NUGGET_AU198.get())) return new Decay(ModItems.NUGGET_MERCURY.get(), shortChance / 100);
        if (stack.is(ModItems.INGOT_PB209.get())) return new Decay(ModItems.INGOT_BISMUTH.get(), shortChance / 10);
        if (stack.is(ModItems.NUGGET_PB209.get())) return new Decay(ModItems.NUGGET_BISMUTH.get(), shortChance / 50);
        if (stack.is(ModItems.POWDER_SR90.get())) return new Decay(ModItems.POWDER_ZIRCONIUM.get(), shortChance / 10);
        if (stack.is(ModItems.NUGGET_SR90.get())) return new Decay(ModItems.NUGGET_ZIRCONIUM.get(), shortChance / 50);
        int variant = ItemSilexMaterial.variant(stack);
        if (variant < 0) return null;
        boolean tiny = stack.is(ModItems.NUCLEAR_WASTE_SHORT_TINY.get()) || stack.is(ModItems.NUCLEAR_WASTE_LONG_TINY.get());
        int divisor = tiny ? 10 : 1;
        if (variant < SHORT_GAS.length && (stack.is(ModItems.NUCLEAR_WASTE_SHORT.get()) || stack.is(ModItems.NUCLEAR_WASTE_SHORT_TINY.get()))) {
            Item output = tiny ? ModItems.NUCLEAR_WASTE_SHORT_DEPLETED_TINY.get() : ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get();
            return new Decay(output, shortChance / divisor, variant, SHORT_LIQUID[variant] / divisor, SHORT_GAS[variant] / divisor);
        }
        if (variant < LONG_GAS.length && (stack.is(ModItems.NUCLEAR_WASTE_LONG.get()) || stack.is(ModItems.NUCLEAR_WASTE_LONG_TINY.get()))) {
            Item output = tiny ? ModItems.NUCLEAR_WASTE_LONG_DEPLETED_TINY.get() : ModItems.NUCLEAR_WASTE_LONG_DEPLETED.get();
            return new Decay(output, VersatileConfig.getLongDecayChance() / divisor, variant, 0, LONG_GAS[variant] / divisor);
        }
        return null;
    }

    private static boolean automaticInput(ItemStack stack) {
        return stack.is(ModItems.INGOT_AU198.get()) || stack.is(ModItems.NUCLEAR_WASTE_LONG.get())
                || stack.is(ModItems.NUCLEAR_WASTE_LONG_TINY.get()) || stack.is(ModItems.NUCLEAR_WASTE_SHORT.get())
                || stack.is(ModItems.NUCLEAR_WASTE_SHORT_TINY.get());
    }

    private static boolean automaticOutput(ItemStack stack) {
        return stack.is(ModItems.INGOT_MERCURY.get()) || stack.is(ModItems.NUCLEAR_WASTE_LONG_DEPLETED.get())
                || stack.is(ModItems.NUCLEAR_WASTE_LONG_DEPLETED_TINY.get()) || stack.is(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get())
                || stack.is(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED_TINY.get());
    }

    public void serverTick(RandomSource random) {
        if (level == null || level.isClientSide) return;
        for (var tank : tanks) {
            if (tank.getFill() == 0) continue;
            for (var dir : Direction.values()) sendFluid(tank, level, worldPosition.relative(dir), dir);
        }
        float radiation = 0;
        int liquid = 0, gas = 0;
        for (int i = 0; i < inventory.getSlots(); i++) {
            var stack = inventory.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (level.getGameTime() % 20 == 0)
                radiation += HazardSystem.getHazardLevelFromStack(stack, HazardRegistry.RADIATION);
            var recipe = decay(stack);
            if (recipe == null || random.nextInt(Math.max(1, recipe.chance())) != 0) continue;
            inventory.setStackInSlot(i, recipe.result());
            liquid += recipe.liquid();
            gas += recipe.gas();
        }
        collect(tanks[0], liquid);
        collect(tanks[1], gas);
        if (radiation > 0) radiate(radiation);
    }

    private void collect(FluidTankHBM tank, int amount) {
        if (amount <= 0) return;
        int total = tank.getFill() + amount;
        tank.setFill(total);
        if (total > CAPACITY) tank.getTankType().onFluidRelease(this, tank, total - CAPACITY);
    }

    private void radiate(float radiation) {
        var center = Vec3.atCenterOf(worldPosition);
        for (var entity : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, 64, 64, 64))) {
            var offset = entity.getEyePosition().subtract(center);
            var direction = offset.normalize();
            double distance = offset.length();
            float resistance = 0;
            for (int i = 1; i < distance; i++) {
                var pos = BlockPos.containing(center.add(direction.scale(i)));
                resistance += level.getBlockState(pos).getBlock().getExplosionResistance();
            }
            float dose = radiation / Math.max(1, resistance) / (float) Math.max(0.01, offset.lengthSqr());
            ContaminationUtil.contaminate(entity, HazardType.RADIATION, ContaminationType.CREATIVE, dose);
        }
    }

    @Override public boolean isLoaded() { return level != null && !isRemoved() && level.hasChunkAt(worldPosition); }
    @Override public boolean canConnect(FluidTypeHBM type, Direction side) {
        return type == Fluids.WASTEFLUID.get() || type == Fluids.WASTEGAS.get();
    }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public FluidTankHBM[] getSendingTanks() { return tanks; }
    @Override public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
        IFluidStandardSender.super.useUpFluid(type, pressure, amount);
        setChanged();
    }

    public boolean isUsableByPlayer(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5) <= 64;
    }

    public void dropInventory() {
        if (level == null || level.isClientSide) return;
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                inventory.setStackInSlot(i, ItemStack.EMPTY);
                Block.popResource(level, worldPosition, stack);
            }
        }
    }

    @Override public Component getDisplayName() { return Component.translatable("container.hbm.storage_drum"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerStorageDrum(id, inv, worldPosition);
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.ITEM_HANDLER ? capability.cast() : super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() {
        super.invalidateCaps();
        capability.invalidate();
    }
    @Override public void reviveCaps() {
        super.reviveCaps();
        capability = LazyOptional.of(() -> automation);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tanks[0].writeToNBT(tag, "liquid");
        tanks[1].writeToNBT(tag, "gas");
        tag.put("Inventory", inventory.serializeNBT());
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        tanks[0].setFill(Math.max(0, tag.getInt("liquid_fill")));
        tanks[1].setFill(Math.max(0, tag.getInt("gas_fill")));
        if (tag.contains("Inventory")) inventory.deserializeNBT(tag.getCompound("Inventory"));
    }
}
