package com.hbm.items.weapon.sedna.mags;

import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemAmmoBag.InventoryAmmoBag;
import com.hbm.items.weapon.sedna.BulletConfig;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

final class AmmoSources {
    private AmmoSources() {}

    static List<Source> inPriorityOrder(Container inventory) {
        List<Source> infinite = new ArrayList<>();
        List<Source> loose = new ArrayList<>();
        List<Source> stored = new ArrayList<>();

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) continue;

            boolean unlimited = stack.is(ModItems.AMMO_BAG_INFINITE.get());
            if (unlimited || stack.is(ModItems.AMMO_BAG.get())) {
                var bag = new InventoryAmmoBag(stack);
                var sources = unlimited ? infinite : stored;
                for (int slot = 0; slot < bag.getContainerSize(); slot++) {
                    if (!bag.getItem(slot).isEmpty()) sources.add(new Source(bag, slot, unlimited));
                }
            } else {
                loose.add(new Source(inventory, i, false));
            }
        }

        infinite.addAll(loose);
        infinite.addAll(stored);
        return infinite;
    }

    static BulletConfig firstCompatible(List<Source> sources, List<BulletConfig> configs,
                                        BiPredicate<ItemStack, ItemStack> matches) {
        for (Source source : sources) {
            for (BulletConfig config : configs) {
                if (config != null && config.ammo != null && !config.ammo.isEmpty()
                        && matches.test(source.stack(), config.ammo)) return config;
            }
        }
        return null;
    }

    record Source(Container inventory, int slot, boolean unlimited) {
        ItemStack stack() { return inventory.getItem(slot); }

        int take(int requested) {
            return unlimited ? requested : inventory.removeItem(slot, requested).getCount();
        }
    }
}
