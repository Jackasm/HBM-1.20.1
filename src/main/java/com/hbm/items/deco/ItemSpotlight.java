package com.hbm.items.deco;

import com.hbm.items.ModItems;
import com.hbm.inventory.tooltip.ItemIconTooltipComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import java.util.Optional;

public class ItemSpotlight extends SimpleOBJItem {
    public ItemSpotlight(Block block, Properties properties) { super(block, properties); }

    @Override public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new ItemIconTooltipComponent(new ItemStack(ModItems.SCREWDRIVER.get()),
                Component.translatable("tooltip.hbm.spotlight.mode").withStyle(ChatFormatting.GRAY)));
    }
}
