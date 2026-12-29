package com.hbm.api.pneumatic;

import com.hbm.uninos.NodeNet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.WorldlyContainer;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Сетевой граф и выбор доступного получателя пневматики. */
public final class PneumaticNetwork extends NodeNet<PneumaticNode, PneumaticNode, PneumaticNode> {
    public enum ReceiveOrder { ROUND_ROBIN, RANDOM }
    private static final long RECEIVER_TIMEOUT = 20;
    private static final int MAX_ATTEMPTS = 5;

    public record Endpoint(PneumaticNode node, ServerLevel level, BlockPos inventoryPos,
                           BlockPos tubePos, Direction side, Predicate<ItemStack> filter, int itemCap) {
        IItemHandler inventory() {
            if (!level.hasChunkAt(inventoryPos) || !level.hasChunkAt(tubePos)) return null;
            BlockEntity tile = level.getBlockEntity(inventoryPos);
            if (tile == null || tile.isRemoved()) return null;
            var capability = tile.getCapability(ForgeCapabilities.ITEM_HANDLER, side).resolve();
            if (capability.isPresent()) return capability.get();
            if (tile instanceof WorldlyContainer sided) return new SidedInvWrapper(sided, side);
            if (tile instanceof Container container) return new InvWrapper(container);
            return null;
        }
    }

    private record Registration(Endpoint endpoint, long tick) {}
    private final Map<PneumaticNode, Registration> endpoints = new LinkedHashMap<>();
    private final Map<PneumaticNode, ISlotMonitorProvider> storageProviders = new LinkedHashMap<>();

    public void registerStorage(ISlotMonitorProvider provider) {
        PneumaticNode node = provider.getPneumaticNode();
        if (validStorage(provider)) storageProviders.put(node, provider);
    }

    public void unregisterStorage(ISlotMonitorProvider provider) {
        storageProviders.values().removeIf(value -> value == provider);
    }

    private boolean validStorage(ISlotMonitorProvider provider) {
        PneumaticNode node = provider.getPneumaticNode();
        return isValid() && node != null && !node.isExpired() && node.getNet() == this
                && getLinks().contains(node) && node.containsPos(provider.getStoragePos());
    }

    public boolean hasStorage(ISlotMonitorProvider provider) {
        return validStorage(provider) && storageProviders.get(provider.getPneumaticNode()) == provider;
    }

    public List<ISlotMonitorProvider> storages() {
        storageProviders.values().removeIf(provider -> !validStorage(provider));
        return List.copyOf(storageProviders.values());
    }

    public void registerReceiver(Endpoint endpoint) {
        if (belongs(endpoint) && endpoint.inventory() != null) {
            endpoints.put(endpoint.node(), new Registration(endpoint, endpoint.level().getGameTime()));
        }
    }

    private boolean belongs(Endpoint endpoint) {
        return endpoint != null && isValid() && endpoint.node() != null
                && !endpoint.node().isExpired() && endpoint.node().getNet() == this
                && getLinks().contains(endpoint.node()) && endpoint.node().containsPos(endpoint.tubePos());
    }

    private void prune() {
        endpoints.values().removeIf(registration -> {
            Endpoint endpoint = registration.endpoint();
            return !belongs(endpoint) || endpoint.inventory() == null
                    || endpoint.level().getGameTime() - registration.tick() > RECEIVER_TIMEOUT;
        });
    }

    @Override public void tick() {
        cleanup();
        prune();
        storageProviders.values().removeIf(provider -> !validStorage(provider));
    }

    @Override public void destroy() {
        endpoints.clear();
        storageProviders.clear();
        super.destroy();
    }

    @Override public void invalidate() {
        endpoints.clear();
        storageProviders.clear();
        super.invalidate();
    }

    public boolean canReach(PneumaticNode source, PneumaticNode destination,
                            BlockPos sourcePos, BlockPos destinationPos, int pressure) {
        return isValid() && source != destination
                && source != null && destination != null
                && !source.isExpired() && !destination.isExpired()
                && source.getNet() == this && destination.getNet() == this
                && getLinks().contains(source) && getLinks().contains(destination)
                && source.containsPos(sourcePos) && destination.containsPos(destinationPos)
                && PneumaticTransport.withinRange(sourcePos, destinationPos, pressure);
    }

    /** Вызывается оконечной трубой после проверки наличия воздуха; расход только при результате > 0. */
    public int send(Endpoint source, int pressure, PneumaticInventoryTransfer.SendOrder sendOrder,
                    ReceiveOrder receiveOrder, int nextReceiver) {
        if (!belongs(source) || PneumaticTransport.range(pressure) == 0) return 0;
        IItemHandler inventory = source.inventory();
        if (inventory == null) return 0;
        prune();
        List<Endpoint> candidates = new ArrayList<>();
        for (Registration registration : endpoints.values()) {
            Endpoint target = registration.endpoint();
            if (source.node() == target.node() || source.level() != target.level()
                    || source.inventoryPos().equals(target.inventoryPos())
                    || !PneumaticTransport.withinRange(source.inventoryPos(), target.inventoryPos(), pressure)) continue;
            candidates.add(target);
        }
        if (receiveOrder == ReceiveOrder.RANDOM) Collections.shuffle(candidates);
        else candidates.sort(Comparator.comparingDouble((Endpoint e) -> e.inventoryPos().distSqr(source.tubePos()))
                .thenComparingLong(e -> e.tubePos().asLong()));
        for (int attempt = 0; attempt < Math.min(MAX_ATTEMPTS, candidates.size()); attempt++) {
            int index = receiveOrder == ReceiveOrder.RANDOM ? attempt
                    : (int) Math.floorMod((long) nextReceiver + attempt, candidates.size());
            Endpoint target = candidates.get(index);
            IItemHandler destination = target.inventory();
            if (!belongs(target) || destination == null) continue;
            int moved = PneumaticInventoryTransfer.move(inventory, source.filter(),
                    destination, target.filter(), sendOrder, target.itemCap(),
                    leftover -> Block.popResource(source.level(), source.inventoryPos(), leftover));
            if (moved > 0) return moved;
        }
        return 0;
    }
}
