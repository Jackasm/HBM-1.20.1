package com.hbm.items.special;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Деталь «дорогого режима»: подтип 1.7.10 разбит на отдельные предметы,
 * поэтому класс отвечает только за тултип эталона.
 */
public class ItemExpensive extends Item {

    public ItemExpensive(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.item_expensive.tooltip").withStyle(ChatFormatting.RED));
    }
}
