package com.hbm.inventory.recipes;

import com.hbm.items.ModItems;
import com.hbm.items.machine.SpentFuelVariants;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** Каталог охлаждения PWR: точный вариант предмета, без подмены неизвестных метаданных. */
public final class FuelPoolRecipes {
    private FuelPoolRecipes() {}

    public static ItemStack cool(ItemStack input) {
        if (!input.is(ModItems.PWR_FUEL_HOT.get()) || !input.hasTag()
                || !input.getTag().contains("CustomModelData", Tag.TAG_INT)) return ItemStack.EMPTY;
        int variant = input.getTag().getInt("CustomModelData");
        var types = SpentFuelVariants.Pwr.values();
        return variant >= 0 && variant < types.length ? SpentFuelVariants.stack(types[variant]) : ItemStack.EMPTY;
    }

    public static boolean accepts(ItemStack input) { return !cool(input).isEmpty(); }

    // Эталон: на каждом серверном тике шанс water / 72000 на каждый независимый слот.
    public static int interval(int waterNeighbors) {
        return waterNeighbors <= 0 ? 0 : 72000 / Math.min(waterNeighbors, 6);
    }
}
