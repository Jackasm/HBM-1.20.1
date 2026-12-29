package com.hbm.tileentity.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * Nine ghost patterns with HBM-style exact/wildcard/tag matching.
 * Modern Forge item tags replace legacy ore dictionary names.
 */
public final class CraneFilterState {
    public static final int SLOTS = 9;
    public static final String EXACT = "exact";
    public static final String WILDCARD = "wildcard";
    private final ItemStack[] filters = new ItemStack[SLOTS];
    private final String[] modes = new String[SLOTS];
    private boolean whitelist;

    public CraneFilterState() {
        for (int i = 0; i < SLOTS; i++) filters[i] = ItemStack.EMPTY;
    }

    public boolean whitelist() { return whitelist; }
    public void setWhitelist(boolean value) { whitelist = value; }

    public ItemStack getFilter(int slot) {
        checkSlot(slot);
        return filters[slot].copy();
    }

    public String getMode(int slot) {
        checkSlot(slot);
        return modes[slot] == null ? EXACT : modes[slot];
    }

    public void setFilter(int slot, ItemStack stack) {
        checkSlot(slot);
        filters[slot] = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        modes[slot] = filters[slot].isEmpty() ? null : EXACT;
    }

    private static List<String> tags(ItemStack stack) {
        return stack.getTags().map(TagKey::location).map(ResourceLocation::toString).sorted().toList();
    }

    public void nextMode(int slot) {
        checkSlot(slot);
        if (filters[slot].isEmpty()) return;
        String mode = getMode(slot);
        if (EXACT.equals(mode)) {
            modes[slot] = WILDCARD;
        } else {
            List<String> available = tags(filters[slot]);
            if (WILDCARD.equals(mode)) modes[slot] = available.isEmpty() ? EXACT : available.get(0);
            else {
                int index = available.indexOf(mode);
                modes[slot] = index < 0 || index + 1 == available.size() ? EXACT : available.get(index + 1);
            }
        }
    }

    private boolean matches(int slot, ItemStack input) {
        ItemStack filter = filters[slot];
        if (filter.isEmpty()) return false;
        String mode = getMode(slot);
        if (EXACT.equals(mode)) return ItemStack.isSameItemSameTags(filter, input);
        if (WILDCARD.equals(mode)) return ItemStack.isSameItem(filter, input);
        ResourceLocation key = ResourceLocation.tryParse(mode);
        if (key == null) return false;
        return input.is(TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(), key));
    }

    public boolean allows(ItemStack stack) {
        if (stack.isEmpty()) return false;
        boolean matched = false;
        for (int i = 0; i < SLOTS; i++) {
            if (matches(i, stack)) { matched = true; break; }
        }
        return whitelist == matched;
    }

    public void save(CompoundTag tag) {
        tag.putBoolean("isWhitelist", whitelist);
        ListTag list = new ListTag();
        for (int slot = 0; slot < SLOTS; slot++) {
            if (filters[slot].isEmpty()) continue;
            CompoundTag entry = new CompoundTag();
            entry.putByte("Slot", (byte) slot);
            filters[slot].save(entry);
            entry.putString("Mode", getMode(slot));
            list.add(entry);
        }
        tag.put("CraneFilters", list);
    }

    public void load(CompoundTag tag) {
        whitelist = tag.getBoolean("isWhitelist");
        for (int i = 0; i < SLOTS; i++) { filters[i] = ItemStack.EMPTY; modes[i] = null; }
        ListTag list = tag.getList("CraneFilters", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot >= SLOTS) continue;
            filters[slot] = ItemStack.of(entry);
            modes[slot] = entry.contains("Mode", Tag.TAG_STRING) ? entry.getString("Mode") : EXACT;
        }
    }

    private static void checkSlot(int slot) {
        if (slot < 0 || slot >= SLOTS) throw new IndexOutOfBoundsException("Crane filter slot " + slot);
    }
}
