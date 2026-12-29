package com.hbm.items.machine;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class ItemCatalyst extends Item {
    public final int color;
    public final long powerBonus;
    public final float powerMultiplier;
    public final float heatMultiplier;
    public final float fuelMultiplier;

    public ItemCatalyst(int color, long powerBonus, float powerMultiplier, float heatMultiplier, float fuelMultiplier) {
        super(new Properties().stacksTo(1));
        this.color = color;
        this.powerBonus = powerBonus;
        this.powerMultiplier = powerMultiplier;
        this.heatMultiplier = heatMultiplier;
        this.fuelMultiplier = fuelMultiplier;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hbm.ams_catalyst"));
        tooltip.add(Component.translatable("tooltip.hbm.ams_colors"));
    }
}
