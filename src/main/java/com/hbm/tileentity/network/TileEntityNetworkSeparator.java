package com.hbm.tileentity.network;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.api.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.network.BlockNetworkSeparator;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerNetworkSeparator;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import com.hbm.tileentity.TileEntityProxyBase;
import com.hbm.uninos.EnergyNodespace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public final class TileEntityNetworkSeparator extends TileEntityMachineBase implements IRORInteractive, IRORValueProvider, IControlReceiver, MenuProvider {
    public static final long MAX_LIMIT = 10_000_000_000L;
    private long limit = 1_000;
    private long power;
    private long actualLimit = limit;
    private IEnergyReceiver.ConnectionPriority priority = IEnergyReceiver.ConnectionPriority.NORMAL;
    private long sent;
    private final long[] history = new long[20];
    private int historyIndex;
    private long secondTransfer;
    private long lastTransfer;
    private boolean blocked;

    public TileEntityNetworkSeparator(BlockPos pos, BlockState state) {
        super(ModTileEntity.NETWORK_SEPARATOR.get(), pos, state);
    }

    public Direction outputDirection() {
        return getBlockState().getValue(BlockNetworkSeparator.FACING).getCounterClockWise();
    }

    public IEnergyReceiver.ConnectionPriority getPriority() { return priority; }

    @Override public Component getDisplayName() { return Component.translatable("block.hbm.network_separator"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerNetworkSeparator(id, this);
    }

    @Override
    public boolean hasPermission(Player player) {
        return isUsableByPlayer(player) && player.containerMenu instanceof ContainerNetworkSeparator menu
                && menu.separator() == this;
    }

    @Override
    public void receiveControl(CompoundTag data) {
        if (data.contains("limit", net.minecraft.nbt.Tag.TAG_LONG)) {
            limit = Math.max(0, Math.min(MAX_LIMIT, data.getLong("limit")));
        }
        if (data.contains("priority", net.minecraft.nbt.Tag.TAG_INT)) {
            var options = IEnergyReceiver.ConnectionPriority.values();
            priority = options[Math.max(0, Math.min(options.length - 1, data.getInt("priority")))];
        }
        actualLimit = limit;
        setChanged();
        networkPackNT(24);
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(limit).writeLong(lastTransfer).writeLong(secondTransfer).writeByte(priority.ordinal());
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        limit = buf.readLong();
        lastTransfer = buf.readLong();
        secondTransfer = buf.readLong();
        priority = IEnergyReceiver.ConnectionPriority.values()[buf.readUnsignedByte()];
    }

    public long getLimit() { return limit; }
    public long getLastTransfer() { return lastTransfer; }
    public long getSecondTransfer() { return secondTransfer; }

    public void tick() {
        Direction output = outputDirection();
        Direction input = output.getOpposite();
        BlockPos inPort = worldPosition.relative(input);
        BlockPos outPort = worldPosition.relative(output);
        BlockPos source = inPort.relative(input);
        BlockPos sink = outPort.relative(output);

        blocked = level.hasNeighborSignal(worldPosition) || level.hasNeighborSignal(inPort) || level.hasNeighborSignal(outPort);
        lastTransfer = sent;
        sent = 0;
        secondTransfer += lastTransfer - history[historyIndex];
        history[historyIndex] = lastTransfer;
        historyIndex = (historyIndex + 1) % history.length;

        var incoming = EnergyNodespace.getNode(level, source);
        var outgoing = EnergyNodespace.getNode(level, sink);
        actualLimit = limit;
        if (outgoing != null && outgoing.hasValidNet()) {
            long remaining = limit;
            for (var receiver : outgoing.getNet().getReceivers().keySet()) {
                long demand = Math.max(0, Math.min(receiver.getMaxPower() - receiver.getPower(), receiver.getReceiverSpeed()));
                remaining -= Math.min(remaining, demand);
                if (remaining == 0) break;
            }
            actualLimit -= remaining;
        }
        if (incoming != null && outgoing != null && incoming.getNet() != null && incoming.getNet() == outgoing.getNet()) {
            blocked = true;
        }
        if (!blocked && level.hasChunkAt(source) && level.getBlockEntity(inPort) instanceof Port port) {
            port.trySubscribe(level, source, input);
        }
        if (!blocked && level.hasChunkAt(sink) && level.getBlockEntity(outPort) instanceof Port port) {
            port.tryProvide(level, sink, output);
        }
        if (level.getGameTime() % 10 == 0) networkPackNT(24);
    }

    @Override
    public String[] getFunctionInfo() {
        return new String[] {PREFIX_VALUE + "deltatick", PREFIX_VALUE + "deltasecond",
                PREFIX_FUNCTION + "setlimit" + NAME_SEPARATOR + "limit",
                PREFIX_FUNCTION + "setpriority" + NAME_SEPARATOR + "priority (0-2)"};
    }

    @Override
    public String provideRORValue(String name) {
        return switch (name) {
            case PREFIX_VALUE + "deltatick" -> Long.toString(lastTransfer);
            case PREFIX_VALUE + "deltasecond" -> Long.toString(secondTransfer);
            default -> null;
        };
    }

    @Override
    public String runRORFunction(String name, String[] args) {
        if (args.length == 0) return null;
        if ((PREFIX_FUNCTION + "setlimit").equals(name)) {
            try {
                limit = Math.max(0, Math.min(MAX_LIMIT, Long.parseLong(args[0])));
            } catch (NumberFormatException ignored) {
                return EX_FORMAT;
            }
            setChanged();
        }
        if ((PREFIX_FUNCTION + "setpriority").equals(name)) {
            priority = IEnergyReceiver.ConnectionPriority.values()[IRORInteractive.parseInt(args[0], 0, 2) + 1];
            setChanged();
        }
        return null;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putLong("limit", limit);
        tag.putInt("priority", priority.ordinal());
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = Math.max(0, Math.min(MAX_LIMIT, tag.getLong("power")));
        if (tag.contains("limit")) limit = Math.max(0, Math.min(MAX_LIMIT, tag.getLong("limit")));
        actualLimit = limit;
        if (tag.contains("priority")) {
            var priorities = IEnergyReceiver.ConnectionPriority.values();
            priority = priorities[Math.max(0, Math.min(priorities.length - 1, tag.getInt("priority")))];
        }
    }

    public static final class Port extends TileEntityProxyBase implements IEnergyProvider, IEnergyReceiver {
        public Port(BlockPos pos, BlockState state) {
            super(ModTileEntity.NETWORK_SEPARATOR_PORT.get(), pos, state);
        }

        private TileEntityNetworkSeparator separator() {
            return getTE() instanceof TileEntityNetworkSeparator separator ? separator : null;
        }

        private boolean output(TileEntityNetworkSeparator separator) {
            return worldPosition.equals(separator.worldPosition.relative(separator.outputDirection()));
        }

        @Override
        public boolean canConnect(Direction side) {
            var core = separator();
            return core != null && side == (output(core) ? core.outputDirection() : core.outputDirection().getOpposite());
        }

        @Override public long getPower() { var core = separator(); return core == null ? 0 : core.power; }
        @Override public long getMaxPower() { var core = separator(); return core == null ? 0 : Math.max(core.actualLimit, core.power); }
        @Override public long getReceiverSpeed() {
            var core = separator();
            return core == null || core.blocked || output(core) ? 0 : Math.max(0, core.actualLimit - core.power);
        }
        @Override public long getProviderSpeed() {
            var core = separator();
            return core == null || core.blocked || !output(core) ? 0 : Math.max(0, core.limit - core.sent);
        }
        @Override public ConnectionPriority getPriority() {
            var core = separator();
            return core == null ? ConnectionPriority.NORMAL : core.priority;
        }

        @Override
        public long transferPower(long offered) {
            long accepted = Math.min(Math.max(0, offered), getReceiverSpeed());
            var core = separator();
            if (core != null && accepted > 0) {
                core.power += accepted;
                core.setChanged();
            }
            return offered - accepted;
        }

        @Override
        public void setPower(long value) {
            var core = separator();
            if (core == null || !output(core)) return;
            long removed = Math.min(Math.max(0, core.power - Math.max(0, value)), getProviderSpeed());
            if (removed > 0) {
                core.power -= removed;
                core.sent += removed;
                core.setChanged();
            }
        }
    }
}
