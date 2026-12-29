package com.hbm.uninos;

import com.hbm.api.tile.ILoadedTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Abstract network class for all UNINOS networks (energy, fluid, etc.)
 * @param <R> Receiver type
 * @param <P> Provider type
 * @param <L> Node (link) type
 */
public abstract class NodeNet<R, P, L extends GenNode> {

    private static final int PARTICIPANT_TIMEOUT_TICKS = 60;

    /** Global random for distribution */
    public static final Random RANDOM = new Random();

    private boolean valid = true;
    private final Set<L> links = ConcurrentHashMap.newKeySet();

    private final Map<R, Long> receivers = new ConcurrentHashMap<>();
    private final Map<P, Long> providers = new ConcurrentHashMap<>();

    public NodeNet() {
        UniNodespace.registerNet(this);
    }

    // ------------------------------------------------------------------------
    // Receiver handling
    // ------------------------------------------------------------------------

    public boolean isReceiver(R receiver) {
        return receivers.containsKey(receiver);
    }

    public void addReceiver(R receiver) {
        receivers.put(receiver, UniNodespace.currentTick());
    }

    public void removeReceiver(R receiver) {
        receivers.remove(receiver);
    }

    public Map<R, Long> getReceivers() {
        return Collections.unmodifiableMap(receivers);
    }

    // ------------------------------------------------------------------------
    // Provider handling
    // ------------------------------------------------------------------------

    public boolean isProvider(P provider) {
        return providers.containsKey(provider);
    }

    public void addProvider(P provider) {
        providers.put(provider, UniNodespace.currentTick());
    }

    public void removeProvider(P provider) {
        providers.remove(provider);
    }

    public Map<P, Long> getProviders() {
        return Collections.unmodifiableMap(providers);
    }

    // ------------------------------------------------------------------------
    // Link handling
    // ------------------------------------------------------------------------

    public Set<L> getLinks() {
        return Collections.unmodifiableSet(links);
    }

    /**
     * Adds a link to this network, removing it from its current network first
     */
    public NodeNet<R, P, L> joinLink(L link) {
        if (link.getNet() != null && link.getNet() != this) {
            link.getNet().leaveLink(link);
        }
        return forceJoinLink(link);
    }

    /**
     * Adds a link without removing from previous network (internal use)
     */
    public NodeNet<R, P, L> forceJoinLink(L link) {
        links.add(link);
        link.setNet(this);
        return this;
    }

    /**
     * Removes a link from this network
     */
    public void leaveLink(L link) {
        if (links.remove(link)) {
            link.setNet(null);
        }
    }

    /**
     * Merges another network into this one
     */
    public void merge(NodeNet<R, P, L> other) {
        if (other == this) return;

        // Transfer all links
        List<L> otherLinks = new ArrayList<>(other.links);
        for (L link : otherLinks) {
            forceJoinLink(link);
        }
        other.links.clear();

        // Transfer all receivers and providers
        other.receivers.forEach((receiver, tick) -> receivers.merge(receiver, tick, Math::max));
        other.providers.forEach((provider, tick) -> providers.merge(provider, tick, Math::max));

        other.destroy();
    }

    // ------------------------------------------------------------------------
    // Network lifecycle
    // ------------------------------------------------------------------------

    public boolean isValid() {
        return valid;
    }

    public void invalidate() {
        this.valid = false;
        UniNodespace.unregisterNet(this);
    }

    /**
     * Clean up dead links and outdated entries
     */
    protected void cleanup() {
        links.removeIf(NodeNet::isInvalid);
        receivers.keySet().removeIf(NodeNet::isInvalid);
        providers.keySet().removeIf(NodeNet::isInvalid);
    }

    /**
     * Сбрасывает счётчики трафика сети. Вызывается каждый тик до {@link #tick()};
     * сети переопределяют под свои счётчики — без этого гейджи показывают
     * накопленное значение и растут квадратично.
     */
    public void resetTrackers() {
    }

    /**
     * Called every tick to update network state
     */
    public abstract void tick();

    /**
     * Destroys this network completely
     */
    public void destroy() {
        invalidate();

        // Disconnect all links
        List<L> linksCopy = new ArrayList<>(links);
        for (L link : linksCopy) {
            if (link.getNet() == this) {
                link.setNet(null);
            }
        }
        links.clear();

        // Clear all connections
        receivers.clear();
        providers.clear();
    }

    // ------------------------------------------------------------------------
    // Utility methods
    // ------------------------------------------------------------------------

    /**
     * Checks if a network participant is still valid
     */
    public static boolean isInvalid(Object obj) {
        if (obj == null) return true;
        if (obj instanceof ILoadedTile loaded && !loaded.isLoaded()) return true;
        if (obj instanceof BlockEntity be && be.isRemoved()) return true;
        return false;
    }

    /**
     * Checks if a block position is still loaded
     */
    public static boolean isLoaded(BlockPos pos, BlockEntity be) {
        return be != null && !be.isRemoved() && be.getLevel() != null && be.getLevel().isLoaded(pos);
    }

    protected void cleanupExpiredParticipants() {
        cleanup();
        long oldest = UniNodespace.currentTick() - PARTICIPANT_TIMEOUT_TICKS;
        receivers.values().removeIf(tick -> tick < oldest);
        providers.values().removeIf(tick -> tick < oldest);
    }

    protected static long addCapacity(long total, long amount) {
        return total + Math.min(Long.MAX_VALUE - total, amount);
    }

    protected static long share(long budget, long capacity, long totalCapacity) {
        if (totalCapacity <= budget || capacity >= totalCapacity) return Math.min(budget, capacity);
        if (budget <= Long.MAX_VALUE / capacity) return budget * capacity / totalCapacity;
        return BigInteger.valueOf(budget).multiply(BigInteger.valueOf(capacity))
                .divide(BigInteger.valueOf(totalCapacity)).longValueExact();
    }
}
