package com.hbm_addons.supply;

import com.hbm.items.ModAmmoItems;
import com.hbm.items.ModGunItems;
import com.hbm.items.ModItems;
import com.hbm_addons.main.AddonRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.ContainerHelper;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.EnumMap;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/** Обе камеры и журнал выдачи хранятся вместе в IntroSoyuzData. */
public final class SupplyCargo {
    public static final int CHAMBER_SIZE = 9;
    private static final int LEGACY_SIZE = 10;

    public enum Shipment {
        TOOLS(0, () -> new ItemStack(AddonRegistry.CORPORATE_TOOLS_KIT.get())),
        CLOTHES(1, () -> new ItemStack(AddonRegistry.CORPORATE_ROBES_KIT.get())),
        FORMS(2, () -> new ItemStack(AddonRegistry.EMPLOYMENT_FORMS.get(), 4)),
        WEAPON(3, () -> new ItemStack(ModGunItems.GUN_LIGHT_REVOLVER.get())),
        AMMO(4, () -> new ItemStack(ModAmmoItems.AMMO_M357_BP.get(), 32)),
        PRODUCE(5, () -> new ItemStack(AddonRegistry.CORPORATE_PRODUCE_BAG.get())),
        RATION(6, () -> new ItemStack(ModItems.DEFINITELYFOOD.get(), 10)),
        SLEEPING_BAG(7, () -> new ItemStack(AddonRegistry.SLEEPING_BAG.get())),
        CASING_BAG(8, () -> new ItemStack(ModItems.CASING_BAG.get())),
        CROWBAR(-1, () -> new ItemStack(com.hbm.items.ModToolItems.CROWBAR.get()));

        private final int legacySlot;
        private final Supplier<ItemStack> contents;

        Shipment(int legacySlot, Supplier<ItemStack> contents) {
            this.legacySlot = legacySlot;
            this.contents = contents;
        }

        public ItemStack preview() {
            return contents.get();
        }
    }

    private final SimpleContainer receiving = new SimpleContainer(CHAMBER_SIZE);
    private final SimpleContainer sending = new SimpleContainer(CHAMBER_SIZE);
    private final ArrayDeque<ItemStack> queue = new ArrayDeque<>();
    private final Set<String> issued = new HashSet<>();
    private int arrivals;
    private final EnumMap<Shipment, ItemStack> legacyPending = new EnumMap<>(Shipment.class);

    public static SupplyCargo create() {
        var cargo = new SupplyCargo();
        cargo.issue(Shipment.TOOLS);
        cargo.issue(Shipment.CLOTHES);
        cargo.refillReceiving();
        return cargo;
    }

    public SimpleContainer receiving() { return receiving; }
    public SimpleContainer sending() { return sending; }

    public boolean issue(Shipment shipment) {
        if (!issued.add(shipment.name())) return false;
        var pending = legacyPending.remove(shipment);
        enqueue(List.of(pending == null ? shipment.contents.get() : pending));
        return true;
    }

    public void enqueue(List<ItemStack> stacks) {
        for (var stack : stacks) {
            var remaining = stack.copy();
            while (!remaining.isEmpty()) queue.addLast(remaining.split(remaining.getMaxStackSize()));
        }
    }

    public boolean refillReceiving() {
        boolean changed = false;
        for (int slot = 0; slot < CHAMBER_SIZE && !queue.isEmpty(); slot++) {
            if (!receiving.getItem(slot).isEmpty()) continue;
            receiving.setItem(slot, queue.removeFirst());
            arrivals |= 1 << slot;
            changed = true;
        }
        return changed;
    }

    public int takeArrivals() {
        int result = arrivals;
        arrivals = 0;
        return result;
    }

    public CompoundTag save() {
        var tag = new CompoundTag();
        tag.putInt("chambersVersion", 1);
        tag.putInt("arrivals", arrivals);
        tag.put("receiving", saveChamber(receiving));
        tag.put("sending", saveChamber(sending));
        var deliveries = new ListTag();
        queue.forEach(stack -> deliveries.add(stack.save(new CompoundTag())));
        tag.put("queue", deliveries);
        var issuedTag = new ListTag();
        issued.stream().sorted().forEach(id -> issuedTag.add(StringTag.valueOf(id)));
        tag.put("issued", issuedTag);
        var legacy = new CompoundTag();
        legacyPending.forEach((id, stack) -> legacy.put(id.name(), stack.save(new CompoundTag())));
        tag.put("legacyPending", legacy);
        return tag;
    }

    public static SupplyCargo load(CompoundTag tag) {
        var cargo = new SupplyCargo();
        if (!tag.contains("chambersVersion", Tag.TAG_INT)) {
            cargo.migrate(tag);
        } else {
            cargo.arrivals = tag.getInt("arrivals") & ((1 << CHAMBER_SIZE) - 1);
            loadChamber(tag.getCompound("receiving"), cargo.receiving);
            loadChamber(tag.getCompound("sending"), cargo.sending);
            for (Tag entry : tag.getList("queue", Tag.TAG_COMPOUND)) {
                var stack = ItemStack.of((CompoundTag) entry);
                if (!stack.isEmpty()) cargo.queue.addLast(stack);
            }
            for (Tag entry : tag.getList("issued", Tag.TAG_STRING)) cargo.issued.add(entry.getAsString());
            var legacy = tag.getCompound("legacyPending");
            for (Shipment id : Shipment.values()) {
                var stack = ItemStack.of(legacy.getCompound(id.name()));
                if (!stack.isEmpty()) cargo.legacyPending.put(id, stack);
            }
        }
        cargo.refillReceiving();
        return cargo;
    }

    private void migrate(CompoundTag tag) {
        var old = NonNullList.withSize(LEGACY_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, old);
        int unlocked = tag.getInt("unlocked");
        // Сохраняем старое обновление только для целой, ещё не полученной пары.
        if (old.get(3).is(ModGunItems.GUN_PEPPERBOX.get())
                && old.get(4).is(ModAmmoItems.AMMO_STONE_AP.get()) && old.get(4).getCount() == 32) {
            old.set(3, Shipment.WEAPON.contents.get());
            old.set(4, Shipment.AMMO.contents.get());
        }
        for (Shipment id : Shipment.values()) {
            if (id.legacySlot < 0) continue;
            var stack = old.get(id.legacySlot);
            if ((unlocked & (1 << id.legacySlot)) != 0) {
                issued.add(id.name());
                enqueue(List.of(stack));
            } else if (!stack.isEmpty()) {
                legacyPending.put(id, stack);
            }
        }
        // Последняя ячейка была резервной, но старый сохранённый груз тоже переносим.
        if ((unlocked & (1 << 9)) != 0) enqueue(List.of(old.get(9)));
    }

    private static CompoundTag saveChamber(SimpleContainer chamber) {
        var stacks = NonNullList.withSize(CHAMBER_SIZE, ItemStack.EMPTY);
        for (int i = 0; i < CHAMBER_SIZE; i++) stacks.set(i, chamber.getItem(i));
        return ContainerHelper.saveAllItems(new CompoundTag(), stacks);
    }

    private static void loadChamber(CompoundTag tag, SimpleContainer chamber) {
        var stacks = NonNullList.withSize(CHAMBER_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, stacks);
        for (int i = 0; i < CHAMBER_SIZE; i++) chamber.setItem(i, stacks.get(i));
    }
}
