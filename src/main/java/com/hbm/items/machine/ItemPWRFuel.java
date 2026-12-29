package com.hbm.items.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ItemPWRFuel extends Item {
    public ItemPWRFuel(Properties properties) { super(properties); }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        PWRFuel type = PWRFuel.fromStack(stack);
        if (type == null) return;
        tooltip.add(Component.translatable("hbm.pwr.fuel_heat", type.heatEmission).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("hbm.pwr.fuel_function", type.functionLabel()).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable(type.isLogarithmic()
                ? "hbm.pwr.fuel_logarithmic" : "hbm.pwr.fuel_sqrt").withStyle(ChatFormatting.YELLOW));
    }
}
