package com.hbm.api.pneumatic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Индекс доступных слотов одного терминала/экспортёра; выполняется на серверном потоке.
 * В отличие от числового хеша 1.7.10 ключ сравнивает сами предметы и NBT.
 */
public final class StackCache {
    private final PneumaticNode node;
    private final BlockPos position;
    private final Map<Key, LinkedHashSet<SlotMonitor>> slots = new LinkedHashMap<>();
    private boolean expired;

    private static final class Key {
        private final ItemStack stack;
        Key(ItemStack stack) {
            this.stack = stack.copy();
            if (!this.stack.isEmpty()) this.stack.setCount(1);
        }
        @Override public boolean equals(Object other) {
            return other instanceof Key key && (stack.isEmpty() && key.stack.isEmpty()
                    || ItemStack.isSameItemSameTags(stack, key.stack));
        }
        @Override public int hashCode() {
            return stack.isEmpty() ? 0 : Objects.hash(stack.getItem(), stack.getTag());
        }
    }

    public record CacheSlot(ItemStack displayStack, long amount) {
        public CacheSlot { displayStack = displayStack.copy(); }
        @Override public ItemStack displayStack() { return displayStack.copy(); }
    }

    public StackCache(PneumaticNode node, BlockPos position) {
        this.node = Objects.requireNonNull(node);
        this.position = position.immutable();
    }

    public BlockPos position() { return position; }
    public PneumaticNode node() { return node; }
    public boolean hasExpired() { return expired; }

    private PneumaticNetwork network() {
        return !expired && !node.isExpired() && node.hasValidNet()
                && node.containsPos(position) ? node.getNet() : null;
    }

    private boolean available(ISlotMonitorProvider provider) {
        PneumaticNetwork net = network();
        return net != null && net.hasStorage(provider) && provider.isAvailableToCache(this);
    }

    /** Пересобираем индекс при запросе, а не рассылаем изменения всем терминалам каждый тик.
     * Это также исключает старые ссылки после разделения/слияния сети.
     */
    public void refresh() {
        slots.clear();
        PneumaticNetwork net = network();
        if (net == null) return;
        for (ISlotMonitorProvider provider : net.storages()) {
            if (!available(provider)) continue;
            for (SlotMonitor monitor : provider.getMonitors()) {
                if (monitor.parent() != provider) continue;
                monitor.checkUpdate();
                slots.computeIfAbsent(new Key(monitor.type()), ignored -> new LinkedHashSet<>()).add(monitor);
            }
        }
    }

    public List<CacheSlot> snapshot() {
        refresh();
        List<CacheSlot> result = new ArrayList<>();
        for (var entry : slots.entrySet()) {
            if (entry.getKey().stack.isEmpty()) continue;
            long total = 0;
            for (SlotMonitor monitor : entry.getValue()) {
                long n = monitor.amount();
                total = Long.MAX_VALUE - total < n ? Long.MAX_VALUE : total + n;
            }
            if (total > 0) result.add(new CacheSlot(entry.getKey().stack, total));
        }
        return List.copyOf(result);
    }

    private List<SlotMonitor> matching(ItemStack type) {
        var set = slots.get(new Key(type));
        return set == null ? List.of() : List.copyOf(set);
    }

    /** Возвращает реально изъятое количество; проверяет тип и доступность перед каждой операцией. */
    public long consumeItemsAndReturnQuantity(ItemStack type, long amount) {
        if (type.isEmpty() || amount <= 0) return 0;
        refresh();
        long left = amount;
        for (SlotMonitor monitor : matching(type)) {
            var parent = monitor.parent();
            if (!available(parent) || !ItemStack.isSameItemSameTags(type, parent.getSlotAt(monitor.index()))) continue;
            left = remainder(parent.useUpItem(monitor.index(), left), left);
            if (left == 0) break;
        }
        refresh();
        return amount - left;
    }

    /** Возвращает остаток: сначала заполнение существующих типов, потом свободные слоты. */
    public long addItemsAndReturnQuantity(ItemStack type, long amount) {
        if (type.isEmpty() || amount <= 0) return Math.max(0, amount);
        refresh();
        long left = amount;
        for (SlotMonitor monitor : matching(type)) {
            var parent = monitor.parent();
            if (!available(parent) || !ItemStack.isSameItemSameTags(type, parent.getSlotAt(monitor.index()))) continue;
            left = remainder(parent.addItem(monitor.index(), left), left);
            if (left == 0) break;
        }
        if (left > 0) for (SlotMonitor monitor : matching(ItemStack.EMPTY)) {
            var parent = monitor.parent();
            if (!available(parent) || !parent.allowTypeSetting() || !parent.getSlotAt(monitor.index()).isEmpty()) continue;
            ItemStack sample = type.copy();
            sample.setCount(1);
            left = remainder(parent.setupType(monitor.index(), sample, left), left);
            if (left == 0) break;
        }
        refresh();
        return left;
    }

    private static long remainder(long value, long requested) {
        if (value < 0 || value > requested) throw new IllegalStateException("Invalid pneumatic storage remainder");
        return value;
    }

    public void dissolveCache() {
        expired = true;
        slots.clear();
    }
}
