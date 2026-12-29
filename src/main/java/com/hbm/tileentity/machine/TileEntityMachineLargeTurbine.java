package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.container.ContainerMachineLargeTurbine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Большая паровая турбина: пар на входе, отработанный пар на выходе, HE в сеть.
 * Мультиблок {@code {1,0,3,1,1,1}} из 1.7.10.
 */
public class TileEntityMachineLargeTurbine extends TileEntityTurbineBase
        implements IEnergyProvider, IFluidStandardTransceiver, MenuProvider {

    // Оригинальные 7 слотов: fluid ID, пустая тара, входная тара,
    // пустая тара, батарея, выходная тара, пустая тара.
    private final net.minecraftforge.items.ItemStackHandler inventory = new net.minecraftforge.items.ItemStackHandler(7) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, net.minecraft.world.item.ItemStack stack) {
            if (slot == 1 || slot == 3 || slot == 6) return false;
            if (slot == 4) return stack.getItem() instanceof com.hbm.api.energy.IBatteryItem;
            if (slot == 0) return stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier;
            return slot == 2 || slot == 5;
        }
    };

    public net.minecraftforge.items.IItemHandler getInventory() { return inventory; }
    // Pipes reach the core through fluid-capable dummy proxies. The core must
    // expose its intake tank as a Forge capability for that delegation to work.
    private final net.minecraftforge.common.util.LazyOptional<net.minecraftforge.fluids.capability.IFluidHandler>
            intakeCapability = net.minecraftforge.common.util.LazyOptional.of(() -> tanks[0]);

    @Override
    public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(
            net.minecraftforge.common.capabilities.Capability<T> cap,
            @org.jetbrains.annotations.Nullable Direction side) {
        if (!isRemoved() && cap == net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER)
            return intakeCapability.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        intakeCapability.invalidate();
    }


    public static int steamCapacity = 512_000;
    public static int spentCapacity = 10_240_000;
    public static double efficiency = 1.0D;
    public static double consumption = 0.2D;
    public static long maxPower = 100_000_000L;

    public TileEntityMachineLargeTurbine(BlockPos pos, BlockState state) {
        super(com.hbm.tileentity.ModTileEntity.MACHINE_LARGE_TURBINE.get(), pos, state);
        this.tanks = new FluidTankHBM[2];
        this.tanks[0] = new FluidTankHBM(Fluids.STEAM.get(), steamCapacity);
        this.tanks[1] = new FluidTankHBM(Fluids.SPENTSTEAM.get(), spentCapacity);
    }

    @Override public double getEfficiency() { return efficiency; }
    @Override public double consumptionPercent() { return consumption; }
    @Override public String getTurbineName() { return "machine_large_turbine"; }

    @Override
    protected void onOperationalChanged(boolean operational) {
        if (!operational) return;
        level.playSound(null, worldPosition, com.hbm.sound.ModSounds.LARGE_TURBINE.get(),
                net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            lastRotor = rotor;

            if (operational) {
                rotor += 12.0F;
            }

            if (rotor >= 360.0F) {
                rotor -= 360.0F;
                lastRotor -= 360.0F;
            }

            tickLoopSound();
            return;
        }
        // Original slots: 0 fluid identifier, 2 input canister, 5 output canister.
        net.minecraft.world.item.ItemStack[] stacks = new net.minecraft.world.item.ItemStack[inventory.getSlots()];
        for (int i = 0; i < stacks.length; i++) stacks[i] = inventory.getStackInSlot(i);
        tanks[0].setType(0, 1, stacks, inventory);
        tanks[0].loadTank(2, 3, stacks, inventory);
        tanks[1].unloadTank(5, 6, stacks, inventory);
        // Register as a steam receiver on each adjacent HBM fluid-network node.
        // As in TileEntityHeatBoiler, this is required in addition to physical dummy ports.
        Direction facing = getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
        if (getBlockState().getBlock() instanceof com.hbm.blocks.BlockDummyable multiblock) {
            for (com.hbm.util.Library.PosDir port : multiblock.getPortConnections(worldPosition, facing)) {
                trySubscribe(tanks[0].getTankType(), level, port.pos(), port.dir());
            }
        }
        // Original machine loses 5% of stored HE each tick, before generation.
        powerBuffer = (long) (powerBuffer * 0.95D);
        tickTurbine();
        // Return spent steam through the same HBM fluid-network port topology.
        if (tanks[1].getFill() > 0 && getBlockState().getBlock() instanceof com.hbm.blocks.BlockDummyable multiblock) {
            for (com.hbm.util.Library.PosDir port : multiblock.getPortConnections(worldPosition, facing)) {
                sendFluid(tanks[1], level, port.pos(), port.dir());
            }
        }
        // HBM energy cables use explicit provider registration, not Forge capabilities.
        // Probe outward-facing neighbors of the rotated multiblock ports.
        if (powerBuffer > 0 && getBlockState().getBlock() instanceof com.hbm.blocks.BlockDummyable multiblock) {
            for (com.hbm.util.Library.PosDir port : multiblock.getPortConnections(worldPosition, facing)) {
                tryProvide(level, port.pos(), port.dir());
            }
        }
        powerBuffer = Math.max(0L, Math.min(maxPower,
                com.hbm.util.Library.chargeItemsFromTE(inventory, 4, powerBuffer, maxPower)));
        // раз в секунду отправляем заполнение баков и мощность на клиент
        if (worldPosition != null && level != null && level.getGameTime() % 20 == 0) {
            if (!level.isClientSide) networkPackNT(15);
        }
    }

    @Override public long getPower() { return powerBuffer; }
    @Override public void setPower(long power) { powerBuffer = power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public boolean canConnect(Direction dir) { return true; }

    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return type == tanks[0].getTankType() || type == tanks[1].getTankType();
    }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[] { tanks[0] }; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[] { tanks[1] }; }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }

    @Override public Component getDisplayName() {
        return Component.translatable("block.hbm.machines.machine_large_turbine");
    }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerMachineLargeTurbine(id, inv, worldPosition);
    }

    @Override protected void saveAdditional(CompoundTag nbt) { super.saveAdditional(nbt); writeTurbineNbt(nbt); nbt.put("inventory", inventory.serializeNBT()); }
    @Override public void load(CompoundTag nbt) { super.load(nbt); readTurbineNbt(nbt); if (nbt.contains("inventory")) inventory.deserializeNBT(nbt.getCompound("inventory")); }

    @Override
    public com.hbm.sound.AudioWrapper createAudioLoop() {
        return com.hbm.sound.SoundHelper.createLoopedSound(
                com.hbm.sound.ModSounds.LARGE_TURBINE.get(),
                worldPosition.getX() + 0.5F, worldPosition.getY() + 0.5F, worldPosition.getZ() + 0.5F,
                0.8F, 32.0F, 1.0F, 20);
    }
}
