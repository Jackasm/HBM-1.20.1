package com.hbm.items.special;

import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Параметры самостоятельного ядра из эталона; реактор AMS этим не регистрируется. */
public final class ItemAMSCore extends Item {
    private final long powerBase;
    private final int heatBase;
    private final int fuelBase;
    public ItemAMSCore(Properties properties, long power, int heat, int fuel) {
        super(properties);
        powerBase = power; heatBase = heat; fuelBase = fuel;
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level level, java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        String suffix = ".desc.";
        int lines;
        if (this == ModItems.AMS_CORE_SING.get()) lines = 6;
        else if (this == ModItems.AMS_CORE_WORMHOLE.get()) lines = 10;
        else if (this == ModItems.AMS_CORE_EYEOFHARMONY.get()) lines = 7;
        else if (MainRegistry.polaroidID == 11) { lines = 1; suffix = ".desc.alternate."; }
        else lines = 10;
        for (int i=0; i<lines; i++) tooltip.add(net.minecraft.network.chat.Component.translatable(getDescriptionId() + suffix + i));
    }
    public static long getPowerBase(ItemStack stack) { return stack != null && stack.getItem() instanceof ItemAMSCore core ? core.powerBase : 0; }
    public static int getHeatBase(ItemStack stack) { return stack != null && stack.getItem() instanceof ItemAMSCore core ? core.heatBase : 0; }
    public static int getFuelBase(ItemStack stack) { return stack != null && stack.getItem() instanceof ItemAMSCore core ? core.fuelBase : 0; }
    @Override public boolean isFoil(ItemStack stack) { return this == ModItems.AMS_CORE_THINGY.get() && MainRegistry.polaroidID == 11; }
}
