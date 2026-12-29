package com.hbm.tileentity.storage;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.blocks.network.MachineBatteryREDD;
import com.hbm.inventory.container.ContainerBatteryREDD;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.uninos.EnergyNode;
import com.hbm.uninos.EnergyNodespace;
import com.hbm.util.Library;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;

public final class TileEntityBatteryREDD extends TileEntityMachineBase implements IEnergyProvider, IEnergyReceiver, IPersistentNBT, MenuProvider {
    private static final long TRANSFER_LIMIT = Long.MAX_VALUE / 100L;
    private static final BigInteger VISIBLE_BUFFER = BigInteger.valueOf(TRANSFER_LIMIT / 2);

    private BigInteger stored = BigInteger.ZERO;
    private BigInteger delta = BigInteger.ZERO;
    private BigInteger lastSample = BigInteger.ZERO;
    private int redLow;
    private int redHigh = 2;
    private ConnectionPriority priority = ConnectionPriority.LOW;
    private EnergyNode node;
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> inventory);
    public float previousRotation;
    public float rotation;
    private AudioWrapper sound;

    public TileEntityBatteryREDD(BlockPos pos, BlockState state) {
        super(ModTileEntity.REDD_BATTERY.get(), pos, state);
    }

    public BigInteger getStoredEnergy() { return stored; }
    public BigInteger getDelta() { return delta; }
    public IItemHandler getItemHandler() { return inventory; }
    public int getRedLow() { return redLow; }
    public int getRedHigh() { return redHigh; }

    public boolean configure(Player player, int button) {
        if (!isUsableByPlayer(player)) return false;
        switch (button) {
            case 0 -> redLow = (redLow + 1) % 4;
            case 1 -> redHigh = (redHigh + 1) % 4;
            case 2 -> priority = ConnectionPriority.values()[1 + priority.ordinal() % 3];
            default -> { return false; }
        }
        setChanged();
        networkPackNT(64);
        return true;
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            previousRotation = rotation;
            rotation += (float) Math.min(Math.pow(Math.log(stored.doubleValue() * 0.05 + 1) * 0.05, 5), 15);
            if (rotation >= 360) {
                rotation -= 360;
                previousRotation -= 360;
            }
            updateSound();
            return;
        }

        var block = (MachineBatteryREDD) getBlockState().getBlock();
        Direction facing = getBlockState().getValue(MachineBatteryREDD.FACING);
        var ports = block.getPortPositions(worldPosition, facing);
        var connections = getPortConnections();
        if (node == null || node.expired) {
            var positions = new java.util.ArrayList<>(ports);
            positions.add(worldPosition);
            node = new EnergyNode(positions.toArray(BlockPos[]::new)).setConnections(connections.toArray(Library.PosDir[]::new));
            EnergyNodespace.createNode(level, node);
        }

        boolean powered = level.hasNeighborSignal(worldPosition) || ports.stream().anyMatch(level::hasNeighborSignal);
        int mode = powered ? redHigh : redLow;
        boolean receiving = mode == 0 || mode == 1;
        boolean providing = mode == 1 || mode == 2;
        if (node.hasValidNet()) {
            var network = node.getNet();
            if (receiving) network.addReceiver(this); else network.removeReceiver(this);
            if (providing) network.addProvider(this); else network.removeProvider(this);
        }
        if (providing) {
            for (Library.PosDir connection : connections) {
                if (level.hasChunkAt(connection.pos())) tryProvide(level, connection.pos(), connection.dir());
            }
        }

        transferPower(Library.chargeTEFromItems(inventory, 0, 0, TRANSFER_LIMIT));
        long available = getPower();
        usePower(available - Library.chargeItemsFromTE(inventory, 1, available, TRANSFER_LIMIT));
        if (level.getGameTime() % 20 == 0) {
            delta = stored.subtract(lastSample);
            lastSample = stored;
            networkPackNT(64);
        }
    }

    @Override public long getPower() { return stored.min(VISIBLE_BUFFER).longValue(); }
    @Override public long getMaxPower() { return TRANSFER_LIMIT; }
    @Override public ConnectionPriority getPriority() { return priority; }

    @Override
    public void setPower(long value) {
        // Сетевой интерфейс видит только окно отдачи, полный заряд хранится отдельно.
        long change = Math.max(0, Math.min(TRANSFER_LIMIT, value)) - getPower();
        if (change < 0) usePower(-change);
        if (change > 0) transferPower(change);
    }

    @Override
    public long transferPower(long offered) {
        if (offered > 0) {
            stored = stored.add(BigInteger.valueOf(offered));
            setChanged();
        }
        return 0;
    }

    @Override
    public void usePower(long amount) {
        if (amount > 0) {
            stored = stored.subtract(BigInteger.valueOf(amount)).max(BigInteger.ZERO);
            setChanged();
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void updateSound() {
        float speed = rotation - previousRotation;
        if (speed <= 0) {
            stopSound();
            return;
        }
        if (sound == null) {
            sound = createAudioLoop();
            if (sound != null) sound.startSound();
        } else if (!sound.isPlaying()) {
            sound = rebootAudio(sound);
        }
        if (sound != null) {
            sound.updatePitch(0.5F + speed / 10F);
            sound.keepAlive();
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public AudioWrapper createAudioLoop() {
        return SoundHelper.createLoopedSound(ModSounds.FENSU_HUM.get(), worldPosition.getX() + 0.5F,
                worldPosition.getY() + 5.5F, worldPosition.getZ() + 0.5F, getVolume(1.5F), 25F, 0.5F, 5);
    }

    private void stopSound() {
        if (sound == null) return;
        sound.stopSound();
        sound = null;
    }

    @Override
    public void onChunkUnloaded() {
        stopSound();
        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved() {
        stopSound();
        if (node != null && level != null && !level.isClientSide) {
            EnergyNodespace.destroyNode(level, worldPosition);
            node = null;
        }
        super.setRemoved();
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        return capability == ForgeCapabilities.ITEM_HANDLER ? inventoryCap.cast() : super.getCapability(capability, side);
    }

    @Override public void invalidateCaps() { super.invalidateCaps(); inventoryCap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); inventoryCap = LazyOptional.of(() -> inventory); }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", inventory.serializeNBT());
        writeNBT(tag);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("items")) inventory.deserializeNBT(tag.getCompound("items"));
        readNBT(tag);
        lastSample = stored;
    }

    @Override
    public void writeNBT(CompoundTag tag) {
        CompoundTag data = new CompoundTag();
        data.putByteArray("power", stored.toByteArray());
        data.putInt("modeLow", redLow);
        data.putInt("modeHigh", redHigh);
        data.putInt("priority", priority.ordinal());
        tag.put(NBT_PERSISTENT_KEY, data);
    }

    @Override
    public void readNBT(CompoundTag tag) {
        if (!tag.contains(NBT_PERSISTENT_KEY)) return;
        CompoundTag data = tag.getCompound(NBT_PERSISTENT_KEY);
        byte[] energy = data.getByteArray("power");
        stored = energy.length == 0 ? BigInteger.ZERO : new BigInteger(energy).max(BigInteger.ZERO);
        redLow = Math.max(0, Math.min(3, data.getInt("modeLow")));
        redHigh = data.contains("modeHigh") ? Math.max(0, Math.min(3, data.getInt("modeHigh"))) : 2;
        priority = ConnectionPriority.values()[Math.max(1, Math.min(3, data.getInt("priority")))];
        setChanged();
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        FriendlyByteBuf packet = new FriendlyByteBuf(buf);
        packet.writeByteArray(stored.toByteArray());
        packet.writeByteArray(delta.toByteArray());
        buf.writeByte(redLow).writeByte(redHigh).writeByte(priority.ordinal());
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        FriendlyByteBuf packet = new FriendlyByteBuf(buf);
        stored = new BigInteger(packet.readByteArray(1024));
        delta = new BigInteger(packet.readByteArray(1024));
        redLow = buf.readUnsignedByte();
        redHigh = buf.readUnsignedByte();
        priority = ConnectionPriority.values()[buf.readUnsignedByte()];
    }

    @Override public Component getDisplayName() { return Component.translatable("block.hbm.machine_battery_redd"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerBatteryREDD(id, inv, this);
    }
}
