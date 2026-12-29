package com.hbm.tileentity.machine;

import com.hbm.blocks.generic.BlockTallPlant;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;

import com.hbm.inventory.container.ContainerFieldHarvester;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fluids.FluidUtil;
import com.hbm.api.fluid.IFillableItem;
import com.hbm.inventory.FluidContainerRegistry;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import net.minecraftforge.items.ItemStackHandler;

public abstract class TileEntityFieldHarvester extends TileEntityLoadedBase implements IFluidCopiable, MenuProvider {
    protected static final int FUEL_CAPACITY = 1_000;
    public static final int FUEL_INPUT = 9;
    public static final int EMPTY_OUTPUT = 10;
    public static final int IDENTIFIER = 11;
    private static final int STORAGE_SIZE = 12;

    public final ItemStackHandler storage = new ItemStackHandler(STORAGE_SIZE) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public int getSlotLimit(int slot) { return slot == FUEL_INPUT || slot == IDENTIFIER ? 1 : super.getSlotLimit(slot); }
    };

    private final LazyOptional<IItemHandler> output = LazyOptional.of(() -> new RangedWrapper(storage, 0, 9) {
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return false; }
    });

    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return output.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        output.invalidate();
    }

    public static boolean acceptsFuelContainer(ItemStack stack) {
        return FluidUtil.getFluidContained(stack)
                .filter(fluid -> TileEntityMachineAutosaw.acceptedFuels.stream()
                        .anyMatch(type -> type.getForgeFluid() == fluid.getFluid())).isPresent()
                || TileEntityMachineAutosaw.acceptedFuels.stream().anyMatch(type ->
                        FluidContainerRegistry.getFluidContent(stack, type) > 0
                                || stack.getItem() instanceof IFillableItem item && item.providesFluid(type, stack));
    }

    protected TileEntityFieldHarvester(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract Direction outputDirection();

    protected int overflowPickupDelay() { return 10; }

    public boolean acceptsIdentifier(ItemStack stack) {
        return stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier id
                && level != null && TileEntityMachineAutosaw.acceptedFuels.contains(id.getType(level, worldPosition, stack));
    }

    protected void loadFuel() {
        var tank = getTankToPaste();
        ItemStack identifier = storage.getStackInSlot(IDENTIFIER);
        if (acceptsIdentifier(identifier)) {
            var id = (com.hbm.items.machine.IItemFluidIdentifier) identifier.getItem();
            var type = id.getType(level, worldPosition, identifier);
            if (tank.getTankType() != type) {
                if (tank.getFill() != 0) return;
                tank.setType(type);
                setChanged();
            }
        }

        ItemStack fuel = storage.getStackInSlot(FUEL_INPUT);
        if (fuel.isEmpty() || tank.getFill() >= tank.getMaxFill()) return;
        var fluid = FluidUtil.getFluidContained(fuel).orElse(net.minecraftforge.fluids.FluidStack.EMPTY);
        if (identifier.isEmpty() && tank.getFill() == 0) {
            TileEntityMachineAutosaw.acceptedFuels.stream()
                    .filter(type -> suppliesFuel(fuel, fluid, type)).findFirst().ifPresent(tank::setType);
        }

        int space = tank.getMaxFill() - tank.getFill();
        var preview = FluidUtil.tryEmptyContainer(fuel, tank, space, null, false);
        if (preview.isSuccess()) {
            ItemStack remainder = preview.getResult();
            boolean partiallyFull = acceptsFuelContainer(remainder);
            if (!partiallyFull && !storage.insertItem(EMPTY_OUTPUT, remainder, true).isEmpty()) return;
            var result = FluidUtil.tryEmptyContainer(fuel, tank, space, null, true);
            if (result.isSuccess()) storeFuelResult(result.getResult(), partiallyFull);
            return;
        }

        var buffer = new ItemStackHandler(2);
        buffer.setStackInSlot(0, fuel.copy());
        buffer.setStackInSlot(1, storage.getStackInSlot(EMPTY_OUTPUT).copy());
        if (tank.loadTank(0, 1, new ItemStack[]{fuel, buffer.getStackInSlot(1)}, buffer)) {
            storage.setStackInSlot(EMPTY_OUTPUT, buffer.getStackInSlot(1));
            storeFuelResult(buffer.getStackInSlot(0), acceptsFuelContainer(buffer.getStackInSlot(0)));
        }
    }

    private void storeFuelResult(ItemStack result, boolean partiallyFull) {
        if (partiallyFull) {
            storage.setStackInSlot(FUEL_INPUT, result);
        } else {
            // Если ёмкость нестандартная и выход занят, её можно забрать из входной ячейки.
            storage.setStackInSlot(FUEL_INPUT, storage.insertItem(EMPTY_OUTPUT, result, false));
        }
    }

    private static boolean suppliesFuel(ItemStack stack, net.minecraftforge.fluids.FluidStack fluid,
                                        com.hbm.inventory.fluid.FluidTypeHBM type) {
        return !fluid.isEmpty() && type.getForgeFluid() == fluid.getFluid()
                || FluidContainerRegistry.getFluidContent(stack, type) > 0
                || stack.getItem() instanceof IFillableItem item && item.providesFluid(type, stack);
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ContainerFieldHarvester(id, inventory, this);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("harvestInventory", storage.serializeNBT());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("harvestInventory")) {
            CompoundTag inventory = tag.getCompound("harvestInventory").copy();
            inventory.putInt("Size", STORAGE_SIZE);
            storage.deserializeNBT(inventory);
        }
    }

    protected static boolean hasHarvest(net.minecraft.world.level.Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
        if (state.is(Blocks.NETHER_WART)) return state.getValue(NetherWartBlock.AGE) == 3;
        if (state.is(Blocks.COCOA)) return state.getValue(CocoaBlock.AGE) == 2;
        if (state.is(Blocks.SWEET_BERRY_BUSH)) return state.getValue(SweetBerryBushBlock.AGE) == 3;
        if (state.hasProperty(BlockStateProperties.BERRIES)) return state.getValue(BlockStateProperties.BERRIES);
        if (state.is(Blocks.PITCHER_CROP)) return state.getValue(PitcherCropBlock.AGE) == 4;
        if (state.getBlock() instanceof BlockTallPlant tall) {
            if (tall.getVariant() != BlockTallPlant.PlantVariant.WEED
                    && tall.getVariant() != BlockTallPlant.PlantVariant.CD4) return false;
            BlockPos other = state.getValue(BlockTallPlant.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
            return level.getBlockState(other).is(tall);
        }
        if (state.is(Blocks.SUGAR_CANE) || state.is(Blocks.CACTUS) || state.is(Blocks.BAMBOO)
                || state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT)) {
            return sameColumn(level.getBlockState(pos.above()), state)
                    || sameColumn(level.getBlockState(pos.below()), state);
        }
        return state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN) || state.is(Blocks.TORCHFLOWER);
    }

    public boolean harvestAt(ServerLevel server, BlockPos pos) {
        BlockState state = server.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof CropBlock crop) {
            if (crop.isMaxAge(state)) replant(server, pos, state, crop.getStateForAge(0));
            return true;
        }
        if (state.is(Blocks.NETHER_WART)) return ageCrop(server, pos, state, NetherWartBlock.AGE, 3);
        if (state.is(Blocks.COCOA)) return ageCrop(server, pos, state, CocoaBlock.AGE, 2);
        if (state.is(Blocks.SWEET_BERRY_BUSH)) {
            if (state.getValue(SweetBerryBushBlock.AGE) == 3) {
                eject(server, new ItemStack(Items.SWEET_BERRIES, 2 + server.random.nextInt(2)));
                server.setBlockAndUpdate(pos, state.setValue(SweetBerryBushBlock.AGE, 1));
            }
            return true;
        }
        if (state.hasProperty(BlockStateProperties.BERRIES)) {
            if (state.getValue(BlockStateProperties.BERRIES)) {
                eject(server, new ItemStack(Items.GLOW_BERRIES));
                server.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.BERRIES, false));
            }
            return true;
        }
        if (state.is(Blocks.SUGAR_CANE) || state.is(Blocks.CACTUS) || state.is(Blocks.BAMBOO)
                || state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT)) {
            harvestColumn(server, pos, state);
            return true;
        }
        if (block instanceof BlockTallPlant tall) {
            if (tall.getVariant() == BlockTallPlant.PlantVariant.WEED
                    || tall.getVariant() == BlockTallPlant.PlantVariant.CD4) {
                BlockPos root = state.getValue(BlockTallPlant.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
                BlockState lower = server.getBlockState(root);
                if (lower.is(block) && server.getBlockState(root.above()).is(block)) {
                    var drops = tall.getCustomDrops(lower, server);
                    if (server.setBlockAndUpdate(root, Blocks.AIR.defaultBlockState())) {
                        server.levelEvent(2001, root, Block.getId(lower));
                        drops.forEach(drop -> eject(server, drop));
                    }
                }
            }
            return true;
        }
        if (state.is(Blocks.PITCHER_CROP)) {
            if (state.getValue(PitcherCropBlock.AGE) == 4) {
                BlockPos root = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
                cut(server, root, server.getBlockState(root));
            }
            return true;
        }
        if (state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN) || state.is(Blocks.TORCHFLOWER)) {
            cut(server, pos, state);
            return true;
        }
        if (state.is(Blocks.SUNFLOWER) || state.is(Blocks.TALL_GRASS)) {
            if (state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER) {
                boolean sunflower = state.is(Blocks.SUNFLOWER);
                if (server.random.nextInt(sunflower ? 250 : 100) == 0)
                    eject(server, new ItemStack(sunflower ? Blocks.SUNFLOWER.asItem() : Items.WHEAT_SEEDS));
            }
            return true;
        }
        return false;
    }

    private boolean ageCrop(ServerLevel server, BlockPos pos, BlockState state, IntegerProperty age, int max) {
        if (state.getValue(age) == max) replant(server, pos, state, state.setValue(age, 0));
        return true;
    }

    private void replant(ServerLevel server, BlockPos pos, BlockState mature, BlockState young) {
        ItemStack seed = mature.getBlock().getCloneItemStack(server, pos, mature);
        var drops = Block.getDrops(mature, server, pos, null);
        boolean planted = false;
        if (young.canSurvive(server, pos)) {
            for (ItemStack drop : drops) {
                if (drop.is(seed.getItem()) && !drop.isEmpty()) {
                    planted = server.setBlockAndUpdate(pos, young);
                    if (planted) drop.shrink(1);
                    break;
                }
            }
            if (!planted && mature.is(Blocks.WHEAT)) planted = server.setBlockAndUpdate(pos, young);
        }
        if (!planted && !server.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState())) return;
        server.levelEvent(2001, pos, Block.getId(mature));
        drops.forEach(drop -> eject(server, drop));
    }

    private void harvestColumn(ServerLevel server, BlockPos pos, BlockState sample) {
        BlockPos base = sameColumn(server.getBlockState(pos.below()), sample) ? pos.below() : pos;
        BlockPos top = base;
        while (top.getY() + 1 < server.getMaxBuildHeight() && sameColumn(server.getBlockState(top.above()), sample)) {
            top = top.above();
        }
        while (top.getY() > base.getY()) {
            cut(server, top, server.getBlockState(top));
            top = top.below();
        }
    }

    private static boolean sameColumn(BlockState state, BlockState sample) {
        return state.is(sample.getBlock()) || (sample.is(Blocks.KELP) || sample.is(Blocks.KELP_PLANT))
                && (state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT));
    }

    private void cut(ServerLevel server, BlockPos pos, BlockState state) {
        var drops = Block.getDrops(state, server, pos, null);
        if (!server.setBlockAndUpdate(pos, state.getFluidState().createLegacyBlock())) return;
        server.levelEvent(2001, pos, Block.getId(state));
        drops.forEach(drop -> eject(server, drop));
    }

    protected void eject(ServerLevel server, ItemStack stack) {
        for (int slot = 0; slot < 9 && !stack.isEmpty(); slot++) {
            stack = storage.insertItem(slot, stack, false);
        }
        if (!stack.isEmpty()) {
            Direction output = outputDirection();
            Vec3 pos = Vec3.atBottomCenterOf(worldPosition).relative(output, 0.75);
            ItemEntity drop = new ItemEntity(server, pos.x, pos.y, pos.z, stack);
            drop.setPickUpDelay(overflowPickupDelay());
            drop.setDeltaMovement(output.getStepX() * 0.2, 0.1, output.getStepZ() * 0.2);
            server.addFreshEntity(drop);
        }
    }

}
