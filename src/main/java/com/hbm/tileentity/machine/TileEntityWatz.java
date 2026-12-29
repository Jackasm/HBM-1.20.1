package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.blocks.machine.WatzPump;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemWatzPellet;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.network.chat.Component;
import com.hbm.inventory.container.ContainerWatz;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

/** Инвентарь и резервуары одного сформированного яруса WATZ. */
public final class TileEntityWatz extends TileEntityMachineBase implements IFluidStandardTransceiver, MenuProvider {
    public static final int SLOT_COUNT = 24;
    public static final int TANK_CAPACITY = 64_000;
    private final FluidTankHBM[] tanks = {
            new FluidTankHBM(Fluids.COOLANT.get(), TANK_CAPACITY),
            new FluidTankHBM(Fluids.COOLANT_HOT.get(), TANK_CAPACITY),
            new FluidTankHBM(Fluids.WATZ.get(), TANK_CAPACITY)
    };
    private final ItemStack[] locks = new ItemStack[SLOT_COUNT];
    private boolean locked;
    private boolean on;
    private int heat;
    private double fluxBase, fluxReaction;
    private long mudOverflow;
    private int overflowTicks;
    private long sharedMudOverflow;
    private final long[] sharedFill = new long[3];
    private long sharedCapacity = TANK_CAPACITY;
    private long lastColumnTick = Long.MIN_VALUE;
    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return stack.getItem() instanceof ItemWatzPellet
                    && (!locked || (!locks[slot].isEmpty() && stack.is(locks[slot].getItem())));
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private final LazyOptional<IItemHandler> inventoryCapability = LazyOptional.of(() -> inventory);
    private final LazyOptional<IItemHandler> automationCapability = LazyOptional.of(() -> new IItemHandler() {
        @Override public int getSlots() { return SLOT_COUNT; }
        @Override public @NotNull ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) { return inventory.isItemValid(slot, stack); }
        @Override public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return inventory.insertItem(slot, stack, simulate);
        }
        @Override public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return inventory.getStackInSlot(slot).is(ModItems.WATZ_PELLET_DEPLETED.get())
                    ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    });

    public TileEntityWatz(BlockPos pos, BlockState state) {
        super(ModTileEntity.WATZ.get(), pos, state);
        Arrays.fill(locks, ItemStack.EMPTY);
    }

    @Override public Component getDisplayName() { return Component.translatableWithFallback("container.watz", "WATZ"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new ContainerWatz(id, playerInventory, this);
    }

    public ItemStackHandler getInventory() { return inventory; }
    public boolean isLocked() { return locked; }

    public void toggleLock() {
        if (level == null || level.isClientSide) return;
        locked = !locked;
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            locks[i] = locked && stack.getItem() instanceof ItemWatzPellet
                    ? new ItemStack(stack.getItem()) : ItemStack.EMPTY;
        }
        setChanged();
    }

    public ItemStack getLockedItem(int slot) { return locks[slot].copy(); }

    public void tick() {
        if (level == null || level.isClientSide) return;
        for (var port : getPortConnections()) {
            if (!level.hasChunkAt(port.pos()) || level.getBlockState(port.pos()).is(ModBlocks.WATZ.get())) continue;
            trySubscribe(tanks[0].getTankType(), level, port.pos(), port.dir());
            for (int i = 1; i < tanks.length; i++) {
                if (tanks[i].getFill() > 0) sendFluid(tanks[i], level, port.pos(), port.dir());
            }
        }
        updateColumn();
        if (!isRemoved()) setChanged();

    }

    public boolean isOn() { return on; }
    public int getHeat() { return heat; }
    public double getFluxDisplay() { return fluxBase + fluxReaction; }
    public long getMudOverflow() { return sharedMudOverflow; }
    public long getSharedFill(int tank) { return sharedFill[tank]; }
    public long getSharedCapacity() { return sharedCapacity; }

    private TileEntityWatz segmentAt(BlockPos pos) {
        if (!level.hasChunkAt(pos)) return null;
        return level.getBlockEntity(pos) instanceof TileEntityWatz segment && !segment.isRemoved()
                ? segment : null;
    }

    /** Только верхний ярус координирует общую колонну, один раз за серверный тик. */
    private void updateColumn() {
        if (segmentAt(worldPosition.above(3)) != null) return;
        long now = level.getGameTime();
        if (lastColumnTick == now) return;
        List<TileEntityWatz> segments = new ArrayList<>();
        TileEntityWatz segment = this;
        while (segment != null) {
            segments.add(segment);
            segment = segmentAt(segment.worldPosition.below(3));
        }
        boolean powered = isPumpPowered();
        long capacity = (long) TANK_CAPACITY * segments.size();
        long[] fill = new long[3];
        for (TileEntityWatz part : segments) {
            for (int i = 0; i < 3; i++) fill[i] += part.tanks[i].getFill();
        }

        // Сначала возвращаем сохранённый излишек в освободившиеся резервуары.
        long pending = 0;
        for (TileEntityWatz part : segments) {
            long recovered = Math.min(part.mudOverflow, Math.max(0, capacity - fill[2]));
            fill[2] += recovered;
            part.mudOverflow -= recovered;
            pending += part.mudOverflow;
        }
        boolean running = powered && pending == 0 && fill[2] < capacity;

        // Охлаждение снизу вверх, перемещение пеллет сверху вниз.
        for (int i = segments.size() - 1; i >= 0; i--) segments.get(i).cool(fill, capacity);
        for (int i = 0; i < segments.size(); i++) {
            TileEntityWatz part = segments.get(i);
            part.updateGameReaction(fill, running);
            if (i > 0) part.transferPelletsFrom(segments.get(i - 1));
        }
        // Излишек сохраняется до освобождения места в резервуарах.
        if (fill[2] > capacity) {
            mudOverflow += fill[2] - capacity;
            pending += fill[2] - capacity;
            fill[2] = capacity;
        }

        for (TileEntityWatz part : segments) {
            part.on = running && pending == 0 && fill[2] < capacity;
            part.sharedMudOverflow = pending;
            part.heat = (int) (part.heat * 0.99D);
            part.sharedCapacity = capacity;
            System.arraycopy(fill, 0, part.sharedFill, 0, 3);
            part.lastColumnTick = now;
            if (now % 20 == 0 && part.on && part.getFluxDisplay() > 0) {
                // Fixed gameplay emission, independent of real-world fuel properties.
                var chunk = new net.minecraft.world.level.ChunkPos(part.worldPosition);
                var data = com.hbm.handler.radiation.RadiationCapability.getChunkData(level, chunk);
                if (data != null) {
                    data.addRadiation(part.worldPosition.getX(), part.worldPosition.getY(),
                            part.worldPosition.getZ(), 1.0F);
                    com.hbm.handler.radiation.RadiationTicker.markRadiationArrived(level, chunk);
                }
            }
        }
        // Распределение общего объёма снизу вверх без создания или потери жидкости.
        for (int i = segments.size() - 1; i >= 0; i--) {
            TileEntityWatz part = segments.get(i);
            for (int j = 0; j < 3; j++) {
                int amount = (int) Math.min(TANK_CAPACITY, fill[j]);
                part.tanks[j].setFill(amount);
                fill[j] -= amount;
            }
            part.setChanged();
        }
        // Server-side visual feedback for the existing in-game overflow interlock.
        if (level instanceof net.minecraft.server.level.ServerLevel server && now % 20 == 0) {
            if (pending > 0 || segments.get(0).sharedFill[2] >= capacity) {
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE,
                        worldPosition.getX() + 0.5, worldPosition.getY() + 2.8, worldPosition.getZ() + 0.5,
                        8, 0.8, 0.2, 0.8, 0.02);
                server.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH,
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 0.7F);
            }
        }
        // A sustained, unrecovered overflow is a fictional gameplay failure.
        // Only the coordinating section is removed, through normal multiblock cleanup.
        if (pending > 0 && powered) {
            overflowTicks = Math.min(200, overflowTicks + 1);
        } else {
            overflowTicks = 0;
        }
        setChanged();
        if (overflowTicks >= 200 && level instanceof net.minecraft.server.level.ServerLevel server) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 1.5, worldPosition.getZ() + 0.5,
                    1, 0, 0, 0, 0);
            server.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,
                    net.minecraft.sounds.SoundSource.BLOCKS, 1F, 1F);
            server.removeBlock(worldPosition, false);
            return;
        }
        if (now % 5 == 0) {
            for (TileEntityWatz part : segments) {
                part.networkPackNT(25);
            }
        }
    }

    private boolean isPumpPowered() {
        BlockPos pumpPos = worldPosition.above(3);
        if (!level.hasChunkAt(pumpPos)) return false;
        BlockState state = level.getBlockState(pumpPos);
        return state.getBlock() instanceof WatzPump pump && pump.isCore(state)
                && level.hasSignal(worldPosition.above(5), Direction.UP);
    }

    private void cool(long[] fill, long capacity) {
        FT_Heatable trait = tanks[0].getTankType().getTrait(FT_Heatable.class);
        if (trait == null) return;
        FT_Heatable.HeatingStep step = trait.getFirstStep();
        if (step.heatReq <= 0 || step.amountReq <= 0 || step.amountProduced <= 0
                || step.typeProduced != tanks[1].getTankType()) return;
        long cycles = Math.min((long) (heat * 0.2D / step.heatReq),
                Math.min(fill[0] / step.amountReq, (capacity - fill[1]) / step.amountProduced));
        if (cycles <= 0) return;
        heat -= (int) (cycles * step.heatReq);
        fill[0] -= cycles * step.amountReq;
        fill[1] += cycles * step.amountProduced;
    }

    private void updateGameReaction(long[] fill, boolean enabled) {
        double base = 0, reaction = 0, heatAdded = 0;
        if (enabled) {
            for (int i = 0; i < SLOT_COUNT; i++) {
                ItemStack stack = inventory.getStackInSlot(i);
                if (stack.getItem() instanceof ItemWatzPellet pellet && ItemWatzPellet.getYield(stack) > 0)
                    base += pellet.getBaseFlux();
            }
            double input = base + fluxReaction;
            for (int i = 0; i < SLOT_COUNT; i++) {
                ItemStack stack = inventory.getStackInSlot(i);
                if (!(stack.getItem() instanceof ItemWatzPellet pellet)) continue;
                double remaining = ItemWatzPellet.getYield(stack);
                double burn = Math.min(remaining, pellet.getGameReaction(input, heat));
                double capture = Math.min(remaining - burn, pellet.getGameCapture(input));
                reaction += burn;
                heatAdded += burn * pellet.getHeatPerFlux() + capture;
                fill[2] += Math.round((burn + capture) * pellet.getMudFactor());
                ItemWatzPellet.setYield(stack, remaining - burn - capture);
            }
        }
        fluxBase = base;
        fluxReaction = reaction;
        heat = (int) Math.min(Integer.MAX_VALUE, heat + heatAdded);
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.getItem() instanceof ItemWatzPellet pellet && ItemWatzPellet.getYield(stack) <= 0)
                inventory.setStackInSlot(i, pellet.getSpentStack());
        }
    }

    private void transferPelletsFrom(TileEntityWatz above) {
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack bottom = inventory.getStackInSlot(i);
            ItemStack top = above.inventory.getStackInSlot(i);
            if (top.isEmpty()) continue;
            if (bottom.isEmpty()) {
                inventory.setStackInSlot(i, top.copy());
                above.inventory.setStackInSlot(i, ItemStack.EMPTY);
            } else if (bottom.getItem() instanceof ItemWatzPellet
                    && top.is(ModItems.WATZ_PELLET_DEPLETED.get())) {
                inventory.setStackInSlot(i, top.copy());
                above.inventory.setStackInSlot(i, bottom.copy());
            }
        }
    }

    public FluidTankHBM[] getAllTanks() { return tanks.clone(); }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tanks[0]}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tanks[1], tanks[2]}; }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return direction != null && direction.getAxis().isVertical()
                && (type == tanks[0].getTankType() || type == tanks[1].getTankType() || type == tanks[2].getTankType());
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putBoolean("isLocked", locked);
        tag.putInt("heat", heat);
        tag.putDouble("lastFluxB", fluxBase);
        tag.putDouble("lastFluxR", fluxReaction);
        tag.putLong("mudOverflow", mudOverflow);
        tag.putInt("overflowTicks", overflowTicks);
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!locks[i].isEmpty()) tag.put("lock" + i, locks[i].save(new CompoundTag()));
        }
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(tag, "t" + i);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inventory")) {
            CompoundTag items = tag.getCompound("inventory").copy();
            items.putInt("Size", SLOT_COUNT);
            inventory.deserializeNBT(items);
        }
        locked = tag.getBoolean("isLocked");
        heat = Math.max(0, tag.getInt("heat"));
        fluxBase = finitePositive(tag.getDouble("lastFluxB"));
        fluxReaction = finitePositive(tag.getDouble("lastFluxR"));
        mudOverflow = Math.max(0, tag.getLong("mudOverflow"));
        overflowTicks = Math.max(0, Math.min(200, tag.getInt("overflowTicks")));
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = ItemStack.of(tag.getCompound("lock" + i));
            locks[i] = locked && stack.getItem() instanceof ItemWatzPellet ? stack.copyWithCount(1) : ItemStack.EMPTY;
        }
        for (int i = 0; i < tanks.length; i++) {
            FluidTypeHBM expected = i == 0 ? Fluids.COOLANT.get() : i == 1 ? Fluids.COOLANT_HOT.get() : Fluids.WATZ.get();
            if (tag.contains("t" + i + "_type")) tanks[i].readFromNBT(tag, "t" + i);
            tanks[i].setType(expected);
            tanks[i].changeTankSize(TANK_CAPACITY);
            tanks[i].setFill(Math.max(0, Math.min(TANK_CAPACITY, tanks[i].getFill())));
        }
    }

    private static double finitePositive(double value) {
        return Double.isFinite(value) ? Math.max(0, value) : 0;
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        for (FluidTankHBM tank : tanks) tank.serialize(buf);
        buf.writeBoolean(locked);
        for (ItemStack lock : locks) buf.writeInt(lock.isEmpty() ? -1 : Item.getId(lock.getItem()));
        buf.writeBoolean(on);
        buf.writeInt(heat);
        buf.writeDouble(fluxBase);
        buf.writeDouble(fluxReaction);
        buf.writeLong(sharedMudOverflow);
        buf.writeLong(sharedCapacity);
        for (long fill : sharedFill) buf.writeLong(fill);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        for (FluidTankHBM tank : tanks) tank.deserialize(buf);
        locked = buf.readBoolean();
        for (int i = 0; i < SLOT_COUNT; i++) {
            int id = buf.readInt();
            locks[i] = id >= 0 && Item.byId(id) instanceof ItemWatzPellet pellet ? new ItemStack(pellet) : ItemStack.EMPTY;
        }
        on = buf.readBoolean();
        heat = buf.readInt();
        fluxBase = buf.readDouble();
        fluxReaction = buf.readDouble();
        sharedMudOverflow = Math.max(0, buf.readLong());
        sharedCapacity = buf.readLong();
        for (int i = 0; i < 3; i++) sharedFill[i] = buf.readLong();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER)
            return (side == null ? inventoryCapability : automationCapability).cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCapability.invalidate();
        automationCapability.invalidate();
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-3, 0, -3), worldPosition.offset(4, 3, 4));
    }
}
