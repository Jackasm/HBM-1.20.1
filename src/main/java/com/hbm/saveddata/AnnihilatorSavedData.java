package com.hbm.saveddata;

import com.hbm.inventory.fluid.FluidTypeHBM;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.registries.ForgeRegistries;

import java.math.BigInteger;

public class AnnihilatorSavedData extends SavedData {

    private final CompoundTag pools;

    private AnnihilatorSavedData(CompoundTag pools) {
        this.pools = pools;
    }

    public static AnnihilatorSavedData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                nbt -> new AnnihilatorSavedData(nbt.getCompound("pools")),
                () -> new AnnihilatorSavedData(new CompoundTag()), "hbm_annihilator");
    }

    public BigInteger getCount(String pool, String key) {
        byte[] value = pools.getCompound(pool).getByteArray(key);
        return value.length == 0 ? BigInteger.ZERO : new BigInteger(value);
    }

    public void add(String pool, String key, long count) {
        if (count <= 0) return;
        CompoundTag entries = pools.getCompound(pool);
        entries.putByteArray(key, getCount(pool, key).add(BigInteger.valueOf(count)).toByteArray());
        if (!pools.contains(pool, Tag.TAG_COMPOUND)) pools.put(pool, entries);
        setDirty();
    }

    public static String itemKey(ItemStack stack) {
        return "item:" + ForgeRegistries.ITEMS.getKey(stack.getItem());
    }

    public static String tagKey(TagKey<Item> tag) {
        return "tag:" + tag.location();
    }

    public static String fluidKey(FluidTypeHBM fluid) {
        return "fluid:" + fluid.getName();
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        nbt.put("pools", pools.copy());
        return nbt;
    }
}
