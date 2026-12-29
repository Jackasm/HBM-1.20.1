package com.hbm.items.machine;

import com.hbm.items.ModItems;
import com.hbm.util.BobMathUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

/** Связывает игровые варианты топлива с уже существующими отдельными ID предметов. */
public enum PWRFuel {
    MEU(ModItems.PWR_FUEL_MEU, 5.0, 600, true),
    HEU233(ModItems.PWR_FUEL_HEU233, 7.5, 25, false),
    HEU235(ModItems.PWR_FUEL_HEU235, 7.5, 22.5, false),
    MEN(ModItems.PWR_FUEL_MEN, 7.5, 675, true),
    HEN237(ModItems.PWR_FUEL_HEN237, 7.5, 27.5, false),
    MOX(ModItems.PWR_FUEL_MOX, 7.5, 600, true),
    MEP(ModItems.PWR_FUEL_MEP, 7.5, 675, true),
    HEP239(ModItems.PWR_FUEL_HEP239, 10.0, 22.5, false),
    HEP241(ModItems.PWR_FUEL_HEP241, 10.0, 25, false),
    MEA(ModItems.PWR_FUEL_MEA, 7.5, 750, true),
    HEA242(ModItems.PWR_FUEL_HEA242, 10.0, 25, false),
    HES326(ModItems.PWR_FUEL_HES326, 12.5, 27.5, false),
    HES327(ModItems.PWR_FUEL_HES327, 12.5, 30, false),
    BFB_AM_MIX(ModItems.PWR_FUEL_BFB_AM_MIX, 2.5, 15, false),
    BFB_PU241(ModItems.PWR_FUEL_BFB_PU241, 2.5, 15, false);

    private final Supplier<Item> item;
    public final double heatEmission;
    private final double coefficient;
    private final boolean logarithmic;

    PWRFuel(Supplier<Item> item, double heatEmission, double coefficient, boolean logarithmic) {
        this.item = item;
        this.heatEmission = heatEmission;
        this.coefficient = coefficient;
        this.logarithmic = logarithmic;
    }

    // В эталоне аргумент yield конструктора BFB не присваивается полю;
    // сохраняем фактическое игровое поведение, а не объявленное намерение.
    public double yield() { return 1_000_000_000D; }

    public double output(double flux) {
        double x = Math.max(0, flux);
        return coefficient * (logarithmic ? Math.log10(x / 2500D + 1D) : BobMathUtil.squirt(x));
    }

    public ItemStack fresh() { return new ItemStack(item.get()); }

    public String functionLabel() {
        return logarithmic ? "log10(x / 2500 + 1) × " + coefficient : "sqrt(x) × " + coefficient;
    }

    public boolean isLogarithmic() { return logarithmic; }

    public ItemStack hot() {
        ItemStack stack = new ItemStack(ModItems.PWR_FUEL_HOT.get());
        stack.getOrCreateTag().putInt("CustomModelData", SpentFuelVariants.Pwr.valueOf(name()).ordinal());
        return stack;
    }

    public ItemStack spent() {
        return SpentFuelVariants.stack(SpentFuelVariants.Pwr.valueOf(name()));
    }

    public static PWRFuel fromStack(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (PWRFuel type : values()) if (stack.is(type.item.get())) return type;
        return null;
    }
}
