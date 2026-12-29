package com.hbm.inventory.recipes;

import com.hbm.items.ModItems;
import net.minecraft.world.item.Item;

import java.util.function.BiConsumer;

/** One mined cluster substitutes for one crystal, including depth variants. */
public final class OreClusterRecipes {
    private OreClusterRecipes() {}

    public static void forEachAlias(BiConsumer<Item, Item> register) {
        register.accept(ModItems.CRYSTAL_IRON.get(), ModItems.CLUSTER_IRON.get());
        register.accept(ModItems.CRYSTAL_IRON.get(), ModItems.CLUSTER_DEPTH_IRON.get());
        register.accept(ModItems.CRYSTAL_TITANIUM.get(), ModItems.CLUSTER_TITANIUM.get());
        register.accept(ModItems.CRYSTAL_TITANIUM.get(), ModItems.CLUSTER_DEPTH_TITANIUM.get());
        register.accept(ModItems.CRYSTAL_ALUMINIUM.get(), ModItems.CLUSTER_ALUMINIUM.get());
        register.accept(ModItems.CRYSTAL_COPPER.get(), ModItems.CLUSTER_COPPER.get());
        register.accept(ModItems.CRYSTAL_TUNGSTEN.get(), ModItems.CLUSTER_DEPTH_TUNGSTEN.get());
    }
}
