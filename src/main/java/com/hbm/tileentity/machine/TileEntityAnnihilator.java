package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.config.GeneralConfig;
import com.hbm.handler.radiation.RadiationEvents;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.HazardRegistry;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerAnnihilator;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Polluting;
import com.hbm.inventory.fluid.trait.FluidTrait.FluidReleaseType;
import com.hbm.inventory.recipes.AnnihilatorRecipes;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.saveddata.AnnihilatorSavedData;
import com.hbm.sound.ModSounds;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import java.math.BigInteger;

public class TileEntityAnnihilator extends TileEntityLoadedBase
        implements MenuProvider, IFluidStandardReceiver, IBufPacketReceiver, IControlReceiver {

    public static final int MAX_POOL_LENGTH = 20;
    private static final String DEFAULT_POOL = "Recycling";
    private final FluidTankHBM tank = new FluidTankHBM(Fluids.NONE.get(), 2_500_000);
    private String pool = DEFAULT_POOL;
    private String monitor = "0";

    private final ItemStackHandler inventory = new ItemStackHandler(11) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 || slot == 8 || slot == 9 || (slot == 1 && stack.getItem() instanceof IItemFluidIdentifier);
        }
    };

    private final LazyOptional<IItemHandler> automation = LazyOptional.of(() -> new IItemHandler() {
        @Override public int getSlots() { return 7; }
        @Override public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }
        @Override public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slot == 0; }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? inventory.insertItem(0, stack, simulate) : stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= 2 ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    });

    public TileEntityAnnihilator(BlockPos pos, BlockState state) {
        super(ModTileEntity.ANNIHILATOR.get(), pos, state);
    }

    public ItemStackHandler getInventory() { return inventory; }
    public String getPool() { return pool; }
    public String getMonitor() { return monitor; }

    public void tick() {
        if (!(level instanceof ServerLevel serverLevel)) return;
        var state = getBlockState();
        Direction direction = state.getValue(BlockDummyable.FACING);
        BlockPos chimney = worldPosition.relative(direction.getOpposite(), 3).above(9);
        if (inventory.getStackInSlot(1).getItem() instanceof IItemFluidIdentifier identifier) {
            FluidTypeHBM fluid = identifier.getType(level, worldPosition, inventory.getStackInSlot(1));
            if (fluid != tank.getTankType() && tank.getFill() == 0) {
                tank.setType(fluid);
                setChanged();
            }
        }
        if (tank.getTankType() != Fluids.NONE.get()) {
            var block = (BlockDummyable) state.getBlock();
            for (var port : block.getPortConnections(worldPosition, direction)) {
                trySubscribe(tank.getTankType(), level, port.pos(), port.dir());
            }
        }

        AnnihilatorSavedData data = AnnihilatorSavedData.get(serverLevel);
        boolean destroyed = processItem(data, 0, chimney);
        if (tank.getFill() > 0) {
            int amount = tank.getFill();
            data.add(pool, AnnihilatorSavedData.fluidKey(tank.getTankType()), amount);
            FT_Polluting.pollute(level, worldPosition, tank.getTankType(), FluidReleaseType.BURN, amount * 2);
            tank.setFill(0);
            setChanged();
            destroyed = true;
        }
        if (destroyed) {
            serverLevel.sendParticles(ParticleTypes.FLAME, chimney.getX() + 0.5, chimney.getY() - 0.25,
                    chimney.getZ() + 0.5, 3, 0.05, 0.1, 0.05, 0.02);
            if (level.getGameTime() % 3 == 0) {
                level.playSound(null, chimney, ModSounds.FLAMETHROWER_SHOOT.get(),
                        SoundSource.BLOCKS, 1, 0.5F + level.random.nextFloat() * 0.25F);
            }
        }
        processItem(data, 9, chimney);
        updateMonitor(data);
        networkPackNT(25);
    }

    private boolean processItem(AnnihilatorSavedData data, int slot, BlockPos chimney) {
        ItemStack stack = inventory.getStackInSlot(slot);
        if (stack.isEmpty()) return false;
        int count = slot == 9 ? 1 : stack.getCount();
        String itemKey = AnnihilatorSavedData.itemKey(stack);
        AnnihilatorRecipes.Milestone matched = null;
        ItemStack payout = ItemStack.EMPTY;
        for (var milestone : AnnihilatorRecipes.MILESTONES) {
            if (!milestone.matches(stack)) continue;
            matched = milestone;
            BigInteger previous = data.getCount(pool, milestone.key(stack));
            BigInteger threshold = BigInteger.valueOf(milestone.threshold());
            if (GeneralConfig.ENABLE_528 && previous.add(BigInteger.valueOf(count)).compareTo(threshold) >= 0
                    && (slot == 9 || previous.compareTo(threshold) < 0)) {
                payout = ItemBlueprints.make(milestone.blueprint());
            }
            break;
        }
        if (!payout.isEmpty() && !storePayout(payout, slot == 9 ? 10 : 2, slot == 9 ? 10 : 7)) {
            return false;
        }
        data.add(pool, itemKey, count);
        if (matched != null && !matched.key(stack).equals(itemKey)) {
            data.add(pool, matched.key(stack), count);
        }
        float radiation = HazardSystem.getHazardLevelFromStack(stack.copyWithCount(count), HazardRegistry.RADIATION);
        if (radiation > 0) RadiationEvents.incrementRadiation(level, chimney, Math.min(radiation * 5, 1_000));
        inventory.extractItem(slot, count, false);
        return true;
    }

    private boolean storePayout(ItemStack payout, int first, int last) {
        int empty = -1;
        for (int i = first; i <= last; i++) {
            ItemStack existing = inventory.getStackInSlot(i);
            if (existing.isEmpty()) {
                if (empty < 0) empty = i;
            } else if (ItemStack.isSameItemSameTags(existing, payout)
                    && existing.getCount() + payout.getCount() <= existing.getMaxStackSize()) {
                inventory.setStackInSlot(i, existing.copyWithCount(existing.getCount() + payout.getCount()));
                return true;
            }
        }
        if (empty < 0) return false;
        inventory.setStackInSlot(empty, payout);
        return true;
    }

    private void updateMonitor(AnnihilatorSavedData data) {
        ItemStack stack = inventory.getStackInSlot(8);
        if (stack.isEmpty()) {
            monitor = "0";
        } else {
            String key = stack.getItem() instanceof IItemFluidIdentifier identifier
                    ? AnnihilatorSavedData.fluidKey(identifier.getType(level, worldPosition, stack))
                    : AnnihilatorSavedData.itemKey(stack);
            monitor = data.getCount(pool, key).toString();
        }
    }

    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) { return type == tank.getTankType(); }
    @Override
    public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        long left = IFluidStandardReceiver.super.transferFluid(type, pressure, amount);
        if (left != amount) setChanged();
        return left;
    }

    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{tank}; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tank}; }
    @Override public Component getDisplayName() { return Component.translatable("container.annihilator"); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new ContainerAnnihilator(id, playerInventory, this);
    }

    @Override
    public boolean hasPermission(Player player) {
        return player.containerMenu instanceof ContainerAnnihilator menu && menu.getMachine() == this && menu.stillValid(player);
    }

    @Override
    public void receiveControl(CompoundTag data) {
        String next = data.getString("pool");
        if (!next.isBlank() && next.length() <= MAX_POOL_LENGTH && !next.equals(pool)) {
            pool = next;
            setChanged();
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) return automation.cast();
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        automation.invalidate();
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        FriendlyByteBuf network = new FriendlyByteBuf(buf);
        network.writeUtf(pool, MAX_POOL_LENGTH);
        network.writeUtf(monitor);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        FriendlyByteBuf network = new FriendlyByteBuf(buf);
        pool = network.readUtf(MAX_POOL_LENGTH);
        monitor = network.readUtf();
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        inventory.deserializeNBT(nbt.getCompound("inventory"));
        tank.readFromNBT(nbt, "tank");
        receiveControl(nbt);
    }

    @Override
    protected void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        nbt.put("inventory", inventory.serializeNBT());
        tank.writeToNBT(nbt, "tank");
        nbt.putString("pool", pool);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-5, 0, -5), worldPosition.offset(6, 9, 6));
    }
}
