package com.hbm.tileentity.network;

import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.blocks.network.FlowControlPump;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerFlowControlPump;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TileEntityProxyBase;
import com.hbm.util.HBMEnums.ConnectionPriority;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class TileEntityFlowControlPump extends TileEntityMachineBase implements IControlReceiver, MenuProvider {
    public static final int MAX_BUFFER = 10_000;
    private int buffer = 100;
    private ConnectionPriority priority = ConnectionPriority.NORMAL;
    private final FluidTankHBM tank = new FluidTankHBM(Fluids.NONE.get(), buffer);
    private final FluidTankHBM[] tanks = {tank};
    private boolean disabled;
    private boolean pumping;
    private float rotor;
    private float speed;

    public TileEntityFlowControlPump(BlockPos pos, BlockState state) {
        super(ModTileEntity.FLOW_CONTROL_PUMP.get(), pos, state);
    }

    public Direction output() {
        return getBlockState().getValue(FlowControlPump.FACING).getCounterClockWise();
    }

    public int getBuffer() { return buffer; }
    public ConnectionPriority getPriority() { return priority; }
    public FluidTankHBM tank() { return tank; }
    public boolean disabled() { return disabled; }
    public float rotor(float partial) { return rotor + partial * speed; }

    public boolean configureFluid(FluidTypeHBM type) {
        if (type == null || tank.getFill() > 0 && tank.getTankType() != type) return false;
        tank.setType(type);
        setChanged();
        networkPackNT(50);
        return true;
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            speed = Mth.clamp(speed + (pumping ? 1 : -1), 0, 30);
            rotor = (rotor + speed) % 360;
            return;
        }
        Direction out = output();
        BlockPos source = worldPosition.relative(out.getOpposite());
        BlockPos sink = worldPosition.relative(out);
        disabled = level.hasNeighborSignal(worldPosition) || level.hasNeighborSignal(source) || level.hasNeighborSignal(sink);
        // Keep the excess available for output when the requested buffer shrinks.
        int capacity = Math.max(buffer, tank.getFill());
        if (tank.getMaxFill() != capacity) tank.changeTankSize(capacity);
        if (!disabled && tank.getTankType() != Fluids.NONE.get()) {
            if (level.getBlockEntity(sink) instanceof Port port && level.hasChunkAt(sink.relative(out))) {
                port.tryProvide(tank, level, sink.relative(out), out);
            }
            if (level.getBlockEntity(source) instanceof Port port && level.hasChunkAt(source.relative(out.getOpposite()))) {
                port.trySubscribe(tank.getTankType(), level, source.relative(out.getOpposite()), out.getOpposite());
            }
        }
        if (level.getGameTime() % 5 == 0) {
            networkPackNT(50);
            pumping = false;
        }
    }

    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).inflate(1, 0, 1); }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerFlowControlPump(id, this);
    }

    @Override
    public boolean hasPermission(Player player) {
        return isUsableByPlayer(player) && player.containerMenu instanceof ContainerFlowControlPump menu && menu.pump() == this;
    }

    private void setPriority(int index) {
        var values = ConnectionPriority.values();
        priority = values[Mth.clamp(index, 0, values.length - 1)];
    }

    @Override
    public void receiveControl(CompoundTag data) {
        if (data.contains("capacity")) buffer = Mth.clamp(data.getInt("capacity"), 0, MAX_BUFFER);
        if (tank.getFill() == 0 && data.contains("pressure")) tank.withPressure(Mth.clamp(data.getInt("pressure"), 0, 5));
        if (data.contains("priority")) setPriority(data.getInt("priority"));
        tank.changeTankSize(Math.max(buffer, tank.getFill()));
        setChanged();
        networkPackNT(50);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tank.writeToNBT(tag, "t");
        tag.putInt("buffer", buffer);
        tag.putInt("priority", priority.ordinal());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag, "t");
        buffer = Mth.clamp(tag.getInt("buffer"), 0, MAX_BUFFER);
        setPriority(tag.getInt("priority"));
        tank.changeTankSize(Math.max(buffer, tank.getFill()));
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        tank.serialize(buf);
        buf.writeInt(buffer).writeByte(priority.ordinal()).writeBoolean(disabled).writeBoolean(pumping);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        tank.deserialize(buf);
        buffer = buf.readInt();
        setPriority(buf.readByte());
        disabled = buf.readBoolean();
        pumping = buf.readBoolean();
    }

    public static final class Port extends TileEntityProxyBase implements IFluidStandardTransceiver {
        private static final FluidTankHBM[] EMPTY = {};

        public Port(BlockPos pos, BlockState state) {
            super(ModTileEntity.FLOW_CONTROL_PUMP_PORT.get(), pos, state);
        }

        private TileEntityFlowControlPump pump() {
            return getTE() instanceof TileEntityFlowControlPump core ? core : null;
        }

        private boolean output(TileEntityFlowControlPump core) {
            return worldPosition.equals(core.worldPosition.relative(core.output()));
        }

        @Override public boolean canConnect(FluidTypeHBM type, Direction side) {
            var core = pump();
            return core != null && core.tank.getTankType() == type
                    && side == (output(core) ? core.output() : core.output().getOpposite());
        }

        @Override public FluidTankHBM[] getAllTanks() {
            var core = pump();
            return core == null ? EMPTY : core.tanks;
        }

        @Override public FluidTankHBM[] getReceivingTanks() {
            var core = pump();
            return core == null || core.disabled || output(core) || core.tank.getFill() >= core.buffer ? EMPTY : core.tanks;
        }

        @Override public FluidTankHBM[] getSendingTanks() {
            var core = pump();
            return core == null || core.disabled || !output(core) ? EMPTY : core.tanks;
        }

        @Override public ConnectionPriority getFluidPriority() {
            var core = pump();
            return core == null ? ConnectionPriority.NORMAL : core.priority;
        }

        @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
            long left = IFluidStandardTransceiver.super.transferFluid(type, pressure, amount);
            if (left < amount) pump().setChanged();
            return left;
        }

        @Override public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
            var core = pump();
            if (core == null || amount <= 0) return;
            IFluidStandardTransceiver.super.useUpFluid(type, pressure, amount);
            core.pumping = true;
            core.setChanged();
        }
    }
}
