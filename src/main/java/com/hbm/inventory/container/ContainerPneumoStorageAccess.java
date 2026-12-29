package com.hbm.inventory.container;

import com.hbm.api.pneumatic.StackCache;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class ContainerPneumoStorageAccess extends AbstractContainerMenu {
    public static final int GRID_SIZE = 48;
    private final TileEntityPneumoStorageAccess access;
    private final Player player;
    private final SimpleContainer samples = new SimpleContainer(GRID_SIZE);
    private final long[] quantities = new long[GRID_SIZE];
    // Смещение в строках, как в оригинале: видимая область — шесть строк по восемь типов.
    private int page, pages = 1, sort;
    private String search = "";
    private java.util.List<StackCache.CacheSlot> catalog = java.util.List.of();
    private final java.util.List<StackCache.CacheSlot> incoming = new ArrayList<>();
    private boolean detailedSearch;
    private boolean catalogSent;
    private long nextRefresh;

    public ContainerPneumoStorageAccess(int id, Inventory inv, TileEntityPneumoStorageAccess access) {
        super(ModContainers.PNEUMATIC_ACCESS.get(), id);
        this.access = access;
        this.player = inv.player;
        for (int i = 0; i < GRID_SIZE; i++) {
            addSlot(new Slot(samples, i, 42 + i % 8 * 18, 17 + i / 8 * 18) {
                @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
                @Override public boolean mayPickup(@NotNull Player player) { return false; }
            });
        }
        for (int i = 0; i < 27; i++) addSlot(new Slot(inv, i + 9, 42 + i % 9 * 18, 169 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(inv, i, 42 + i * 18, 227));

    }

    public TileEntityPneumoStorageAccess getAccess() { return access; }
    public long quantity(int slot) { return quantities[slot]; }
    public int page() { return page; }
    public int pages() { return pages; }
    @Override public boolean stillValid(@NotNull Player player) { return access.isUsableByPlayer(player); }

    private static String key(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private void refresh() {
        if (!(player instanceof net.minecraft.server.level.ServerPlayer server)) return;
        var fresh = access.snapshot(player);
        boolean changed = !catalogSent || fresh.size() != catalog.size();
        if (!changed) for (int i = 0; i < fresh.size(); i++) {
            var a = fresh.get(i); var b = catalog.get(i);
            if (a.amount() != b.amount() || !ItemStack.isSameItemSameTags(a.displayStack(), b.displayStack())) {
                changed = true; break;
            }
        }
        if (changed) {
            catalog = java.util.List.copyOf(fresh);
            catalogSent = true;
            int size = catalog.size();
            for (int i = 0; i < Math.max(1, size); i += 16) {
                int end = Math.min(size, i + 16);
                com.hbm.network.PacketHandler.sendToPlayer(
                    new com.hbm.network.client.PneumaticCatalogPacket(containerId, i == 0, end == size, catalog.subList(i, end)), server);
            }
        }
        nextRefresh = player.level().getGameTime() + 10;
    }

    /** Клиент получает только снимок; реальными предметами распоряжается сервер. */
    public void acceptCatalog(boolean first, boolean last, java.util.List<StackCache.CacheSlot> batch) {
        if (!player.level().isClientSide) return;
        if (first) incoming.clear();
        incoming.addAll(batch);
        if (last) {
            catalog = java.util.List.copyOf(incoming);
            incoming.clear();
            rebuildClient();
        }
    }

    public void configureClient(String query, int order, boolean detailed) {
        if (!player.level().isClientSide) return;
        search = query.toLowerCase(Locale.ROOT);
        sort = Math.floorMod(order, 4);
        detailedSearch = detailed;
        page = 0;
        rebuildClient();
    }

    public void scrollClient(int row) {
        if (!player.level().isClientSide) return;
        page = row;
        rebuildClient();
    }

    private boolean matches(ItemStack stack) {
        if (search.isEmpty() || stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(search)) return true;
        if (!detailedSearch) return false;
        for (var line : stack.getTooltipLines(player, net.minecraft.world.item.TooltipFlag.Default.NORMAL))
            if (line.getString().toLowerCase(Locale.ROOT).contains(search)) return true;
        return false;
    }

    private void rebuildClient() {
        var entries = new ArrayList<>(catalog);
        entries.removeIf(e -> !matches(e.displayStack()));
        Comparator<StackCache.CacheSlot> byId = Comparator.comparing(e -> key(e.displayStack()));
        Comparator<StackCache.CacheSlot> order = switch (sort) {
            case 1 -> byId;
            case 2 -> Comparator.comparing(e -> e.displayStack().getHoverName().getString().toLowerCase(Locale.ROOT));
            case 3 -> Comparator.comparing(e -> e.displayStack().getDescriptionId());
            default -> Comparator.comparingLong(StackCache.CacheSlot::amount).reversed();
        };
        entries.sort(order.thenComparing(byId).thenComparing(e -> e.displayStack().getDamageValue())
                .thenComparing(e -> String.valueOf(e.displayStack().getTag())));
        pages = Math.max(1, (int)((entries.size() + 7L) / 8 - 5));
        page = Math.max(0, Math.min(page, pages - 1));
        for (int i = 0; i < GRID_SIZE; i++) {
            int index = page * 8 + i;
            samples.setItem(i, index < entries.size() ? entries.get(index).displayStack() : ItemStack.EMPTY);
            quantities[i] = index < entries.size() ? entries.get(index).amount() : 0;
        }
    }

    @Override public void broadcastChanges() {
        if (!player.level().isClientSide && player.level().getGameTime() >= nextRefresh) refresh();
        super.broadcastChanges();
    }

    /** Запрос принимается только от открытого меню этого терминала. */
    public void receiveControl(CompoundTag data) {
        if (player.level().isClientSide || !stillValid(player) || data.getInt("menu") != containerId) return;
        if (data.contains("slot")) {
            int slot = data.getInt("slot"), click = data.getInt("click");
            if (slot < 0 || slot >= GRID_SIZE || click < 0 || click > 2) return;
            ItemStack sample = ItemStack.of(data.getCompound("sample"));
            // Образец клиента — только ключ поиска, не источник количества или предметов.
            if (!sample.isEmpty() && access.snapshot(player).stream().noneMatch(
                    e -> ItemStack.isSameItemSameTags(e.displayStack(), sample))) {
                refresh(); super.broadcastChanges(); return;
            }
            ItemStack carried = getCarried();
            if (click == 2) {
                if (!sample.isEmpty() && carried.isEmpty()) {
                    int capacity = 0;
                    for (int i = 0; i < 36; i++) {
                        ItemStack current = player.getInventory().getItem(i);
                        if (current.isEmpty()) capacity += sample.getMaxStackSize();
                        else if (ItemStack.isSameItemSameTags(current, sample)) capacity += Math.max(0, sample.getMaxStackSize() - current.getCount());
                    }
                    ItemStack taken = access.withdraw(player, sample, Math.min(capacity, sample.getMaxStackSize()));
                    if (!taken.isEmpty()) { player.getInventory().add(taken); if (!taken.isEmpty()) player.drop(taken, false); }
                }
            } else if (!carried.isEmpty() && (sample.isEmpty() || !ItemStack.isSameItemSameTags(sample, carried))) {
                int count = click == 1 ? 1 : carried.getCount();
                ItemStack deposit = carried.copy(); deposit.setCount(count);
                ItemStack left = access.deposit(player, deposit);
                carried.shrink(count - left.getCount());
                setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
            } else if (!sample.isEmpty()) {
                int capacity = sample.getMaxStackSize() - carried.getCount();
                ItemStack taken = access.withdraw(player, sample, click == 1 ? Math.min(1, capacity) : capacity);
                if (!taken.isEmpty()) { taken.grow(carried.getCount()); setCarried(taken); }
            }
        }
        refresh();
        super.broadcastChanges();
    }

    @Override public void clicked(int slot, int button, @NotNull ClickType type, @NotNull Player player) {
        if (slot >= 0 && slot < GRID_SIZE) return;
        super.clicked(slot, button, type, player);
    }

    @Override public boolean canTakeItemForPickAll(@NotNull ItemStack stack, @NotNull Slot slot) {
        return slot.container != samples && super.canTakeItemForPickAll(stack, slot);
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (player.level().isClientSide || !stillValid(player) || index < GRID_SIZE || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        ItemStack original = slot.getItem().copy();
        if (original.isEmpty()) return ItemStack.EMPTY;
        ItemStack left = access.deposit(player, original);
        if (left.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.set(left);
        slot.setChanged();
        refresh();
        return original;
    }
}
