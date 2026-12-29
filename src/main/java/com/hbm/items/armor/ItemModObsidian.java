package com.hbm.items.armor;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import com.hbm.handler.ArmorModHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;

public class ItemModObsidian extends ItemArmorMod {

    public ItemModObsidian(Properties properties) {
        super(ArmorModHandler.CLADDING, true, true, true, true, properties);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.literal(ChatFormatting.DARK_PURPLE + "Makes dropped armor indestructible"));
        tooltip.add(Component.empty());
        super.appendHoverText(stack, level, tooltip, flag);
    }
}