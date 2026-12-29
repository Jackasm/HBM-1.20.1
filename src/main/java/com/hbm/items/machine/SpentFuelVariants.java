package com.hbm.items.machine;

import com.hbm.items.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Порядок вариантов соответствует метаданным предметов в 1.7.10. */
public final class SpentFuelVariants {
    private SpentFuelVariants() {}

    public enum Pwr {
        MEU, HEU233, HEU235, MEN, HEN237, MOX, MEP, HEP239, HEP241, MEA, HEA242,
        HES326, HES327, BFB_AM_MIX, BFB_PU241
    }

    public enum Watz {
        SCHRABIDIUM, HES, MES, LES, HEN, MEU, MEP, LEAD, BORON, DU
    }

    public static ItemStack stack(Pwr type) {
        return stack(ModItems.PWR_FUEL_DEPLETED.get(), type.ordinal());
    }

    public static ItemStack stack(Watz type) {
        return stack(ModItems.WATZ_PELLET_DEPLETED.get(), type.ordinal());
    }

    private static ItemStack stack(Item item, int variant) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateTag().putInt("CustomModelData", variant);
        return stack;
    }
}
