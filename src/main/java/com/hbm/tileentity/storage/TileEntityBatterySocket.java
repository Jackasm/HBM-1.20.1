package com.hbm.tileentity.storage;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.uninos.EnergyNode;
import com.hbm.uninos.EnergyNodespace;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;

public class TileEntityBatterySocket extends TileEntityMachineBase implements IEnergyProvider, IEnergyReceiver, net.minecraft.world.MenuProvider, com.hbm.api.redstoneoverradio.IRORValueProvider, com.hbm.api.redstoneoverradio.IRORInteractive {
    private final BatterySocketStorage storage = new BatterySocketStorage(this::setChanged);
    private final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return 1; }
        @Override public ItemStack getStackInSlot(int slot) { return storage.getStackInSlot(slot); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return storage.insertItem(slot, stack, simulate);
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return storage.canExtractAutomatically(mode) ? storage.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
        @Override public int getSlotLimit(int slot) { return storage.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return storage.isItemValid(slot, stack); }
    };
    private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> automation);
    private EnergyNode node;
    private int redLow;
    private int redHigh = BatterySocketStorage.OUTPUT;
    private int mode;
    private ConnectionPriority priority = ConnectionPriority.LOW;
    private int lastComparator = -1;
    private int damageTimer, damageTarget;
    private double scPowerMult = 1D;
    private final long[] history = new long[20];
    private int historyIndex;
    private boolean historyInitialized;
    private long delta;
    private long syncPower, syncMaxPower;
    private ItemStack syncStack = ItemStack.EMPTY;

    public TileEntityBatterySocket(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public BatterySocketStorage getStorage() { return storage; }
    public int getRedLow() { return redLow; }
    public int getRedHigh() { return redHigh; }
    public long getDelta() { return delta; }
    public long getSyncPower() { return syncPower; }
    public long getSyncMaxPower() { return syncMaxPower; }
    public ItemStack getSyncStack() { return syncStack; }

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
        if (level == null || level.isClientSide || !(getBlockState().getBlock() instanceof BlockDummyable block)) return;
        Direction facing = getBlockState().getValue(BlockDummyable.FACING);
        var ports = new LinkedHashSet<>(block.getPortPositions(worldPosition, facing));
        ports.add(worldPosition);
        var connections = getPortConnections();

        if (node == null || node.expired) {
            node = EnergyNodespace.getNode(level, worldPosition);
            if (node == null || node.expired) {
                node = new EnergyNode(ports.toArray(BlockPos[]::new))
                        .setConnections(connections.toArray(Library.PosDir[]::new));
                EnergyNodespace.createNode(level, node);
            }
        }

        mode = ports.stream().anyMatch(level::hasNeighborSignal) ? redHigh : redLow;
        boolean receiving = mode == BatterySocketStorage.INPUT || mode == BatterySocketStorage.BUFFER;
        boolean providing = mode == BatterySocketStorage.OUTPUT || mode == BatterySocketStorage.BUFFER;
        if (node.hasValidNet()) {
            var net = node.getNet();
            if (receiving) net.addReceiver(this); else net.removeReceiver(this);
            if (providing) net.addProvider(this); else net.removeProvider(this);
        }

        if (hasSCLoaded()) {
            if (damageTarget <= 0) pickNewSCTarget();
            if (++damageTimer >= damageTarget) dischargeSC();
            scPowerMult = net.minecraft.util.Mth.clamp(scPowerMult + (level.random.nextDouble() * 2D - 1D) / 100D, 0.1D, 1D);
            setChanged();
        }

        int comparator = getComparatorPower();
        if (comparator != lastComparator) {
            for (BlockPos port : ports) level.updateNeighbourForOutputSignal(port, block);
            lastComparator = comparator;
        }
        long power = getPower();
        if (!historyInitialized) {
            java.util.Arrays.fill(history, power);
            historyInitialized = true;
        }
        delta = power - history[historyIndex];
        history[historyIndex] = power;
        historyIndex = (historyIndex + 1) % history.length;
        networkPackNT(64);
    }

    private boolean hasSCLoaded() {
        return storage.getStackInSlot(0).getItem() instanceof com.hbm.items.machine.ItemSelfcharger;
    }

    public int getComparatorPower() {
        long max = getMaxPower();
        return max <= 0 ? 0 : (int) Math.round(15D * ((double) getPower() / max));
    }

    private void pickNewSCTarget() {
        damageTimer = 0;
        damageTarget = 1200 + level.random.nextInt(2400);
        setChanged();
    }

    private void dischargeSC() {
        pickNewSCTarget();
        var facing = getBlockState().getValue(BlockDummyable.FACING);
        var right = facing.getCounterClockWise();
        var origin = net.minecraft.world.phys.Vec3.atCenterOf(worldPosition)
                .add(-facing.getStepX() * 0.5 + right.getStepX() * 0.5, 0.5,
                        -facing.getStepZ() * 0.5 + right.getStepZ() * 0.5);
        var targets = level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                new net.minecraft.world.phys.AABB(origin, origin).inflate(15), entity -> entity.isAlive());
        java.util.Collections.shuffle(targets);
        for (var target : targets) {
            var destination = target.position().add(0, target.getBbHeight() / 2D, 0);
            var offset = destination.subtract(origin);
            if (offset.lengthSqr() > 225D || offset.lengthSqr() < 0.0001D) continue;
            var direction = offset.normalize();
            double dominant = Math.max(Math.abs(direction.x), Math.max(Math.abs(direction.y), Math.abs(direction.z)));
            var start = origin.add(direction.scale(1.125D / dominant));
            var actual = destination.subtract(start);
            if (actual.dot(direction) <= 0) continue;
            var beam = new com.hbm.entity.projectile.EntityBulletBeamBase(com.hbm.entity.ModEntities.BULLET_BEAM.get(),
                    level, null, com.hbm.items.weapon.sedna.factory.BulletConfigRegistry.battery_socket_discharge, 50F);
            beam.setPos(start.x, start.y, start.z);
            beam.setRotationsFromVector(actual);
            beam.performHitscanExternal(actual.length());
            level.addFreshEntity(beam);
        }
        explodeDischarge(level, origin.add(level.random.nextGaussian() * 0.5,
                level.random.nextGaussian() * 0.5, level.random.nextGaussian() * 0.5));
    }

    public static void explodeDischarge(net.minecraft.world.level.Level level, net.minecraft.world.phys.Vec3 pos) {
        if (level.isClientSide) return;
        var explosion = new com.hbm.explosion.vanillant.ExplosionVNT(level, pos.x, pos.y, pos.z, 5F);
        explosion.setEntityProcessor(new com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth(1, 20)
                .setDamageClass(com.hbm.items.weapon.sedna.BulletConfig.DamageClass.ELECTRIC));
        explosion.setPlayerProcessor(new com.hbm.explosion.vanillant.standard.PlayerProcessorStandard());
        explosion.setSFX(new com.hbm.explosion.vanillant.standard.ExplosionEffectStandard());
        explosion.explode();
        level.playSound(null, pos.x, pos.y, pos.z, com.hbm.sound.ModSounds.ENTITY_UFOBLAST.get(),
                net.minecraft.sounds.SoundSource.BLOCKS, 5F, 0.9F + level.random.nextFloat() * 0.2F);
    }

    @Override public long getPower() { return hasSCLoaded() ? (long) (storage.getPower() * scPowerMult) : storage.getPower(); }
    @Override public long getMaxPower() { return storage.getMaxPower(); }
    @Override public void setPower(long power) { storage.setPower(power); }
    @Override public long getProviderSpeed() { return storage.getProviderSpeed(mode); }
    @Override public long getReceiverSpeed() { return storage.getReceiverSpeed(mode); }
    @Override public ConnectionPriority getPriority() { return priority; }

    @Override public long transferPower(long offered) {
        if (offered <= 0) return offered;
        long accepted = Math.min(offered, Math.min(getReceiverSpeed(), getMaxPower() - getPower()));
        if (accepted > 0) setPower(getPower() + accepted);
        return offered - Math.max(0, accepted);
    }

    @Override
    public void setRemoved() {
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
    @Override public void reviveCaps() { super.reviveCaps(); inventoryCap = LazyOptional.of(() -> automation); }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", storage.serializeNBT());
        tag.putInt("redLow", redLow);
        tag.putInt("redHigh", redHigh);
        tag.putInt("priority", priority.ordinal());
        tag.putInt("damageTimer", damageTimer);
        tag.putInt("damageTarget", damageTarget);
        tag.putDouble("scPowerMult", scPowerMult);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("items")) storage.deserializeNBT(tag.getCompound("items"));
        redLow = Math.max(0, Math.min(3, tag.getInt("redLow")));
        redHigh = tag.contains("redHigh") ? Math.max(0, Math.min(3, tag.getInt("redHigh"))) : BatterySocketStorage.OUTPUT;
        priority = ConnectionPriority.values()[Math.max(1, Math.min(3, tag.getInt("priority")))];
        damageTimer = tag.getInt("damageTimer");
        damageTarget = tag.getInt("damageTarget");
        scPowerMult = tag.contains("scPowerMult") ? net.minecraft.util.Mth.clamp(tag.getDouble("scPowerMult"), 0.1D, 1D) : 1D;
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeByte(redLow).writeByte(redHigh).writeByte(priority.ordinal());
        buf.writeLong(delta).writeLong(getPower()).writeLong(getMaxPower());
        new FriendlyByteBuf(buf).writeItem(storage.getStackInSlot(0));
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        redLow = buf.readUnsignedByte();
        redHigh = buf.readUnsignedByte();
        priority = ConnectionPriority.values()[Math.max(1, Math.min(3, buf.readUnsignedByte()))];
        delta = buf.readLong();
        syncPower = buf.readLong();
        syncMaxPower = buf.readLong();
        syncStack = new FriendlyByteBuf(buf).readItem();
    }
    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.hbm.machine_battery_socket");
    }

    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,
            net.minecraft.world.entity.player.Inventory inventory, Player player) {
        return new com.hbm.inventory.container.ContainerBatterySocket(id, inventory, this);
    }
    @Override public String[] getFunctionInfo() {
        return new String[] { PREFIX_VALUE + "fill", PREFIX_VALUE + "maxfill",
                PREFIX_VALUE + "fillpercent", PREFIX_VALUE + "delta",
                PREFIX_FUNCTION + "setmode" + NAME_SEPARATOR + "mode (0-3)",
                PREFIX_FUNCTION + "setmode" + NAME_SEPARATOR + "mode" + PARAM_SEPARATOR + "fallback (0-3)",
                PREFIX_FUNCTION + "setredmode" + NAME_SEPARATOR + "mode (0-3)",
                PREFIX_FUNCTION + "setredmode" + NAME_SEPARATOR + "mode" + PARAM_SEPARATOR + "fallback (0-3)",
                PREFIX_FUNCTION + "setpriority" + NAME_SEPARATOR + "priority (0-2)" };
    }

    @Override public String provideRORValue(String name) {
        if ((PREFIX_VALUE + "fill").equals(name)) return Long.toString(getPower());
        if ((PREFIX_VALUE + "maxfill").equals(name)) return Long.toString(getMaxPower());
        if ((PREFIX_VALUE + "fillpercent").equals(name)) return Long.toString(getMaxPower() <= 0 ? 0 : (long) (100D * getPower() / getMaxPower()));
        if ((PREFIX_VALUE + "delta").equals(name)) return Long.toString(delta);
        return null;
    }

    @Override public String runRORFunction(String name, String[] params) {
        if (params.length == 0) return null;
        if ((PREFIX_FUNCTION + "setmode").equals(name)) {
            int next = com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(params[0], 0, 3);
            redLow = next == redLow && params.length > 1
                    ? com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(params[1], 0, 3) : next;
        } else if ((PREFIX_FUNCTION + "setredmode").equals(name)) {
            int next = com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(params[0], 0, 3);
            redHigh = next == redHigh && params.length > 1
                    ? com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(params[1], 0, 3) : next;
        } else if ((PREFIX_FUNCTION + "setpriority").equals(name)) {
            priority = ConnectionPriority.values()[1 + com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(params[0], 0, 2)];
        } else return null;
        setChanged();
        return null;
    }
}
