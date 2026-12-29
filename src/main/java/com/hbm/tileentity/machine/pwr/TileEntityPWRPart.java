package com.hbm.tileentity.machine.pwr;

import com.hbm.entity.CTBlockEntity;
import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.api.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.machine.BlockPWR;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/** Связь ячейки со своим поколением сборки и исходным полным состоянием блока. */
public class TileEntityPWRPart extends CTBlockEntity implements IFluidReceiver, IRORValueProvider, IRORInteractive {
    private BlockPos corePos;
    private UUID assemblyId;
    private BlockState original;
    private boolean restoring;
    private LazyOptional<IItemHandler> itemCap = LazyOptional.empty();

    // Прокси не удерживает ссылку на ядро предыдущего поколения сборки.
    private final IItemHandler portInventory = new IItemHandler() {
        @Override public int getSlots() { return 2; }
        @Override public ItemStack getStackInSlot(int slot) {
            TileEntityPWRController core = portCore();
            return core == null || !core.isFullyLoaded() || slot < 0 || slot > 1
                    ? ItemStack.EMPTY : core.getInventory().getStackInSlot(slot);
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            TileEntityPWRController core = portCore();
            return core == null || !core.isFullyLoaded() || slot != 0
                    ? stack : core.getInventory().insertItem(slot, stack, simulate);
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            TileEntityPWRController core = portCore();
            return core == null || !core.isFullyLoaded() || slot != 1
                    ? ItemStack.EMPTY : core.getInventory().extractItem(slot, amount, simulate);
        }
        @Override public int getSlotLimit(int slot) { return slot >= 0 && slot <= 1 ? 64 : 0; }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            TileEntityPWRController core = portCore();
            return core != null && core.isFullyLoaded() && slot == 0 && core.getInventory().isItemValid(0, stack);
        }
    };

    @Override public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && getBlockState().getValue(BlockPWR.PORT)) {
            if (!itemCap.isPresent()) itemCap = LazyOptional.of(() -> portInventory);
            return itemCap.cast();
        }
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() {
        super.invalidateCaps();
        itemCap.invalidate();
    }


    public TileEntityPWRPart(BlockPos pos, BlockState state) {
        super(ModTileEntity.PWR_PART.get(), pos, state);
    }

    public void bind(BlockPos core, UUID id, BlockState state) {
        corePos = core.immutable();
        assemblyId = id;
        original = state;
        setChanged();
    }

    public BlockState getOriginal() { return original; }

    public boolean belongsTo(BlockPos core, UUID id) {
        return id != null && id.equals(assemblyId) && core.equals(corePos);
    }

    public TileEntityPWRController findCore() {
        if (level == null || corePos == null || assemblyId == null || !level.hasChunkAt(corePos))
            return null;
        if (level.getBlockEntity(corePos) instanceof TileEntityPWRController core
                && core.ownsAssembly(assemblyId)) return core;
        return null;
    }

    public void removedFromStructure() {
        if (restoring) return;
        TileEntityPWRController core = findCore();
        if (core != null) core.disassemble(worldPosition);
    }

    public void restore() {
        if (level == null || level.isClientSide || original == null || restoring) return;
        restoring = true;
        try {
            level.setBlock(worldPosition, original, Block.UPDATE_ALL);
        } finally {
            restoring = false;
        }
    }

    public void serverTick() {
        if (level == null || original == null || Math.floorMod(level.getGameTime() + worldPosition.asLong(), 40) != 0)
            return;
        if (corePos != null && !level.hasChunkAt(corePos)) return;
        if (findCore() == null) restore();
    }

    private TileEntityPWRController portCore() {
        return getBlockState().getValue(BlockPWR.PORT) ? findCore() : null;
    }
    @Override public boolean isLoaded() { return !isRemoved() && level != null; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction side) {
        TileEntityPWRController core = portCore();
        return core != null && core.isFullyLoaded()
                && (core.getCold().getTankType() == type || core.getHot().getTankType() == type);
    }
    @Override public FluidTankHBM[] getAllTanks() {
        TileEntityPWRController core = portCore();
        return core == null || !core.isFullyLoaded() ? new FluidTankHBM[0] : core.getAllTanks();
    }
    @Override public long getDemand(FluidTypeHBM type, int pressure) {
        TileEntityPWRController core = portCore();
        return core == null ? 0 : core.getDemand(type, pressure);
    }
    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        TileEntityPWRController core = portCore();
        return core == null ? amount : core.transferFluid(type, pressure, amount);
    }
    @Override public String[] getFunctionInfo() {
        return getBlockState().getValue(BlockPWR.PORT) ? TileEntityPWRController.ROR.clone() : new String[0];
    }
    @Override public String provideRORValue(String name) {
        TileEntityPWRController core = portCore();
        return core == null ? null : core.provideRORValue(name);
    }
    @Override public String runRORFunction(String name, String[] params) {
        TileEntityPWRController core = portCore();
        return core == null ? null : core.runRORFunction(name, params);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (corePos != null && assemblyId != null && original != null) {
            tag.putLong("CorePos", corePos.asLong());
            tag.putUUID("AssemblyId", assemblyId);
            tag.put("Original", NbtUtils.writeBlockState(original));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        corePos = null;
        assemblyId = null;
        original = null;
        if (!tag.contains("CorePos", Tag.TAG_LONG) || !tag.hasUUID("AssemblyId")
                || !tag.contains("Original", Tag.TAG_COMPOUND)) return;
        BlockState state = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("Original"));
        if (!PWRStructure.isCore(state) && !PWRStructure.isCasing(state)) return;
        corePos = BlockPos.of(tag.getLong("CorePos"));
        assemblyId = tag.getUUID("AssemblyId");
        original = state;
    }
}
