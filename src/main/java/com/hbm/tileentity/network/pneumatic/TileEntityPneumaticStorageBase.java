package com.hbm.tileentity.network.pneumatic;

import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.api.pneumatic.*;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.uninos.UniNodespace;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public abstract class TileEntityPneumaticStorageBase extends TileEntityMachineBase
        implements ISlotMonitorProvider, IFluidStandardReceiver, net.minecraft.world.MenuProvider {
    public final FluidTankHBM compair = new FluidTankHBM(Fluids.AIR.get(), PneumaticTransport.AIR_CAPACITY).withPressure(1);
    private final SlotMonitor[] monitors;
    private PneumaticNode node;

    protected TileEntityPneumaticStorageBase(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        monitors = new SlotMonitor[slots];
        for (int i = 0; i < slots; i++) monitors[i] = new SlotMonitor(i, this);
    }

    @Override public @NotNull net.minecraft.network.chat.Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,
            @NotNull net.minecraft.world.entity.player.Inventory inv, @NotNull net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerPneumoStorage(id, inv, this);
    }

    public void tick() {
        if (!(level instanceof ServerLevel server)) return;
        if (node == null || node.isExpired()) {
            node = PneumaticNode.pipe(worldPosition, Arrays.asList(Direction.values()));
            UniNodespace.createNode(server, node);
        }
        for (Direction side : Direction.values()) {
            BlockPos neighbor = worldPosition.relative(side);
            if (server.hasChunkAt(neighbor)) trySubscribe(Fluids.AIR.get(), server, neighbor, side);
        }
        if (node.hasValidNet()) node.getNet().registerStorage(this);
        if (compair.getFill() > 0) {
            // В эталоне деление целочисленное: от 1 до 10 mB за тик.
            int cost = 1 + (int)(9L * compair.getFill() / Math.max(1, compair.getMaxFill()));
            compair.setFill(Math.max(0, compair.getFill() - cost));
            setChanged();
        }
        networkPackNT(15);
    }

    public void nextPressure() {
        if (!(level instanceof ServerLevel)) return;
        compair.setFill(0);
        compair.withPressure(compair.getPressure() % 5 + 1);
        setChanged();
    }

    protected final boolean canMutate() {
        return level instanceof ServerLevel && !isRemoved() && level.getBlockEntity(worldPosition) == this;
    }

    @Override public PneumaticNode getPneumaticNode() { return node; }
    @Override public BlockPos getStoragePos() { return worldPosition; }
    @Override public SlotMonitor[] getMonitors() { return monitors.clone(); }
    @Override public boolean isAvailableToCache(StackCache cache) {
        return canMutate() && compair.getFill() > 0 && node != null && node.hasValidNet()
                && node.getNet().canReach(cache.node(), node, cache.position(), worldPosition, compair.getPressure());
    }

    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) { return type == Fluids.AIR.get(); }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{compair}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{compair}; }
    @Override public long getReceiverSpeed(FluidTypeHBM type, int pressure) {
        return Math.max(1, Math.min(100, (compair.getMaxFill() - compair.getFill()) / 25));
    }
    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        long left = IFluidStandardReceiver.super.transferFluid(type, pressure, amount);
        if (left != amount) setChanged();
        return left;
    }

    private void detachNode() {
        if (level instanceof ServerLevel && node != null) {
            if (node.hasValidNet()) node.getNet().unregisterStorage(this);
            UniNodespace.destroyNode(level, node);
        }
        node = null;
    }
    @Override public void setRemoved() { detachNode(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { detachNode(); super.onChunkUnloaded(); }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        compair.writeToNBT(tag, "tank");
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        compair.readFromNBT(tag, "tank");
    }
    @Override public void serialize(ByteBuf buf) { super.serialize(buf); compair.serialize(buf); }
    @Override public void deserialize(ByteBuf buf) { super.deserialize(buf); compair.deserialize(buf); }
}
