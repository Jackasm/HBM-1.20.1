package com.hbm.tileentity.machine.fusion;

import com.hbm.saveddata.satellites.SatelliteRayScan;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.machine.albion.TileEntityCooledBase;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.uninos.NodeNet;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.*;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Серверная основа тора; исполнение рецептов подключается отдельным модулем. */
public class TileEntityFusionTorus extends TileEntityCooledBase implements IKlystronReceiver {
    public static final long MAX_POWER = 10_000_000L;
    public final FluidTankHBM[] tanks = new FluidTankHBM[4];
    public final boolean[] connections = new boolean[4];
    public long klystronEnergy;
    public long plasmaEnergy;
    public float plasmaRed=1F, plasmaGreen=1F, plasmaBlue=1F;
    public double fuelConsumption;
    public boolean didProcess;
    public float magnet, prevMagnet, magnetSpeed;
    public final com.hbm.module.machine.ModuleMachineFusion fusionModule = new com.hbm.module.machine.ModuleMachineFusion();
    private long pendingIgnition;
    private final FusionLoopSound loopSound = new FusionLoopSound();
    private final Map<Direction, GenNode<KlystronNetwork>> ignitionNodes = new EnumMap<>(Direction.class);
    private final Map<Direction, GenNode<PlasmaNetwork>> plasmaNodes = new EnumMap<>(Direction.class);

