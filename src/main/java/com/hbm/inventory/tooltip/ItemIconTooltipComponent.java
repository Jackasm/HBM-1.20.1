package com.hbm.inventory.tooltip;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

/** Common-side tooltip data; no client rendering classes. */
public record ItemIconTooltipComponent(ItemStack icon, Component label) implements TooltipComponent {
    public ItemIconTooltipComponent {
        icon = icon.copy();
        label = label.copy();
    }
}