    private final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && stack.getItem() instanceof com.hbm.api.energy.IBatteryItem
                    || slot == 1 && stack.getItem() instanceof com.hbm.items.machine.ItemBlueprints;
        }
    };

    public TileEntityFusionTorus(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (int i = 0; i < tanks.length; i++) tanks[i] = new FluidTankHBM(Fluids.NONE.get(), 4000);
    }

    @Override public ItemStackHandler getInventory() { return inventory; }
    @Override public long getMaxPower() { return MAX_POWER; }
    // Не открываем меню ускорителя частиц, унаследованное от общей базы.
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new com.hbm.inventory.container.ContainerFusionTorus(id, inventory, this);
    }

    @Override public boolean isUsableByPlayer(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5) <= 1024D;
    }

    @Override public void receiveKlystronPower(long amount) {
        if (level == null || level.isClientSide || amount <= 0 || !isLoaded() || isRemoved()) return;
        pendingIgnition += Math.min(amount, Long.MAX_VALUE - pendingIgnition);
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            float cap = 30F * Math.max(0F, Math.min(1F, 2F * power / MAX_POWER));
            magnetSpeed = Math.max(0F, Math.min(cap, magnetSpeed + (didProcess ? .25F : -.25F)));
            prevMagnet = magnet;
            magnet += magnetSpeed;
            if (magnet >= 360F) { magnet -= 360F; prevMagnet -= 360F; }
            loopSound.tick(this, com.hbm.sound.ModSounds.FUSION_REACTOR_LOOP.get(), magnetSpeed / 30F, 1F, 2.5F, 30F, 50F);
            return;
        }
        if (!isLoaded() || isRemoved()) return;
        updateNetworks();
        updateFuelNetworks();
        checkTilt(TiltType.CONFIG, true);
        tickCooling();
        setPower(Library.chargeTEFromItems(inventory, 0, power, MAX_POWER));
        Set<IFusionPowerReceiver> receivers = updateFusionNodes();
        klystronEnergy = pendingIgnition;
        pendingIgnition = 0;
        plasmaEnergy = 0;
        fuelConsumption = 0;
        didProcess = false;
        if (!tilted && isCool()) processReaction(receivers);
        networkPackNT(150);
    }

    /** Модуль рецептов проверяет все входы и выходы перед расходом ресурсов. */
    protected void processReaction(Set<IFusionPowerReceiver> receivers) {
        double collectors = receivers.stream().filter(r -> r instanceof IFusionCollector).count();
        double factor = fusionModule.tick(this, collectors * 0.5D);
        var recipe = fusionModule.recipe();
        if (factor <= 0 || recipe == null) return;
        didProcess = true;
        if (level != null && level.getGameTime() % 20 == 15) {
            SatelliteRayScan.reportEmission(level, worldPosition, SatelliteRayScan.Emission.HIGH_ENERGY_PARTICLES, 200);
        }
        fuelConsumption = factor;
        plasmaEnergy = (long) Math.ceil(recipe.outputTemp * factor);
        plasmaRed=recipe.r; plasmaGreen=recipe.g; plasmaBlue=recipe.b;
        emitPlasma(receivers, recipe.neutronFlux * factor, recipe.r, recipe.g, recipe.b);
    }

    public boolean selectRecipe(String id) {
        return level != null && !level.isClientSide && fusionModule.select(this, id);
    }

    protected void emitPlasma(Set<IFusionPowerReceiver> receivers, double neutronFlux, float r, float g, float b) {
        if (plasmaEnergy <= 0) return;
        int count = (int) receivers.stream().filter(IFusionPowerReceiver::receivesFusionPower).count();
        double share = FusionPowerMath.receiverShare(Math.min(count, 4));
        for (IFusionPowerReceiver receiver : receivers) {
            if (!NodeNet.isInvalid(receiver)) {
                receiver.receiveFusionPower((long) Math.ceil(plasmaEnergy * share), neutronFlux, r, g, b);
            }
        }
    }

    private Set<IFusionPowerReceiver> updateFusionNodes() {
        Set<IFusionPowerReceiver> receivers = new LinkedHashSet<>();
        int index = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            GenNode<KlystronNetwork> ignition = ensureNode(ignitionNodes, side, KlystronNetworkProvider.INSTANCE);
            GenNode<PlasmaNetwork> plasma = ensureNode(plasmaNodes, side, PlasmaNetworkProvider.INSTANCE);
            boolean connected = false;
            if (ignition != null && ignition.hasValidNet()) {
                ignition.getNet().addReceiver(this);
                connected = ignition.getNet().getProviders().keySet().stream().anyMatch(p -> !NodeNet.isInvalid(p));
            }
            if (plasma != null && plasma.hasValidNet()) {
                plasma.getNet().addProvider(this);
                var active = plasma.getNet().activeReceivers();
                receivers.addAll(active);
                connected |= !active.isEmpty();
            }
            connections[index++] = connected;
        }
        return receivers;
    }

    private <N extends NodeNet> GenNode<N> ensureNode(Map<Direction, GenNode<N>> nodes,
                                                        Direction side, INetworkProvider<N> provider) {
        BlockPos port = worldPosition.above(2).relative(side, 7);
        GenNode<N> node = nodes.get(side);
        if (!level.hasChunkAt(port)) {
            if (node != null && !node.isExpired()) UniNodespace.destroyNode(level, node);
            nodes.remove(side);
            return null;
        }
        if (node != null && !node.isExpired()) return node;
        nodes.remove(side);
        if (UniNodespace.getNode(level, port, provider) != null) return null;
        node = new GenNode<>(provider, port);
        node.addConnection(port.relative(side), side);
        UniNodespace.createNode(level, node);
        nodes.put(side, node);
        return node;
    }

    private void removeFusionNodes() {
        if (level != null && !level.isClientSide) {
            ignitionNodes.values().stream().filter(node -> !node.isExpired()).forEach(node -> UniNodespace.destroyNode(level, node));
            plasmaNodes.values().stream().filter(node -> !node.isExpired()).forEach(node -> UniNodespace.destroyNode(level, node));
        }
        ignitionNodes.clear();
        plasmaNodes.clear();
        pendingIgnition = 0;
    }

    @Override public void onChunkUnloaded() { loopSound.stop(); removeFusionNodes(); super.onChunkUnloaded(); }
    @Override public void setRemoved() { loopSound.stop(); removeFusionNodes(); super.setRemoved(); }

    private void updateFuelNetworks() {
        for (Library.PosDir port : getPortConnections()) {
            if (!level.hasChunkAt(port.pos())) continue;
            for (int i = 0; i < 3; i++) {
                if (tanks[i].getTankType() != Fluids.NONE.get()) trySubscribe(tanks[i].getTankType(), level, port.pos(), port.dir());
            }
            if (tanks[3].getFill() > 0) tryProvide(tanks[3], level, port.pos(), port.dir());
        }
    }

    @Override public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[]{coolantTanks[0], tanks[0], tanks[1], tanks[2]};
    }
    @Override public FluidTankHBM[] getSendingTanks() {
        return new FluidTankHBM[]{coolantTanks[1], tanks[3]};
    }
    @Override public FluidTankHBM[] getAllTanks() {
        return new FluidTankHBM[]{coolantTanks[0], coolantTanks[1], tanks[0], tanks[1], tanks[2], tanks[3]};
    }
    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) {
        if (type == Fluids.NONE.get()) return false;
        for (FluidTankHBM tank : getAllTanks()) if (tank.getTankType() == type) return true;
        return false;
    }
    @Override public long getDemand(FluidTypeHBM type, int pressure) {
        if (type == Fluids.NONE.get()) return 0;
        long demand = 0;
        for (FluidTankHBM tank : getReceivingTanks())
            if (tank.getTankType() == type && tank.getPressure() == pressure)
                demand += Math.max(0, tank.getMaxFill() - tank.getFill());
        return demand;
    }
    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0 || type == Fluids.NONE.get()) return amount;
        long remaining = amount;
        for (FluidTankHBM tank : getReceivingTanks()) {
            if (tank.getTankType() != type || tank.getPressure() != pressure) continue;
            int accepted = (int) Math.min(remaining, Math.max(0, tank.getMaxFill() - tank.getFill()));
            tank.setFill(tank.getFill() + accepted);
            remaining -= accepted;
            if (remaining == 0) break;
        }
        if (remaining != amount) setChanged();
        return remaining;
    }
    @Override public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0) return;
        super.useUpFluid(type, pressure, amount);
        setChanged();
    }

    @Override public int getFloorCount() { return 36; }
    @Override public BlockPos getFloorPosFromIndex(int index) {
        return worldPosition.offset(-5 + index / 6 * 2, -1, -5 + index % 6 * 2);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        fusionModule.save(tag);
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(tag, "ft" + i);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        fusionModule.load(tag);
        CompoundTag inv = tag.getCompound("inventory").copy();
        inv.putInt("Size", 3);
        inventory.deserializeNBT(inv);
        for (int i = 0; i < tanks.length; i++) {
            if (tag.contains("ft" + i + "_type")) tanks[i].readFromNBT(tag, "ft" + i);
        }
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        fusionModule.serialize(buf);
        buf.writeBoolean(didProcess);
        buf.writeLong(klystronEnergy);
        buf.writeLong(plasmaEnergy);
        buf.writeFloat(plasmaRed); buf.writeFloat(plasmaGreen); buf.writeFloat(plasmaBlue);
        buf.writeDouble(fuelConsumption);
        for (FluidTankHBM tank : tanks) tank.serialize(buf);
        for (boolean connected : connections) buf.writeBoolean(connected);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        fusionModule.deserialize(buf);
        didProcess = buf.readBoolean();
        klystronEnergy = buf.readLong();
        plasmaEnergy = buf.readLong();
        plasmaRed=buf.readFloat(); plasmaGreen=buf.readFloat(); plasmaBlue=buf.readFloat();
        fuelConsumption = buf.readDouble();
        for (FluidTankHBM tank : tanks) tank.deserialize(buf);
        for (int i = 0; i < connections.length; i++) connections[i] = buf.readBoolean();
    }
}
